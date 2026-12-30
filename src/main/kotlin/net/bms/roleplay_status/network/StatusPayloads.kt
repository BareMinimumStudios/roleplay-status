package net.bms.roleplay_status.network

import net.bms.roleplay_status.RoleplayStatus
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.ResourceLocation
import java.util.UUID

object StatusPayloads {
    const val PROTOCOL = 7
    data class EditName(val raw: String, val prefix: String = "", val suffix: String = "") : CustomPacketPayload { override fun type() = EDIT_NAME }
    val EDIT_NAME = type<EditName>("edit_name")
    val EDIT_NAME_CODEC = codec({ EditName(it.readUtf(1024), it.readUtf(512), it.readUtf(512)) }, { buf, value -> buf.writeUtf(value.raw, 1024).writeUtf(value.prefix, 512).writeUtf(value.suffix, 512) })
    data class Name(val id: UUID, val raw: String, val open: Boolean = false, val prefix: String = "", val suffix: String = "", val access: Int = 0) : CustomPacketPayload { override fun type() = NAME }
    val NAME = type<Name>("name")
    val NAME_CODEC = codec({ buf ->
        val id = buf.readUUID()
        val raw = buf.readUtf(1024)
        val flags = buf.readUnsignedByte().toInt()
        Name(id, raw, flags and 1 != 0, buf.readUtf(512), buf.readUtf(512), flags ushr 1)
    }, { buf, value ->
        buf.writeUUID(value.id)
        buf.writeUtf(value.raw, 1024)
        buf.writeByte(if (value.open) (value.access shl 1) or 1 else 0)
        buf.writeUtf(value.prefix, 512)
        buf.writeUtf(value.suffix, 512)
    })
    data class Channel(val mode: Int, val open: Boolean) : CustomPacketPayload { override fun type() = CHANNEL }
    val CHANNEL = type<Channel>("channel")
    val CHANNEL_CODEC = codec({ Channel(it.readVarInt(), it.readBoolean()) }, { buf, value ->
        buf.writeVarInt(value.mode)
        buf.writeBoolean(value.open)
    })
    private fun <T : CustomPacketPayload> type(path: String) =
        CustomPacketPayload.Type<T>(ResourceLocation.fromNamespaceAndPath(RoleplayStatus.MOD_ID, path))
    val HELLO = type<Hello>("hello")
    val CHANGE = type<Change>("change")
    val READY = type<Ready>("ready")
    val SYNC = type<Sync>("sync")

    val HELLO_CODEC = codec({ Hello(it.readVarInt()) }, { buf, value -> buf.writeVarInt(value.protocol) })
    val CHANGE_CODEC = codec({ Change(it.readUtf(64), it.readBoolean(), it.readVarInt()) }, { buf, value ->
        buf.writeUtf(value.status, 64); buf.writeBoolean(value.noSleep); buf.writeVarInt(value.minutes)
    })
    val READY_CODEC = codec({ Ready(it.readVarInt()) }, { buf, value -> buf.writeVarInt(value.protocol) })
    val SYNC_CODEC = codec({ Sync(it.readUUID(), it.readUtf(64), it.readBoolean(), it.readBoolean(), it.readUtf(16)) }, { buf, value ->
        buf.writeUUID(value.player); buf.writeUtf(value.status, 64)
        buf.writeBoolean(value.noSleep); buf.writeBoolean(value.removed); buf.writeUtf(value.profileName, 16)
    })

    private fun <T : Any> codec(read: (RegistryFriendlyByteBuf) -> T, write: (RegistryFriendlyByteBuf, T) -> Unit) =
        object : StreamCodec<RegistryFriendlyByteBuf, T> {
            override fun decode(buf: RegistryFriendlyByteBuf): T = read(buf)
            override fun encode(buf: RegistryFriendlyByteBuf, value: T) = write(buf, value)
        }

    data class Hello(val protocol: Int = PROTOCOL) : CustomPacketPayload { override fun type() = HELLO }
    data class Change @JvmOverloads constructor(val status: String, val noSleep: Boolean, val minutes: Int = 0) : CustomPacketPayload { override fun type() = CHANGE }
    data class Ready(val protocol: Int = PROTOCOL) : CustomPacketPayload { override fun type() = READY }
    data class Sync @JvmOverloads constructor(val player: UUID, val status: String, val noSleep: Boolean, val removed: Boolean = false, val profileName: String = "") : CustomPacketPayload {
        override fun type() = SYNC
    }
}
