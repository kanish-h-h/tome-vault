package com.tomevault.app.ui.theme

import androidx.compose.ui.graphics.Color
import kotlin.math.max
import kotlin.math.min

val Background = Color(0xFF0d0d0f)
val Panel = Color(0xFF15161a)
val PanelRaised = Color(0xFF1d1e24)
val Line = Color(0xFF2a2c34)
val Gold = Color(0xFFc9a227)
val GoldDim = Color(0xFF8a7a3a)
val Accent = Color(0xFFd9c06a)
val TextPrimary = Color(0xFFece8dd)
val TextDim = Color(0xFF8b8b93)
val Red = Color(0xFFb03434)
val RedDeep = Color(0xFF7a2020)
val TrackDark = Color(0xFF26262c)

fun hsl(hue: Float, saturation: Float, lightness: Float): Color {
    val h = ((hue % 360f) + 360f) % 360f / 360f
    val s = saturation.coerceIn(0f, 1f)
    val l = lightness.coerceIn(0f, 1f)
    val q = if (l < 0.5f) l * (1 + s) else l + s - l * s
    val p = 2 * l - q
    fun channel(tIn: Float): Float {
        var t = tIn
        if (t < 0f) t += 1f
        if (t > 1f) t -= 1f
        return when {
            t < 1f / 6f -> p + (q - p) * 6f * t
            t < 0.5f -> q
            t < 2f / 3f -> p + (q - p) * (2f / 3f - t) * 6f
            else -> p
        }
    }
    val r = channel(h + 1f / 3f)
    val g = channel(h)
    val b = channel(h - 1f / 3f)
    fun to255(v: Float) = (max(0f, min(1f, v)) * 255).toInt()
    return Color(to255(r), to255(g), to255(b))
}
