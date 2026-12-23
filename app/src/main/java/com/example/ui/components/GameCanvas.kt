package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.game.BodySnapshot
import com.example.game.GamePhase
import com.example.game.GameRenderState
import com.example.game.ShapeKind
import com.example.ui.theme.AbyssGlow
import com.example.ui.theme.DeepIndigo
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MintPulse
import com.example.ui.theme.NightVoid
import com.example.ui.theme.PedestalBody
import com.example.ui.theme.PedestalEdge
import com.example.ui.theme.PedestalTop
import com.example.ui.theme.SolarAmber
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun GameCanvas(
    state: GameRenderState,
    modifier: Modifier = Modifier,
    onWorldWidthReady: (Float, Float) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val isPersian = context.resources.configuration.locales[0]?.language == "fa"
    val floatingTypeface = remember(context, isPersian) {
        val fontRes = if (isPersian) R.font.vazirmatn else R.font.fredoka
        try {
            ResourcesCompat.getFont(context, fontRes) ?: Typeface.DEFAULT_BOLD
        } catch (_: Exception) {
            Typeface.DEFAULT_BOLD
        }
    }

    val textPaint = remember(floatingTypeface) {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            typeface = floatingTypeface
        }
    }

    val bgBokeh = remember {
        (0 until 18).map { idx ->
            Triple(
                (Random(idx * 31L).nextFloat() - 0.5f) * 2f,
                Random(idx * 57L).nextFloat(),
                idx
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        // World scaling: show ~9.6 world units horizontally so gameplay feels spacious on phones & tablets
        val worldSpanX = 9.6f
        val pxPerUnit = (w / worldSpanX).coerceAtMost(h / 12.2f)
        val centerX = w * 0.5f
        val baseScreenY = h * 0.64f

        onWorldWidthReady(centerX, pxPerUnit)

        // Subtle impact camera shake
        val shakeX = if (state.shakeIntensity > 0.005f) {
            sin(state.timeSec * 90f) * state.shakeIntensity * pxPerUnit * 0.35f
        } else 0f
        val shakeY = if (state.shakeIntensity > 0.005f) {
            cos(state.timeSec * 75f) * state.shakeIntensity * pxPerUnit * 0.25f
        } else 0f

        fun toScreen(wx: Float, wy: Float): Offset {
            val sx = centerX + wx * pxPerUnit + shakeX
            val sy = baseScreenY - (wy - state.cameraY) * pxPerUnit + shakeY
            return Offset(sx, sy)
        }

        // 1. Rich twilight atmospheric sky
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    NightVoid,
                    DeepIndigo,
                    Color(0xFF19244D),
                    Color(0xFF121A3B)
                )
            )
        )

        // Radial aurora glow behind the tower
        val glowCenter = toScreen(0f, 1.2f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    ElectricCyan.copy(alpha = if (state.phase == GamePhase.HOLD_COUNTDOWN) 0.26f else 0.14f),
                    Color(0xFF6B21A8).copy(alpha = 0.08f),
                    Color.Transparent
                ),
                center = glowCenter,
                radius = w * 0.85f
            ),
            radius = w * 0.85f,
            center = glowCenter
        )

        // 2. Subtle floating geometric bokeh parallax
        bgBokeh.forEach { (nx, ny, idx) ->
            val driftY = ((ny + state.timeSec * 0.012f * (0.5f + (idx % 3) * 0.3f)) % 1.2f) - 0.1f
            val bx = centerX + nx * w * 0.48f
            val by = h * driftY + state.cameraY * pxPerUnit * 0.05f
            val r = (8f + (idx % 4) * 6f) * (pxPerUnit / 42f).coerceIn(0.7f, 1.6f)
            val tint = when (idx % 4) {
                0 -> ElectricCyan
                1 -> Color(0xFFFF5E62)
                2 -> SolarAmber
                else -> MintPulse
            }.copy(alpha = 0.07f + (idx % 3) * 0.025f)
            if (idx % 2 == 0) {
                drawCircle(color = tint, radius = r, center = Offset(bx, by))
            } else {
                rotate(degrees = state.timeSec * 8f + idx * 35f, pivot = Offset(bx, by)) {
                    drawRoundRect(
                        color = tint,
                        topLeft = Offset(bx - r, by - r),
                        size = Size(r * 2f, r * 2f),
                        cornerRadius = CornerRadius(r * 0.25f)
                    )
                }
            }
        }

        // 3. Subtle height grid ruler marks in background
        for (meter in 1..25) {
            val worldY = meter * 2f
            val s = toScreen(0f, worldY)
            if (s.y < -40f || s.y > h + 40f) continue
            drawLine(
                color = Color.White.copy(alpha = 0.05f),
                start = Offset(w * 0.06f, s.y),
                end = Offset(w * 0.94f, s.y),
                strokeWidth = 1.5f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 14f))
            )
            textPaint.color = Color.White.copy(alpha = 0.16f).toArgb()
            textPaint.textSize = (pxPerUnit * 0.28f).coerceIn(18f, 28f)
            drawContext.canvas.nativeCanvas.drawText("${meter * 50}cm", w * 0.11f, s.y - 6f, textPaint)
        }

        // 4. Wind streaks when crosswind is active
        if (abs(state.currentWind) > 0.22f) {
            val windAlphaScale = abs(state.windNormalized).coerceIn(0.15f, 1f)
            val windDir = if (state.currentWind >= 0f) 1f else -1f
            state.windStreaks.forEach { ws ->
                val p1 = toScreen(ws.x, ws.y + state.cameraY - 2.6f)
                val p2 = Offset(p1.x + ws.length * pxPerUnit * windDir, p1.y)
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            ElectricCyan.copy(alpha = ws.alpha * windAlphaScale * 0.65f),
                            Color.Transparent
                        ),
                        startX = p1.x,
                        endX = p2.x
                    ),
                    start = p1,
                    end = p2,
                    strokeWidth = 3.2f,
                    cap = StrokeCap.Round
                )
            }
        }

        // 5. Abyss danger line glow near bottom
        val abyssPos = toScreen(0f, -2.5f)
        if (abyssPos.y < h + 60f) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, AbyssGlow.copy(alpha = 0.18f)),
                    startY = abyssPos.y - pxPerUnit * 0.7f,
                    endY = h
                ),
                topLeft = Offset(0f, abyssPos.y - pxPerUnit * 0.7f),
                size = Size(w, (h - (abyssPos.y - pxPerUnit * 0.7f)).coerceAtLeast(0f))
            )
            drawLine(
                color = AbyssGlow.copy(alpha = 0.45f),
                start = Offset(0f, abyssPos.y),
                end = Offset(w, abyssPos.y),
                strokeWidth = 2.5f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f))
            )
        }

        // 6. Drop guide laser line & ghost landing target when aiming
        val activeShape = state.activeShape
        if (activeShape != null && state.phase == GamePhase.AIMING) {
            val startP = toScreen(state.activeX, state.activeY)
            val endP = toScreen(state.activeX, state.guideLandingY)

            // Laser guide
            drawLine(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        activeShape.primaryColor.copy(alpha = 0.72f),
                        activeShape.primaryColor.copy(alpha = 0.22f)
                    ),
                    startY = startP.y,
                    endY = endP.y
                ),
                start = startP,
                end = endP,
                strokeWidth = 3.5f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f))
            )

            // Landing reticle glow
            drawCircle(
                color = activeShape.primaryColor.copy(alpha = 0.28f),
                radius = pxPerUnit * 0.24f,
                center = endP
            )
            drawCircle(
                color = activeShape.primaryColor,
                radius = pxPerUnit * 0.09f,
                center = endP
            )

            // Ghost outline of hovering shape
            drawShapeGeometry(
                kind = activeShape,
                center = startP,
                angleRad = state.activeAngle,
                pxPerUnit = pxPerUnit,
                customWidth = activeShape.baseWidth,
                customHeight = activeShape.baseHeight,
                localVerts = activeShape.localVertices(),
                isGhost = true,
                impactFlash = 0f
            )
        }

        // 7. Pedestal pillar support / Seesaw fulcrum underneath platform
        val platCenter = toScreen(state.platformX, state.platformY)
        val pillarBase = toScreen(state.platformX, -5.8f)
        if (state.levelConfig.isSeesaw) {
            // Glowing fulcrum triangle
            val triPath = Path().apply {
                moveTo(platCenter.x, platCenter.y + pxPerUnit * 0.14f)
                lineTo(platCenter.x - pxPerUnit * 0.62f, platCenter.y + pxPerUnit * 1.1f)
                lineTo(platCenter.x + pxPerUnit * 0.62f, platCenter.y + pxPerUnit * 1.1f)
                close()
            }
            drawPath(
                path = triPath,
                brush = Brush.verticalGradient(
                    colors = listOf(ElectricCyan.copy(alpha = 0.85f), PedestalEdge),
                    startY = platCenter.y,
                    endY = platCenter.y + pxPerUnit * 1.1f
                )
            )
            drawCircle(
                color = SolarAmber,
                radius = pxPerUnit * 0.13f,
                center = Offset(platCenter.x, platCenter.y + pxPerUnit * 0.16f)
            )
        } else {
            // Pedestal column glow
            val colW = (state.platformWidth * 0.26f * pxPerUnit).coerceAtLeast(36f)
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        PedestalBody.copy(alpha = 0.9f),
                        PedestalEdge.copy(alpha = 0.5f),
                        Color.Transparent
                    ),
                    startY = platCenter.y,
                    endY = pillarBase.y
                ),
                topLeft = Offset(platCenter.x - colW * 0.5f, platCenter.y + pxPerUnit * 0.18f),
                size = Size(colW, (pillarBase.y - platCenter.y).coerceAtLeast(0f))
            )
        }

        // 8. Draw all physics bodies (platform + stacked shapes)
        state.bodies.forEach { body ->
            val screenCenter = toScreen(body.x, body.y)
            if (body.isPlatform) {
                drawPlatformBody(body, screenCenter, pxPerUnit, state.phase == GamePhase.HOLD_COUNTDOWN)
            } else {
                drawShapeGeometry(
                    kind = body.kind,
                    center = screenCenter,
                    angleRad = body.angle,
                    pxPerUnit = pxPerUnit,
                    customWidth = body.customWidth,
                    customHeight = body.customHeight,
                    localVerts = body.localVerts,
                    isGhost = false,
                    impactFlash = body.impactFlash
                )
            }
        }

        // 9. Particles
        state.particles.forEach { p ->
            val pos = toScreen(p.x, p.y)
            val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
            drawCircle(
                color = p.color.copy(alpha = alpha),
                radius = p.size * pxPerUnit * (0.4f + 0.6f * alpha),
                center = pos
            )
        }

        // 10. Floating score / combo popups
        state.floatingTexts.forEach { ft ->
            val pos = toScreen(ft.x, ft.y)
            val alpha = (ft.life / ft.maxLife).coerceIn(0f, 1f)
            textPaint.textSize = (pxPerUnit * 0.44f * ft.scale).coerceIn(26f, 52f)
            // Soft dark stroke shadow
            textPaint.style = Paint.Style.STROKE
            textPaint.strokeWidth = 7f
            textPaint.color = Color(0xFF0A0F21).copy(alpha = alpha * 0.85f).toArgb()
            drawContext.canvas.nativeCanvas.drawText(ft.text, pos.x, pos.y, textPaint)
            textPaint.style = Paint.Style.FILL
            textPaint.color = ft.color.copy(alpha = alpha).toArgb()
            drawContext.canvas.nativeCanvas.drawText(ft.text, pos.x, pos.y, textPaint)
        }

        // 11. Subtle HOLD STEADY glow pulse frame when countdown active
        if (state.phase == GamePhase.HOLD_COUNTDOWN) {
            val pulse = 0.5f + 0.5f * sin(state.timeSec * 8f)
            drawRect(
                color = MintPulse.copy(alpha = 0.08f + 0.08f * pulse),
                style = Stroke(width = 14f)
            )
        }
    }
}

