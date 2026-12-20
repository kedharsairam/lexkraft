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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kedharsairam.lexkraft.audio.Speaker
import com.kedharsairam.lexkraft.core.content.CourseDoc
import com.kedharsairam.lexkraft.core.content.TableBlock
import com.kedharsairam.lexkraft.ui.theme.LocalInstrument
import com.kedharsairam.lexkraft.ui.theme.Space

private data class RoleLine(val label: String, val german: String, val english: String)

/**
 * Pass-and-play role play: one phone, two people. Pick an episode
 * scene, read the highlighted line aloud in your role, tap to hear
 * it in the cast voice, then pass the phone for the next line.
 * Player 1 always takes the protagonist lines.
 */
@Composable
fun PassPlayScreen(course: CourseDoc, speaker: Speaker?, onBack: () -> Unit) {
    val t = LocalInstrument.current
    var episodeNumber by remember { mutableStateOf(course.units.firstOrNull()?.number ?: 1) }
    var lineIndex by remember(episodeNumber) { mutableIntStateOf(0) }
    val unit = course.units.firstOrNull { it.number == episodeNumber }
    val lines = remember(unit?.id) {
        buildList {
            val sceneLeaf = unit?.leaves?.firstOrNull { it.label == "Scene" }
            val table = sceneLeaf?.blocks?.filterIsInstance<TableBlock>()?.firstOrNull { it.dialog }
            table?.rows?.forEach { row ->
                val hasSpeakerCol = table.header.firstOrNull()?.isBlank() == true
                val targetCol = if (hasSpeakerCol) 1 else 0
                val glossCol = if (hasSpeakerCol) 2 else 1
                val german = row.getOrNull(targetCol)?.trim().orEmpty()
                    .replace("`", "").replace("**", "")
                val english = row.getOrNull(glossCol)?.trim().orEmpty()
                    .replace("`", "").replace("**", "")
                val label = if (hasSpeakerCol) row.getOrNull(0)?.trim().orEmpty() else "You"
                if (german.isNotBlank()) add(RoleLine(label, german, english))
            }
        }
    }
    val current = lines.getOrNull(lineIndex)
    val isYou = current != null && Speaker.castKey(current.label, speaker?.companionName) == "You"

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
            text = "ONE PHONE · TWO PLAYERS",
            color = t.accent1,
            fontSize = 12.sp,
            letterSpacing = 1.4.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "Pass and play",
            color = t.ink,
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.5).sp,
            modifier = Modifier.padding(top = 6.dp),
        )
        Text(
            text = "Pick a scene. Player 1 reads every protagonist line, Player 2 reads everyone else. Tap a line to hear it first.",
            color = t.inkMuted,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            modifier = Modifier.padding(top = 6.dp),
        )
        Spacer(Modifier.height(14.dp))
        Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
            course.units.forEach { ep ->
                val selected = ep.number == episodeNumber
                Text(
                    text = "Ep ${ep.number}",
                    color = if (selected) t.paper else t.inkMuted,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (selected) t.accent1 else t.card)
                        .border(1.dp, if (selected) t.accent1 else t.rule, RoundedCornerShape(999.dp))
                        .clickable { episodeNumber = ep.number }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        if (unit == null || lines.isEmpty()) {
            Text(
                "This episode scene has no playable lines yet.",
                color = t.inkMuted,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            )
        } else if (current == null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(t.card)
                    .border(1.dp, t.accent1, RoundedCornerShape(20.dp))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("Scene finished", color = t.ink, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                Text(
                    text = "Both players played every line. Pick another episode or run it again.",
                    color = t.inkMuted,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 6.dp),
                )
                Spacer(Modifier.height(14.dp))
                OutlinedButton(
                    onClick = { lineIndex = 0 },
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text("Play it again")
                }
            }
        } else {
            Text(
                text = if (isYou) "PLAYER 1 · YOU" else "PLAYER 2 · ${current.label.uppercase()}",
                color = t.accent1,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
            )
            Spacer(Modifier.height(10.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 190.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(t.card)
                    .border(1.dp, t.accent1, RoundedCornerShape(20.dp))
                    .clickable { speaker?.speakAs(current.label, current.german) }
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height(16.dp))
                Text(
                    text = current.german,
                    color = t.ink,
                    fontSize = 21.sp,
                    lineHeight = 29.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                )
                if (current.english.isNotBlank()) {
                    Text(
                        text = current.english,
                        color = t.inkMuted,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 10.dp),
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Tap to hear, then pass the phone",
                    color = t.accent1,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.height(14.dp))
            OutlinedButton(
                onClick = { lineIndex += 1 },
                shape = RoundedCornerShape(999.dp),
            ) {
                Text("Pass the phone")
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Line ${lineIndex + 1} of ${lines.size} · Episode ${unit.number}: ${unit.title}",
                color = t.inkMuted,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.height(96.dp))
    }
}
