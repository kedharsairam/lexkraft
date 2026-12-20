package com.kedharsairam.lexkraft.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kedharsairam.lexkraft.core.content.CourseDoc
import com.kedharsairam.lexkraft.core.coverage.MeterReport
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.kedharsairam.lexkraft.ui.theme.LocalInstrument
import com.kedharsairam.lexkraft.ui.theme.Space
import com.kedharsairam.lexkraft.ui.theme.LocalReducedMotion
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.remember
import androidx.compose.animation.core.spring

/**
 * Home, the course as a trail (Aurora Path layout, Retro Pop treatment).
 *
 * One node per authored unit, alternating sides along a dashed path.
 * Done nodes are filled, the next unit is large and gradient-lit, later
 * nodes wait quietly. The ring and counts are measured facts only.
 */
@Composable
fun HomeScreen(
    scrollState: ScrollState,
    course: CourseDoc,
    done: Set<String>,
    report: MeterReport?,
    onOpenUnit: (unitIndex: Int, leafIndex: Int) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenMeter: () -> Unit,
    onOpenSession: () -> Unit = {},
    showLanguageHint: Boolean,
    onDismissLanguageHint: () -> Unit,
) {
    val t = LocalInstrument.current
    val units = course.units
    val totalUnits = units.firstOrNull()?.totalUnits ?: 60
    val progress = if (totalUnits > 0) units.size.toFloat() / totalUnits else 0f
    val reducedMotion = LocalReducedMotion.current
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(if (reducedMotion) 0 else 700, easing = FastOutSlowInEasing),
        label = "ringProgress",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(t.paper)
            .systemBarsPadding(),
    ) {
        // Soft colour glows from the selected palette, behind everything.
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(t.glow1, androidx.compose.ui.graphics.Color.Transparent),
                    center = Offset(size.width * 0.15f, 0f),
                    radius = 540.dp.toPx(),
                ),
                radius = 540.dp.toPx(),
                center = Offset(size.width * 0.15f, 0f),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(t.glow2, androidx.compose.ui.graphics.Color.Transparent),
                    center = Offset(size.width * 0.95f, size.height * 0.75f),
                    radius = 540.dp.toPx(),
                ),
                radius = 540.dp.toPx(),
                center = Offset(size.width * 0.95f, size.height * 0.75f),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = Space.s20),
        ) {
            Spacer(Modifier.height(20.dp))
            val languageEntry = LANGUAGE_CATALOGUE.firstOrNull {
                it.englishName.equals(course.language, ignoreCase = true)
            } ?: catalogueEntryForLocale(course.locale)
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    modifier = Modifier.weight(1f),
                    text = buildAnnotatedString {
                    append("Your ")
                    withStyle(
                        SpanStyle(
                            brush = Brush.horizontalGradient(listOf(t.accent1, t.accent2))
                        )
                    ) { append("trail") }
                    append(" continues.")
                },
                color = t.ink,
                fontSize = 31.sp,
                lineHeight = 36.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp,
                style = androidx.compose.ui.text.TextStyle(
                    textDirection = androidx.compose.ui.text.style.TextDirection.Ltr
                ),
            )
                Spacer(Modifier.width(12.dp))
                GearButton(onOpenSettings)
            }
            Spacer(Modifier.height(18.dp))

            val cardShape = RoundedCornerShape(24.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) {
                        contentDescription = if (report != null) {
                            "Reading meter. ${report.cefr.label}. ${report.formsKnown} forms known. Open reading meter"
                        } else {
                            "${units.size} of $totalUnits units"
                        }
                    }
                    .clip(cardShape)
                    .background(t.card.copy(alpha = 0.82f))
                    .border(1.dp, t.rule, cardShape)
                    .then(if (report != null) Modifier.clickable { onOpenMeter() } else Modifier)
                    .padding(horizontal = 18.dp, vertical = 16.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(64.dp), contentAlignment = Alignment.Center) {
                        Canvas(Modifier.size(64.dp)) {
                            drawArc(
                                color = t.rule,
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = 7.dp.toPx()),
                            )
                            drawArc(
                                color = t.accent1,
                                startAngle = -90f,
                                sweepAngle = 360f * animatedProgress,
                                useCenter = false,
                                style = Stroke(width = 7.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round),
                            )
                        }
                        Text(
                            text = "${(animatedProgress * 100).toInt()}%",
                            color = t.ink,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .border(1.dp, t.rule, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (languageEntry != null) {
                                    FlagIcon(languageEntry.id, 24.dp)
                                } else {
                                    Text(
                                        text = course.language.take(2).uppercase(),
                                        color = t.ink,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                            Spacer(Modifier.width(7.dp))
                            Text(
                                text = "${(languageEntry?.nativeName ?: course.language).uppercase()} · A1-B2 PATH",
                                color = t.inkMuted,
                                fontSize = 11.sp,
                                letterSpacing = 1.2.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "${units.size} of $totalUnits units",
                            color = t.ink,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Episodes in order. You stop where you stop.",
                            color = t.inkMuted,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                        )
                    }
                }
                if (report != null) {
                    Spacer(Modifier.height(14.dp))
                    Box(Modifier.fillMaxWidth().height(1.dp).background(t.rule))
                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${report.percentText}%",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            style = androidx.compose.ui.text.TextStyle(
                                brush = Brush.horizontalGradient(listOf(t.accent1, t.accent2))
                            ),
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "reading meter · ${report.cefr.label} · ${report.formsKnown} forms known",
                            color = t.inkMuted,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            modifier = Modifier.weight(1f),
                        )
                        ArrowRightIcon(18.dp, t.inkMuted)
                    }
                }
            }
            // Continue pill: first unfinished episode, one tap back in.
            val continueTarget = units.withIndex().firstOrNull { (_, unit) ->
                (1..unit.leaves.size).any { leaf -> !done.contains("${unit.id}:$leaf") }
            }
            if (continueTarget != null) {
                val (continueIndex, continueUnit) = continueTarget
                val nextLeaf = (1..continueUnit.leaves.size).firstOrNull { leaf ->
                    !done.contains("${continueUnit.id}:$leaf")
                } ?: 1
                Spacer(Modifier.height(16.dp))
                val continueInteraction = remember { MutableInteractionSource() }
                val continuePressed by continueInteraction.collectIsPressedAsState()
                val continueScale by animateFloatAsState(
                    targetValue = if (continuePressed) 0.97f else 1f,
                    animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
                    label = "continuePress",
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .graphicsLayer {
                            scaleX = continueScale
                            scaleY = continueScale
                        }
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.horizontalGradient(listOf(t.accent1, t.accent2)))
                        .clickable(interactionSource = continueInteraction, indication = null) {
                            onOpenUnit(continueIndex, nextLeaf)
                        }
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Continue · Episode ${continueUnit.number}: ${continueUnit.title}",
                        color = t.paper,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    ArrowRightIcon(18.dp, t.paper)
                }
            }
            // Ten-minute session: one scene, one dictation, one drill.
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(t.card)
                    .border(1.dp, t.rule, RoundedCornerShape(16.dp))
                    .clickable { onOpenSession() }
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Today in about 10 minutes",
                        color = t.ink,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "One scene, one dictation, one quick drill.",
                        color = t.inkMuted,
                        fontSize = 12.5.sp,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
                ArrowRightIcon(18.dp, t.inkMuted)
            }
            if (showLanguageHint) {
                Spacer(Modifier.height(18.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(t.card.copy(alpha = 0.82f))
                        .border(1.dp, t.rule, RoundedCornerShape(20.dp))
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "Switch language anytime",
                                color = t.ink,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "Tap the gear, then Language. Progress in each language is saved separately on this device.",
                                color = t.inkMuted,
                                fontSize = 12.5.sp,
                                lineHeight = 17.sp,
                                modifier = Modifier.padding(top = 2.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        val gotItInteraction = remember { MutableInteractionSource() }
                        val gotItPressed by gotItInteraction.collectIsPressedAsState()
                        val gotItScale by animateFloatAsState(
                            targetValue = if (gotItPressed) 0.96f else 1f,
                            animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
                            label = "gotItPress",
                        )
                        Box(
                            modifier = Modifier
                                .heightIn(min = 44.dp)
                                .graphicsLayer {
                                    scaleX = gotItScale
                                    scaleY = gotItScale
                                }
                                .clip(RoundedCornerShape(999.dp))
                                .clickable(interactionSource = gotItInteraction, indication = null) { onDismissLanguageHint() }
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "Got it",
                                color = t.accent1,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(26.dp))

            TrailSection(
                units = units,
                done = done,
                totalUnits = totalUnits,
                t = t,
                onOpenUnit = onOpenUnit,
            )
            Spacer(Modifier.height(28.dp))
            if (course.locale.startsWith("de", ignoreCase = true)) {
                Text(
                    text = "German is FSI Category II: 828 classroom hours to ILR 3 in speaking and listening. " +
                        "A solo learner at ×1.3 is about 1,076 hours, our estimate, not a CEFR figure; " +
                        "CEFR publishes no hours.",
                    color = t.inkMuted,
                    fontSize = 11.5.sp,
                    lineHeight = 17.sp,
                )
                Spacer(Modifier.height(Space.s12))
            }
            Text(
                text = "Course works fully offline. No accounts, no microphone permission.",
                color = t.inkMuted,
                fontSize = 11.5.sp,
                lineHeight = 17.sp,
            )
            // Clears the 72dp bottom fade below, so the footer text
            // rests fully above it at max scroll instead of dimming
            // under the gradient.
            Spacer(Modifier.height(84.dp))
        }
        // Soft fade where the trail scrolls under the viewport edge.
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(72.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            androidx.compose.ui.graphics.Color.Transparent,
                            t.paper,
                        )
                    )
                ),
        )
    }
}
