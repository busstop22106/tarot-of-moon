package com.tarot.of.moon.core.designsystem.card

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import com.tarot.of.moon.core.domain.TarotCard
import com.tarot.of.moon.core.domain.TarotSuit
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** 카드 앞면 일러스트. 이미지 에셋 없이 Canvas로 그리는 오리지널 그림이다.
 *  전통 타로(라이더·웨이트 계열)의 상징 — 태양·달·탑·잔·검·동전 같은
 *  모티프를 참고해 밤하늘 팔레트로 다시 그렸고, 사이트의 그림·문구를
 *  그대로 가져오지는 않는다. 카드 뜻·키워드는 TarotCards.kt 그대로 둔다. */

data class ScenePalette(
    val top: Color,
    val bottom: Color,
    val accent: Color,
    val soft: Color
)

private val Gold = Color(0xFFE3B959)
private val Moonlight = Color(0xFFF9E9C9)
private val GoldDeep = Color(0xFF8A6A45)

private val Night = ScenePalette(Color(0xFF1B2547), Color(0xFF0C1226), Gold, Moonlight)
private val Dawn = ScenePalette(Color(0xFF4A2C4A), Color(0xFF1B2547), Color(0xFFF2C879), Moonlight)
private val Ember = ScenePalette(Color(0xFF5A2320), Color(0xFF241226), Color(0xFFF0A35E), Color(0xFFF9D9B0))
private val Sea = ScenePalette(Color(0xFF173A52), Color(0xFF0C1E33), Color(0xFF8FD0E8), Color(0xFFDCEFF8))
private val Meadow = ScenePalette(Color(0xFF2C4A33), Color(0xFF12241A), Color(0xFFD9C08A), Color(0xFFEFE6C8))
private val Storm = ScenePalette(Color(0xFF2E2A4A), Color(0xFF12101F), Color(0xFFB9A8E8), Color(0xFFE4DCF8))
private val GoldField = ScenePalette(Color(0xFF6B4A1F), Color(0xFF2A1E0E), Color(0xFFF9E9C9), Moonlight)
private val Frost = ScenePalette(Color(0xFF3A4A6B), Color(0xFF141E33), Color(0xFFDCE8FF), Color(0xFFF2F6FF))

/** 0..1 사이 결정적 해시. 별·빗방울 배치에 쓴다. */
private fun hash01(i: Int): Float {
    val v = sin(i * 12.9898f) * 43758.5453f
    return v - kotlin.math.floor(v)
}

private fun starPoints(center: Offset, outerR: Float, innerR: Float, points: Int, rotationDeg: Float = -90f): List<Offset> {
    val list = ArrayList<Offset>(points * 2)
    repeat(points * 2) { i ->
        val r = if (i % 2 == 0) outerR else innerR
        val a = (rotationDeg + i * 180f / points) * PI.toFloat() / 180f
        list += Offset(center.x + cos(a) * r, center.y + sin(a) * r)
    }
    return list
}

private fun starPath(center: Offset, outerR: Float, innerR: Float, points: Int): Path {
    val pts = starPoints(center, outerR, innerR, points)
    return Path().apply {
        moveTo(pts[0].x, pts[0].y)
        pts.drop(1).forEach { lineTo(it.x, it.y) }
        close()
    }
}

/** 네 갈래 반짝임 별. */
private fun DrawScope.drawSparkle(center: Offset, r: Float, color: Color) {
    drawPath(starPath(center, r, r * 0.26f, 4), color)
}

/** 다섯 갈래 별(펜타클의 별). */
private fun DrawScope.drawFiveStar(center: Offset, r: Float, color: Color) {
    drawPath(starPath(center, r, r * 0.42f, 5), color)
}

private fun DrawScope.drawSunDisc(center: Offset, r: Float, color: Color, rayColor: Color) {
    repeat(12) { i ->
        val a = i * 30f * PI.toFloat() / 180f
        val long = i % 2 == 0
        val r1 = r * 1.12f
        val r2 = r * (if (long) 1.62f else 1.34f)
        drawLine(
            rayColor,
            Offset(center.x + cos(a) * r1, center.y + sin(a) * r1),
            Offset(center.x + cos(a) * r2, center.y + sin(a) * r2),
            strokeWidth = r * 0.09f
        )
    }
    drawCircle(color, r, center)
    drawCircle(color.copy(alpha = 0.35f), r * 1.06f, center, style = Stroke(width = r * 0.06f))
}

/** 초승달. 어두운 쪽은 아예 그리지 않는다. */
private fun DrawScope.drawCrescent(center: Offset, r: Float, shadowDx: Float, color: Color) {
    val disc = Path().apply {
        addOval(Rect(center.x - r, center.y - r, center.x + r, center.y + r))
    }
    val shadow = Path().apply {
        addOval(Rect(center.x + shadowDx - r, center.y - r, center.x + shadowDx + r, center.y + r))
    }
    drawPath(Path.combine(PathOperation.Difference, disc, shadow), color)
}

private fun DrawScope.drawWheel(center: Offset, r: Float, color: Color) {
    drawCircle(color, r, center, style = Stroke(width = r * 0.10f))
    drawCircle(color, r * 0.62f, center, style = Stroke(width = r * 0.07f))
    repeat(8) { i ->
        val a = i * 45f * PI.toFloat() / 180f
        drawLine(
            color,
            Offset(center.x + cos(a) * r * 0.62f, center.y + sin(a) * r * 0.62f),
            Offset(center.x + cos(a) * r, center.y + sin(a) * r),
            strokeWidth = r * 0.07f
        )
    }
    drawCircle(color, r * 0.16f, center)
    repeat(4) { i ->
        val a = (45f + i * 90f) * PI.toFloat() / 180f
        drawSparkle(
            Offset(center.x + cos(a) * r * 1.22f, center.y + sin(a) * r * 1.22f),
            r * 0.14f,
            color.copy(alpha = 0.8f)
        )
    }
}

private fun DrawScope.drawScales(center: Offset, w: Float, h: Float, color: Color) {
    val top = center.y - h / 2f
    drawLine(color, Offset(center.x, top), Offset(center.x, center.y + h * 0.32f), strokeWidth = w * 0.05f)
    drawLine(color, Offset(center.x - w / 2f, top + h * 0.12f), Offset(center.x + w / 2f, top + h * 0.12f), strokeWidth = w * 0.05f)
    drawSparkle(Offset(center.x, top - h * 0.06f), w * 0.07f, color)
    listOf(-1f, 1f).forEach { side ->
        val px = center.x + side * w / 2f
        val py = top + h * 0.12f
        drawLine(color, Offset(px, py), Offset(px - w * 0.13f, py + h * 0.30f), strokeWidth = w * 0.03f)
        drawLine(color, Offset(px, py), Offset(px + w * 0.13f, py + h * 0.30f), strokeWidth = w * 0.03f)
        drawArc(
            color,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(px - w * 0.14f, py + h * 0.26f),
            size = Size(w * 0.28f, h * 0.16f),
            style = Stroke(width = w * 0.04f)
        )
    }
    drawLine(color, Offset(center.x - w * 0.16f, center.y + h * 0.42f), Offset(center.x + w * 0.16f, center.y + h * 0.42f), strokeWidth = w * 0.05f)
}

/** 성배. [tiltDeg]로 기울이면 물을 붓는 모습이 된다. */
private fun DrawScope.drawChalice(center: Offset, w: Float, h: Float, color: Color, tiltDeg: Float = 0f) {
    rotate(tiltDeg, center) {
        val bowlTop = center.y - h / 2f
        val bowl = Path().apply {
            moveTo(center.x - w / 2f, bowlTop)
            quadraticTo(center.x - w * 0.42f, bowlTop + h * 0.52f, center.x, bowlTop + h * 0.42f)
            quadraticTo(center.x + w * 0.42f, bowlTop + h * 0.52f, center.x + w / 2f, bowlTop)
            close()
        }
        drawPath(bowl, color)
        drawLine(color, Offset(center.x, bowlTop + h * 0.42f), Offset(center.x, center.y + h * 0.34f), strokeWidth = w * 0.10f)
        drawLine(color, Offset(center.x - w * 0.26f, center.y + h * 0.42f), Offset(center.x + w * 0.26f, center.y + h * 0.42f), strokeWidth = w * 0.10f)
        drawArc(
            color.copy(alpha = 0.55f),
            startAngle = 200f,
            sweepAngle = 80f,
            useCenter = false,
            topLeft = Offset(center.x - w * 0.30f, bowlTop + h * 0.06f),
            size = Size(w * 0.60f, h * 0.30f),
            style = Stroke(width = w * 0.05f)
        )
    }
}

/** 검. 세로 기준, [angleDeg]만큼 회전한다. */
private fun DrawScope.drawBlade(center: Offset, len: Float, angleDeg: Float, color: Color) {
    rotate(angleDeg, center) {
        val tip = Offset(center.x, center.y - len / 2f)
        val base = Offset(center.x, center.y + len * 0.22f)
        val blade = Path().apply {
            moveTo(tip.x, tip.y)
            lineTo(center.x + len * 0.055f, base.y)
            lineTo(center.x - len * 0.055f, base.y)
            close()
        }
        drawPath(blade, color)
        drawLine(color, Offset(center.x - len * 0.14f, base.y), Offset(center.x + len * 0.14f, base.y), strokeWidth = len * 0.035f)
        drawLine(color, Offset(center.x, base.y), Offset(center.x, center.y + len * 0.42f), strokeWidth = len * 0.045f)
        drawCircle(color, len * 0.045f, Offset(center.x, center.y + len * 0.46f))
    }
}

