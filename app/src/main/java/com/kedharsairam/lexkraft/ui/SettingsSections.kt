package com.kedharsairam.lexkraft.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.selection.selectable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import com.kedharsairam.lexkraft.ui.theme.Instrument
import com.kedharsairam.lexkraft.ui.theme.LexPalette
import com.kedharsairam.lexkraft.ui.theme.LexPalettes


/** Appearance: palette capsules plus the text-size row. */
@Composable
internal fun AppearanceSection(
    t: Instrument,
    selectedPalette: LexPalette,
    onSelectPalette: (LexPalette) -> Unit,
    textScale: Float,
    onSelectTextScale: (Float) -> Unit,
) {
        SectionHeader("APPEARANCE")
        // Palette capsules: 2x2 grid, tap applies instantly. No
        // names, the selected capsule carries the accent ring.
        LexPalettes.all.chunked(2).forEachIndexed { rowIndex, chunk ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                chunk.forEach { palette ->
                    val isSelected = palette.id == selectedPalette.id
                    val capInteraction = remember { MutableInteractionSource() }
                    val capPressed by capInteraction.collectIsPressedAsState()
                    val capScale by animateFloatAsState(
                        targetValue = if (capPressed) 0.97f else 1f,
                        animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
                        label = "paletteCapsulePress",
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .graphicsLayer {
                                scaleX = capScale
                                scaleY = capScale
                            }
                            .semantics { contentDescription = palette.displayName }
                            .clip(RoundedCornerShape(999.dp))
                            .background(t.card.copy(alpha = 0.82f))
                            .border(
                                if (isSelected) 2.dp else 1.dp,
                                if (isSelected) t.accent1 else t.rule,
                                RoundedCornerShape(999.dp),
                            )
                            .selectable(
                                selected = isSelected,
                                interactionSource = capInteraction,
                                indication = null,
                                role = Role.RadioButton,
                            ) { onSelectPalette(palette) },
                        contentAlignment = Alignment.Center,
                    ) {
                        // Colour dots inside the pill, as on the
                        // picker rows: bg + the three accents.
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(palette.bg, palette.accent1, palette.accent2, palette.accent3)
                                .forEach { dot ->
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(dot)
                                            .border(1.dp, t.rule, CircleShape),
                                    )
                                }
                        }
                    }
                }
                if (chunk.size < 2) Spacer(Modifier.weight(1f))
            }
            if (rowIndex < LexPalettes.all.chunked(2).lastIndex) Spacer(Modifier.height(12.dp))
        }
        Spacer(Modifier.height(18.dp))
        Text(
            text = "TEXT SIZE",
            color = t.inkMuted,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp,
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            listOf(1f to "Standard", 1.15f to "Large", 1.3f to "Extra large").forEach { (scale, label) ->
                val selected = textScale == scale
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .semantics { contentDescription = label }
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (selected) t.accent1 else t.card)
                        .border(1.dp, if (selected) t.accent1 else t.rule, RoundedCornerShape(999.dp))
                        .clickable { onSelectTextScale(scale) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        color = if (selected) t.paper else t.inkMuted,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                    )
                }
            }
        }

}
