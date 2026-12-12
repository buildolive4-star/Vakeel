package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryGoldDeep
import com.example.ui.theme.LuxuryGoldLight
import com.example.ui.theme.LuxuryNavyGlass
import com.example.ui.theme.LuxuryNavyPrimary
import com.example.ui.theme.LuxuryNavySecondary
import com.example.ui.theme.LuxuryOrange
import com.example.ui.theme.LuxuryPinkGold
import com.example.ui.theme.LuxuryRoyalBlue
import com.example.ui.theme.LuxurySuccess
import com.example.ui.theme.LuxurySuccessGlow
import com.example.ui.theme.LuxuryTeal
import com.example.ui.theme.LuxuryViolet

enum class Home3DIconKind {
    COURT_DOCS,
    AGREEMENTS,
    BUSINESS_REG,
    TAX_GST,
    INTELLECTUAL_PROP,
    COMPLIANCE,
    STARTUP,
    LEGAL_NOTICES,
    COMPANY_REG,
    CRIMINAL_BAIL,
    FAMILY_LAW,
    PROPERTY_LAW,
    RECOVERY_CHEQUE,
    CYBER_CRIME,
    CONSUMER_COURT,
    STARTUP_DPIIT,
    CONTRACT_DRAFT,
    TM_CHECKER,
    GST_CALCULATOR,
    ACTIVITY_REQUESTS,
    ACTIVITY_CALLS,
    ACTIVITY_TASKS
}

