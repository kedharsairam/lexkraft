package com.kedharsairam.lexkraft.ui

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kedharsairam.lexkraft.audio.Speaker
import com.kedharsairam.lexkraft.core.content.CourseDoc
import com.kedharsairam.lexkraft.core.content.parseVocabGroups
import com.kedharsairam.lexkraft.ui.theme.LocalInstrument
import com.kedharsairam.lexkraft.ui.theme.Space

/**
 * Phrasebook (Obsidian v5): the current episode's spoken chunks as one
 * tappable list. Tap any line to hear it. Saved-phrase collections and
 * search land with the full phrasebook build.
 */
@Composable
fun PhrasesScreen(
    course: CourseDoc,
    done: Set<String>,
    speaker: Speaker?,
) {
    val t = LocalInstrument.current
    val shareContext = LocalContext.current
    val currentUnit = remember(course, done) {
        course.units.firstOrNull { unit ->
            (1..unit.leaves.size).any { !done.contains("${unit.id}:$it") }
        } ?: course.units.lastOrNull()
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
            text = "CURRENT EPISODE",
            color = t.accent1,
            fontSize = 12.sp,
            letterSpacing = 1.4.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "Phrases",
            color = t.ink,
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.5).sp,
            modifier = Modifier.padding(top = 4.dp),
        )
        if (currentUnit != null) {
            Text(
                text = "Episode ${currentUnit.number} · ${currentUnit.title}. Tap any line to hear it.",
                color = t.inkMuted,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                modifier = Modifier.padding(top = 6.dp),
            )
            Spacer(Modifier.height(14.dp))
            OutlinedButton(
                onClick = {
                    val text = buildString {
                        append("LexKraft phrases for Episode ${currentUnit.number}: ${currentUnit.title}\n")
                        parseVocabGroups(currentUnit.vocabulary).forEach { group ->
                            append("\n${group.heading}\n")
                            group.items.forEach { append("- $it\n") }
                        }
                    }
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "LexKraft Episode ${currentUnit.number} phrases")
                        putExtra(Intent.EXTRA_TEXT, text)
                    }
                    runCatching {
                        shareContext.startActivity(
                            Intent.createChooser(intent, "Share transcript")
                        )
                    }
                },
                shape = RoundedCornerShape(999.dp),
            ) {
                Text("Share transcript")
            }
            Spacer(Modifier.height(4.dp))
            parseVocabGroups(currentUnit.vocabulary).forEach { group ->
                Text(
                    text = group.heading.uppercase(),
                    color = t.inkMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    modifier = Modifier.padding(top = 14.dp, bottom = 6.dp),
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(t.card)
                        .border(1.dp, t.rule, RoundedCornerShape(16.dp)),
                ) {
                    group.items.forEachIndexed { idx, item ->
                        Text(
                            text = item,
                            color = t.ink,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { speaker?.speak(item) }
                                .padding(horizontal = 16.dp, vertical = 13.dp),
                        )
                        if (idx < group.items.lastIndex) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .height(1.dp)
                                    .background(t.rule)
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(96.dp))
    }
}
