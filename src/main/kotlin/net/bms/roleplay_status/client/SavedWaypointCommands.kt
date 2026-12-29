package net.bms.roleplay_status.client

import com.mojang.brigadier.StringReader
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.exceptions.CommandSyntaxException
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import net.bms.roleplay_status.waypoint.WaypointShare
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientPacketListener
import net.minecraft.core.BlockPos
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import java.util.concurrent.CompletableFuture

object SavedWaypointCommands {
    private const val SAVED_COMMAND = "rpwaypoint saved "
    private const val SHARE_COMMAND = "rpwaypoint share "
    private const val NEARBY_COMMAND = "rpwaypoint nearby "
    private const val SHARE_AT_COMMAND = "rpwaypoint shareat "
    private const val NEARBY_AT_COMMAND = "rpwaypoint nearbyat "
    private const val SAVED_MARKER = "@saved "
    private val shareCommands = listOf(SHARE_COMMAND, NEARBY_COMMAND, SAVED_COMMAND)
    private val coordinateCommands = listOf(SHARE_AT_COMMAND, NEARBY_AT_COMMAND)
    private val suggestionCommands = shareCommands + coordinateCommands

    data class Waypoint(val name: String, val dimension: ResourceLocation, val position: BlockPos) {
        val description get() = "$dimension · ${position.x}, ${position.y}, ${position.z}"
    }

    private fun quoted(text: String) = "\"" + text.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

    private fun readToken(reader: StringReader): String? {
        val start = reader.cursor
        val value = try { reader.readString() } catch (_: CommandSyntaxException) { null }
        if (value != null && skipSeparator(reader)) return value
        reader.cursor = start
        return null
    }

    private fun onlineNames(): List<String> {
        val client = Minecraft.getInstance()
        return client.connection?.onlinePlayers.orEmpty().filter { it.profile.id != client.player?.uuid }.map { it.profile.name }
    }

    // Quoted names lead a saved share. A plain label still means "where I am".
    private fun suggestFirst(
        input: String, prefix: String,
        saved: () -> Map<String, Waypoint>, online: () -> List<String>
    ): CompletableFuture<Suggestions>? {
        val reader = StringReader(input)
        reader.cursor = (if (input.startsWith('/')) 1 else 0) + prefix.length
        val first = reader.remaining
        val name = readToken(reader)
        val explicit = prefix in coordinateCommands
        val nearby = prefix == NEARBY_COMMAND || prefix == NEARBY_AT_COMMAND
        if (name != null && (explicit || !first.startsWith('"'))) return null
        if (name == null && explicit && first.firstOrNull()?.let { it in "-+~^0123456789" } == true) return null
        val points = saved()
        if (name != null && points.none { it.key.equals(name, true) || it.value.name.equals(name, true) }) return null
        val dimension = if (name == null) null else readToken(reader)
        val builder = SuggestionsBuilder(input, reader.cursor)
        if (dimension != null) {
            if (nearby) return builder.buildFuture()
            return WaypointShare.suggestRecipients(online(), builder)
        }
        val partial = builder.remaining.trim('"')
        val duplicates = points.values.groupingBy { it.name to it.dimension }.eachCount()
        for ((key, point) in points) {
            val id = point.dimension.toString()
            if (name == null) {
                if (!point.name.contains(partial, true) && !key.contains(partial, true)) continue
                val ambiguous = duplicates.getValue(point.name to point.dimension) > 1
                builder.suggest(quoted(if (!explicit && ambiguous) key else point.name), Component.literal(point.description))
            } else if ((name.equals(key, true) || name.equals(point.name, true)) && id.contains(partial, true)) {
                builder.suggest(quoted(id), Component.literal(point.description))
            }
        }
        if (!nearby && name == null) {
            val players = WaypointShare.suggestPlayers(online(), SuggestionsBuilder(input, reader.cursor))
            return players.thenApply { Suggestions.merge(input, listOf(builder.build(), it)) }
        }
        return builder.buildFuture()
    }

