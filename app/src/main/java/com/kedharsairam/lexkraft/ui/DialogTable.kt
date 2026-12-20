package com.kedharsairam.lexkraft.ui

import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.platform.LocalContext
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
 * translation beneath in muted sans. Tapping a target line speaks it
 * (three times when Repeat x3 is on).
 */
@Composable
internal fun DialogTable(
    block: TableBlock,
    speaker: Speaker?,
    wordMeanings: Map<String, String> = emptyMap(),
) {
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

    // Karaoke state: which row is sounding now, and shadow-pause playback.
    var currentIndex by remember(block) { mutableIntStateOf(-1) }
    var shadowMode by remember(block) { mutableStateOf(false) }
    var repeatThree by remember(block) { mutableStateOf(false) }
    var sleepMinutes by remember(block) { mutableIntStateOf(0) }
    var tappedWord by remember(block) { mutableStateOf<Pair<String, String>?>(null) }
    val sleepStop = remember {
        Runnable {
            speaker?.stop()
            shadowMode = false
            currentIndex = -1
        }
    }
    val reportContext = LocalContext.current
    val utteranceIds = remember(block) { mutableMapOf<String, Int>() }
    var utteranceCounter by remember(block) { mutableIntStateOf(0) }
    val uiHandler = remember { Handler(Looper.getMainLooper()) }

    fun speakRow(index: Int, queue: Boolean) {
        val spk = speaker ?: return
        val row = block.rows.getOrNull(index) ?: return
        val id = "dlg-$index-${utteranceCounter++}"
        utteranceIds[id] = index
        val text = row.getOrNull(targetCol) ?: ""
        if (hasSpeakerCol) {
            spk.speakAs(row.getOrNull(0) ?: "", text, queue = queue, utteranceId = id)
        } else {
            spk.speak(text, queue = queue, utteranceId = id)
        }
    }

    fun speakRowRepeated(index: Int) {
        speakRow(index, queue = false)
        if (repeatThree) {
            speakRow(index, queue = true)
            speakRow(index, queue = true)
        }
    }

    DisposableEffect(speaker, block) {
        speaker?.utteranceListener = { id, started ->
            val idx = utteranceIds[id]
            if (idx != null) {
                if (started) {
                    currentIndex = idx
                } else if (shadowMode) {
                    if (idx < block.rows.lastIndex) {
                        uiHandler.postDelayed({ speakRow(idx + 1, queue = false) }, 1_200)
                    } else {
                        shadowMode = false
                        currentIndex = -1
                    }
                } else if (idx == block.rows.lastIndex) {
                    currentIndex = -1
                }
            }
        }
        onDispose {
            speaker?.utteranceListener = null
            uiHandler.removeCallbacksAndMessages(null)
        }
    }

    // Sleep timer: stops speech after the chosen minutes and
    // cancels itself when the choice changes or the scene leaves.
    DisposableEffect(sleepMinutes) {
        if (sleepMinutes > 0) {
            uiHandler.postDelayed(sleepStop, sleepMinutes * 60_000L)
        }
        onDispose { uiHandler.removeCallbacks(sleepStop) }
    }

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
                        shadowMode = false
                        block.rows.indices.forEach { i -> speakRow(i, queue = i != 0) }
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
            Box(
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(t.card)
                    .border(1.dp, t.rule, RoundedCornerShape(999.dp))
                    .clickable {
                        shadowMode = true
                        if (block.rows.isNotEmpty()) speakRow(0, queue = false)
                    }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                Text(
                    text = "Shadow play",
                    color = t.ink,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Box(
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(t.card)
                    .border(1.dp, t.rule, RoundedCornerShape(999.dp))
                    .clickable {
                        val spk = speaker ?: return@clickable
                        spk.applyRate(if (spk.rate < 0.9f) 1.0f else 0.75f)
                    }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                Text(
                    text = if ((speaker?.rate ?: 1f) < 0.9f) "Normal speed" else "Slow 0.75×",
                    color = t.ink,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Box(
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (repeatThree) t.accent1 else t.card)
                    .border(1.dp, if (repeatThree) t.accent1 else t.rule, RoundedCornerShape(999.dp))
                    .clickable { repeatThree = !repeatThree }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                Text(
                    text = "Repeat x3",
                    color = if (repeatThree) t.paper else t.ink,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Box(
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (sleepMinutes > 0) t.accent1 else t.card)
                    .border(1.dp, if (sleepMinutes > 0) t.accent1 else t.rule, RoundedCornerShape(999.dp))
                    .clickable {
                        sleepMinutes = when (sleepMinutes) {
                            0 -> 5
                            5 -> 10
                            10 -> 20
                            else -> 0
                        }
                    }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                Text(
                    text = when (sleepMinutes) {
                        0 -> "Sleep: off"
                        5 -> "Sleep 5m"
                        10 -> "Sleep 10m"
                        else -> "Sleep 20m"
                    },
                    color = if (sleepMinutes > 0) t.paper else t.ink,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Text(
                "tap a line to hear it · long-press a word",
                color = t.inkMuted,
                fontSize = 11.sp,
                modifier = Modifier.weight(1f).align(Alignment.CenterVertically),
            )
        }
    }

    val tapped = tappedWord
    if (tapped != null) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(t.card)
                .border(1.dp, t.accent1, RoundedCornerShape(16.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(tapped.first, color = t.ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                    Text(
                        text = tapped.second.ifBlank { "From this episode's word list." },
                        color = t.inkMuted,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
                Text(
                    text = "Close",
                    color = t.accent1,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { tappedWord = null },
                )
            }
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
                            shadowMode = false
                            speakRowRepeated(r)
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
                        .background(
                            if (r == currentIndex) t.accent1.copy(alpha = 0.30f) else t.card.copy(alpha = 0.82f)
                        )
                        .border(
                            1.dp,
                            if (r == currentIndex) t.accent1 else t.rule,
                            RoundedCornerShape(topStart = 6.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 18.dp),
                        )
                        .padding(horizontal = 15.dp, vertical = 12.dp),
                ) {
                    val plainAnnotated = inlineMarkdown(row.getOrNull(targetCol) ?: "")
                    val wordAnnotated = remember(plainAnnotated.text) {
                        val builder = AnnotatedString.Builder(plainAnnotated)
                        Regex("[A-Za-zÄÖÜäöüß]+").findAll(plainAnnotated.text).forEach { match ->
                            if (match.value.length >= 2) {
                                builder.addStringAnnotation("WORD", match.value, match.range.first, match.range.last + 1)
                            }
                        }
                        builder.toAnnotatedString()
                    }
                    val layoutState = remember(r) { mutableStateOf<TextLayoutResult?>(null) }
                    Text(
                        text = wordAnnotated,
                        color = t.ink,
                        fontSize = 17.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.SansSerif,
                        onTextLayout = { layoutState.value = it },
                        modifier = Modifier.pointerInput(r, wordAnnotated) {
                            detectTapGestures(
                                onLongPress = { offset ->
                                    val layout = layoutState.value
                                    if (layout != null) {
                                        val position = layout.getOffsetForPosition(offset)
                                        val word = wordAnnotated
                                            .getStringAnnotations("WORD", position, position)
                                            .firstOrNull()?.item
                                        if (word != null) {
                                            val meaning = wordMeanings[word]
                                                ?: wordMeanings[word.lowercase()]
                                                ?: wordMeanings.entries
                                                    .firstOrNull { it.key.lowercase() == word.lowercase() }
                                                    ?.value
                                                ?: ""
                                            tappedWord = word to meaning
                                            if (hasSpeakerCol) {
                                                speaker?.speakAs(speakerLabel, word)
                                            } else {
                                                speaker?.speak(word)
                                            }
                                        }
                                    }
                                },
                            )
                        },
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
                    val lineText = row.getOrNull(targetCol) ?: ""
                    if (lineText.isNotBlank()) {
                        Text(
                            text = "Report this line",
                            color = t.inkMuted,
                            fontSize = 11.sp,
                            modifier = Modifier
                                .padding(top = 6.dp)
                                .clickable {
                                    val subject = Uri.encode("LexKraft line report")
                                    val body = Uri.encode(
                                        "Episode line that looks wrong:\n\n$lineText\n\n" +
                                            "What is wrong:\n"
                                    )
                                    val intent = Intent(
                                        Intent.ACTION_SENDTO,
                                        Uri.parse("mailto:kedhar.tech@proton.me?subject=$subject&body=$body"),
                                    )
                                    runCatching { reportContext.startActivity(intent) }
                                },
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
