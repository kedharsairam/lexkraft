package com.kedharsairam.lexkraft.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kedharsairam.lexkraft.audio.Speaker
import com.kedharsairam.lexkraft.core.content.TableBlock
import com.kedharsairam.lexkraft.core.content.UnitDoc
import com.kedharsairam.lexkraft.core.content.parseVocabGroups
import com.kedharsairam.lexkraft.ui.theme.LocalInstrument
import com.kedharsairam.lexkraft.ui.theme.LocalReducedMotion
import com.kedharsairam.lexkraft.ui.theme.Space

/**
 * The one back button, used by every screen.
 *
 * Spec: 48dp touch target (Android minimum) with a 40dp visual circle
 * centred inside it; the arrow is a drawn vector (2dp stroke, round caps),
 * not a text glyph, so it is optically centred at every font scale; press
 * squashes the circle to 0.9 with a spring and tints it with the accent.
 */
@Composable
fun CircleBackButton(onClick: () -> Unit) {
    val t = LocalInstrument.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.9f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
        label = "backPress",
    )
    val tint by animateColorAsState(
        targetValue = if (pressed) t.accent1.copy(alpha = 0.18f) else Color.Transparent,
        animationSpec = tween(160),
        label = "backTint",
    )
    Box(
        modifier = Modifier
            .size(48.dp)
            .semantics { contentDescription = "Back" }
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
                .background(tint)
                .border(1.dp, t.rule, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = null,
                tint = t.ink,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
fun PlateHeader(
    language: String,
    station: String,
    subtitle: String,
    onBack: () -> Unit,
    onGear: () -> Unit,
) {
    val t = LocalInstrument.current
    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = Space.s20, vertical = Space.s12),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CircleBackButton(onBack)
            Spacer(Modifier.width(12.dp))
            // Native language name in the kicker identifies the course;
            // the flag disc lives on the Units screen, not here.
            val nativeName = LANGUAGE_CATALOGUE.firstOrNull {
                it.englishName.equals(language, ignoreCase = true)
            }?.nativeName ?: catalogueEntryForLocale(language)?.nativeName ?: language
            Column(Modifier.weight(1f)) {
                Text(
                    text = "${nativeName.uppercase()} · ${station}",
                    color = t.inkMuted,
                    fontSize = 11.sp,
                    letterSpacing = 1.4.sp,
                )
                Text(
                    text = subtitle,
                    color = t.ink,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            GearButton(onGear)
        }
        Hairline(t.rule)
    }
}

@Composable
fun UnitScreen(
    scrollState: ScrollState,    unit: UnitDoc,
    initialLeaf: Int,
    done: Set<String>,
    onLeafDoneChange: (Int, Boolean) -> Unit,
    onBack: () -> Unit,
    onGear: () -> Unit,
    speaker: Speaker,
    choices: Map<String, Int> = emptyMap(),
    onChoiceMade: (String, Int) -> Unit = { _, _ -> },
    countryCode: String = "DE",
    reasonCode: String = "JOB",
) {
    val t = LocalInstrument.current

    // Long-press dictionary for this episode: each vocabulary term
    // (and its bare core word) maps to the English of the first
    // story line in this episode that uses it.
    val wordMeanings = remember(unit.id) {
        val pairs = buildList {
            unit.leaves.forEach { leaf ->
                leaf.blocks.filterIsInstance<TableBlock>().forEach { block ->
                    if (!block.dialog) return@forEach
                    val hasSpeakerCol = block.header.firstOrNull()?.isBlank() == true
                    val targetCol = if (hasSpeakerCol) 1 else 0
                    val glossCol = if (hasSpeakerCol) 2 else 1
                    block.rows.forEach { row ->
                        val german = row.getOrNull(targetCol)?.trim().orEmpty()
                            .replace("`", "").replace("**", "")
                        val english = row.getOrNull(glossCol)?.trim().orEmpty()
                            .replace("`", "").replace("**", "")
                        if (german.isNotBlank() && english.isNotBlank()) add(german to english)
                    }
                }
            }
        }
        val articles = setOf("der", "die", "das", "den", "dem", "des", "ein", "eine", "einen", "einem", "einer")
        buildMap {
            parseVocabGroups(unit.vocabulary).forEach { group ->
                group.items.forEach { term ->
                    val core = term.split(' ').dropWhile { it.lowercase() in articles }
                        .joinToString(" ").ifBlank { term }
                    val meaning = if (core.length >= 3) {
                        pairs.firstOrNull { it.first.lowercase().contains(core.lowercase()) }?.second.orEmpty()
                    } else {
                        ""
                    }
                    put(term, meaning)
                    put(core, meaning)
                    core.split(' ').forEach { token ->
                        if (token.length >= 3) put(token, meaning)
                    }
                }
            }
        }
    }

    var leafIndex by rememberSaveable(unit.id) {
        mutableIntStateOf(initialLeaf.coerceIn(1, unit.leaves.size))
    }
    var showWords by rememberSaveable(unit.id) { mutableStateOf(false) }

    if (showWords) {
        WordsScreen(unit = unit, speaker = speaker, onBack = { showWords = false }, onGear = onGear)
        return
    }

    val leaf = unit.leaves[leafIndex - 1]
    var prevLeaf by remember { mutableIntStateOf(leafIndex) }
    val leafForward = leafIndex >= prevLeaf
    SideEffect { prevLeaf = leafIndex }
    val reducedMotion = LocalReducedMotion.current
    val leafEnter = remember(leafIndex) { Animatable(if (reducedMotion) 1f else 0f) }
    LaunchedEffect(leafIndex) {
        if (!reducedMotion) leafEnter.animateTo(1f, tween(260, easing = FastOutSlowInEasing))
    }
    val scroll = scrollState
    // Reset scroll only when the leaf actually changes (rail tap), not
    // when this screen re-enters composition after a tab switch (the
    // hoisted scroll state restores the position in that case).
    var lastLeafForScroll by remember { mutableIntStateOf(leafIndex) }
    LaunchedEffect(leafIndex) {
        if (lastLeafForScroll != leafIndex) {
            scroll.scrollTo(0)
            lastLeafForScroll = leafIndex
        }
    }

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
            subtitle = "Unit ${unit.number} / ${unit.totalUnits} · ${unit.title}",
            onBack = onBack,
            onGear = onGear,
        )

        // Leaf names as text tabs directly under the top bar.
        // Pinned, the strip does not scroll with the content.
        // Words is NOT in this pinned bar; it floats below the
        // section bar as a pill button (see below the hairline).
        LeafRail(
            unit = unit,
            current = leafIndex,
            done = done,
            onSelect = { leafIndex = it },
        )
        Hairline(t.rule)
        if (speaker.status == Speaker.Status.Unavailable) {
            Box(Modifier.padding(horizontal = Space.s20, vertical = 10.dp)) {
                VoiceUnavailableNotice(unit.language)
            }
        }

        Box(Modifier.weight(1f)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = leafEnter.value
                    translationX = (1f - leafEnter.value) * (if (leafForward) 36.dp.toPx() else -36.dp.toPx())
                }
                .verticalScroll(scroll)
                .padding(horizontal = Space.s20),
        ) {
            key(leafIndex) {
                Spacer(Modifier.height(20.dp))
                // The floating Words pill overlays this row's end. Reserve
                // its width so the kicker wraps clear of it at large font
                // scales instead of running underneath the pill.
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Leaf ${leaf.index} · ${leaf.label}",
                        color = t.accent1,
                        fontSize = 11.sp,
                        letterSpacing = 1.5.sp,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(108.dp))
                }
                Text(
                    text = inlineMarkdown(leaf.title),
                    color = t.ink,
                    fontSize = 25.sp,
                    lineHeight = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.3).sp,
                    modifier = Modifier.padding(top = 4.dp, bottom = 14.dp),
                )

                BlockColumn(blocks = leaf.blocks, speaker = speaker, ruledAfter = leaf.label == "Write", passageTitle = leaf.title, wordMeanings = wordMeanings, choices = choices, choiceScope = "${unit.id}-leaf$leafIndex", onChoiceMade = onChoiceMade, countryCode = countryCode, reasonCode = reasonCode, unitId = unit.id)

                if (leafIndex == unit.leaves.size) {
                    Spacer(Modifier.height(8.dp))
                    Hairline(t.rule)
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "WHAT THIS UNIT DOES NOT DO",
                        color = t.inkMuted,
                        fontSize = 11.sp,
                        letterSpacing = 1.5.sp,
                    )
                    Spacer(Modifier.height(10.dp))
                    BlockColumn(blocks = unit.limits, speaker = speaker)
                }

                leafFootnote(leaf.label)?.let { note ->
                    Spacer(Modifier.height(4.dp))
                    Hairline(t.rule)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = note,
                        color = t.inkMuted,
                        fontSize = 11.5.sp,
                        lineHeight = 17.sp,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Spacer(Modifier.height(20.dp))

                val currentKey = "${unit.id}:${leaf.index}"
                val isDone = done.contains(currentKey)
                val isLast = leafIndex == unit.leaves.size
                val primaryText = when {
                    isLast && isDone -> "Back to units"
                    isLast -> "Done · finish unit"
                    isDone -> "Next leaf"
                    else -> "Done · next leaf"
                }
                val showFwdArrow = !isLast

                // Squashy Retro Pop button: gradient face over a hard offset layer.
                // Pressing compresses the face down onto the shadow layer.
                val squashInteraction = remember { MutableInteractionSource() }
                val squashPressed by squashInteraction.collectIsPressedAsState()
                val squash by animateFloatAsState(
                    targetValue = if (squashPressed) 1f else 0f,
                    animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
                    label = "ctaSquash",
                )
                // Flat single-layer button (no offset shadow slab); the
                // sheen is a soft top highlight in the same layer stack.
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .graphicsLayer {
                            val sc = 1f - 0.03f * squash
                            scaleX = sc
                            scaleY = sc
                        }
                        .clip(RoundedCornerShape(999.dp))
                        .background(Brush.horizontalGradient(listOf(t.accent1, t.accent2)))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.14f),
                                    Color.Transparent,
                                )
                            )
                        )
                        .clickable(interactionSource = squashInteraction, indication = null) {
                            if (isLast) {
                                if (!isDone) onLeafDoneChange(leaf.index, true)
                                onBack()
                            } else {
                                if (!isDone) onLeafDoneChange(leaf.index, true)
                                leafIndex += 1
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = primaryText,
                            color = t.onAccent,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.3.sp,
                        )
                        if (showFwdArrow) {
                            Spacer(Modifier.width(7.dp))
                            ArrowRightIcon(16.dp, t.onAccent)
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (leafIndex > 1) {
                        GhostText("Previous", leadingIcon = { ArrowRightIcon(15.dp, t.ink, flip = true) }) { leafIndex -= 1 }
                    }
                    if (!isLast && isDone) {
                        GhostText("Next", trailingIcon = { ArrowRightIcon(15.dp, t.ink) }) { leafIndex += 1 }
                    }
                    Spacer(Modifier.weight(1f))
                    if (isDone) {
                        Box(
                            modifier = Modifier
                                .heightIn(min = 44.dp)
                                .clickable { onLeafDoneChange(leaf.index, false) },
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            Text(
                                text = "Mark not done",
                                color = t.inkMuted,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }

                // Clears the 48dp bottom fade so the CTA row rests
                // above it at max scroll instead of dimming under it.
                Spacer(Modifier.height(60.dp))
            }
        }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(48.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                androidx.compose.ui.graphics.Color.Transparent,
                                t.paper,
                            )
                        )
                    ),
            )
        // Words floating button: an overlay child of the content
        // box, top-right just below the section bar. It is not in
        // the layout flow, it does not push content, is not part
        // of any bar, and only its own pill bounds take touches;
        // everything around it passes through to the scrolling leaf.
        val wordsInteraction = remember { MutableInteractionSource() }
        val wordsPressed by wordsInteraction.collectIsPressedAsState()
        val wordsScale by animateFloatAsState(
            targetValue = if (wordsPressed) 0.95f else 1f,
            animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
            label = "wordsPress",
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 4.dp, end = Space.s20)
                .heightIn(min = 44.dp)
                .semantics { contentDescription = "Words" }
                .clickable(interactionSource = wordsInteraction, indication = null) { showWords = true },
            contentAlignment = Alignment.Center,
        ) {
            // Visual pill only; the 44dp outer box above is the
            // transparent touch target. Sized to sit on the kicker
            // row, clear of the title below it.
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = wordsScale
                        scaleY = wordsScale
                    }
                    .shadow(8.dp, RoundedCornerShape(999.dp))
                    .clip(RoundedCornerShape(999.dp))
                    .background(t.card)
                    .border(1.dp, t.rule, RoundedCornerShape(999.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Words",
                        color = t.ink,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false,
                    )
                    Spacer(Modifier.width(3.dp))
                    ChevronRightIcon(16.dp, t.inkMuted)
                }
            }
        }
        }

    }
}

private fun leafFootnote(label: String): String? = when (label) {
    "Sound", "Text", "Listen" ->
        "Audio is the device's synthetic voice, generated on device. No human recording is shipped."
    "Speak" ->
        "Rehearsed, not assessed. This build uses no microphone, say each line aloud and compare afterwards."
    "Drill" ->
        "Drills teach; they are not the gate. Answers are revealed, not auto-checked."
    else -> null
}
