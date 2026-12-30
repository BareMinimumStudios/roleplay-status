package net.bms.roleplay_status.client

import me.fzzyhmstrs.fzzy_config.api.ConfigApiJava
import net.bms.roleplay_status.RoleplayStatus
import net.bms.roleplay_status.StatusCatalog
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component

class RoleplayStatusScreen : Screen(Component.translatable("gui.roleplay_status.title")) {
    private var left = 0
    private var top = 0
    private var panelWidth = 0
    private var panelHeight = 0
    private var columns = 1
    private var page = 0
    private val durations = listOf(0, 5, 15, 30, 60)
    private var duration = 0
    private var visible = emptyList<StatusCatalog.Definition>()
    private var snapshot = emptyList<StatusCatalog.Definition>()
    private var selected: String? = null
    private var noSleep = false
    private var colorblind = false

    private var ready = false
    private var pages = 1
    private var footer = 0

    override fun init() {
        panelWidth = minOf(338, width - 14)
        columns = if (panelWidth >= 264) 2 else 1
        val pitch = ((height - 138) / 4).coerceIn(22, 29)
        snapshot = ClientStatusRuntime.definitions()
        val rows = ((height - 138) / pitch).coerceIn(1, 4)
            .coerceAtMost(maxOf(1, (snapshot.size + columns - 1) / columns))
        val perPage = rows * columns
        pages = maxOf(1, (snapshot.size + perPage - 1) / perPage)
        page = page.coerceIn(0, pages - 1)
        visible = snapshot.drop(page * perPage).take(perPage)
        panelHeight = 128 + rows * pitch
        left = (width - panelWidth) / 2
        top = (height - panelHeight) / 2
        ready = ClientStatusRuntime.ready
        colorblind = ClientStatusRuntime.colorblindMode()
        val manager = ClientStatusRuntime.self()
        selected = manager.status
        noSleep = manager.noSleep

        val x = left+12
        val span = panelWidth-24
        val half = (span-6)/2
        val minutes = durations[duration]
        addRenderableWidget(MenuButton(x+span-92, top+9, 92, 20,
            Component.literal(if (minutes == 0) "Permanent" else "$minutes min"), clock = true,
            hint = Component.literal("Choose a duration, then select a status.")) {
            duration = (duration+1) % durations.size
            rebuildWidgets()
        })
        visible.forEachIndexed { i, definition ->
            val cellWidth = if (columns == 1) span else half
            val title = Component.literal(definition.label)
            addRenderableWidget(MenuButton(x+(i%columns)*(cellWidth+6), top+39+(i/columns)*pitch,
                cellWidth, pitch-4, title, swatch = definition.rgb,
                shape = IndicatorShapes.forStatus(definition.id, colorblind), chosen = definition.id == selected,
                hint = if (font.width(title) > cellWidth-42) title else null) {
                ClientStatusRuntime.request(definition.id, ClientStatusRuntime.self().noSleep, durations[duration])
                duration = 0
                rebuildWidgets()
            }).active = ready
        }
        footer = top+41+rows*pitch
        if (pages > 1) {
            addRenderableWidget(MenuButton(x+span-142, top+9, 21, 20, Component.literal("‹")) {
                page--; rebuildWidgets()
            }).active = page > 0
            addRenderableWidget(MenuButton(x+span-118, top+9, 21, 20, Component.literal("›")) {
                page++; rebuildWidgets()
            }).active = page+1 < pages
        }
        addRenderableWidget(MenuButton(x, footer, half, 20, Component.literal("No Sleep"), toggle = noSleep,
            hint = Component.translatable("gui.roleplay_status.no_sleep.help")) {
            ClientStatusRuntime.request(ClientStatusRuntime.self().status, !noSleep)
        }).active = ready
        addRenderableWidget(MenuButton(x+half+6, footer, half, 20, Component.literal("Colorblind mode"),
            toggle = colorblind, hint = Component.translatable("gui.roleplay_status.colorblind.help")) {
            ClientStatusRuntime.toggleColorblindMode()
            rebuildWidgets()
        })
        fun tool(index: Int, text: String, action: () -> Unit): MenuButton {
            val start = index*(span+4)/4
            val end = (index+1)*(span+4)/4-4
            return addRenderableWidget(MenuButton(x+start, footer+27, end-start, 20, Component.literal(text),
                hint = if (font.width(text) > end-start-14) Component.literal(text) else null, action = action))
        }
        tool(0, "Character") { minecraft?.connection?.sendCommand("rpname") }.active = ready
        tool(1, "Waypoints") { minecraft?.setScreen(ActivityScreen(this, true)) }
        tool(2, if (span < 310) "Rolls" else "Roll history") { minecraft?.setScreen(ActivityScreen(this, false)) }
        tool(3, "Dice HUD") { minecraft?.setScreen(DicePositionScreen(this)) }
        addRenderableWidget(MenuButton(x, footer+54, half, 21, Component.translatable("gui.roleplay_status.configure"),
            hint = Component.translatable("gui.roleplay_status.help")) {
            ConfigApiJava.openScreen(RoleplayStatus.MOD_ID)
        })
        addRenderableWidget(MenuButton(x+half+6, footer+54, half, 21, Component.translatable("gui.done"), primary = true) {
            onClose()
        })
    }

    override fun tick() {
        super.tick()
        val manager = ClientStatusRuntime.self()
        val state = manager.status
        val sleep = manager.noSleep
        if (ready != ClientStatusRuntime.ready || snapshot != ClientStatusRuntime.definitions() || selected != state || sleep != noSleep ||
            colorblind != ClientStatusRuntime.colorblindMode()
        ) {
            rebuildWidgets()
        }
    }

    override fun renderBackground(graphics: GuiGraphics, mouseX: Int, mouseY: Int, delta: Float) {
        super.renderBackground(graphics, mouseX, mouseY, delta)
        MenuStyle.panel(graphics, left, top, panelWidth, panelHeight)
        graphics.fill(left+12, top+33, left+panelWidth-12, top+34, 0xFF383A43.toInt())
    }

    override fun render(graphics: GuiGraphics, mouseX: Int, mouseY: Int, delta: Float) {
        super.render(graphics, mouseX, mouseY, delta)
        val headingWidth = panelWidth - 32 - (if (pages > 1) 142 else 92)
        val heading = if (font.width(title.copy().withStyle { it.withBold(true) }) <= headingWidth) {
            title
        } else {
            Component.translatable("gui.roleplay_status.compact_title")
        }
        MenuStyle.heading(graphics, heading, left+13, top+15)
        if (!ready) {
            graphics.drawCenteredString(font, Component.translatable("gui.roleplay_status.unavailable"),
                width/2, top+panelHeight+1, -1)
        }
    }

    override fun keyPressed(keyCode: Int, scanCode: Int, modifiers: Int): Boolean {
        if (ClientStatusRuntime.KEY.matches(keyCode, scanCode)) {
            onClose()
            return true
        }
        return super.keyPressed(keyCode, scanCode, modifiers)
    }
    override fun isPauseScreen() = false
}
