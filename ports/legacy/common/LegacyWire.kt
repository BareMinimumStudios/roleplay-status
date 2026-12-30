package net.bms.roleplay_status.network

import io.netty.buffer.Unpooled
import net.bms.roleplay_status.dice.DicePayload
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.resources.ResourceLocation

interface StreamCodec<B, T> {
    fun encode(buf: B, value: T)
    fun decode(buf: B): T
}

interface CustomPacketPayload {
    class Type<T>(val id: ResourceLocation)
    fun type(): Type<*>
}

object LegacyWire {
    fun encode(value: CustomPacketPayload) = FriendlyByteBuf(Unpooled.buffer()).apply {
        when (value) {
            is StatusPayloads.Hello -> StatusPayloads.HELLO_CODEC.encode(this, value)
            is StatusPayloads.Change -> StatusPayloads.CHANGE_CODEC.encode(this, value)
            is StatusPayloads.EditName -> StatusPayloads.EDIT_NAME_CODEC.encode(this, value)
            is StatusPayloads.Channel -> StatusPayloads.CHANNEL_CODEC.encode(this, value)
            is StatusPayloads.Ready -> StatusPayloads.READY_CODEC.encode(this, value)
            is StatusPayloads.Sync -> StatusPayloads.SYNC_CODEC.encode(this, value)
            is StatusPayloads.Name -> StatusPayloads.NAME_CODEC.encode(this, value)
            is DicePayload -> DicePayload.CODEC.encode(this, value)
            else -> error("Unknown payload")
        }
    }
}
