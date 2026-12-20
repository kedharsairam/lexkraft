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
import androidx.compose.runtime.remember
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

private data class SeasonalLine(val label: String, val german: String, val english: String, val source: String)

private val SEASONS = listOf(
    "Winter" to "Winter",
    "Sommer" to "Summer",
    "Herbst" to "Autumn",
    "Frühling" to "Spring",
)

/**
 * Seasonal specials: the story lines where the seasons themselves
 * speak, gathered by season. Derived live from the course lines,
 * tap any line to hear it in its speaker's cast voice.
 */
@Composable
fun SeasonalScreen(course: CourseDoc, speaker: Speaker?, onBack: () -> Unit) {
    val t = LocalInstrument.current
    val grouped = remember(course) {
        SEASONS.map { (keyword, title) ->
            title to buildList {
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
                                val label = if (hasSpeakerCol) row.getOrNull(0)?.trim().orEmpty() else ""
                                if (keyword in german) {
                                    add(
                                        SeasonalLine(
                                            label = label,
                                            german = german,
                                            english = english,
                                            source = "Episode ${unit.number} · ${unit.title}",
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }.filter { it.second.isNotEmpty() }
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
            text = "WINTER · SUMMER · AUTUMN · SPRING",
            color = t.accent1,
            fontSize = 12.sp,
            letterSpacing = 1.4.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "Seasonal specials",
            color = t.ink,
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.5).sp,
            modifier = Modifier.padding(top = 6.dp),
        )
        Text(
            text = "Lines where your story talks about the seasons. Tap a line to hear it.",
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
            grouped.forEach { (title, lines) ->
                item(key = title) {
                    Text(
                        text = title.uppercase(),
                        color = t.accent1,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        modifier = Modifier.padding(top = 14.dp, bottom = 8.dp),
                    )
                }
                items(lines, key = { title + it.source + it.german }) { line ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(t.card)
                            .border(1.dp, t.rule, RoundedCornerShape(16.dp))
                            .clickable { speaker?.speakAs(line.label, line.german) }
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
                            line.source,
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
