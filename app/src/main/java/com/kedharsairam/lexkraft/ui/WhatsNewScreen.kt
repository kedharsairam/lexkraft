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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kedharsairam.lexkraft.ui.theme.LocalInstrument
import com.kedharsairam.lexkraft.ui.theme.Space

private val WHATS_NEW = listOf(
    "Version 0.2.0" to "The story-first course: 60 German episodes that remember your choices, a Spanish pilot, per-character system voices, and practice tools that all work offline.",
    "Choices that stick" to "Fifty-six story choices are remembered on your device, and closing lines answer back to what you picked.",
    "Voices with roles" to "Give each story character their own installed voice in Voice and sound, with a guided German voice setup for phones that have none yet.",
    "By your country and your reason" to "Registry offices, railways, banks and broadcasters follow your creator city, and job or study lines follow why you came.",
    "Story course" to "48 episodes. Hear first, then say it, then read it. Your name, city and companion are woven through every line.",
    "Heritage, the full list" to "All 1,273 UNESCO World Heritage sites, offline, with the German-speaking sites in German first.",
    "Practice by ear" to "Dictation, a word dictionary, number drills and letter tracing now live in Settings under More.",
    "Your choices, your pace" to "Repeat a line three times with one tap in the scene player, and find your starting episode with the level check in Settings.",
)

/** What is in this build, in plain words. Bundled text, no network. */
@Composable
fun WhatsNewScreen(onBack: () -> Unit) {
    val t = LocalInstrument.current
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
            text = "IN THIS BUILD",
            color = t.accent1,
            fontSize = 12.sp,
            letterSpacing = 1.4.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "What's new",
            color = t.ink,
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.5).sp,
            modifier = Modifier.padding(top = 6.dp),
        )
        Spacer(Modifier.height(16.dp))
        WHATS_NEW.forEach { (title, body) ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(t.card)
                    .border(1.dp, t.rule, RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Text(title, color = t.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(
                    body,
                    color = t.inkMuted,
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
        Spacer(Modifier.height(96.dp))
    }
}
