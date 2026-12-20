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
import androidx.compose.runtime.getValue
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
import com.kedharsairam.lexkraft.ui.theme.LocalInstrument
import com.kedharsairam.lexkraft.ui.theme.Space

private data class TravelCard(val title: String, val german: String, val english: String)

private val TRAVEL_CARDS = listOf(
    TravelCard("At the station", "Eine Fahrkarte, bitte. Hin und zurück.", "One ticket please. Return."),
    TravelCard("At the pharmacy", "Mir ist schlecht. Ich habe Halsschmerzen.", "I feel sick. I have a sore throat."),
    TravelCard("Lost", "Entschuldigung, wo ist die Bäckerei?", "Excuse me, where is the bakery?"),
    TravelCard("Slowly, please", "Sprechen Sie langsam, bitte. Ich verstehe noch wenig.", "Please speak slowly. I still understand little."),
    TravelCard("At the hotel", "Die Buchung stimmt nicht. Ich habe ein ruhiges Zimmer gebucht.", "The booking isn’t right. I booked a quiet room."),
    TravelCard("Emergency help", "Können Sie mir helfen? Ich brauche einen Arzt.", "Can you help me? I need a doctor."),
)

/**
 * Travel show-cards: big text to show a person, one tap to hear it
 * spoken. Every line comes from the course story phrases.
 */
@Composable
fun TravelScreen(speaker: Speaker?, onBack: () -> Unit) {
    val t = LocalInstrument.current
    var shown by remember { mutableStateOf<TravelCard?>(null) }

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
        Spacer(Modifier.height(6.dp))
        Spacer(Modifier.height(20.dp))
        Text(
            text = "SHOW · SPEAK · GO",
            color = t.accent1,
            fontSize = 12.sp,
            letterSpacing = 1.4.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "Travel cards",
            color = t.ink,
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.5).sp,
            modifier = Modifier.padding(top = 6.dp),
        )
        Text(
            text = "Tap a card to show it big, tap again to hear it spoken. Every line is from your story.",
            color = t.inkMuted,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            modifier = Modifier.padding(top = 6.dp),
        )
        Spacer(Modifier.height(18.dp))
        val current = shown
        if (current != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(t.card)
                    .border(1.dp, t.rule, RoundedCornerShape(24.dp))
                    .clickable { speaker?.speak(current.german) }
                    .padding(horizontal = 22.dp, vertical = 30.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = current.german,
                    color = t.ink,
                    fontSize = 27.sp,
                    lineHeight = 34.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = current.english,
                    color = t.inkMuted,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 10.dp),
                )
                Text(
                    text = "Tap to hear · tap a card below to change",
                    color = t.accent1,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 14.dp),
                )
            }
            Spacer(Modifier.height(16.dp))
        }
        TRAVEL_CARDS.forEach { card ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(t.card)
                    .border(1.dp, if (shown == card) t.accent1 else t.rule, RoundedCornerShape(16.dp))
                    .clickable { shown = card }
                    .padding(horizontal = 16.dp, vertical = 13.dp),
            ) {
                Text(card.title, color = t.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(card.german, color = t.inkMuted, fontSize = 13.5.sp, modifier = Modifier.padding(top = 3.dp))
            }
        }
        Spacer(Modifier.height(96.dp))
    }
}
