package net.bms.roleplay_status.chat

object ChatPolicy {
    enum class Delivery { LOCAL, MONITOR, HIDDEN }

    @JvmStatic fun mode(selected: Int?, defaultMode: Int, enabled: Boolean, global: Boolean): Int {
        if (!enabled) return 0
        val first = if (global) 0 else 1
        return selected?.takeIf { it in first..4 } ?: defaultMode.takeIf { it in first..4 } ?: 2
    }

    @JvmStatic fun delivery(radius: Int, distanceSquared: Double, sameDimension: Boolean,
                            monitor: Boolean, crossDimension: Boolean): Delivery = when {
        radius == 0 || sameDimension && distanceSquared <= radius.toDouble() * radius -> Delivery.LOCAL
        monitor && (sameDimension || crossDimension) -> Delivery.MONITOR
        else -> Delivery.HIDDEN
    }
}
