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

private data class ChoiceGroup(
    val key: String,
    val where: String,
    val options: List<Pair<String, String>>,
    val chosen: Int?,
)

/**
 * Your choices: every story choice in the course and which one
 * you picked. Stored choices live on device; unchosen groups
 * invite you back to that scene. Tap an option to hear it.
 */
@Composable
fun YourChoicesScreen(
    course: CourseDoc,
    choices: Map<String, Int>,
    speaker: Speaker?,
    onBack: () -> Unit,
) {
    val t = LocalInstrument.current
    val groups = remember(course, choices) {
        buildList {
            course.units.forEach { unit ->
                unit.leaves.forEach { leaf ->
                    val tables = leaf.blocks.filterIsInstance<TableBlock>().filter { it.dialog }
                    tables.forEach { block ->
                        val hasSpeakerCol = block.header.firstOrNull()?.isBlank() == true
                        val targetCol = if (hasSpeakerCol) 1 else 0
                        val glossCol = if (hasSpeakerCol) 2 else 1
                        var group = -1
                        var currentOptions = mutableListOf<Pair<String, String>>()
                        var currentKey = ""
                        fun flush() {
                            if (currentOptions.isNotEmpty()) {
                                val chosenIndex = choices[currentKey] ?: if (currentKey.endsWith("#0")) {
                                    choices[currentKey.removeSuffix("#0")]
                                } else {
                                    null
                                }
                                add(
                                    ChoiceGroup(
                                        key = currentKey,
                                        where = "Episode ${unit.number} · ${unit.title} · ${leaf.label}: ${leaf.title}",
                                        options = currentOptions.toList(),
                                        chosen = chosenIndex,
                                    )
                                )
                                currentOptions = mutableListOf()
                            }
                        }
                        block.rows.forEach { row ->
                            val label = if (hasSpeakerCol) row.getOrNull(0)?.trim().orEmpty() else ""
                            val optionIndex = choiceOptionIndexForRecap(label)
                            if (optionIndex == 0) {
                                flush()
                                group += 1
                                currentKey = "${unit.id}-leaf${leaf.index}#$group"
                            }
                            if (optionIndex != null && group >= 0) {
                                val german = row.getOrNull(targetCol)?.trim().orEmpty()
                                    .replace("`", "").replace("**", "")
                                val english = row.getOrNull(glossCol)?.trim().orEmpty()
                                    .replace("`", "").replace("**", "")
                                currentOptions.add(german to english)
                            }
                        }
                        flush()
                    }
                }
            }
        }
    }
    val madeCount = groups.count { it.chosen != null }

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
            text = "THE STORY YOU CHOSE",
            color = t.accent1,
            fontSize = 12.sp,
            letterSpacing = 1.4.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "Your choices",
            color = t.ink,
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.5).sp,
            modifier = Modifier.padding(top = 6.dp),
        )
        Text(
            text = "$madeCount of ${groups.size} choices made. Tap any option to hear it again.",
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
            items(groups, key = { it.key }) { group ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(t.card)
                        .border(1.dp, if (group.chosen != null) t.accent1 else t.rule, RoundedCornerShape(16.dp))
                        .padding(horizontal = 16.dp, vertical = 13.dp),
                ) {
                    Text(
                        text = group.where,
                        color = t.accent1,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    group.options.forEachIndexed { index, (german, english) ->
                        val isChosen = group.chosen == index
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isChosen) t.accent1.copy(alpha = 0.18f) else t.paper.copy(alpha = 0f))
                                .border(1.dp, if (isChosen) t.accent1 else t.rule, RoundedCornerShape(12.dp))
                                .clickable { speaker?.speakAs("You", german) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                        ) {
                            Text(
                                text = german,
                                color = t.ink,
                                fontSize = 15.sp,
                                fontWeight = if (isChosen) FontWeight.ExtraBold else FontWeight.SemiBold,
                            )
                            if (english.isNotBlank()) {
                                Text(
                                    text = english,
                                    color = t.inkMuted,
                                    fontSize = 12.5.sp,
                                    modifier = Modifier.padding(top = 2.dp),
                                )
                            }
                            if (isChosen) {
                                Text(
                                    text = "You chose this",
                                    color = t.accent1,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(top = 4.dp),
                                )
                            }
                        }
                    }
                    if (group.chosen == null) {
                        Text(
                            text = "Not chosen yet. It waits in its scene.",
                            color = t.inkMuted,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
            }
        }
    }
}

private fun choiceOptionIndexForRecap(label: String): Int? {
    val upper = label.trim().uppercase()
    if (!upper.startsWith("CHOICE")) return null
    return if (upper.endsWith("B") || upper.endsWith("2")) 1 else 0
}
