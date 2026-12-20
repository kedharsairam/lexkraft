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
import com.kedharsairam.lexkraft.ui.theme.LocalInstrument
import com.kedharsairam.lexkraft.ui.theme.Space

private data class CompanionLine(
    val episode: String,
    val german: String,
    val english: String,
)

/**
 * Companion messages: every line your companion speaks in the
 * story, gathered into one timeline. Lines come from the bundled
 * course dialogues, so the thread always matches the episodes.
 * Tap a line to hear it in your companion's cast voice.
 */
@Composable
fun CompanionScreen(course: CourseDoc, speaker: Speaker?, onBack: () -> Unit) {
    val t = LocalInstrument.current
    val lines = remember(course) {
        buildList {
            course.units.forEach { unit ->
                unit.leaves.forEach { leaf ->
                    leaf.blocks.filterIsInstance<TableBlock>().forEach { block ->
                        if (!block.dialog) return@forEach
                        val hasSpeakerCol = block.header.firstOrNull()?.isBlank() == true
                        if (!hasSpeakerCol) return@forEach
                        block.rows.forEach { row ->
                            val label = row.getOrNull(0)?.trim().orEmpty()
                            val key = speaker?.keyForLabel(label) ?: Speaker.castKey(label)
                            if (key != "Companion") return@forEach
                            val german = row.getOrNull(1)?.trim().orEmpty()
                                .replace("`", "").replace("**", "")
                            val english = row.getOrNull(2)?.trim().orEmpty()
                                .replace("`", "").replace("**", "")
                            if (german.isNotBlank()) {
                                add(
                                    CompanionLine(
                                        episode = "Episode ${unit.number} · ${unit.title}",
                                        german = german,
                                        english = english,
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    var query by remember { mutableStateOf("") }
    val shown = remember(lines, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) lines else lines.filter {
            it.german.lowercase().contains(q) || it.english.lowercase().contains(q)
        }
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
            text = "YOUR COMPANION, IN ORDER",
            color = t.accent1,
            fontSize = 12.sp,
            letterSpacing = 1.4.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "Companion messages",
            color = t.ink,
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.5).sp,
            modifier = Modifier.padding(top = 6.dp),
        )
        Text(
            text = "Every line your companion says in the story, gathered into one thread. Tap a line to hear it.",
            color = t.inkMuted,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            modifier = Modifier.padding(top = 6.dp),
        )
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Search messages") },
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
            text = "${shown.size} of ${lines.size} messages",
            color = t.inkMuted,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp,
        )
        Spacer(Modifier.height(10.dp))
        if (shown.isEmpty()) {
            Text(
                text = "No companion messages match that search yet.",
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
                items(shown, key = { it.episode + it.german }) { line ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(t.card)
                            .border(1.dp, t.rule, RoundedCornerShape(16.dp))
                            .clickable { speaker?.speakAs("Companion", line.german) }
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                    ) {
                        Text(line.german, color = t.ink, fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, lineHeight = 21.sp)
                        if (line.english.isNotBlank()) {
                            Text(
                                line.english,
                                color = t.inkMuted,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(top = 3.dp),
                            )
                        }
                        Text(
                            line.episode,
                            color = t.accent1,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 5.dp),
                        )
                    }
                }
            }
        }
    }
}
