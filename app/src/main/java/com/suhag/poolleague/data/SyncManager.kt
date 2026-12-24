package com.suhag.poolleague.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.ByteArrayOutputStream
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.HttpURLConnection
import java.net.Inet4Address
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.net.SocketTimeoutException
import java.net.URL
import kotlin.random.Random

enum class SyncRole {
    IDLE,
    HOST,
    CLIENT
}

data class SyncUiState(
    val role: SyncRole = SyncRole.IDLE,
    val pin: String = "",
    val hostIp: String = "",
    val port: Int = SyncManager.DEFAULT_HTTP_PORT,
    val connectedPeers: Int = 0,
    val isSyncing: Boolean = false,
    val statusText: String = "Offline",
    val lastSyncedMillis: Long? = null,
    val errorText: String? = null
) {
    val isLinked: Boolean
        get() = role == SyncRole.HOST || (role == SyncRole.CLIENT && hostIp.isNotBlank())
}

@Serializable
private data class DiscoveryBeacon(
    val app: String = "8BPL",
    val pin: String,
    val host: String,
    val port: Int
)

/**
 * Lightweight, offline-first local Wi-Fi / Mobile Hotspot sync engine.
 * - Host starts a tiny HTTP/JSON ServerSocket + UDP discovery beacon (4-digit PIN).
 * - Client enters the 4-digit PIN (auto-discovers Host IP over LAN/hotspot, with manual IP fallback).
 * - One-tap "SYNC ALL DATA" reconciles History, All-Time Leaderboard, and Active Tournament cleanly.
 */
