package com.kedharsairam.lexkraft.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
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
import com.kedharsairam.lexkraft.core.content.parseVocabGroups
import com.kedharsairam.lexkraft.ui.theme.LocalInstrument
import com.kedharsairam.lexkraft.ui.theme.Space

/**
 * Review deck (Obsidian v5): vocab items from finished episodes as
 * tap-to-flip cards. Terms seen before come first when due, oldest
 * due first; new terms follow in story order. Again brings a term
 * back in ten minutes. Good climbs 1, 3, 7, 16, 35, 90 days. The
 * schedule lives on device in ReviewStore.
 */
@Composable
fun ReviewScreen(
    course: CourseDoc,
    done: Set<String>,
    speaker: Speaker?,
    schedule: Map<String, com.kedharsairam.lexkraft.core.progress.ReviewState> = emptyMap(),
    onGrade: (String, Boolean) -> Unit = { _, _ -> },
) {
    val t = LocalInstrument.current
    val finished = course.units.filter { unit ->
        (1..unit.leaves.size).all { done.contains("${unit.id}:$it") }
    }
    val deck = remember(course, finished) {
        finished.flatMap { unit ->
            parseVocabGroups(unit.vocabulary).flatMap { group ->
                group.items.map { item -> item to "Episode ${unit.number} · ${group.heading}" }
            }
        }
    }
    val fallback = remember(course) {
        course.units.firstOrNull()?.let { unit ->
            parseVocabGroups(unit.vocabulary).flatMap { group ->
                group.items.map { item -> item to "Episode ${unit.number} · ${group.heading}" }
            }
        } ?: emptyList()
    }
    val allCards = if (deck.isNotEmpty()) deck else fallback
    val cards = remember(allCards, schedule) {
        val now = System.currentTimeMillis()
        val dueKnown = allCards
            .filter { (item, _) -> schedule[item]?.let { it.dueMs <= now } == true }
            .sortedBy { (item, _) -> schedule[item]?.dueMs ?: Long.MAX_VALUE }
        val fresh = allCards.filter { (item, _) -> item !in schedule }
        dueKnown + fresh
    }
    var index by remember(course) { mutableIntStateOf(0) }
    var flipped by remember(course) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(t.paper)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Space.s20),
    ) {
        Spacer(Modifier.height(20.dp))
        Text(
            text = "Today · ${cards.size} due",
            color = t.inkMuted,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = "Review",
            color = t.ink,
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.5).sp,
            modifier = Modifier.padding(top = 4.dp),
        )
        Spacer(Modifier.height(18.dp))
        if (cards.isEmpty()) {
            Text(
                text = "Finish an episode and its words will appear here for review.",
                color = t.inkMuted,
                fontSize = 15.sp,
                lineHeight = 22.sp,
            )
        } else if (index >= cards.size) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(t.card)
                    .border(1.dp, t.rule, RoundedCornerShape(20.dp))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "All caught up",
                    color = t.ink,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Come back tomorrow. The story will wait.",
                    color = t.inkMuted,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 6.dp),
                    textAlign = TextAlign.Center,
                )
            }
        } else {
            val (item, source) = cards[index]
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 190.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(t.card)
                    .border(1.dp, t.rule, RoundedCornerShape(24.dp))
                    .clickable {
                        flipped = true
                        speaker?.speak(item)
                    }
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height(28.dp))
                Text(
                    text = item,
                    color = t.ink,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = if (flipped) source else "Tap the card to hear it",
                    color = t.inkMuted,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 10.dp),
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(t.card)
                        .border(1.dp, t.rule, RoundedCornerShape(16.dp))
                        .clickable {
                            onGrade(item, false)
                            flipped = false
                        }
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Again", color = t.accent2, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.padding(horizontal = 5.dp))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(t.accent1.copy(alpha = 0.25f))
                        .border(1.dp, t.accent1, RoundedCornerShape(16.dp))
                        .clickable {
                            onGrade(item, true)
                            flipped = false
                        }
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Good", color = t.accent1, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
            Text(
                text = "${index + 1} of ${cards.size} · from your finished episodes",
                color = t.inkMuted,
                fontSize = 12.5.sp,
                modifier = Modifier.padding(top = 12.dp),
            )
        }
        Spacer(Modifier.height(96.dp))
    }
}
