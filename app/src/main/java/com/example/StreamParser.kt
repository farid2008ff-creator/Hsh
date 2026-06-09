package com.example

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException

object StreamParser {
    private val client = OkHttpClient()

    suspend fun fetchAndParseStreams(url: String): List<MediaItemData> = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(url)
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw IOException("Unexpected code $response")
                val responseBody = response.body?.string() ?: ""
                return@withContext parseM3u(responseBody)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }

    private fun parseM3u(content: String): List<MediaItemData> {
        val items = mutableListOf<MediaItemData>()
        val lines = content.lines().map { it.trim() }.filter { it.isNotEmpty() }
        var currentTitle = ""
        var currentLogoUrl: String? = null

        var i = 0
        while (i < lines.size) {
            val line = lines[i]
            if (line.startsWith("#EXTINF:")) {
                currentLogoUrl = findAttributeValue(line, "tvg-url")
                    ?: findAttributeValue(line, "tvg-logo")
                    ?: findAttributeValue(line, "logo")

                val commaIndex = line.lastIndexOf(',')
                currentTitle = if (commaIndex != -1 && commaIndex < line.length - 1) {
                    line.substring(commaIndex + 1).trim()
                } else {
                    "Naməlum Səsləndirmə"
                }
            } else if (!line.startsWith("#")) {
                if (currentTitle.isNotEmpty()) {
                    items.add(
                        MediaItemData(
                            title = currentTitle,
                            streamUrl = line,
                            logoUrl = currentLogoUrl
                        )
                    )
                    currentTitle = ""
                    currentLogoUrl = null
                }
            }
            i++
        }
        return items
    }

    private fun findAttributeValue(line: String, attributeName: String): String? {
        val patterns = listOf(
            "$attributeName=\"([^\"]+)\"",
            "$attributeName=([\\S]+)"
        )
        for (pattern in patterns) {
            val regex = Regex(pattern, RegexOption.IGNORE_CASE)
            val matchResult = regex.find(line)
            if (matchResult != null) {
                return matchResult.groupValues[1]
            }
        }
        return null
    }
}
