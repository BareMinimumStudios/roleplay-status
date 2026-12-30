package net.bms.roleplay_status.client

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.EditBox
import net.minecraft.client.gui.components.Tooltip
import net.minecraft.network.chat.Component

/** Pixel-stepped corners stay aligned at every Minecraft GUI scale. */
object MenuStyle {
    const val MUTED = 0xADB1BC
    fun box(g: GuiGraphics, x: Int, y: Int, w: Int, h: Int, color: Int, big: Boolean = false) {
        val inset = if (big) 4 else 2
        g.fill(x+inset, y, x+w-inset, y+1, color)
        g.fill(x+inset, y+h-1, x+w-inset, y+h, color)
        if (big) {
            g.fill(x+2, y+1, x+w-2, y+2, color)
            g.fill(x+2, y+h-2, x+w-2, y+h-1, color)
        }
        val d = if (big) 2 else 1
        g.fill(x+1, y+d, x+w-1, y+inset, color)
        g.fill(x+1, y+h-inset, x+w-1, y+h-d, color)
        g.fill(x, y+inset, x+w, y+h-inset, color)
    }

    fun panel(g: GuiGraphics, x: Int, y: Int, w: Int, h: Int) {
        box(g, x, y+2, w, h, 0x60000000, true)
        box(g, x, y, w, h, 0xFF484B53.toInt(), true)
        box(g, x+1, y+1, w-2, h-2, 0xFF17181D.toInt(), true)
    }

    fun heading(g: GuiGraphics, text: Component, x: Int, y: Int) {
        val font = Minecraft.getInstance().font
        g.drawString(font, text.copy().withStyle { it.withBold(true) }, x, y, -1, false)
    }

    fun field(x: Int, y: Int, w: Int, label: String): EditBox {
        val font = Minecraft.getInstance().font
        return object : EditBox(font, x+6, y+5, w-12, 9, Component.literal(label)) {
            init { setBordered(false) }
            override fun renderWidget(g: GuiGraphics, mx: Int, my: Int, delta: Float) {
                MenuStyle.box(g, this.x-6, this.y-5, w, 18, if (isFocused) 0xFFBEC1CA.toInt() else 0xFF41434C.toInt())
                MenuStyle.box(g, this.x-5, this.y-4, w-2, 16, 0xFF0F1014.toInt())
                super.renderWidget(g, mx, my, delta)
            }
            override fun isMouseOver(mx: Double, my: Double) =
                visible && active && mx >= this.x-6 && mx < this.x+w-6 && my >= this.y-5 && my < this.y+13
        }
    }
}

class MenuButton(
    x: Int, y: Int, w: Int, h: Int, label: Component, val primary: Boolean = false,
    val alignLeft: Boolean = false, val swatch: Int? = null, val shape: Int = 0,
    var chosen: Boolean = false, val toggle: Boolean? = null, val clock: Boolean = false,
    hint: Component? = null, action: () -> Unit
) : Button(x, y, w, h, label, { action() }, DEFAULT_NARRATION) {
    var detail: String? = null
    var total: String? = null

    override fun createNarrationMessage() = super.createNarrationMessage().apply {
        if (toggle != null) append(" ").append(Component.translatable(if (toggle) "options.on" else "options.off"))
        if (chosen) append(", selected")
        detail?.let { append(", $it") }
        total?.let { append(", total $it") }
    }

    init { hint?.let { setTooltip(Tooltip.create(it)) } }

    override fun renderWidget(g: GuiGraphics, mx: Int, my: Int, delta: Float) {
        val font = Minecraft.getInstance().font
        val hot = active && isHoveredOrFocused
        val accent = swatch ?: 0xDDDFE6
        val edge = when {
            hot -> 0xFFFFFF
            chosen -> accent
            primary && active -> 0xE7E9EE
            else -> 0x383A43
        }
        val bg = when {
            !active -> 0x202126
            primary -> if (hot) 0xFFFFFF else 0xE7E9EE
            chosen -> 0x202127 + ((accent shr 3) and 0x1F1F1F)
            hot -> 0x393B45
            else -> 0x27292F
        }
        MenuStyle.box(g, x, y, width, height, edge or -0x1000000)
        MenuStyle.box(g, x+1, y+1, width-2, height-2, bg or -0x1000000)
        val color = when { !active -> 0x878995; primary -> 0x15161B; else -> 0xF1F2F5 }
        val cy = y+height/2
        val inset = if (swatch != null || clock) 22 else 8
        if (swatch != null) IndicatorRenderer.draw(g, x+7, cy-4, swatch or -0x1000000, shape)
        if (clock) {
            MenuStyle.box(g,x+7,cy-5,10,10,-1)
            MenuStyle.box(g,x+8,cy-4,8,8,bg or -0x1000000)
            g.fill(x+11,cy-3,x+12,cy+1,-1)
            g.fill(x+11,cy,x+14,cy+1,-1)
        }
        if (toggle != null) {
            val sx = x+width-26
            MenuStyle.box(g, sx, cy-5, 19, 10, if (toggle) -0x151515 else 0xFF53555D.toInt())
            MenuStyle.box(g, sx+if (toggle) 11 else 2, cy-3, 6, 6, if (toggle) 0xFF17181D.toInt() else -1)
        }
        val end = when { total != null -> 52; toggle != null -> 30; chosen -> 20; else -> 6 }
        val available = (width-inset-end).coerceAtLeast(4)
        val full = message.string
        val text = if (font.width(full) <= available) full else font.plainSubstrByWidth(full, (available-8).coerceAtLeast(0)) + "…"
        val tx = if (alignLeft || swatch != null || toggle != null || clock) x+inset else x+(width-font.width(text))/2
        g.drawString(font, text, tx, cy - if (detail == null) 4 else 10, color, false)
        detail?.let {
            val second = if (font.width(it) <= available) it else font.plainSubstrByWidth(it, available-8) + "…"
            g.drawString(font, second, tx, cy+2, MenuStyle.MUTED, false)
        }
        total?.let {
            MenuStyle.box(g, x+width-46, cy-9, 39, 18, 0xFF181C21.toInt())
            g.drawString(font, it, x+width-26-font.width(it)/2, cy-4, 0x81E1DD, false)
        }
        if (chosen) g.drawString(font, "✓", x+width-15, cy-4, accent, false)
    }
}
