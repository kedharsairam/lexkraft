package com.kedharsairam.lexkraft.core.content

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * The course asset, generated from `content/<language>/unit-*.md` by
 * `tools/build_units.py`. The markdown stays the authored artefact; this model
 * is only a lossless view of it (paragraphs, tables, lists, quotes), so a claim
 * can always be checked back against the file it came from.
 */
@Serializable
data class CourseDoc(
    val language: String,
    val locale: String,
    val units: List<UnitDoc>,
)

@Serializable
data class UnitDoc(
    val id: String,
    val number: Int,
    val language: String,
    val title: String,
    val station: String,
    val totalUnits: Int,
    val targetMinutes: String,
    val entries: String,
    val meta: String,
    val provenance: List<String>,
    val leaves: List<LeafDoc>,
    val vocabulary: List<Block>,
    val limits: List<Block>,
)

@Serializable
data class LeafDoc(
    val index: Int,
    val label: String,
    val title: String,
    val blocks: List<Block>,
)

@Serializable
sealed class Block

@Serializable
@SerialName("para")
data class ParaBlock(val text: String) : Block()

@Serializable
@SerialName("table")
data class TableBlock(
    val header: List<String>,
    val rows: List<List<String>>,
    /** Drill tables: the answer column is hidden until tapped. */
    val maskLast: Boolean = false,
    /** Sound tables: tapping the first column speaks it. */
    val speakFirst: Boolean = false,
    /** Text leaf: rows are speaker turns and the second column is the target line. */
    val dialog: Boolean = false,
) : Block()

@Serializable
@SerialName("list")
data class ListBlock(
    val ordered: Boolean,
    val items: List<String>,
) : Block()

@Serializable
@SerialName("quote")
data class QuoteBlock(
    val text: String,
    /** Answer behind a "Show answer" button (Drill, Write). */
    val reveal: Boolean = false,
    /** The listening text, hidden until "Show transcript". */
    val transcript: Boolean = false,
) : Block()
