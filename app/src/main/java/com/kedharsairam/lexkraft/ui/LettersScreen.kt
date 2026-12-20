package com.kedharsairam.lexkraft.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kedharsairam.lexkraft.audio.Speaker
import com.kedharsairam.lexkraft.ui.theme.LocalInstrument
import com.kedharsairam.lexkraft.ui.theme.Space

private data class LetterCard(val glyph: String, val speak: String, val example: String)

private val LETTER_CARDS = listOf(
    LetterCard("A a", "A", "Apfel"),
    LetterCard("B b", "B", "Brot"),
    LetterCard("C c", "C", "Café"),
    LetterCard("D d", "D", "Danke"),
    LetterCard("E e", "E", "Essen"),
    LetterCard("F f", "F", "Frau"),
    LetterCard("G g", "G", "Garten"),
    LetterCard("H h", "H", "Haus"),
    LetterCard("I i", "I", "ich"),
    LetterCard("J j", "J", "ja"),
    LetterCard("K k", "K", "Kunde"),
    LetterCard("L l", "L", "Leben"),
    LetterCard("M m", "M", "Mann"),
    LetterCard("N n", "N", "Nacht"),
    LetterCard("O o", "O", "oder"),
    LetterCard("P p", "P", "Park"),
    LetterCard("Q q", "Q", "Quiz"),
    LetterCard("R r", "R", "Rathaus"),
    LetterCard("S s", "S", "Stadt"),
    LetterCard("T t", "T", "Tag"),
    LetterCard("U u", "U", "Uhr"),
    LetterCard("V v", "V", "von"),
    LetterCard("W w", "W", "Wasser"),
    LetterCard("X x", "X", "Taxi"),
    LetterCard("Y y", "Y", "Yoga"),
    LetterCard("Z z", "Z", "Zug"),
    LetterCard("Ä ä", "Ä", "Äpfel"),
    LetterCard("Ö ö", "Ö", "Öl"),
    LetterCard("Ü ü", "Ü", "Übung"),
    LetterCard("ß", "ß", "Straße"),
    LetterCard("sch", "sch", "Schule"),
    LetterCard("ch", "ch", "ich"),
    LetterCard("ng", "ng", "Ring"),
    LetterCard("ei", "ei", "mein"),
    LetterCard("au", "au", "Haus"),
    LetterCard("eu", "eu", "heute"),
    LetterCard("ie", "ie", "Liebe"),
)

/**
 * Letter tracing: hear the letter name and a word that starts with
 * it, then trace over the big ghost letter with a finger. Letters
 * a to z, ä ö ü ß, then the digraphs sch, ch, ng, ei, au, eu, ie.
 * Drawing stays on the device and is never graded.
 */
@Composable
fun LettersScreen(speaker: Speaker?, onBack: () -> Unit) {
    val t = LocalInstrument.current
    var index by remember { mutableStateOf(0) }
    val card = LETTER_CARDS[index]
    val points = remember(index) { mutableStateListOf<Offset>() }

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
            text = "LETTERS · SOUNDS · TRACING",
            color = t.accent1,
            fontSize = 12.sp,
            letterSpacing = 1.4.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "Letters and tracing",
            color = t.ink,
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.5).sp,
            modifier = Modifier.padding(top = 6.dp),
        )
        Text(
            text = "Hear the letter and its word, then trace over the big letter with your finger.",
            color = t.inkMuted,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            modifier = Modifier.padding(top = 6.dp),
        )
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(card.glyph, color = t.ink, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.padding(horizontal = 8.dp))
            Text(
                text = "${index + 1} of ${LETTER_CARDS.size}",
                color = t.inkMuted,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .semantics { contentDescription = "Tracing area for ${card.glyph}" }
                .fillMaxWidth()
                .height(300.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(t.card)
                .border(1.dp, t.rule, RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = card.glyph,
                color = t.inkMuted.copy(alpha = 0.35f),
                fontSize = 150.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
            )
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(index) {
                        detectDragGestures(
                            onDragStart = { points.add(it) },
                            onDrag = { change, _ ->
                                change.consume()
                                points.add(change.position)
                            },
                        )
                    },
            ) {
                val stroke = 7.dp.toPx()
                for (i in 1 until points.size) {
                    drawLine(t.accent1, points[i - 1], points[i], strokeWidth = stroke, cap = StrokeCap.Round)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = "Word with this sound: ${card.example}",
            color = t.ink,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(12.dp))
        Row {
            OutlinedButton(
                onClick = { speaker?.speak("${card.speak}. ${card.example}") },
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.weight(1f),
            ) {
                Text("Hear it")
            }
            Spacer(Modifier.padding(horizontal = 5.dp))
            OutlinedButton(
                onClick = { points.clear() },
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.weight(1f),
            ) {
                Text("Clear")
            }
        }
        Spacer(Modifier.height(8.dp))
        Row {
            OutlinedButton(
                onClick = { if (index > 0) index -= 1 },
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.weight(1f),
            ) {
                Text("Back")
            }
            Spacer(Modifier.padding(horizontal = 5.dp))
            OutlinedButton(
                onClick = { if (index < LETTER_CARDS.lastIndex) index += 1 },
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.weight(1f),
            ) {
                Text("Next")
            }
        }
        Spacer(Modifier.height(96.dp))
    }
}