/** 지팡이. 끝에서 싹이 난다. */
private fun DrawScope.drawStaff(center: Offset, len: Float, angleDeg: Float, color: Color, sprout: Boolean = true) {
    rotate(angleDeg, center) {
        drawLine(
            color,
            Offset(center.x, center.y + len / 2f),
            Offset(center.x, center.y - len / 2f),
            strokeWidth = len * 0.05f
        )
        if (sprout) {
            val tip = Offset(center.x, center.y - len / 2f)
            drawCircle(color, len * 0.05f, tip)
            val leaf = Path().apply {
                moveTo(tip.x, tip.y)
                quadraticTo(tip.x - len * 0.12f, tip.y - len * 0.06f, tip.x - len * 0.14f, tip.y - len * 0.16f)
                quadraticTo(tip.x - len * 0.02f, tip.y - len * 0.12f, tip.x, tip.y)
                close()
            }
            drawPath(leaf, color)
            val leaf2 = Path().apply {
                moveTo(tip.x, tip.y)
                quadraticTo(tip.x + len * 0.12f, tip.y - len * 0.06f, tip.x + len * 0.14f, tip.y - len * 0.16f)
                quadraticTo(tip.x + len * 0.02f, tip.y - len * 0.12f, tip.x, tip.y)
                close()
            }
            drawPath(leaf2, color)
        }
    }
}

/** 별이 새겨진 동전(펜타클). */
private fun DrawScope.drawCoin(center: Offset, r: Float, color: Color) {
    drawCircle(color, r, center)
    drawCircle(color.copy(alpha = 0.45f), r * 0.78f, center, style = Stroke(width = r * 0.07f))
    drawFiveStar(center, r * 0.52f, color.copy(alpha = 0.9f))
}

/** 세 갈래 왕관. */
private fun DrawScope.drawCrown(center: Offset, w: Float, h: Float, color: Color) {
    val top = center.y - h / 2f
    val crown = Path().apply {
        moveTo(center.x - w / 2f, center.y + h / 2f)
        lineTo(center.x - w / 2f, top + h * 0.35f)
        lineTo(center.x - w * 0.22f, top + h * 0.55f)
        lineTo(center.x, top)
        lineTo(center.x + w * 0.22f, top + h * 0.55f)
        lineTo(center.x + w / 2f, top + h * 0.35f)
        lineTo(center.x + w / 2f, center.y + h / 2f)
        close()
    }
    drawPath(crown, color)
    drawCircle(color, w * 0.07f, Offset(center.x, top - h * 0.06f))
    drawCircle(Moonlight, w * 0.05f, Offset(center.x, center.y + h * 0.18f))
}

/** 하트. */
private fun DrawScope.drawHeartShape(center: Offset, w: Float, h: Float, color: Color) {
    val top = center.y - h * 0.28f
    val heart = Path().apply {
        moveTo(center.x, center.y + h / 2f)
        cubicTo(
            center.x - w * 0.72f, center.y - h * 0.05f,
            center.x - w * 0.42f, top - h * 0.22f,
            center.x, top + h * 0.08f
        )
        cubicTo(
            center.x + w * 0.42f, top - h * 0.22f,
            center.x + w * 0.72f, center.y - h * 0.05f,
            center.x, center.y + h / 2f
        )
        close()
    }
    drawPath(heart, color)
}

/** 열쇠. */
private fun DrawScope.drawKeyShape(center: Offset, len: Float, angleDeg: Float, color: Color) {
    rotate(angleDeg, center) {
        drawCircle(color, len * 0.14f, Offset(center.x, center.y - len * 0.30f), style = Stroke(width = len * 0.06f))
        drawLine(color, Offset(center.x, center.y - len * 0.16f), Offset(center.x, center.y + len * 0.44f), strokeWidth = len * 0.06f)
        drawLine(color, Offset(center.x, center.y + len * 0.24f), Offset(center.x + len * 0.14f, center.y + len * 0.24f), strokeWidth = len * 0.06f)
        drawLine(color, Offset(center.x, center.y + len * 0.40f), Offset(center.x + len * 0.14f, center.y + len * 0.40f), strokeWidth = len * 0.06f)
    }
}

/** 등불. */
private fun DrawScope.drawLantern(center: Offset, r: Float, color: Color) {
    drawCircle(color.copy(alpha = 0.22f), r * 1.7f, center)
    drawArc(
        color,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(center.x - r * 0.62f, center.y - r * 0.62f),
        size = Size(r * 1.24f, r * 1.24f),
        style = Stroke(width = r * 0.12f)
    )
    drawLine(color, Offset(center.x - r * 0.62f, center.y), Offset(center.x - r * 0.62f, center.y + r * 0.7f), strokeWidth = r * 0.10f)
    drawLine(color, Offset(center.x + r * 0.62f, center.y), Offset(center.x + r * 0.62f, center.y + r * 0.7f), strokeWidth = r * 0.10f)
    drawLine(color, Offset(center.x - r * 0.62f, center.y + r * 0.7f), Offset(center.x + r * 0.62f, center.y + r * 0.7f), strokeWidth = r * 0.10f)
    drawCircle(Moonlight, r * 0.30f, center + Offset(0f, r * 0.18f))
}

/** 날개 한 쌍. */
private fun DrawScope.drawWings(center: Offset, w: Float, h: Float, color: Color) {
    listOf(-1f, 1f).forEach { side ->
        val wing = Path().apply {
            moveTo(center.x, center.y + h * 0.3f)
            quadraticTo(center.x + side * w * 0.35f, center.y - h * 0.55f, center.x + side * w * 0.5f, center.y - h * 0.28f)
            quadraticTo(center.x + side * w * 0.30f, center.y - h * 0.05f, center.x + side * w * 0.42f, center.y + h * 0.28f)
            quadraticTo(center.x + side * w * 0.18f, center.y + h * 0.32f, center.x, center.y + h * 0.3f)
            close()
        }
        drawPath(wing, color)
    }
}

/** 나팔. */
private fun DrawScope.drawTrumpet(center: Offset, len: Float, angleDeg: Float, color: Color) {
    rotate(angleDeg, center) {
        val bell = Path().apply {
            moveTo(center.x - len * 0.42f, center.y)
            lineTo(center.x + len * 0.28f, center.y - len * 0.20f)
            lineTo(center.x + len * 0.28f, center.y + len * 0.20f)
            close()
        }
        drawPath(bell, color)
        drawLine(color, Offset(center.x - len * 0.42f, center.y), Offset(center.x - len * 0.5f, center.y), strokeWidth = len * 0.07f)
        drawArc(
            color,
            startAngle = -90f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(center.x + len * 0.28f - len * 0.10f, center.y - len * 0.20f),
            size = Size(len * 0.20f, len * 0.40f),
            style = Stroke(width = len * 0.05f)
        )
    }
}

/** 월계 화환. */
private fun DrawScope.drawWreath(center: Offset, r: Float, color: Color) {
    repeat(18) { i ->
        val a = i * 20f * PI.toFloat() / 180f
        val p = Offset(center.x + cos(a) * r, center.y + sin(a) * r)
        drawCircle(color, r * 0.075f, p)
        if (i % 2 == 0) {
            drawCircle(color.copy(alpha = 0.6f), r * 0.045f, p + Offset(r * 0.10f, -r * 0.06f))
        }
    }
    drawCircle(color.copy(alpha = 0.35f), r, center, style = Stroke(width = r * 0.05f))
}

/** 물결 두 줄. */
private fun DrawScope.drawWaves(centerY: Float, left: Float, right: Float, amp: Float, color: Color) {
    listOf(0f, amp * 1.8f).forEachIndexed { row, dy ->
        val path = Path().apply {
            moveTo(left, centerY + dy)
            var x = left
            var up = true
            while (x < right) {
                val nx = (x + (right - left) / 6f).coerceAtMost(right)
                quadraticTo(
                    x + (nx - x) / 2f, centerY + dy + if (up) -amp else amp,
                    nx, centerY + dy
                )
                up = !up
                x = nx
            }
        }
        drawPath(path, color.copy(alpha = 0.7f - row * 0.2f), style = Stroke(width = amp * 0.28f))
    }
}

/** 산. */
private fun DrawScope.drawMountain(center: Offset, w: Float, h: Float, color: Color, snow: Boolean = true) {
    val peak = Offset(center.x, center.y - h / 2f)
    val mountain = Path().apply {
        moveTo(center.x - w / 2f, center.y + h / 2f)
        lineTo(peak.x, peak.y)
        lineTo(center.x + w / 2f, center.y + h / 2f)
        close()
    }
    drawPath(mountain, color)
    if (snow) {
        val cap = Path().apply {
            moveTo(peak.x - w * 0.16f, peak.y + h * 0.30f)
            lineTo(peak.x, peak.y)
            lineTo(peak.x + w * 0.16f, peak.y + h * 0.30f)
            lineTo(peak.x + w * 0.07f, peak.y + h * 0.22f)
            lineTo(peak.x, peak.y + h * 0.32f)
            lineTo(peak.x - w * 0.07f, peak.y + h * 0.22f)
            close()
        }
        drawPath(cap, Moonlight.copy(alpha = 0.9f))
    }
}

