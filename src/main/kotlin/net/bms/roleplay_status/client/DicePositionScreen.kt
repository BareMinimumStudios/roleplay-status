package net.bms.roleplay_status.client

import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.AbstractSliderButton
import net.minecraft.client.gui.components.Button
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

            override fun applyValue() {
                scale = (50 + value * 100).roundToInt()
            }
        })

        val gap = 4
        val buttonWidth = (panelWidth - gap * 2) / 3
        val buttonTop = height - 30
        addRenderableWidget(Button.builder(Component.translatable("controls.reset")) {
            x = 0
            y = 0
            scale = 100
            rebuildWidgets()
        }.bounds(left, buttonTop, buttonWidth, 20).build())
        addRenderableWidget(Button.builder(Component.translatable("gui.cancel")) { onClose() }
            .bounds(left + buttonWidth + gap, buttonTop, buttonWidth, 20).build())
        val saveX = left + 2 * (buttonWidth + gap)
        addRenderableWidget(Button.builder(Component.translatable("gui.roleplay_status.save")) {
            ClientStatusRuntime.saveDicePanel(x, y, scale)
            onClose()
        }.bounds(saveX, buttonTop, left + panelWidth - saveX, 20).build())
    }

    override fun renderBackground(g: GuiGraphics, mouseX: Int, mouseY: Int, delta: Float) {
        // Keep the world and other HUD mods visible for placement; omit the normal screen blur.
    }
    override fun render(graphics: GuiGraphics, mouseX: Int, mouseY: Int, delta: Float) {
        graphics.fill(0, height - 82, width, height, 0xDD11151D.toInt())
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
