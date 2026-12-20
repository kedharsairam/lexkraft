package com.kedharsairam.lexkraft.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kedharsairam.lexkraft.audio.Speaker
import com.kedharsairam.lexkraft.core.content.Block
import com.kedharsairam.lexkraft.core.content.ListBlock
import com.kedharsairam.lexkraft.core.content.ParaBlock
import com.kedharsairam.lexkraft.core.content.QuoteBlock
import com.kedharsairam.lexkraft.core.content.TableBlock
import com.kedharsairam.lexkraft.ui.theme.LocalInstrument
import com.kedharsairam.lexkraft.ui.theme.LocalReducedMotion
import android.content.Intent
import android.provider.Settings
import androidx.compose.ui.platform.LocalContext

/** A 1dp hairline. The Instrument language has no shadows, only rules. */
@Composable
fun Hairline(color: Color, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(1.dp).background(color))
}

/** Scroll state that survives tab switches (screens leave composition). */
@Composable
fun rememberSaveableScrollState(key: String? = null): ScrollState =
    rememberSaveable(key = key, saver = ScrollState.Saver) { ScrollState(0) }

/**
 * Shown when the device has no voice installed for the course language,
 * so missing play buttons explain themselves instead of vanishing
 * silently. The fix lives in Android Settings, not in the app.
 */
@Composable
fun VoiceUnavailableNotice(language: String) {
    val t = LocalInstrument.current
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(t.card.copy(alpha = 0.82f))
            .border(1.dp, t.rule, RoundedCornerShape(20.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Text(
            text = "Voice unavailable on this device",
            color = t.ink,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = "Install the $language voice in Android Settings, under " +
                "Text-to-speech output, then reopen this lesson. Words and " +
                "dialogues need it to speak.",
            color = t.inkMuted,
            fontSize = 12.5.sp,
            lineHeight = 17.sp,
            modifier = Modifier.padding(top = 2.dp),
        )
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .heightIn(min = 44.dp)
                .clip(RoundedCornerShape(999.dp))
                .border(1.dp, t.rule, RoundedCornerShape(999.dp))
                .clickable {
                    context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                }
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Open Text-to-speech settings",
                color = t.accent1,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
fun BlockColumn(
    blocks: List<Block>,
    speaker: Speaker?,
    modifier: Modifier = Modifier,
    ruledAfter: Boolean = false,
    passageTitle: String? = null,
    wordMeanings: Map<String, String> = emptyMap(),
    choices: Map<String, Int> = emptyMap(),
    choiceScope: String = "",
    onChoiceMade: (String, Int) -> Unit = { _, _ -> },
    countryCode: String = "DE",
    reasonCode: String = "JOB",
    unitId: String = "",
) {
    Column(modifier) {
        blocks.forEach { block ->
            when (block) {
                is ParaBlock -> {
                    ParaView(block.text)
                    if (ruledAfter) {
                        when {
                            block.text.contains("6.1 Copy") -> RuledLines(1)
                            block.text.contains("6.2 Transform") -> RuledLines(1)
                            block.text.contains("6.3 Compose") -> RuledLines(4)
                        }
                    }
                }
                is TableBlock -> TableView(block, speaker, wordMeanings, choices, choiceScope, onChoiceMade, countryCode, reasonCode)
                is QuoteBlock -> {
                    // Cross-leaf memory: a [1]/[2] quote belongs to the
                    // choice made in this unit's Scene leaf (leaf 1).
                    // No choice stored yet shows both variants.
                    val quoteBranch = numericBranch(block.text)
                    val sceneChoice = if (unitId.isNotBlank()) {
                        choices["$unitId-leaf1#0"] ?: choices["$unitId-leaf1"]
                    } else {
                        null
                    }
                    if (quoteBranch == null || unitId.isBlank() || sceneChoice == null || sceneChoice == quoteBranch) {
                        val stripped = block.copy(
                            text = block.text.replace(Regex("^\\[\\d+\\]\\s*"), ""),
                        )
                        QuoteView(stripped, speaker, passageTitle)
                    }
                }
                is ListBlock -> ListView(block)
            }
        }
    }
}

@Composable
private fun ParaView(text: String) {
    val t = LocalInstrument.current
    // A paragraph that is nothing but one bold phrase is a construction heading.
    val isHead = text.length < 160 &&
        text.startsWith("**") &&
        text.endsWith("**") &&
        text.indexOf("**", 2) == text.length - 2
    Text(
        text = inlineMarkdown(text),
        color = t.ink,
        fontSize = if (isHead) 15.5.sp else 14.5.sp,
        lineHeight = if (isHead) 22.sp else 21.sp,
        fontWeight = if (isHead) FontWeight.Medium else FontWeight.Normal,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = if (isHead) 8.dp else 0.dp, bottom = if (isHead) 4.dp else 12.dp),
    )
}

@Composable
fun GhostText(
    label: String,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
) {
    val t = LocalInstrument.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
        label = "ghostPress",
    )
    Box(
        modifier = modifier
            .heightIn(min = 44.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(999.dp))
            .background(t.card)
            .border(1.dp, t.rule, RoundedCornerShape(999.dp))
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(Modifier.width(7.dp))
            }
            Text(
                text = label,
                color = t.ink,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.2.sp,
            )
            if (trailingIcon != null) {
                Spacer(Modifier.width(7.dp))
                trailingIcon()
            }
        }
    }
}

