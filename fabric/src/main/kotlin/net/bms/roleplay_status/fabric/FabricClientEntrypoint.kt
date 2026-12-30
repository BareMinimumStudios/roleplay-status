package net.bms.roleplay_status.fabric

import net.bms.roleplay_status.client.ClientStatusRuntime
import net.bms.roleplay_status.client.ChatWheel
import net.bms.roleplay_status.client.NameEditor
import net.bms.roleplay_status.client.DiceOverlay
import net.bms.roleplay_status.dice.DicePayload
import net.bms.roleplay_status.network.StatusPayloads
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback

class FabricClientEntrypoint : ClientModInitializer {
    override fun onInitializeClient() {
        ClientStatusRuntime.initialize()
        ClientPlayNetworking.registerGlobalReceiver(DicePayload.TYPE) { packet, context ->
            context.client().execute { DiceOverlay.accept(packet) }
        }
        HudRenderCallback.EVENT.register { graphics, _ -> DiceOverlay.render(graphics); ChatWheel.hud(graphics) }
        KeyBindingHelper.registerKeyBinding(ChatWheel.KEY)
        ClientPlayNetworking.registerGlobalReceiver(StatusPayloads.CHANNEL) { packet, context ->
            context.client().execute { ChatWheel.accept(packet) }
        }
        KeyBindingHelper.registerKeyBinding(ClientStatusRuntime.KEY)
        KeyBindingHelper.registerKeyBinding(ClientStatusRuntime.WAYPOINT_KEY)
        NameEditor.submit = { ClientPlayNetworking.send(it) }
        ClientPlayNetworking.registerGlobalReceiver(StatusPayloads.NAME) { packet, context ->
            context.client().execute { NameEditor.accept(packet) }
        }
        ClientStatusRuntime.sendChange = { ClientPlayNetworking.send(it) }
        ClientStatusRuntime.sendHello = {
            if (ClientPlayNetworking.canSend(StatusPayloads.HELLO)) ClientPlayNetworking.send(StatusPayloads.Hello())
        }
        ClientPlayNetworking.registerGlobalReceiver(StatusPayloads.READY) { packet, context ->
            context.client().execute { ClientStatusRuntime.acceptReady(packet) }
        }
        ClientPlayNetworking.registerGlobalReceiver(StatusPayloads.SYNC) { packet, context ->
            context.client().execute { ClientStatusRuntime.acceptSync(packet) }
        }
        ClientPlayConnectionEvents.JOIN.register { _, _, _ ->
            if (ClientPlayNetworking.canSend(StatusPayloads.HELLO)) ClientPlayNetworking.send(StatusPayloads.Hello())
        }
        ClientPlayConnectionEvents.DISCONNECT.register { _, _ -> ClientStatusRuntime.reset() }
        ClientTickEvents.END_CLIENT_TICK.register { ClientStatusRuntime.tick() }
    }
}
