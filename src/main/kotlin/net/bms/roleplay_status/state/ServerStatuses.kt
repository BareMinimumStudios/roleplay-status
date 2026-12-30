package net.bms.roleplay_status.state

import net.bms.roleplay_status.RoleplayStatus
import net.bms.roleplay_status.chat.ProximityChat
import net.minecraft.Util
import net.minecraft.world.level.storage.LevelResource
import net.bms.roleplay_status.identity.Identities
import net.bms.roleplay_status.network.StatusPayloads
import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer
import java.util.UUID

object ServerStatuses {
    private val presence = mutableMapOf<UUID, Presence>()
    private val displayed = mutableMapOf<UUID, PlayerStatus>()
    private val subscribed = mutableSetOf<UUID>()
    private val lastHello = mutableMapOf<UUID, Int>()
    private val lastChange = mutableMapOf<UUID, Int>()
    lateinit var send: (ServerPlayer, CustomPacketPayload) -> Unit

    fun subscribed(id: UUID) = id in subscribed
    internal fun data(server: MinecraftServer): StatusData =
        server.overworld().dataStorage.computeIfAbsent(StatusData.FACTORY, "roleplay_status")
            .attach(server.getWorldPath(LevelResource.ROOT).resolve("data/roleplay_status/identities"))

    fun clear() { Identities.clear(); ProximityChat.clear(); presence.clear(); displayed.clear(); subscribed.clear(); lastChange.clear(); lastHello.clear() }
    fun hello(player: ServerPlayer, protocol: Int) {
        if (player.server.playerList.getPlayer(player.uuid) !== player) return
        if (protocol != StatusPayloads.PROTOCOL) {
            player.connection.disconnect(Component.translatable("disconnect.roleplay_status.protocol"))
            return
        }
        val server = player.server
        val previous = lastHello[player.uuid]
        if (previous != null && server.tickCount - previous < 20) return
        lastHello[player.uuid] = server.tickCount
        val newlySubscribed = subscribed.add(player.uuid)
        send(player, StatusPayloads.Ready())
        for (other in server.playerList.players) {
            send(player, packet(other, current(other)))
            val name = Identities.packet(other, player)
            if (name.raw.isNotEmpty()) send(player, name)
        }
        if (newlySubscribed) Identities.refresh(player)
        if (newlySubscribed) ProximityChat.welcome(player) else ProximityChat.sync(player, force = true)
        if (newlySubscribed) broadcast(server, packet(player, current(player)))
    }

    fun change(player: ServerPlayer, status: String, noSleep: Boolean, minutes: Int) {
        if (player.server.playerList.getPlayer(player.uuid) !== player) return
        if (player.uuid !in subscribed) return
        val value = PlayerStatus.validated(status, noSleep) ?: return
        val server = player.server
        val store = data(server)
        if (minutes !in -1..1440 || (minutes >= 0 && !RoleplayStatus.CONFIG.enabled(status))) return
        // Limit client-driven persistence and broadcasts to two updates per second.
        val tick = server.tickCount
        val previous = lastChange[player.uuid]
        if (previous != null && tick - previous < 10) {
            send(player, packet(player, current(player)))
            return
        }
        lastChange[player.uuid] = tick
        val base = store.get(player.uuid)
        // -1 updates only No Sleep, 0 persists, positive durations expire.
        if (minutes >= 0) presence.getOrPut(player.uuid, ::Presence).select(status, minutes, Util.getMillis())
        val saved = if (minutes == 0) value else base.copy(noSleep = noSleep)
        if (saved != base) store.set(player.uuid, saved)
        if (base.noSleep != noSleep) player.serverLevel().updateSleepingPlayerList()
        refresh(player)
        if (minutes > 0) player.displayClientMessage(Component.literal("Temporary status set for $minutes min"), true)
    }

    private fun current(player: ServerPlayer): PlayerStatus {
        val base = data(player.server).get(player.uuid)
        val config = RoleplayStatus.CONFIG
        val id = presence.getOrPut(player.uuid, ::Presence).resolve(
            base.status, Util.getMillis(), player.lastActionTime, config.afkMinutes.get(), config::enabled
        )
        return if (id == base.status) base else base.copy(status = id)
    }

    private fun refresh(player: ServerPlayer) {
        val state = current(player)
        if (displayed.put(player.uuid, state) != state) broadcast(player.server, packet(player, state))
    }

    fun tick(server: MinecraftServer) {
        if (server.tickCount % 20 == 0) Identities.checkSettings(server)
        if (server.tickCount % 20 == 0) server.playerList.players.forEach { refresh(it); ProximityChat.sync(it) }
    }

    fun join(player: ServerPlayer) {
        Identities.join(player)
        presence[player.uuid] = Presence().apply { select("", 0, Util.getMillis()) }
        refresh(player)
    }

    fun leave(player: ServerPlayer) {
        Identities.leave(player.uuid)
        ProximityChat.leave(player.uuid)
        presence.remove(player.uuid)
        displayed.remove(player.uuid)
        subscribed.remove(player.uuid)
        lastChange.remove(player.uuid)
        lastHello.remove(player.uuid)
        broadcast(player.server, StatusPayloads.Sync(player.uuid, "", false, true))
    }

    @JvmStatic fun excludedFromSleep(player: ServerPlayer): Boolean = data(player.server).get(player.uuid).noSleep
    private fun packet(player: ServerPlayer, state: PlayerStatus) = StatusPayloads.Sync(player.uuid, state.status, state.noSleep, false, player.gameProfile.name.take(16))
    private fun broadcast(server: MinecraftServer, payload: CustomPacketPayload) {
        server.playerList.players.filter { it.uuid in subscribed }.forEach { send(it, payload) }
    }
}
