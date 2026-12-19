package com.kedharsairam.lexkraft.core.content

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * The meter's "forms known" pricing rests entirely on this parser: if a
 * heading convention changes in the builder, or a skip rule stops
 * skipping audit lines, the number moves silently. Pin the conventions.
 */
class VocabParsingTest {

    private fun unit(
        id: String,
        leafCount: Int,
        vocabulary: List<Block>,
    ) = UnitDoc(
        id = id,
        number = id.removePrefix("unit-").toInt(),
        language = "German",
        title = "T",
        station = "A1",
        totalUnits = 60,
        targetMinutes = "40",
        entries = "",
        meta = "",
        provenance = emptyList(),
        leaves = (1..leafCount).map { LeafDoc(it, "L$it", "T$it", emptyList()) },
        vocabulary = vocabulary,
        limits = emptyList(),
    )

    @Test
    fun `parser strips plural notation and gloss suffixes`() {
        val groups = parseVocabGroups(
            listOf(ParaBlock("**Core words**: der Tag, -e · gehen · die Stadt, the city"))
        )
        assertEquals(1, groups.size)
        assertEquals("Core words", groups[0].heading)
        assertEquals(listOf("der Tag", "gehen", "die Stadt"), groups[0].items)
    }

    @Test
    fun `audit-only headings and non-paragraph blocks are skipped`() {
        val groups = parseVocabGroups(
            listOf(
                ParaBlock("**Reused from unit 1**: foo · bar"),
                ParaBlock("**Proper names in this unit**: Anna · Weber"),
                TableBlock(header = listOf("German"), rows = listOf(listOf("Hund"))),
                ParaBlock("**Verbs**: laufen · schwimmen"),
            )
        )
        assertEquals(listOf("Verbs"), groups.map { it.heading })
        assertEquals(listOf("laufen", "schwimmen"), groups[0].items)
    }

    @Test
    fun `forms count only units with every leaf done`() {
        val course = CourseDoc(
            language = "German",
            locale = "de",
            units = listOf(
                unit(
                    "unit-01", 2,
                    listOf(ParaBlock("**Core**: eins · zwei · drei")),
                ),
                unit(
                    "unit-02", 1,
                    listOf(ParaBlock("**More**: vier · fünf")),
                ),
            ),
        )
        // Nothing done.
        assertEquals(0, formsInFinishedUnits(course, emptySet()))
        // Unit 1 half done: not credited yet.
        assertEquals(0, formsInFinishedUnits(course, setOf("unit-01:1")))
        // Unit 1 complete: its 3 forms count; unit 2 untouched.
        assertEquals(3, formsInFinishedUnits(course, setOf("unit-01:1", "unit-01:2")))
        // Both complete.
        assertEquals(
            5,
            formsInFinishedUnits(course, setOf("unit-01:1", "unit-01:2", "unit-02:1")),
        )
    }
}
