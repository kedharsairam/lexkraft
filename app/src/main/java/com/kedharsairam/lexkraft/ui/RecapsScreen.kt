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
import com.kedharsairam.lexkraft.core.content.parseVocabGroups
import com.kedharsairam.lexkraft.ui.theme.LocalInstrument
import com.kedharsairam.lexkraft.ui.theme.Space

/**
 * Catch-up recaps: open any episode to refresh its one pattern
 * and its chunks before you continue. Tap the pattern to hear it,
 * tap a chunk to hear the word.
 */
@Composable
fun RecapsScreen(course: CourseDoc, speaker: Speaker?, onBack: () -> Unit) {
    val t = LocalInstrument.current
    var openEpisode by remember { mutableStateOf<Int?>(null) }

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
            text = "BEFORE YOU CONTINUE",
            color = t.accent1,
            fontSize = 12.sp,
            letterSpacing = 1.4.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "Catch-up recaps",
            color = t.ink,
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.5).sp,
            modifier = Modifier.padding(top = 6.dp),
        )
        Text(
            text = "Tap an episode to refresh its pattern and chunks. Handy after a break away from the story.",
            color = t.inkMuted,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            modifier = Modifier.padding(top = 6.dp),
        )
        Spacer(Modifier.height(16.dp))
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(bottom = 96.dp),
        ) {
            items(course.units, key = { it.number }) { unit ->
                val expanded = openEpisode == unit.number
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(t.card)
                        .border(1.dp, if (expanded) t.accent1 else t.rule, RoundedCornerShape(16.dp))
                        .clickable { openEpisode = if (expanded) null else unit.number }
                        .padding(horizontal = 16.dp, vertical = 13.dp),
                ) {
                    Text(
                        "Episode ${unit.number} · ${unit.title}",
                        color = t.ink,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        if (expanded) "Tap to close" else "Tap for the recap",
                        color = t.inkMuted,
                        fontSize = 12.5.sp,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                    if (expanded) {
                        val noticeLeaf = unit.leaves.firstOrNull { it.label == "Notice" }
                        val headingPara = noticeLeaf?.blocks?.filterIsInstance<ParaBlock>()?.firstOrNull()
                        val pattern = headingPara?.text?.let { raw ->
                            Regex("`([^`]+)`").find(raw)?.groupValues?.get(1)?.trim().orEmpty()
                        }.orEmpty()
                        if (pattern.isNotBlank()) {
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = pattern,
                                color = t.ink,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { speaker?.speak(pattern) }
                                    .padding(vertical = 4.dp),
                            )
                        }
                        parseVocabGroups(unit.vocabulary).forEach { group ->
                            if (group.heading.isNotBlank()) {
                                Text(
                                    text = group.heading.uppercase(),
                                    color = t.accent1,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp,
                                    modifier = Modifier.padding(top = 12.dp, bottom = 4.dp),
                                )
                            }
                            group.items.forEach { item ->
                                Text(
                                    text = item,
                                    color = t.ink,
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { speaker?.speak(item) }
                                        .padding(vertical = 6.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
