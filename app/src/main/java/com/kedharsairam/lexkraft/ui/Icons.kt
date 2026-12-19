package com.kedharsairam.lexkraft.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.kedharsairam.lexkraft.ui.theme.LocalInstrument
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.graphicsLayer

/**
 * Filled play triangle, drawn as a vector so it is identical wherever
 * it appears (pills, table trails, word tiles). The tip is biased right
 * of centre because a geometrically centred triangle reads left-heavy.
 */
@Composable
fun PlayTriangle(size: Dp, color: Color, modifier: Modifier = Modifier) {
    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = color, modifier = modifier.size(size))
}

/** Stroke check mark, drawn as a vector (see [PlayTriangle]). */
@Composable
fun CheckMarkIcon(size: Dp, color: Color, modifier: Modifier = Modifier) {
    Icon(Icons.Filled.Check, contentDescription = null, tint = color, modifier = modifier.size(size))
}

/**
 * Settings gear, drawn as a vector: six teeth around a disc with a
 * punched centre (the hole takes the surface colour behind the icon).
 */
@Composable
fun GearIcon(size: Dp, color: Color, holeColor: Color, modifier: Modifier = Modifier) {
    Icon(Icons.Filled.Settings, contentDescription = null, tint = color, modifier = modifier.size(size))
}


/** Global settings shortcut: gear in a ghost circle, top-right everywhere. */
@Composable
fun GearButton(onClick: () -> Unit) {
    val t = LocalInstrument.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
        label = "gearPress",
    )
    Box(
        modifier = Modifier
            .size(48.dp)
            .semantics { contentDescription = "Settings" }
            .clickable(interactionSource = interaction, indication = null) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(CircleShape)
                .background(t.card)
                .border(1.dp, t.rule, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            GearIcon(20.dp, t.ink, t.card)
        }
    }
}

/** Chevron pointing forward (mirrored in RTL), drawn as a vector. */
@Composable
fun ChevronRightIcon(size: Dp, color: Color, modifier: Modifier = Modifier) {
    val rtl = androidx.compose.ui.platform.LocalLayoutDirection.current ==
        androidx.compose.ui.unit.LayoutDirection.Rtl
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val tipX = if (rtl) w * 0.36f else w * 0.64f
        val tailX = if (rtl) w * 0.64f else w * 0.36f
        val sw = w * 0.11f
        drawLine(color, Offset(tailX, h * 0.22f), Offset(tipX, h * 0.5f), strokeWidth = sw, cap = StrokeCap.Round)
        drawLine(color, Offset(tipX, h * 0.5f), Offset(tailX, h * 0.78f), strokeWidth = sw, cap = StrokeCap.Round)
    }
}

/** Exit glyph (arrow leaving a bracket), drawn as a vector. */
@Composable
fun LogoutIcon(size: Dp, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.10f
        val bx = w * 0.34f
        val top = h * 0.16f
        val bot = h * 0.84f
        // Bracket: top arm, spine, bottom arm (open on the exit side).
        drawLine(color, Offset(w * 0.60f, top), Offset(bx, top), strokeWidth = sw, cap = StrokeCap.Round)
        drawLine(color, Offset(bx, top), Offset(bx, bot), strokeWidth = sw, cap = StrokeCap.Round)
        drawLine(color, Offset(bx, bot), Offset(w * 0.60f, bot), strokeWidth = sw, cap = StrokeCap.Round)
        // Arrow shaft and head, exiting right through the opening.
        val mid = h * 0.5f
        drawLine(color, Offset(w * 0.30f, mid), Offset(w * 0.74f, mid), strokeWidth = sw, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.56f, h * 0.34f), Offset(w * 0.76f, mid), strokeWidth = sw, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.76f, mid), Offset(w * 0.56f, h * 0.66f), strokeWidth = sw, cap = StrokeCap.Round)
    }
}

/** Chevron pointing down (the language switcher), drawn as a vector. */
@Composable
fun ChevronDownIcon(size: Dp, color: Color, modifier: Modifier = Modifier) {
    Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = color, modifier = modifier.size(size))
}

/**
 * Forward arrow, drawn as a vector. Mirrors automatically in RTL;
 * [flip] reverses it for back-direction uses (Previous).
 */
@Composable
fun ArrowRightIcon(size: Dp, color: Color, modifier: Modifier = Modifier, flip: Boolean = false) {
    val vec = if (flip) Icons.AutoMirrored.Filled.ArrowBack else Icons.AutoMirrored.Filled.ArrowForward
    Icon(vec, contentDescription = null, tint = color, modifier = modifier.size(size))
}

/**
 * Warning triangle, drawn as a vector (the load-failure state).
 * Geometry is centred on the icon box: the triangle's bounding
 * box is centred at the box centre, and the exclamation sits on
 * the triangle's vertical axis at its visual centroid.
 */
@Composable
fun WarningTriangleIcon(size: Dp, color: Color, holeColor: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val w = this.size.width * 0.92f
        val h = this.size.height * 0.86f
        // Optical centre: bounding box shifted 4dp up so the
        // apex-to-top-arc margin matches the base-corners-to-arc
        // margin, geometric centring alone reads as floating high
        // inside a circle (verified by pixel measurement).
        val ty = cy - 4.dp.toPx()
        val path = Path().apply {
            moveTo(cx, ty - h / 2f)
            lineTo(cx + w / 2f, ty + h / 2f)
            lineTo(cx - w / 2f, ty + h / 2f)
            close()
        }
        drawPath(path, color)
        // Round the corners with a same-colour round-join stroke so
        // the triangle reads as a finished glyph, not a sharp polygon.
        drawPath(
            path,
            color,
            style = Stroke(width = 3.dp.toPx(), join = StrokeJoin.Round),
        )
        val barW = 2.5.dp.toPx()
        val barTop = ty - h * 0.06f
        val barBottom = barTop + h * 0.30f
        drawLine(
            holeColor,
            Offset(cx, barTop),
            Offset(cx, barBottom),
            strokeWidth = barW,
            cap = StrokeCap.Round,
        )
        drawCircle(
            holeColor,
            radius = barW * 0.55f,
            center = Offset(cx, barBottom + barW * 1.1f),
        )
    }
}

/** Circular refresh arrow, drawn as a vector (the load-failure Retry). */
@Composable
fun RefreshIcon(size: Dp, color: Color, modifier: Modifier = Modifier) {
    Icon(Icons.Filled.Refresh, contentDescription = null, tint = color, modifier = modifier.size(size))
}




/** Ruled lines for the Write leaf's copy/transform/compose steps. */
