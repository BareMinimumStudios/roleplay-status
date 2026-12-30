package net.bms.roleplay_status.identity

import net.bms.roleplay_status.RoleplayStatus
import net.minecraft.server.level.ServerPlayer

// Guardian 0.4.x has no identity event. Use its command policy for GUI equivalents only.
// Real typed commands are already recorded by Guardian.
object GuardianAudit {
    private val capture by lazy {
        runCatching {
            val kind = Class.forName("com.bareminimumstudios.guardian.domain.PlayerActivityKind")
            val method = Class.forName("com.bareminimumstudios.guardian.platform.minecraft.PlayerActivityCapture")
                .getMethod("capture", ServerPlayer::class.java, kind, String::class.java)
            method to kind.getField("COMMAND").get(null)
        }.getOrNull()
    }

    fun edited(p: ServerPlayer, name: String?) {
        if (!RoleplayStatus.CHAT.characters.guardian.get()) return
        val (method, kind) = capture ?: return
        val command = if (name == null) "rpname reset" else "rpname set $name"
        runCatching { method.invoke(null, p, kind, command) }
            .onFailure { RoleplayStatus.LOGGER.warn("Guardian identity audit failed", it) }
    }
}
