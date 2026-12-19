package com.kedharsairam.lexkraft.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.Dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Simplified flat flag for a catalogue language, drawn full-bleed in a
 * circle. Colours are the real flag colours; details that vanish at
 * 44dp (coats of arms, inscriptions) are reduced to their dominant
 * shapes. Arabic (transnational) uses the pan-Arab horizontal bands.
 */
@Composable
fun FlagIcon(languageId: String, size: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        clipPath(Path().apply { addOval(androidx.compose.ui.geometry.Rect(0f, 0f, w, h)) }) {
            fun hStripes(vararg bands: Pair<Color, Float>) {
                var y = 0f
                val total = bands.sumOf { it.second.toDouble() }.toFloat()
                for ((color, weight) in bands) {
                    val bh = h * weight / total
                    drawRect(color, topLeft = Offset(0f, y), size = Size(w, bh + 1f))
                    y += bh
                }
            }
            fun vStripes(vararg bands: Pair<Color, Float>) {
                var x = 0f
                val total = bands.sumOf { it.second.toDouble() }.toFloat()
                for ((color, weight) in bands) {
                    val bw = w * weight / total
                    drawRect(color, topLeft = Offset(x, 0f), size = Size(bw + 1f, h))
                    x += bw
                }
            }
            fun disc(cx: Float, cy: Float, r: Float, color: Color) {
                drawCircle(color, radius = r, center = Offset(cx, cy))
            }
            fun star(cx: Float, cy: Float, r: Float, color: Color, rotDeg: Double = -90.0) {
                val path = Path()
                for (i in 0 until 10) {
                    val ang = Math.toRadians(rotDeg + i * 36.0)
                    val rr = if (i % 2 == 0) r else r * 0.45f
                    val px = cx + rr * cos(ang).toFloat()
                    val py = cy + rr * sin(ang).toFloat()
                    if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
                drawPath(path, color)
            }

            when (languageId) {
                "de" -> hStripes(Color(0xFF000000) to 1f, Color(0xFFDD0000) to 1f, Color(0xFFFFCE00) to 1f)
                "es" -> hStripes(Color(0xFFAA151B) to 1f, Color(0xFFF1BF00) to 2f, Color(0xFFAA151B) to 1f)
                "fr" -> vStripes(Color(0xFF0055A4) to 1f, Color.White to 1f, Color(0xFFEF4135) to 1f)
                "it" -> vStripes(Color(0xFF009246) to 1f, Color.White to 1f, Color(0xFFCE2B37) to 1f)
                "pt" -> {
                    vStripes(Color(0xFF046A38) to 2f, Color(0xFFDA291C) to 3f)
                    disc(w * 0.4f, h * 0.5f, w * 0.13f, Color(0xFFFFE900))
                    disc(w * 0.4f, h * 0.5f, w * 0.08f, Color(0xFFDA291C))
                }
                "nl" -> hStripes(Color(0xFFAE1C28) to 1f, Color.White to 1f, Color(0xFF21468B) to 1f)
                "ru" -> hStripes(Color.White to 1f, Color(0xFF0039A6) to 1f, Color(0xFFD52B1E) to 1f)
                "ar" -> hStripes(
                    Color(0xFFCE1126) to 1f, Color.White to 1f,
                    Color(0xFF111111) to 1f, Color(0xFF007A3D) to 1f,
                )
                "id" -> hStripes(Color(0xFFE70011) to 1f, Color.White to 1f)
                "th" -> hStripes(
                    Color(0xFFA51931) to 1f, Color.White to 1f, Color(0xFF2D2A4A) to 2f,
                    Color.White to 1f, Color(0xFFA51931) to 1f,
                )
                "sr" -> {
                    hStripes(Color(0xFFC6363C) to 1f, Color(0xFF0C4076) to 1f, Color.White to 1f)
                    disc(w * 0.5f, h * 0.5f, w * 0.07f, Color(0xFFF7D117))
                }
                "sw" -> {
                    hStripes(
                        Color(0xFF111111) to 1f, Color.White to 0.28f, Color(0xFFCC0000) to 1f,
                        Color.White to 0.28f, Color(0xFF006600) to 1f,
                    )
                    // Maasai shield, simplified: red ellipse with white core.
                    drawOval(
                        Color(0xFFCC0000),
                        topLeft = Offset(w * 0.44f, h * 0.3f),
                        size = Size(w * 0.12f, h * 0.4f),
                    )
                    drawOval(
                        Color.White,
                        topLeft = Offset(w * 0.475f, h * 0.36f),
                        size = Size(w * 0.05f, h * 0.28f),
                    )
                }
                "hi", "ta" -> {
                    hStripes(Color(0xFFFF9933) to 1f, Color.White to 1f, Color(0xFF138808) to 1f)
                    drawCircle(
                        Color(0xFF000080), radius = w * 0.09f, center = Offset(w * 0.5f, h * 0.5f),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = w * 0.03f),
                    )
                    disc(w * 0.5f, h * 0.5f, w * 0.025f, Color(0xFF000080))
                }
                "ja" -> {
                    drawRect(Color.White, size = Size(w, h))
                    disc(w * 0.5f, h * 0.5f, w * 0.19f, Color(0xFFBC002D))
                }
                "tr" -> {
                    drawRect(Color(0xFFE30A17), size = Size(w, h))
                    disc(w * 0.46f, h * 0.5f, w * 0.24f, Color.White)
                    disc(w * 0.51f, h * 0.5f, w * 0.19f, Color(0xFFE30A17))
                    star(w * 0.62f, h * 0.5f, w * 0.11f, Color.White, rotDeg = -90.0)
                }
                "ko" -> {
                    drawRect(Color.White, size = Size(w, h))
                    val cx = w * 0.5f; val cy = h * 0.5f; val r = w * 0.26f
                    val top = Path().apply {
                        addArc(
                            androidx.compose.ui.geometry.Rect(cx - r, cy - r, cx + r, cy + r),
                            180f, 180f,
                        )
                        // S-curve between the two halves
                        cubicTo(cx, cy - r * 0.5f, cx, cy + r * 0.5f, cx + r, cy)
                        close()
                    }
                    drawPath(top, Color(0xFFCD2E3A))
                    val bottom = Path().apply {
                        addArc(
                            androidx.compose.ui.geometry.Rect(cx - r, cy - r, cx + r, cy + r),
                            0f, 180f,
                        )
                        cubicTo(cx, cy + r * 0.5f, cx, cy - r * 0.5f, cx - r, cy)
                        close()
                    }
                    drawPath(bottom, Color(0xFF0047A0))
                }
                "vi" -> {
                    drawRect(Color(0xFFDA251D), size = Size(w, h))
                    star(w * 0.5f, h * 0.5f, w * 0.2f, Color(0xFFFFFF00))
                }
                "zh" -> {
                    drawRect(Color(0xFFDE2910), size = Size(w, h))
                    star(w * 0.26f, h * 0.3f, w * 0.13f, Color(0xFFFFDE00))
                    for ((dx, dy) in listOf(0.42f to 0.16f, 0.48f to 0.3f, 0.48f to 0.46f, 0.42f to 0.6f)) {
                        star(w * dx, h * dy, w * 0.045f, Color(0xFFFFDE00))
                    }
                }
                "en" -> {
                    drawRect(Color(0xFF012169), size = Size(w, h))
                    val sw = w * 0.16f
                    drawLine(Color.White, Offset(0f, 0f), Offset(w, h), sw)
                    drawLine(Color.White, Offset(w, 0f), Offset(0f, h), sw)
                    drawLine(Color.White, Offset(w * 0.5f, 0f), Offset(w * 0.5f, h), w * 0.3f)
                    drawLine(Color.White, Offset(0f, h * 0.5f), Offset(w, h * 0.5f), w * 0.3f)
                    drawLine(Color(0xFFC8102E), Offset(w * 0.5f, 0f), Offset(w * 0.5f, h), w * 0.18f)
                    drawLine(Color(0xFFC8102E), Offset(0f, h * 0.5f), Offset(w, h * 0.5f), w * 0.18f)
                }
                else -> {
                    drawRect(Color(0xFF888888), size = Size(w, h))
                }
            }
        }
    }
}
