package net.bms.roleplay_status.dice

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/** Low-resolution opaque sprites. Lighting is fixed in world space as the die turns. */
object DieSprite {
    const val SIZE = 48
    const val LAST = 28
    private const val INK = 0x0B0A14
    private const val CREAM = 0xFFEDBE
    private const val CENTER = SIZE/2
    private val digits = intArrayOf(0x7B6F, 0x2C97, 0x73E7, 0x73CF, 0x5BC9, 0x79CF, 0x79EF, 0x7249, 0x7BEF, 0x7BCF)

    // Five-bit rows for the larger engraved numerals.
    private val large = arrayOf(
        intArrayOf(14,17,17,17,17,17,14), intArrayOf(4,12,4,4,4,4,14),
        intArrayOf(14,17,1,2,4,8,31), intArrayOf(30,1,1,14,1,1,30),
        intArrayOf(2,6,10,18,31,2,2), intArrayOf(31,16,16,30,1,1,30),
        intArrayOf(6,8,16,30,17,17,14), intArrayOf(31,1,2,4,8,8,8),
        intArrayOf(14,17,17,14,17,17,14), intArrayOf(14,17,17,15,1,2,12)
    )

    /** Tens use a separate range so a regular d10 can still show 10. */
    @JvmStatic fun percentile(value: Int, tens: Boolean) =
        if (tens) 100 + (value%100)/10 else value%10

    @JvmStatic fun inscription(sides: Int, result: Int, index: Int): String = when {
        result >= 100 -> "${(result-100+index)%10}0"
        result == 0 -> (index%10).toString()
        else -> ((result-1+index)%sides+1).toString()
    }

    enum class Finish(val rgb: Int) {
        CLASSIC(0), RUBY(0xC32346), SAPPHIRE(0x285DD2), EMERALD(0x119970),
        AMETHYST(0x8947D1), AMBER(0xD58B24), TURQUOISE(0x128AA2), COPPER(0xD75325)
    }

    fun finish(sides: Int, chosen: Finish): Finish = if (chosen != Finish.CLASSIC) chosen else when (sides) {
        2 -> Finish.AMBER
        4 -> Finish.EMERALD
        6 -> Finish.SAPPHIRE
        8 -> Finish.COPPER
        10 -> Finish.TURQUOISE
        12 -> Finish.AMETHYST
        else -> Finish.RUBY
    }

    private fun mix(a: Int, b: Int, t: Double): Int {
        val weight = (t*256).roundToInt().coerceIn(0,256)
        val rb = ((a and 0xFF00FF)*(256-weight) + (b and 0xFF00FF)*weight) ushr 8
        val g = ((a and 0xFF00)*(256-weight) + (b and 0xFF00)*weight) ushr 8
        return (rb and 0xFF00FF) or (g and 0xFF00)
    }

    private fun tone(base: Int, amount: Double) = if (amount < 1) mix(INK, base, amount)
        else mix(base, 0xFFF2DB, amount-1)

