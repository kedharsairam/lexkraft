package com.kedharsairam.lexkraft.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kedharsairam.lexkraft.audio.Speaker
import com.kedharsairam.lexkraft.core.content.TableBlock
import com.kedharsairam.lexkraft.ui.theme.LocalInstrument

/**
 * A dialog: speaker letter in the margin, the target line in serif, the
 * translation beneath in muted sans. Tapping a target line speaks it.
 */
@Composable
internal fun DialogTable(block: TableBlock, speaker: Speaker?) {
    val t = LocalInstrument.current
    val hasSpeakerCol = block.header.firstOrNull()?.isBlank() == true
    val targetCol = if (hasSpeakerCol) 1 else 0
    val glossCol = if (hasSpeakerCol) 2 else 1
    val avatarColors = listOf(t.accent1, t.accent2, t.accent3)
    val playInteraction = remember { MutableInteractionSource() }
    val playPressed by playInteraction.collectIsPressedAsState()
    val playScale by animateFloatAsState(
        targetValue = if (playPressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
        label = "playPress",
    )

    if (speaker != null && speaker.status == Speaker.Status.Ready) {
        @OptIn(ExperimentalLayoutApi::class)
        FlowRow(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .graphicsLayer {
                        scaleX = playScale
                        scaleY = playScale
                    }
                    .clip(RoundedCornerShape(999.dp))
                    .background(Brush.horizontalGradient(listOf(t.accent1, t.accent2)))
                    .clickable(interactionSource = playInteraction, indication = null) {
                        block.rows.forEachIndexed { i, row ->
                            speaker.speak(row.getOrNull(targetCol) ?: "", queue = i != 0)
                        }
                    }
                    .padding(horizontal = 22.dp, vertical = 13.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PlayTriangle(12.dp, t.onAccent)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Play dialog · synthetic",
                        color = t.onAccent,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
            Text(
                "tap a line to hear it",
                color = t.inkMuted,
                fontSize = 11.sp,
                modifier = Modifier.weight(1f).align(Alignment.CenterVertically),
            )
        }
    }

    Column(Modifier.fillMaxWidth().padding(bottom = 14.dp)) {
        block.rows.forEachIndexed { r, row ->
            val speakerLabel = if (hasSpeakerCol) (row.getOrNull(0) ?: "") else ""
            val avatarColor = avatarColors[(speakerLabel.hashCode().mod(avatarColors.size) + avatarColors.size) % avatarColors.size]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .then(
                        if (speaker != null) Modifier.clickable {
                            speaker.speak(row.getOrNull(targetCol) ?: "")
                        } else Modifier
                    ),
                verticalAlignment = Alignment.Top,
            ) {
                if (hasSpeakerCol) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(avatarColor),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = speakerLabel,
                            color = t.onAccent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 18.dp))
                        .background(t.card.copy(alpha = 0.82f))
                        .border(1.dp, t.rule, RoundedCornerShape(topStart = 6.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 18.dp))
                        .padding(horizontal = 15.dp, vertical = 12.dp),
                ) {
                    Text(
                        text = inlineMarkdown(row.getOrNull(targetCol) ?: ""),
                        color = t.ink,
                        fontSize = 17.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.SansSerif,
                    )
                    val gloss = row.getOrNull(glossCol)
                    if (!gloss.isNullOrBlank()) {
                        Text(
                            text = inlineMarkdown(gloss, codeFamily = FontFamily.SansSerif),
                            color = t.inkMuted,
                            fontSize = 12.5.sp,
                            lineHeight = 17.sp,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Quotes
// ---------------------------------------------------------------------------
