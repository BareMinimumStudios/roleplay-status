package net.bms.roleplay_status.client

import kotlin.math.min
import kotlin.math.roundToInt
import net.bms.roleplay_status.dice.DieSprite
import net.bms.roleplay_status.dice.DiceExpression
import net.bms.roleplay_status.dice.DicePayload
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics

/** Passive HUD only: results are authoritative, and chat is never delayed by this animation. */
object DiceOverlay {
    private data class Entry(val packet: DicePayload, val start: Long)
    private val pending = ArrayDeque<DicePayload>()
    private var active: Entry? = null
    private val recent = ArrayDeque<DicePayload>()
    fun history() = recent.toList()
    fun clear() { recent.clear(); clearAnimation() }
    private fun clearAnimation() { pending.clear(); active = null }
    fun accept(packet: DicePayload) {
        if (recent.size == 30) recent.removeLast()
        recent.addFirst(packet)
        if (!ClientStatusRuntime.diceAnimations()) return
        if (pending.size < 8) pending.addLast(packet)
    }
    fun render(g: GuiGraphics) {
        val mc = Minecraft.getInstance()
        if (!ClientStatusRuntime.diceAnimations() || mc.player == null) { clearAnimation(); return }
        val now=System.nanoTime()
        if (active != null && (now-active!!.start)/1e9 >= ClientStatusRuntime.diceSeconds()) active=null
        if (active == null && pending.isNotEmpty()) active=Entry(pending.removeFirst(),now)
        val entry=active ?: return
        if(mc.options.hideGui || mc.screen != null) return
        val age = if (ClientStatusRuntime.reducedMotion()) 1.2 else (now-entry.start)/1e9
        drawPanel(g, entry.packet, age, DicePanelLayout.bounds(g.guiWidth(), g.guiHeight(),
            ClientStatusRuntime.dicePanelX(), ClientStatusRuntime.dicePanelY(), ClientStatusRuntime.dicePanelScale()))
    }
    fun preview(g: GuiGraphics, x: Int, y: Int, scale: Int): DicePanelLayout.Bounds {
        val bounds=DicePanelLayout.bounds(g.guiWidth(),g.guiHeight(),x,y,scale)
        drawPanel(g, DicePayload("Preview", DiceExpression(1,20,3),listOf(17),"Stealth check"),2.0,bounds)
        return bounds
    }
    private fun drawPanel(g: GuiGraphics, packet: DicePayload, age: Double, bounds: DicePanelLayout.Bounds) {
        val mc=Minecraft.getInstance()
        g.pose().pushPose()
        try {
            g.pose().translate(bounds.x.toFloat(),bounds.y.toFloat(),0f)
            g.pose().scale(bounds.scale,bounds.scale,1f)
            val frame = ((age/1.2)*DieSprite.LAST).toInt().coerceIn(0, DieSprite.LAST)
            val expression=packet.expression
            val width=DicePanelLayout.WIDTH; val x=0; val y=0
            MenuStyle.box(g, x, y, width, 113, 0xFF454851.toInt(), true)
            MenuStyle.box(g, x+1, y+1, width-2, 111, 0xFF17181D.toInt(), true)
            val suffix = " rolled " + expression.notation
            val room = width-18-mc.font.width(suffix)
            val actor = if (mc.font.width(packet.player) <= room) packet.player
                else mc.font.plainSubstrByWidth(packet.player, (room-8).coerceAtLeast(0)) + "…"
            g.drawString(mc.font, actor+suffix, x+9, y+8, 0xFFFFFF, false)
            val percentile = expression.sides == 100
            val count = if (percentile) 2 else min(4, expression.count)
            val sides = if (percentile) 10 else expression.sides
            val finish = ClientStatusRuntime.diceFinish()
            val lift = DieSprite.lift(frame)
            repeat(count) { i ->
                val cx = width/2 + ((i-(count-1)/2.0)*49).roundToInt()
                val value = if (percentile) {
                    DieSprite.percentile(packet.results[(age.toInt()/2)%packet.results.size], i == 0)
                } else packet.results[i]
                val shadow = 15-lift
                MenuStyle.box(g, cx-shadow, 65, shadow*2, 5, 0xFF090A0D.toInt())
                for (run in DieSprite.runs(sides, value, frame, i, finish)) {
                    val left = cx-DieSprite.SIZE/2+run.x
                    val top = 47-lift-DieSprite.SIZE/2+run.y
                    g.fill(left, top, left+run.width, top+1, run.color)
                }
                val label = if (percentile && i == 0) "d%" else "d$sides"
                g.drawCenteredString(mc.font, label, cx, y+72, 0xB9BAC6)
            }
            val total=if(age<1.2) "Rolling..." else "Total: ${expression.total(packet.results)}" + if(expression.count>4 || (expression.sides==100 && expression.count>1)) " (${expression.count} dice)" else ""
            g.drawCenteredString(mc.font,total,x+width/2,y+86,0x68CDD1)
            if(packet.reason.isNotEmpty()) g.drawCenteredString(mc.font,mc.font.plainSubstrByWidth(packet.reason,width-18),x+width/2,y+100,0xBAC3CE)
        } finally { g.pose().popPose() }
    }
}
