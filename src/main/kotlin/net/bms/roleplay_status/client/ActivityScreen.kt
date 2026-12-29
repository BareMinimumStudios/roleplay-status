package net.bms.roleplay_status.client

import net.bms.roleplay_status.RoleplayStatus
import net.bms.roleplay_status.waypoint.WaypointShare
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.EditBox
import net.minecraft.client.gui.components.Tooltip
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component

/** Snapshot the local list once per visit, never send search text to the server. */
class ActivityScreen(
    private val parent: Screen?,
    private val sharing: Boolean,
    private val recipients: MutableSet<String>? = null,
    private val applyNames: (String) -> Unit = {}
) : Screen(Component.literal(when {
    recipients != null -> "Choose players"
    sharing -> "Saved waypoints"
    else -> "Roll history"
})) {
    private data class Row(val text: String, val point: SavedWaypointCommands.Waypoint? = null)
    private val saved = if (sharing) SavedWaypointCommands.available() else null
    private var rows = if (sharing) saved.orEmpty().values.map { Row("${it.name}  |  ${it.description}", it) }
        else DiceOverlay.history().map {
            val roll = it.expression
            val reason = if (it.reason.isBlank()) "" else " - ${it.reason}"
            Row("${it.player}  ${roll.notation} = ${roll.total(it.results)}$reason  [${it.results.joinToString()}]")
        }
    private var query = ""
    private var names = ""
    private var selected: Row? = null
    private var page = 0
    private val items = mutableListOf<Button>()
    private lateinit var previous: Button
    private lateinit var next: Button
    private lateinit var nearby: Button
    private lateinit var send: Button
    private var matches = rows
    private var left = 0
    private var top = 0
    private var span = 0
    private var footer = 0

    private fun button(text: String, x: Int, y: Int, w: Int, action: () -> Unit): Button =
        addRenderableWidget(Button.builder(Component.literal(text)) { action() }.bounds(x, y, w, 20).build())

    private fun field(y: Int, hint: String, value: String, fieldWidth: Int = span, update: (String) -> Unit) {
        val input = EditBox(font, left + 1, y, fieldWidth - 2, 18, Component.literal(hint))
        input.setMaxLength(256)
        input.value = value
        input.setHint(Component.literal(hint))
        input.setResponder { update(it); refresh() }
        addRenderableWidget(input)
    }

    override fun init() {
        items.clear()
        if (recipients != null) {
            rows = minecraft?.connection?.onlinePlayers.orEmpty()
                .filter { it.profile.id != minecraft?.player?.uuid }
                .map { Row(it.profile.name) }.sortedBy { it.text.lowercase() }
        }
        span = minOf(340, width - 32)
        left = (width - span) / 2
        val fixed = if (sharing) 146 else 98
        val count = ((height - fixed - 8) / 23).coerceIn(1, 8)
        top = (height - fixed - count * 23) / 2
        footer = top + 56 + count * 23
        field(top + 27, if (recipients != null) "Search players" else if (sharing) "Search names or dimensions" else "Search rolls, players or reasons", query) {
            query = it
            page = 0
            selected = null
        }
        repeat(count) { index ->
            items += button("", left, top + 51 + index * 23, span) {
                val row = matches.getOrNull(page * items.size + index)
                if (recipients != null && row != null) {
                    if (!recipients.remove(row.text) && recipients.size < 16) recipients.add(row.text)
                    refresh()
                } else if (sharing) {
                    selected = row
                    refresh()
                }
            }
        }
        previous = button("<", left, footer, 26) { page--; selected = null; refresh() }
        next = button(">", left + span - 26, footer, 26) { page++; selected = null; refresh() }
        if (sharing) {
            field(footer + 24, "Player names", names, span - 82) { names = it }
            button("Players", left + span - 76, footer + 23, 76) {
                val chosen = sortedSetOf(String.CASE_INSENSITIVE_ORDER)
                chosen.addAll(WaypointShare.playerNames(names).orEmpty())
                minecraft?.setScreen(ActivityScreen(this, false, chosen) { names = it })
            }
            val half = (span - 4) / 2
            send = button("Share privately", left, footer + 48, half) { share(true) }
            nearby = button("Share nearby", left + half + 4, footer + 48, half) { share(false) }
        }
        button(if (recipients == null) "Back" else "Use selected players", left + 32, footer, span - 64) {
            if (recipients != null) applyNames(recipients.joinToString(" "))
            onClose()
        }
        refresh()
    }

    private fun refresh() {
        matches = rows.filter { it.text.contains(query.trim(), ignoreCase = true) }
        page = page.coerceIn(0, (matches.size - 1).coerceAtLeast(0) / items.size)
        previous.active = page > 0
        next.active = (page + 1) * items.size < matches.size
        items.forEachIndexed { i, button ->
            val row = matches.getOrNull(page * items.size + i)
            button.visible = row != null
            if (row != null) {
                val text = (if (row == selected || recipients?.contains(row.text) == true) "> " else "") + row.text
                button.active = recipients == null || recipients.size < 16 || row.text in recipients
                button.message = Component.literal(font.plainSubstrByWidth(text, span - 14))
                button.setTooltip(Tooltip.create(Component.literal(row.text)))
            }
        }
        if (sharing) {
            val config = RoleplayStatus.WAYPOINTS
            val allowed = ClientStatusRuntime.ready && config.enabled.get() && config.allowRemoteCoordinates.get()
            send.active = allowed && selected != null && WaypointShare.playerNames(names) != null
            nearby.active = allowed && selected != null && names.isBlank()
            val reason = when {
                !ClientStatusRuntime.ready -> "Waiting for the server"
                !config.enabled.get() -> "Waypoint sharing is disabled"
                !config.allowRemoteCoordinates.get() -> "Saved sharing is disabled"
                selected == null -> "Select a saved waypoint first"
                else -> null
            }
            send.setTooltip(Tooltip.create(Component.literal(reason ?: "Enter up to 16 online names separated by spaces.")))
            nearby.setTooltip(Tooltip.create(Component.literal(reason ?: "Clear player names to share within ${config.nearbyRange.get()} blocks.")))
        }
    }

    private fun share(privateShare: Boolean) {
        val point = selected?.point ?: return
        val target = if (privateShare) {
            val players = WaypointShare.playerNames(names) ?: return
            "shareat \"${players.joinToString(" ")}\""
        } else "nearbyat"
        val connection = minecraft?.connection ?: return
        if (SavedWaypointCommands.sendPoint(connection, target, point)) minecraft?.setScreen(null)
        else send.message = Component.literal("Use fewer names")
    }

    override fun renderBackground(g: GuiGraphics, mouseX: Int, mouseY: Int, delta: Float) {
        super.renderBackground(g, mouseX, mouseY, delta)
        g.fill(left - 10, top, left + span + 10, footer + if (sharing) 78 else 30, 0xF21A1A1A.toInt())
    }

    override fun render(g: GuiGraphics, mouseX: Int, mouseY: Int, delta: Float) {
        super.render(g, mouseX, mouseY, delta)
        val heading = if (recipients == null) title else title.copy().append("  ${recipients.size}/16")
        g.drawCenteredString(font, heading, width / 2, top + 10, 0xFFFFFF)
        val notice = when {
            sharing && saved == null -> "Requires Xaero's Minimap"
            recipients != null && rows.isEmpty() -> "No other players online"
            matches.isEmpty() -> if (query.isNotBlank()) "No matches" else if (sharing) "No saved waypoints" else "No rolls this session"
            else -> return
        }
        g.drawCenteredString(font, notice, width / 2, top + 58, 0xCCCCCC)
    }

    override fun onClose() { minecraft?.setScreen(parent) }
    override fun isPauseScreen() = false
}