/** 구름. */
private fun DrawScope.drawCloud(center: Offset, w: Float, h: Float, color: Color) {
    drawCircle(color, h * 0.42f, center + Offset(-w * 0.24f, h * 0.08f))
    drawCircle(color, h * 0.55f, center + Offset(0f, -h * 0.08f))
    drawCircle(color, h * 0.40f, center + Offset(w * 0.26f, h * 0.10f))
    drawRoundRect(
        color,
        topLeft = Offset(center.x - w / 2f, center.y - h * 0.05f),
        size = Size(w, h * 0.42f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(h * 0.2f, h * 0.2f)
    )
}

/** 꽃. 여섯 잎 + 중심. */
private fun DrawScope.drawFlower(center: Offset, r: Float, petalColor: Color, centerColor: Color) {
    repeat(6) { i ->
        val a = i * 60f * PI.toFloat() / 180f
        drawCircle(petalColor, r * 0.42f, Offset(center.x + cos(a) * r * 0.52f, center.y + sin(a) * r * 0.52f))
    }
    drawCircle(centerColor, r * 0.38f, center)
}

/** 멀리 나는 새(갈매기형 실루엣). */
private fun DrawScope.drawBird(center: Offset, size: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x - size, center.y)
        quadraticTo(center.x - size * 0.5f, center.y - size * 0.7f, center.x, center.y)
        quadraticTo(center.x + size * 0.5f, center.y - size * 0.7f, center.x + size, center.y)
    }
    drawPath(path, color, style = Stroke(width = size * 0.16f))
}

/** 나무. */
private fun DrawScope.drawTree(center: Offset, w: Float, h: Float, trunkColor: Color, leafColor: Color) {
    drawLine(
        trunkColor,
        Offset(center.x, center.y + h / 2f),
        Offset(center.x, center.y - h * 0.1f),
        strokeWidth = w * 0.14f
    )
    drawCircle(leafColor, w * 0.42f, Offset(center.x, center.y - h * 0.22f))
    drawCircle(leafColor, w * 0.32f, Offset(center.x - w * 0.24f, center.y - h * 0.02f))
    drawCircle(leafColor, w * 0.32f, Offset(center.x + w * 0.24f, center.y - h * 0.02f))
}

/** 아치 문. */
private fun DrawScope.drawArch(center: Offset, w: Float, h: Float, color: Color) {
    val rect = Rect(center.x - w / 2f, center.y - h / 2f, center.x + w / 2f, center.y + h / 2f)
    drawArc(
        color,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(rect.left, rect.top),
        size = Size(w, w),
        style = Stroke(width = w * 0.06f)
    )
    drawLine(color, Offset(rect.left, rect.top + w / 2f), Offset(rect.left, rect.bottom), strokeWidth = w * 0.06f)
    drawLine(color, Offset(rect.right, rect.top + w / 2f), Offset(rect.right, rect.bottom), strokeWidth = w * 0.06f)
    drawSparkle(Offset(center.x, rect.top + w * 0.08f), w * 0.09f, color)
}

/** 사슬. */
private fun DrawScope.drawChain(center: Offset, len: Float, angleDeg: Float, color: Color) {
    rotate(angleDeg, center) {
        var y = center.y - len / 2f
        var i = 0
        while (y < center.y + len / 2f) {
            drawCircle(color, len * 0.07f, Offset(center.x, y), style = Stroke(width = len * 0.035f))
            y += len * 0.12f
            i++
        }
    }
}

/** 무한대 기호. 두 원의 테두리. */
private fun DrawScope.drawInfinitySymbol(center: Offset, w: Float, h: Float, color: Color) {
    drawCircle(color, h * 0.36f, Offset(center.x - w * 0.22f, center.y), style = Stroke(width = w * 0.05f))
    drawCircle(color, h * 0.36f, Offset(center.x + w * 0.22f, center.y), style = Stroke(width = w * 0.05f))
}

/** 기둥. */
private fun DrawScope.drawPillar(x: Float, top: Float, bottom: Float, w: Float, color: Color) {
    drawRoundRect(
        color,
        topLeft = Offset(x - w / 2f, top),
        size = Size(w, bottom - top),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.2f, w * 0.2f)
    )
    drawLine(color, Offset(x - w * 0.7f, top + w * 0.3f), Offset(x + w * 0.7f, top + w * 0.3f), strokeWidth = w * 0.22f)
    drawLine(color, Offset(x - w * 0.7f, bottom - w * 0.3f), Offset(x + w * 0.7f, bottom - w * 0.3f), strokeWidth = w * 0.22f)
}

/** 거꾸로 매달린 사람. 밧줄·머리·몸·꼰 다리. */
private fun DrawScope.drawHangedFigure(center: Offset, size: Float, color: Color) {
    drawLine(color, Offset(center.x, center.y - size), Offset(center.x, center.y - size * 0.55f), strokeWidth = size * 0.05f)
    drawCircle(color, size * 0.14f, Offset(center.x, center.y - size * 0.38f))
    drawLine(color, Offset(center.x, center.y - size * 0.24f), Offset(center.x, center.y + size * 0.22f), strokeWidth = size * 0.06f)
    drawLine(color, Offset(center.x, center.y - size * 0.05f), Offset(center.x - size * 0.34f, center.y + size * 0.28f), strokeWidth = size * 0.05f)
    drawLine(color, Offset(center.x, center.y - size * 0.05f), Offset(center.x + size * 0.34f, center.y + size * 0.28f), strokeWidth = size * 0.05f)
    drawLine(color, Offset(center.x, center.y + size * 0.22f), Offset(center.x - size * 0.22f, center.y + size * 0.62f), strokeWidth = size * 0.05f)
    drawLine(color, Offset(center.x, center.y + size * 0.22f), Offset(center.x + size * 0.22f, center.y + size * 0.62f), strokeWidth = size * 0.05f)
}

/** 뿔 한 쌍. */
private fun DrawScope.drawHorns(center: Offset, r: Float, color: Color) {
    listOf(-1f, 1f).forEach { side ->
        val horn = Path().apply {
            moveTo(center.x + side * r * 0.35f, center.y - r * 0.1f)
            quadraticTo(center.x + side * r * 0.95f, center.y - r * 0.55f, center.x + side * r * 0.8f, center.y - r * 1.05f)
            quadraticTo(center.x + side * r * 0.55f, center.y - r * 0.55f, center.x + side * r * 0.18f, center.y - r * 0.28f)
            close()
        }
        drawPath(horn, color)
    }
}

/** 불꽃. */
private fun DrawScope.drawFlame(center: Offset, w: Float, h: Float, color: Color) {
    val flame = Path().apply {
        moveTo(center.x, center.y - h / 2f)
        cubicTo(center.x + w * 0.5f, center.y - h * 0.05f, center.x + w * 0.32f, center.y + h * 0.38f, center.x, center.y + h / 2f)
        cubicTo(center.x - w * 0.32f, center.y + h * 0.38f, center.x - w * 0.5f, center.y - h * 0.05f, center.x, center.y - h / 2f)
        close()
    }
    drawPath(flame, color)
    drawCircle(Moonlight.copy(alpha = 0.85f), w * 0.13f, center + Offset(0f, h * 0.18f))
}

/** 빗방울 몇 줄. */
private fun DrawScope.drawRainDrops(left: Float, right: Float, top: Float, bottom: Float, color: Color) {
    repeat(7) { i ->
        val x = left + hash01(i + 3) * (right - left)
        val y = top + hash01(i + 11) * (bottom - top)
        drawLine(color, Offset(x, y), Offset(x - 3f, y + 9f), strokeWidth = 2.5f)
    }
}

/** 수평선. */
private fun DrawScope.drawHorizon(y: Float, left: Float, right: Float, color: Color) {
    drawLine(color, Offset(left, y), Offset(right, y), strokeWidth = 2.5f)
}

/** 별자리 점 몇 개. */
private fun DrawScope.drawStarField(left: Float, top: Float, right: Float, bottom: Float, count: Int, color: Color) {
    repeat(count) { i ->
        val x = left + hash01(i * 2 + 1) * (right - left)
        val y = top + hash01(i * 2 + 7) * (bottom - top)
        drawCircle(color.copy(alpha = 0.35f + hash01(i + 5) * 0.4f), 1.4f + hash01(i + 9) * 1.6f, Offset(x, y))
    }
}

