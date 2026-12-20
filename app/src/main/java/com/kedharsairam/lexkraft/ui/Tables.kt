package com.kedharsairam.lexkraft.ui


import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kedharsairam.lexkraft.audio.Speaker
import com.kedharsairam.lexkraft.core.content.TableBlock
import com.kedharsairam.lexkraft.ui.theme.LocalInstrument
import com.kedharsairam.lexkraft.ui.theme.LocalReducedMotion

@Composable
internal fun TableView(
    block: TableBlock,
    speaker: Speaker?,
    wordMeanings: Map<String, String> = emptyMap(),
    choices: Map<String, Int> = emptyMap(),
    choiceScope: String = "",
    onChoiceMade: (String, Int) -> Unit = { _, _ -> },
    countryCode: String = "DE",
    reasonCode: String = "JOB",
) {
    if (block.dialog) {
        DialogTable(block, speaker, wordMeanings, choices, choiceScope, onChoiceMade, countryCode, reasonCode)
        return
    }
    val t = LocalInstrument.current
    val reducedMotion = LocalReducedMotion.current
    // Declension tables (blank corner + gender columns) transpose to
    // gender rows x case columns, so every form fits the phone width
    // instead of scrolling sideways off the trailing genders.
    val transpose = block.header.size == 5 &&
        block.header.firstOrNull().isNullOrBlank() &&
        block.rows.size >= 2 && block.rows.all { it.size == block.header.size }
    val transposedHeader: List<String>
    val transposedRows: List<List<String>>
    if (transpose) {
        transposedHeader = listOf("") + block.rows.map { it[0] }
        transposedRows = (1 until block.header.size).map { c ->
            listOf(block.header[c]) + block.rows.map { it[c] }
        }
    } else {
        transposedHeader = block.header
        transposedRows = block.rows
    }

    // A wide table whose last column is long prose (the Sound table's
    // "where the sound is made") fits by stacking that column as a
    // muted sub-line under each row, not by horizontal scrolling.
    fun cleanLen(v: String) = v.replace("**", "").replace("`", "").trim().length
    val lastColMax = transposedRows.maxOfOrNull { cleanLen(it.lastOrNull() ?: "") } ?: 0
    val stackLast = !transpose && transposedHeader.size >= 4 && lastColMax >= 20
    val tableHeader = if (stackLast) transposedHeader.dropLast(1) else transposedHeader
    val tableRows = if (stackLast) transposedRows.map { it.dropLast(1) } else transposedRows
    val stackSubs: List<String> =
        if (stackLast) transposedRows.map { it.lastOrNull() ?: "" } else emptyList()

    val cols = tableHeader.size
    val rows = tableRows
    val wide = cols >= 4

    fun cleanCell(v: String) = v.replace("**", "").replace("`", "").trim()

    // Text widths scale with the font scale: the dp-per-character factors
    // below are calibrated at 1.0x, so at 2.0x a fixed dp width would
    // squeeze whole words and break them mid-word.
    val fontScale = LocalDensity.current.fontScale.toDouble()

    // Widest cell per column, used only for the horizontally scrolling tables.
    // The longest unbreakable word floors each width so wide-table
    // cells never break German words mid-word either.
    val widths: List<Dp> = if (!wide) emptyList() else (0 until cols).map { c ->
        val cells = listOf(tableHeader.getOrNull(c) ?: "") + rows.map { it.getOrNull(c) ?: "" }
        val maxLen = cells.maxOf { cleanCell(it).length }
        val longestWord = cells.flatMap { cleanCell(it).split(Regex("\\s+")) }.maxOfOrNull { it.length } ?: 0
        val trail = if (block.speakFirst && c == 0) 18 else 0
        (maxOf(maxLen * 7.0 * fontScale, longestWord * 9.0 * fontScale).coerceIn(49.0 * fontScale, 170.0 * fontScale) + 16 + trail).dp
    }

    // Minimum width per fitting-table column: enough for its longest
    // unbreakable word at the current font scale (10dp/char covers the
    // 15sp semibold speak-first cells). When the sum no longer fits the
    // screen (large font scales), the table falls back to horizontal
    // scrolling at these widths instead of breaking words mid-word.
    val minWidths: List<Dp> = (0 until cols).map { c ->
        val cells = listOf(tableHeader.getOrNull(c) ?: "") + rows.map { it.getOrNull(c) ?: "" }
        val longestWord = cells.flatMap { cleanCell(it).split(Regex("\\s+")) }.maxOfOrNull { it.length } ?: 0
        val trail = if (block.speakFirst && c == 0) 18 else 0
        (longestWord * 10.0 * fontScale + 20 + trail).dp
    }

    // Content-weighted columns for fitting tables: a long third column
    // gets the room instead of every column taking an equal third.
    // Weights floor at the longest unbreakable word (times headroom)
    // so short columns like Written/Spoken or a gender-label column
    // keep enough width to hold whole words, while long-prose columns
    // are capped and wrap normally.
    val colWeights: List<Float> = (0 until cols).map { c ->
        val cells = listOf(tableHeader.getOrNull(c) ?: "") + rows.map { it.getOrNull(c) ?: "" }
        val cellMax = cells.maxOfOrNull { cleanCell(it).length } ?: 0
        val longestWord = cells.flatMap { cleanCell(it).split(Regex("\\s+")) }.maxOfOrNull { it.length } ?: 0
        val headerLen = (tableHeader.getOrNull(c) ?: "").length
        // The speak-first column also carries a trailing speaker
        // icon (~18dp); compensate its weight so the text itself
        // still gets enough width to hold whole words. On 3-column
        // speak-first tables (Written/Spoken/Why) the written
        // column is sized for whole phrases on one line and the
        // long prose column is capped so it cannot starve them.
        val trailBoost = if (block.speakFirst && c == 0) 6f else 0f
        val cellFactor = if (block.speakFirst && c == 0) 1.45f else 0.9f
        val cap = if (block.speakFirst && cols == 3 && c == cols - 1) 20f else 26f
        (maxOf(cellMax * cellFactor, longestWord * 1.3f, headerLen * 0.85f) + trailBoost).coerceIn(7f, cap)
    }

    val hasHeader = tableHeader.any { it.isNotBlank() }
    val revealed = remember(block) { mutableStateMapOf<Int, Boolean>() }

    Column(Modifier.fillMaxWidth().padding(bottom = 14.dp)) {
        if (wide) {
          BoxWithConstraints(Modifier.fillMaxWidth().padding(bottom = 14.dp)) {
            val showFade = widths.fold(0.dp) { acc, w -> acc + w } > maxWidth - 26.dp
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                    .background(t.card.copy(alpha = 0.82f)).border(1.dp, t.rule, RoundedCornerShape(20.dp))
                    .horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                if (hasHeader) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        tableHeader.forEachIndexed { c, cell ->
                            TableCell(cell, Modifier.width(widths[c]), muted = true, smallCaps = true)
                        }
                    }
                    Hairline(t.rule)
                }
                rows.forEachIndexed { r, row ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        row.forEachIndexed { c, cell ->
                            val speak = block.speakFirst && c == 0
                            TableCell(
                                cell,
                                modifier = Modifier.width(widths[c]),
                                serif = speak,
                                onTap = if (speak && speaker != null) {
                                    { speaker.speak(cell) }
                                } else null,
                                showTrail = speak,
                            )
                        }
                    }
                    if (r != rows.lastIndex) Hairline(t.rule)
                }
            }
            if (showFade) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(36.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(topEnd = 20.dp, bottomEnd = 20.dp))
                    .background(Brush.horizontalGradient(listOf(Color.Transparent, t.card.copy(alpha = 0.82f)))),
            )
            }
          }
        } else {
          BoxWithConstraints(Modifier.fillMaxWidth()) {
            val totalMin = minWidths.fold(0.dp) { acc, w -> acc + w }
            if (totalMin + 24.dp > maxWidth) {
              // Large font scale: whole words no longer fit side by side.
              // Scroll at minimum (longest-word) widths, like wide tables.
              Column(
                  Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                      .background(t.card.copy(alpha = 0.82f)).border(1.dp, t.rule, RoundedCornerShape(20.dp))
                      .horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 8.dp)
              ) {
                  if (hasHeader) {
                      Row(verticalAlignment = Alignment.Bottom) {
                          tableHeader.forEachIndexed { c, cell ->
                              TableCell(cell, Modifier.width(minWidths[c]), muted = true, smallCaps = true)
                          }
                      }
                      Hairline(t.rule)
                  }
                  rows.forEachIndexed { r, row ->
                      Row(verticalAlignment = Alignment.CenterVertically) {
                          row.forEachIndexed { c, cell ->
                              val isMasked = block.maskLast && c == cols - 1
                              val speak = block.speakFirst && c == 0
                              if (isMasked && revealed[r] != true) {
                                  Box(
                                      Modifier.width(minWidths[c]).heightIn(min = 44.dp)
                                          .clickable { revealed[r] = true }
                                          .padding(horizontal = 4.dp, vertical = 8.dp),
                                      contentAlignment = Alignment.CenterStart,
                                  ) { GhostText("Show") { revealed[r] = true } }
                              } else {
                                  TableCell(
                                      cell,
                                      modifier = Modifier.width(minWidths[c]),
                                      serif = speak,
                                      onTap = if (speak && speaker != null) {
                                          { speaker.speak(cell) }
                                      } else null,
                                      showTrail = speak,
                                  )
                              }
                          }
                      }
                      if (stackLast) {
                          val subRaw = stackSubs.getOrNull(r) ?: ""
                          val sub = when {
                              subRaw.isBlank() || subRaw == "same" -> null
                              subRaw.startsWith("same · ") -> subRaw.removePrefix("same · ")
                              else -> subRaw
                          }
                          if (sub != null) {
                              Text(
                                  text = inlineMarkdown(sub),
                                  color = t.inkMuted,
                                  fontSize = 12.5.sp,
                                  lineHeight = 17.sp,
                                  modifier = Modifier.width(totalMin).padding(start = 4.dp, end = 4.dp, top = 3.dp, bottom = 8.dp),
                              )
                          }
                      }
                      if (r != rows.lastIndex) Hairline(t.rule)
                  }
              }
              Box(
                  modifier = Modifier
                      .align(Alignment.CenterEnd)
                      .width(36.dp)
                      .fillMaxHeight()
                      .clip(RoundedCornerShape(topEnd = 20.dp, bottomEnd = 20.dp))
                      .background(Brush.horizontalGradient(listOf(Color.Transparent, t.card.copy(alpha = 0.82f)))),
              )
            } else {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                    .background(t.card.copy(alpha = 0.82f)).border(1.dp, t.rule, RoundedCornerShape(20.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
            if (hasHeader) {
                Row(Modifier.fillMaxWidth()) {
                    tableHeader.forEachIndexed { c, cell ->
                        TableCell(cell, Modifier.weight(colWeights[c]), muted = true, smallCaps = true)
                    }
                }
                Hairline(t.rule)
            }
            rows.forEachIndexed { r, row ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    row.forEachIndexed { c, cell ->
                        val isMasked = block.maskLast && c == cols - 1
                        val speak = block.speakFirst && c == 0
                        if (isMasked) {
                            val open = revealed[r] == true
                            Box(
                                Modifier.weight(colWeights[c])
                                    .heightIn(min = 44.dp)
                                    .clickable(enabled = !open) { revealed[r] = true }
                                    .padding(horizontal = 4.dp, vertical = 8.dp),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                Column {
                                    AnimatedVisibility(
                                        visible = open,
                                        enter = expandVertically(tween(if (reducedMotion) 0 else 200, easing = FastOutSlowInEasing)) + fadeIn(tween(if (reducedMotion) 0 else 200)),
                                        exit = shrinkVertically(tween(if (reducedMotion) 0 else 160)) + fadeOut(tween(if (reducedMotion) 0 else 140)),
                                    ) {
                                        Text(
                                            text = inlineMarkdown(cell),
                                            color = t.ink,
                                            fontSize = 13.sp,
                                            lineHeight = 18.sp,
                                        )
                                    }
                                    if (!open) {
                                        GhostText("Show") { revealed[r] = true }
                                    }
                                }
                            }
                        } else {
                            TableCell(
                                cell,
                                modifier = Modifier.weight(colWeights[c]),
                                serif = speak,
                                onTap = if (speak && speaker != null) {
                                    { speaker.speak(cell) }
                                } else null,
                                showTrail = speak,
                            )
                        }
                    }
                }
                if (stackLast) {
                    val subRaw = stackSubs.getOrNull(r) ?: ""
                    val sub = when {
                        subRaw.isBlank() || subRaw == "same" -> null
                        subRaw.startsWith("same · ") -> subRaw.removePrefix("same · ")
                        else -> subRaw
                    }
                    if (sub != null) {
                        Text(
                            text = inlineMarkdown(sub),
                            color = t.inkMuted,
                            fontSize = 12.5.sp,
                            lineHeight = 17.sp,
                            modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 3.dp, bottom = 8.dp),
                        )
                    }
                }
                if (r != rows.lastIndex) Hairline(t.rule)
            }
            }
            }
          }
        }
    }
}

