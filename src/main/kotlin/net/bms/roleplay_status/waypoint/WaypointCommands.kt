package net.bms.roleplay_status.waypoint

import com.mojang.brigadier.CommandDispatcher
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.context.CommandContext
import net.bms.roleplay_status.RoleplayStatus
import net.minecraft.ChatFormatting
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.commands.SharedSuggestionProvider
import net.minecraft.commands.arguments.coordinates.BlockPosArgument
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.level.Level
import java.util.UUID

object WaypointCommands {
    private val lastShare = HashMap<UUID, Long>()

    fun clear() = lastShare.clear()

    fun leave(player: ServerPlayer) {
        lastShare.remove(player.uuid)
    }

    fun register(dispatcher: CommandDispatcher<CommandSourceStack>) {
        val command = Commands.literal("rpwaypoint")
        command.then(Commands.literal("share").then(
            namedPlayers().then(
                Commands.argument("label", StringArgumentType.greedyString()).executes { share(it, privateShare = true) }
            )
        ))
        command.then(Commands.literal("nearby").then(
            Commands.argument("label", StringArgumentType.greedyString()).executes { share(it, privateShare = false) }
        ))
        command.then(Commands.literal("shareat").then(
            namedPlayers().then(
                Commands.argument("position", BlockPosArgument.blockPos()).then(
                    Commands.argument("label", StringArgumentType.greedyString()).executes { share(it, privateShare = true, remote = true) }
                )
            )
        ))
        command.then(Commands.literal("nearbyat").then(
            Commands.argument("position", BlockPosArgument.blockPos()).then(
                Commands.argument("label", StringArgumentType.greedyString()).executes { share(it, privateShare = false, remote = true) }
            )
        ))
        dispatcher.register(command)
    }

    private fun namedPlayers() = Commands.argument("players", StringArgumentType.string())
        .suggests { context, builder -> SharedSuggestionProvider.suggest(context.source.onlinePlayerNames, builder) }

    private fun share(context: CommandContext<CommandSourceStack>, privateShare: Boolean, remote: Boolean = false): Int {
        val source = context.source
        val sender = source.playerOrException
        val config = RoleplayStatus.WAYPOINTS
        fun fail(message: String): Int {
            source.sendFailure(Component.literal(message))
            return 0
        }

        if (!config.enabled.get()) return fail("Waypoint sharing is disabled on this server.")
        if (remote && !config.allowRemoteCoordinates.get()) return fail("This server only allows sharing your current location.")
        val label = WaypointShare.label(StringArgumentType.getString(context, "label"))
            ?: return fail("Use a waypoint name of 1-48 characters without colons or formatting codes.")

        val level = sender.serverLevel()
        val now = sender.server.overworld().gameTime
        val previous = lastShare[sender.uuid]
        if (previous != null && now - previous < config.cooldownTicks.get()) return fail("Please wait before sharing another waypoint.")

        val position = if (remote) BlockPosArgument.getBlockPos(context, "position") else sender.blockPosition()
        if (!Level.isInSpawnableBounds(position)) return fail("The waypoint coordinates are outside the world bounds.")
        val range = config.nearbyRange.get()
        val recipients = if (privateShare) {
            val names = WaypointShare.playerNames(StringArgumentType.getString(context, "players"))
                ?: return fail("Enter one player name or put up to 16 player names in quotes.")
            val players = sender.server.playerList
            names.mapNotNull { name ->
                val recipient = players.getPlayerByName(name) ?: return fail("Player $name is not online.")
                recipient.takeUnless { it.uuid == sender.uuid }
            }
        } else {
            level.players().filter { it != sender && WaypointShare.isNearby(it.distanceToSqr(sender), range) }
        }
        if (recipients.isEmpty()) return fail(if (privateShare) "Choose another player." else "No other players are within waypoint sharing range.")

        val dimension = level.dimension().location()
        val message = Component.literal(if (privateShare) "[Private waypoint] " else "[Nearby waypoint] ")
            .withStyle(ChatFormatting.AQUA)
            .append(sender.name.copy().withStyle(ChatFormatting.WHITE))
            .append(Component.literal(" shared $label at ${position.x}, ${position.y}, ${position.z} ($dimension)."))
        val import = WaypointShare.importText(label, position, dimension)?.let(Component::literal)
        lastShare[sender.uuid] = now
        recipients.forEach {
            it.sendSystemMessage(message)
            if (import != null) it.sendSystemMessage(import)
        }
        source.sendSuccess({ Component.literal("Shared $label with ${recipients.size} player(s).") }, false)
        return recipients.size
    }
}