/** 메이저 아르카나 22장의 장면. [s]는 장면 영역의 기준 길이(짧은 변)다. */
private fun DrawScope.drawMajorScene(id: String, center: Offset, s: Float, accent: Color) {
    val cx = center.x
    when (id) {
        "major-0" -> { // 바보 — 태양, 절벽, 새, 지팡이
            drawSunDisc(Offset(cx + s * 0.26f, center.y - s * 0.30f), s * 0.10f, accent, accent.copy(alpha = 0.7f))
            drawMountain(Offset(cx - s * 0.18f, center.y + s * 0.22f), s * 0.52f, s * 0.44f, accent.copy(alpha = 0.55f))
            drawBird(Offset(cx + s * 0.05f, center.y - s * 0.08f), s * 0.07f, Moonlight)
            drawStaff(Offset(cx + s * 0.28f, center.y + s * 0.18f), s * 0.42f, 14f, accent)
            drawSparkle(Offset(cx - s * 0.30f, center.y - s * 0.24f), s * 0.05f, Moonlight)
        }
        "major-1" -> { // 마법사 — 무한대, 든 지팡이, 네 원소 상징
            drawInfinitySymbol(Offset(cx, center.y - s * 0.28f), s * 0.30f, s * 0.10f, accent)
            drawStaff(Offset(cx + s * 0.05f, center.y + s * 0.05f), s * 0.52f, -18f, accent)
            drawChalice(Offset(cx - s * 0.32f, center.y + s * 0.30f), s * 0.13f, s * 0.16f, accent.copy(alpha = 0.85f))
            drawBlade(Offset(cx + s * 0.32f, center.y + s * 0.30f), s * 0.20f, 0f, accent.copy(alpha = 0.85f))
            drawCoin(Offset(cx - s * 0.32f, center.y + s * 0.02f), s * 0.06f, accent.copy(alpha = 0.85f))
            drawFlame(Offset(cx + s * 0.32f, center.y + s * 0.02f), s * 0.09f, s * 0.13f, accent.copy(alpha = 0.85f))
            drawHorizon(center.y + s * 0.40f, cx - s * 0.38f, cx + s * 0.38f, accent.copy(alpha = 0.5f))
        }
        "major-2" -> { // 여사제 — 초승달, 두 기둥, 베일
            drawCrescent(Offset(cx, center.y - s * 0.26f), s * 0.13f, s * 0.13f, Moonlight)
            drawPillar(cx - s * 0.30f, center.y - s * 0.08f, center.y + s * 0.38f, s * 0.07f, accent.copy(alpha = 0.8f))
            drawPillar(cx + s * 0.30f, center.y - s * 0.08f, center.y + s * 0.38f, s * 0.07f, accent.copy(alpha = 0.8f))
            val veil = Path().apply {
                moveTo(cx - s * 0.20f, center.y - s * 0.02f)
                quadraticTo(cx, center.y + s * 0.16f, cx + s * 0.20f, center.y - s * 0.02f)
            }
            drawPath(veil, accent.copy(alpha = 0.55f), style = Stroke(width = s * 0.02f))
            repeat(5) { i ->
                drawCircle(accent, s * 0.025f, Offset(cx - s * 0.12f + i * s * 0.06f, center.y + s * 0.20f))
            }
            drawStarField(cx - s * 0.4f, center.y - s * 0.42f, cx + s * 0.4f, center.y - s * 0.05f, 8, Moonlight)
        }
        "major-3" -> { // 여황제 — 왕관, 하트, 꽃, 밀 이삭
            drawCrown(Offset(cx, center.y - s * 0.28f), s * 0.30f, s * 0.16f, accent)
            drawHeartShape(Offset(cx, center.y + s * 0.02f), s * 0.34f, s * 0.30f, accent.copy(alpha = 0.9f))
            drawFlower(Offset(cx - s * 0.30f, center.y + s * 0.30f), s * 0.08f, accent.copy(alpha = 0.8f), Moonlight)
            drawFlower(Offset(cx + s * 0.30f, center.y + s * 0.30f), s * 0.08f, accent.copy(alpha = 0.8f), Moonlight)
            drawWaves(center.y + s * 0.40f, cx - s * 0.38f, cx + s * 0.38f, s * 0.03f, accent.copy(alpha = 0.5f))
        }
        "major-4" -> { // 황제 — 왕관, 옥좌 아치, 숫양 뿔
            drawCrown(Offset(cx, center.y - s * 0.24f), s * 0.34f, s * 0.18f, accent)
            drawArch(Offset(cx, center.y + s * 0.12f), s * 0.44f, s * 0.50f, accent.copy(alpha = 0.7f))
            drawHorns(Offset(cx, center.y + s * 0.10f), s * 0.13f, accent.copy(alpha = 0.85f))
            drawSparkle(Offset(cx - s * 0.32f, center.y - s * 0.30f), s * 0.05f, Moonlight)
            drawSparkle(Offset(cx + s * 0.32f, center.y - s * 0.30f), s * 0.05f, Moonlight)
        }
        "major-5" -> { // 교황 — 교차한 열쇠, 삼중관, 기둥
            drawKeyShape(Offset(cx - s * 0.07f, center.y + s * 0.02f), s * 0.40f, -24f, accent)
            drawKeyShape(Offset(cx + s * 0.07f, center.y + s * 0.02f), s * 0.40f, 24f, accent)
            drawCrown(Offset(cx, center.y - s * 0.30f), s * 0.24f, s * 0.12f, accent)
            drawPillar(cx - s * 0.34f, center.y - s * 0.10f, center.y + s * 0.38f, s * 0.05f, accent.copy(alpha = 0.6f))
            drawPillar(cx + s * 0.34f, center.y - s * 0.10f, center.y + s * 0.38f, s * 0.05f, accent.copy(alpha = 0.6f))
        }
        "major-6" -> { // 연인 — 두 하트, 태양, 꽃
            drawSunDisc(Offset(cx, center.y - s * 0.32f), s * 0.09f, accent, accent.copy(alpha = 0.7f))
            drawHeartShape(Offset(cx - s * 0.13f, center.y + s * 0.02f), s * 0.30f, s * 0.28f, accent)
            drawHeartShape(Offset(cx + s * 0.13f, center.y + s * 0.02f), s * 0.30f, s * 0.28f, Moonlight.copy(alpha = 0.9f))
            drawFlower(Offset(cx, center.y + s * 0.32f), s * 0.08f, accent.copy(alpha = 0.85f), Moonlight)
            drawBird(Offset(cx - s * 0.30f, center.y - s * 0.12f), s * 0.05f, Moonlight)
            drawBird(Offset(cx + s * 0.30f, center.y - s * 0.12f), s * 0.05f, Moonlight)
        }
        "major-7" -> { // 전차 — 천막 아치, 초승달 방패, 두 바퀴
            drawArch(Offset(cx, center.y - s * 0.10f), s * 0.46f, s * 0.44f, accent)
            drawCrescent(Offset(cx, center.y + s * 0.06f), s * 0.09f, s * 0.09f, Moonlight)
            drawCircle(accent, s * 0.08f, Offset(cx - s * 0.26f, center.y + s * 0.32f), style = Stroke(s * 0.03f))
            drawCircle(accent, s * 0.08f, Offset(cx + s * 0.26f, center.y + s * 0.32f), style = Stroke(s * 0.03f))
            drawSparkle(Offset(cx, center.y - s * 0.34f), s * 0.06f, accent)
            drawFlower(Offset(cx - s * 0.34f, center.y + s * 0.30f), s * 0.06f, accent.copy(alpha = 0.7f), Moonlight)
        }
        "major-8" -> { // 힘 — 사자 갈기, 태양, 별
            drawSunDisc(Offset(cx, center.y - s * 0.30f), s * 0.08f, accent, accent.copy(alpha = 0.6f))
            repeat(10) { i ->
                val a = (i * 36f + 12f) * PI.toFloat() / 180f
                drawLine(
                    accent,
                    Offset(cx + cos(a) * s * 0.16f, center.y + s * 0.04f + sin(a) * s * 0.16f),
                    Offset(cx + cos(a) * s * 0.24f, center.y + s * 0.04f + sin(a) * s * 0.24f),
                    strokeWidth = s * 0.025f
                )
            }
            drawCircle(Moonlight, s * 0.13f, Offset(cx, center.y + s * 0.04f))
            drawCircle(accent, s * 0.13f, Offset(cx, center.y + s * 0.04f), style = Stroke(width = s * 0.02f))
            drawInfinitySymbol(Offset(cx, center.y + s * 0.30f), s * 0.26f, s * 0.09f, accent.copy(alpha = 0.8f))
        }
        "major-9" -> { // 은둔자 — 등불, 산, 별자리
            drawLantern(Offset(cx, center.y - s * 0.08f), s * 0.13f, accent)
            drawMountain(Offset(cx - s * 0.24f, center.y + s * 0.30f), s * 0.40f, s * 0.26f, accent.copy(alpha = 0.5f))
            drawMountain(Offset(cx + s * 0.26f, center.y + s * 0.32f), s * 0.34f, s * 0.22f, accent.copy(alpha = 0.4f))
            drawStarField(cx - s * 0.4f, center.y - s * 0.42f, cx + s * 0.4f, center.y - s * 0.18f, 10, Moonlight)
        }
        "major-10" -> { // 운명의 수레바퀴 — 바퀴, 별, 구름
            drawWheel(Offset(cx, center.y), s * 0.24f, accent)
            drawCloud(Offset(cx - s * 0.30f, center.y - s * 0.32f), s * 0.24f, s * 0.10f, Moonlight.copy(alpha = 0.5f))
            drawCloud(Offset(cx + s * 0.30f, center.y + s * 0.32f), s * 0.24f, s * 0.10f, Moonlight.copy(alpha = 0.5f))
            drawSparkle(Offset(cx - s * 0.34f, center.y + s * 0.18f), s * 0.05f, Moonlight)
            drawSparkle(Offset(cx + s * 0.34f, center.y - s * 0.18f), s * 0.05f, Moonlight)
        }
        "major-11" -> { // 정의 — 저울, 해와 달
            drawSunDisc(Offset(cx - s * 0.30f, center.y - s * 0.30f), s * 0.06f, accent, accent.copy(alpha = 0.6f))
            drawCrescent(Offset(cx + s * 0.30f, center.y - s * 0.30f), s * 0.06f, s * 0.06f, Moonlight)
            drawScales(Offset(cx, center.y + s * 0.06f), s * 0.52f, s * 0.52f, accent)
        }
        "major-12" -> { // 매달린 사람 — 거꾸로 매달린 사람, 잎
            drawHangedFigure(Offset(cx, center.y + s * 0.02f), s * 0.42f, accent)
            drawSparkle(Offset(cx - s * 0.32f, center.y - s * 0.30f), s * 0.05f, Moonlight)
            drawFlower(Offset(cx + s * 0.32f, center.y + s * 0.30f), s * 0.07f, accent.copy(alpha = 0.7f), Moonlight)
            drawFlower(Offset(cx - s * 0.32f, center.y + s * 0.30f), s * 0.07f, accent.copy(alpha = 0.7f), Moonlight)
        }
        "major-13" -> { // 죽음 — 흰 달, 까마귀, 장미, 비
            drawCircle(Moonlight, s * 0.14f, Offset(cx, center.y - s * 0.26f))
            drawBird(Offset(cx - s * 0.02f, center.y - s * 0.26f), s * 0.10f, GoldDeep)
            drawFlower(Offset(cx - s * 0.28f, center.y + s * 0.16f), s * 0.09f, accent, Moonlight)
            drawRainDrops(cx - s * 0.38f, cx + s * 0.38f, center.y - s * 0.05f, center.y + s * 0.30f, Moonlight.copy(alpha = 0.6f))
            drawHorizon(center.y + s * 0.38f, cx - s * 0.38f, cx + s * 0.38f, accent.copy(alpha = 0.5f))
        }
        "major-14" -> { // 절제 — 물을 붓는 두 잔, 태양
            drawSunDisc(Offset(cx, center.y - s * 0.30f), s * 0.08f, accent, accent.copy(alpha = 0.6f))
            drawChalice(Offset(cx - s * 0.20f, center.y - s * 0.02f), s * 0.15f, s * 0.20f, accent, -24f)
            drawChalice(Offset(cx + s * 0.20f, center.y + s * 0.10f), s * 0.15f, s * 0.20f, accent, 24f)
            val pour = Path().apply {
                moveTo(cx - s * 0.10f, center.y + s * 0.06f)
                quadraticTo(cx, center.y + s * 0.16f, cx + s * 0.10f, center.y + s * 0.08f)
            }
            drawPath(pour, Moonlight.copy(alpha = 0.8f), style = Stroke(width = s * 0.02f))
            drawWaves(center.y + s * 0.34f, cx - s * 0.38f, cx + s * 0.38f, s * 0.03f, accent.copy(alpha = 0.6f))
        }
        "major-15" -> { // 악마 — 뿔, 뒤집힌 별, 사슬, 불꽃
            drawHorns(Offset(cx, center.y - s * 0.10f), s * 0.20f, accent)
            drawCircle(accent.copy(alpha = 0.35f), s * 0.17f, Offset(cx, center.y - s * 0.02f))
            rotate(180f, Offset(cx, center.y - s * 0.02f)) {
                drawFiveStar(Offset(cx, center.y - s * 0.02f), s * 0.11f, accent)
            }
            drawChain(Offset(cx - s * 0.30f, center.y + s * 0.22f), s * 0.30f, 12f, accent.copy(alpha = 0.8f))
            drawChain(Offset(cx + s * 0.30f, center.y + s * 0.22f), s * 0.30f, -12f, accent.copy(alpha = 0.8f))
            drawFlame(Offset(cx, center.y + s * 0.34f), s * 0.10f, s * 0.14f, accent.copy(alpha = 0.85f))
        }
        "major-16" -> { // 탑 — 석탑, 번개, 불꽃, 구름
            val towerW = s * 0.26f
            val towerTop = center.y - s * 0.30f
            drawRoundRect(
                accent.copy(alpha = 0.85f),
                topLeft = Offset(cx - towerW / 2f, towerTop),
                size = Size(towerW, s * 0.56f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f)
            )
            repeat(3) { i ->
                drawLine(
                    GoldDeep.copy(alpha = 0.5f),
                    Offset(cx - towerW / 2f, towerTop + s * 0.14f * (i + 1)),
                    Offset(cx + towerW / 2f, towerTop + s * 0.14f * (i + 1)),
                    strokeWidth = 2f
                )
            }
            drawRect(accent, topLeft = Offset(cx - towerW / 2f - s * 0.02f, towerTop - s * 0.05f), size = Size(towerW + s * 0.04f, s * 0.05f))
            val bolt = Path().apply {
                moveTo(cx + s * 0.24f, center.y - s * 0.42f)
                lineTo(cx + s * 0.10f, center.y - s * 0.10f)
                lineTo(cx + s * 0.20f, center.y - s * 0.10f)
                lineTo(cx + s * 0.02f, center.y + s * 0.24f)
            }
            drawPath(bolt, Moonlight, style = Stroke(width = s * 0.035f))
            drawFlame(Offset(cx - s * 0.28f, center.y + s * 0.28f), s * 0.10f, s * 0.14f, accent)
            drawCloud(Offset(cx - s * 0.28f, center.y - s * 0.32f), s * 0.26f, s * 0.10f, Moonlight.copy(alpha = 0.55f))
            drawMountain(Offset(cx + s * 0.30f, center.y + s * 0.32f), s * 0.30f, s * 0.20f, accent.copy(alpha = 0.45f), snow = false)
        }
        "major-17" -> { // 별 — 큰 별, 작은 별 일곱, 물
            drawSparkle(Offset(cx, center.y - s * 0.16f), s * 0.20f, accent)
            repeat(7) { i ->
                val a = (-150f + i * 40f) * PI.toFloat() / 180f
                drawSparkle(
                    Offset(cx + cos(a) * s * 0.32f, center.y - s * 0.16f + sin(a) * s * 0.30f),
                    s * 0.045f,
                    Moonlight.copy(alpha = 0.9f)
                )
            }
            drawWaves(center.y + s * 0.34f, cx - s * 0.38f, cx + s * 0.38f, s * 0.03f, accent.copy(alpha = 0.6f))
        }
        "major-18" -> { // 달 — 해와 달이 합쳐진 얼굴, 두 동물, 물방울
            drawCircle(accent, s * 0.16f, Offset(cx, center.y - s * 0.16f))
            drawCrescent(Offset(cx, center.y - s * 0.16f), s * 0.16f, s * 0.15f, Moonlight)
            drawCircle(GoldDeep.copy(alpha = 0.6f), s * 0.02f, Offset(cx - s * 0.05f, center.y - s * 0.20f))
            drawCircle(GoldDeep.copy(alpha = 0.6f), s * 0.02f, Offset(cx + s * 0.05f, center.y - s * 0.20f))
            drawBird(Offset(cx - s * 0.26f, center.y + s * 0.14f), s * 0.06f, Moonlight)
            drawBird(Offset(cx + s * 0.26f, center.y + s * 0.14f), s * 0.06f, Moonlight)
            drawCircle(Moonlight.copy(alpha = 0.7f), s * 0.025f, Offset(cx - s * 0.10f, center.y + s * 0.28f))
            drawCircle(Moonlight.copy(alpha = 0.7f), s * 0.025f, Offset(cx + s * 0.12f, center.y + s * 0.32f))
            drawWaves(center.y + s * 0.38f, cx - s * 0.38f, cx + s * 0.38f, s * 0.03f, accent.copy(alpha = 0.5f))
        }
        "major-19" -> { // 태양 — 얼굴 있는 태양, 해바라기
            drawSunDisc(Offset(cx, center.y - s * 0.12f), s * 0.17f, accent, accent)
            drawCircle(GoldDeep.copy(alpha = 0.55f), s * 0.02f, Offset(cx - s * 0.06f, center.y - s * 0.14f))
            drawCircle(GoldDeep.copy(alpha = 0.55f), s * 0.02f, Offset(cx + s * 0.06f, center.y - s * 0.14f))
            val smile = Path().apply {
                moveTo(cx - s * 0.06f, center.y - s * 0.06f)
                quadraticTo(cx, center.y - s * 0.01f, cx + s * 0.06f, center.y - s * 0.06f)
            }
            drawPath(smile, GoldDeep.copy(alpha = 0.55f), style = Stroke(width = s * 0.015f))
            drawFlower(Offset(cx - s * 0.28f, center.y + s * 0.30f), s * 0.09f, accent, GoldDeep)
            drawFlower(Offset(cx + s * 0.28f, center.y + s * 0.30f), s * 0.09f, accent, GoldDeep)
            drawHorizon(center.y + s * 0.40f, cx - s * 0.38f, cx + s * 0.38f, accent.copy(alpha = 0.5f))
        }
        "major-20" -> { // 심판 — 날개, 나팔, 태양과 구름
            drawWings(Offset(cx, center.y - s * 0.10f), s * 0.52f, s * 0.30f, accent.copy(alpha = 0.85f))
            drawTrumpet(Offset(cx, center.y - s * 0.06f), s * 0.34f, -38f, accent)
            drawSunDisc(Offset(cx, center.y - s * 0.34f), s * 0.06f, Moonlight, Moonlight.copy(alpha = 0.6f))
            drawCloud(Offset(cx - s * 0.30f, center.y + s * 0.28f), s * 0.26f, s * 0.10f, Moonlight.copy(alpha = 0.5f))
            drawCloud(Offset(cx + s * 0.30f, center.y + s * 0.28f), s * 0.26f, s * 0.10f, Moonlight.copy(alpha = 0.5f))
            drawSparkle(Offset(cx, center.y + s * 0.34f), s * 0.05f, Moonlight)
        }
        "major-21" -> { // 세계 — 화환, 해와 달, 제비
            drawWreath(Offset(cx, center.y), s * 0.30f, accent)
            drawCircle(accent, s * 0.10f, Offset(cx - s * 0.05f, center.y - s * 0.02f))
            drawCrescent(Offset(cx + s * 0.05f, center.y - s * 0.02f), s * 0.10f, s * 0.10f, Moonlight)
            drawBird(Offset(cx - s * 0.30f, center.y - s * 0.30f), s * 0.06f, Moonlight)
            drawBird(Offset(cx + s * 0.30f, center.y + s * 0.30f), s * 0.06f, Moonlight)
            drawSparkle(Offset(cx - s * 0.34f, center.y + s * 0.22f), s * 0.05f, Moonlight)
            drawSparkle(Offset(cx + s * 0.34f, center.y - s * 0.22f), s * 0.05f, Moonlight)
        }
        else -> {
            drawSparkle(center, s * 0.16f, accent)
        }
    }
}

