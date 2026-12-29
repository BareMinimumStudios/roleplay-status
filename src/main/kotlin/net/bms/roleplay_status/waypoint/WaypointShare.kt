package net.bms.roleplay_status.waypoint

import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import net.minecraft.commands.SharedSuggestionProvider
import net.minecraft.core.BlockPos
import net.minecraft.resources.ResourceLocation
import java.util.concurrent.CompletableFuture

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
    fun suggestRecipients(names: Collection<String>, builder: SuggestionsBuilder): CompletableFuture<Suggestions> {
        val input = builder.remaining
        val offset = input.lastIndexOf(' ') + 1
        val chosen = input.take(offset).lowercase().split(' ').filter(String::isNotEmpty).toSet()
        val active = builder.createOffset(builder.start + offset)
        if (chosen.size >= MAX_PRIVATE_RECIPIENTS) return active.buildFuture()
        return SharedSuggestionProvider.suggest(names.filterNot { it.lowercase() in chosen }, active)
    }

    @JvmStatic
    fun suggestPlayers(names: Collection<String>, builder: SuggestionsBuilder): CompletableFuture<Suggestions> {
        val remaining = builder.remaining
        if (!remaining.startsWith('"') || remaining.drop(1).contains('"')) {
            return SharedSuggestionProvider.suggest(names, builder)
        }

        val partialStart = remaining.lastIndexOf(' ').coerceAtLeast(0) + 1
        val selected = remaining.substring(1, partialStart).lowercase().split(" ").filter(String::isNotEmpty).toSet()
        val group = builder.createOffset(builder.start + partialStart)
        val candidates = if (selected.size >= MAX_PRIVATE_RECIPIENTS) emptyList() else names.filter { name ->
            name.lowercase() !in selected
        }
        return SharedSuggestionProvider.suggest(candidates, group)
    }

    @JvmStatic
    fun label(raw: String): String? {
        val clean = raw.trim()
        if (clean.isEmpty() || clean.codePointCount(0, clean.length) > MAX_LABEL_LENGTH) return null
        if (clean.codePoints().anyMatch { it == ':'.code || it == 0xA7 || Character.isISOControl(it) || Character.getType(it) == Character.FORMAT.toInt() }) return null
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
