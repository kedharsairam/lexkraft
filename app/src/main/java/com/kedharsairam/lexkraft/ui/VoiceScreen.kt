package com.kedharsairam.lexkraft.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import android.speech.tts.Voice
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kedharsairam.lexkraft.audio.Speaker
import com.kedharsairam.lexkraft.ui.theme.LocalInstrument

@Composable
fun VoiceScreen(
    onGear: () -> Unit,
    speaker: Speaker,
    locale: String,
    onBack: () -> Unit,
    onRateChange: (Float) -> Unit,
    onVoiceChange: (String) -> Unit,
) {
    val t = LocalInstrument.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(t.paper)
            .systemBarsPadding(),
    ) {
      Column(
        modifier = Modifier
            .weight(1f)
            .verticalScroll(rememberSaveableScrollState("settingsVoice"))
            .padding(horizontal = 20.dp),
      ) {
        Spacer(Modifier.height(12.dp))
        SettingsSubHeader("SETTINGS · LANGUAGE", onBack, onGear)
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Voice & sound",
            color = t.ink,
            fontSize = 25.sp,
            lineHeight = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.3).sp,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "The synthetic voice that reads words aloud. Rate and voice apply everywhere speech is used.",
            color = t.inkMuted,
            fontSize = 13.sp,
            lineHeight = 18.sp,
        )

        SectionHeader("SPEECH RATE")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp)
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, t.rule, RoundedCornerShape(20.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Slider(
                    value = speaker.rate,
                    onValueChange = { speaker.applyRate(it) },
                    onValueChangeFinished = { onRateChange(speaker.rate) },
                    valueRange = 0.5f..1.5f,
                    steps = 19,
                    modifier = Modifier.fillMaxWidth(),
                    colors = SliderDefaults.colors(
                        thumbColor = t.accent1,
                        activeTrackColor = t.accent1,
                        inactiveTrackColor = t.rule,
                        activeTickColor = Color.Transparent,
                        inactiveTickColor = Color.Transparent,
                    ),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("0.5×", color = t.inkMuted, fontSize = 11.sp, lineHeight = 14.sp)
                    Text("1.5×", color = t.inkMuted, fontSize = 11.sp, lineHeight = 14.sp)
                }
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = String.format(java.util.Locale.US, "%.2f\u00d7", speaker.rate),
                color = t.ink,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                style = TextStyle(fontFeatureSettings = "tnum"),
            )
        }

        SectionHeader("VOICE")
        if (speaker.voices.isEmpty()) {
            Text(
                text = "No voices are installed for this language yet. Install voices in Android Settings, under Text-to-speech output.",
                color = t.inkMuted,
                fontSize = 13.sp,
                lineHeight = 18.sp,
            )
        } else {
            val singleLocale = speaker.voices.map { it.locale }.distinct().size <= 1
            speaker.voices.forEachIndexed { index, voice ->
                VoiceRow(
                    voice = voice,
                    selected = voice.name == speaker.selectedVoiceName,
                    showLocale = !singleLocale,
                    onClick = {
                        speaker.setVoiceByName(voice.name)
                        onVoiceChange(voice.name)
                    },
                )
                if (index < speaker.voices.lastIndex) Spacer(Modifier.height(8.dp))
            }
        }

        Spacer(Modifier.height(20.dp))
        Box(
            modifier = Modifier
                .heightIn(min = 44.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Brush.horizontalGradient(listOf(t.accent1, t.accent2)))
                .clickable { speaker.speak(voiceSample(locale)) }
                .padding(horizontal = 22.dp, vertical = 13.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PlayTriangle(16.dp, t.onAccent)
                Spacer(Modifier.width(8.dp))
                Text("Hear the voice", color = t.onAccent, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
        Spacer(Modifier.height(8.dp))
      }
      Column(Modifier.padding(horizontal = 20.dp)) {
        Spacer(Modifier.height(16.dp))
        Text(
            text = "The voice is your device's synthetic text-to-speech voice. LexKraft ships no recordings.",
            color = t.inkMuted,
            fontSize = 11.5.sp,
            lineHeight = 17.sp,
        )
        Spacer(Modifier.height(16.dp))
      }
    }
}

@Composable
private fun VoiceRow(voice: Voice, selected: Boolean, showLocale: Boolean = true, onClick: () -> Unit) {
    val t = LocalInstrument.current
    SettingsRowShell(onClick = onClick, selected = selected) {
        Column(Modifier.weight(1f)) {
            Text(
                text = voiceTitle(voice),
                color = t.ink,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
            )
            if (showLocale) {
                Text(
                    text = voice.locale.toLanguageTag(),
                    color = t.inkMuted,
                    fontSize = 12.sp,
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .size(27.dp)
                .border(2.dp, if (selected) t.accent1 else t.rule, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                CheckMarkIcon(14.dp, t.accent1)
            }
        }
    }
}

private fun voiceTitle(voice: Voice): String {
    // The screen is already scoped to the selected language, so
    // rows drop the repeated language prefix: variant code (when
    // the engine names one) plus kind is what distinguishes them.
    val kind = if (voice.name.contains("network", ignoreCase = true)) "Network" else "On-device"
    val variant = Regex("x-([a-z]+)-", RegexOption.IGNORE_CASE).find(voice.name)?.groupValues?.get(1)?.uppercase()
    return if (variant != null) "$variant · $kind" else kind
}

private fun voiceSample(locale: String): String =
    when (locale.lowercase().substringBefore('-').substringBefore('_')) {
        "de" -> "Hallo, willkommen bei LexKraft."
        "es" -> "Hola, bienvenido a LexKraft."
        "fr" -> "Bonjour, bienvenue sur LexKraft."
        "tr" -> "Merhaba, LexKraft'a hoş geldiniz."
        "ja" -> "こんにちは、LexKraftへようこそ。"
        "ar" -> "مرحباً، أهلاً بك في LexKraft."
        else -> "Hello, welcome to LexKraft."
    }
