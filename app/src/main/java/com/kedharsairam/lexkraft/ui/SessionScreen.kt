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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kedharsairam.lexkraft.core.content.CourseDoc
import com.kedharsairam.lexkraft.ui.theme.LocalInstrument
import com.kedharsairam.lexkraft.ui.theme.Space

/**
 * Today's ten minutes: one short scene-first session assembled from
 * what is already built. Open the next unfinished leaf, then a
 * dictation round, then numbers or review. Opening this page marks
 * nothing done; leaves still finish in the player as usual.
 */
@Composable
fun SessionScreen(
    course: CourseDoc,
    done: Set<String>,
    onOpenLeaf: (unitIndex: Int, leafIndex: Int) -> Unit,
    onOpenPractice: (String) -> Unit,
    onOpenReview: () -> Unit,
) {
    val t = LocalInstrument.current
    val next = remember(course, done) {
        course.units.withIndex().firstNotNullOfOrNull { (unitIndex, unit) ->
            val leaf = (1..unit.leaves.size).firstOrNull { !done.contains("${unit.id}:$it") }
            if (leaf != null) Triple(unitIndex, unit, leaf) else null
        }
    }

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
            text = "ABOUT TEN MINUTES",
            color = t.accent1,
            fontSize = 12.sp,
            letterSpacing = 1.4.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "Today's session",
            color = t.ink,
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.5).sp,
            modifier = Modifier.padding(top = 6.dp),
        )
        Text(
            text = "One scene, one dictation, one quick drill. Stop any time; nothing is marked done just by opening this page.",
            color = t.inkMuted,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            modifier = Modifier.padding(top = 6.dp),
        )
        Spacer(Modifier.height(18.dp))
        if (next == null) {
            Text(
                text = "Every leaf is finished. Replay any episode from Home, or take a dictation round below.",
                color = t.inkMuted,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            )
        } else {
            val (unitIndex, unit, leafIndex) = next
            val leaf = unit.leaves.getOrNull(leafIndex - 1)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(t.card)
                    .border(1.dp, t.rule, RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Text(
                    text = "1 · LISTEN AND SHADOW · ABOUT 4 MINUTES",
                    color = t.accent1,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Episode ${unit.number}: ${unit.title}",
                    color = t.ink,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                if (leaf != null) {
                    Text(
                        text = "Leaf $leafIndex · ${leaf.label} · ${leaf.title}",
                        color = t.inkMuted,
                        fontSize = 13.5.sp,
                        modifier = Modifier.padding(top = 3.dp),
                    )
                }
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = { onOpenLeaf(unitIndex, leafIndex) },
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text("Open this episode")
                }
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(t.card)
                .border(1.dp, t.rule, RoundedCornerShape(16.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Text(
                text = "2 · DICTATION · ABOUT 3 MINUTES",
                color = t.accent1,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Hear a story line and type it in German.",
                color = t.inkMuted,
                fontSize = 13.5.sp,
                lineHeight = 19.sp,
            )
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = { onOpenPractice("dictation") },
                shape = RoundedCornerShape(999.dp),
            ) {
                Text("Start dictation")
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(t.card)
                .border(1.dp, t.rule, RoundedCornerShape(16.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Text(
                text = "3 · QUICK DRILL · ABOUT 3 MINUTES",
                color = t.accent1,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Numbers by ear, or clear the words that are due.",
                color = t.inkMuted,
                fontSize = 13.5.sp,
                lineHeight = 19.sp,
            )
            Spacer(Modifier.height(12.dp))
            Row {
                OutlinedButton(
                    onClick = { onOpenPractice("numbers") },
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text("Number drills")
                }
                Spacer(Modifier.padding(horizontal = 5.dp))
                OutlinedButton(
                    onClick = onOpenReview,
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text("Review")
                }
            }
        }
        Spacer(Modifier.height(96.dp))
    }
}