@Composable
fun GoldenJusticeScales3D(
    modifier: Modifier = Modifier.size(72.dp),
    swayAngleDeg: Float = 0f,
    shieldGlowAlpha: Float = 0.55f
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f

        val goldVertical = Brush.verticalGradient(
            colors = listOf(LuxuryGoldLight, LuxuryGold, LuxuryGoldDeep)
        )
        val goldHorizontal = Brush.horizontalGradient(
            colors = listOf(LuxuryGoldDeep, LuxuryGoldLight, LuxuryGold, LuxuryGoldDeep)
        )

        // Glowing translucent Legal Shield behind scales
        val shieldPath = Path().apply {
            moveTo(cx, h * 0.14f)
            lineTo(w * 0.80f, h * 0.24f)
            cubicTo(w * 0.80f, h * 0.56f, w * 0.66f, h * 0.74f, cx, h * 0.84f)
            cubicTo(w * 0.34f, h * 0.74f, w * 0.20f, h * 0.56f, w * 0.20f, h * 0.24f)
            close()
        }
        drawPath(
            path = shieldPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    LuxuryRoyalBlue.copy(alpha = 0.36f * shieldGlowAlpha),
                    LuxuryNavyGlass.copy(alpha = 0.18f)
                )
            )
        )
        drawPath(
            path = shieldPath,
            brush = Brush.linearGradient(
                colors = listOf(
                    LuxuryGoldLight.copy(alpha = 0.65f * shieldGlowAlpha),
                    LuxuryRoyalBlue.copy(alpha = 0.45f)
                )
            ),
            style = Stroke(width = w * 0.022f)
        )

        // 3D Stepped Pedestal Base
        drawRoundRect(
            brush = goldHorizontal,
            topLeft = Offset(cx - w * 0.24f, h * 0.84f),
            size = Size(w * 0.48f, h * 0.085f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )
        drawRoundRect(
            brush = goldHorizontal,
            topLeft = Offset(cx - w * 0.16f, h * 0.78f),
            size = Size(w * 0.32f, h * 0.07f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
        )

        // Central Golden Pillar + Top Finial
        drawRoundRect(
            brush = goldHorizontal,
            topLeft = Offset(cx - w * 0.036f, h * 0.20f),
            size = Size(w * 0.072f, h * 0.60f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
        )
        drawCircle(
            brush = goldVertical,
            radius = w * 0.055f,
            center = Offset(cx, h * 0.17f)
        )

        // Rotating Balance Beam + Suspended Scale Pans
        rotate(degrees = swayAngleDeg, pivot = Offset(cx, h * 0.25f)) {
            val leftPivot = Offset(w * 0.18f, h * 0.28f)
            val rightPivot = Offset(w * 0.82f, h * 0.28f)

            val beamPath = Path().apply {
                moveTo(leftPivot.x, leftPivot.y)
                quadraticTo(cx, h * 0.19f, rightPivot.x, rightPivot.y)
            }
            drawPath(
                path = beamPath,
                brush = goldHorizontal,
                style = Stroke(width = w * 0.046f, cap = StrokeCap.Round)
            )
            drawCircle(brush = goldVertical, radius = w * 0.038f, center = leftPivot)
            drawCircle(brush = goldVertical, radius = w * 0.038f, center = rightPivot)
            drawCircle(brush = goldVertical, radius = w * 0.048f, center = Offset(cx, h * 0.23f))

            // Left chains & 3D bowl pan
            val leftPanY = h * 0.56f
            drawLine(
                color = LuxuryGoldLight.copy(alpha = 0.85f),
                start = leftPivot,
                end = Offset(w * 0.08f, leftPanY),
                strokeWidth = w * 0.018f
            )
            drawLine(
                color = LuxuryGoldDeep,
                start = leftPivot,
                end = Offset(w * 0.28f, leftPanY),
                strokeWidth = w * 0.018f
            )
            drawArc(
                brush = goldVertical,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(w * 0.06f, leftPanY - h * 0.08f),
                size = Size(w * 0.24f, h * 0.17f)
            )
            drawOval(
                color = LuxuryGoldLight,
                topLeft = Offset(w * 0.06f, leftPanY - h * 0.015f),
                size = Size(w * 0.24f, h * 0.035f)
            )

            // Right chains & 3D bowl pan
            val rightPanY = h * 0.56f
            drawLine(
                color = LuxuryGoldLight.copy(alpha = 0.85f),
                start = rightPivot,
                end = Offset(w * 0.72f, rightPanY),
                strokeWidth = w * 0.018f
            )
            drawLine(
                color = LuxuryGoldDeep,
                start = rightPivot,
                end = Offset(w * 0.92f, rightPanY),
                strokeWidth = w * 0.018f
            )
            drawArc(
                brush = goldVertical,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(w * 0.70f, rightPanY - h * 0.08f),
                size = Size(w * 0.24f, h * 0.17f)
            )
            drawOval(
                color = LuxuryGoldLight,
                topLeft = Offset(w * 0.70f, rightPanY - h * 0.015f),
                size = Size(w * 0.24f, h * 0.035f)
            )
        }
    }
}

@Composable
fun CourtMarriage3DIcon(modifier: Modifier = Modifier.size(54.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Soft pink-gold ambient shadow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(LuxuryPinkGold.copy(alpha = 0.28f), Color.Transparent)
            ),
            radius = w * 0.50f,
            center = Offset(w * 0.5f, h * 0.58f)
        )
        // 3D Legal Document Base
        drawRoundRect(
            color = Color(0xFF9D174D).copy(alpha = 0.22f),
            topLeft = Offset(w * 0.22f, h * 0.22f),
            size = Size(w * 0.52f, h * 0.62f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
        )
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(Color.White, Color(0xFFFFF1F6))
            ),
            topLeft = Offset(w * 0.18f, h * 0.16f),
            size = Size(w * 0.52f, h * 0.62f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
        )
        drawRoundRect(
            color = LuxuryGoldDeep.copy(alpha = 0.55f),
            topLeft = Offset(w * 0.18f, h * 0.16f),
            size = Size(w * 0.52f, h * 0.62f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
            style = Stroke(width = w * 0.025f)
        )
        // Certificate lines + Gold Seal
        drawLine(
            color = LuxuryPinkGold.copy(alpha = 0.45f),
            start = Offset(w * 0.26f, h * 0.30f),
            end = Offset(w * 0.56f, h * 0.30f),
            strokeWidth = w * 0.04f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFFCBD5E1),
            start = Offset(w * 0.26f, h * 0.42f),
            end = Offset(w * 0.50f, h * 0.42f),
            strokeWidth = w * 0.035f,
            cap = StrokeCap.Round
        )
        drawCircle(
            brush = Brush.linearGradient(colors = listOf(LuxuryGoldLight, LuxuryGoldDeep)),
            radius = w * 0.09f,
            center = Offset(w * 0.34f, h * 0.62f)
        )
        // Glossy 3D Pink-Gold Heart overlapping bottom-right
        val heartPath = Path().apply {
            moveTo(w * 0.66f, h * 0.78f)
            cubicTo(w * 0.44f, h * 0.64f, w * 0.42f, h * 0.42f, w * 0.55f, h * 0.38f)
            cubicTo(w * 0.62f, h * 0.36f, w * 0.66f, h * 0.42f, w * 0.66f, h * 0.46f)
            cubicTo(w * 0.66f, h * 0.42f, w * 0.70f, h * 0.36f, w * 0.77f, h * 0.38f)
            cubicTo(w * 0.90f, h * 0.42f, w * 0.88f, h * 0.64f, w * 0.66f, h * 0.78f)
            close()
        }
        drawPath(
            path = heartPath,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFF7EB6), LuxuryPinkGold, LuxuryGoldDeep)
            )
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.65f),
            radius = w * 0.035f,
            center = Offset(w * 0.56f, h * 0.45f)
        )
    }
}