class SyncManager(
    private val scope: CoroutineScope,
    private val getLocalData: () -> AppData,
    private val onDataReconciled: (AppData, String) -> Unit
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        coerceInputValues = true
    }

    private val _state = MutableStateFlow(SyncUiState())
    val state: StateFlow<SyncUiState> = _state.asStateFlow()

    private var serverSocket: ServerSocket? = null
    private var serverJob: Job? = null
    private var beaconJob: Job? = null
    private val seenClients = mutableSetOf<String>()

    fun startHosting() {
        stop()
        val pin = Random.nextInt(1000, 10000).toString()
        val localIp = detectLocalIpv4() ?: "127.0.0.1"

        val socket = try {
            ServerSocket(DEFAULT_HTTP_PORT).apply { reuseAddress = true }
        } catch (_: Exception) {
            try {
                ServerSocket(0).apply { reuseAddress = true }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        role = SyncRole.IDLE,
                        statusText = "Failed to host",
                        errorText = e.message ?: "Port unavailable"
                    )
                }
                return
            }
        }
        serverSocket = socket
        val boundPort = socket.localPort
        seenClients.clear()

        _state.value = SyncUiState(
            role = SyncRole.HOST,
            pin = pin,
            hostIp = localIp,
            port = boundPort,
            connectedPeers = 0,
            statusText = "Hosting • Waiting for peer",
            errorText = null
        )

        // HTTP accept loop
        serverJob = scope.launch(Dispatchers.IO) {
            while (isActive && !socket.isClosed) {
                try {
                    val client = socket.accept()
                    launch(Dispatchers.IO) {
                        handleClientSocket(client, expectedPin = pin)
                    }
                } catch (_: Exception) {
                    break
                }
            }
        }

        // UDP discovery beacon loop so clients can connect with just the 4-digit PIN
        beaconJob = scope.launch(Dispatchers.IO) {
            val payload = json.encodeToString(
                DiscoveryBeacon(pin = pin, host = localIp, port = boundPort)
            ).toByteArray(Charsets.UTF_8)
            var dSocket: DatagramSocket? = null
            try {
                dSocket = DatagramSocket().apply { broadcast = true }
                val targets = collectBroadcastAddresses()
                while (isActive && serverSocket?.isClosed == false) {
                    for (addr in targets) {
                        runCatching {
                            val packet = DatagramPacket(payload, payload.size, addr, DEFAULT_UDP_PORT)
                            dSocket.send(packet)
                        }
                    }
                    delay(1100)
                }
            } catch (_: Exception) {
                // UDP optional; manual IP still works
            } finally {
                runCatching { dSocket?.close() }
            }
        }
    }

    private fun handleClientSocket(socket: Socket, expectedPin: String) {
        socket.use { s ->
            s.soTimeout = 8000
            val input = BufferedInputStream(s.getInputStream())
            val output = BufferedOutputStream(s.getOutputStream())

            val headerBytes = ByteArrayOutputStream()
            var matchState = 0
            while (headerBytes.size() < 16384) {
                val b = input.read()
                if (b == -1) break
                headerBytes.write(b)
                matchState = when {
                    b == '\r'.code && matchState == 0 -> 1
                    b == '\n'.code && matchState == 1 -> 2
                    b == '\r'.code && matchState == 2 -> 3
                    b == '\n'.code && matchState == 3 -> 4
                    b == '\r'.code -> 1
                    else -> 0
                }
                if (matchState == 4) break
            }

            val headerStr = headerBytes.toString("UTF-8")
            val lines = headerStr.split("\r\n")
            val requestLine = lines.firstOrNull().orEmpty()
            val parts = requestLine.split(" ")
            val method = parts.getOrNull(0).orEmpty()
            val path = parts.getOrNull(1).orEmpty()

            val headers = mutableMapOf<String, String>()
            lines.drop(1).forEach { line ->
                val idx = line.indexOf(':')
                if (idx > 0) {
                    headers[line.substring(0, idx).trim().lowercase()] = line.substring(idx + 1).trim()
                }
            }

            val providedPin = headers["x-8bpl-pin"].orEmpty()
            if (providedPin != expectedPin) {
                writeHttpResponse(output, 403, "Forbidden", """{"error":"Invalid PIN"}""")
                return
            }

            val peerAddr = s.inetAddress?.hostAddress ?: "peer"
            if (seenClients.add(peerAddr)) {
                _state.update {
                    it.copy(
                        connectedPeers = seenClients.size,
                        statusText = "Connected • ${seenClients.size} peer(s)"
                    )
                }
            }

            when {
                method == "GET" && path == "/ping" -> {
                    writeHttpResponse(output, 200, "OK", """{"ok":true,"app":"8BPL"}""")
                }

                method == "POST" && path == "/sync" -> {
                    val contentLength = headers["content-length"]?.toIntOrNull()?.coerceIn(0, 5_000_000) ?: 0
                    val bodyBytes = ByteArray(contentLength)
                    var totalRead = 0
                    while (totalRead < contentLength) {
                        val read = input.read(bodyBytes, totalRead, contentLength - totalRead)
                        if (read == -1) break
                        totalRead += read
                    }
                    val bodyStr = String(bodyBytes, 0, totalRead, Charsets.UTF_8)
                    val remoteResult = runCatching { json.decodeFromString<AppData>(bodyStr) }
                    if (remoteResult.isFailure) {
                        writeHttpResponse(output, 400, "Bad Request", """{"error":"Invalid payload"}""")
                        return
                    }

                    _state.update { it.copy(isSyncing = true, statusText = "Connected • Syncing") }
                    val localData = getLocalData()
                    val merged = reconcileAppData(localData, remoteResult.getOrThrow())
                    val mergedJson = json.encodeToString(merged)
                    writeHttpResponse(output, 200, "OK", mergedJson)

                    _state.update {
                        it.copy(
                            isSyncing = false,
                            lastSyncedMillis = System.currentTimeMillis(),
                            statusText = "Connected • Synced"
                        )
                    }
                    scope.launch(Dispatchers.Main) {
                        onDataReconciled(merged, "Synced with peer ($peerAddr)")
                    }
                }

                else -> {
                    writeHttpResponse(output, 404, "Not Found", """{"error":"Not found"}""")
                }
            }
        }
    }

    private fun writeHttpResponse(out: BufferedOutputStream, code: Int, reason: String, body: String) {
        val bytes = body.toByteArray(Charsets.UTF_8)
        val headers = buildString {
            append("HTTP/1.1 $code $reason\r\n")
            append("Content-Type: application/json; charset=utf-8\r\n")
            append("Content-Length: ${bytes.size}\r\n")
            append("Connection: close\r\n\r\n")
        }
        out.write(headers.toByteArray(Charsets.UTF_8))
        out.write(bytes)
        out.flush()
    }

    fun joinSession(pinInput: String, manualHostIp: String = "") {
        val pin = pinInput.trim().filter(Char::isDigit).take(4)
        if (pin.length != 4) {
            _state.update { it.copy(errorText = "Enter the 4-digit Join PIN.") }
            return
        }
        stop()

        _state.update {
            it.copy(
                role = SyncRole.IDLE,
                pin = pin,
                isSyncing = true,
                statusText = if (manualHostIp.isBlank()) "Searching LAN for PIN $pin..." else "Connecting...",
                errorText = null
            )
        }

        scope.launch(Dispatchers.IO) {
            val target: Pair<String, Int>? = if (manualHostIp.isNotBlank()) {
                parseHostPort(manualHostIp.trim())
            } else {
                discoverHostByPin(pin)
            }

            if (target == null) {
                _state.update {
                    it.copy(
                        isSyncing = false,
                        role = SyncRole.IDLE,
                        statusText = "Host not found",
                        errorText = "No host found for PIN $pin. Same Wi-Fi/hotspot? Try manual Host IP."
                    )
                }
                return@launch
            }

            val (host, port) = target
            val pingOk = runCatching {
                val url = URL("http://$host:$port/ping")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 3500
                    readTimeout = 3500
                    setRequestProperty("X-8BPL-PIN", pin)
                }
                val code = conn.responseCode
                conn.disconnect()
                code
            }

            val statusCode = pingOk.getOrNull()
            if (statusCode == 200) {
                _state.update {
                    it.copy(
                        role = SyncRole.CLIENT,
                        pin = pin,
                        hostIp = host,
                        port = port,
                        connectedPeers = 1,
                        isSyncing = false,
                        statusText = "Connected • $host",
                        errorText = null
                    )
                }
                // Immediately run an initial sync after pairing!
                syncNow()
            } else if (statusCode == 403) {
                _state.update {
                    it.copy(
                        role = SyncRole.IDLE,
                        isSyncing = false,
                        statusText = "Wrong PIN",
                        errorText = "PIN $pin rejected by host."
                    )
                }
            } else {
                _state.update {
                    it.copy(
                        role = SyncRole.IDLE,
                        isSyncing = false,
                        statusText = "Connection failed",
                        errorText = "Could not reach $host:$port"
                    )
                }
            }
        }
    }

    fun syncNow() {
        val cur = _state.value
        if (cur.role == SyncRole.HOST) {
            // Host already auto-reconciles when clients sync; refresh status notice
            _state.update {
                it.copy(
                    statusText = if (it.connectedPeers > 0) "Hosting • Ready for peer sync" else "Hosting • Waiting for peer",
                    errorText = null
                )
            }
            return
        }
        if (cur.role != SyncRole.CLIENT || cur.hostIp.isBlank() || cur.pin.length != 4) return

        _state.update { it.copy(isSyncing = true, statusText = "Connected • Syncing", errorText = null) }

        scope.launch(Dispatchers.IO) {
            val result = runCatching {
                val url = URL("http://${cur.hostIp}:${cur.port}/sync")
                val payload = json.encodeToString(getLocalData()).toByteArray(Charsets.UTF_8)
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    doOutput = true
                    connectTimeout = 5000
                    readTimeout = 8000
                    setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    setRequestProperty("X-8BPL-PIN", cur.pin)
                    setFixedLengthStreamingMode(payload.size)
                }
                conn.outputStream.use { it.write(payload) }
                val code = conn.responseCode
                val body = if (code in 200..299) {
                    conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                } else {
                    conn.disconnect()
                    throw IllegalStateException("HTTP $code")
                }
                conn.disconnect()
                json.decodeFromString<AppData>(body)
            }

            result.onSuccess { merged ->
                _state.update {
                    it.copy(
                        isSyncing = false,
                        lastSyncedMillis = System.currentTimeMillis(),
                        statusText = "Connected • Synced",
                        errorText = null
                    )
                }
                withContext(Dispatchers.Main) {
                    onDataReconciled(merged, "All data synced with ${cur.hostIp}!")
                }
            }.onFailure { err ->
                _state.update {
                    it.copy(
                        isSyncing = false,
                        statusText = "Sync failed",
                        errorText = err.message ?: "Host unreachable"
                    )
                }
            }
        }
    }

    fun stop() {
        beaconJob?.cancel()
        beaconJob = null
        serverJob?.cancel()
        serverJob = null
        runCatching { serverSocket?.close() }
        serverSocket = null
        seenClients.clear()
        _state.value = SyncUiState()
    }

    private fun discoverHostByPin(pin: String): Pair<String, Int>? {
        var dSocket: DatagramSocket? = null
        return try {
            dSocket = DatagramSocket(null).apply {
                reuseAddress = true
                bind(InetSocketAddress(DEFAULT_UDP_PORT))
                soTimeout = 600
            }
            val buf = ByteArray(1024)
            val deadline = System.currentTimeMillis() + 3000L
            while (System.currentTimeMillis() < deadline) {
                try {
                    val packet = DatagramPacket(buf, buf.size)
                    dSocket.receive(packet)
                    val text = String(packet.data, 0, packet.length, Charsets.UTF_8)
                    val beacon = json.decodeFromString<DiscoveryBeacon>(text)
                    if (beacon.app == "8BPL" && beacon.pin == pin) {
                        val ip = beacon.host.ifBlank { packet.address.hostAddress ?: "" }
                        if (ip.isNotBlank()) return ip to beacon.port
                    }
                } catch (_: SocketTimeoutException) {
                    // keep listening until deadline
                } catch (_: Exception) {
                    // ignore malformed packet
                }
            }
            null
        } catch (_: Exception) {
            null
        } finally {
            runCatching { dSocket?.close() }
        }
    }

    private fun parseHostPort(raw: String): Pair<String, Int>? {
        val cleaned = raw.removePrefix("http://").removePrefix("https://").trim('/')
        if (cleaned.isBlank()) return null
        val parts = cleaned.split(':')
        val host = parts[0].trim()
        if (host.isBlank()) return null
        val port = parts.getOrNull(1)?.toIntOrNull()?.takeIf { it in 1..65535 } ?: DEFAULT_HTTP_PORT
        return host to port
    }

    private fun detectLocalIpv4(): String? {
        return try {
            val interfaces = NetworkInterface.getNetworkInterfaces()?.toList().orEmpty()
            val candidates = mutableListOf<String>()
            for (iface in interfaces) {
                if (!iface.isUp || iface.isLoopback) continue
                for (addr in iface.inetAddresses.toList()) {
                    if (addr is Inet4Address && !addr.isLoopbackAddress) {
                        val ip = addr.hostAddress ?: continue
                        if (ip.startsWith("192.168.") || ip.startsWith("10.") || ip.startsWith("172.")) {
                            // Prefer wlan / hotspot interfaces first
                            val name = iface.name.lowercase()
                            if (name.contains("wlan") || name.contains("ap") || name.contains("swlan")) {
                                return ip
                            }
                            candidates += ip
                        }
                    }
                }
            }
            candidates.firstOrNull()
        } catch (_: Exception) {
            null
        }
    }

    private fun collectBroadcastAddresses(): List<InetAddress> {
        val out = mutableSetOf<InetAddress>()
        runCatching { out += InetAddress.getByName("255.255.255.255") }
        runCatching {
            val interfaces = NetworkInterface.getNetworkInterfaces()?.toList().orEmpty()
            for (iface in interfaces) {
                if (!iface.isUp || iface.isLoopback) continue
                iface.interfaceAddresses.forEach { ia ->
                    ia.broadcast?.let { out += it }
                }
            }
        }
        return out.toList()
    }

    companion object {
        const val DEFAULT_HTTP_PORT = 48731
        const val DEFAULT_UDP_PORT = 48732

        /**
         * Lossless union merge of two devices' AppData:
         * - History: merged by ID (newest dateMillis wins for duplicate IDs).
         * - Leaderboard: merged by case-insensitive player name (higher trophies / points / games / winnings wins).
         * - Active Tournament: further-along progress wins if same ID; newer createdAtMillis wins if different ID.
         */
        fun reconcileAppData(local: AppData, remote: AppData): AppData {
            val mergedHistoryMap = linkedMapOf<String, TournamentSnapshot>()
            (local.history + remote.history).forEach { rawSnap ->
                val normalized = TournamentEngine.normalizeSnapshot(rawSnap)
                val existing = mergedHistoryMap[normalized.id]
                if (existing == null) {
                    mergedHistoryMap[normalized.id] = normalized
                } else {
                    // Prefer manual override, then completed snapshot over early-archived partial; then newer dateMillis
                    val nComplete = !normalized.isArchivedEarly && normalized.playoffs?.isComplete == true
                    val eComplete = !existing.isArchivedEarly && existing.playoffs?.isComplete == true
                    val pickNew = when {
                        normalized.manualFinalPlacementsOverride && !existing.manualFinalPlacementsOverride -> true
                        !normalized.manualFinalPlacementsOverride && existing.manualFinalPlacementsOverride -> false
                        nComplete && !eComplete -> true
                        !nComplete && eComplete -> false
                        normalized.isArchivedEarly != existing.isArchivedEarly -> !normalized.isArchivedEarly
                        else -> normalized.dateMillis >= existing.dateMillis
                    }
                    if (pickNew) mergedHistoryMap[normalized.id] = normalized
                }
            }
            val mergedHistory = mergedHistoryMap.values.sortedByDescending { it.dateMillis }
            val awardsByPlayer = TournamentEngine.computeEarnedAwards(mergedHistory)

            val mergedPlayersMap = linkedMapOf<String, AllTimePlayer>()
            (local.leaderboard + remote.leaderboard).forEach { p ->
                val key = p.name.trim().lowercase()
                val historyGold = awardsByPlayer[key]?.goldCount ?: 0
                val existing = mergedPlayersMap[key]
                if (existing == null) {
                    mergedPlayersMap[key] = p.copy(trophies = historyGold)
                } else {
                    val pScore = p.allTimePoints * 1_000 + (p.wins + p.losses)
                    val eScore = existing.allTimePoints * 1_000 + (existing.wins + existing.losses)
                    val winner = if (pScore > eScore || (pScore == eScore && p.winnings >= existing.winnings)) p else existing
                    val other = if (winner === p) existing else p
                    mergedPlayersMap[key] = winner.copy(
                        winnings = maxOf(winner.winnings, other.winnings),
                        trophies = historyGold,
                        allTimePoints = maxOf(winner.allTimePoints, other.allTimePoints)
                    )
                }
            }
            val mergedLeaderboard = TournamentEngine.sortLeaderboard(mergedPlayersMap.values.toList(), awardsByPlayer)

            val mergedActive = when {
                local.activeTournament == null -> remote.activeTournament
                remote.activeTournament == null -> local.activeTournament
                local.activeTournament.id == remote.activeTournament.id -> {
                    val lp = progressScore(local.activeTournament)
                    val rp = progressScore(remote.activeTournament)
                    val base = if (rp > lp) remote.activeTournament else local.activeTournament
                    val other = if (base === remote.activeTournament) local.activeTournament else remote.activeTournament
                    val mergedTb = mergeTiebreakers(base.tiebreakerMatches, other.tiebreakerMatches)
                    base.copy(tiebreakerMatches = mergedTb)
                }
                else -> {
                    if (remote.activeTournament.createdAtMillis > local.activeTournament.createdAtMillis) {
                        remote.activeTournament
                    } else {
                        local.activeTournament
                    }
                }
            }

            return local.copy(
                activeTournament = mergedActive,
                leaderboard = mergedLeaderboard,
                history = mergedHistory
            )
        }

        private fun mergeTiebreakers(
            primary: List<TiebreakerMatch>,
            secondary: List<TiebreakerMatch>
        ): List<TiebreakerMatch> {
            val out = primary.toMutableList()
            secondary.forEach { s ->
                val idx = out.indexOfFirst { it.id == s.id || it.involvesPair(s.playerAId, s.playerBId) }
                if (idx < 0) {
                    out += s
                } else if (out[idx].winnerId == null && s.winnerId != null) {
                    out[idx] = s
                }
            }
            return out
        }

        private fun progressScore(t: TournamentState): Int {
            var s = t.rounds.count { it.isPlayed } * 10
            s += t.tiebreakerMatches.count { it.winnerId != null } * 12
            t.playoffs?.let { b ->
                s += 50
                if (b.qualifier1.winnerId != null) s += 15
                if (b.eliminator.winnerId != null) s += 15
                if (b.qualifier2.winnerId != null) s += 15
                if (b.grandFinal.winnerId != null) s += 25
            }
            if (t.trophyAwarded) s += 40
            return s
        }
    }
}
