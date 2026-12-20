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
import androidx.compose.material3.OutlinedButton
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
import kotlin.random.Random

private const val PLACEMENT_QUESTIONS = 10

private fun placementStartIndex(score: Int): Int = when {
    score <= 2 -> 0
    score <= 4 -> 5
    score <= 6 -> 12
    score <= 8 -> 21
    else -> 30
}

/**
 * Find-my-level: ten short questions from actual story lines. Hear
 * or read the German, tap the English meaning. The result is a
 * suggested starting episode from this course only, never a CEFR
 * claim. Opening the episode changes no progress marks.
 */
@Composable
fun PlacementScreen(
    course: CourseDoc,
    speaker: Speaker?,
    onBack: () -> Unit,
    onOpenUnit: (Int) -> Unit,
) {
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
                            if (german.isNotBlank() && english.isNotBlank()) {
                                add(german to english)
                            }
                        }
                    }
                }
            }
        }
    }
    var index by remember { mutableStateOf(0) }
    var picked by remember { mutableStateOf<String?>(null) }
    var score by remember { mutableStateOf(0) }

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
            text = "TEN QUESTIONS · TWO MINUTES",
            color = t.accent1,
            fontSize = 12.sp,
            letterSpacing = 1.4.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "Find my level",
            color = t.ink,
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.5).sp,
            modifier = Modifier.padding(top = 6.dp),
        )
        Text(
            text = "Read or hear each German line, then tap what it means. We will suggest where to start in the story.",
            color = t.inkMuted,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            modifier = Modifier.padding(top = 6.dp),
        )
        Spacer(Modifier.height(16.dp))
        if (pairs.size < 4) {
            Text("Not enough course lines for this yet.", color = t.inkMuted, fontSize = 14.sp)
        } else if (index >= PLACEMENT_QUESTIONS) {
            val startIndex = placementStartIndex(score)
            val startEpisode = startIndex + 1
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(t.card)
                    .border(1.dp, t.rule, RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp, vertical = 16.dp),
            ) {
                Text("You scored $score of $PLACEMENT_QUESTIONS.", color = t.ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "A sensible place to start is Episode $startEpisode. This is a guide from your own course lines, not a certificate and not a CEFR level.",
                    color = t.inkMuted,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                )
            }
            Spacer(Modifier.height(14.dp))
            Row {
                OutlinedButton(onClick = { onOpenUnit(startIndex) }, shape = RoundedCornerShape(999.dp)) {
                    Text("Open Episode $startEpisode")
                }
                Spacer(Modifier.padding(horizontal = 5.dp))
                OutlinedButton(
                    onClick = {
                        index = 0
                        picked = null
                        score = 0
                    },
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text("Start again")
                }
            }
        } else {
            val questionIndex = (index * 97 + 13) % pairs.size
            val question = pairs[questionIndex]
            val options = remember(pairs, index) {
                val distractors = listOf(37, 71, 131)
                    .map { pairs[(questionIndex + it) % pairs.size].second }
                    .filter { it.isNotBlank() && it != question.second }
                    .distinct()
                    .take(3)
                (distractors + question.second).shuffled(Random(index * 31 + 7))
            }
            Text(
                text = "QUESTION ${index + 1} OF $PLACEMENT_QUESTIONS",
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
                    .clickable { speaker?.speak(question.first) }
                    .padding(horizontal = 16.dp, vertical = 16.dp),
            ) {
                Text(question.first, color = t.ink, fontSize = 18.sp, fontWeight = FontWeight.Bold, lineHeight = 25.sp)
                Text(
                    "Tap to hear this line",
                    color = t.inkMuted,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
            Spacer(Modifier.height(14.dp))
            options.forEach { option ->
                val isPicked = picked == option
                val isCorrect = option == question.second
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (picked != null && isCorrect) t.accent1 else t.card)
                        .border(1.dp, if (picked != null && isCorrect) t.accent1 else t.rule, RoundedCornerShape(16.dp))
                        .clickable {
                            if (picked == null) {
                                picked = option
                                if (isCorrect) score += 1
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    Text(
                        text = option,
                        color = if (picked != null && isCorrect) t.paper else t.ink,
                        fontSize = 15.sp,
                        fontWeight = if (isPicked) FontWeight.ExtraBold else FontWeight.SemiBold,
                        lineHeight = 21.sp,
                    )
                }
            }
            val answer = picked
            if (answer != null) {
                Text(
                    text = if (answer == question.second) "Correct." else "Not that one. The meaning is shown in colour above.",
                    color = t.ink,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = {
                        picked = null
                        index += 1
                    },
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text(if (index == PLACEMENT_QUESTIONS - 1) "See my starting point" else "Next question")
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Score so far: $score",
                color = t.inkMuted,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.height(96.dp))
    }
}
