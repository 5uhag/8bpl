package com.suhag.poolleague.data

import android.util.Log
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
import java.util.concurrent.ConcurrentHashMap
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
    val lastPollMillis: Long? = null,
    val errorText: String? = null,
    val hostOnlyEdit: Boolean = false
) {
    val isLinked: Boolean
        get() = role == SyncRole.HOST || (role == SyncRole.CLIENT && hostIp.isNotBlank())

    val isReadOnlyViewer: Boolean
        get() = role == SyncRole.CLIENT && hostOnlyEdit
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
    private val onDataReconciled: (AppData, String, Boolean) -> Unit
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
    private val seenClients: MutableSet<String> = ConcurrentHashMap.newKeySet()

    fun setHostOnlyEdit(enabled: Boolean) {
        _state.update {
            it.copy(
                hostOnlyEdit = enabled,
                statusText = if (it.role == SyncRole.HOST) {
                    if (enabled) "LISTENING • Read-Only Viewers" else "LISTENING on ${it.hostIp}:${it.port}"
                } else {
                    it.statusText
                }
            )
        }
    }

    fun startHosting() {
        val preserveHostOnly = _state.value.hostOnlyEdit
        stop()
        val pin = Random.nextInt(1000, 10000).toString()
        val detectedIp = detectLocalIpv4()
        val localIp = detectedIp ?: "127.0.0.1"
        val noLanError = if (detectedIp == null) {
            "No active Wi-Fi or Hotspot IPv4 found. Turn on Hotspot/Wi-Fi and tap HOST again."
        } else {
            null
        }

        val socket = try {
            ServerSocket().apply {
                reuseAddress = true
                bind(InetSocketAddress("0.0.0.0", DEFAULT_HTTP_PORT))
            }
        } catch (primaryErr: Exception) {
            Log.w(TAG, "Port $DEFAULT_HTTP_PORT bind failed, retrying ephemeral port", primaryErr)
            try {
                ServerSocket().apply {
                    reuseAddress = true
                    bind(InetSocketAddress("0.0.0.0", 0))
                }
            } catch (e: Exception) {
                val detail = "${e::class.java.simpleName}: ${e.message ?: "Port unavailable"}"
                Log.e(TAG, "Failed to bind host ServerSocket on 0.0.0.0", e)
                _state.update {
                    it.copy(
                        role = SyncRole.IDLE,
                        statusText = "Failed to host",
                        errorText = detail
                    )
                }
                return
            }
        }
        serverSocket = socket
        val boundPort = socket.localPort
        Log.i(TAG, "Hosting 8BPL Sync on 0.0.0.0:$boundPort (advertised $localIp:$boundPort, PIN=$pin, hostOnly=$preserveHostOnly)")
        seenClients.clear()

        _state.value = SyncUiState(
            role = SyncRole.HOST,
            pin = pin,
            hostIp = localIp,
            port = boundPort,
            connectedPeers = 0,
            statusText = "LISTENING on $localIp:$boundPort",
            errorText = noLanError,
            hostOnlyEdit = preserveHostOnly
        )

        // HTTP accept loop (surfaces unexpected bind/accept errors instead of dying silently)
        serverJob = scope.launch(Dispatchers.IO) {
            while (isActive && !socket.isClosed) {
                try {
                    val client = socket.accept()
                    launch(Dispatchers.IO) {
                        try {
                            handleClientSocket(client, expectedPin = pin)
                        } catch (ce: Exception) {
                            Log.w(TAG, "Client socket error: ${ce.message}", ce)
                        }
                    }
                } catch (ae: Exception) {
                    if (isActive && !socket.isClosed) {
                        val msg = "${ae::class.java.simpleName}: ${ae.message ?: "Accept error"}"
                        Log.e(TAG, "Host accept loop stopped unexpectedly: $msg", ae)
                        _state.update { it.copy(errorText = msg, statusText = "Host stopped") }
                    }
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
            val rawPath = parts.getOrNull(1).orEmpty()
            val path = rawPath.substringBefore('?').trimEnd('/').ifEmpty { "/" }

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
            val nowMs = System.currentTimeMillis()
            seenClients.add(peerAddr)
            _state.update {
                it.copy(
                    connectedPeers = seenClients.size,
                    lastPollMillis = nowMs,
                    statusText = "LISTENING • ${seenClients.size} viewer(s)"
                )
            }

            when {
                method == "GET" && path == "/ping" -> {
                    writeHttpResponse(
                        output,
                        200,
                        "OK",
                        """{"ok":true,"app":"8BPL","hostOnlyEdit":${_state.value.hostOnlyEdit}}""",
                        extraHeaders = mapOf("X-8BPL-HOST-ONLY" to if (_state.value.hostOnlyEdit) "1" else "0")
                    )
                }

                method == "GET" && (path == "/state" || path == "/sync") -> {
                    // Always serve the latest host AppData JSON without caching (strips host device-local predictions & photo paths)
                    val local = getLocalData()
                    val hostSnapshot = local.copy(
                        roster = local.roster.map { it.copy(careerBgImagePath = null) },
                        hostOnlyEdit = _state.value.hostOnlyEdit,
                        viewerPredictions = emptyMap()
                    )
                    val bodyJson = json.encodeToString(hostSnapshot)
                    writeHttpResponse(
                        output,
                        200,
                        "OK",
                        bodyJson,
                        extraHeaders = mapOf("X-8BPL-HOST-ONLY" to if (_state.value.hostOnlyEdit) "1" else "0")
                    )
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
                    val localData = getLocalData().copy(hostOnlyEdit = _state.value.hostOnlyEdit)
                    val remoteData = remoteResult.getOrThrow()
                    // When host-only edit mode is enabled, host state is authoritative for active tournament & scores
                    val merged = reconcileAppData(
                        local = localData,
                        remote = if (_state.value.hostOnlyEdit) {
                            remoteData.copy(
                                activeTournament = localData.activeTournament,
                                hostOnlyEdit = true
                            )
                        } else {
                            remoteData.copy(hostOnlyEdit = false)
                        }
                    ).copy(hostOnlyEdit = _state.value.hostOnlyEdit)
                    val mergedJson = json.encodeToString(merged)
                    writeHttpResponse(
                        output,
                        200,
                        "OK",
                        mergedJson,
                        extraHeaders = mapOf("X-8BPL-HOST-ONLY" to if (_state.value.hostOnlyEdit) "1" else "0")
                    )

                    _state.update {
                        it.copy(
                            isSyncing = false,
                            lastSyncedMillis = System.currentTimeMillis(),
                            statusText = if (it.hostOnlyEdit) "Hosting • Read-Only Viewers" else "Connected • Synced"
                        )
                    }
                    scope.launch(Dispatchers.Main) {
                        onDataReconciled(merged, "Synced with peer ($peerAddr)", true)
                    }
                }

                else -> {
                    writeHttpResponse(output, 404, "Not Found", """{"error":"Not found"}""")
                }
            }
        }
    }

    private fun writeHttpResponse(
        out: BufferedOutputStream,
        code: Int,
        reason: String,
        body: String,
        extraHeaders: Map<String, String> = emptyMap()
    ) {
        val bytes = body.toByteArray(Charsets.UTF_8)
        val headers = buildString {
            append("HTTP/1.1 $code $reason\r\n")
            append("Content-Type: application/json; charset=utf-8\r\n")
            append("Cache-Control: no-store\r\n")
            append("Content-Length: ${bytes.size}\r\n")
            extraHeaders.forEach { (k, v) -> append("$k: $v\r\n") }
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
                val hostOnlyHeader = conn.getHeaderField("X-8BPL-HOST-ONLY") == "1"
                conn.disconnect()
                code to hostOnlyHeader
            }

            val statusCode = pingOk.getOrNull()?.first
            val hostOnlyFromPing = pingOk.getOrNull()?.second == true
            val pingError = pingOk.exceptionOrNull()
            if (statusCode == 200) {
                _state.update {
                    it.copy(
                        role = SyncRole.CLIENT,
                        pin = pin,
                        hostIp = host,
                        port = port,
                        connectedPeers = 1,
                        isSyncing = false,
                        hostOnlyEdit = hostOnlyFromPing,
                        statusText = if (hostOnlyFromPing) "Read-Only • $host" else "Connected • $host",
                        errorText = null
                    )
                }
                // Immediately run an initial live pull/sync after pairing (auto-poll loop runs in viewModelScope!)
                if (hostOnlyFromPing) {
                    pollHostStateOnce()
                } else {
                    syncNow()
                }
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
                val reason = if (pingError != null) {
                    "${pingError::class.java.simpleName}: ${pingError.message ?: "unreachable"}"
                } else {
                    "HTTP $statusCode"
                }
                Log.e(TAG, "Ping failed for $host:$port -> $reason", pingError)
                _state.update {
                    it.copy(
                        role = SyncRole.IDLE,
                        isSyncing = false,
                        statusText = "Connection failed",
                        errorText = "Failed $host:$port ($reason)"
                    )
                }
            }
        }
    }

    /**
     * Lightweight read-only GET /state poll for live viewer screening.
     * Never pushes viewer local data or viewer predictions to the host, and surfaces HTTP/connection errors cleanly.
     */
    suspend fun pollHostStateOnce() {
        val cur = _state.value
        if (cur.role != SyncRole.CLIENT || cur.hostIp.isBlank() || cur.pin.length != 4 || cur.isSyncing) return

        val result = withContext(Dispatchers.IO) {
            runCatching {
                val url = URL("http://${cur.hostIp}:${cur.port}/state")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    useCaches = false
                    connectTimeout = 3500
                    readTimeout = 4500
                    setRequestProperty("Cache-Control", "no-store")
                    setRequestProperty("X-8BPL-PIN", cur.pin)
                }
                val code = conn.responseCode
                val hostOnlyHdr = conn.getHeaderField("X-8BPL-HOST-ONLY") == "1"
                val body = if (code in 200..299) {
                    conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                } else {
                    conn.disconnect()
                    throw IllegalStateException("Host returned HTTP $code")
                }
                conn.disconnect()
                json.decodeFromString<AppData>(body) to hostOnlyHdr
            }
        }

        result.onSuccess { (remote, hostOnlyHdr) ->
            val isHostOnly = hostOnlyHdr || remote.hostOnlyEdit
            val nowMs = System.currentTimeMillis()
            _state.update {
                it.copy(
                    hostOnlyEdit = isHostOnly,
                    lastSyncedMillis = nowMs,
                    lastPollMillis = nowMs,
                    statusText = if (isHostOnly) "READ-ONLY LIVE • 2s poll" else "Connected • Live",
                    errorText = null
                )
            }
            if (isHostOnly) {
                val local = getLocalData()
                val localBgPathByKey = local.roster.associate { it.name.trim().lowercase() to it.careerBgImagePath }
                val applied = remote.copy(
                    roster = remote.roster.map { rp ->
                        val k = rp.name.trim().lowercase()
                        rp.copy(careerBgImagePath = localBgPathByKey[k])
                    },
                    hostOnlyEdit = true,
                    tamperLock = local.tamperLock,
                    hasSeenOnboarding = local.hasSeenOnboarding,
                    viewerPredictions = local.viewerPredictions
                )
                withContext(Dispatchers.Main) {
                    onDataReconciled(applied, "Live scorecard updated", false)
                }
            }
        }.onFailure { err ->
            val reason = when (err) {
                is java.net.SocketTimeoutException -> "Timeout reaching ${cur.hostIp}:${cur.port}"
                is java.net.ConnectException -> "Connection refused at ${cur.hostIp}:${cur.port}"
                else -> err.message ?: err::class.java.simpleName
            }
            Log.w(TAG, "Viewer poll failed: $reason", err)
            _state.update {
                it.copy(
                    statusText = "Reconnecting…",
                    errorText = reason
                )
            }
        }
    }

    fun syncNow() {
        val cur = _state.value
        if (cur.role == SyncRole.HOST) {
            // Host already serves latest JSON on GET /state and reconciles on POST /sync
            _state.update {
                it.copy(
                    statusText = if (it.connectedPeers > 0) "Hosting • Ready for peer sync" else "Hosting • Waiting for peer",
                    errorText = null
                )
            }
            return
        }
        if (cur.role != SyncRole.CLIENT || cur.hostIp.isBlank() || cur.pin.length != 4) return

        if (cur.hostOnlyEdit) {
            scope.launch(Dispatchers.IO) {
                pollHostStateOnce()
            }
            return
        }

        _state.update { it.copy(isSyncing = true, statusText = "Connected • Syncing", errorText = null) }

        scope.launch(Dispatchers.IO) {
            val result = runCatching {
                val url = URL("http://${cur.hostIp}:${cur.port}/sync")
                val localData = getLocalData()
                val outgoing = localData.copy(
                    roster = localData.roster.map { it.copy(careerBgImagePath = null) },
                    viewerPredictions = emptyMap()
                )
                val payload = json.encodeToString(outgoing).toByteArray(Charsets.UTF_8)
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    doOutput = true
                    useCaches = false
                    connectTimeout = 5000
                    readTimeout = 8000
                    setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    setRequestProperty("Cache-Control", "no-store")
                    setRequestProperty("X-8BPL-PIN", cur.pin)
                    setFixedLengthStreamingMode(payload.size)
                }
                conn.outputStream.use { it.write(payload) }
                val code = conn.responseCode
                val hostOnlyHdr = conn.getHeaderField("X-8BPL-HOST-ONLY") == "1"
                val body = if (code in 200..299) {
                    conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                } else {
                    conn.disconnect()
                    throw IllegalStateException("HTTP $code")
                }
                conn.disconnect()
                json.decodeFromString<AppData>(body) to hostOnlyHdr
            }

            result.onSuccess { (merged, hostOnlyHdr) ->
                val isHostOnly = hostOnlyHdr || merged.hostOnlyEdit
                _state.update {
                    it.copy(
                        isSyncing = false,
                        hostOnlyEdit = isHostOnly,
                        lastSyncedMillis = System.currentTimeMillis(),
                        statusText = if (isHostOnly) "Read-Only • Synced" else "Connected • Synced",
                        errorText = null
                    )
                }
                val local = getLocalData()
                withContext(Dispatchers.Main) {
                    onDataReconciled(
                        merged.copy(
                            hostOnlyEdit = isHostOnly,
                            tamperLock = local.tamperLock,
                            hasSeenOnboarding = local.hasSeenOnboarding,
                            viewerPredictions = local.viewerPredictions
                        ),
                        if (isHostOnly) "Live scorecard updated" else "All data synced with ${cur.hostIp}",
                        true
                    )
                }
            }.onFailure { err ->
                val reason = "${err::class.java.simpleName}: ${err.message ?: "Host unreachable"}"
                Log.e(TAG, "Sync POST failed for ${cur.hostIp}:${cur.port} -> $reason", err)
                _state.update {
                    it.copy(
                        isSyncing = false,
                        statusText = "Sync failed",
                        errorText = reason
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
                        val packetIp = packet.address?.hostAddress?.takeIf { isPrivateLanIpv4(it) && !isCarrierCgnatLike(it) }
                        val advertisedIp = beacon.host.takeIf { it.isNotBlank() && isPrivateLanIpv4(it) }
                        val ip = packetIp ?: advertisedIp ?: packet.address?.hostAddress ?: ""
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
            data class Candidate(val ip: String, val score: Int, val ifaceName: String)
            val candidates = mutableListOf<Candidate>()

            for (iface in interfaces) {
                if (!iface.isUp || iface.isLoopback) continue
                val name = iface.name.lowercase()
                if (isIgnoredInterface(name)) continue

                val ifacePriority = when {
                    name.startsWith("ap") || name.startsWith("swlan") -> 0 // Mobile Hotspot AP
                    name.startsWith("wlan") -> 1 // Wi-Fi
                    name.startsWith("eth") -> 2 // Ethernet
                    else -> 3
                }

                for (addr in iface.inetAddresses.toList()) {
                    if (addr is Inet4Address && !addr.isLoopbackAddress) {
                        val ip = addr.hostAddress ?: continue
                        val ipPriority = when {
                            ip.startsWith("192.168.") -> 0
                            isRfc1918_172(ip) -> 1
                            ip.startsWith("10.") -> 2
                            else -> continue
                        }
                        candidates += Candidate(
                            ip = ip,
                            score = ifacePriority * 10 + ipPriority,
                            ifaceName = name
                        )
                    }
                }
            }

            val best = candidates.minByOrNull { it.score }
            if (best != null) {
                Log.i(TAG, "Selected host IP ${best.ip} on ${best.ifaceName} (candidates=${candidates.joinToString { "${it.ifaceName}:${it.ip}[${it.score}]" }})")
            } else {
                Log.w(TAG, "No suitable Wi-Fi/Hotspot IPv4 found")
            }
            best?.ip
        } catch (e: Exception) {
            Log.e(TAG, "detectLocalIpv4 failed", e)
            null
        }
    }

    private fun isIgnoredInterface(name: String): Boolean {
        return name == "lo" ||
            name.startsWith("rmnet") ||
            name.startsWith("v4-rmnet") ||
            name.startsWith("ccmni") ||
            name.startsWith("pdp") ||
            name.startsWith("tun") ||
            name.startsWith("ppp") ||
            name.startsWith("clat") ||
            name.startsWith("dummy")
    }

    private fun isRfc1918_172(ip: String): Boolean {
        if (!ip.startsWith("172.")) return false
        val second = ip.split('.').getOrNull(1)?.toIntOrNull() ?: return false
        return second in 16..31
    }

    private fun isPrivateLanIpv4(ip: String): Boolean {
        return ip.startsWith("192.168.") || isRfc1918_172(ip) || ip.startsWith("10.")
    }

    private fun isCarrierCgnatLike(ip: String): Boolean {
        return ip.startsWith("10.")
    }

    private fun collectBroadcastAddresses(): List<InetAddress> {
        val out = mutableSetOf<InetAddress>()
        runCatching {
            val interfaces = NetworkInterface.getNetworkInterfaces()?.toList().orEmpty()
            for (iface in interfaces) {
                if (!iface.isUp || iface.isLoopback) continue
                val name = iface.name.lowercase()
                if (isIgnoredInterface(name)) continue
                iface.interfaceAddresses.forEach { ia ->
                    ia.broadcast?.let { out += it }
                }
            }
        }
        runCatching { out += InetAddress.getByName("255.255.255.255") }
        return out.toList()
    }

    companion object {
        private const val TAG = "8BPL_Sync"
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
                    val chosen = if (pickNew) normalized else existing
                    val other = if (pickNew) existing else normalized
                    val mergedSnap = if (chosen.totalExpense == null && other.totalExpense != null) {
                        chosen.copy(
                            totalExpense = other.totalExpense,
                            expenseNote = chosen.expenseNote.ifBlank { other.expenseNote }
                        )
                    } else if (chosen.expenseNote.isBlank() && other.expenseNote.isNotBlank()) {
                        chosen.copy(expenseNote = other.expenseNote)
                    } else {
                        chosen
                    }
                    mergedHistoryMap[normalized.id] = mergedSnap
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

            // Union merge manual achievements by (achievementId, playerKey), keeping newest award timestamp
            val mergedManualMap = linkedMapOf<Pair<String, String>, ManualAchievementAward>()
            (local.manualAchievements + remote.manualAchievements).forEach { ma ->
                val key = ma.achievementId to ma.playerKey.trim().lowercase()
                val existing = mergedManualMap[key]
                if (existing == null || ma.awardedAtMillis >= existing.awardedAtMillis) {
                    mergedManualMap[key] = ma
                }
            }

            // Union merge master roster by normalized lowercase name (newest updatedAtMillis wins for overseas status;
            // keep local device-private careerBgImagePath untouched and never trust remote file paths)
            val localBgPathByKey = local.roster.associate { it.name.trim().lowercase() to it.careerBgImagePath }
            val mergedRosterMap = linkedMapOf<String, RosterPlayer>()
            (local.roster + remote.roster).forEach { rp ->
                val key = rp.name.trim().lowercase()
                if (key.isEmpty()) return@forEach
                val existing = mergedRosterMap[key]
                val chosen = if (existing == null || rp.updatedAtMillis >= existing.updatedAtMillis) rp else existing
                mergedRosterMap[key] = chosen.copy(careerBgImagePath = localBgPathByKey[key])
            }

            val mergedJackpotStats = linkedMapOf<String, JackpotPlayerStats>()
            (local.jackpotStats.keys + remote.jackpotStats.keys).forEach { key ->
                val a = local.jackpotStats[key]
                val b = remote.jackpotStats[key]
                mergedJackpotStats[key] = when {
                    a == null -> b!!
                    b == null -> a
                    else -> JackpotPlayerStats(
                        playerName = a.playerName.ifBlank { b.playerName },
                        racksPlayed = maxOf(a.racksPlayed, b.racksPlayed),
                        racksWon = maxOf(a.racksWon, b.racksWon),
                        bestScore = maxOf(a.bestScore, b.bestScore),
                        totalPoints = maxOf(a.totalPoints, b.totalPoints),
                        totalBallsPotted = maxOf(a.totalBallsPotted, b.totalBallsPotted),
                        moneyballPots = maxOf(a.moneyballPots, b.moneyballPots),
                        maxBallsInTurn = maxOf(a.maxBallsInTurn, b.maxBallsInTurn),
                        maxFoulsInRack = maxOf(a.maxFoulsInRack, b.maxFoulsInRack),
                        zeroFoulRacks = maxOf(a.zeroFoulRacks, b.zeroFoulRacks),
                        lollipopCount = maxOf(a.lollipopCount, b.lollipopCount),
                        tableClearFinishes = maxOf(a.tableClearFinishes, b.tableClearFinishes)
                    )
                }
            }

            val mergedRevengeMap = linkedMapOf<String, RevengeArcMatch>()
            (local.revengeArcMatches + remote.revengeArcMatches).forEach { m ->
                val existing = mergedRevengeMap[m.id]
                if (existing == null || (m.completedAtMillis ?: 0L) >= (existing.completedAtMillis ?: 0L)) {
                    mergedRevengeMap[m.id] = m
                }
            }
            val nowMs = System.currentTimeMillis()
            val mergedTempTagsMap = linkedMapOf<String, TemporaryProfileTag>()
            (local.temporaryProfileTags + remote.temporaryProfileTags)
                .filter { it.isActive(nowMs) }
                .forEach { t ->
                    val k = "${t.targetPlayerKey}|${t.label.lowercase()}"
                    mergedTempTagsMap[k] = t
                }

            return local.copy(
                activeTournament = mergedActive,
                leaderboard = mergedLeaderboard,
                history = mergedHistory,
                manualAchievements = mergedManualMap.values.sortedByDescending { it.awardedAtMillis },
                roster = mergedRosterMap.values.sortedBy { it.name.lowercase() },
                jackpotStats = mergedJackpotStats,
                revengeArcMatches = mergedRevengeMap.values.sortedByDescending { it.createdAtMillis },
                temporaryProfileTags = mergedTempTagsMap.values.toList(),
                // Keep device-local tamper lock, onboarding & viewer predictions untouched
                tamperLock = local.tamperLock,
                hasSeenOnboarding = local.hasSeenOnboarding,
                viewerPredictions = local.viewerPredictions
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
