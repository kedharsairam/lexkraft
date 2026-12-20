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
import com.kedharsairam.lexkraft.core.content.ParaBlock
import com.kedharsairam.lexkraft.core.content.TableBlock
import com.kedharsairam.lexkraft.ui.theme.LocalInstrument
import com.kedharsairam.lexkraft.ui.theme.Space

private data class PatternEntry(
    val title: String,
    val pattern: String,
    val episode: String,
    val examples: List<Pair<String, String>>,
)

/**
 * Pattern shelf: the one pattern each episode teaches, collected
 * from the Notice leaves. Search the patterns and examples, tap a
 * German line to hear it. Everything comes from the bundled course.
 */
@Composable
fun PatternShelfScreen(course: CourseDoc, speaker: Speaker?, onBack: () -> Unit) {
    val t = LocalInstrument.current
    val entries = remember(course) {
        buildList {
            course.units.forEach { unit ->
                unit.leaves.filter { it.label == "Notice" }.forEach { leaf ->
                    val headingPara = leaf.blocks.filterIsInstance<ParaBlock>().firstOrNull()
                    val rawHead = headingPara?.text.orEmpty().replace("**", "")
                    val codeMatch = Regex("`([^`]+)`").find(rawHead)
                    val pattern = codeMatch?.groupValues?.get(1)?.trim().orEmpty()
                    val title = rawHead.substringBefore("`").trim().trimEnd(':').trim()
                        .ifBlank { "Episode ${unit.number} pattern" }
                    val examples = buildList {
                        leaf.blocks.filterIsInstance<TableBlock>().forEach { block ->
                            block.rows.forEach { row ->
                                val german = row.getOrNull(0)?.trim().orEmpty()
                                    .replace("`", "").replace("**", "")
                                val english = row.getOrNull(1)?.trim().orEmpty()
                                    .replace("`", "").replace("**", "")
                                if (german.isNotBlank()) add(german to english)
                            }
                        }
                    }
                    if (examples.isNotEmpty()) {
                        add(PatternEntry(title, pattern, "Episode ${unit.number}", examples))
                    }
                }
            }
        }
    }
    var query by remember { mutableStateOf("") }
    val shown = remember(entries, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) entries else entries.filter { entry ->
            entry.title.lowercase().contains(q) ||
                entry.pattern.lowercase().contains(q) ||
                entry.examples.any { it.first.lowercase().contains(q) || it.second.lowercase().contains(q) }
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
            text = "ONE PATTERN PER EPISODE",
            color = t.accent1,
            fontSize = 12.sp,
            letterSpacing = 1.4.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "Pattern shelf",
            color = t.ink,
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.5).sp,
            modifier = Modifier.padding(top = 6.dp),
        )
        Text(
            text = "Every pattern your story has taught so far, in one place. Tap a German line to hear it.",
            color = t.inkMuted,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            modifier = Modifier.padding(top = 6.dp),
        )
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Search patterns") },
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
            text = "${shown.size} of ${entries.size} patterns",
            color = t.inkMuted,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp,
        )
        Spacer(Modifier.height(10.dp))
        if (shown.isEmpty()) {
            Text(
                text = "No patterns match that search yet.",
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
                items(shown, key = { it.episode + it.title }) { entry ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(t.card)
                            .border(1.dp, t.rule, RoundedCornerShape(16.dp))
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                    ) {
                        Text(
                            "${entry.episode} · ${entry.title}",
                            color = t.accent1,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        if (entry.pattern.isNotBlank()) {
                            Text(
                                entry.pattern,
                                color = t.ink,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                        entry.examples.forEach { (german, english) ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { speaker?.speak(german) }
                                    .padding(vertical = 4.dp),
                            ) {
                                Text(german, color = t.ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                if (english.isNotBlank()) {
                                    Text(english, color = t.inkMuted, fontSize = 12.5.sp, modifier = Modifier.padding(top = 1.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
