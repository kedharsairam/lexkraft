package com.kedharsairam.lexkraft.core.content

import android.content.res.AssetManager
import kotlinx.serialization.json.Json

/** Reads the bundled course asset. No network, no disk writes, no failure path hidden. */
object CourseRepository {
    private val json = Json { ignoreUnknownKeys = true }

    fun load(assets: AssetManager, fileName: String = "german.json"): CourseDoc {
        val raw = assets.open("course/$fileName").bufferedReader(Charsets.UTF_8).use { it.readText() }
        return json.decodeFromString(CourseDoc.serializer(), raw)
    }
}
