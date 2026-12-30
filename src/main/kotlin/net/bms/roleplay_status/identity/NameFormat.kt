package net.bms.roleplay_status.identity

import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.contents.PlainTextContents
import java.text.Normalizer

object NameFormat {
    const val LIMIT = 1024
    private val rgb = Regex("""&#([0-9a-fA-F]{6})|<#([0-9a-fA-F]{6})>|&[xX]((?:&[0-9a-fA-F]){6})""")
    private val allowed = Regex("""[\p{L}\p{M}\p{N} _.'’-]+""")
    private const val PALETTE = "0123456789abcdef"
    private val colors = intArrayOf(0, 0x0000AA, 0x00AA00, 0x00AAAA, 0xAA0000, 0xAA00AA, 0xFFAA00,
        0xAAAAAA, 0x555555, 0x5555FF, 0x55FF55, 0x55FFFF, 0xFF5555, 0xFF55FF, 0xFFFF55, 0xFFFFFF)

    fun full(raw: String, prefix: String, suffix: String): Component? {
        val name = parse(raw) ?: return null
        val result = Component.empty()
        parse(prefix)?.let { result.append(it).append(" ") }
        result.append(name)
        parse(suffix)?.let { result.append(" ").append(it) }
        return result
    }

    fun key(text: String) = Normalizer.normalize(text, Normalizer.Form.NFKC).lowercase()

    private val styles = mapOf('l' to ChatFormatting.BOLD, 'o' to ChatFormatting.ITALIC,
        'n' to ChatFormatting.UNDERLINE, 'm' to ChatFormatting.STRIKETHROUGH)

    fun parse(raw: String): Component? = decode(raw, null)

    // Decode once using the same grammar for validation, permissions and rendering.
    fun filter(raw: String, access: Int, field: Int): String {
        if (raw.isEmpty() || access and NameAccess.NAME == 0) return ""
        val codes = mutableListOf<Pair<IntRange, Char>>()
        decode(raw, codes) ?: return ""
        val multi = codes.count { it.second == 'c' } > 1
        val color = access and field != 0 && (!multi || access and NameAccess.GRADIENT != 0)
        val format = access and NameAccess.FORMAT != 0
        val keepReset = codes.any { (_, kind) -> if (kind == 'c') color else kind == 's' && format }
        return buildString {
            var start = 0
            for ((range, kind) in codes) {
                append(raw, start, range.first)
                if (when (kind) { 'c' -> color; 's' -> format; else -> keepReset })
                    append(raw, range.first, range.last + 1)
                start = range.last + 1
            }
            append(raw, start, raw.length)
        }
    }

    private fun decode(raw: String, codes: MutableList<Pair<IntRange, Char>>?): Component? {
        if (raw.isBlank() || raw.length > LIMIT) return null
        val result = Component.empty()
        val applied = mutableSetOf<ChatFormatting>()
        var color: Int? = null
        var at = 0
        while (at < raw.length) {
            val hex = rgb.matchAt(raw, at)
            if (hex != null) {
                color = hex.groupValues.drop(1).joinToString("").replace("&", "").toInt(16)
                codes?.add(hex.range to 'c')
                at += hex.value.length
            } else if (raw[at] == '&') {
                val code = raw.getOrNull(at+1)?.lowercaseChar() ?: return null
                val kind = when {
                    code == 'r' -> {
                        color = null
                        applied.clear()
                        'r'
                    }
                    code in styles -> {
                        applied.add(styles.getValue(code))
                        's'
                    }
                    else -> {
                        color = colors.getOrNull(PALETTE.indexOf(code)) ?: return null
                        'c'
                    }
                }
                codes?.add((at until at+2) to kind)
                at += 2
            } else {
                val end = raw.indexOfAny(charArrayOf('&','<'), at).let { if (it < 0) raw.length else it }
                if (end == at) return null
                val part = raw.substring(at, end)
                if (!allowed.matches(part)) return null
                val run = Component.literal(part)
                color?.let { run.withColor(it) }
                applied.forEach { run.withStyle(it) }
                result.append(run)
                at = end
            }
        }
        val plain = result.string
        if (plain.trim() != plain || "  " in plain || plain.codePointCount(0, plain.length) !in 1..32 ||
            !plain.any { it.isLetterOrDigit() }) return null
        return result
    }

    // Only substitute a literal account name. Preserve team styles and other mods' custom labels.
    fun replace(original: Component, account: String, name: Component): Component {
        if (original.string == account) return Component.empty().setStyle(original.style).append(name)
        val literal = (original.contents as? PlainTextContents)?.text()
        val result = if (literal == account) Component.empty().setStyle(original.style).append(name)
            else original.plainCopy().setStyle(original.style)
        original.siblings.forEach { result.append(replace(it, account, name)) }
        return result
    }
}
