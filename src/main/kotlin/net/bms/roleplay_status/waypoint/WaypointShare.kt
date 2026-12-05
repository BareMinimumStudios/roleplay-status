package net.bms.roleplay_status.waypoint

import net.minecraft.core.BlockPos
import net.minecraft.resources.ResourceLocation

object WaypointShare {
    private const val MAX_LABEL_LENGTH = 48
    private const val MAX_PRIVATE_RECIPIENTS = 16
    private val playerName = Regex("[A-Za-z0-9_]{1,16}")

    @JvmStatic
    fun playerNames(input: String): List<String>? {
        val names = input.split(' ').filter(String::isNotEmpty).distinctBy(String::lowercase)
        if (names.isEmpty() || names.size > MAX_PRIVATE_RECIPIENTS || names.any { !playerName.matches(it) }) return null
        return names
    }

    @JvmStatic
    fun label(raw: String): String? {
        val clean = raw.trim()
        if (clean.isEmpty() || clean.codePointCount(0, clean.length) > MAX_LABEL_LENGTH) return null
        if (clean.any { it == ':' || it == '\u00a7' || it.isISOControl() || Character.getType(it) == Character.FORMAT.toInt() }) return null
        return clean
    }

    /** Xaero's chat format identifies vanilla dimension waypoint folders by path. */
    @JvmStatic
    fun importText(label: String, position: BlockPos, dimension: ResourceLocation): String? {
        if (dimension.namespace != "minecraft" || dimension.path !in setOf("overworld", "the_nether", "the_end")) return null
        val symbol = label.firstOrNull { it.isAsciiLetterOrDigit() }?.uppercaseChar() ?: 'R'
        return "xaero-waypoint:$label:$symbol:${position.x}:${position.y}:${position.z}:7:false:0:Internal-${dimension.path}-waypoints"
    }

    @JvmStatic
    fun isNearby(distanceSquared: Double, radius: Int): Boolean =
        distanceSquared <= radius.toDouble() * radius

    private fun Char.isAsciiLetterOrDigit() = this in 'a'..'z' || this in 'A'..'Z' || this in '0'..'9'
}
