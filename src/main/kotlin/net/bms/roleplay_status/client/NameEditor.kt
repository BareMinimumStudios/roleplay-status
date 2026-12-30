package net.bms.roleplay_status.client

import net.bms.roleplay_status.RoleplayStatus
import net.bms.roleplay_status.identity.NameAccess
import net.bms.roleplay_status.identity.NameFormat
import net.bms.roleplay_status.identity.Gradient
import net.bms.roleplay_status.network.StatusPayloads
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.EditBox
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import java.util.UUID

class NameEditor(packet: StatusPayloads.Name) : Screen(Component.literal("Character")) {
    private val rights = packet.access
    private val gradients = rights and NameAccess.COLOR != 0 && rights and NameAccess.GRADIENT != 0
    private var raw = packet.raw
    private var prefix = packet.prefix
    private var suffix = packet.suffix
    private var stops = ""
    private var preview: Component? = null
    private var w = 0
    private val config get() = RoleplayStatus.CHAT.characters

    override fun init() {
        w = minOf(width - 40, 314)
        val x = (width - w) / 2
        val y = height / 2 + 7
        val half = (w-6)/2
        fun field(offset: Int, top: Int, size: Int, label: String, value: String, limit: Int): EditBox {
            val box = MenuStyle.field(x+offset, y+top, size, label)
            box.setMaxLength(limit)
            box.value = value
            box.moveCursorToStart(false)
            return addRenderableWidget(box)
        }
        val name = field(0, -68, w, "Character name", raw, 1024)
        val before = field(0, -34, half, "Prefix", prefix, 512)
        val after = field(half+6, -34, half, "Suffix", suffix, 512)
        before.setEditable(config.prefixes.get())
        after.setEditable(config.suffixes.get())
        val gradient = field(0, 0, w-70, "Hex colors", stops, 80)
        gradient.setHint(Component.literal("#DC143C, #FA8072, #DC1475"))
        val apply = addRenderableWidget(MenuButton(x+w-64, y-1, 64, 20, Component.literal("Apply")) {
            Gradient.apply(raw, stops)?.let {
                name.value = it
                name.moveCursorToStart(false)
                stops = ""
                gradient.value = ""
            }
        })
        gradient.visible = gradients
        apply.visible = gradients
        val save = addRenderableWidget(MenuButton(x+half+6, y+64, half, 21, Component.literal("Save"), primary = true) {
            submit(StatusPayloads.EditName(if (stops.isBlank()) raw else Gradient.apply(raw, stops) ?: return@MenuButton, prefix, suffix))
            onClose()
        })
        addRenderableWidget(MenuButton(x+w-78, y-104, 78, 18, Component.literal("Reset name")) {
            submit(StatusPayloads.EditName(""))
            onClose()
        })
        addRenderableWidget(MenuButton(x, y+64, half, 21, Component.literal("Cancel")) { onClose() })
        fun refresh() {
            val generated = Gradient.apply(raw, stops)
            apply.active = generated != null
            fun valid(value: String) = value.isEmpty() || NameFormat.parse(value)?.string?.let {
                it.codePointCount(0, it.length) <= config.titleLength.get()
            } == true
            val allowed = NameFormat.filter(raw, rights, NameAccess.COLOR) == raw &&
                NameFormat.filter(prefix, rights, NameAccess.PREFIX) == prefix &&
                NameFormat.filter(suffix, rights, NameAccess.SUFFIX) == suffix
            preview = if (allowed && valid(prefix) && valid(suffix) && (generated != null || stops.isBlank()))
                NameFormat.full(generated ?: raw, prefix, suffix) else null
            save.active = preview != null
        }
        name.setResponder { raw = it; refresh() }
        before.setResponder { prefix = it; refresh() }
        after.setResponder { suffix = it; refresh() }
        gradient.setResponder { stops = it; refresh() }
        refresh()
        setInitialFocus(name)
    }

    override fun renderBackground(g: GuiGraphics, mouseX: Int, mouseY: Int, delta: Float) {
        super.renderBackground(g, mouseX, mouseY, delta)
        MenuStyle.panel(g, (width-w)/2-12, height/2-106, w+24, 210)
        MenuStyle.box(g, (width-w)/2, height/2+33, w, 30, 0xFF0E0F13.toInt())
    }

    override fun render(g: GuiGraphics, mouseX: Int, mouseY: Int, delta: Float) {
        super.render(g, mouseX, mouseY, delta)
        val y = height / 2 + 7
        val x = (width-w)/2
        MenuStyle.heading(g, title, x, y-99)
        g.drawString(font, "Character name", x, y-80, MenuStyle.MUTED, false)
        g.drawString(font, if (config.prefixes.get()) "Prefix (optional)" else "Prefix disabled", x, y-46, MenuStyle.MUTED, false)
        g.drawString(font, if (config.suffixes.get()) "Suffix (optional)" else "Suffix disabled", x+(w+6)/2, y-46, MenuStyle.MUTED, false)
        if (gradients) {
            g.drawString(font, "Gradient (2–8 hex colors, comma separated)", x, y-12, MenuStyle.MUTED, false)
        } else {
            val hint = if (rights and NameAccess.COLOR != 0) "Single name color" else "Plain name color"
            g.drawString(font, hint + if (rights and NameAccess.FORMAT != 0) "  ·  Styles allowed" else "  ·  No styles",
                x, y, MenuStyle.MUTED, false)
        }
        val text = preview ?: Component.literal(if (raw.isEmpty()) "Enter a name" else "Check text and allowed styles")
        val scale = minOf(1f, (w-12).toFloat()/font.width(text).coerceAtLeast(1))
        g.pose().pushPose()
        g.pose().translate(width/2f, y+37f, 0f)
        g.pose().scale(scale, scale, 1f)
        g.drawCenteredString(font, text, 0, 0, -1)
        g.pose().popPose()
    }

    companion object {
        lateinit var submit: (StatusPayloads.EditName) -> Unit
        val names = mutableMapOf<UUID, Component>()
        fun accept(packet: StatusPayloads.Name) {
            val name = if (packet.raw.matches(Regex("Stranger #[0-9A-F]{6}"))) Component.literal(packet.raw) else NameFormat.full(packet.raw, packet.prefix, packet.suffix)
            if (name != null) names[packet.id] = name else names.remove(packet.id)
            if (packet.open) Minecraft.getInstance().setScreen(NameEditor(packet))
        }
    }
}
