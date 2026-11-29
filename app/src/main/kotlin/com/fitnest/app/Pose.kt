package com.fitnest.app

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/** A point in body space. x grows to the right, y grows downward, 0 is the ground. */
class Pt(val x: Float, val y: Float)

/**
 * One body pose. All angles are in degrees.
 * Limb angles: 0 = pointing straight down, 90 = pointing right, 180 = up, -90 = left.
 * Torso angle: 0 = upright, 90 = leaning right (horizontal), -90 = leaning left.
 * N = near side limb, F = far side limb.
 */
data class Pose(
    val torso: Float,
    val head: Float,
    val armN1: Float, val armN2: Float, val armF1: Float, val armF2: Float,
    val legN1: Float, val legN2: Float, val legF1: Float, val legF2: Float,
    val footN: Float = 0f,
    val footF: Float = 0f,
    val arch: Float = 0f,
    val lift: Float = 0f,
    val x: Float = 0f
)

class Skeleton(
    val head: Pt, val shoulder: Pt, val hip: Pt, val ctrl: Pt,
    val elbowN: Pt, val handN: Pt, val elbowF: Pt, val handF: Pt,
    val kneeN: Pt, val ankleN: Pt, val toeN: Pt,
    val kneeF: Pt, val ankleF: Pt, val toeF: Pt
) {
    fun joints(): List<Pt> = listOf(
        shoulder, hip, elbowN, handN, elbowF, handF,
        kneeN, ankleN, toeN, kneeF, ankleF, toeF
    )
}

class Move(
    val poses: List<Pose>,
    val periodMs: Int,
    val front: Boolean = false,
    val wall: Boolean = false
)

class Bounds(val cx: Float, val worldW: Float, val worldH: Float)

object Rig {
    const val SPINE = 0.30f
    const val HEAD_DIST = 0.115f
    const val HEAD_R = 0.07f
    const val UARM = 0.17f
    const val FARM = 0.16f
    const val THIGH = 0.22f
    const val SHIN = 0.22f
    const val FOOT = 0.075f
    const val LIMB_R = 0.02f
    const val LIMB_W = 0.045f
    const val TORSO_W = 0.065f

    private fun rad(d: Float): Float = d * (PI.toFloat() / 180f)

    private fun down(from: Pt, a: Float, len: Float): Pt =
        Pt(from.x + len * sin(rad(a)), from.y + len * cos(rad(a)))

    private fun up(from: Pt, a: Float, len: Float): Pt =
        Pt(from.x + len * sin(rad(a)), from.y - len * cos(rad(a)))

    private fun shift(p: Pt, dy: Float): Pt = Pt(p.x, p.y + dy)

    fun build(p: Pose, front: Boolean): Skeleton {
        val hip = Pt(p.x, 0f)
        val sh = up(hip, p.torso, SPINE)
        val hd = up(sh, p.torso + p.head, HEAD_DIST)

        val eN = down(sh, p.armN1, UARM)
        val hN = down(eN, p.armN2, FARM)
        val eF = down(sh, p.armF1, UARM)
        val hF = down(eF, p.armF2, FARM)

        val kN = down(hip, p.legN1, THIGH)
        val aN = down(kN, p.legN2, SHIN)
        val tN = Pt(aN.x + FOOT * cos(rad(p.footN)), aN.y + FOOT * sin(rad(p.footN)))
        val kF = down(hip, p.legF1, THIGH)
        val aF = down(kF, p.legF2, SHIN)
        val sgn = if (front) -1f else 1f
        val tF = Pt(aF.x + sgn * FOOT * cos(rad(p.footF)), aF.y + FOOT * sin(rad(p.footF)))

        // spine control point (for arching the back)
        val mx = (hip.x + sh.x) / 2f
        val my = (hip.y + sh.y) / 2f
        var nx = sh.y - hip.y
        var ny = hip.x - sh.x
        val len = max(0.0001f, sqrt(nx * nx + ny * ny))
        nx /= len
        ny /= len
        if (ny > 0f) {
            nx = -nx
            ny = -ny
        }
        val ctrl = Pt(mx + nx * p.arch, my + ny * p.arch)

        // put the lowest part of the body on the ground (y = 0), then apply lift
        var low = hd.y + HEAD_R
        for (q in listOf(hip, sh, eN, hN, eF, hF, kN, aN, tN, kF, aF, tF)) {
            low = max(low, q.y + LIMB_R)
        }
        val dy = -low - p.lift

        return Skeleton(
            shift(hd, dy), shift(sh, dy), shift(hip, dy), shift(ctrl, dy),
            shift(eN, dy), shift(hN, dy), shift(eF, dy), shift(hF, dy),
            shift(kN, dy), shift(aN, dy), shift(tN, dy),
            shift(kF, dy), shift(aF, dy), shift(tF, dy)
        )
    }

