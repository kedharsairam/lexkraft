package com.kedharsairam.lexkraft.ui

import androidx.compose.material.icons.Icons
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.clip
import android.speech.tts.Voice
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kedharsairam.lexkraft.ui.theme.LocalInstrument

@Composable
fun PrivacyScreen(onGear: () -> Unit, onBack: () -> Unit) {
    val t = LocalInstrument.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(t.paper)
            .systemBarsPadding()
            .verticalScroll(rememberSaveableScrollState("settingsPrivacy"))
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(12.dp))
        SettingsSubHeader("SETTINGS · PRIVACY", onBack, onGear)
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Privacy",
            color = t.ink,
            fontSize = 25.sp,
            lineHeight = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.3).sp,
        )
        PrivacyHead("Stored on this device")
        PrivacyPara("Your progress (which leaves you have finished) and your colourway choice are stored only on this device, in the app's private storage. Nothing is uploaded, ever.")
        PrivacyHead("One permission, for updates only")
        PrivacyPara("LexKraft declares one permission: INTERNET, used only when you tap Check for updates in Settings to ask GitHub whether a newer version exists. The course itself works fully offline. No accounts, ads, analytics or tracking, and nothing else is downloaded or sent.")
        PrivacyHead("Voice")
        PrivacyPara("Play buttons use your device's built-in synthetic text-to-speech voice, generated on the device. No recordings are made or sent anywhere, and the app never uses the microphone.")
        PrivacyHead("Your data is yours")
        PrivacyPara("Reset progress in Settings permanently deletes your learning progress from this device. There is nothing to delete server-side, because nothing is stored there.")
        Spacer(Modifier.height(16.dp))
        Hairline(t.rule)
        Spacer(Modifier.height(10.dp))
        Text(
            text = "This policy lives inside the app, the version you are reading is the version that applies.",
            color = t.inkMuted,
            fontSize = 11.5.sp,
            lineHeight = 17.sp,
        )
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun PrivacyHead(text: String) {
    val t = LocalInstrument.current
    Text(
        text = text,
        color = t.ink,
        fontSize = 15.5.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .semantics { heading() }
            .padding(top = 18.dp, bottom = 6.dp),
    )
}

@Composable
private fun PrivacyPara(text: String) {
    val t = LocalInstrument.current
    Text(
        text = text,
        color = t.ink,
        fontSize = 14.sp,
        lineHeight = 21.sp,
        modifier = Modifier.padding(bottom = 12.dp),
    )
}

@Composable
fun LicencesScreen(onGear: () -> Unit, onBack: () -> Unit) {
    val t = LocalInstrument.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(t.paper)
            .systemBarsPadding()
            .verticalScroll(rememberSaveableScrollState("settingsLicences"))
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(12.dp))
        SettingsSubHeader("SETTINGS · LICENCES", onBack, onGear)
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Licences",
            color = t.ink,
            fontSize = 25.sp,
            lineHeight = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.3).sp,
        )
        Spacer(Modifier.height(16.dp))
        LicenceBlock(
            title = "MIT Licence",
            subtitle = "LexKraft itself",
            summaries = listOf(
                "Copyright (c) 2026 Kedhar Sairam. Permission is hereby granted, free of charge, " +
                    "to any person obtaining a copy of this software and associated documentation " +
                    "files (the \"Software\"), to deal in the Software without restriction, including " +
                    "without limitation the rights to use, copy, modify, merge, publish, distribute, " +
                    "sublicense, and/or sell copies of the Software, and to permit persons to whom " +
                    "the Software is furnished to do so, subject to the following conditions: The " +
                    "above copyright notice and this permission notice shall be included in all " +
                    "copies or substantial portions of the Software.",
                "THE SOFTWARE IS PROVIDED \"AS IS\", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR " +
                    "IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, " +
                    "FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE " +
                    "AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER " +
                    "LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, " +
                    "OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE " +
                    "SOFTWARE.",
            ),
        )
        Spacer(Modifier.height(12.dp))
        LicenceBlock(
            title = "Wiktionary",
            subtitle = "CC BY-SA 4.0 / GFDL · via Wiktextract",
            summaries = listOf(
                "Wiktionary content may be shared and adapted, including commercially, provided " +
                    "appropriate credit is given, a link to the licence is included, and changes " +
                    "are indicated. Adaptations must be shared under the same licence " +
                    "(ShareAlike). Parts of Wiktionary are also available under the GNU Free " +
                    "Documentation License.",
            ),
        )
        Spacer(Modifier.height(12.dp))
        LicenceBlock(
            title = "Wikipedia",
            subtitle = "CC BY-SA 4.0",
            summaries = listOf(
                "Wikipedia content is under the same Creative Commons Attribution-ShareAlike 4.0 " +
                    "terms: credit the authors, link the licence, indicate changes, and share " +
                    "adaptations under the same licence.",
            ),
        )
        Spacer(Modifier.height(12.dp))
        LicenceBlock(
            title = "Tatoeba",
            subtitle = "CC BY 2.0 FR",
            summaries = listOf(
                "Tatoeba sentences may be shared and adapted, including commercially, provided " +
                    "appropriate credit is given, a link to the licence is included, and changes " +
                    "are indicated.",
            ),
        )
        Spacer(Modifier.height(12.dp))
        LicenceBlock(
            title = "OpenSubtitles",
            subtitle = "Frequency data · terms being resolved",
        )
        Spacer(Modifier.height(12.dp))
        LicenceBlock(
            title = "Material Icons",
            subtitle = "Apache License 2.0",
            summaries = listOf(
                "Material Icons may be used, reproduced and distributed, with or without " +
                    "modification, provided the copyright and licence notices are kept and " +
                    "modified files are marked as changed. The work is provided \"as is\", " +
                    "without warranties of any kind.",
            ),
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = "The CC and Apache licences are summarised above; their full texts ship with the source code.",
            color = t.inkMuted,
            fontSize = 11.5.sp,
            lineHeight = 17.sp,
        )
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun LicenceBlock(
    title: String,
    subtitle: String,
    summaries: List<String> = emptyList(),
) {
    val t = LocalInstrument.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(t.card.copy(alpha = 0.82f))
            .border(1.dp, t.rule, RoundedCornerShape(20.dp)),
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text(
                text = title,
                color = t.ink,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = subtitle,
                color = t.inkMuted,
                fontSize = 12.5.sp,
                lineHeight = 17.sp,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        if (summaries.isNotEmpty()) {
            Hairline(t.rule)
            Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                summaries.forEachIndexed { index, summary ->
                    Text(
                        text = summary,
                        color = t.inkMuted,
                        fontSize = 13.5.sp,
                        lineHeight = 20.sp,
                    )
                    if (index < summaries.lastIndex) {
                        Spacer(Modifier.height(10.dp))
                    }
                }
            }
        }
    }
}
