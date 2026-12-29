package net.bms.roleplay_status.state

import net.bms.roleplay_status.StatusCatalog

/** Per-connection overrides. Only the base selection goes into world data. */
class Presence {
    private var temporary: String? = null
    private var expires = 0L
    private var selectedAt = 0L

    fun select(id: String, minutes: Int, now: Long) {
        temporary = id.takeIf { minutes > 0 }
        expires = now + minutes * 60_000L
        selectedAt = now
    }

    fun resolve(base: String, now: Long, lastAction: Long, idleMinutes: Int, enabled: (String) -> Boolean): String {
        if (now >= expires || temporary?.let(enabled) == false) temporary = null
        if (idleMinutes > 0 && now - maxOf(selectedAt, lastAction) >= idleMinutes * 60_000L) return StatusCatalog.BUSY_AFK
        return temporary ?: base.takeIf(enabled) ?: StatusCatalog.OOC
    }
}
