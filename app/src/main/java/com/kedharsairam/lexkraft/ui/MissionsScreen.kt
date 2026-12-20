package com.kedharsairam.lexkraft.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kedharsairam.lexkraft.audio.Speaker
import com.kedharsairam.lexkraft.core.content.CourseDoc
import com.kedharsairam.lexkraft.core.content.parseVocabGroups
import com.kedharsairam.lexkraft.core.progress.MissionStore
import com.kedharsairam.lexkraft.ui.theme.LocalInstrument
import com.kedharsairam.lexkraft.ui.theme.Space

private val MISSION_TEMPLATES = listOf(
    "Say these chunks out loud to a real person this week.",
    "Find this situation in your day and use one chunk from below.",
    "Teach one chunk below to someone, exactly as the story says it.",
    "Spot this in the wild: listen for one chunk below in a German place or video.",
)

/**
 * Real-world missions: one small out-in-the-world task per episode,
 * built from that episode's own chunks. Tick a mission off when you
 * have genuinely done it. Checkmarks stay on this device.
 */
@Composable
fun MissionsScreen(course: CourseDoc, speaker: Speaker?, onBack: () -> Unit) {
    val t = LocalInstrument.current
    val context = LocalContext.current
    val store = remember { MissionStore(context) }
    var done by remember { mutableStateOf(store.loadDone()) }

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
            text = "TAKE THE STORY OUTSIDE",
            color = t.accent1,
            fontSize = 12.sp,
            letterSpacing = 1.4.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "Real-world missions",
            color = t.ink,
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.5).sp,
            modifier = Modifier.padding(top = 6.dp),
        )
        Text(
            text = "One small mission per episode, using that episode's own chunks. Tick it off when you have really done it.",
            color = t.inkMuted,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            modifier = Modifier.padding(top = 6.dp),
        )
        Spacer(Modifier.height(14.dp))
        Text(
            text = "${done.size} of ${course.units.size} missions done",
            color = t.inkMuted,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp,
        )
        Spacer(Modifier.height(10.dp))
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(bottom = 96.dp),
        ) {
            items(course.units, key = { it.number }) { unit ->
                val isDone = unit.number in done
                val chunks = remember(unit.id) {
                    parseVocabGroups(unit.vocabulary)
                        .flatMap { it.items }
                        .take(3)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(t.card)
                        .border(1.dp, if (isDone) t.accent1 else t.rule, RoundedCornerShape(16.dp))
                        .clickable {
                            val next = !isDone
                            store.setDone(unit.number, next)
                            done = if (next) done + unit.number else done - unit.number
                        }
                        .padding(horizontal = 16.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Episode ${unit.number} · ${unit.title}",
                            color = t.ink,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = MISSION_TEMPLATES[(unit.number - 1) % MISSION_TEMPLATES.size],
                            color = t.inkMuted,
                            fontSize = 13.5.sp,
                            lineHeight = 19.sp,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                        if (chunks.isNotEmpty()) {
                            Text(
                                text = chunks.joinToString(" · "),
                                color = t.accent1,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(top = 6.dp),
                            )
                        }
                    }
                    Spacer(Modifier.padding(horizontal = 8.dp))
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(if (isDone) t.accent1 else t.card)
                            .border(2.dp, if (isDone) t.accent1 else t.rule, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isDone) {
                            CheckMarkIcon(14.dp, t.paper)
                        }
                    }
                }
            }
        }
    }
}
