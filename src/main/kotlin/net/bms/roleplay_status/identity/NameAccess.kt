package net.bms.roleplay_status.identity

import net.bms.roleplay_status.RoleplayStatus
import net.bms.roleplay_status.config.ChatConfig.Access
import net.luckperms.api.LuckPermsProvider
import net.luckperms.api.util.Tristate
import net.minecraft.server.level.ServerPlayer
import java.util.UUID

object NameAccess {
    const val NAME = 1
    const val COLOR = 2
    const val GRADIENT = 4
    const val PREFIX = 8
    const val SUFFIX = 16
    const val FORMAT = 32

    fun resolve(p: ServerPlayer): Int {
        val config = RoleplayStatus.CHAT.characters
        val operator = p.hasPermissions(2)
        val permissions by lazy { lookup(p.uuid, operator) }
        fun flag(mode: Access, node: String, bit: Int): Int {
            val allowed = when (mode) {
                Access.EVERYONE -> true
                Access.OPERATORS -> operator
                Access.PERMISSION -> permissions("roleplay_status.$node")
                Access.DISABLED -> false
            }
            return if (allowed) bit else 0
        }
        if (flag(config.names.get(), "name", NAME) == 0) return 0
        return NAME or flag(config.colors.get(), "name.color", COLOR) or
            flag(config.gradients.get(), "name.gradient", GRADIENT) or
            flag(config.prefixColors.get(), "prefix.color", PREFIX) or
            flag(config.suffixColors.get(), "suffix.color", SUFFIX) or
            flag(config.formatting.get(), "name.formatting", FORMAT)
    }

    // Keep optional API references in a separate class, loaded only for permission mode.
    private fun lookup(id: UUID, operator: Boolean): (String) -> Boolean = try {
        LuckPermsAccess.lookup(id, operator)
    } catch (_: NoClassDefFoundError) {
        { operator }
    } catch (_: IllegalStateException) {
        { false }
    }
}

private object LuckPermsAccess {
    fun lookup(id: UUID, operator: Boolean): (String) -> Boolean {
        val user = LuckPermsProvider.get().userManager.getUser(id) ?: return { false }
        val data = user.cachedData.permissionData
        return { node ->
            val result = data.checkPermission(node)
            if (result == Tristate.UNDEFINED) operator else result.asBoolean()
        }
    }
}