    private fun mix(a: Float, b: Float, k: Float): Float = a + (b - a) * k

    fun lerp(a: Pose, b: Pose, k: Float): Pose = Pose(
        mix(a.torso, b.torso, k), mix(a.head, b.head, k),
        mix(a.armN1, b.armN1, k), mix(a.armN2, b.armN2, k),
        mix(a.armF1, b.armF1, k), mix(a.armF2, b.armF2, k),
        mix(a.legN1, b.legN1, k), mix(a.legN2, b.legN2, k),
        mix(a.legF1, b.legF1, k), mix(a.legF2, b.legF2, k),
        mix(a.footN, b.footN, k), mix(a.footF, b.footF, k),
        mix(a.arch, b.arch, k), mix(a.lift, b.lift, k), mix(a.x, b.x, k)
    )

    /** phase 0..1 walks through every pose in the list and returns to the first. */
    fun at(m: Move, phase: Float): Skeleton {
        val n = m.poses.size
        val ph = phase - floor(phase)
        val pos = ph * n
        val i = min(floor(pos).toInt(), n - 1)
        val f = pos - i
        val k = f * f * (3f - 2f * f)
        return build(lerp(m.poses[i], m.poses[(i + 1) % n], k), m.front)
    }

    fun bounds(m: Move): Bounds {
        var minX = 1000f
        var maxX = -1000f
        var minY = 1000f
        for (s in 0 until 48) {
            val sk = at(m, s / 48f)
            for (q in sk.joints()) {
                minX = min(minX, q.x - LIMB_R)
                maxX = max(maxX, q.x + LIMB_R)
                minY = min(minY, q.y - LIMB_R)
            }
            minX = min(minX, sk.head.x - HEAD_R)
            maxX = max(maxX, sk.head.x + HEAD_R)
            minY = min(minY, sk.head.y - HEAD_R)
        }
        return Bounds(
            cx = (minX + maxX) / 2f,
            worldW = max(1.4f, (maxX - minX) + 0.12f),
            worldH = max(1.0f, -minY + 0.08f)
        )
    }
}

private fun P(
    t: Float, h: Float,
    a1: Float, a2: Float, a3: Float, a4: Float,
    l1: Float, l2: Float, l3: Float, l4: Float,
    fn: Float = 0f, ff: Float = 0f, arch: Float = 0f, lift: Float = 0f, x: Float = 0f
): Pose = Pose(t, h, a1, a2, a3, a4, l1, l2, l3, l4, fn, ff, arch, lift, x)

object Moves {

