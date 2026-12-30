package net.bms.roleplay_status.fabric

import net.bms.roleplay_status.RoleplayStatus
import net.bms.roleplay_status.identity.Identities
import net.bms.roleplay_status.chat.ProximityChat
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents
import net.bms.roleplay_status.dice.DiceCommands
import net.bms.roleplay_status.waypoint.WaypointCommands
import net.bms.roleplay_status.dice.DicePayload
import net.bms.roleplay_status.network.StatusPayloads
import net.bms.roleplay_status.state.ServerStatuses
import net.fabricmc.api.ModInitializer
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.fabricmc.loader.api.FabricLoader

class FabricEntrypoint : ModInitializer {
    override fun onInitialize() {
        RoleplayStatus.initialize(FabricLoader.getInstance().configDir)
        PayloadTypeRegistry.playC2S().register(StatusPayloads.EDIT_NAME, StatusPayloads.EDIT_NAME_CODEC)
        PayloadTypeRegistry.playS2C().register(StatusPayloads.NAME, StatusPayloads.NAME_CODEC)
        ServerPlayNetworking.registerGlobalReceiver(StatusPayloads.EDIT_NAME) { packet, context ->
            context.server().execute { Identities.update(context.player(), packet.raw, packet.prefix, packet.suffix, true) }
        }
        PayloadTypeRegistry.playC2S().register(StatusPayloads.HELLO, StatusPayloads.HELLO_CODEC)
        PayloadTypeRegistry.playC2S().register(StatusPayloads.CHANGE, StatusPayloads.CHANGE_CODEC)
        PayloadTypeRegistry.playS2C().register(StatusPayloads.CHANNEL, StatusPayloads.CHANNEL_CODEC)
        PayloadTypeRegistry.playS2C().register(StatusPayloads.READY, StatusPayloads.READY_CODEC)
        PayloadTypeRegistry.playS2C().register(StatusPayloads.SYNC, StatusPayloads.SYNC_CODEC)
        PayloadTypeRegistry.playS2C().register(DicePayload.TYPE, DicePayload.CODEC)
        CommandRegistrationCallback.EVENT.register { dispatcher, _, _ -> DiceCommands.register(dispatcher); WaypointCommands.register(dispatcher); ProximityChat.register(dispatcher); Identities.register(dispatcher) }
        DiceCommands.sendAnimation = { player, packet ->
            if (ServerPlayNetworking.canSend(player, DicePayload.TYPE)) ServerPlayNetworking.send(player, packet)
        }
        ServerTickEvents.END_SERVER_TICK.register { ServerStatuses.tick(it) }
        ServerStatuses.send = { player, packet -> ServerPlayNetworking.send(player, packet) }
        ServerPlayNetworking.registerGlobalReceiver(StatusPayloads.HELLO) { packet, context ->
            context.server().execute { ServerStatuses.hello(context.player(), packet.protocol) }
        }
        ServerPlayNetworking.registerGlobalReceiver(StatusPayloads.CHANGE) { packet, context ->
            context.server().execute { ServerStatuses.change(context.player(), packet.status, packet.noSleep, packet.minutes) }
        }
        ServerPlayConnectionEvents.JOIN.register { handler, _, _ -> ServerStatuses.join(handler.player) }
        ServerPlayConnectionEvents.DISCONNECT.register { handler, _ -> ServerStatuses.leave(handler.player); DiceCommands.leave(handler.player); WaypointCommands.leave(handler.player) }
        ServerLifecycleEvents.SERVER_STARTED.register { ServerStatuses.clear(); DiceCommands.clear(); WaypointCommands.clear() }
        ServerLifecycleEvents.SERVER_STOPPED.register { ServerStatuses.clear(); DiceCommands.clear(); WaypointCommands.clear() }
    }
}
