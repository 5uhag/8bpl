package com.suhag.poolleague.data

import android.content.Context
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

class LeagueStorage(private val context: Context) {

    private val storageFile: File
        get() = File(context.filesDir, FILE_NAME)

    val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
        coerceInputValues = true
    }

    fun loadSync(): AppData {
        return try {
            val file = storageFile
            if (!file.exists()) return AppData()
            val text = file.readText(Charsets.UTF_8)
            if (text.isBlank()) AppData() else json.decodeFromString<AppData>(text)
        } catch (_: Exception) {
            AppData()
        }
    }

    @Synchronized
    fun saveBlocking(data: AppData) {
        try {
            val encoded = json.encodeToString(data)
            val tmp = File(context.filesDir, "$FILE_NAME.tmp")
            tmp.writeText(encoded, Charsets.UTF_8)
            if (storageFile.exists()) {
                storageFile.delete()
            }
            if (!tmp.renameTo(storageFile)) {
                storageFile.writeText(encoded, Charsets.UTF_8)
                tmp.delete()
            }
        } catch (_: Exception) {
            // Best-effort local persistence
        }
    }

    fun encodeBackup(data: AppData): String = json.encodeToString(data)

    fun decodeBackup(raw: String): Result<AppData> = runCatching {
        val parsed = json.decodeFromString<AppData>(raw.trim())
        // Basic sanity normalization
        parsed.copy(schemaVersion = 1)
    }

    companion object {
        private const val FILE_NAME = "pool_league_data.json"
    }
}
