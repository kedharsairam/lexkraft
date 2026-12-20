package com.kedharsairam.lexkraft.core.content

import android.content.res.AssetManager
import com.kedharsairam.lexkraft.core.creator.CreatorProfile
import kotlinx.serialization.json.Json

/** Reads the bundled course asset. No network, no disk writes, no failure path hidden. */
object CourseRepository {
    private val json = Json { ignoreUnknownKeys = true }

    fun load(
        assets: AssetManager,
        fileName: String = "german.json",
        profile: CreatorProfile? = null,
    ): CourseDoc {
        val raw = assets.open("course/$fileName").bufferedReader(Charsets.UTF_8).use { it.readText() }
        val doc = json.decodeFromString(CourseDoc.serializer(), raw)
        return if (profile == null) doc else doc.withProfile(profile)
    }

    /**
     * Resolves story placeholders ({name}, {city}, {origin}, {companion})
     * from the learner's character profile. Applied to every authored
     * string so episode markdown stays readable and auditable.
     */
    private fun CourseDoc.withProfile(profile: CreatorProfile): CourseDoc {
        val subs = mapOf(
            "{name}" to profile.name,
            "{city}" to profile.city,
            "{origin}" to profile.origin,
            "{companion}" to profile.companionName,
        )
        fun String.sub(): String = subs.entries.fold(this) { acc, (k, v) -> acc.replace(k, v) }
        fun Block.sub(): Block = when (this) {
            is ParaBlock -> copy(text = text.sub())
            is QuoteBlock -> copy(text = text.sub())
            is ListBlock -> copy(items = items.map { it.sub() })
            is TableBlock -> copy(
                header = header.map { it.sub() },
                rows = rows.map { row -> row.map { it.sub() } },
            )
        }
        return copy(
            units = units.map { unit ->
                unit.copy(
                    title = unit.title.sub(),
                    leaves = unit.leaves.map { leaf ->
                        leaf.copy(title = leaf.title.sub(), blocks = leaf.blocks.map { it.sub() })
                    },
                    vocabulary = unit.vocabulary.map { it.sub() },
                    limits = unit.limits.map { it.sub() },
                )
            },
        )
    }
}
