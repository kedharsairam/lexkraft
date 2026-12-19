package com.kedharsairam.lexkraft.core.update

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/** The latest published release, as reported by the GitHub API. */
data class LatestRelease(val tag: String, val htmlUrl: String)

/**
 * User-triggered update check against the public GitHub releases API.
 * This is the app's only network use: the course, meter and voice all
 * work fully offline, and nothing here runs unless the learner taps
 * Check for updates in Settings > About.
 */
object UpdateChecker {
    private const val LATEST_RELEASE_URL =
        "https://api.github.com/repos/kedharsairam/lexkraft/releases/latest"

    suspend fun fetchLatest(): Result<LatestRelease> = withContext(Dispatchers.IO) {
        runCatching {
            val connection = (URL(LATEST_RELEASE_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "LexKraft-Android")
            }
            try {
                if (connection.responseCode !in 200..299) {
                    throw IOException("HTTP ${connection.responseCode}")
                }
                val json = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
                LatestRelease(
                    tag = json.optString("tag_name"),
                    htmlUrl = json.optString("html_url"),
                )
            } finally {
                connection.disconnect()
            }
        }
    }
}

/**
 * True when [latestTag] (e.g. "v0.2.0") is newer than [currentVersion]
 * (e.g. "0.1.0"). Numeric dot segments compared left to right, missing
 * segments count as zero, non-numeric suffixes are ignored.
 */
fun isNewerVersion(latestTag: String, currentVersion: String): Boolean {
    fun parts(version: String): List<Int> =
        version.removePrefix("v").trim().split(".").map { segment ->
            segment.takeWhile { it.isDigit() }.toIntOrNull() ?: 0
        }

    val latest = parts(latestTag)
    val current = parts(currentVersion)
    for (i in 0 until maxOf(latest.size, current.size)) {
        val l = latest.getOrElse(i) { 0 }
        val c = current.getOrElse(i) { 0 }
        if (l != c) return l > c
    }
    return false
}
