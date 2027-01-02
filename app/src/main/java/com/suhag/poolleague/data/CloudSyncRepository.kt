package com.suhag.poolleague.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.IOException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.URLEncoder
import java.net.UnknownHostException

data class CloudSyncConfig(
    val workerUrl: String = "",
    val leagueCode: String = "",
    val adminWriteKey: String = ""
) {
    val isConfigured: Boolean get() = workerUrl.isNotBlank() && leagueCode.isNotBlank()
    val canWrite: Boolean get() = isConfigured && adminWriteKey.isNotBlank()
}

data class CloudSyncUiState(
    val config: CloudSyncConfig = CloudSyncConfig(),
    val isBusy: Boolean = false,
    val statusText: String = STATUS_OFFLINE_LOCAL,
    val errorText: String? = null,
    val lastSyncedVersion: Int? = null,
    val lastSyncedMillis: Long? = null
) {
    companion object {
        const val STATUS_OFFLINE_LOCAL = "OFFLINE • LOCAL"
        const val STATUS_READ_ONLY = "READ-ONLY SYNC"
    }
}

sealed class CloudResult<out T> {
    data class Success<T>(val value: T, val version: Int? = null) : CloudResult<T>()
    data class Error(val message: String, val httpCode: Int? = null, val isOffline: Boolean = false) : CloudResult<Nothing>()
}

/**
 * Optional Cloudflare Workers + D1 REST sync repository.
 * Uses standard HttpURLConnection on Dispatchers.IO with zero extra SDKs.
 * Stores user-configurable endpoint & keys strictly in local SharedPreferences (never in Git).
 */
