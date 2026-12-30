package net.bms.roleplay_status.neoforge

import net.bms.roleplay_status.dice.DicePayload
import net.bms.roleplay_status.identity.Identities
import net.bms.roleplay_status.network.StatusPayloads
import net.bms.roleplay_status.network.StreamCodec
import net.bms.roleplay_status.state.ServerStatuses
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer
import net.minecraftforge.network.NetworkDirection
import net.minecraftforge.network.NetworkRegistry
import net.minecraftforge.network.PacketDistributor

object ForgeWire {
    private val version = StatusPayloads.PROTOCOL.toString()
    val channel = NetworkRegistry.newSimpleChannel(ResourceLocation("roleplay_status","main"), { version }, version::equals, version::equals)
    fun send(player: ServerPlayer, packet: Any) = channel.send(PacketDistributor.PLAYER.with { player }, packet)

    private inline fun <reified T: Any> register(id: Int, codec: StreamCodec<FriendlyByteBuf, T>, server: Boolean = false, crossinline handler: (T, ServerPlayer?) -> Unit) {
        val direction = if (server) NetworkDirection.PLAY_TO_SERVER else NetworkDirection.PLAY_TO_CLIENT
        channel.messageBuilder(T::class.java, id, direction)
            .encoder { msg, buf -> codec.encode(buf,msg) }
            .decoder { codec.decode(it) }
            .consumerMainThread { msg, context -> handler(msg, context.get().sender) }
            .add()
    }
    fun register() {
        register(0, StatusPayloads.HELLO_CODEC, true) { msg,p -> ServerStatuses.hello(requireNotNull(p),msg.protocol) }
        register(1, StatusPayloads.CHANGE_CODEC, true) { msg,p -> ServerStatuses.change(requireNotNull(p),msg.status,msg.noSleep,msg.minutes) }
        register(2, StatusPayloads.EDIT_NAME_CODEC, true) { msg,p -> Identities.update(requireNotNull(p),msg.raw,msg.prefix,msg.suffix,true) }
        register(3, StatusPayloads.READY_CODEC) { msg,_ -> NeoForgeClient.ready(msg) }
        register(4, StatusPayloads.SYNC_CODEC) { msg,_ -> NeoForgeClient.sync(msg) }
        register(5, StatusPayloads.NAME_CODEC) { msg,_ -> NeoForgeClient.name(msg) }
        register(6, StatusPayloads.CHANNEL_CODEC) { msg,_ -> NeoForgeClient.channel(msg) }
        register(7, DicePayload.CODEC) { msg,_ -> NeoForgeClient.dice(msg) }
    }
}
