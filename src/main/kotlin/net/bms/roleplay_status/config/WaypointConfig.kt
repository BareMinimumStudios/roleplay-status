package net.bms.roleplay_status.config

import me.fzzyhmstrs.fzzy_config.annotations.RootConfig
import me.fzzyhmstrs.fzzy_config.api.ConfigApiJava
import me.fzzyhmstrs.fzzy_config.api.FileType
import me.fzzyhmstrs.fzzy_config.config.Config
import me.fzzyhmstrs.fzzy_config.util.Translatable
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedBoolean
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt
import net.bms.roleplay_status.RoleplayStatus
import net.minecraft.resources.ResourceLocation

@RootConfig
@Translatable.Name("Waypoint sharing")
class WaypointConfig : Config(ResourceLocation.fromNamespaceAndPath(RoleplayStatus.MOD_ID, "waypoints")) {
    @Translatable.Name("Enable waypoint sharing")
    var enabled = ValidatedBoolean(true)

    @Translatable.Name("Nearby range (blocks)")
    var nearbyRange = ValidatedInt(5, 256, 1)

    @Translatable.Name("Allow sharing other coordinates")
    @Translatable.Desc("Enable the shareat and nearbyat commands. By default, players can only share where they are standing.")
    var allowRemoteCoordinates = ValidatedBoolean(false)

    @Translatable.Name("Cooldown (ticks)")
    var cooldownTicks = ValidatedInt(60, 1200, 0)

    override fun defaultPermLevel() = 2
    override fun fileType() = FileType.JSON

    companion object {
        fun register(): WaypointConfig = ConfigApiJava.registerAndLoadConfig(::WaypointConfig)
    }
}