@Composable
private fun TableCell(
    content: String,
    modifier: Modifier,
    muted: Boolean = false,
    serif: Boolean = false,
    smallCaps: Boolean = false,
    onTap: (() -> Unit)? = null,
    showTrail: Boolean = false,
) {
    val t = LocalInstrument.current
    val baseModifier = modifier
        .then(if (onTap != null) Modifier.heightIn(min = 44.dp) else Modifier)
        .then(if (onTap != null) Modifier.clickable(onClick = onTap) else Modifier)
        .padding(horizontal = 4.dp, vertical = 8.dp)
    if (!showTrail) {
        Text(
            text = inlineMarkdown(content),
            color = if (smallCaps) t.accent1 else if (muted) t.inkMuted else t.ink,
            fontSize = if (smallCaps) 11.sp else 13.sp,
            lineHeight = if (smallCaps) 14.sp else 18.sp,
            letterSpacing = if (smallCaps) 0.5.sp else 0.sp,
            fontWeight = if (smallCaps) FontWeight.Medium else FontWeight.Normal,
            fontFamily = if (serif) FontFamily.Serif else null,
            softWrap = true,
            maxLines = if (smallCaps) 2 else Int.MAX_VALUE,
            modifier = baseModifier,
        )
    } else {
        Row(modifier = baseModifier, verticalAlignment = Alignment.Top) {
            Text(
                text = inlineMarkdown(content),
                color = t.ink,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.SansSerif,
                modifier = Modifier.weight(1f, fill = false),
            )
            Spacer(Modifier.width(6.dp))
            PlayTriangle(12.dp, t.accent1, Modifier.padding(top = 4.dp))
        }
    }
}

internal fun stripTitlePrefix(raw: String, title: String): String {
    var i = 0
    var j = 0
    while (i < raw.length && j < title.length) {
        val c = raw[i]
        if (c == '*' || c == '`') {
            i++
            continue
        }
        if (c != title[j]) return raw
        i++
        j++
    }
    if (j < title.length) return raw
    while (i < raw.length && (raw[i] == '*' || raw[i] == '`' || raw[i] == ' ')) i++
    return raw.substring(i)
}
