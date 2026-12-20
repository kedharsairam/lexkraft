package com.kedharsairam.lexkraft.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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

/**
 * Built-in phrase translator: searches every dialogue line and gloss
 * the course teaches, offline. Type English or German, tap a result
 * to hear the German. No network, no engine, no account.
 */
@Composable
fun TranslatorScreen(course: CourseDoc, speaker: Speaker?, onBack: () -> Unit) {
    val t = LocalInstrument.current
    var query by remember { mutableStateOf("") }
    val pairs = remember(course) {
        buildList {
            course.units.forEach { unit ->
                unit.leaves.forEach { leaf ->
                    leaf.blocks.filterIsInstance<TableBlock>().forEach { block ->
                        if (!block.dialog) return@forEach
                        val hasSpeakerCol = block.header.firstOrNull()?.isBlank() == true
                        val targetCol = if (hasSpeakerCol) 1 else 0
                        val glossCol = if (hasSpeakerCol) 2 else 1
                        block.rows.forEach { row ->
                            val german = row.getOrNull(targetCol)?.trim().orEmpty()
                            val english = row.getOrNull(glossCol)?.trim().orEmpty()
                            if (german.isNotBlank()) {
                                add(
                                    Triple(
                                        german.replace("`", "").replace("**", ""),
                                        english.replace("`", "").replace("**", ""),
                                        "Episode ${unit.number}",
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    val results = remember(query, pairs) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) emptyList()
        else pairs.filter { it.first.lowercase().contains(q) || it.second.lowercase().contains(q) }.take(40)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(t.paper)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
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
        Spacer(Modifier.height(6.dp))
        Spacer(Modifier.height(20.dp))
        Text(
            text = "OFFLINE · YOUR COURSE PHRASES",
            color = t.accent1,
            fontSize = 12.sp,
            letterSpacing = 1.4.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "Phrase translator",
            color = t.ink,
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.5).sp,
            modifier = Modifier.padding(top = 6.dp),
        )
        Text(
            text = "Search every line the story taught you, in English or German. Tap a result to hear it.",
            color = t.inkMuted,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            modifier = Modifier.padding(top = 6.dp),
        )
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Type English or German") },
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
        Spacer(Modifier.height(16.dp))
        when {
            query.isBlank() -> Text(
                text = "Try “ticket”, “doctor” or “langsam”.",
                color = t.inkMuted,
                fontSize = 14.sp,
            )
            results.isEmpty() -> Text(
                text = "Not in your course yet. The story grows episode by episode.",
                color = t.inkMuted,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            )
            else -> results.forEach { (german, english, source) ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(t.card)
                        .border(1.dp, t.rule, RoundedCornerShape(16.dp))
                        .clickable { speaker?.speak(german) }
                        .padding(horizontal = 16.dp, vertical = 13.dp),
                ) {
                    Text(german, color = t.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    if (english.isNotBlank()) {
                        Text(english, color = t.inkMuted, fontSize = 13.sp, modifier = Modifier.padding(top = 2.dp))
                    }
                    Text(source, color = t.accent1, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                }
            }
        }
        Spacer(Modifier.height(96.dp))
    }
}
