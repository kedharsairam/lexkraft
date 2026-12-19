package com.kedharsairam.lexkraft.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kedharsairam.lexkraft.core.content.UnitDoc
import com.kedharsairam.lexkraft.ui.theme.LocalInstrument
import com.kedharsairam.lexkraft.ui.theme.Space

@Composable
internal fun LeafRail(
    unit: UnitDoc,
    current: Int,
    done: Set<String>,
    onSelect: (Int) -> Unit,
) {
    val t = LocalInstrument.current
    val listState = rememberLazyListState()
    // Keep the current tab in view when the leaf changes by tap or CTA.
    LaunchedEffect(current, unit.id) {
        val index = unit.leaves.indexOfFirst { it.index == current }
        if (index >= 0) {
            listState.animateScrollToItem(index)
        }
    }
    // Leaf names as plain text tabs: current is bright with an accent
    // underline, done tabs are brighter, upcoming are muted.
    // No pill backgrounds, labels stay visible, chrome stays flat.
    // Edge fades appear only where more tabs are hidden, so the strip
    // reads as scrollable without any extra chrome or indicators.
    val canScrollBackward by remember(listState) { derivedStateOf { listState.canScrollBackward } }
    val canScrollForward by remember(listState) { derivedStateOf { listState.canScrollForward } }
    val backFade = canScrollBackward
    val forwardFade = canScrollForward
    LazyRow(
        state = listState,
        modifier = Modifier
            .fillMaxWidth()
            // Fade the tabs themselves at whichever edge hides more
            // tabs. Masking the content (instead of a paper-coloured
            // overlay) keeps the glow background unbroken.
            .drawWithContent {
                if (!backFade && !forwardFade) {
                    drawContent()
                } else {
                    val fadeFraction = (36.dp.toPx() / size.width).coerceIn(0f, 0.5f)
                    val stops = floatArrayOf(0f, fadeFraction, 1f - fadeFraction, 1f)
                    val alphas = intArrayOf(
                        if (backFade) 0 else 255,
                        255,
                        255,
                        if (forwardFade) 0 else 255,
                    )
                    val colors = IntArray(alphas.size) { android.graphics.Color.argb(alphas[it], 0, 0, 0) }
                    val shader = android.graphics.LinearGradient(
                        0f, 0f, size.width, 0f, colors, stops,
                        android.graphics.Shader.TileMode.CLAMP,
                    )
                    val maskPaint = android.graphics.Paint().apply {
                        xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.DST_IN)
                        this.shader = shader
                    }
                    val canvas = drawContext.canvas.nativeCanvas
                    val saveCount = canvas.saveLayer(
                        android.graphics.RectF(0f, 0f, size.width, size.height),
                        null,
                    )
                    drawContent()
                    canvas.drawRect(0f, 0f, size.width, size.height, maskPaint)
                    canvas.restoreToCount(saveCount)
                }
            },
        horizontalArrangement = Arrangement.spacedBy(28.dp),
        contentPadding = PaddingValues(horizontal = Space.s20),
    ) {
        itemsIndexed(unit.leaves, key = { _, leaf -> leaf.index }) { _, leaf ->
            val isCurrent = leaf.index == current
            val isDone = done.contains("${unit.id}:${leaf.index}")
            val textColor by animateColorAsState(
                targetValue = if (isCurrent) t.ink else if (isDone) t.ink.copy(alpha = 0.78f) else t.inkMuted,
                animationSpec = tween(220),
                label = "tabColor",
            )
            val underline by animateFloatAsState(
                targetValue = if (isCurrent) 1f else 0f,
                animationSpec = tween(220, easing = FastOutSlowInEasing),
                label = "tabUnderline",
            )
            val tabInteraction = remember { MutableInteractionSource() }
            val tabPressed by tabInteraction.collectIsPressedAsState()
            val tabScale by animateFloatAsState(
                targetValue = if (tabPressed) 0.94f else 1f,
                animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
                label = "tabPress",
            )
            var labelWidthDp by remember { mutableStateOf(0.dp) }
            val density = LocalDensity.current
            // Clean tab strip: label vertically centred in a 48dp
            // bar, underline pinned to the bar's bottom edge and
            // spanning the label. Done state is colour only, no
            // tick glyphs shifting the text.
            Box(
                modifier = Modifier
                    .height(48.dp)
                    .graphicsLayer {
                        scaleX = tabScale
                        scaleY = tabScale
                    }
                    .semantics {
                        contentDescription = "Leaf ${leaf.index}: ${leaf.label}" +
                            if (isDone) ", completed" else if (isCurrent) ", current" else ""
                    }
                    .clickable(interactionSource = tabInteraction, indication = null) { onSelect(leaf.index) }
                    .padding(horizontal = 2.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = leaf.label,
                    color = textColor,
                    fontSize = 14.sp,
                    fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1,
                    softWrap = false,
                    textAlign = TextAlign.Center,
                    onTextLayout = { labelWidthDp = with(density) { it.size.width.toDp() } },
                )
                // Underline spans the label itself, flush with the
                // bar's bottom edge.
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .width(labelWidthDp)
                        .height(3.dp)
                        .graphicsLayer { alpha = underline }
                        .clip(RoundedCornerShape(999.dp))
                        .background(Brush.horizontalGradient(listOf(t.accent1, t.accent2)))
                )
            }
        }
        }
}
