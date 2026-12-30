package net.bms.roleplay_status.client

import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.AbstractSliderButton
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import kotlin.math.roundToInt

/** Edits a local draft; only Save commits it. Escape and Cancel discard changes. */
class DicePositionScreen(private val parent: Screen) : Screen(Component.translatable("gui.roleplay_status.dice_position")) {
    private var x = ClientStatusRuntime.dicePanelX()
    private var y = ClientStatusRuntime.dicePanelY()
    private var scale = ClientStatusRuntime.dicePanelScale()
    private var draggingPanel = false
    private var offsetX = 0.0
    private var offsetY = 0.0

    private fun bounds() = DicePanelLayout.bounds(width, height, x, y, scale)

    override fun init() {
        draggingPanel = false
        val panelWidth = minOf(300, width - 16)
        val left = (width - panelWidth) / 2
        addRenderableWidget(object : AbstractSliderButton(
            left, height - 56, panelWidth, 20, Component.empty(), (scale - 50) / 100.0
        ) {
            init { updateMessage() }

            override fun updateMessage() {
                message = Component.translatable("gui.roleplay_status.dice_size", (50 + value * 100).roundToInt())
            }

            override fun renderWidget(g: GuiGraphics, mx: Int, my: Int, delta: Float) {
                val center = this.x+4+((this.width-8)*value).roundToInt()
                MenuStyle.box(g, this.x, this.y+13, this.width, 4, 0xFF454852.toInt())
                g.fill(this.x+2, this.y+14, center, this.y+16, -1)
                MenuStyle.box(g, center-4, this.y+11, 8, 8, if (isHoveredOrFocused) -1 else 0xFFD7D9DE.toInt())
                g.drawCenteredString(font, message, this.x+this.width/2, this.y, -1)
            }

            override fun applyValue() {
                scale = (50 + value * 100).roundToInt()
            }
        })

        val gap = 4
        val buttonWidth = (panelWidth - gap * 2) / 3
        val buttonTop = height - 30
        addRenderableWidget(MenuButton(left, buttonTop, buttonWidth, 20, Component.translatable("controls.reset")) {
            x = 0
            y = 0
            scale = 100
            rebuildWidgets()
        })
        addRenderableWidget(MenuButton(left+buttonWidth+gap, buttonTop, buttonWidth, 20, Component.translatable("gui.cancel")) { onClose() })
        val saveX = left + 2 * (buttonWidth + gap)
        addRenderableWidget(MenuButton(saveX, buttonTop, left+panelWidth-saveX, 20, Component.translatable("gui.roleplay_status.save"), primary = true) {
            ClientStatusRuntime.saveDicePanel(x, y, scale)
            onClose()
        })
    }

    override fun renderBackground(g: GuiGraphics, mouseX: Int, mouseY: Int, delta: Float) {
        // Keep the world and other HUD mods visible for placement; omit the normal screen blur.
    }
    override fun render(graphics: GuiGraphics, mouseX: Int, mouseY: Int, delta: Float) {
        val span = minOf(300, width-16)
        MenuStyle.panel(graphics, (width-span)/2-7, height-84, span+14, 81)
        DiceOverlay.preview(graphics, x, y, scale)
        graphics.drawCenteredString(
            font, Component.translatable("gui.roleplay_status.dice_drag"), width / 2, height - 77, 0xFFFFFF
        )
        super.render(graphics, mouseX, mouseY, delta)
    }

    override fun mouseClicked(mouseX: Double, mouseY: Double, button: Int): Boolean {
        if (super.mouseClicked(mouseX, mouseY, button)) return true
        val panel = bounds()
        if (button != 0 || !panel.contains(mouseX, mouseY)) return false

        draggingPanel = true
        offsetX = mouseX - panel.x
        offsetY = mouseY - panel.y
        return true
    }

    override fun mouseDragged(mouseX: Double, mouseY: Double, button: Int, dx: Double, dy: Double): Boolean {
        if (draggingPanel && button == 0) {
            val panel = bounds()
            x = DicePanelLayout.position(mouseX - offsetX, width, panel.width)
            y = DicePanelLayout.position(mouseY - offsetY, height, panel.height)
            return true
        }
        return super.mouseDragged(mouseX, mouseY, button, dx, dy)
    }

    override fun mouseReleased(mouseX: Double, mouseY: Double, button: Int): Boolean {
        val wasDragging = draggingPanel
        if (button == 0) draggingPanel = false
        return super.mouseReleased(mouseX, mouseY, button) || wasDragging
    }

    override fun onClose() {
        minecraft?.setScreen(parent)
    }

    override fun isPauseScreen() = false
}
