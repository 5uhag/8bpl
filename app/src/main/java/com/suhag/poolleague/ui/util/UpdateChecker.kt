package com.suhag.poolleague.ui.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL

@Serializable
private data class GitHubRelease(
    @SerialName("tag_name") val tagName: String = "",
    @SerialName("html_url") val htmlUrl: String = ""
)

sealed class UpdateCheckResult {
    data class UpdateAvailable(val latestVersion: String, val releaseUrl: String) : UpdateCheckResult()
    data class UpToDate(val currentVersion: String) : UpdateCheckResult()
    data class Failed(val message: String) : UpdateCheckResult()
}

object UpdateChecker {
    private const val RELEASES_API = "https://api.github.com/repos/5uhag/8bpl/releases/latest"
    private const val FALLBACK_URL = "https://github.com/5uhag/8bpl/releases"

    private val json = Json {
        ignoreUnknownKeys = true
    }

    suspend fun checkLatestRelease(currentVersionName: String): UpdateCheckResult =
        withContext(Dispatchers.IO) {
            runCatching {
                val conn = (URL(RELEASES_API).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 5000
                    readTimeout = 5000
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("User-Agent", "8BPL-Android/$currentVersionName")
                }
                try {
                    val code = conn.responseCode
                    if (code == 404) {
                        return@withContext UpdateCheckResult.UpToDate(currentVersionName)
                    }
                    if (code !in 200..299) {
                        return@withContext UpdateCheckResult.Failed("GitHub returned HTTP $code")
                    }
                    val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                    val release = json.decodeFromString<GitHubRelease>(body)
                    val latestClean = release.tagName.trim().removePrefix("v").removePrefix("V")
                    val currentClean = currentVersionName.trim().removePrefix("v").removePrefix("V")
                    if (latestClean.isBlank()) {
                        return@withContext UpdateCheckResult.UpToDate(currentVersionName)
                    }
                    if (isVersionNewer(latestClean, currentClean)) {
                        UpdateCheckResult.UpdateAvailable(
                            latestVersion = latestClean,
                            releaseUrl = release.htmlUrl.ifBlank { FALLBACK_URL }
                        )
                    } else {
                        UpdateCheckResult.UpToDate(currentVersionName)
                    }
                } finally {
                    conn.disconnect()
                }
            }.getOrElse { err ->
                UpdateCheckResult.Failed(
                    if (err is java.net.UnknownHostException || err is java.net.SocketTimeoutException) {
                        "Offline or timed out checking updates"
                    } else {
                        err.message ?: "Could not check for updates"
                    }
                )
            }
        }

    private fun isVersionNewer(latest: String, current: String): Boolean {
        val lParts = latest.split('.').map { it.takeWhile(Char::isDigit).toIntOrNull() ?: 0 }
        val cParts = current.split('.').map { it.takeWhile(Char::isDigit).toIntOrNull() ?: 0 }
        val maxLen = maxOf(lParts.size, cParts.size)
        for (i in 0 until maxLen) {
            val l = lParts.getOrElse(i) { 0 }
            val c = cParts.getOrElse(i) { 0 }
            if (l > c) return true
            if (l < c) return false
        }
        return false
    }
}
