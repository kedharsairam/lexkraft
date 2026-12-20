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
 * Story map: every episode grouped by station, with honest state
 * (finished, up next, not yet). Tap an episode to open it. Done
 * means every leaf of that episode is marked done.
 */
@Composable
fun StoryMapScreen(
    course: CourseDoc,
    done: Set<String>,
    onOpenUnit: (Int) -> Unit,
    onBack: () -> Unit,
) {
    val t = LocalInstrument.current
    val nextNumber = remember(course, done) {
        course.units.firstOrNull { unit ->
            (1..unit.leaves.size).any { !done.contains("${unit.id}:$it") }
        }?.number
    }
    val byStation = remember(course) { course.units.groupBy { it.station } }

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
            text = "THE WHOLE JOURNEY AT A GLANCE",
            color = t.accent1,
            fontSize = 12.sp,
            letterSpacing = 1.4.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "Story map",
            color = t.ink,
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.5).sp,
            modifier = Modifier.padding(top = 6.dp),
        )
        Text(
            text = "Every episode grouped by station. Finished episodes are filled, your next one carries the accent ring.",
            color = t.inkMuted,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            modifier = Modifier.padding(top = 6.dp),
        )
        Spacer(Modifier.height(18.dp))
        byStation.forEach { (station, units) ->
            Text(
                text = "STATION $station · EPISODES ${units.first().number} TO ${units.last().number}",
                color = t.inkMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp,
            )
            val finishedCount = units.count { unit ->
                (1..unit.leaves.size).all { done.contains("${unit.id}:$it") }
            }
            val percent = if (units.isEmpty()) 0 else finishedCount * 100 / units.size
            Text(
                text = "$finishedCount of ${units.size} finished · $percent%",
                color = t.inkMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(10.dp))
            units.chunked(2).forEach { pair ->
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
                    pair.forEach { unit ->
                        val finished = (1..unit.leaves.size).all { done.contains("${unit.id}:$it") }
                        val isNext = unit.number == nextNumber
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 5.dp)
                                .heightIn(min = 84.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (finished) t.accent1 else t.card)
                                .border(1.dp, if (isNext) t.accent1 else t.rule, RoundedCornerShape(16.dp))
                                .clickable { onOpenUnit(unit.number - 1) }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                        ) {
                            Text(
                                text = "EP ${unit.number}",
                                color = if (finished) t.paper else t.accent1,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                            )
                            Text(
                                text = unit.title,
                                color = if (finished) t.paper else t.ink,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 3.dp),
                            )
                            Text(
                                text = when {
                                    finished -> "Finished"
                                    isNext -> "Up next"
                                    else -> "Not yet"
                                },
                                color = if (finished) t.paper else t.inkMuted,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 2.dp),
                            )
                        }
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.height(96.dp))
    }
}