private fun suitColor(suit: TarotSuit): Color = when (suit) {
    TarotSuit.WANDS -> Color(0xFFF0A35E)
    TarotSuit.CUPS -> Color(0xFF8FD0E8)
    TarotSuit.SWORDS -> Color(0xFFDCE8FF)
    TarotSuit.PENTACLES -> Color(0xFFD9C08A)
}

private fun DrawScope.drawPip(suit: TarotSuit, center: Offset, size: Float, color: Color, angleDeg: Float = 0f) {
    when (suit) {
        TarotSuit.WANDS -> drawStaff(center, size, angleDeg, color)
        TarotSuit.CUPS -> drawChalice(center, size * 0.62f, size, color)
        TarotSuit.SWORDS -> drawBlade(center, size, angleDeg, color)
        TarotSuit.PENTACLES -> drawCoin(center, size * 0.44f, color)
    }
}

private fun pipGrid(n: Int): List<Offset> {
    fun p(x: Float, y: Float) = Offset(x, y)
    return when (n) {
        2 -> listOf(p(0.5f, 0.28f), p(0.5f, 0.72f))
        3 -> listOf(p(0.5f, 0.22f), p(0.28f, 0.72f), p(0.72f, 0.72f))
        4 -> listOf(p(0.30f, 0.28f), p(0.70f, 0.28f), p(0.30f, 0.72f), p(0.70f, 0.72f))
        5 -> listOf(p(0.30f, 0.26f), p(0.70f, 0.26f), p(0.5f, 0.5f), p(0.30f, 0.74f), p(0.70f, 0.74f))
        6 -> listOf(p(0.30f, 0.20f), p(0.70f, 0.20f), p(0.30f, 0.5f), p(0.70f, 0.5f), p(0.30f, 0.80f), p(0.70f, 0.80f))
        7 -> listOf(p(0.30f, 0.20f), p(0.70f, 0.20f), p(0.30f, 0.5f), p(0.70f, 0.5f), p(0.30f, 0.80f), p(0.70f, 0.80f), p(0.5f, 0.35f))
        8 -> listOf(
            p(0.30f, 0.16f), p(0.70f, 0.16f), p(0.30f, 0.38f), p(0.70f, 0.38f),
            p(0.30f, 0.62f), p(0.70f, 0.62f), p(0.30f, 0.84f), p(0.70f, 0.84f)
        )
        9 -> listOf(
            p(0.26f, 0.20f), p(0.5f, 0.20f), p(0.74f, 0.20f),
            p(0.26f, 0.5f), p(0.5f, 0.5f), p(0.74f, 0.5f),
            p(0.26f, 0.80f), p(0.5f, 0.80f), p(0.74f, 0.80f)
        )
        10 -> listOf(
            p(0.26f, 0.16f), p(0.5f, 0.16f), p(0.74f, 0.16f),
            p(0.38f, 0.38f), p(0.62f, 0.38f),
            p(0.26f, 0.60f), p(0.5f, 0.60f), p(0.74f, 0.60f),
            p(0.38f, 0.82f), p(0.62f, 0.82f)
        )
        else -> listOf(p(0.5f, 0.5f))
    }
}

