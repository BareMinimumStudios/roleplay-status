package net.bms.roleplay_status.client

import net.bms.roleplay_status.RoleplayStatus
import net.bms.roleplay_status.chat.ProximityChat
import net.bms.roleplay_status.network.StatusPayloads
import net.minecraft.Util
import net.minecraft.client.KeyMapping
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.screens.ChatScreen
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import org.lwjgl.glfw.GLFW
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

class ChatWheel(private val held: Boolean) : Screen(Component.literal("Chat range")) {
    private val config get() = RoleplayStatus.CHAT
    private var radius = 0
    private var hovered = -1
    private var moved = false
    private val modes = if (config.global.get()) listOf(1, 2, 3, 4, 0) else listOf(1, 2, 3, 4)
    private val fade = FloatArray(5)
    private var frame = 0L
    private data class Span(val x: Int, val y: Int, val end: Int, val mode: Int, val edge: Boolean)
    private val spans = mutableListOf<Span>()

    private fun sector(x: Double, y: Double, drawing: Boolean): Int {
        val squared = x*x + y*y
        if (squared < radius*radius*0.16 || drawing && squared > radius*radius) return -1
        val index = (atan2(x, -y) / (2*PI) + 1.0) * modes.size
        val nearest = index.roundToInt()
        if (drawing && kotlin.math.abs(index-nearest) > 0.48) return -1
        return modes[nearest % modes.size]
    }

    override fun init() {
        radius = min(ClientStatusRuntime.wheelRadius(), min(width, height) / 2 - 8).coerceAtLeast(32)
        spans.clear()
        // Cache horizontal runs including a one-pixel rim. No trig per pixel during rendering.
        val size = 2 * radius + 3
        val mask = IntArray(size * size) { -1 }
        fun at(x: Int, y: Int) = (y + radius + 1) * size + x + radius + 1
        for (y in -radius..radius) for (x in -radius..radius) {
            mask[at(x,y)] = if (x*x + y*y < radius*radius*0.135) 5
                else sector(x.toDouble(), y.toDouble(), true)
        }
        for (y in -radius..radius) {
            var start = -radius
            var last = -1
            var edge = false
            for (x in -radius..radius+1) {
                val i = at(x,y)
                val id = mask[i]
                val rim = id >= 0 && (mask[i-1] != id || mask[i+1] != id || mask[i-size] != id || mask[i+size] != id)
                if (id != last || rim != edge) {
                    if (last >= 0) spans.add(Span(start, y, x, last, edge))
                    last = id
                    edge = rim
                    start = x
                }
            }
        }
    }

    override fun mouseMoved(mouseX: Double, mouseY: Double) {
        hovered = sector(mouseX-width/2, mouseY-height/2, false)
        if (hovered >= 0) moved = true
    }

    override fun render(g: GuiGraphics, mouseX: Int, mouseY: Int, delta: Float) {
        val cx = width/2
        val cy = height/2
        val now = Util.getMillis()
        val step = if (ClientStatusRuntime.reducedMotion()) 1f else ((now-frame)/110f).coerceIn(0f, 1f)
        frame = now
        for (id in modes) fade[id] = (fade[id] + if (hovered == id) step else -step).coerceIn(0f, 1f)
        for (s in spans) {
            val gray = when {
                s.mode == 5 -> if (s.edge) 120 else 12
                s.edge -> if (s.mode == current) 235 else 88 + (155*fade[s.mode]).toInt()
                else -> (if (s.mode == current) 40 else 13) + (51*fade[s.mode]).toInt()
            }
            val alpha = if (s.edge || s.mode == 5) 245 else 221
            g.fill(cx+s.x, cy+s.y, cx+s.end, cy+s.y+1, (alpha shl 24) or (gray*0x010101))
        }
        for ((i,id) in modes.withIndex()) {
            val angle = i * 2*PI / modes.size
            val x = cx + (sin(angle)*radius*0.68).roundToInt()
            val y = cy - (cos(angle)*radius*0.68).roundToInt()
            val tint = if (id == hovered || id == current) -1 else 0xFFD3D3D3.toInt()
            icons[id].forEachIndexed { row, bits ->
                for (col in 0..8) if (bits and (256 shr col) != 0)
                    g.fill(x+col-4, y+row-11, x+col-3, y+row-10, tint)
            }
            val distance = config.range(id)?.let { "${it.meters.get()}m" } ?: "Global"
            g.drawCenteredString(font, distance, x, y+3, tint)
        }
        val focus = if (hovered >= 0) hovered else current
        val range = config.range(focus)
        val title = range?.label?.get() ?: "Global"
        val scale = min(1f, radius*0.61f / font.width(title).coerceAtLeast(1))
        g.pose().pushPose()
        g.pose().translate(cx.toFloat(), cy-10f, 0f)
        g.pose().scale(scale, scale, 1f)
        g.drawCenteredString(font, title, 0, 0, -1)
        g.pose().popPose()
        g.drawCenteredString(font, range?.let { "${it.meters.get()}m" } ?: "All", cx, cy+3, 0xCCCCCC)
    }

