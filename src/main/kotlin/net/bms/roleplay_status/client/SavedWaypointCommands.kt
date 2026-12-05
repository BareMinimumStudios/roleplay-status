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
    private const val PREFIX = "rpwaypoint saved "

    private data class Waypoint(val name: String, val dimension: ResourceLocation, val position: BlockPos) {
        val description get() = "$dimension · ${position.x}, ${position.y}, ${position.z}"
    }

    @JvmStatic
    fun suggest(input: String): CompletableFuture<Suggestions>? {
        val reader = targetReader(input) ?: return null
        val builder = SuggestionsBuilder(input, reader.cursor)
        val partial = builder.remaining.removePrefix("\"").replace("\\\"", "\"").replace("\\\\", "\\")
        for ((selection, waypoint) in available().orEmpty()) {
            if (selection.startsWith(partial, ignoreCase = true)) {
                builder.suggest(StringArgumentType.escapeIfRequired(selection), Component.literal(waypoint.description))
            }
        }
        return builder.buildFuture()
    }

    @JvmStatic
    fun send(listener: ClientPacketListener, command: String): Boolean {
        if (listener.commands.root.getChild("rpwaypoint")?.getChild("saved") == null) return false
        val reader = targetReader(command) ?: return false
        val players = command.substring(PREFIX.length, reader.cursor).trimEnd()
        val selection = try {
            reader.readString().takeIf { it.isNotEmpty() && !reader.canRead() }
        } catch (_: CommandSyntaxException) {
            null
        } ?: return false

        val waypoints = available()
        val found = waypoints?.entries?.firstOrNull { it.key == selection }
            ?: waypoints?.entries?.filter { it.key.equals(selection, ignoreCase = true) }?.singleOrNull()
        if (found == null) {
            val message = if (waypoints == null) "Saved waypoint sharing requires a compatible Xaero’s Minimap client."
                else "Waypoint not found. Press Tab to choose a saved waypoint."
            Minecraft.getInstance().player?.displayClientMessage(Component.literal(message), false)
        } else {
            val waypoint = found.value
            val position = waypoint.position
            listener.sendCommand("rpwaypoint shareat $players in ${waypoint.dimension} ${position.x} ${position.y} ${position.z} ${waypoint.name}")
        }
        return true
    }

    private fun targetReader(input: String): StringReader? {
        val start = if (input.startsWith('/')) 1 else 0
        if (!input.startsWith(PREFIX, start)) return null
        val reader = StringReader(input).apply { cursor = start + PREFIX.length }
        try {
            reader.readString()
        } catch (_: CommandSyntaxException) {
            return null
        }
        if (!reader.canRead() || reader.peek() != ' ') return null
        reader.skipWhitespace()
        return reader
    }

    // Xaero is optional. The methods below are part of its own classes and have
    // the same names in the Fabric and NeoForge builds.
    private fun available(): Map<String, Waypoint>? {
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
        for ((name, matches) in waypoints.groupBy(Waypoint::name).toSortedMap()) {
            for (waypoint in matches) {
                var selection = if (matches.size == 1) name else "$name (${waypoint.description})"
                while (selection in result || (selection != name && waypoints.any { it.name == selection })) selection += " #"
                result[selection] = waypoint
            }
        }
        return result
    }

    private fun Any.xaero(method: String): Any? = javaClass.getMethod(method).invoke(this)

    private fun Any.xaeroItems(method: String): List<Any> =
        (xaero(method) as? Iterable<*>)?.filterNotNull().orEmpty()
}
