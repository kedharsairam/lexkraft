package com.kedharsairam.lexkraft.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kedharsairam.lexkraft.audio.Speaker
import com.kedharsairam.lexkraft.core.content.CourseDoc
import com.kedharsairam.lexkraft.core.content.TableBlock
import com.kedharsairam.lexkraft.core.content.parseVocabGroups
import com.kedharsairam.lexkraft.ui.theme.LocalInstrument
import com.kedharsairam.lexkraft.ui.theme.Space

private data class DictEntry(
    val term: String,
    val heading: String,
    val episode: String,
    val exampleGerman: String,
    val exampleEnglish: String,
)

/**
 * Word dictionary built from the course itself: every vocabulary
 * term the story teaches, the episode that taught it, and the first
 * story line that uses it, with its English meaning. Search offline,
 * tap a term to hear it.
 */
@Composable
fun DictionaryScreen(
    course: CourseDoc,
    speaker: Speaker?,
    onBack: () -> Unit,
    schedule: Map<String, com.kedharsairam.lexkraft.core.progress.ReviewState> = emptyMap(),
) {
    val t = LocalInstrument.current
    val entries = remember(course) {
        val pairs = buildList {
            course.units.forEach { unit ->
                unit.leaves.forEach { leaf ->
                    leaf.blocks.filterIsInstance<TableBlock>().forEach { block ->
                        if (!block.dialog) return@forEach
                        val hasSpeakerCol = block.header.firstOrNull()?.isBlank() == true
                        val targetCol = if (hasSpeakerCol) 1 else 0
                        val glossCol = if (hasSpeakerCol) 2 else 1
                        block.rows.forEach { row ->
                            val german = row.getOrNull(targetCol)?.trim().orEmpty()
                                .replace("`", "").replace("**", "")
                            val english = row.getOrNull(glossCol)?.trim().orEmpty()
                                .replace("`", "").replace("**", "")
                            if (german.isNotBlank()) add(german to english)
                        }
                    }
                }
            }
        }
        val articles = setOf("der", "die", "das", "den", "dem", "des", "ein", "eine", "einen", "einem", "einer")
        val seen = linkedMapOf<String, DictEntry>()
        course.units.forEach { unit ->
            parseVocabGroups(unit.vocabulary).forEach { group ->
                group.items.forEach { term ->
                    if (term in seen) return@forEach
                    val core = term.split(' ').dropWhile { it.lowercase() in articles }.joinToString(" ")
                        .ifBlank { term }
                    val example = if (core.length >= 3) {
                        pairs.firstOrNull { it.first.lowercase().contains(core.lowercase()) }
                    } else {
                        null
                    }
                    seen[term] = DictEntry(
                        term = term,
                        heading = group.heading,
                        episode = "Episode ${unit.number}",
                        exampleGerman = example?.first.orEmpty(),
                        exampleEnglish = example?.second.orEmpty(),
                    )
                }
            }
        }
        seen.values.toList()
    }
    var query by remember { mutableStateOf("") }
    val shown = remember(entries, query) {
        val q = query.trim().lowercase()
        val filtered = if (q.isEmpty()) entries else entries.filter {
            it.term.lowercase().contains(q) || it.heading.lowercase().contains(q)
        }
        filtered.take(250)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(t.paper)
            .systemBarsPadding()
            .padding(horizontal = Space.s20),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp)
                .clickable { onBack() }
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("‹", color = t.ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.padding(horizontal = 4.dp))
            Text("Settings", color = t.accent1, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = "WORDS YOUR STORY TAUGHT",
            color = t.accent1,
            fontSize = 12.sp,
            letterSpacing = 1.4.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "Word dictionary",
            color = t.ink,
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.5).sp,
            modifier = Modifier.padding(top = 6.dp),
        )
        Text(
            text = "Every word in your course vocabulary, with the episode that taught it and a story line that uses it. Tap a word to hear it.",
            color = t.inkMuted,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            modifier = Modifier.padding(top = 6.dp),
        )
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Search German words") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = t.accent1,
                unfocusedBorderColor = t.rule,
                focusedTextColor = t.ink,
                unfocusedTextColor = t.ink,
                focusedLabelColor = t.accent1,
                unfocusedLabelColor = t.inkMuted,
                focusedContainerColor = t.card,
                unfocusedContainerColor = t.card,
            ),
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = if (query.isBlank()) {
                "${entries.size} words in your course"
            } else {
                "${shown.size} matches"
            },
            color = t.inkMuted,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp,
        )
        Spacer(Modifier.height(10.dp))
        if (shown.isEmpty()) {
            Text(
                text = "No course words match that search yet.",
                color = t.inkMuted,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 96.dp),
            ) {
                items(shown, key = { it.term + it.episode }) { entry ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(t.card)
                            .border(1.dp, t.rule, RoundedCornerShape(16.dp))
                            .clickable { speaker?.speak(entry.term) }
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                    ) {
                        Text(entry.term, color = t.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(
                            listOf(entry.episode, entry.heading).filter { it.isNotBlank() }.joinToString(" · "),
                            color = t.accent1,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 3.dp),
                        )
                        val reviewState = schedule[entry.term]
                        val dueLabel = when {
                            reviewState == null -> "New"
                            reviewState.dueMs <= System.currentTimeMillis() -> "Due today"
                            reviewState.dueMs - System.currentTimeMillis() < 24L * 60 * 60 * 1000L -> "Later today"
                            else -> {
                                val days = (reviewState.dueMs - System.currentTimeMillis()) / (24L * 60 * 60 * 1000L)
                                if (days == 1L) "In 1 day" else "In $days days"
                            }
                        }
                        Text(
                            text = dueLabel,
                            color = if (reviewState == null) t.inkMuted else t.accent1,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 3.dp),
                        )
                        if (entry.exampleGerman.isNotBlank()) {
                            Text(
                                entry.exampleGerman,
                                color = t.inkMuted,
                                fontSize = 13.5.sp,
                                lineHeight = 18.sp,
                                modifier = Modifier.padding(top = 5.dp),
                            )
                            if (entry.exampleEnglish.isNotBlank()) {
                                Text(
                                    entry.exampleEnglish,
                                    color = t.inkMuted,
                                    fontSize = 12.5.sp,
                                    lineHeight = 17.sp,
                                    modifier = Modifier.padding(top = 2.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