@Composable
fun RentAgreement3DIcon(modifier: Modifier = Modifier.size(54.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(LuxuryRoyalBlue.copy(alpha = 0.25f), Color.Transparent)
            ),
            radius = w * 0.50f,
            center = Offset(w * 0.5f, h * 0.58f)
        )
        // 3D House Back Body
        val roofPath = Path().apply {
            moveTo(w * 0.14f, h * 0.46f)
            lineTo(w * 0.44f, h * 0.18f)
            lineTo(w * 0.74f, h * 0.46f)
            close()
        }
        drawRoundRect(
            brush = Brush.verticalGradient(colors = listOf(Color(0xFFDBEAFE), Color(0xFF93C5FD))),
            topLeft = Offset(w * 0.21f, h * 0.42f),
            size = Size(w * 0.46f, h * 0.36f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
        )
        drawPath(
            path = roofPath,
            brush = Brush.linearGradient(colors = listOf(Color(0xFF60A5FA), LuxuryRoyalBlue, LuxuryNavyPrimary))
        )
        // House Door
        drawRoundRect(
            brush = Brush.verticalGradient(colors = listOf(LuxuryGoldLight, LuxuryGoldDeep)),
            topLeft = Offset(w * 0.36f, h * 0.54f),
            size = Size(w * 0.14f, h * 0.24f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
        )
        // Overlapping 3D E-Stamp Document Card
        drawRoundRect(
            color = LuxuryNavyPrimary.copy(alpha = 0.24f),
            topLeft = Offset(w * 0.54f, h * 0.40f),
            size = Size(w * 0.34f, h * 0.44f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
        )
        drawRoundRect(
            brush = Brush.verticalGradient(colors = listOf(Color.White, Color(0xFFEFF6FF))),
            topLeft = Offset(w * 0.50f, h * 0.36f),
            size = Size(w * 0.34f, h * 0.44f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
        )
        drawRoundRect(
            color = LuxuryRoyalBlue.copy(alpha = 0.55f),
            topLeft = Offset(w * 0.50f, h * 0.36f),
            size = Size(w * 0.34f, h * 0.44f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
            style = Stroke(width = w * 0.022f)
        )
        drawLine(
            color = LuxuryRoyalBlue,
            start = Offset(w * 0.56f, h * 0.46f),
            end = Offset(w * 0.77f, h * 0.46f),
            strokeWidth = w * 0.035f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFF94A3B8),
            start = Offset(w * 0.56f, h * 0.56f),
            end = Offset(w * 0.74f, h * 0.56f),
            strokeWidth = w * 0.03f,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = LuxurySuccess,
            radius = w * 0.06f,
            center = Offset(w * 0.67f, h * 0.70f)
        )
    }
}

@Composable
fun VehicleChallan3DIcon(modifier: Modifier = Modifier.size(54.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(LuxurySuccess.copy(alpha = 0.28f), Color.Transparent)
            ),
            radius = w * 0.50f,
            center = Offset(w * 0.5f, h * 0.58f)
        )
        // Shadow under car
        drawOval(
            color = Color(0xFF064E3B).copy(alpha = 0.24f),
            topLeft = Offset(w * 0.12f, h * 0.74f),
            size = Size(w * 0.76f, h * 0.12f)
        )
        // Cabin roof
        val cabinPath = Path().apply {
            moveTo(w * 0.22f, h * 0.48f)
            lineTo(w * 0.32f, h * 0.28f)
            lineTo(w * 0.68f, h * 0.28f)
            lineTo(w * 0.78f, h * 0.48f)
            close()
        }
        drawPath(
            path = cabinPath,
            brush = Brush.verticalGradient(colors = listOf(LuxurySuccessGlow, LuxurySuccess))
        )
        // Windshield
        val glassPath = Path().apply {
            moveTo(w * 0.27f, h * 0.46f)
            lineTo(w * 0.35f, h * 0.32f)
            lineTo(w * 0.65f, h * 0.32f)
            lineTo(w * 0.73f, h * 0.46f)
            close()
        }
        drawPath(
            path = glassPath,
            brush = Brush.linearGradient(colors = listOf(Color.White, Color(0xFFBFDBFE)))
        )
        // Main 3D Car Body
        drawRoundRect(
            brush = Brush.verticalGradient(colors = listOf(LuxurySuccessGlow, LuxurySuccess, Color(0xFF065F46))),
            topLeft = Offset(w * 0.12f, h * 0.45f),
            size = Size(w * 0.76f, h * 0.26f),
            cornerRadius = CornerRadius(w * 0.11f, w * 0.11f)
        )
        // Glowing Headlights + Grille
        drawCircle(color = LuxuryGoldLight, radius = w * 0.048f, center = Offset(w * 0.22f, h * 0.56f))
        drawCircle(color = LuxuryGoldLight, radius = w * 0.048f, center = Offset(w * 0.78f, h * 0.56f))
        drawRoundRect(
            color = LuxuryNavyPrimary,
            topLeft = Offset(w * 0.38f, h * 0.54f),
            size = Size(w * 0.24f, h * 0.08f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
        )
        // Wheels
        drawCircle(color = LuxuryNavyPrimary, radius = w * 0.07f, center = Offset(w * 0.24f, h * 0.72f))
        drawCircle(color = LuxuryNavyPrimary, radius = w * 0.07f, center = Offset(w * 0.76f, h * 0.72f))
        // Verified Check Badge on corner
        drawCircle(
            brush = Brush.linearGradient(colors = listOf(LuxuryGoldLight, LuxuryGoldDeep)),
            radius = w * 0.11f,
            center = Offset(w * 0.78f, h * 0.25f)
        )
        val tick = Path().apply {
            moveTo(w * 0.73f, h * 0.25f)
            lineTo(w * 0.77f, h * 0.29f)
            lineTo(w * 0.84f, h * 0.21f)
        }
        drawPath(
            path = tick,
            color = LuxuryNavyPrimary,
            style = Stroke(width = w * 0.028f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun InstitutionalBuilding3DIcon(modifier: Modifier = Modifier.size(44.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Pediment Roof
        val roof = Path().apply {
            moveTo(w * 0.12f, h * 0.34f)
            lineTo(w * 0.50f, h * 0.12f)
            lineTo(w * 0.88f, h * 0.34f)
            close()
        }
        drawPath(
            path = roof,
            brush = Brush.linearGradient(colors = listOf(LuxuryRoyalBlue, LuxuryNavyPrimary))
        )
        drawRoundRect(
            brush = Brush.horizontalGradient(colors = listOf(LuxuryGoldDeep, LuxuryGoldLight, LuxuryGoldDeep)),
            topLeft = Offset(w * 0.14f, h * 0.34f),
            size = Size(w * 0.72f, h * 0.07f),
            cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
        )
        // 4 3D Fluted Columns
        val colPositions = listOf(0.20f, 0.38f, 0.56f, 0.72f)
        colPositions.forEach { pos ->
            drawRoundRect(
                brush = Brush.horizontalGradient(colors = listOf(Color.White, Color(0xFFBFDBFE))),
                topLeft = Offset(w * pos, h * 0.42f),
                size = Size(w * 0.08f, h * 0.32f),
                cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
            )
        }
        // Stepped Base
        drawRoundRect(
            brush = Brush.horizontalGradient(colors = listOf(LuxuryNavyPrimary, LuxuryRoyalBlue)),
            topLeft = Offset(w * 0.12f, h * 0.75f),
            size = Size(w * 0.76f, h * 0.12f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
        )
    }
}

@Composable
fun JudgeGavel3DIcon(modifier: Modifier = Modifier.size(44.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Sounding block
        drawRoundRect(
            brush = Brush.horizontalGradient(colors = listOf(LuxuryGoldDeep, LuxuryGoldLight, LuxuryGoldDeep)),
            topLeft = Offset(w * 0.24f, h * 0.74f),
            size = Size(w * 0.56f, h * 0.13f),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
        )
        // Rotated Gavel Handle + Head
        rotate(degrees = -38f, pivot = Offset(w * 0.48f, h * 0.44f)) {
            drawRoundRect(
                brush = Brush.verticalGradient(colors = listOf(Color(0xFFB45309), Color(0xFF78350F))),
                topLeft = Offset(w * 0.45f, h * 0.36f),
                size = Size(w * 0.45f, h * 0.10f),
                cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
            )
            // Gavel Head
            drawRoundRect(
                brush = Brush.verticalGradient(colors = listOf(LuxuryGoldLight, LuxuryGold, LuxuryGoldDeep)),
                topLeft = Offset(w * 0.24f, h * 0.24f),
                size = Size(w * 0.26f, h * 0.34f),
                cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
            )
            drawRoundRect(
                color = LuxuryNavyPrimary,
                topLeft = Offset(w * 0.21f, h * 0.22f),
                size = Size(w * 0.32f, h * 0.07f),
                cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
            )
            drawRoundRect(
                color = LuxuryNavyPrimary,
                topLeft = Offset(w * 0.21f, h * 0.53f),
                size = Size(w * 0.32f, h * 0.07f),
                cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
            )
        }
    }
}

@Composable
fun Service3DBadgeIcon(
    kind: Home3DIconKind,
    accent: Color,
    modifier: Modifier = Modifier.size(42.dp)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Extruded 3D Shadow Layer
        drawRoundRect(
            color = accent.copy(alpha = 0.22f),
            topLeft = Offset(w * 0.12f, h * 0.16f),
            size = Size(w * 0.80f, h * 0.80f),
            cornerRadius = CornerRadius(w * 0.26f, w * 0.26f)
        )
        // Main Glassmorphic 3D Tile
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    accent.copy(alpha = 0.92f),
                    accent.copy(alpha = 0.72f),
                    LuxuryNavySecondary.copy(alpha = 0.92f)
                )
            ),
            topLeft = Offset(w * 0.08f, h * 0.08f),
            size = Size(w * 0.80f, h * 0.80f),
            cornerRadius = CornerRadius(w * 0.26f, w * 0.26f)
        )
        // Top Specular Glass Rim
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.White.copy(alpha = 0.55f), Color.Transparent)
            ),
            topLeft = Offset(w * 0.08f, h * 0.08f),
            size = Size(w * 0.80f, h * 0.80f),
            cornerRadius = CornerRadius(w * 0.26f, w * 0.26f),
            style = Stroke(width = w * 0.035f)
        )

        val fgLight = Color.White
        val fgGold = LuxuryGoldLight

        when (kind) {
            Home3DIconKind.COURT_DOCS, Home3DIconKind.CRIMINAL_BAIL -> {
                // Scales/Gavel silhouette
                drawLine(fgGold, Offset(w * 0.30f, h * 0.64f), Offset(w * 0.66f, h * 0.64f), strokeWidth = w * 0.07f, cap = StrokeCap.Round)
                drawRoundRect(fgLight, Offset(w * 0.34f, h * 0.28f), Size(w * 0.24f, h * 0.16f), CornerRadius(w * 0.04f, w * 0.04f))
                drawLine(fgGold, Offset(w * 0.46f, h * 0.44f), Offset(w * 0.60f, h * 0.58f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
            }
            Home3DIconKind.AGREEMENTS, Home3DIconKind.LEGAL_NOTICES, Home3DIconKind.CONTRACT_DRAFT, Home3DIconKind.ACTIVITY_REQUESTS -> {
                drawRoundRect(fgLight, Offset(w * 0.28f, h * 0.24f), Size(w * 0.40f, h * 0.48f), CornerRadius(w * 0.06f, w * 0.06f))
                drawLine(accent, Offset(w * 0.35f, h * 0.36f), Offset(w * 0.60f, h * 0.36f), strokeWidth = w * 0.05f, cap = StrokeCap.Round)
                drawLine(accent.copy(alpha = 0.6f), Offset(w * 0.35f, h * 0.48f), Offset(w * 0.56f, h * 0.48f), strokeWidth = w * 0.05f, cap = StrokeCap.Round)
                drawCircle(fgGold, radius = w * 0.075f, center = Offset(w * 0.56f, h * 0.62f))
            }
            Home3DIconKind.BUSINESS_REG, Home3DIconKind.COMPANY_REG -> {
                drawRoundRect(fgLight, Offset(w * 0.26f, h * 0.30f), Size(w * 0.24f, h * 0.42f), CornerRadius(w * 0.04f, w * 0.04f))
                drawRoundRect(fgGold, Offset(w * 0.52f, h * 0.40f), Size(w * 0.18f, h * 0.32f), CornerRadius(w * 0.04f, w * 0.04f))
                drawLine(accent, Offset(w * 0.33f, h * 0.40f), Offset(w * 0.43f, h * 0.40f), strokeWidth = w * 0.04f, cap = StrokeCap.Round)
                drawLine(accent, Offset(w * 0.33f, h * 0.52f), Offset(w * 0.43f, h * 0.52f), strokeWidth = w * 0.04f, cap = StrokeCap.Round)
            }
            Home3DIconKind.TAX_GST, Home3DIconKind.GST_CALCULATOR -> {
                drawRoundRect(fgLight, Offset(w * 0.27f, h * 0.24f), Size(w * 0.42f, h * 0.50f), CornerRadius(w * 0.06f, w * 0.06f))
                drawRoundRect(fgGold, Offset(w * 0.33f, h * 0.31f), Size(w * 0.30f, h * 0.11f), CornerRadius(w * 0.03f, w * 0.03f))
                drawCircle(accent, w * 0.04f, Offset(w * 0.38f, h * 0.52f))
                drawCircle(accent, w * 0.04f, Offset(w * 0.50f, h * 0.52f))
                drawCircle(accent, w * 0.04f, Offset(w * 0.38f, h * 0.63f))
                drawCircle(accent, w * 0.04f, Offset(w * 0.50f, h * 0.63f))
            }
            Home3DIconKind.INTELLECTUAL_PROP, Home3DIconKind.TM_CHECKER, Home3DIconKind.COMPLIANCE -> {
                val shield = Path().apply {
                    moveTo(w * 0.48f, h * 0.22f)
                    lineTo(w * 0.69f, h * 0.30f)
                    cubicTo(w * 0.69f, h * 0.52f, w * 0.60f, h * 0.66f, w * 0.48f, h * 0.74f)
                    cubicTo(w * 0.36f, h * 0.66f, w * 0.27f, h * 0.52f, w * 0.27f, h * 0.30f)
                    close()
                }
                drawPath(shield, fgLight)
                val check = Path().apply {
                    moveTo(w * 0.39f, h * 0.48f)
                    lineTo(w * 0.46f, h * 0.55f)
                    lineTo(w * 0.58f, h * 0.41f)
                }
                drawPath(check, fgGold, style = Stroke(width = w * 0.065f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            Home3DIconKind.STARTUP, Home3DIconKind.STARTUP_DPIIT -> {
                // Rocket / Sparkle crest
                val rocket = Path().apply {
                    moveTo(w * 0.58f, h * 0.24f)
                    cubicTo(w * 0.66f, h * 0.40f, w * 0.56f, h * 0.56f, w * 0.40f, h * 0.66f)
                    lineTo(w * 0.30f, h * 0.56f)
                    cubicTo(w * 0.40f, h * 0.40f, w * 0.48f, h * 0.28f, w * 0.58f, h * 0.24f)
                    close()
                }
                drawPath(rocket, fgLight)
                drawCircle(fgGold, w * 0.055f, Offset(w * 0.49f, h * 0.44f))
            }
            Home3DIconKind.FAMILY_LAW -> {
                drawCircle(fgLight, w * 0.11f, Offset(w * 0.40f, h * 0.46f))
                drawCircle(fgGold, w * 0.11f, Offset(w * 0.56f, h * 0.46f))
            }
            Home3DIconKind.PROPERTY_LAW -> {
                val roof = Path().apply {
                    moveTo(w * 0.26f, h * 0.46f)
                    lineTo(w * 0.48f, h * 0.26f)
                    lineTo(w * 0.70f, h * 0.46f)
                    close()
                }
                drawPath(roof, fgGold)
                drawRoundRect(fgLight, Offset(w * 0.33f, h * 0.45f), Size(w * 0.30f, h * 0.24f), CornerRadius(w * 0.04f, w * 0.04f))
            }
            Home3DIconKind.RECOVERY_CHEQUE -> {
                drawRoundRect(fgLight, Offset(w * 0.24f, h * 0.32f), Size(w * 0.48f, h * 0.30f), CornerRadius(w * 0.06f, w * 0.06f))
                drawCircle(fgGold, w * 0.08f, Offset(w * 0.48f, h * 0.47f))
            }
            Home3DIconKind.CYBER_CRIME -> {
                drawRoundRect(fgLight, Offset(w * 0.30f, h * 0.42f), Size(w * 0.36f, h * 0.28f), CornerRadius(w * 0.06f, w * 0.06f))
                drawArc(
                    color = fgGold,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.36f, h * 0.25f),
                    size = Size(w * 0.24f, h * 0.26f),
                    style = Stroke(width = w * 0.06f, cap = StrokeCap.Round)
                )
            }
            Home3DIconKind.CONSUMER_COURT -> {
                drawCircle(fgLight, w * 0.19f, Offset(w * 0.48f, h * 0.48f))
                drawCircle(fgGold, w * 0.09f, Offset(w * 0.48f, h * 0.48f))
            }
            Home3DIconKind.ACTIVITY_CALLS -> {
                drawCircle(fgLight.copy(alpha = 0.25f), w * 0.22f, Offset(w * 0.48f, h * 0.48f))
                drawCircle(fgGold, w * 0.13f, Offset(w * 0.48f, h * 0.48f))
            }
            Home3DIconKind.ACTIVITY_TASKS -> {
                drawRoundRect(fgLight, Offset(w * 0.28f, h * 0.28f), Size(w * 0.40f, h * 0.42f), CornerRadius(w * 0.06f, w * 0.06f))
                drawRoundRect(fgGold, Offset(w * 0.28f, h * 0.28f), Size(w * 0.40f, h * 0.11f), CornerRadius(w * 0.05f, w * 0.05f))
            }
        }
    }
}