    private fun sendFirst(listener: ClientPacketListener, command: String, prefix: String): Boolean {
        fun error(text: String): Boolean {
            Minecraft.getInstance().player?.displayClientMessage(Component.literal(text), false)
            return true
        }
        val reader = StringReader(command).apply { cursor = prefix.length }
        if (!reader.remaining.startsWith('"')) return false
        val name = readToken(reader) ?: return false
        if (!reader.remaining.startsWith('"')) return false
        val dimension = try { reader.readString() } catch (_: CommandSyntaxException) { return false }
        if (':' !in dimension) return false
        val nearby = prefix == NEARBY_COMMAND
        if (reader.canRead() && !skipSeparator(reader)) return error("Separate arguments with spaces.")
        if (nearby && reader.canRead()) return error("Nearby shares do not take player names.")
        val target = if (nearby) "nearbyat" else {
            val players = WaypointShare.playerNames(reader.remaining) ?: return error("Enter 1-16 player names separated by spaces.")
            "shareat " + quoted(players.joinToString(" "))
        }
        val points = available() ?: return error("Saved waypoints require Xaero's Minimap.")
        val point = points[name]?.takeIf { it.dimension.toString() == dimension }
            ?: points.values.singleOrNull { it.name.equals(name, true) && it.dimension.toString() == dimension }
            ?: return error("No unique waypoint in that dimension. Choose one with Tab.")
        sendPoint(listener, target, point)
        return true
    }

    internal fun sendPoint(listener: ClientPacketListener, target: String, point: Waypoint): Boolean {
        val pos = point.position
        val outgoing = "rpwaypoint $target in ${point.dimension} ${pos.x} ${pos.y} ${pos.z} ${point.name}"
        if (outgoing.length > 256) {
            Minecraft.getInstance().player?.displayClientMessage(Component.literal("Choose fewer players."), false)
            return false
        }
        listener.sendCommand(outgoing)
        return true
    }

    @JvmStatic
    fun suggest(input: String): CompletableFuture<Suggestions>? =
        suggestFrom(input, { available().orEmpty() }, ::onlineNames)

    @JvmStatic
    fun suggestFrom(
        input: String, saved: () -> Map<String, Waypoint>, online: () -> List<String>
    ): CompletableFuture<Suggestions>? {
        val command = input.removePrefix("/")
        val prefix = suggestionCommands
            .firstOrNull { command.startsWith(it) } ?: return null
        if (prefix != SAVED_COMMAND) suggestFirst(input, prefix, saved, online)?.let { return it }
        val reader = targetReader(input, prefix) ?: return null
        val explicit = prefix in coordinateCommands
        val builder = SuggestionsBuilder(input, reader.cursor)
        val partial = builder.remaining.removePrefix(SAVED_MARKER).removePrefix("\"").replace("\\\"", "\"").replace("\\\\", "\\")
        for ((selection, waypoint) in saved()) {
            if (selection.contains(partial, ignoreCase = true)) {
                val argument = when {
                    explicit -> waypoint.name
                    prefix == SAVED_COMMAND -> StringArgumentType.escapeIfRequired(selection)
                    else -> quoted(selection)
                }
                builder.suggest(argument, Component.literal(waypoint.description))
            }
        }
        return builder.buildFuture()
    }

    @JvmStatic
    fun send(listener: ClientPacketListener, command: String): Boolean {
        if (listener.commands.root.getChild("rpwaypoint")?.getChild("saved") == null) return false
        val prefix = shareCommands
            .firstOrNull { command.startsWith(it) } ?: return false
        if (prefix != SAVED_COMMAND && sendFirst(listener, command, prefix)) return true
        val reader = targetReader(command, prefix) ?: return false
        val nearby = prefix == NEARBY_COMMAND
        val players = if (nearby) "" else command.substring(prefix.length, reader.cursor).trimEnd()
        if (prefix != SAVED_COMMAND) {
            if (reader.remaining.startsWith(SAVED_MARKER)) reader.cursor += SAVED_MARKER.length
            else if (!reader.remaining.startsWith('"')) return false
        }
        val selection = try {
            reader.readString().takeIf { it.isNotEmpty() && !reader.canRead() }
        } catch (_: CommandSyntaxException) {
            null
        } ?: return false

        val waypoints = available()
        val waypoint = waypoints?.get(selection)
            ?: waypoints?.entries?.filter { it.key.equals(selection, ignoreCase = true) }?.singleOrNull()?.value
        if (waypoint == null) {
            val message = if (waypoints == null) "Saved waypoint sharing requires a compatible Xaero’s Minimap client."
                else "Waypoint not found. Press Tab to choose a saved waypoint."
            Minecraft.getInstance().player?.displayClientMessage(Component.literal(message), false)
        } else {
            sendPoint(listener, if (nearby) "nearbyat" else "shareat $players", waypoint)
        }
        return true
    }

