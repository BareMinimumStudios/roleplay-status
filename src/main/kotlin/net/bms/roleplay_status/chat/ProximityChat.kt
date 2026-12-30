package net.bms.roleplay_status.chat

import com.mojang.brigadier.CommandDispatcher
import com.mojang.brigadier.arguments.IntegerArgumentType
import net.bms.roleplay_status.RoleplayStatus
import net.bms.roleplay_status.config.ChatConfig.Indicator
import net.bms.roleplay_status.network.StatusPayloads
import net.bms.roleplay_status.state.ServerStatuses
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.network.chat.ChatType
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import java.util.UUID

object ProximityChat {
    val keys = listOf("global", "whisper", "speak", "project", "shout")
    private val symbols = listOf("◎", "·", "●", "◆", "▲")
    fun color(mode: Int) = (config.range(mode)?.color ?: config.globalColor).toInt() and 0xFFFFFF
    private val session = mutableMapOf<UUID, Int>()
    private val mutedMonitor = mutableSetOf<UUID>()
    private val sent = mutableMapOf<UUID, StatusPayloads.Channel>()
    private val config get() = RoleplayStatus.CHAT

    fun leave(id: UUID) {
        session.remove(id)
        mutedMonitor.remove(id)
        sent.remove(id)
    }
    fun clear() { session.clear(); mutedMonitor.clear(); sent.clear() }

    private fun mode(player: ServerPlayer): Int {
        val selected = session[player.uuid] ?: if (config.remember.get()) ServerStatuses.data(player.server).channel(player.uuid) else null
        return ChatPolicy.mode(selected, config.defaultMode.get(), config.enabled.get(), config.global.get())
    }

    fun label(mode: Int): String {
        val range = config.range(mode) ?: return "Global"
        return range.label.get() + " · " + range.meters.get() + "m"
    }

    private fun staff(player: ServerPlayer) = config.monitor.get() && player.hasPermissions(config.operatorLevel.get())

    fun sync(player: ServerPlayer, force: Boolean = false, open: Boolean = false) {
        if (!ServerStatuses.subscribed(player.uuid)) return
        val packet = StatusPayloads.Channel(mode(player), open)
        if (force || open || sent[player.uuid] != packet) {
            ServerStatuses.send(player, packet)
            if (!open) sent[player.uuid] = packet
        }
    }

    fun welcome(player: ServerPlayer) {
        sync(player, force = true)
        if (!config.enabled.get()) return
        val note = if (config.monitor.get()) " Staff can monitor local chat." else ""
        player.sendSystemMessage(Component.literal("Chat: " + label(mode(player)) + ". /rpchat to change." + note))
    }

    /** Bridges should call this before relaying ordinary public player messages. */
    @JvmStatic fun isGlobal(player: ServerPlayer) = mode(player) == 0

    @JvmStatic fun delivery(sender: ServerPlayer, recipient: ServerPlayer): ChatPolicy.Delivery {
        val radius = config.range(mode(sender))?.meters?.get() ?: 0
        return ChatPolicy.delivery(radius, sender.distanceToSqr(recipient), sender.level() === recipient.level(),
            staff(recipient) && recipient.uuid !in mutedMonitor, config.crossDimension.get())
    }

    @JvmStatic fun route(sender: ServerPlayer?, recipient: ServerPlayer, type: ChatType.Bound): ChatType.Bound? {
        if (sender == null || !config.enabled.get()) return type
        if (!type.chatType().`is`(ChatType.CHAT) && !(config.actions.get() && type.chatType().`is`(ChatType.EMOTE_COMMAND))) return type
        val audience = delivery(sender, recipient)
        if (audience == ChatPolicy.Delivery.HIDDEN) return null
        val monitor = audience == ChatPolicy.Delivery.MONITOR
        if (!monitor && !config.prefixes.get()) return type
        val mode = mode(sender)
        val distance = config.range(mode)?.meters?.get()?.let { "$it" + "m" } ?: "G"
        if (!monitor && mode == 0 && !config.showGlobal.get()) return type
        val tag = if (monitor) "Monitor · $distance · " + sender.level().dimension().location().path
        else when (config.indicator.get()) {
            Indicator.DISTANCE -> distance
            Indicator.CHANNEL -> config.range(mode)?.label?.get() ?: "Global"
            Indicator.ICON -> symbols[mode]
            Indicator.HIDDEN -> return type
        }
        val name = Component.literal("[$tag] ").withColor(color(mode))
        return ChatType.Bound(type.chatType(), name, type.targetName())
    }

    private fun select(source: CommandSourceStack, mode: Int): Int {
        val player = source.playerOrException
        if (!config.enabled.get() || mode !in 0..4 || (mode == 0 && !config.global.get())) {
            source.sendFailure(Component.literal("That channel is unavailable."))
            return 0
        }
        session[player.uuid] = mode
        if (config.remember.get()) ServerStatuses.data(player.server).setChannel(player.uuid, mode)
        sync(player, force = true)
        player.displayClientMessage(Component.literal("Chat: " + label(mode)).withColor(color(mode)), true)
        return 1
    }

    fun register(dispatcher: CommandDispatcher<CommandSourceStack>) {
        val root = Commands.literal("rpchat").executes {
            val player = it.source.playerOrException
            if (config.enabled.get()) sync(player, open = true)
            else it.source.sendFailure(Component.literal("Proximity chat is disabled."))
            1
        }
        keys.forEachIndexed { index, key -> root.then(Commands.literal(key).executes { select(it.source, index) }) }
        root.then(Commands.literal("range").then(Commands.argument("meters", IntegerArgumentType.integer(1, 512))
            .suggests { _, builder ->
                for (i in 1..4) builder.suggest(config.range(i)!!.meters.get())
                builder.buildFuture()
            }.executes {
                val meters = IntegerArgumentType.getInteger(it, "meters")
                val mode = (1..4).firstOrNull { i -> config.range(i)!!.meters.get() == meters }
                select(it.source, mode ?: -1)
            }))
        root.then(Commands.literal("monitor").requires { it.player?.let(::staff) == true }.executes {
            val p = it.source.playerOrException
            val off = mutedMonitor.add(p.uuid)
            if (!off) mutedMonitor.remove(p.uuid)
            p.sendSystemMessage(Component.literal(if (off) "Chat monitoring off for this session." else "Chat monitoring on."))
            1
        })
        dispatcher.register(root)
    }
}
