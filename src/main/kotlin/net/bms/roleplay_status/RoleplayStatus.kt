package net.bms.roleplay_status

import java.nio.file.Path
import net.bms.roleplay_status.identity.Identities
import net.bms.roleplay_status.config.ChatConfig
import net.bms.roleplay_status.config.DiceConfig
import net.bms.roleplay_status.config.WaypointConfig
import net.bms.roleplay_status.config.RoleplayStatusConfig
import org.slf4j.LoggerFactory

object RoleplayStatus {
    const val MOD_ID = "roleplay_status"
    @JvmField val LOGGER = LoggerFactory.getLogger(MOD_ID)
    lateinit var CHAT: ChatConfig
        private set
    lateinit var CONFIG: RoleplayStatusConfig
        private set
    lateinit var WAYPOINTS: WaypointConfig
        private set
    lateinit var DICE: DiceConfig
        private set
    fun initialize(configDir: Path) {
        Identities.initialize()
        CHAT = ChatConfig.register()
        DICE = DiceConfig.register()
        WAYPOINTS = WaypointConfig.register()
        CONFIG = RoleplayStatusConfig.register(configDir)
    }
}