    private fun targetReader(input: String, prefix: String): StringReader? {
        val start = if (input.startsWith('/')) 1 else 0
        if (!input.startsWith(prefix, start)) return null
        val reader = StringReader(input).apply { cursor = start + prefix.length }
        if (prefix != NEARBY_COMMAND && prefix != NEARBY_AT_COMMAND) {
            try {
                reader.readString()
            } catch (_: CommandSyntaxException) {
                return null
            }
            if (!skipSeparator(reader)) return null
        }
        if (prefix in coordinateCommands) {
            // A quoted dimension belongs to the waypoint-first branch. Let Brigadier
            // complete coordinates and the trailing recipient list in that branch.
            if (reader.remaining.startsWith('"')) return null
            if (reader.remaining.startsWith("in ")) {
                reader.cursor += 3
                reader.skipWhitespace()
                if (!skipToken(reader)) return null
            }
            repeat(3) { if (!skipToken(reader)) return null }
        }
        return reader
    }

    private fun skipToken(reader: StringReader): Boolean {
        val start = reader.cursor
        while (reader.canRead() && reader.peek() != ' ') reader.skip()
        return reader.cursor > start && skipSeparator(reader)
    }

    private fun skipSeparator(reader: StringReader): Boolean {
        if (!reader.canRead() || reader.peek() != ' ') return false
        reader.skipWhitespace()
        return true
    }

    // Xaero is optional. The methods below are part of its own classes and have
    // the same names in the Fabric and NeoForge builds.
    internal fun available(): Map<String, Waypoint>? {
        val waypoints = try {
            val module = Class.forName("xaero.hud.minimap.BuiltInHudModules").getField("MINIMAP").get(null)
            val session = module.xaero("getCurrentSession") ?: return emptyMap()
            val manager = session.xaero("getWorldManager") ?: return emptyMap()
            val root = manager.xaero("getAutoRootContainer") ?: return emptyMap()
            buildList {
                for (world in root.xaeroItems("getAllWorldsIterable")) {
                    val key = world.xaero("getDimId") as? ResourceKey<*>
                        ?: world.xaero("getContainer")?.xaero("getEquivalentDimKey") as? ResourceKey<*>
                        ?: continue
                    for (set in world.xaeroItems("getIterableWaypointSets")) {
                        for (entry in set.xaeroItems("getWaypoints")) {
                            if (entry.xaero("isTemporary") == true || entry.xaero("isServerWaypoint") == true) continue
                            val name = WaypointShare.label(entry.xaero("getName") as String) ?: continue
                            val pos = BlockPos(entry.xaero("getX") as Int, entry.xaero("getY") as Int, entry.xaero("getZ") as Int)
                            add(Waypoint(name, key.location(), pos))
                        }
                    }
                }
            }.distinct()
        } catch (_: ReflectiveOperationException) {
            return null
        } catch (_: LinkageError) {
            return null
        }

        val result = linkedMapOf<String, Waypoint>()
        val byName = waypoints.groupBy(Waypoint::name)
        for ((name, matches) in byName.toSortedMap()) {
            for (waypoint in matches) {
                var selection = if (matches.size == 1) name else "$name (${waypoint.description})"
                while (selection in result || (selection != name && selection in byName)) selection += " #"
                result[selection] = waypoint
            }
        }
        return result
    }

    private fun Any.xaero(method: String): Any? = javaClass.getMethod(method).invoke(this)

    private fun Any.xaeroItems(method: String): List<Any> =
        (xaero(method) as? Iterable<*>)?.filterNotNull().orEmpty()
}