class CloudSyncRepository(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        coerceInputValues = true
    }

    fun loadConfig(): CloudSyncConfig = CloudSyncConfig(
        workerUrl = prefs.getString(KEY_WORKER_URL, "").orEmpty().trim().trimEnd('/'),
        leagueCode = prefs.getString(KEY_LEAGUE_CODE, "").orEmpty().trim(),
        adminWriteKey = prefs.getString(KEY_ADMIN_WRITE_KEY, "").orEmpty().trim()
    )

    fun saveConfig(config: CloudSyncConfig): CloudSyncConfig {
        val clean = CloudSyncConfig(
            workerUrl = config.workerUrl.trim().trimEnd('/'),
            leagueCode = config.leagueCode.trim(),
            adminWriteKey = config.adminWriteKey.trim()
        )
        prefs.edit()
            .putString(KEY_WORKER_URL, clean.workerUrl)
            .putString(KEY_LEAGUE_CODE, clean.leagueCode)
            .putString(KEY_ADMIN_WRITE_KEY, clean.adminWriteKey)
            .apply()
        return clean
    }

    suspend fun pullSnapshot(
        workerUrl: String,
        leagueCode: String
    ): CloudResult<String> = withContext(Dispatchers.IO) {
        val base = workerUrl.trim().trimEnd('/')
        val code = leagueCode.trim()
        if (base.isBlank() || code.isBlank()) {
            return@withContext CloudResult.Error(CloudSyncUiState.STATUS_OFFLINE_LOCAL, isOffline = true)
        }
        val endpoint = "$base/snapshot/${URLEncoder.encode(code, "UTF-8")}"
        try {
            val conn = openConnection(endpoint, "GET")
            try {
                val status = conn.responseCode
                val body = readBody(conn, status)
                if (status in 200..299) {
                    val obj = json.parseToJsonElement(body).jsonObject
                    val payloadElem = obj["payload"]
                        ?: return@withContext CloudResult.Error("Invalid cloud snapshot response (missing payload)", status)
                    val initialJson = if (payloadElem is JsonPrimitive && payloadElem.isString) {
                        payloadElem.content
                    } else {
                        payloadElem.toString()
                    }
                    // Defensively unwrap if the Worker returned a double-wrapped { "payload": { "payload": ... } }
                    val unwrappedJson = unwrapPayloadJson(initialJson, json)
                    val version = obj["version"]?.jsonPrimitive?.intOrNull
                    CloudResult.Success(unwrappedJson, version = version)
                } else {
                    CloudResult.Error(formatHttpError(status, body, isWrite = false), status)
                }
            } finally {
                conn.disconnect()
            }
        } catch (e: Exception) {
            mapNetworkError(e)
        }
    }

    suspend fun pushSnapshot(
        workerUrl: String,
        leagueCode: String,
        adminWriteKey: String,
        jsonPayload: String
    ): CloudResult<Int?> = withContext(Dispatchers.IO) {
        val base = workerUrl.trim().trimEnd('/')
        val code = leagueCode.trim()
        val key = adminWriteKey.trim()
        if (base.isBlank() || code.isBlank()) {
            return@withContext CloudResult.Error(CloudSyncUiState.STATUS_OFFLINE_LOCAL, isOffline = true)
        }
        if (key.isBlank()) {
            return@withContext CloudResult.Error("Host Write Key required to push", 401)
        }
        val endpoint = "$base/snapshot/${URLEncoder.encode(code, "UTF-8")}"
        // Send clean AppData JSON directly (unwrap if caller accidentally passed a wrapped object)
        val cleanPayload = unwrapPayloadJson(jsonPayload, json)
        val bytes = cleanPayload.toByteArray(Charsets.UTF_8)
        try {
            val conn = openConnection(endpoint, "PUT").apply {
                setRequestProperty("Authorization", "Bearer $key")
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                doOutput = true
                setFixedLengthStreamingMode(bytes.size)
            }
            try {
                conn.outputStream.use { it.write(bytes) }
                val status = conn.responseCode
                val body = readBody(conn, status)
                if (status in 200..299) {
                    val version = runCatching {
                        json.parseToJsonElement(body).jsonObject["version"]?.jsonPrimitive?.intOrNull
                    }.getOrNull()
                    CloudResult.Success(version, version = version)
                } else {
                    CloudResult.Error(formatHttpError(status, body, isWrite = true), status)
                }
            } finally {
                conn.disconnect()
            }
        } catch (e: Exception) {
            mapNetworkError(e)
        }
    }

    suspend fun fetchRevengeArcs(
        workerUrl: String,
        leagueCode: String
    ): CloudResult<List<RevengeArcMatch>> = withContext(Dispatchers.IO) {
        val base = workerUrl.trim().trimEnd('/')
        val code = leagueCode.trim()
        if (base.isBlank() || code.isBlank()) {
            return@withContext CloudResult.Error(CloudSyncUiState.STATUS_OFFLINE_LOCAL, isOffline = true)
        }
        val endpoint = "$base/revenge/${URLEncoder.encode(code, "UTF-8")}"
        try {
            val conn = openConnection(endpoint, "GET")
            try {
                val status = conn.responseCode
                val body = readBody(conn, status)
                if (status in 200..299) {
                    if (body.isBlank()) return@withContext CloudResult.Success(emptyList())
                    val elem = json.parseToJsonElement(body)
                    val arr: JsonArray = when {
                        elem is JsonArray -> elem
                        elem is JsonObject -> (elem["arcs"] ?: elem["revengeArcs"] ?: elem["items"]) as? JsonArray ?: JsonArray(emptyList())
                        else -> JsonArray(emptyList())
                    }
                    val list = arr.mapNotNull { item ->
                        runCatching { json.decodeFromString<RevengeArcMatch>(item.toString()) }.getOrNull()
                    }
                    CloudResult.Success(list)
                } else if (status == 404) {
                    CloudResult.Success(emptyList())
                } else {
                    CloudResult.Error(formatHttpError(status, body, isWrite = false), status)
                }
            } finally {
                conn.disconnect()
            }
        } catch (e: Exception) {
            mapNetworkError(e)
        }
    }

    suspend fun upsertRevengeArc(
        workerUrl: String,
        leagueCode: String,
        adminWriteKey: String,
        arc: RevengeArcMatch
    ): CloudResult<Unit> = withContext(Dispatchers.IO) {
        val base = workerUrl.trim().trimEnd('/')
        val code = leagueCode.trim()
        val key = adminWriteKey.trim()
        if (base.isBlank() || code.isBlank() || key.isBlank()) {
            return@withContext CloudResult.Error(CloudSyncUiState.STATUS_OFFLINE_LOCAL, isOffline = true)
        }
        val endpoint = "$base/revenge/${URLEncoder.encode(code, "UTF-8")}"
        val bytes = json.encodeToString(arc).toByteArray(Charsets.UTF_8)
        try {
            val conn = openConnection(endpoint, "POST").apply {
                setRequestProperty("Authorization", "Bearer $key")
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                doOutput = true
                setFixedLengthStreamingMode(bytes.size)
            }
            try {
                conn.outputStream.use { it.write(bytes) }
                val status = conn.responseCode
                val body = readBody(conn, status)
                if (status in 200..299) {
                    CloudResult.Success(Unit)
                } else {
                    CloudResult.Error(formatHttpError(status, body, isWrite = true), status)
                }
            } finally {
                conn.disconnect()
            }
        } catch (e: Exception) {
            mapNetworkError(e)
        }
    }

    private fun openConnection(url: String, method: String): HttpURLConnection {
        return (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 8000
            readTimeout = 12000
            useCaches = false
            setRequestProperty("Accept", "application/json")
        }
    }

    private fun readBody(conn: HttpURLConnection, status: Int): String {
        val stream = if (status in 200..299) conn.inputStream else conn.errorStream
        return stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
    }

    private fun formatHttpError(status: Int, body: String, isWrite: Boolean): String {
        val snippet = body.trim().take(120)
        return when {
            status == 401 -> "Invalid Host Write Key (HTTP 401)"
            status == 409 && isWrite -> "Conflict (HTTP 409): Cloud has newer history — pull before pushing"
            status == 404 -> "Not found on worker (HTTP 404) — check URL & League Code"
            snippet.isNotBlank() -> "HTTP $status: $snippet"
            else -> "Cloud sync failed (HTTP $status)"
        }
    }

    private fun mapNetworkError(e: Exception): CloudResult.Error = when (e) {
        is UnknownHostException, is SocketTimeoutException, is IOException ->
            CloudResult.Error(CloudSyncUiState.STATUS_OFFLINE_LOCAL, isOffline = true)
        else -> CloudResult.Error(e.message?.take(100) ?: "Cloud sync error")
    }

    companion object {
        private const val PREFS_NAME = "eightbpl_cloud_sync"
        private const val KEY_WORKER_URL = "worker_url"
        private const val KEY_LEAGUE_CODE = "league_code"
        private const val KEY_ADMIN_WRITE_KEY = "admin_write_key"

        /**
         * Unwraps single- or double-wrapped `{ "payload": ... }` JSON envelopes until
         * the underlying AppData object (containing `leaderboard`/`history`) is reached.
         */
        fun unwrapPayloadJson(raw: String, json: Json = Json { ignoreUnknownKeys = true }): String {
            var current = raw.trim()
            repeat(5) {
                val obj = runCatching { json.parseToJsonElement(current) as? JsonObject }.getOrNull() ?: return current
                val hasAppDataKeys = "leaderboard" in obj || "history" in obj || "schemaVersion" in obj
                if (hasAppDataKeys) return current
                val nested = obj["payload"] ?: return current
                current = if (nested is JsonPrimitive && nested.isString) {
                    nested.content.trim()
                } else {
                    nested.toString()
                }
            }
            return current
        }
    }
}