@Composable
private fun RuledLines(lines: Int) {
    val t = LocalInstrument.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp),
    ) {
        repeat(lines) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
            ) {
                Box(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(t.inkMuted.copy(alpha = 0.55f)),
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Tables
// ---------------------------------------------------------------------------

@Composable
private fun QuoteView(block: QuoteBlock, speaker: Speaker?, passageTitle: String? = null) {
    val t = LocalInstrument.current
    val reducedMotion = LocalReducedMotion.current
    var open by remember(block) { mutableStateOf(false) }
    val playInteraction = remember { MutableInteractionSource() }
    val playPressed by playInteraction.collectIsPressedAsState()
    val playScale by animateFloatAsState(
        targetValue = if (playPressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
        label = "playPress",
    )

    if (block.reveal) {
        Column {
            AnimatedVisibility(
                visible = open,
                enter = expandVertically(tween(if (reducedMotion) 0 else 220, easing = FastOutSlowInEasing)) + fadeIn(tween(if (reducedMotion) 0 else 220)),
                exit = shrinkVertically(tween(if (reducedMotion) 0 else 170)) + fadeOut(tween(if (reducedMotion) 0 else 150)),
            ) {
                Text(
                    text = inlineMarkdown(block.text),
                    color = t.ink,
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                )
            }
            GhostText(if (open) "Hide answer" else "Show answer") { open = !open }
            Spacer(Modifier.height(12.dp))
        }
        return
    }

    if (block.transcript) {
        Column(Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (speaker != null && speaker.status == Speaker.Status.Ready) {
                    Box(
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .graphicsLayer {
                                scaleX = playScale
                                scaleY = playScale
                            }
                            .clip(RoundedCornerShape(999.dp))
                            .background(Brush.horizontalGradient(listOf(t.accent1, t.accent2)))
                            .clickable(interactionSource = playInteraction, indication = null) { speaker.speak(block.text) }
                            .padding(horizontal = 22.dp, vertical = 13.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PlayTriangle(12.dp, t.onAccent)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Play · synthetic",
                                color = t.onAccent,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                }
                GhostText(if (open) "Hide transcript" else "Show transcript") { open = !open }
            }

        }
        AnimatedVisibility(
            visible = open,
            enter = expandVertically(tween(if (reducedMotion) 0 else 240, easing = FastOutSlowInEasing)) + fadeIn(tween(if (reducedMotion) 0 else 240)),
            exit = shrinkVertically(tween(if (reducedMotion) 0 else 180)) + fadeOut(tween(if (reducedMotion) 0 else 160)),
        ) {
            Text(
                text = inlineMarkdown(block.text),
                color = t.inkMuted,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
            )
        }
        if (!open) {
            Spacer(Modifier.height(4.dp))
        }
        return
    }

    // A Use passage that opens by repeating the leaf title drops the
    // repetition: the title directly above already says it.
    val plainText = if (passageTitle != null) stripTitlePrefix(block.text, passageTitle) else block.text
    Text(
        text = inlineMarkdown(plainText, boldColor = t.accent1),
        color = t.ink,
        fontSize = 16.5.sp,
        lineHeight = 25.sp,
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal,
        modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
    )
}

// ---------------------------------------------------------------------------
// Lists
// ---------------------------------------------------------------------------

@Composable
private fun ListView(block: ListBlock) {
    val t = LocalInstrument.current
    val reducedMotion = LocalReducedMotion.current
    Column(Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
        block.items.forEachIndexed { i, item ->
            val arrow = item.indexOf("→")
            var open by remember(block, i) { mutableStateOf(false) }
            Row(Modifier.fillMaxWidth().padding(bottom = 9.dp)) {
                Text(
                    text = if (block.ordered) "${i + 1}." else "·",
                    color = t.inkMuted,
                    fontSize = 12.sp,
                    modifier = Modifier.width(20.dp).padding(top = 2.dp),
                )
                Column(Modifier.weight(1f)) {
                    if (arrow >= 0) {
                        Row(verticalAlignment = Alignment.Top) {
                            Text(
                                text = inlineMarkdown(item.substring(0, arrow).trimEnd()),
                                color = t.ink,
                                fontSize = 14.5.sp,
                                lineHeight = 20.sp,
                                modifier = Modifier.weight(1f),
                            )
                            if (!open) {
                                Spacer(Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .heightIn(min = 44.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(t.card.copy(alpha = 0.82f))
                                        .border(1.dp, t.rule, RoundedCornerShape(999.dp))
                                        .clickable { open = true }
                                        .padding(horizontal = 14.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "Show answer",
                                        color = t.ink,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }
                        AnimatedVisibility(
                            visible = open,
                            enter = expandVertically(tween(if (reducedMotion) 0 else 220, easing = FastOutSlowInEasing)) + fadeIn(tween(if (reducedMotion) 0 else 220)),
                            exit = shrinkVertically(tween(if (reducedMotion) 0 else 160)) + fadeOut(tween(if (reducedMotion) 0 else 140)),
                        ) {
                            Text(
                                text = inlineMarkdown(item.substring(arrow + 1).trim()),
                                color = t.ink,
                                fontSize = 15.5.sp,
                                lineHeight = 22.sp,
                                fontFamily = FontFamily.Serif,
                                modifier = Modifier.padding(top = 3.dp),
                            )
                        }
                    } else {
                        Text(
                            text = inlineMarkdown(item),
                            color = t.ink,
                            fontSize = 14.5.sp,
                            lineHeight = 20.sp,
                        )
                    }
                }
            }
        }
    }
}