    data class Run(val x: Int, val y: Int, val width: Int, val color: Int)
    private data class Key(val sides: Int, val result: Int, val frame: Int, val variant: Int, val finish: Finish)
    private val cache = object : LinkedHashMap<Key, List<Run>>(64, .75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Key, List<Run>>) = size > 160
    }

    fun runs(sides: Int, result: Int, frame: Int, variant: Int, chosen: Finish): List<Run> {
        val key = Key(sides, result, frame, if (frame == LAST) 0 else variant, finish(sides,chosen))
        return cache.getOrPut(key) {
            val pixels = raster(sides, result, frame, variant, chosen)
            buildList {
                for (y in 0 until SIZE) {
                    var x = 0
                    while (x < SIZE) {
                        val start = x
                        val c = pixels[y*SIZE+x++]
                        while (x < SIZE && pixels[y*SIZE+x] == c) x++
                        if (c != 0) add(Run(start, y, x-start, c or -0x1000000))
                    }
                }
            }
        }
    }

    fun lift(frame: Int): Int {
        val t = frame.toDouble()/LAST
        return (abs(sin(t*PI*3))*7*(1-t)).roundToInt()
    }

    @JvmStatic fun raster(sides: Int, result: Int, frame: Int, variant: Int, chosen: Finish): IntArray {
        val remaining = 1.0-frame.toDouble()/LAST
        val spin = remaining*remaining*(8.6+variant*0.82)*(if (variant%2 == 0) 1 else -1) +
            0.16*sin(remaining*PI*6)*sin(remaining*PI*3)
        val base = finish(sides,chosen).rgb
        val faces = DieGeometry.project(sides, spin)
        val owner = IntArray(SIZE*SIZE) { -1 }
        val pixels = IntArray(SIZE*SIZE)
        val scale = if (sides == 2) 18.0 else 21.0
        for ((id, face) in faces.withIndex()) {
            val points = face.points
            for (y in 1 until SIZE-1) {
                val scan = (y+.5-CENTER)/scale
                var left = 2.0
                var right = -2.0
                var a = points.last()
                for (b in points) {
                    if ((a.second <= scan) != (b.second <= scan)) {
                        val x = a.first+(scan-a.second)*(b.first-a.first)/(b.second-a.second)
                        left = min(left,x)
                        right = max(right,x)
                    }
                    a = b
                }
                if (left >= right) continue
                val start = ceil(CENTER+left*scale-.5).toInt()
                val end = ceil(CENTER+right*scale-.5).toInt()
                owner.fill(id, y*SIZE+start, y*SIZE+end)
            }
        }
        for (i in SIZE until owner.size-SIZE) {
            val id = owner[i]
            if (id < 0) {
                if (owner[i-1]>=0 || owner[i+1]>=0 || owner[i-SIZE]>=0 || owner[i+SIZE]>=0) pixels[i] = INK
                continue
            }
            val face = faces[id]
            val x = i%SIZE
            val y = i/SIZE
            val shine = (SIZE-x-y)/12.0
            var amount = .63 + face.shade*.58 + floor(shine)*.055
            val upper = owner[i-SIZE] != id || owner[i-1] != id
            val lower = owner[i+SIZE] != id || owner[i+1] != id
            if (lower) amount *= .48
            else if (upper) amount += .36
            if (sides == 2 && face.points.size == 20) {
                val r = sqrt((x-23.5)*(x-23.5)+(y-24.5)*(y-24.5)*1.09)
                if (r in 13.0..14.0) amount *= .48
                if (r in 14.0..15.0) amount += .4
            }
            pixels[i] = tone(base, amount)
        }
        for ((id, face) in faces.withIndex()) {
            if (face.facing < .32 || sides == 2 && face.index > 1) continue
            val label = inscription(sides, result, face.index)
            engrave(pixels, owner, face, id, scale, label, sides, frame)
        }
        return pixels
    }

    private fun engrave(pixels: IntArray, owner: IntArray, face: DieGeometry.Face, id: Int,
                        scale: Double, label: String, sides: Int, frame: Int) {
        val p = face.points
        val centerX = CENTER + p.sumOf { it.first }*scale/p.size
        val centerY = CENTER + p.sumOf { it.second }*scale/p.size
        val front = face.index == 0 && frame >= LAST-8
        val wide = front && (sides != 10 && sides != 20 || label.length == 1)
        val size = when {
            !wide -> 1.0
            sides == 2 || sides == 6 -> 2.0
            sides == 4 -> 1.5
            else -> 1.0
        }
        val glyph = if (wide) 5 else 3
        val height = if (wide) 7 else 5
        val glyphWidth = label.length*(glyph+1)-1
        val x0 = centerX.roundToInt()
        val y0 = centerY.roundToInt()
        val gold = if (face.index == 0) 0xFFF8DD else mix(0xAD7951, CREAM, face.facing)
        val dx = p[1].first-p[0].first
        val dy = p[1].second-p[0].second
        val angle = if (face.index != 0) atan2(dy,dx) else {
            val axis = if (sides == 10) p.maxBy { abs(it.second) } else p.first()
            val theta = atan2(axis.first*scale+CENTER-centerX,centerY-CENTER-axis.second*scale)
            theta - when (sides) { 6 -> -PI/4; 20 -> PI; else -> 0.0 }
        }
        // Snap lettering to the pixel grid. Oblique three-pixel strokes alias into blobs.
        val orientation = if (front) 0.0 else (angle/(PI/2)).roundToInt()*(PI/2)
        val cos = cos(orientation)
        val sin = sin(orientation)
        if (!front) {
            val halfW = glyphWidth/2
            val a = if (abs(cos) > .5) halfW else 2
            val b = if (abs(cos) > .5) 2 else halfW
            if (x0-a < 0 || x0+a >= SIZE || y0-b < 0 || y0+b >= SIZE) return
            for (y in y0-b..y0+b) for (x in x0-a..x0+a) {
                if (owner[y*SIZE+x] != id) return
            }
        }
        for (y in max(1,y0-11)..min(SIZE-2,y0+11)) for (x in max(1,x0-11)..min(SIZE-2,x0+11)) {
            val i = y*SIZE+x
            if (owner[i] != id) continue
            val u = floor(((x-x0)*cos+(y-y0)*sin)/size + glyphWidth*.5).toInt()
            val v = floor(((y-y0)*cos-(x-x0)*sin)/size+height*.5).toInt()
            val column = u%(glyph+1)
            if (u !in 0 until glyphWidth || v !in 0 until height || column == glyph) continue
            val digit = label[u/(glyph+1)]-'0'
            val row = if (wide) large[digit][v] else digits[digit] shr ((4-v)*3)
            if (row and (1 shl (glyph-1-column)) == 0) continue
            if (owner[i+SIZE] == id) pixels[i+SIZE] = INK
            pixels[i] = gold
        }
    }
}