private enum class MinorAccent {
    PLAIN, DIAGONAL, CROSSED, FAN, RADIAL, BUNDLE, PILE, STACKED, PYRAMID,
    HEART_RING, HEART_PIERCED, WINGED, MIRROR, ARCH, BIRDS, FLOWER, CRESCENT,
    STARS, PYRAMID_BIRD, TREE, WAVES, SUNFLOWER
}

private fun minorAccent(card: TarotCard): MinorAccent = when (card.id) {
    "wands-2" -> MinorAccent.CRESCENT
    "wands-3" -> MinorAccent.STARS
    "wands-4" -> MinorAccent.CROSSED
    "wands-5" -> MinorAccent.CROSSED
    "wands-6" -> MinorAccent.BIRDS
    "wands-7" -> MinorAccent.FAN
    "wands-8" -> MinorAccent.DIAGONAL
    "wands-9" -> MinorAccent.DIAGONAL
    "cups-3" -> MinorAccent.STACKED
    "cups-4" -> MinorAccent.MIRROR
    "cups-5" -> MinorAccent.PYRAMID
    "cups-6" -> MinorAccent.STARS
    "cups-7" -> MinorAccent.WINGED
    "cups-8" -> MinorAccent.ARCH
    "cups-10" -> MinorAccent.HEART_RING
    "swords-2" -> MinorAccent.CROSSED
    "swords-3" -> MinorAccent.HEART_PIERCED
    "swords-4" -> MinorAccent.FLOWER
    "swords-6" -> MinorAccent.CRESCENT
    "swords-7" -> MinorAccent.FLOWER
    "swords-8" -> MinorAccent.RADIAL
    "swords-9" -> MinorAccent.BUNDLE
    "swords-10" -> MinorAccent.PILE
    "pentacles-3" -> MinorAccent.BIRDS
    "pentacles-4" -> MinorAccent.SUNFLOWER
    "pentacles-5" -> MinorAccent.WAVES
    "pentacles-6" -> MinorAccent.BIRDS
    "pentacles-7" -> MinorAccent.TREE
    "pentacles-9" -> MinorAccent.PYRAMID_BIRD
    "pentacles-10" -> MinorAccent.ARCH
    else -> MinorAccent.PLAIN
}

