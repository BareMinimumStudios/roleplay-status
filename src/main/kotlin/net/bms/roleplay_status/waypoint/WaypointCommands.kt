package net.bms.roleplay_status.waypoint

import net.bms.roleplay_status.identity.Identities
import com.mojang.brigadier.CommandDispatcher
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.ArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import net.bms.roleplay_status.RoleplayStatus
import net.minecraft.ChatFormatting
import net.minecraft.resources.ResourceLocation
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.commands.arguments.DimensionArgument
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
                labelArgument()
                    .executes { share(it, privateShare = true) }
            )
        ))
        command.then(Commands.literal("nearby").then(
            labelArgument().executes { share(it, privateShare = false) }
        ))
        val privateCoordinates = namedPlayers()
        addCoordinates(privateCoordinates, privateShare = true)
        privateCoordinates.then(waypointFirst(true))
        command.then(Commands.literal("shareat").then(privateCoordinates))

        val nearbyCoordinates = Commands.literal("nearbyat")
        addCoordinates(nearbyCoordinates, privateShare = false)
        nearbyCoordinates.then(Commands.argument("label", StringArgumentType.string())
            .suggests { _, builder -> builder.buildFuture() }.then(waypointFirst(false)))
        command.then(nearbyCoordinates)

        command.then(Commands.literal("saved").then(
            namedPlayers().then(
                Commands.argument("waypoint", StringArgumentType.string())
                    .suggests { _, builder -> builder.buildFuture() }
                    .executes {
                        it.source.sendFailure(Component.literal("Saved waypoints require Roleplay Status & Essentials and Xaero’s Minimap on your client."))
                        0
                    }
            )
        ))
        dispatcher.register(command)
    }

    private fun waypointFirst(privateShare: Boolean): ArgumentBuilder<CommandSourceStack, *> {
        val position = Commands.argument("position", BlockPosArgument.blockPos())
        if (privateShare) {
            position.then(Commands.argument("recipients", StringArgumentType.greedyString())
                .suggests { context, builder ->
                    val source = context.source
                    WaypointShare.suggestRecipients(source.onlinePlayerNames.filterNot {
                        it.equals(source.textName, ignoreCase = true)
                    }, builder)
                }.executes { share(it, true, remote = true, quotedDimension = true) })
        } else position.executes { share(it, false, remote = true, quotedDimension = true) }
        return Commands.argument("dimension", StringArgumentType.string())
            .suggests { context, builder ->
                val partial = builder.remaining.trim('"')
                for (key in context.source.server.levelKeys()) {
                    val id = key.location().toString()
                    if (id.contains(partial, true)) builder.suggest(StringArgumentType.escapeIfRequired(id))
                }
                builder.buildFuture()
            }.then(position)
    }

    private fun addCoordinates(parent: ArgumentBuilder<CommandSourceStack, *>, privateShare: Boolean) {
        fun coordinates(explicitDimension: Boolean) =
            Commands.argument("position", BlockPosArgument.blockPos()).then(
                labelArgument().executes {
                    share(it, privateShare, remote = true, explicitDimension = explicitDimension)
                }
            )

        parent.then(coordinates(explicitDimension = false))
        parent.then(Commands.literal("in").then(
            Commands.argument("dimension", DimensionArgument.dimension()).then(coordinates(explicitDimension = true))
        ))
    }

    private fun labelArgument() = Commands.argument("label", StringArgumentType.greedyString())
        .suggests { _, builder -> builder.buildFuture() }

    private fun namedPlayers() = Commands.argument("players", StringArgumentType.string())
        .suggests { context, builder ->
            val names = context.source.onlinePlayerNames.filterNot { it.equals(context.source.textName, ignoreCase = true) }
            WaypointShare.suggestPlayers(names, builder)
        }

    private fun share(
        context: CommandContext<CommandSourceStack>,
        privateShare: Boolean,
        remote: Boolean = false,
        explicitDimension: Boolean = false,
        quotedDimension: Boolean = false
    ): Int {
        val source = context.source
        val sender = source.playerOrException
        val config = RoleplayStatus.WAYPOINTS
        fun fail(message: String): Int {
            source.sendFailure(Component.literal(message))
            return 0
        }

        if (!config.enabled.get()) return fail("Waypoint sharing is disabled on this server.")
        if (remote && !config.allowRemoteCoordinates.get()) return fail("This server only allows sharing your current location.")
        val label = WaypointShare.label(StringArgumentType.getString(context, if (quotedDimension && privateShare) "players" else "label"))
            ?: return fail("Use a waypoint name of 1-48 characters without colons or formatting codes.")

        val level = sender.serverLevel()
        val now = sender.server.overworld().gameTime
        val previous = lastShare[sender.uuid]
        if (previous != null && now - previous < config.cooldownTicks.get()) return fail("Please wait before sharing another waypoint.")

        val position = if (remote) BlockPosArgument.getBlockPos(context, "position") else sender.blockPosition()
        if (!Level.isInSpawnableBounds(position)) return fail("The waypoint coordinates are outside the world bounds.")
        val range = config.nearbyRange.get()
        val recipients = if (privateShare) {
            val names = WaypointShare.playerNames(StringArgumentType.getString(context, if (quotedDimension) "recipients" else "players"))
                ?: return fail(if (quotedDimension) "Enter up to 16 player names separated by spaces." else "Enter one player name or put up to 16 player names in quotes.")
            val players = sender.server.playerList
            names.mapNotNull { name ->
                val recipient = players.getPlayerByName(name) ?: return fail("Player $name is not online.")
                recipient.takeUnless { it.uuid == sender.uuid }
            }
        } else {
            level.players().filter { it != sender && WaypointShare.isNearby(it.distanceToSqr(sender), range) }
        }
        if (recipients.isEmpty()) return fail(if (privateShare) "Choose another player." else "No other players are within waypoint sharing range.")

        val dimension = when {
            quotedDimension -> {
                val id = ResourceLocation.tryParse(StringArgumentType.getString(context, "dimension"))
                sender.server.levelKeys().firstOrNull { it.location() == id }?.location()
                    ?: return fail("Unknown dimension. Press Tab to choose one.")
            }
            explicitDimension -> DimensionArgument.getDimension(context, "dimension").dimension().location()
            else -> level.dimension().location()
        }
        val import = WaypointShare.importText(label, position, dimension)?.let(Component::literal)
        lastShare[sender.uuid] = now
        recipients.forEach {
            val message = Component.literal(if (privateShare) "[Private waypoint] " else "[Nearby waypoint] ")
                .withStyle(ChatFormatting.AQUA)
                .append(Identities.forViewer(sender, it).copy().withStyle(ChatFormatting.WHITE))
                .append(Component.literal(" shared $label at ${position.x}, ${position.y}, ${position.z} ($dimension)."))
            it.sendSystemMessage(message)
            if (import != null) it.sendSystemMessage(import)
        }
        source.sendSuccess({ Component.literal("Shared $label with ${recipients.size} player(s).") }, false)
        return recipients.size
    }
}
