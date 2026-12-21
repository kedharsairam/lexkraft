package com.kedharsairam.lexkraft.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kedharsairam.lexkraft.audio.MAIN_CAST
import com.kedharsairam.lexkraft.audio.Speaker
import com.kedharsairam.lexkraft.ui.theme.Instrument
import com.kedharsairam.lexkraft.ui.theme.LocalInstrument


/** Per-role system voice casting: expand a role, pick a voice or
 * leave Auto pitch (distinct-voice walk plus gender/age pitch). */
@Composable
internal fun CharacterVoicesSection(
    t: Instrument,
    speaker: Speaker,
    castAssignments: Map<String, String>,
    onCastChange: (String, String?) -> Unit,
) {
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
                            text = if (assignedVoice != null) {
                                voiceTitle(assignedVoice)
                            } else {
                                "Auto pitch"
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
            Spacer(Modifier.height(8.dp))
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

