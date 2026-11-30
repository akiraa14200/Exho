package com.exho.music.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * iTunes is used as a metadata catalogue and preview provider.
 * Its previewUrl is a short preview, not a full-track streaming entitlement.
 */
class ITunesCatalog {
    suspend fun search(query: String, limit: Int = 30): List<MusicTrack> =
        withContext(Dispatchers.IO) {
            val cleaned = query.trim()
            if (cleaned.isEmpty()) return@withContext emptyList()

            val encoded = URLEncoder.encode(cleaned, "UTF-8")
            val url = URL("https://itunes.apple.com/search?term=$encoded&entity=song&limit=${limit.coerceIn(1, 50)}")
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 12_000
                setRequestProperty("Accept", "application/json")
            }

            try {
                val responseCode = connection.responseCode
                if (responseCode !in 200..299) {
                    throw IllegalStateException("Catalogue request failed ($responseCode)")
                }
                val body = connection.inputStream.bufferedReader().use { it.readText() }
                val results = JSONObject(body).optJSONArray("results") ?: return@withContext emptyList()
                buildList {
                    for (index in 0 until results.length()) {
                        val item = results.optJSONObject(index) ?: continue
                        val trackId = item.optLong("trackId", -1L)
                        val title = item.optString("trackName").trim()
                        if (trackId <= 0L || title.isBlank()) continue
                        val preview = item.optString("previewUrl").takeIf { it.startsWith("https://") || it.startsWith("http://") }.orEmpty()
                        val artwork = item.optString("artworkUrl100")
                            .replace("100x100bb", "600x600bb")
                        add(
                            MusicTrack(
                                id = "itunes:$trackId",
                                title = title,
                                artist = item.optString("artistName", "Unknown artist"),
                                album = item.optString("collectionName"),
                                artworkUrl = artwork,
                                playableUrl = preview,
                                pageUrl = item.optString("trackViewUrl"),
                                durationMs = item.optLong("trackTimeMillis", 0L),
                                provider = "itunes",
                                previewOnly = preview.isNotBlank(),
                                isLocal = false
                            )
                        )
                    }
                }
            } finally {
                connection.disconnect()
            }
        }
}
