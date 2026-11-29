package com.fitnest.app

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/** An animated person performing the exercise [id]. Drawn live from the skeleton rig. */
@Composable
fun ExerciseFigure(
    id: String,
    body: Color,
    ground: Color,
    modifier: Modifier = Modifier,
    accent: Color = Pink
) {
    val move = remember(id) { Moves.get(id) }
    val bounds = remember(id) { Rig.bounds(move) }
    val transition = rememberInfiniteTransition(label = "figure")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(move.periodMs, easing = LinearEasing)),
        label = "phase"
    )

    Canvas(modifier) {
        val s = minOf(size.width / bounds.worldW, size.height / bounds.worldH)
        val ox = (size.width - bounds.worldW * s) / 2f
        val oy = (size.height - bounds.worldH * s) / 2f

        fun px(x: Float): Float = ox + (x - bounds.cx + bounds.worldW / 2f) * s
        fun py(y: Float): Float = oy + (y + bounds.worldH) * s

        fun line(pts: List<Pt>, color: Color, width: Float) {
            val path = Path()
            pts.forEachIndexed { i, q ->
                if (i == 0) path.moveTo(px(q.x), py(q.y)) else path.lineTo(px(q.x), py(q.y))
            }
            drawPath(
                path,
                color,
                style = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        val sk = Rig.at(move, phase)
        val limbW = Rig.LIMB_W * s
        val farColor = body.copy(alpha = 0.45f)

        // ground (and wall for wall sits)
        drawLine(
            color = ground,
            start = Offset(px(bounds.cx - 0.68f), py(0f)),
            end = Offset(px(bounds.cx + 0.68f), py(0f)),
            strokeWidth = 0.02f * s,
            cap = StrokeCap.Round
        )
        if (move.wall) {
            val wx = px(move.poses[0].x - 0.13f)
            drawLine(
                color = ground,
                start = Offset(wx, py(0f)),
                end = Offset(wx, py(-bounds.worldH + 0.05f)),
                strokeWidth = 0.03f * s,
                cap = StrokeCap.Round
            )
        }

        // far side limbs first, so the near side draws on top
        line(listOf(sk.shoulder, sk.elbowF, sk.handF), farColor, limbW)
        line(listOf(sk.hip, sk.kneeF, sk.ankleF, sk.toeF), farColor, limbW)

        // spine (slightly curved when arching)
        val spine = (0..6).map { i ->
            val t = i / 6f
            val u = 1f - t
            Pt(
                u * u * sk.hip.x + 2f * u * t * sk.ctrl.x + t * t * sk.shoulder.x,
                u * u * sk.hip.y + 2f * u * t * sk.ctrl.y + t * t * sk.shoulder.y
            )
        }
        line(spine, body, Rig.TORSO_W * s)
        line(listOf(sk.shoulder, sk.head), body, limbW)

        // near side limbs
        line(listOf(sk.hip, sk.kneeN, sk.ankleN, sk.toeN), body, limbW)
        line(listOf(sk.shoulder, sk.elbowN, sk.handN), body, limbW)

        // head
        drawCircle(
            color = accent,
            radius = Rig.HEAD_R * s,
            center = Offset(px(sk.head.x), py(sk.head.y))
        )
    }
}

/** A rounded tile holding an [ExerciseFigure], themed for light or dark mode. */
@Composable
fun FigureBox(id: String, modifier: Modifier = Modifier) {
    Box(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        ExerciseFigure(
            id = id,
            body = MaterialTheme.colorScheme.onSurface,
            ground = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.fillMaxSize().padding(6.dp)
        )
    }
}
