package com.kedharsairam.lexkraft.core.content

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * The bundled course asset is the product. These tests pin its shape to the
 * model so a builder change that drops a field, renumbers leaves, or breaks
 * a block type fails here instead of on a learner's phone.
 */
class CourseModelTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `bundled German course decodes with 48 episodes of variable leaves`() {
        val doc = json.decodeFromString(
            CourseDoc.serializer(),
            File("src/main/assets/course/german.json").readText(),
        )
        assertEquals("German", doc.language)
        assertTrue(doc.locale.startsWith("de"))
        assertEquals(60, doc.units.size)
        for (unit in doc.units) {
            assertTrue("unit ${unit.id} leaves", unit.leaves.size in 5..10)
            assertEquals((1..unit.leaves.size).toList(), unit.leaves.map { it.index })
            assertEquals(60, unit.totalUnits)
            assertTrue("unit ${unit.id} has vocabulary", unit.vocabulary.isNotEmpty())
        }
        assertEquals((1..60).toList(), doc.units.map { it.number })
        assertEquals("Ankunft", doc.units.first().title)
        assertEquals("A1", doc.units.first().station)
    }

    @Test
    fun `bundled Spanish pilot decodes with one episode`() {
        val doc = json.decodeFromString(
            CourseDoc.serializer(),
            File("src/main/assets/course/spanish.json").readText(),
        )
        assertEquals("Spanish", doc.language)
        assertTrue(doc.locale.startsWith("es"))
        assertEquals(1, doc.units.size)
        assertEquals(1, doc.units.first().number)
    }

    @Test
    fun `block defaults match the authored markdown flags`() {
        val doc = json.decodeFromString(
            CourseDoc.serializer(),
            File("src/main/assets/course/german.json").readText(),
        )
        var tables = 0
        var masked = 0
        var dialogs = 0
        for (unit in doc.units) for (leaf in unit.leaves) for (block in leaf.blocks) {
            if (block is TableBlock) {
                tables++
                if (block.maskLast) masked++
                if (block.dialog) dialogs++
            }
        }
        // The pilot episodes carry scene/drill tables; an all-default parse
        // would mean the flags stopped surviving the builder.
        assertTrue("tables=$tables", tables > 10)
        assertTrue("masked=$masked", masked > 0)
        assertTrue("dialogs=$dialogs", dialogs > 0)
    }
}
