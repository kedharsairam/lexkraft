package com.kedharsairam.lexkraft.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kedharsairam.lexkraft.audio.Speaker
import com.kedharsairam.lexkraft.core.content.UnitDoc
import com.kedharsairam.lexkraft.ui.theme.LocalInstrument
import com.kedharsairam.lexkraft.core.content.VocabGroup
import com.kedharsairam.lexkraft.core.content.parseVocabGroups

/** The unit's own vocabulary list, verbatim from its last section. */
@Composable
fun WordsScreen(
    onGear: () -> Unit,
    unit: UnitDoc,
    speaker: Speaker?,
    onBack: () -> Unit,
) {
    val t = LocalInstrument.current
    BackHandler { onBack() }
    val glowRadius = with(LocalDensity.current) { 900.dp.toPx() }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(t.paper)
            .background(
                Brush.radialGradient(
                    colors = listOf(t.glow1, t.paper),
                    center = Offset(0f, 0f),
                    radius = glowRadius,
                )
            )
            .background(
                Brush.radialGradient(
                    colors = listOf(t.glow2, t.paper.copy(alpha = 0f)),
                    center = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
                    radius = glowRadius,
                )
            )
            .systemBarsPadding(),
    ) {
        PlateHeader(
            language = unit.language,
            station = unit.station,
            subtitle = "Unit ${unit.number} / ${unit.totalUnits} · Vocabulary",
            onBack = onBack,
            onGear = onGear,
        )
        if (speaker?.status == Speaker.Status.Unavailable) {
            Box(Modifier.padding(horizontal = 20.dp, vertical = 10.dp)) {
                VoiceUnavailableNotice(unit.language)
            }
        }
        Box(Modifier.weight(1f)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberSaveableScrollState(unit.id))
                .padding(horizontal = 20.dp),
        ) {
            Spacer(Modifier.height(20.dp))
            Text(
                text = "Vocabulary",
                color = t.ink,
                fontSize = 25.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.3).sp,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = unit.entries,
                color = t.accent1,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(20.dp))
            val groups = remember(unit.id) { parseVocabGroups(unit.vocabulary) }
            if (groups.isEmpty()) {
                BlockColumn(blocks = unit.vocabulary, speaker = speaker, modifier = Modifier.fillMaxWidth())
            } else {
                groups.forEachIndexed { groupIndex, group ->
                    if (group.heading.isNotBlank()) {
                        // First heading follows the entries line's own
                        // 20dp gap; later headings get the standard
                        // 18dp above them. No double gap at the top.
                        if (groupIndex > 0) Spacer(Modifier.height(18.dp))
                        Text(
                            text = group.heading.uppercase(),
                            color = t.accent1,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.6.sp,
                        )
                        Spacer(Modifier.height(10.dp))
                    }
                    group.items.forEach { item ->
                        val rowInteraction = remember { MutableInteractionSource() }
                        val rowPressed by rowInteraction.collectIsPressedAsState()
                        val playScale by animateFloatAsState(
                            targetValue = if (rowPressed) 0.92f else 1f,
                            animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
                            label = "wordPlayPress",
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(
                                    interactionSource = rowInteraction,
                                    indication = null,
                                    enabled = speaker != null,
                                ) { speaker?.speak(item) }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = item,
                                color = t.ink,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f),
                            )
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .graphicsLayer {
                                        scaleX = playScale
                                        scaleY = playScale
                                    }
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(Brush.horizontalGradient(listOf(t.accent1, t.accent2))),
                                contentAlignment = Alignment.Center,
                            ) {
                                PlayTriangle(18.dp, t.onAccent)
                            }
                        }
                        Hairline(t.rule)
                    }
                }
                Spacer(Modifier.height(18.dp))
                Text(
                    text = "Tap a word to hear it · Synthetic voice",
                    color = t.inkMuted,
                    fontSize = 12.sp,
                )
            }
            // Clears the 48dp bottom fade so the last rows and
            // footer text rest fully above it at max scroll.
            Spacer(Modifier.height(60.dp))
        }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(48.dp)
                    .background(Brush.verticalGradient(listOf(Color.Transparent, t.paper))),
            )
        }
    }
}
