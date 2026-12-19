package com.kedharsairam.lexkraft.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import com.kedharsairam.lexkraft.core.coverage.Confidence
import com.kedharsairam.lexkraft.core.coverage.MeterReport
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.kedharsairam.lexkraft.ui.theme.LocalInstrument
import com.kedharsairam.lexkraft.ui.theme.LocalReducedMotion
import com.kedharsairam.lexkraft.ui.theme.Shape
import com.kedharsairam.lexkraft.ui.theme.Space

private val Tabular = TextStyle(
    fontFeatureSettings = "tnum",
    textDirection = androidx.compose.ui.text.style.TextDirection.Ltr,
)
private val LtrText = TextStyle(textDirection = androidx.compose.ui.text.style.TextDirection.Ltr)

/**
 * The meter. One number, and the four gates beneath it.
 *
 * The caption says "of everyday vocabulary", never "of everyday speech", the
 * curve measures vocabulary, and listening would not follow from it. See spec §0.1.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MeterScreen(
    report: MeterReport,
    onBack: () -> Unit,
    onGear: () -> Unit,
) {
    val t = LocalInstrument.current
    val reducedMotion = LocalReducedMotion.current
    val animatedCoverage by animateFloatAsState(
        targetValue = report.coverage.toFloat(),
        animationSpec = tween(if (reducedMotion) 0 else 650, easing = FastOutSlowInEasing),
        label = "meterCoverage",
    )
    val animatedMarker by animateFloatAsState(
        targetValue = report.markerPosition,
        animationSpec = tween(if (reducedMotion) 0 else 650, easing = FastOutSlowInEasing),
        label = "meterMarker",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(t.paper)
            .systemBarsPadding()
            // Scrollable, not compressed. At 2.0x font scale the content is taller
            // than the screen, and clipping it would hide the footer claim, which
            // is the one piece of text that must never be cut off.
            .verticalScroll(rememberSaveableScrollState("meterScroll"))
            .padding(horizontal = Space.s20),
    ) {
        Spacer(Modifier.height(Space.s12))

        // ---- header -------------------------------------------------------
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircleBackButton(onBack)
            Spacer(Modifier.width(Space.s12))
            Text(
                text = "UNITS · PROGRESS",
                color = t.inkMuted,
                fontSize = 11.sp,
                letterSpacing = 1.6.sp,
                modifier = Modifier.weight(1f),
            )
            GearButton(onGear)
        }
        Spacer(Modifier.height(Space.md))
        Text(
            text = "Reading progress",
            color = t.ink,
            fontSize = 31.sp,
            lineHeight = 36.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.5).sp,
        )
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = report.language.uppercase(),
                color = t.inkMuted,
                fontSize = 12.sp,
                letterSpacing = 1.2.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.width(10.dp))
            ConfidenceBadge(report.confidence)
        }

        Spacer(Modifier.height(Space.lg))

        // ---- the number ---------------------------------------------------
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = String.format(java.util.Locale.US, "%.1f", animatedCoverage * 100),
                fontSize = 64.sp,
                lineHeight = 64.sp,
                fontWeight = FontWeight.Medium,
                style = Tabular.copy(
                    brush = Brush.horizontalGradient(listOf(t.accent1, t.accent2))
                ),
            )
            Text(
                text = "%",
                color = t.accent1,
                fontSize = 26.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 10.dp, start = 2.dp),
            )
        }

        Text(
            text = "of everyday vocabulary",
            color = t.inkMuted,
            fontSize = 15.sp,
            style = LtrText,
        )

        Spacer(Modifier.height(Space.lg))

        CoverageScale(markerPosition = animatedMarker, description = "Vocabulary coverage scale from A1 to B2. Current level: ${report.cefr.label}.")

        // Labels centred under their ticks at exact quarters
        // (SpaceBetween would misalign the middle labels).
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val labelHalf = 7.dp
            Text(
                text = "A1",
                color = t.inkMuted,
                fontSize = 11.sp,
                style = Tabular,
                modifier = Modifier.align(Alignment.TopStart),
            )
            Text(
                text = "A2",
                color = t.inkMuted,
                fontSize = 11.sp,
                style = Tabular,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = maxWidth * 0.25f - labelHalf),
            )
            Text(
                text = "B1",
                color = t.inkMuted,
                fontSize = 11.sp,
                style = Tabular,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = maxWidth * 0.5f - labelHalf),
            )
            Text(
                text = "B2",
                color = t.inkMuted,
                fontSize = 11.sp,
                style = Tabular,
                modifier = Modifier.align(Alignment.TopEnd),
            )
        }

        Spacer(Modifier.height(Space.md))

        Text(
            text = report.cefr.label,
            color = t.ink,
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
            style = LtrText,
        )
        Text(
            text = "reading level, not a certification",
            color = t.inkMuted,
            fontSize = 12.sp,
            style = LtrText,
        )

        Spacer(Modifier.height(Space.lg))
        Hairline()
        Spacer(Modifier.height(Space.md))

        // ---- the arithmetic ----------------------------------------------
        StatRow("Forms known", formatCount(report.formsKnown))
        Spacer(Modifier.height(Space.sm))
        StatRow(
            "Next form is worth",
            report.nextFormPriceText,
            accent = t.signal,
        )
        report.nextBand?.let { band ->
            Spacer(Modifier.height(Space.sm))
            StatRow(
                "To ${band.code}",
                report.formsToNextBand?.let { "${formatCount(it)} forms" } ?: "-",
                accent = t.ink,
            )
        }

        Spacer(Modifier.height(Space.xl))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(t.card.copy(alpha = 0.82f))
                .border(1.dp, t.rule, RoundedCornerShape(20.dp))
                .padding(horizontal = 18.dp, vertical = 16.dp),
        ) {
            Text(
                text = "MOST FREQUENT WORDS FIRST",
                color = t.accent1,
                fontSize = 11.sp,
                letterSpacing = 0.8.sp,
                fontWeight = FontWeight.Medium,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "The head of the curve counts most, the next form is worth ${report.nextFormPriceText}.",
                color = t.inkMuted,
                fontSize = 12.5.sp,
                lineHeight = 17.sp,
            )
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth().height(104.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                val heights = listOf(104, 86, 70, 58, 47, 39, 32, 27, 22, 18, 15, 12)
                val alphas = listOf(1f, 0.92f, 0.84f, 0.76f, 0.68f, 0.60f, 0.53f, 0.47f, 0.41f, 0.36f, 0.31f, 0.27f)
                heights.forEachIndexed { i, h ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(h.dp)
                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                            .background(t.accent1.copy(alpha = alphas[i])),
                    )
                }
            }
            Box(Modifier.fillMaxWidth().height(2.dp).background(t.rule))
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("most frequent", color = t.inkMuted, fontSize = 11.sp, lineHeight = 14.sp)
                Text("less frequent", color = t.inkMuted, fontSize = 11.sp, lineHeight = 14.sp)
            }
        }

        Spacer(Modifier.height(Space.md))

        Text(
            text = "Forms known counts the vocabulary of units you have finished " +
                "(all eight leaves), priced against the measured frequency curve. " +
                "Finished units are priced from the top of the frequency list down: " +
                "the commonest forms first, so this is an estimate, not a word-by-word test. " +
                "The badge says how strong that curve is.",
            color = t.inkMuted,
            fontSize = 11.5.sp,
            lineHeight = 17.sp,
            style = LtrText,
        )

        Spacer(Modifier.height(Space.lg))
    }
}

@Composable
private fun CoverageScale(markerPosition: Float, description: String) {
    val t = LocalInstrument.current
    val ruleColor = t.rule
    val signal = t.signal
    val ink = t.ink

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(26.dp)
            .semantics { contentDescription = description },
    ) {
        val y = size.height / 2f
        val hair = 1.dp.toPx()

        drawLine(ruleColor, Offset(0f, y), Offset(size.width, y), strokeWidth = hair)
        for (i in 0..4) {
            val x = size.width * i / 4f
            drawLine(ruleColor, Offset(x, y - 5.dp.toPx()), Offset(x, y + 5.dp.toPx()), hair)
        }

        val rawMx = (size.width * markerPosition).coerceIn(0f, size.width)
        val mx = if (layoutDirection == LayoutDirection.Rtl) size.width - rawMx else rawMx
        drawLine(signal, Offset(mx, 0f), Offset(mx, size.height), hair * 2.5f)
        drawCircle(signal, radius = 5.dp.toPx(), center = Offset(mx, y))
    }
}

@Composable
private fun StatRow(label: String, value: String, accent: Color? = null) {
    val t = LocalInstrument.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // The label yields width first: at 2.0x a fixed label and a fixed value
        // collide with no gap at all, which is how "Next form is worth" ended up
        // printing straight into "+0.004%".
        Text(
            text = label,
            color = t.inkMuted,
            fontSize = 13.sp,
            style = LtrText,
            modifier = Modifier.weight(1f, fill = false),
        )
        Spacer(Modifier.width(Space.sm))
        Text(
            text = value,
            color = accent ?: t.ink,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            style = Tabular,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f, fill = false),
        )
    }
}

@Composable
private fun Hairline() {
    val t = LocalInstrument.current
    Spacer(Modifier.fillMaxWidth().height(1.dp).background(t.rule))
}

@Composable
private fun ConfidenceBadge(confidence: Confidence) {
    val t = LocalInstrument.current
    val label = when (confidence) {
        Confidence.A -> "MEASURED"
        Confidence.B -> "LIMITED DATA"
        Confidence.C -> "WEAK DATA"
    }
    Text(
        text = label,
        color = if (confidence == Confidence.A) t.inkMuted else t.signal,
        fontSize = 11.sp,
        letterSpacing = 1.2.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.border(
            width = 1.dp,
            color = if (confidence == Confidence.A) t.rule else t.signal,
            shape = RoundedCornerShape(999.dp),
        ).padding(horizontal = 6.dp, vertical = 3.dp),
    )
}

private fun formatCount(n: Int): String {
    val s = n.toString()
    val sb = StringBuilder()
    for ((i, c) in s.withIndex()) {
        if (i > 0 && (s.length - i) % 3 == 0) sb.append(',')
        sb.append(c)
    }
    return sb.toString()
}
