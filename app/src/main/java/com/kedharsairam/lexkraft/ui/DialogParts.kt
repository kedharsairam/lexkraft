package com.kedharsairam.lexkraft.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kedharsairam.lexkraft.ui.theme.Instrument

/**
 * One tappable story choice (CHOICE A/B row): the option line, its
 * gloss, and the chosen mark once picked. Playback and persistence
 * stay with the caller (DialogTable).
 */
@Composable
internal fun ChoiceOptionCard(
    t: Instrument,
    germanRaw: String,
    gloss: String?,
    isChosen: Boolean,
    onPick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(if (isChosen) t.accent1.copy(alpha = 0.18f) else t.card.copy(alpha = 0.82f))
            .border(1.dp, if (isChosen) t.accent1 else t.rule, RoundedCornerShape(18.dp))
            .clickable { onPick() }
            .padding(horizontal = 15.dp, vertical = 12.dp),
    ) {
        Text(
            text = "YOUR CHOICE · TAP ONE",
            color = t.accent1,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
        )
        Text(
            text = inlineMarkdown(germanRaw),
            color = t.ink,
            fontSize = 16.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = FontFamily.SansSerif,
            modifier = Modifier.padding(top = 4.dp),
        )
        if (!gloss.isNullOrBlank()) {
            Text(
                text = inlineMarkdown(gloss, codeFamily = FontFamily.SansSerif),
                color = t.inkMuted,
                fontSize = 12.5.sp,
                lineHeight = 17.sp,
                modifier = Modifier.padding(top = 3.dp),
            )
        }
        if (isChosen) {
            Text(
                text = "Chosen. The story continues this way.",
                color = t.accent1,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
    }
}

/**
 * A dialog line with word-level gestures: tap speaks the line
 * (handled by [onTap] so the detector does not swallow it before
 * the row clickable), long-press reports the pressed word to
 * [onWord] for the dictionary bar.
 */
@Composable
internal fun WordTapText(
    t: Instrument,
    rawText: String,
    rowKey: Int,
    onTap: () -> Unit,
    onWord: (String) -> Unit,
) {
    val plainAnnotated = inlineMarkdown(rawText)
    val wordAnnotated = remember(plainAnnotated.text) {
        val builder = AnnotatedString.Builder(plainAnnotated)
        Regex("[A-Za-zÄÖÜäöüß]+").findAll(plainAnnotated.text).forEach { match ->
            if (match.value.length >= 2) {
                builder.addStringAnnotation("WORD", match.value, match.range.first, match.range.last + 1)
            }
        }
        builder.toAnnotatedString()
    }
    var layout by remember(rowKey) { mutableStateOf<TextLayoutResult?>(null) }
    Text(
        text = wordAnnotated,
        color = t.ink,
        fontSize = 17.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.SemiBold,
        fontFamily = FontFamily.SansSerif,
        onTextLayout = { layout = it },
        modifier = Modifier.pointerInput(rowKey, wordAnnotated) {
            detectTapGestures(
                onTap = { onTap() },
                onLongPress = { offset ->
                    val current = layout
                    if (current != null) {
                        val position = current.getOffsetForPosition(offset)
                        val word = wordAnnotated
                            .getStringAnnotations("WORD", position, position)
                            .firstOrNull()?.item
                        if (word != null) onWord(word)
                    }
                },
            )
        },
    )
}

/** Short monogram for a speaker avatar: first letters of the first
 * two words, so full labels never clip the circle at large fonts. */
internal fun avatarInitials(label: String): String =
    label.split(Regex("[^A-Za-zÄÖÜäöüß]+"))
        .filter { it.isNotEmpty() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "?" }