    private val map: Map<String, Move> = mapOf(
        "jj" to Move(
            listOf(
                P(0f, 0f, 10f, 5f, -10f, -5f, 4f, 4f, -4f, -4f),
                P(0f, 0f, 135f, 148f, -135f, -148f, 18f, 18f, -18f, -18f, lift = 0.05f)
            ), 1000, front = true
        ),
        "hk" to Move(
            listOf(
                P(4f, 0f, -35f, 15f, 45f, 135f, 85f, 5f, 0f, 0f, fn = 40f, lift = 0.02f),
                P(4f, 0f, 45f, 135f, -35f, 15f, 0f, 0f, 85f, 5f, ff = 40f, lift = 0.02f)
            ), 700
        ),
        "bp" to Move(
            listOf(
                P(0f, 0f, 160f, 170f, 150f, 165f, 0f, 0f, 0f, 0f, lift = 0.12f),
                P(70f, -15f, 5f, 0f, 0f, -5f, 80f, -20f, 80f, -20f),
                P(69f, -10f, 0f, 0f, 0f, 0f, -69f, -69f, -69f, -69f, fn = 75f, ff = 75f),
                P(70f, -15f, 5f, 0f, 0f, -5f, 80f, -20f, 80f, -20f)
            ), 2600
        ),
        "mc" to Move(
            listOf(
                P(69f, -10f, 0f, 0f, 0f, 0f, 50f, -85f, -69f, -69f, fn = 75f, ff = 75f),
                P(69f, -10f, 0f, 0f, 0f, 0f, -69f, -69f, 50f, -85f, fn = 75f, ff = 75f)
            ), 800
        ),
        "sk" to Move(
            listOf(
                P(-12f, 8f, -70f, -120f, 50f, 30f, 20f, 50f, -25f, 15f, lift = 0.02f, x = -0.2f),
                P(12f, -8f, -50f, -30f, 70f, 120f, 25f, -15f, -20f, -50f, lift = 0.02f, x = 0.2f)
            ), 1400, front = true
        ),
        "sb" to Move(
            listOf(
                P(5f, 0f, 20f, 170f, 35f, 160f, 28f, 8f, -22f, -10f),
                P(12f, 0f, 88f, 92f, 35f, 160f, 28f, 8f, -22f, -10f),
                P(5f, 0f, 20f, 170f, 35f, 160f, 28f, 8f, -22f, -10f),
                P(15f, 0f, 20f, 170f, 88f, 92f, 28f, 8f, -22f, -10f)
            ), 2400
        ),
        "sq" to Move(
            listOf(
                P(0f, 0f, 85f, 88f, 85f, 88f, 0f, 0f, 0f, 0f),
                P(35f, -10f, 88f, 90f, 88f, 90f, 78f, -22f, 78f, -22f)
            ), 2000
        ),
        "lg" to Move(
            listOf(
                P(0f, 0f, -25f, 40f, -25f, 40f, 0f, 0f, 0f, 0f),
                P(0f, 0f, -25f, 40f, -25f, 40f, 80f, 0f, -25f, -100f, ff = 80f)
            ), 2200
        ),
        "gb" to Move(
            listOf(
                P(-90f, 20f, 90f, 90f, 90f, 90f, 135f, 45f, 135f, 45f),
                P(-127f, 15f, 90f, 90f, 90f, 90f, 100f, 0f, 100f, 0f)
            ), 2000
        ),
        "ws" to Move(
            listOf(
                P(0f, 0f, 30f, 80f, 30f, 80f, 90f, 0f, 90f, 0f),
                P(1f, -4f, 20f, 75f, 20f, 75f, 90f, 0f, 90f, 0f)
            ), 2400, wall = true
        ),
        "cr" to Move(
            listOf(
                P(0f, 0f, -25f, 40f, -25f, 40f, 0f, 0f, 0f, 0f),
                P(0f, -5f, -25f, 40f, -25f, 40f, 0f, 0f, 0f, 0f, fn = 42f, ff = 42f)
            ), 1400
        ),
        "pu" to Move(
            listOf(
                P(69f, -10f, 0f, 0f, 0f, 0f, -69f, -69f, -69f, -69f, fn = 75f, ff = 75f),
                P(86f, -10f, -64f, 73f, -64f, 73f, -86f, -86f, -86f, -86f, fn = 75f, ff = 75f)
            ), 1800
        ),
        "kp" to Move(
            listOf(
                P(50.6f, -10f, 0f, 0f, 0f, 0f, -50.6f, -100f, -50.6f, -100f, fn = 160f, ff = 160f),
                P(76.7f, -10f, -64f, 73f, -64f, 73f, -76.7f, -100f, -76.7f, -100f, fn = 160f, ff = 160f)
            ), 1800
        ),
        "dp" to Move(
            listOf(
                P(69f, -10f, 0f, 0f, 0f, 0f, -69f, -69f, -69f, -69f, fn = 75f, ff = 75f),
                P(86f, -10f, -64f, 73f, -64f, 73f, -86f, -86f, -86f, -86f, fn = 75f, ff = 75f)
            ), 2000
        ),
        "bc" to Move(
            listOf(
                P(88f, 0f, 35f, 20f, 0f, 0f, 45f, -30f, 15f, -60f, fn = 60f, ff = 75f),
                P(88f, 0f, 0f, 0f, 35f, 20f, 15f, -60f, 45f, -30f, fn = 75f, ff = 60f)
            ), 1600
        ),
        "pl" to Move(
            listOf(
                P(82f, -5f, 0f, 90f, 0f, 90f, -82f, -82f, -82f, -82f, fn = 75f, ff = 75f),
                P(80f, -8f, 0f, 90f, 0f, 90f, -80f, -80f, -80f, -80f, fn = 75f, ff = 75f)
            ), 2400
        ),
        "cu" to Move(
            listOf(
                P(-90f, 20f, -125f, -165f, -120f, -170f, 125f, 55f, 125f, 55f),
                P(-40f, 5f, -75f, -115f, -70f, -120f, 125f, 55f, 125f, 55f)
            ), 1600
        ),
        "bi" to Move(
            listOf(
                P(-60f, 5f, -110f, -160f, -105f, -165f, 150f, 60f, 100f, 95f),
                P(-60f, 5f, -110f, -160f, -105f, -165f, 100f, 95f, 150f, 60f)
            ), 1400
        ),
        "lr" to Move(
            listOf(
                P(-90f, 20f, 90f, 90f, 90f, 90f, 95f, 95f, 95f, 95f),
                P(-90f, 20f, 90f, 90f, 90f, 90f, 170f, 170f, 170f, 170f)
            ), 2000
        ),
        "rt" to Move(
            listOf(
                P(-35f, 10f, 30f, 45f, 10f, 30f, 120f, 100f, 120f, 100f),
                P(-35f, 10f, 100f, 120f, 95f, 115f, 120f, 100f, 120f, 100f)
            ), 1500
        ),
        "su" to Move(
            listOf(
                P(90f, 0f, 90f, 90f, 90f, 90f, -90f, -90f, -90f, -90f, fn = 180f, ff = 180f),
                P(75f, -10f, 105f, 105f, 105f, 105f, -105f, -105f, -105f, -105f, fn = 175f, ff = 175f)
            ), 2200
        ),
        "cc" to Move(
            listOf(
                P(68.5f, -35f, 0f, 0f, 0f, 0f, 0f, -90f, 0f, -90f, fn = 170f, ff = 170f, arch = -0.06f),
                P(68.5f, 45f, 0f, 0f, 0f, 0f, 0f, -90f, 0f, -90f, fn = 170f, ff = 170f, arch = 0.10f)
            ), 3000
        ),
        "cp" to Move(
            listOf(
                P(0f, 0f, 165f, 170f, 165f, 170f, 0f, -90f, 0f, -90f, fn = 170f, ff = 170f),
                P(100f, 10f, 65f, 75f, 65f, 75f, 33f, -90f, 33f, -90f, fn = 170f, ff = 170f)
            ), 3200
        ),
        "co" to Move(
            listOf(
                P(88f, -5f, -120f, 60f, -120f, 60f, -90f, -90f, -90f, -90f, fn = 180f, ff = 180f),
                P(40f, -25f, -40f, 50f, -40f, 50f, -90f, -90f, -90f, -90f, fn = 180f, ff = 180f, arch = 0.06f)
            ), 3000
        )
    )

    fun get(id: String): Move = map[id] ?: map.getValue("jj")

    fun ids(): Set<String> = map.keys
}
