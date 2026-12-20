package com.kedharsairam.lexkraft.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.selection.selectable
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
import android.content.Intent
import android.provider.Settings
import android.speech.tts.Voice
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kedharsairam.lexkraft.audio.MAIN_CAST
import com.kedharsairam.lexkraft.audio.PACK_VOICES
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
    castAssignments: Map<String, String> = emptyMap(),
    onCastChange: (String, String?) -> Unit = { _, _ -> },
    packEnabled: Boolean = false,
    packCastAssignments: Map<String, String> = emptyMap(),
    onPackCastChange: (String, String?) -> Unit = { _, _ -> },
    onPackEnabledChange: (Boolean) -> Unit = {},
) {
    val t = LocalInstrument.current
    val setupContext = LocalContext.current
    val hasGrapheneSpeech = remember {
        runCatching {
            setupContext.packageManager.getPackageInfo("app.grapheneos.speechservices", 0)
        }.isSuccess
    }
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

        if (speaker.voices.isEmpty() || speaker.status == Speaker.Status.Unavailable) {
            SectionHeader("SET UP A GERMAN VOICE")
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(t.card)
                    .border(1.dp, t.rule, RoundedCornerShape(20.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Text(
                    text = "1. Open the text-to-speech settings below and choose your engine.\n" +
                        "2. Open that engine's language settings and install German voice data (Deutsch).\n" +
                        "3. Come back here. Every installed German voice then appears in the list above.",
                    color = t.inkMuted,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Engine: ${speaker.engineName ?: "none detected"} · German voices installed: ${speaker.voices.size}. " +
                        "LexKraft ships no voice models; packs come from your device engine so the app stays small and offline.",
                    color = t.ink,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(t.card)
                        .border(1.dp, t.accent1, RoundedCornerShape(999.dp))
                        .clickable {
                            val intent = Intent("android.settings.TTS_SETTINGS")
                            runCatching { setupContext.startActivity(intent) }.onFailure {
                                runCatching {
                                    setupContext.startActivity(Intent(Settings.ACTION_SETTINGS))
                                }
                            }
                        }
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                ) {
                    Text(
                        text = "Open text-to-speech settings",
                        color = t.ink,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(t.card)
                        .border(1.dp, t.rule, RoundedCornerShape(999.dp))
                        .clickable {
                            val intent = Intent("android.speech.tts.engine.INSTALL_TTS_DATA")
                            runCatching { setupContext.startActivity(intent) }.onFailure {
                                runCatching {
                                    setupContext.startActivity(Intent("android.settings.TTS_SETTINGS"))
                                }
                            }
                        }
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                ) {
                    Text(
                        text = "Install voice data",
                        color = t.ink,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                if (hasGrapheneSpeech) {
                    Spacer(Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(t.card)
                            .border(1.dp, t.rule, RoundedCornerShape(999.dp))
                            .clickable {
                                val launch = setupContext.packageManager
                                    .getLaunchIntentForPackage("app.grapheneos.speechservices")
                                runCatching {
                                    if (launch != null) {
                                        setupContext.startActivity(launch)
                                    } else {
                                        setupContext.startActivity(
                                            Intent("android.settings.TTS_SETTINGS")
                                        )
                                    }
                                }.onFailure {
                                    runCatching {
                                        setupContext.startActivity(
                                            Intent("android.settings.TTS_SETTINGS")
                                        )
                                    }
                                }
                            }
                            .padding(horizontal = 18.dp, vertical = 10.dp),
                    ) {
                        Text(
                            text = "Open GrapheneOS Speech Services",
                            color = t.ink,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        SectionHeader("BUNDLED VOICES")
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(t.card)
                .border(1.dp, t.rule, RoundedCornerShape(20.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Text(
                text = "Bundled German voices (offline)",
                color = t.ink,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = if (speaker.packReady) {
                    "Ready on this device. Thorsten and Kerstin ship inside the app; no Google services or network needed."
                } else {
                    "Loading bundled voices. System voices stay available as fallback."
                },
                color = t.inkMuted,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                modifier = Modifier.padding(top = 4.dp),
            )
            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .semantics { contentDescription = "Use bundled voices" }
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (packEnabled) t.accent1 else t.card)
                    .border(1.dp, if (packEnabled) t.accent1 else t.rule, RoundedCornerShape(999.dp))
                    .selectable(selected = packEnabled, role = Role.Switch) {
                        onPackEnabledChange(!packEnabled)
                    }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                Text(
                    text = if (packEnabled) "Bundled voices: On" else "Bundled voices: Off",
                    color = if (packEnabled) t.paper else t.ink,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        Spacer(Modifier.height(8.dp))

        SectionHeader("CHARACTER VOICES")
        Text(
            text = "Give each story voice its own installed voice. A role without a chosen voice keeps the voice above at a gentle pitch of its own. In scenes the voice switches line by line, never blindly across speakers.",
            color = t.inkMuted,
            fontSize = 13.sp,
            lineHeight = 18.sp,
        )
        Spacer(Modifier.height(12.dp))
        MAIN_CAST.forEach { role ->
            val assignedName = castAssignments[role.key]
            val assignedVoice = speaker.voices.firstOrNull { it.name == assignedName }
            val packAssignedId = packCastAssignments[role.key]
            val packAssignedDisplay = PACK_VOICES.firstOrNull { it.id == packAssignedId }?.display
            var expanded by remember(role.key) { mutableStateOf(false) }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(t.card)
                    .border(1.dp, if (expanded) t.accent1 else t.rule, RoundedCornerShape(20.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { expanded = !expanded },
                    ) {
                        Text(
                            text = role.display,
                            color = t.ink,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = when {
                                packEnabled && packAssignedDisplay != null -> packAssignedDisplay
                                packEnabled -> "Bundled auto"
                                assignedVoice != null -> voiceTitle(assignedVoice)
                                else -> "Auto pitch"
                            },
                            color = t.inkMuted,
                            fontSize = 12.sp,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .border(1.dp, t.rule, RoundedCornerShape(999.dp))
                            .clickable { speaker.speakAs(role.key, role.sample) }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                    ) {
                        Text("Hear", color = t.ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
                if (expanded) {
                    Spacer(Modifier.height(10.dp))
                    if (packEnabled) {
                        CastChoiceRow(
                            label = "Auto (role default)",
                            selected = packAssignedId == null,
                        ) {
                            onPackCastChange(role.key, null)
                            expanded = false
                            speaker.speakAs(role.key, role.sample)
                        }
                        PACK_VOICES.forEach { packVoice ->
                            Spacer(Modifier.height(6.dp))
                            CastChoiceRow(
                                label = packVoice.display,
                                selected = packAssignedId == packVoice.id,
                            ) {
                                onPackCastChange(role.key, packVoice.id)
                                expanded = false
                                speaker.speakAs(role.key, role.sample)
                            }
                        }
                    } else {
                        CastChoiceRow(
                            label = "Auto pitch",
                            selected = assignedName == null,
                        ) {
                            onCastChange(role.key, null)
                            expanded = false
                            speaker.speakAs(role.key, role.sample)
                        }
                        speaker.voices.forEach { voice ->
                            Spacer(Modifier.height(6.dp))
                            CastChoiceRow(
                                label = voiceTitle(voice),
                                selected = assignedName == voice.name,
                            ) {
                                onCastChange(role.key, voice.name)
                                expanded = false
                                speaker.speakAs(role.key, role.sample)
                            }
                        }
                        if (speaker.voices.isEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "No German voices installed yet. Use the guided setup above.",
                                color = t.inkMuted,
                                fontSize = 12.5.sp,
                                lineHeight = 17.sp,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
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
private fun CastChoiceRow(label: String, selected: Boolean, onClick: () -> Unit) {
    val t = LocalInstrument.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) t.accent1.copy(alpha = 0.18f) else t.paper.copy(alpha = 0f))
            .border(1.dp, if (selected) t.accent1 else t.rule, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            color = t.ink,
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
        )
        if (selected) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .border(2.dp, t.accent1, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                CheckMarkIcon(12.dp, t.accent1)
            }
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
    val kind = if (voice.isNetworkConnectionRequired) "Network · needs internet" else "On-device"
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