/** 마이너 숫자 카드 장면. */
private fun DrawScope.drawMinorScene(card: TarotCard, center: Offset, s: Float, accent: Color) {
    val suit = card.suit ?: return
    val n = card.rank ?: return
    val left = center.x - s * 0.42f
    val top = center.y - s * 0.42f
    val w = s * 0.84f
    val h = s * 0.84f
    fun at(frac: Offset) = Offset(left + frac.x * w, top + frac.y * h)
    val pip = s * when (n) {
        2 -> 0.34f
        3 -> 0.32f
        4 -> 0.30f
        5 -> 0.28f
        6 -> 0.26f
        7 -> 0.25f
        8 -> 0.24f
        9 -> 0.22f
        10 -> 0.21f
        else -> 0.30f
    }
    when (minorAccent(card)) {
        MinorAccent.PLAIN -> {
            pipGrid(n).forEachIndexed { i, frac ->
                val angle = if (suit == TarotSuit.SWORDS && i % 2 == 1) 14f else if (suit == TarotSuit.SWORDS) -14f else 0f
                drawPip(suit, at(frac), pip, accent, angle)
            }
            when (suit) {
                TarotSuit.CUPS -> drawWaves(center.y + s * 0.42f, left, left + w, s * 0.025f, accent.copy(alpha = 0.45f))
                TarotSuit.PENTACLES -> repeat(6) { i ->
                    drawCircle(accent.copy(alpha = 0.5f), s * 0.012f, Offset(left + hash01(i + 2) * w, center.y + s * 0.44f))
                }
                TarotSuit.SWORDS -> drawCloud(Offset(center.x, center.y - s * 0.44f), s * 0.22f, s * 0.08f, Moonlight.copy(alpha = 0.4f))
                TarotSuit.WANDS -> drawFlame(Offset(center.x, center.y - s * 0.44f), s * 0.07f, s * 0.10f, accent.copy(alpha = 0.7f))
            }
        }
        MinorAccent.DIAGONAL -> {
            repeat(n) { i ->
                val frac = i.toFloat() / (n - 1).coerceAtLeast(1)
                val px = left + w * (0.18f + frac * 0.64f)
                val py = top + h * (0.82f - frac * 0.64f)
                drawPip(suit, Offset(px, py), pip * 1.1f, accent, 28f)
            }
            drawCloud(Offset(center.x - s * 0.26f, center.y + s * 0.34f), s * 0.24f, s * 0.09f, Moonlight.copy(alpha = 0.45f))
        }
        MinorAccent.CROSSED -> {
            val half = n / 2
            repeat(half) { i ->
                val y = top + h * (0.24f + i * 0.52f / half.coerceAtLeast(1))
                drawPip(suit, Offset(center.x, y), pip * 1.15f, accent, 32f)
                drawPip(suit, Offset(center.x, y), pip * 1.15f, accent, -32f)
            }
            if (n % 2 == 1) drawPip(suit, Offset(center.x, center.y), pip, accent, 0f)
            if (card.id == "wands-4") {
                drawFlower(Offset(center.x - s * 0.30f, center.y + s * 0.34f), s * 0.07f, accent.copy(alpha = 0.8f), Moonlight)
                drawFlower(Offset(center.x + s * 0.30f, center.y + s * 0.34f), s * 0.07f, accent.copy(alpha = 0.8f), Moonlight)
            }
        }
        MinorAccent.FAN -> {
            repeat(n) { i ->
                val angle = -36f + i * (72f / (n - 1).coerceAtLeast(1))
                val a = (angle - 90f) * PI.toFloat() / 180f
                val base = Offset(center.x, center.y + s * 0.34f)
                val tip = Offset(base.x + cos(a) * s * 0.55f, base.y + sin(a) * s * 0.55f)
                drawPip(suit, Offset((base.x + tip.x) / 2f, (base.y + tip.y) / 2f), pip * 1.05f, accent, angle)
            }
            repeat(n) { i ->
                drawSparkle(Offset(left + w * (0.2f + i * 0.6f / (n - 1)), top + h * 0.08f), s * 0.04f, Moonlight.copy(alpha = 0.8f))
            }
        }
        MinorAccent.RADIAL -> {
            drawSparkle(center, s * 0.10f, Moonlight)
            repeat(n) { i ->
                val a = i * (360f / n) * PI.toFloat() / 180f
                val p = Offset(center.x + cos(a) * s * 0.26f, center.y + sin(a) * s * 0.26f)
                drawBlade(p, pip, (i * 360f / n) + 90f, accent)
            }
            drawCloud(Offset(center.x, center.y - s * 0.40f), s * 0.24f, s * 0.09f, Moonlight.copy(alpha = 0.4f))
        }
        MinorAccent.BUNDLE -> {
            repeat(n) { i ->
                val x = left + w * (0.20f + (i % 3) * 0.30f)
                val y = top + h * (0.18f + (i / 3) * 0.32f)
                drawBlade(Offset(x, y), pip, if (i % 2 == 0) 6f else -6f, accent)
            }
            drawLine(accent.copy(alpha = 0.8f), Offset(left + w * 0.12f, center.y - s * 0.08f), Offset(left + w * 0.88f, center.y - s * 0.08f), strokeWidth = s * 0.03f)
            drawLine(accent.copy(alpha = 0.8f), Offset(left + w * 0.12f, center.y + s * 0.08f), Offset(left + w * 0.88f, center.y + s * 0.08f), strokeWidth = s * 0.03f)
        }
        MinorAccent.PILE -> {
            repeat(n) { i ->
                val angle = -30f + i * (60f / (n - 1).coerceAtLeast(1))
                val a = (angle - 90f) * PI.toFloat() / 180f
                val p = Offset(center.x + cos(a) * s * 0.12f, center.y + s * 0.10f + sin(a) * s * 0.12f)
                drawBlade(p, pip * 1.05f, angle + 90f, accent)
            }
            drawCloud(Offset(center.x, center.y - s * 0.36f), s * 0.28f, s * 0.10f, Moonlight.copy(alpha = 0.5f))
        }
        MinorAccent.STACKED -> {
            listOf(0.24f, 0.5f, 0.76f).forEach { fy ->
                drawChalice(Offset(center.x, top + h * fy), s * 0.20f, s * 0.26f, accent)
            }
            drawFlower(Offset(center.x - s * 0.30f, center.y), s * 0.07f, accent.copy(alpha = 0.8f), Moonlight)
            drawFlower(Offset(center.x + s * 0.30f, center.y), s * 0.07f, accent.copy(alpha = 0.8f), Moonlight)
        }
        MinorAccent.PYRAMID -> {
            val rows = listOf(3, 2)
            rows.forEachIndexed { r, count ->
                repeat(count) { k ->
                    val x = center.x + (k - (count - 1) / 2f) * s * 0.26f
                    val y = center.y - s * 0.16f + r * s * 0.32f
                    drawPip(suit, Offset(x, y), pip * 1.1f, accent)
                }
            }
            drawCloud(Offset(center.x, center.y - s * 0.38f), s * 0.26f, s * 0.10f, Moonlight.copy(alpha = 0.45f))
        }
        MinorAccent.HEART_RING -> {
            drawHeartShape(Offset(center.x, center.y - s * 0.02f), s * 0.40f, s * 0.34f, accent.copy(alpha = 0.9f))
            repeat(n) { i ->
                val a = (i * 360f / n - 90f) * PI.toFloat() / 180f
                val p = Offset(center.x + cos(a) * s * 0.34f, center.y - s * 0.02f + sin(a) * s * 0.34f)
                drawChalice(p, s * 0.11f, s * 0.14f, accent.copy(alpha = 0.9f))
            }
        }
        MinorAccent.HEART_PIERCED -> {
            drawHeartShape(center, s * 0.44f, s * 0.38f, accent)
            listOf(-24f, 0f, 24f).forEach { angle ->
                drawBlade(center, s * 0.62f, angle, Moonlight.copy(alpha = 0.95f))
            }
            drawCloud(Offset(center.x, center.y - s * 0.40f), s * 0.24f, s * 0.09f, Moonlight.copy(alpha = 0.45f))
        }
        MinorAccent.WINGED -> {
            pipGrid(n).forEach { frac ->
                val p = at(frac)
                drawChalice(p, s * 0.13f, s * 0.17f, accent)
                drawWings(Offset(p.x, p.y - s * 0.10f), s * 0.12f, s * 0.06f, accent.copy(alpha = 0.6f))
            }
            drawSparkle(Offset(center.x, center.y - s * 0.42f), s * 0.05f, Moonlight)
        }
        MinorAccent.MIRROR -> {
            drawChalice(Offset(center.x - s * 0.22f, center.y), s * 0.16f, s * 0.22f, accent)
            drawChalice(Offset(center.x + s * 0.22f, center.y), s * 0.16f, s * 0.22f, accent)
            drawArc(
                accent.copy(alpha = 0.6f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(center.x - s * 0.09f, center.y - s * 0.16f),
                size = Size(s * 0.18f, s * 0.32f),
                style = Stroke(width = s * 0.02f)
            )
            drawChalice(Offset(center.x, center.y + s * 0.30f), s * 0.13f, s * 0.17f, accent.copy(alpha = 0.75f))
            drawRainDrops(left, left + w, top, center.y - s * 0.20f, Moonlight.copy(alpha = 0.55f))
        }
        MinorAccent.ARCH -> {
            drawArch(Offset(center.x, center.y - s * 0.02f), s * 0.52f, s * 0.62f, accent.copy(alpha = 0.8f))
            val inside = pipGrid(n).map { Offset(it.x * 0.62f + 0.19f, it.y * 0.72f + 0.14f) }
            inside.forEach { frac -> drawPip(suit, at(frac), pip * 0.85f, accent) }
            if (card.id == "pentacles-10") {
                drawTree(Offset(center.x, center.y + s * 0.36f), s * 0.20f, s * 0.16f, GoldDeep, accent.copy(alpha = 0.6f))
            }
        }
        MinorAccent.BIRDS -> {
            pipGrid(n).forEach { frac -> drawPip(suit, at(frac), pip, accent) }
            drawBird(Offset(center.x - s * 0.28f, center.y - s * 0.40f), s * 0.06f, Moonlight)
            drawBird(Offset(center.x + s * 0.28f, center.y - s * 0.40f), s * 0.06f, Moonlight)
        }
        MinorAccent.FLOWER -> {
            pipGrid(n).forEach { frac -> drawPip(suit, at(frac), pip, accent) }
            drawFlower(Offset(center.x, center.y - s * 0.42f), s * 0.08f, accent.copy(alpha = 0.85f), Moonlight)
            drawFlower(Offset(center.x - s * 0.30f, center.y + s * 0.40f), s * 0.06f, accent.copy(alpha = 0.7f), Moonlight)
        }
        MinorAccent.CRESCENT -> {
            pipGrid(n).forEach { frac -> drawPip(suit, at(frac), pip, accent) }
            drawCrescent(Offset(center.x, center.y + s * 0.42f), s * 0.09f, s * 0.09f, Moonlight.copy(alpha = 0.9f))
        }
        MinorAccent.STARS -> {
            pipGrid(n).forEach { frac -> drawPip(suit, at(frac), pip, accent) }
            repeat(4) { i ->
                drawSparkle(Offset(left + w * (0.14f + i * 0.24f), top + h * 0.04f), s * 0.04f, Moonlight.copy(alpha = 0.85f))
            }
        }
        MinorAccent.PYRAMID_BIRD -> {
            val rows = listOf(4, 3, 2)
            rows.forEachIndexed { r, count ->
                repeat(count) { k ->
                    val x = center.x + (k - (count - 1) / 2f) * s * 0.22f
                    val y = center.y + s * 0.26f - r * s * 0.24f
                    drawCoin(Offset(x, y), s * 0.085f, accent)
                }
            }
            drawBird(Offset(center.x, center.y - s * 0.32f), s * 0.09f, Moonlight)
            drawSparkle(Offset(center.x - s * 0.32f, center.y - s * 0.28f), s * 0.05f, Moonlight)
        }
        MinorAccent.TREE -> {
            drawTree(Offset(center.x - s * 0.20f, center.y + s * 0.05f), s * 0.30f, s * 0.44f, GoldDeep, accent.copy(alpha = 0.65f))
            listOf(
                Offset(0.62f, 0.22f), Offset(0.78f, 0.38f), Offset(0.62f, 0.54f),
                Offset(0.78f, 0.70f), Offset(0.45f, 0.70f), Offset(0.30f, 0.70f), Offset(0.62f, 0.86f)
            ).forEach { frac -> drawCoin(at(frac), s * 0.075f, accent) }
        }
        MinorAccent.WAVES -> {
            pipGrid(n).forEach { frac -> drawPip(suit, at(frac), pip, accent) }
            drawWaves(center.y + s * 0.40f, left, left + w, s * 0.03f, accent.copy(alpha = 0.6f))
            drawCloud(Offset(center.x, center.y - s * 0.40f), s * 0.26f, s * 0.10f, Moonlight.copy(alpha = 0.45f))
        }
        MinorAccent.SUNFLOWER -> {
            drawSunDisc(Offset(center.x, center.y - s * 0.30f), s * 0.08f, accent, accent.copy(alpha = 0.6f))
            listOf(
                Offset(0.32f, 0.38f), Offset(0.68f, 0.38f), Offset(0.5f, 0.58f), Offset(0.32f, 0.78f)
            ).forEach { frac -> drawCoin(at(frac), s * 0.10f, accent) }
            drawFlower(Offset(center.x, center.y + s * 0.36f), s * 0.08f, accent.copy(alpha = 0.8f), Moonlight)
        }
    }
}

/** 에이스 장면. 구름에서 큰 상징이 나온다. */
private fun DrawScope.drawAceScene(card: TarotCard, center: Offset, s: Float, accent: Color) {
    val suit = card.suit ?: return
    drawCloud(Offset(center.x, center.y - s * 0.30f), s * 0.44f, s * 0.16f, Moonlight.copy(alpha = 0.85f))
    repeat(8) { i ->
        val a = (200f + i * 17.5f) * PI.toFloat() / 180f
        drawLine(
            accent.copy(alpha = 0.55f),
            Offset(center.x + cos(a) * s * 0.18f, center.y - s * 0.06f + sin(a) * s * 0.18f),
            Offset(center.x + cos(a) * s * 0.26f, center.y - s * 0.06f + sin(a) * s * 0.26f),
            strokeWidth = s * 0.02f
        )
    }
    drawPip(suit, Offset(center.x, center.y + s * 0.08f), s * 0.52f, accent)
    when (suit) {
        TarotSuit.CUPS -> drawWaves(center.y + s * 0.40f, center.x - s * 0.38f, center.x + s * 0.38f, s * 0.03f, accent.copy(alpha = 0.6f))
        TarotSuit.PENTACLES -> drawFlower(Offset(center.x, center.y + s * 0.40f), s * 0.08f, accent.copy(alpha = 0.8f), Moonlight)
        TarotSuit.SWORDS -> drawSparkle(Offset(center.x, center.y + s * 0.40f), s * 0.06f, Moonlight)
        TarotSuit.WANDS -> drawFlame(Offset(center.x, center.y + s * 0.40f), s * 0.08f, s * 0.12f, accent.copy(alpha = 0.8f))
    }
}

/** 코트 카드 장면. 페이지·나이트·퀸·킹. */
private fun DrawScope.drawCourtScene(card: TarotCard, center: Offset, s: Float, accent: Color) {
    val suit = card.suit ?: return
    val rank = card.rank ?: return
    // 위쪽 휘장(커튼) 두 자락.
    listOf(-1f, 1f).forEach { side ->
        val drape = Path().apply {
            moveTo(center.x + side * s * 0.42f, center.y - s * 0.44f)
            quadraticTo(center.x + side * s * 0.30f, center.y - s * 0.18f, center.x + side * s * 0.38f, center.y + s * 0.02f)
            quadraticTo(center.x + side * s * 0.30f, center.y - s * 0.20f, center.x + side * s * 0.18f, center.y - s * 0.44f)
            close()
        }
        drawPath(drape, accent.copy(alpha = 0.28f))
    }
    when (rank) {
        11 -> { // 페이지 — 싹 + 상징 + 별
            drawPip(suit, Offset(center.x, center.y + s * 0.02f), s * 0.42f, accent)
            drawFlower(Offset(center.x, center.y + s * 0.36f), s * 0.08f, accent.copy(alpha = 0.85f), Moonlight)
            drawSparkle(Offset(center.x - s * 0.30f, center.y - s * 0.28f), s * 0.05f, Moonlight)
            drawSparkle(Offset(center.x + s * 0.30f, center.y - s * 0.28f), s * 0.05f, Moonlight)
        }
        12 -> { // 나이트 — 방패 + 상징 + 해와 달
            val shield = Path().apply {
                val w = s * 0.44f
                val top = center.y - s * 0.28f
                moveTo(center.x - w / 2f, top)
                lineTo(center.x + w / 2f, top)
                lineTo(center.x + w / 2f, center.y + s * 0.10f)
                quadraticTo(center.x + w / 2f, center.y + s * 0.32f, center.x, center.y + s * 0.40f)
                quadraticTo(center.x - w / 2f, center.y + s * 0.32f, center.x - w / 2f, center.y + s * 0.10f)
                close()
            }
            drawPath(shield, accent.copy(alpha = 0.30f))
            drawPath(shield, accent, style = Stroke(width = s * 0.02f))
            drawPip(suit, Offset(center.x, center.y + s * 0.04f), s * 0.34f, accent)
            drawSunDisc(Offset(center.x - s * 0.34f, center.y - s * 0.28f), s * 0.05f, accent, accent.copy(alpha = 0.6f))
            drawCrescent(Offset(center.x + s * 0.34f, center.y - s * 0.28f), s * 0.05f, s * 0.05f, Moonlight)
            drawFlower(Offset(center.x, center.y - s * 0.36f), s * 0.06f, accent.copy(alpha = 0.8f), Moonlight)
        }
        13 -> { // 퀸 — 왕관 + 상징 + 별
            drawCrown(Offset(center.x, center.y - s * 0.30f), s * 0.32f, s * 0.17f, accent)
            drawPip(suit, Offset(center.x, center.y + s * 0.08f), s * 0.40f, accent)
            repeat(3) { i ->
                drawSparkle(Offset(center.x - s * 0.28f + i * s * 0.28f, center.y + s * 0.38f), s * 0.045f, Moonlight.copy(alpha = 0.85f))
            }
        }
        14 -> { // 킹 — 왕관 + 상징 + 해와 달 + 홀
            drawCrown(Offset(center.x, center.y - s * 0.32f), s * 0.36f, s * 0.19f, accent)
            drawPip(suit, Offset(center.x, center.y + s * 0.06f), s * 0.38f, accent)
            drawSunDisc(Offset(center.x - s * 0.34f, center.y - s * 0.06f), s * 0.05f, accent, accent.copy(alpha = 0.6f))
            drawCrescent(Offset(center.x + s * 0.34f, center.y - s * 0.06f), s * 0.05f, s * 0.05f, Moonlight)
            drawLine(accent, Offset(center.x + s * 0.30f, center.y + s * 0.18f), Offset(center.x + s * 0.30f, center.y + s * 0.40f), strokeWidth = s * 0.025f)
            drawCircle(accent, s * 0.04f, Offset(center.x + s * 0.30f, center.y + s * 0.14f))
        }
    }
}

/** 카드별 장면 배경 팔레트. */
fun scenePalette(card: TarotCard): ScenePalette {
    if (card.isMajor) {
        return when (card.id) {
            "major-0", "major-6", "major-12", "major-14", "major-20" -> Dawn
            "major-1", "major-10", "major-13", "major-16" -> Storm
            "major-3", "major-21" -> Meadow
            "major-5" -> GoldField
            "major-7", "major-8", "major-15" -> Ember
            "major-11" -> Frost
            "major-19" -> GoldField
            else -> Night
        }
    }
    return when (card.suit) {
        TarotSuit.WANDS -> Ember
        TarotSuit.CUPS -> Sea
        TarotSuit.SWORDS -> Frost
        TarotSuit.PENTACLES -> Meadow
        null -> Night
    }
}

/** 카드 장면을 캔버스 전체에 그린다. */
fun DrawScope.drawCardScene(card: TarotCard) {
    val palette = scenePalette(card)
    val s = size.minDimension
    val center = Offset(size.width / 2f, size.height / 2f)
    drawStarField(0f, 0f, size.width, size.height * 0.55f, 9, Moonlight)
    val accent = if (card.isMajor) palette.accent else suitColor(card.suit ?: TarotSuit.PENTACLES)
    when {
        card.isMajor -> drawMajorScene(card.id, center, s, accent)
        card.rank == 1 -> drawAceScene(card, center, s, accent)
        (card.rank ?: 0) >= 11 -> drawCourtScene(card, center, s, accent)
        else -> drawMinorScene(card, center, s, accent)
    }
}