private fun DrawScope.drawPlatformBody(
    body: BodySnapshot,
    center: Offset,
    pxPerUnit: Float,
    isHolding: Boolean
) {
    val wPx = body.customWidth * pxPerUnit
    val hPx = body.customHeight * pxPerUnit
    val deg = (-body.angle * 180.0 / PI).toFloat()

    rotate(degrees = deg, pivot = center) {
        val topLeft = Offset(center.x - wPx * 0.5f, center.y - hPx * 0.5f)
        val radius = CornerRadius(hPx * 0.38f)

        // Under glow
        val glowColor = if (isHolding) MintPulse else ElectricCyan
        drawRoundRect(
            color = glowColor.copy(alpha = if (isHolding) 0.42f else 0.24f),
            topLeft = Offset(topLeft.x - 4f, topLeft.y - 4f),
            size = Size(wPx + 8f, hPx + 12f),
            cornerRadius = radius
        )

        // Pedestal main body
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(PedestalBody, PedestalEdge),
                startY = topLeft.y,
                endY = topLeft.y + hPx
            ),
            topLeft = topLeft,
            size = Size(wPx, hPx),
            cornerRadius = radius
        )

        // Crisp glowing top surface strip
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    glowColor.copy(alpha = 0.7f),
                    if (isHolding) MintPulse else PedestalTop,
                    glowColor.copy(alpha = 0.7f)
                ),
                startX = topLeft.x,
                endX = topLeft.x + wPx
            ),
            topLeft = Offset(topLeft.x + 2f, topLeft.y + 1.5f),
            size = Size(wPx - 4f, hPx * 0.32f),
            cornerRadius = CornerRadius(hPx * 0.2f)
        )

        // Outline
        drawRoundRect(
            color = glowColor.copy(alpha = 0.85f),
            topLeft = topLeft,
            size = Size(wPx, hPx),
            cornerRadius = radius,
            style = Stroke(width = 2.6f)
        )
    }
}

