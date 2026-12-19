package com.kedharsairam.lexkraft.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight

/**
 * Inline markdown only: **bold**, *italic*, `code`.
 *
 * Backticks are used by the authored content to mark target-language examples
 * (and occasionally a source name), and that usage nests bold inside code
 * (`Ich **heiße** Anna.`). So the three markers are independent toggles over one
 * buffer rather than an opaque code-span parser, otherwise those asterisks
 * would render literally.
 */
fun inlineMarkdown(text: String, codeFamily: FontFamily = FontFamily.Serif, boldColor: Color? = null): AnnotatedString {
    val builder = AnnotatedString.Builder()
    val buf = StringBuilder()
    var bold = false
    var italic = false
    var code = false

    fun flush() {
        if (buf.isEmpty()) return
        val start = builder.length
        builder.append(buf.toString())
        val end = builder.length
        if (bold || italic || code) {
            builder.addStyle(
                SpanStyle(
                    color = if (bold && boldColor != null) boldColor else Color.Unspecified,
                    fontWeight = if (bold) FontWeight.SemiBold else null,
                    fontStyle = if (italic) FontStyle.Italic else null,
                    fontFamily = if (code) codeFamily else null,
                ),
                start = start,
                end = end,
            )
        }
        buf.clear()
    }

    var i = 0
    while (i < text.length) {
        when {
            text.startsWith("**", i) -> {
                flush(); bold = !bold; i += 2
            }
            text[i] == '*' -> {
                flush(); italic = !italic; i += 1
            }
            text[i] == '`' -> {
                flush(); code = !code; i += 1
            }
            else -> {
                buf.append(text[i]); i += 1
            }
        }
    }
    flush()
    return builder.toAnnotatedString()
}