    override fun mouseClicked(mouseX: Double, mouseY: Double, button: Int): Boolean {
        if (button != 0) return false
        val mode = sector(mouseX-width/2, mouseY-height/2, false)
        if (mode >= 0) choose(mode) else onClose()
        return true
    }

    override fun keyReleased(key: Int, scan: Int, modifiers: Int): Boolean {
        if (held && KEY.matches(key, scan)) {
            when {
                hovered >= 0 -> choose(hovered)
                !moved -> cycle()
                else -> onClose()
            }
            return true
        }
        return super.keyReleased(key, scan, modifiers)
    }

    override fun isPauseScreen() = false

    companion object {
        // Nine-pixel globe, speech bubble, and three increasing volume levels.
        private val icons = arrayOf(
            intArrayOf(124, 146, 273, 273, 511, 273, 273, 146, 124),
            intArrayOf(254, 257, 257, 341, 257, 254, 72, 80, 96),
            intArrayOf(0, 16, 48, 240, 240, 240, 48, 16, 0),
            intArrayOf(0, 16, 52, 242, 242, 242, 52, 16, 0),
            intArrayOf(4, 18, 57, 245, 245, 245, 57, 18, 4)
        )
        // Leave V and G free for Simple Voice Chat.
        @JvmField val KEY = KeyMapping("key.roleplay_status.chat", GLFW.GLFW_KEY_Y, "key.categories.roleplay_status")
        private var current = -1
        fun reset() { current = -1 }
        fun accept(packet: StatusPayloads.Channel) {
            if (packet.mode !in 0..4) return
            current = packet.mode
            val mc = Minecraft.getInstance()
            if (packet.open && mc.player != null) mc.setScreen(ChatWheel(false))
        }

        private fun choose(mode: Int) {
            val mc = Minecraft.getInstance()
            mc.setScreen(null)
            mc.connection?.sendCommand("rpchat " + ProximityChat.keys[mode])
        }

        private fun cycle() {
            choose(if (current < 4) current+1 else if (RoleplayStatus.CHAT.global.get()) 0 else 1)
        }

        fun tick(client: Minecraft) {
            while (KEY.consumeClick()) {
                if (current < 0 || client.screen != null || !RoleplayStatus.CHAT.enabled.get()) continue
                if (!KEY.isDown && !ClientStatusRuntime.clickWheel()) cycle()
                else client.setScreen(ChatWheel(!ClientStatusRuntime.clickWheel()))
            }
        }

        fun hud(g: GuiGraphics) {
            val mc = Minecraft.getInstance()
            if (current < 0 || mc.screen !is ChatScreen || !ClientStatusRuntime.chatIndicator() || !RoleplayStatus.CHAT.enabled.get()) return
            val text = ProximityChat.label(current)
            val x = g.guiWidth() - mc.font.width(text) - 8
            val y = g.guiHeight() - 29
            g.fill(x-4, y-3, g.guiWidth()-2, y+11, 0xCF101010.toInt())
            g.fill(x-5, y-3, x-3, y+11, ProximityChat.color(current) or (255 shl 24))
            g.drawString(mc.font, text, x, y, 0xFFFFFF)
        }
    }
}