fun DrawScope.drawShapeGeometry(
    kind: ShapeKind,
    center: Offset,
    angleRad: Float,
    pxPerUnit: Float,
    customWidth: Float,
    customHeight: Float,
    localVerts: List<com.example.game.Vec2>,
    isGhost: Boolean,
    impactFlash: Float
) {
    val deg = (-angleRad * 180.0 / PI).toFloat()
    rotate(degrees = deg, pivot = center) {
        if (kind.isCircle) {
            val r = customWidth * 0.5f * pxPerUnit
            if (!isGhost) {
                // Soft drop shadow
                drawCircle(
                    color = Color.Black.copy(alpha = 0.26f),
                    radius = r * 1.03f,
                    center = Offset(center.x + 3f, center.y + 5f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.75f),
                            kind.primaryColor,
                            kind.darkColor
                        ),
                        center = Offset(center.x - r * 0.32f, center.y - r * 0.32f),
                        radius = r * 1.45f
                    ),
                    radius = r,
                    center = center
                )
                // Inner core ring signifier
                drawCircle(
                    color = Color.White.copy(alpha = 0.26f),
                    radius = r * 0.58f,
                    center = center,
                    style = Stroke(width = (r * 0.1f).coerceAtLeast(2f))
                )
                // Specular highlight
                drawCircle(
                    color = Color.White.copy(alpha = 0.55f),
                    radius = r * 0.22f,
                    center = Offset(center.x - r * 0.34f, center.y - r * 0.32f)
                )
                if (impactFlash > 0.05f) {
                    drawCircle(
                        color = Color.White.copy(alpha = impactFlash * 0.45f),
                        radius = r,
                        center = center
                    )
                }
            } else {
                drawCircle(
                    color = kind.primaryColor.copy(alpha = 0.85f),
                    radius = r,
                    center = center
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.9f),
                    radius = r,
                    center = center,
                    style = Stroke(width = 3f)
                )
            }
            return@rotate
        }

        // Build polygon path (Canvas Y is downward)
        val path = Path().apply {
            localVerts.forEachIndexed { idx, v ->
                val px = center.x + v.x * pxPerUnit
                val py = center.y - v.y * pxPerUnit
                if (idx == 0) moveTo(px, py) else lineTo(px, py)
            }
            close()
        }

        if (isGhost) {
            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        kind.primaryColor.copy(alpha = 0.95f),
                        kind.darkColor.copy(alpha = 0.88f)
                    ),
                    startY = center.y - customHeight * 0.5f * pxPerUnit,
                    endY = center.y + customHeight * 0.5f * pxPerUnit
                )
            )
            drawPath(
                path = path,
                color = Color.White.copy(alpha = 0.92f),
                style = Stroke(width = 3.2f, join = StrokeJoin.Round)
            )
        } else {
            // Subtle shadow path
            val shadowPath = Path().apply {
                localVerts.forEachIndexed { idx, v ->
                    val px = center.x + v.x * pxPerUnit + 3f
                    val py = center.y - v.y * pxPerUnit + 6f
                    if (idx == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }
            drawPath(path = shadowPath, color = Color.Black.copy(alpha = 0.25f))

            // Main glossy gradient fill
            val halfH = customHeight * 0.5f * pxPerUnit
            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        kind.primaryColor.copy(alpha = 0.98f),
                        kind.darkColor.copy(alpha = 0.98f)
                    ),
                    startY = center.y - halfH,
                    endY = center.y + halfH
                )
            )

            // Crisp bevel border
            drawPath(
                path = path,
                color = Color.White.copy(alpha = 0.48f),
                style = Stroke(width = 2.8f, join = StrokeJoin.Round)
            )

            // Inner specular highlight sheen
            val insetPath = Path().apply {
                localVerts.forEachIndexed { idx, v ->
                    val px = center.x + v.x * pxPerUnit * 0.72f
                    val py = center.y - v.y * pxPerUnit * 0.72f - halfH * 0.06f
                    if (idx == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }
            drawPath(
                path = insetPath,
                color = Color.White.copy(alpha = 0.16f)
            )

            // Material cue accents
            if (kind.isHeavy) {
                // Heavy gold anchor icon + corner rivets
                val rivetOffset = customWidth * 0.29f * pxPerUnit
                val rivetOffsetY = customHeight * 0.26f * pxPerUnit
                listOf(
                    Offset(-rivetOffset, -rivetOffsetY),
                    Offset(rivetOffset, -rivetOffsetY),
                    Offset(-rivetOffset, rivetOffsetY),
                    Offset(rivetOffset, rivetOffsetY)
                ).forEach { off ->
                    drawCircle(
                        color = Color(0xFF6B4200).copy(alpha = 0.65f),
                        radius = (pxPerUnit * 0.055f).coerceAtLeast(2.5f),
                        center = center + off
                    )
                }
                drawCircle(
                    color = Color.White.copy(alpha = 0.45f),
                    radius = (pxPerUnit * 0.16f).coerceAtLeast(5f),
                    center = center,
                    style = Stroke(width = 2.5f)
                )
            } else if (kind.isBouncy) {
                // Rubber chevron bounce stripes
                val halfW = customWidth * 0.34f * pxPerUnit
                drawLine(
                    color = Color.White.copy(alpha = 0.65f),
                    start = Offset(center.x - halfW, center.y),
                    end = Offset(center.x + halfW, center.y),
                    strokeWidth = 3.5f,
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))
                )
            }

            // Impact flash sheen
            if (impactFlash > 0.04f) {
                drawPath(
                    path = path,
                    color = Color.White.copy(alpha = impactFlash * 0.48f)
                )
            }
        }
    }
}
