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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kedharsairam.lexkraft.audio.Speaker
import com.kedharsairam.lexkraft.ui.theme.LocalInstrument
import com.kedharsairam.lexkraft.ui.theme.Space
import kotlin.random.Random

/** German number words for 0 to 999, built by the normal rules. */
internal object GermanNumbers {
    private val underTwenty = listOf(
        "null", "eins", "zwei", "drei", "vier", "fünf", "sechs", "sieben",
        "acht", "neun", "zehn", "elf", "zwölf", "dreizehn", "vierzehn",
        "fünfzehn", "sechzehn", "siebzehn", "achtzehn", "neunzehn",
    )
    private val tens = listOf(
        "", "", "zwanzig", "dreißig", "vierzig", "fünfzig", "sechzig",
        "siebzig", "achtzig", "neunzig",
    )

    fun words(n: Int): String {
        require(n in 0..9999) { "number out of range: $n" }
        if (n < 20) return underTwenty[n]
        if (n < 100) return twoDigit(n)
        if (n < 1000) {
            val hundreds = n / 100
            val prefix = (if (hundreds == 1) "ein" else underTwenty[hundreds]) + "hundert"
            val rest = n % 100
            return if (rest == 0) prefix else prefix + words(rest)
        }
        val thousands = n / 1000
        val thousandPrefix = (if (thousands == 1) "ein" else underTwenty[thousands]) + "tausend"
        val rest = n % 1000
        return if (rest == 0) thousandPrefix else thousandPrefix + words(rest)
    }

    private fun twoDigit(n: Int): String {
        val ones = n % 10
        val tenWord = tens[n / 10]
        if (ones == 0) return tenWord
        val onesWord = if (ones == 1) "ein" else underTwenty[ones]
        return onesWord + "und" + tenWord
    }
}

/**
 * Number drills, by ear first: a German number is played only when
 * the Play card is tapped, then the learner taps the digits. Rounds
 * grow from 0-20 to 0-100 to 0-999. Fully offline, no score leaves
 * the device.
 */
@Composable
fun NumberDrillsScreen(speaker: Speaker?, onBack: () -> Unit) {
    val t = LocalInstrument.current
    var round by remember { mutableStateOf(0) }
    var picked by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableStateOf(0) }
    var streak by remember { mutableStateOf(0) }

    val max = when {
        round < 5 -> 20
        round < 10 -> 100
        round < 15 -> 999
        else -> 9999
    }
    val target = remember(round) { Random(round * 7919 + 17).nextInt(max + 1) }
    val options = remember(round, target) {
        val distractors = listOf(-10, -2, -1, 1, 2, 10, 3, -3, 11, -11)
            .map { target + it }
            .filter { it in 0..9999 && it != target }
            .distinct()
            .take(3)
        (distractors + target).shuffled(Random(round * 104729 + 5))
    }
    val word = GermanNumbers.words(target)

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
            text = "HEAR · TAP · COUNT",
            color = t.accent1,
            fontSize = 12.sp,
            letterSpacing = 1.4.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "Number drills",
            color = t.ink,
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.5).sp,
            modifier = Modifier.padding(top = 6.dp),
        )
        Text(
            text = "Tap the card to hear a German number, then tap its digits. First to 20, then to 100, then to 999, then to 9999.",
            color = t.inkMuted,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            modifier = Modifier.padding(top = 6.dp),
        )
        Spacer(Modifier.height(16.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(t.card)
                .border(1.dp, t.rule, RoundedCornerShape(16.dp))
                .clickable { speaker?.speak(word) }
                .padding(horizontal = 16.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("Play the number", color = t.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text(
                "Tap, listen, then choose below.",
                color = t.inkMuted,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 3.dp),
            )
        }
        Spacer(Modifier.height(14.dp))
        options.chunked(2).forEach { rowOptions ->
            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
                rowOptions.forEach { option ->
                    val isPicked = picked == option
                    val isTarget = option == target
                    val borderColor = when {
                        picked == null -> t.rule
                        isTarget -> t.accent1
                        isPicked -> t.rule
                        else -> t.rule
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 5.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (picked != null && isTarget) t.accent1 else t.card)
                            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
                            .clickable {
                                if (picked == null) {
                                    picked = option
                                    if (option == target) {
                                        score += 1
                                        streak += 1
                                    } else {
                                        streak = 0
                                    }
                                    speaker?.speak(word)
                                }
                            }
                            .padding(vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = option.toString(),
                            color = if (picked != null && isTarget) t.paper else t.ink,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
                if (rowOptions.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        val result = picked
        if (result != null) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (result == target) {
                    "Correct. In German that is: $word"
                } else {
                    "That was $target. In German: $word"
                },
                color = t.ink,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 21.sp,
            )
        }
        Spacer(Modifier.height(14.dp))
        OutlinedButton(
            onClick = {
                round += 1
                picked = null
            },
            shape = RoundedCornerShape(999.dp),
        ) {
            Text("Next number")
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = "Score: $score · Streak: $streak",
            color = t.inkMuted,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(96.dp))
    }
}
