package net.bms.roleplay_status.client

import net.bms.roleplay_status.RoleplayStatus
import net.bms.roleplay_status.waypoint.WaypointShare
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.Button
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
    private data class Row(val text: String, val point: SavedWaypointCommands.Waypoint? = null,
                           val label: String = text, val detail: String? = null, val total: String? = null)
    private val pitch = if (recipients == null) 35 else 23
    private val saved = if (sharing) SavedWaypointCommands.available() else null
    private var rows = if (sharing) saved.orEmpty().values.map { Row("${it.name}  |  ${it.description}", it, it.name, it.description) }
        else DiceOverlay.history().map {
            val roll = it.expression
            val reason = if (it.reason.isBlank()) "" else " - ${it.reason}"
            val result = roll.total(it.results).toString()
            val details = "${roll.notation}$reason  [${it.results.joinToString()}]"
            Row("${it.player}  $details = $result", label = it.player, detail = details, total = result)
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
        addRenderableWidget(MenuButton(x, y, w, if (text.isEmpty()) pitch-4 else 20, Component.literal(text), alignLeft = text.isEmpty(),
            primary = text == "Use selected players", action = action))

    private fun field(y: Int, hint: String, value: String, fieldWidth: Int = span, update: (String) -> Unit) {
        val input = MenuStyle.field(left, y, fieldWidth, hint)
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
        span = minOf(314, width - 40)
        left = (width - span) / 2
        if (sharing && saved == null) {
            top = height/2-46
            footer = top+60
            button("Back", left, footer, span) { onClose() }
            return
        }
        val fixed = if (sharing) 146 else 98
        val count = ((height - fixed - 8) / pitch).coerceIn(1, 8).coerceAtMost(rows.size.coerceAtLeast(2))
        top = (height - fixed - count * pitch) / 2
        footer = top + 56 + count * pitch
        field(top + 27, if (recipients != null) "Search players" else if (sharing) "Search names or dimensions" else "Search rolls, players or reasons", query) {
            query = it
            page = 0
            selected = null
        }
        repeat(count) { index ->
            items += button("", left, top + 51 + index * pitch, span) {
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
        previous.visible = matches.size > items.size
        next.visible = previous.visible
        previous.active = page > 0
        next.active = (page + 1) * items.size < matches.size
        items.forEachIndexed { i, button ->
            val row = matches.getOrNull(page * items.size + i)
            button.visible = row != null
            if (row != null) {
                (button as MenuButton).chosen = row == selected || recipients?.contains(row.text) == true
                button.detail = row.detail
                button.total = row.total
                button.active = recipients == null || recipients.size < 16 || row.text in recipients
                button.message = Component.literal(row.label)
                val room = span - when {
                    row.total != null -> 60
                    button.chosen -> 28
                    else -> 14
                }
                val clipped = font.width(row.label) > room || font.width(row.detail.orEmpty()) > room
                button.setTooltip(if (clipped) Tooltip.create(Component.literal(row.text)) else null)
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
        MenuStyle.panel(g, left - 12, top, span + 24, footer-top + if (sharing && saved != null) 80 else 32)
    }

    override fun render(g: GuiGraphics, mouseX: Int, mouseY: Int, delta: Float) {
        super.render(g, mouseX, mouseY, delta)
        val heading = if (recipients == null) title else title.copy().append("  ${recipients.size}/16")
        MenuStyle.heading(g, heading, left, top+10)
        if (sharing && saved == null) {
            g.drawCenteredString(font, "Install Xaero’s Minimap to browse saved waypoints.", width/2, top+32, MenuStyle.MUTED)
            g.drawCenteredString(font, "You can still use /rpwaypoint in chat.", width/2, top+44, MenuStyle.MUTED)
            return
        }
        val pages = (matches.size + items.size - 1) / items.size
        if (pages > 1) {
            val count = "${page+1} / $pages"
            g.drawString(font, count, left+span-font.width(count), top+10, MenuStyle.MUTED, false)
        }
        val notice = when {
            recipients != null && rows.isEmpty() -> "No other players online"
            matches.isEmpty() -> if (query.isNotBlank()) "No matches" else if (sharing) "No saved waypoints" else "No rolls this session"
            else -> return
        }
        g.drawCenteredString(font, notice, width / 2, (top+51+footer)/2 - 6, 0xCCCCCC)
    }

    override fun onClose() { minecraft?.setScreen(parent) }
    override fun isPauseScreen() = false
}
