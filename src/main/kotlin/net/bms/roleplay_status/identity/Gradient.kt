package net.bms.roleplay_status.identity

import kotlin.math.roundToInt

object Gradient {
    private val hex = Regex("#?[0-9a-fA-F]{6}")

    fun apply(raw: String, stops: String): String? {
        val text = NameFormat.parse(raw)?.string ?: return null
        val colors = stops.split(',').map {
            val value = it.trim()
            if (!hex.matches(value)) return null
            value.removePrefix("#").toInt(16)
        }
        if (colors.size !in 2..8) return null
        val points = text.codePoints().toArray()
        return buildString {
            for ((i, cp) in points.withIndex()) {
                val t = i.toDouble() * colors.lastIndex / points.lastIndex.coerceAtLeast(1)
                val a = t.toInt().coerceAtMost(colors.lastIndex - 1)
                var rgb = 0
                for (shift in 16 downTo 0 step 8) {
                    val from = colors[a] shr shift and 255
                    val to = colors[a+1] shr shift and 255
                    rgb = rgb shl 8 or (from + (to-from)*(t-a)).roundToInt()
                }
                append("&#").append(rgb.toString(16).padStart(6, '0')).appendCodePoint(cp)
            }
        }
    }
}
