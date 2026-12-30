package net.bms.roleplay_status.dice

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/** Convex tabletop dice. d10 is the dual of a pentagonal antiprism; d12 the dual of an icosahedron. */
object DieGeometry {
    data class V(val x: Double, val y: Double, val z: Double) {
        operator fun plus(b: V) = V(x+b.x,y+b.y,z+b.z)
        operator fun minus(b: V) = V(x-b.x,y-b.y,z-b.z)
        operator fun times(k: Double) = V(x*k,y*k,z*k)
        fun dot(b: V) = x*b.x+y*b.y+z*b.z
        fun cross(b: V) = V(y*b.z-z*b.y,z*b.x-x*b.z,x*b.y-y*b.x)
        fun unit(): V = this * (1.0 / sqrt(dot(this)))
    }
    data class Mesh(val vertices: List<V>, val faces: List<List<Int>>)
    private fun hull(raw: List<V>): Mesh {
        val scale = raw.maxOf { sqrt(it.dot(it)) }
        val v = raw.map { it * (1.0 / scale) }
        val faces = linkedSetOf<List<Int>>()
        for (a in v.indices) for(b in a+1 until v.size) for(c in b+1 until v.size) {
            val cross = (v[b]-v[a]).cross(v[c]-v[a])
            if (cross.dot(cross) < 1e-12) continue
            var n = cross.unit()
            val d = n.dot(v[a])
            val distances = v.map { n.dot(it)-d }
            if (distances.any { it > 1e-7 } && distances.any { it < -1e-7 }) continue
            val indices = v.indices.filter { abs(distances[it]) < 1e-7 }
            faces.add(indices.sorted())
        }
        return Mesh(v, faces.map { ids ->
            val center = ids.map { v[it] }.reduce(V::plus) * (1.0/ids.size)
            val n = center.unit(); val u = (v[ids[0]]-center).unit(); val w = n.cross(u)
            ids.sortedBy { atan2((v[it]-center).dot(w),(v[it]-center).dot(u)) }
        })
    }
    private fun dual(mesh: Mesh): Mesh = hull(mesh.faces.map { ids -> val a = mesh.vertices[ids[0]]; val n = (mesh.vertices[ids[1]]-a).cross(mesh.vertices[ids[2]]-a).unit(); n * (1.0/n.dot(a)) })
    private val ico: Mesh by lazy {
        val p = (1.0+sqrt(5.0))/2
        hull(listOf(-1.0,1.0).flatMap { a -> listOf(-p,p).flatMap { b -> listOf(V(0.0,a,b),V(a,b,0.0),V(b,0.0,a)) } })
    }
    private val cache = HashMap<Int,Mesh>()
    @JvmStatic fun mesh(sides: Int): Mesh = cache.getOrPut(sides) {
        when(sides) {
            2 -> hull((0..1).flatMap { side -> (0 until 20).map { i -> val a=i*PI/10; V(cos(a),sin(a),if(side==0) -.15 else .15) } })
            4 -> hull(listOf(V(1.0,1.0,1.0),V(-1.0,-1.0,1.0),V(-1.0,1.0,-1.0),V(1.0,-1.0,-1.0)))
            6 -> hull(listOf(-1.0,1.0).flatMap { x -> listOf(-1.0,1.0).flatMap { y -> listOf(-1.0,1.0).map { z -> V(x,y,z) } } })
            8 -> hull(listOf(V(1.0,0.0,0.0),V(-1.0,0.0,0.0),V(0.0,1.0,0.0),V(0.0,-1.0,0.0),V(0.0,0.0,1.0),V(0.0,0.0,-1.0)))
            10 -> dual(hull((0..1).flatMap { layer -> (0 until 5).map { i -> val a=(i*2+layer)*PI/5; V(cos(a),sin(a),if(layer==0) -.55 else .55) } }))
            12 -> dual(ico)
            20 -> ico
            else -> error("Unsupported die: $sides")
        }
    }
    data class Face(val points: List<Pair<Double, Double>>, val shade: Double, val depth: Double,
                    val index: Int, val facing: Double)

    /** Align face zero with the result, then tilt the solid so its thickness stays visible. */
    @JvmStatic fun project(sides: Int, spin: Double): List<Face> {
        val mesh = mesh(sides)
        val faces = if (sides == 2) mesh.faces.sortedByDescending { it.size } else mesh.faces
        val front = faces.first().map { mesh.vertices[it] }
        val normal = (front[1]-front[0]).cross(front[2]-front[0]).unit()
        val apex = if (sides == 10) front.maxBy { it.dot(it) } else front.first()
        val up = (apex - normal * normal.dot(apex)).unit()
        val right = up.cross(normal)
        val twist = spin * 0.37 + when (sides) {
            6 -> PI/4
            20 -> PI
            else -> 0.0
        }
        val yaw = spin + when (sides) { 4 -> -0.63; 6 -> -0.48; 8 -> -0.42; 12 -> -0.18; else -> 0.0 }
        val pitch = spin * 0.67 + when (sides) {
            2 -> 0.32
            4 -> -0.53
            6 -> 0.39
            8 -> -0.42
            10 -> -0.18
            12 -> 0.16
            else -> 0.0
        }
        val rotated = mesh.vertices.map { v ->
            val u = v.dot(right)
            val w = v.dot(up)
            val x = u*cos(twist) - w*sin(twist)
            val y = u*sin(twist) + w*cos(twist)
            val z = v.dot(normal)
            val d = z*cos(yaw) - x*sin(yaw)
            V(x*cos(yaw)+z*sin(yaw), y*cos(pitch)-d*sin(pitch), y*sin(pitch)+d*cos(pitch))
        }
        val light = V(-0.56, 0.72, 0.58).unit()
        return faces.mapIndexedNotNull { index, ids ->
            val points = ids.map { rotated[it] }
            val n = (points[1]-points[0]).cross(points[2]-points[0]).unit()
            if (n.z * 5.0 <= n.dot(points[0])) null else Face(
                points.map { val k = 4.88/(5.0-it.z); Pair(it.x*k, -it.y*k) },
                n.dot(light), points.sumOf { it.z }/points.size, index, n.z)
        }.sortedBy { it.depth }
    }
}
