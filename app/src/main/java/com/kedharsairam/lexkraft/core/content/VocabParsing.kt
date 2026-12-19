package com.kedharsairam.lexkraft.core.content

/**
 * Vocabulary counting, shared by the Words screen and the reading meter.
 * Pure functions over the course model, no Android, no Compose, so the
 * meter's "forms known" pricing is unit-testable like the coverage engine.
 */

/** One vocabulary group as printed in a unit's list: heading + spoken items. */
data class VocabGroup(val heading: String, val items: List<String>)

/**
 * Parses the vocabulary paragraphs ("**Heading**: word · word, -e · ...")
 * into speakable rows. Audit-only lines (reused lists, proper names, forms
 * already counted with their entries) are skipped, they are not vocabulary
 * to learn. Plural notation after a comma ("der Tag, -e") is stripped, so
 * the learner hears the word itself.
 */
fun parseVocabGroups(blocks: List<Block>): List<VocabGroup> {
    val out = mutableListOf<VocabGroup>()
    for (block in blocks) {
        val text = (block as? ParaBlock)?.text?.trim() ?: continue
        val match = Regex("^\\*\\*(.+?)\\*\\*:?\\s*(.*)$", RegexOption.DOT_MATCHES_ALL).find(text)
        val heading = match?.groupValues?.get(1)?.trim()?.replace("`", "") ?: ""
        val rest = match?.groupValues?.get(2)?.trim()?.takeIf { it.isNotEmpty() } ?: text
        val skip = heading.startsWith("Reused from") ||
            heading.startsWith("Proper names") ||
            heading.contains("listed for the audit") ||
            heading.contains("already counted") ||
            heading.contains("not extra entries") ||
            heading.startsWith("Sound examples") ||
            heading.startsWith("Sound and spelling examples")
        if (skip) continue
        val items = rest.split("·").map { cleanVocabItem(it) }.filter { it.isNotBlank() }
        if (items.isNotEmpty()) out.add(VocabGroup(heading, items))
    }
    return out
}

private fun cleanVocabItem(raw: String): String {
    var s = raw.replace(Regex("\\*\\([^)]*\\)\\*|\\([^)]*\\)"), "").replace("`", "").trim().trim('*').trim()
    val comma = s.indexOf(',')
    if (comma > 0) {
        val tail = s.substring(comma + 1).trim()
        // Plural notation ("der Tag, -e ...") and explanatory glosses
        // ("die Stadt, the city") are not part of the word itself: the
        // row shows and speaks the word alone, so both suffix shapes go.
        val isPluralTail =
            tail.startsWith("-") || tail.startsWith("¨") || tail.matches(Regex("^[¨\\-]?\\w{0,3}$"))
        if (isPluralTail || tail.contains(' ')) {
            s = s.substring(0, comma).trim()
        }
    }
    return s.trim()
}

/**
 * Forms the learner is credited with: every parsed vocabulary item of
 * units whose leaves are ALL marked done. Keys are "<unitId>:<leafIndex>"
 * (1-based), matching ProgressStore.
 */
fun formsInFinishedUnits(course: CourseDoc, done: Set<String>): Int =
    course.units
        .filter { unit -> (1..unit.leaves.size).all { done.contains("${unit.id}:$it") } }
        .sumOf { unit -> parseVocabGroups(unit.vocabulary).sumOf { it.items.size } }
