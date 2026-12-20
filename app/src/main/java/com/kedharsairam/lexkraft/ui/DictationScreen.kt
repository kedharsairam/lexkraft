package com.kedharsairam.lexkraft.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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

private fun normaliseDictation(text: String): String {
    var t = text.lowercase()
    t = t.replace("ä", "ae").replace("ö", "oe").replace("ü", "ue").replace("ß", "ss")
    t = t.replace("`", "").replace("**", "")
    t = t.filter { it.isLetterOrDigit() || it.isWhitespace() }
    return t.split(Regex("\\s+")).filter { it.isNotEmpty() }.joinToString(" ")
}

/**
 * Dictation: hear a story line, type what you heard in German, then
 * check. Lines come from the course dialogue tables, offline. The
 * voice only plays on the Play tap, never on its own. Umlaut
 * spellings with ae/oe/ue/ss are accepted as correct.
 */
@Composable
fun DictationScreen(course: CourseDoc, speaker: Speaker?, onBack: () -> Unit) {
    val t = LocalInstrument.current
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
                                .replace("`", "").replace("**", "")
                            val english = row.getOrNull(glossCol)?.trim().orEmpty()
                                .replace("`", "").replace("**", "")
                            if (german.isNotBlank()) {
                                add(Triple(german, english, "Episode ${unit.number}"))
                            }
                        }
                    }
                }
            }
        }
    }
    var index by remember { mutableStateOf(0) }
    var typed by remember { mutableStateOf("") }
    var checked by remember { mutableStateOf<Boolean?>(null) }
    var score by remember { mutableStateOf(0) }
    var attempts by remember { mutableStateOf(0) }
    var mode by remember { mutableStateOf(0) }
    val filtered = remember(pairs, mode) {
        when (mode) {
            1 -> pairs.filter { it.first.length <= 45 }
            2 -> pairs.filter { it.first.length > 45 }
            else -> pairs
        }
    }
    LaunchedEffect(mode) {
        index = 0
        typed = ""
        checked = null
    }
    val current = filtered.getOrNull(if (filtered.isEmpty()) 0 else index % filtered.size)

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
        Spacer(Modifier.height(12.dp))
        Text(
            text = "LISTEN · TYPE · CHECK",
            color = t.accent1,
            fontSize = 12.sp,
            letterSpacing = 1.4.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "Dictation",
            color = t.ink,
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.5).sp,
            modifier = Modifier.padding(top = 6.dp),
        )
        Text(
            text = "Hear a line from your story, then type it in German. ae, oe, ue and ss count for ä, ö, ü and ß.",
            color = t.inkMuted,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            modifier = Modifier.padding(top = 6.dp),
        )
        Spacer(Modifier.height(16.dp))
        Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
            listOf(0 to "All lines", 1 to "Short lines", 2 to "Long lines").forEach { (value, label) ->
                val selected = mode == value
                Text(
                    text = label,
                    color = if (selected) t.paper else t.inkMuted,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (selected) t.accent1 else t.card)
                        .border(1.dp, if (selected) t.accent1 else t.rule, RoundedCornerShape(999.dp))
                        .clickable { mode = value }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        if (current == null) {
            Text("No lines to dictate yet.", color = t.inkMuted, fontSize = 14.sp)
        } else {
            Text(
                text = "LINE ${index + 1} · ${current.third.uppercase()}",
                color = t.accent1,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
            )
            Spacer(Modifier.height(10.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(t.card)
                    .border(1.dp, t.rule, RoundedCornerShape(16.dp))
                    .clickable { speaker?.speak(current.first) }
                    .padding(horizontal = 16.dp, vertical = 16.dp),
            ) {
                Text("Play the line", color = t.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Tap to hear it. Tap again any time to hear it again.",
                    color = t.inkMuted,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 3.dp),
                )
            }
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = typed,
                onValueChange = { typed = it },
                label = { Text("Type the German line") },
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
            Spacer(Modifier.height(14.dp))
            Row {
                OutlinedButton(
                    onClick = {
                        if (checked == null) {
                            val ok = normaliseDictation(typed) == normaliseDictation(current.first)
                            checked = ok
                            attempts += 1
                            if (ok) score += 1
                        }
                    },
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text("Check")
                }
                Spacer(Modifier.padding(horizontal = 5.dp))
                OutlinedButton(
                    onClick = {
                        index += 1
                        typed = ""
                        checked = null
                    },
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text("Next line")
                }
            }
            Spacer(Modifier.height(14.dp))
            val result = checked
            if (result != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(t.card)
                        .border(1.dp, if (result) t.accent1 else t.rule, RoundedCornerShape(16.dp))
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    Text(
                        text = if (result) "Correct. Well heard." else "Not yet. Hear it once more, then read it below.",
                        color = t.ink,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(current.first, color = t.ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    if (current.second.isNotBlank()) {
                        Text(
                            current.second,
                            color = t.inkMuted,
                            fontSize = 13.5.sp,
                            modifier = Modifier.padding(top = 3.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Score: $score of $attempts checked",
                color = t.inkMuted,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.height(96.dp))
    }
}
