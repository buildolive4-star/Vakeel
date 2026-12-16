package com.example.ui.components

import android.provider.Settings
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryGoldLight
import com.example.ui.theme.LuxuryRoyalBlue
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        val scale = runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
        }.getOrDefault(1f)
        scale == 0f
    }
}

@Composable
fun rememberLuxuryMotionPhase(reducedMotion: Boolean): State<Float> {
    if (reducedMotion) {
        return remember { mutableStateOf(0.5f) }
    }
    val infiniteTransition = rememberInfiniteTransition(label = "vakeeldesk_luxury_motion")
    return infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "luxury_phase"
    )
}

@Composable
fun rememberGlowPulse(reducedMotion: Boolean): State<Float> {
    if (reducedMotion) {
        return remember { mutableStateOf(0.8f) }
    }
    val infiniteTransition = rememberInfiniteTransition(label = "vakeeldesk_glow_pulse")
    return infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )
}

fun Modifier.luxuryBounceClick(
    enabled: Boolean = true,
    pressedScale: Float = 0.965f,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bounce_scale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = androidx.compose.material3.ripple(),
            enabled = enabled,
            onClick = onClick
        )
}

@Composable
fun AnimatedCounterText(
    targetValue: Int,
    style: TextStyle,
    color: Color,
    reducedMotion: Boolean = false,
    modifier: Modifier = Modifier
) {
    val displayValue by animateIntAsState(
        targetValue = targetValue,
        animationSpec = if (reducedMotion) tween(0) else tween(durationMillis = 750, easing = FastOutSlowInEasing),
        label = "counter_value"
    )
    Text(
        text = displayValue.toString(),
        style = style,
        color = color,
        modifier = modifier
    )
}

@Composable
fun PulsingLiveDot(
    coreColor: Color,
    glowColor: Color,
    pulse: Float,
    size: Dp = 8.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(size * 2.1f),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size * (1.2f + 0.7f * pulse))
                .clip(CircleShape)
                .background(glowColor.copy(alpha = 0.42f * (1.15f - 0.55f * pulse)))
        )
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(coreColor)
        )
    }
}

@Composable
fun HeroAtmosphericCanvas(
    phase: Float,
    pulse: Float,
    modifier: Modifier = Modifier
) {
    val particles = remember {
        listOf(
            ParticleSpec(0.14f, 0.20f, 2.8f, 0.0f, 0.65f),
            ParticleSpec(0.28f, 0.72f, 2.2f, 1.3f, 0.55f),
            ParticleSpec(0.45f, 0.16f, 3.2f, 2.1f, 0.80f),
            ParticleSpec(0.62f, 0.34f, 2.5f, 0.8f, 0.70f),
            ParticleSpec(0.76f, 0.18f, 3.4f, 3.4f, 0.90f),
            ParticleSpec(0.84f, 0.66f, 2.7f, 4.1f, 0.75f),
            ParticleSpec(0.92f, 0.30f, 2.2f, 2.7f, 0.65f),
            ParticleSpec(0.54f, 0.82f, 2.4f, 5.0f, 0.50f)
        )
    }
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val rad = phase * 2f * PI.toFloat()

        // Soft blue architectural light rays sweeping gently across hero background
        val rayShift = sin(rad) * w * 0.05f
        val rayPath1 = Path().apply {
            moveTo(w * 0.52f + rayShift, 0f)
            lineTo(w * 0.74f + rayShift, 0f)
            lineTo(w * 0.44f + rayShift, h)
            lineTo(w * 0.24f + rayShift, h)
            close()
        }
        drawPath(
            path = rayPath1,
            brush = Brush.verticalGradient(
                colors = listOf(
                    LuxuryRoyalBlue.copy(alpha = 0.22f),
                    LuxuryRoyalBlue.copy(alpha = 0.02f)
                )
            )
        )

        val rayPath2 = Path().apply {
            moveTo(w * 0.78f - rayShift * 0.6f, 0f)
            lineTo(w * 0.96f - rayShift * 0.6f, 0f)
            lineTo(w * 0.68f - rayShift * 0.6f, h)
            lineTo(w * 0.52f - rayShift * 0.6f, h)
            close()
        }
        drawPath(
            path = rayPath2,
            brush = Brush.verticalGradient(
                colors = listOf(
                    LuxuryGold.copy(alpha = 0.12f * pulse),
                    Color.Transparent
                )
            )
        )

        // Subtle courthouse arch/column silhouettes on the right
        val colX = w * 0.78f
        val colWidth = w * 0.032f
        for (i in 0..2) {
            val x = colX + i * colWidth * 2.1f
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.08f),
                        Color.White.copy(alpha = 0.01f)
                    ),
                    startY = h * 0.26f,
                    endY = h * 0.92f
                ),
                topLeft = Offset(x, h * 0.26f),
                size = androidx.compose.ui.geometry.Size(colWidth, h * 0.66f)
            )
        }

        // Ambient golden aura behind scales
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    LuxuryGold.copy(alpha = 0.24f * (0.65f + 0.35f * pulse)),
                    LuxuryGold.copy(alpha = 0.06f),
                    Color.Transparent
                ),
                center = Offset(w * 0.80f, h * 0.34f),
                radius = w * 0.32f
            ),
            center = Offset(w * 0.80f, h * 0.34f),
            radius = w * 0.32f
        )

        // Floating golden bokeh particles
        particles.forEach { p ->
            val driftY = sin(rad + p.seed) * h * 0.045f
            val driftX = cos(rad * 0.5f + p.seed) * w * 0.015f
            val cx = w * p.xRatio + driftX
            val cy = h * p.yRatio + driftY
            val twinkle = 0.45f + 0.55f * ((sin(rad + p.seed * 1.7f) + 1f) * 0.5f)
            drawCircle(
                color = LuxuryGoldLight.copy(alpha = p.alpha * twinkle * 0.35f),
                radius = p.radiusDp.dp.toPx() * 2.2f,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = LuxuryGold.copy(alpha = p.alpha * twinkle),
                radius = p.radiusDp.dp.toPx(),
                center = Offset(cx, cy)
            )
        }
    }
}

private data class ParticleSpec(
    val xRatio: Float,
    val yRatio: Float,
    val radiusDp: Float,
    val seed: Float,
    val alpha: Float
)

fun Modifier.luxurySheenSweep(
    phase: Float,
    reducedMotion: Boolean = false,
    sheenColor: Color = Color.White,
    alpha: Float = 0.24f
): Modifier = drawWithContent {
    drawContent()
    if (!reducedMotion && size.width > 0f && size.height > 0f) {
        val travel = ((phase * 1.65f) % 1f) * 2.2f - 0.6f
        val centerX = size.width * travel
        val bandWidth = size.width * 0.34f
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    sheenColor.copy(alpha = alpha * 0.45f),
                    sheenColor.copy(alpha = alpha),
                    sheenColor.copy(alpha = alpha * 0.45f),
                    Color.Transparent
                ),
                start = Offset(centerX - bandWidth, 0f),
                end = Offset(centerX + bandWidth, size.height)
            )
        )
    }
}

fun Modifier.luxuryTopSpecularRim(
    cornerRadius: Dp = 20.dp,
    highlightColor: Color = Color.White.copy(alpha = 0.78f)
): Modifier = drawWithContent {
    drawContent()
    val r = cornerRadius.toPx()
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                highlightColor,
                highlightColor.copy(alpha = 0.14f),
                Color.Transparent
            ),
            startY = 0f,
            endY = size.height * 0.42f
        ),
        cornerRadius = CornerRadius(r, r),
        style = Stroke(width = 1.15.dp.toPx())
    )
}

