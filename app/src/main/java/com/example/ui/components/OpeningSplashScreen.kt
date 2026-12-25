package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryGoldChampagne
import com.example.ui.theme.LuxuryNavyObsidian
import com.example.ui.theme.LuxuryNavyPrimary
import com.example.ui.theme.LuxuryNavyRoyal
import kotlinx.coroutines.delay

import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.material3.HorizontalDivider

@Composable
fun OpeningSplashScreen(
    onFinished: () -> Unit
) {
    val logoScale = remember { Animatable(0.76f) }
    val contentAlpha = remember { Animatable(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "splash_glow")
    val glowScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_scale"
    )
    val progressAnim by infiniteTransition.animateFloat(
        initialValue = 0.15f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1350, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "progress_anim"
    )

    LaunchedEffect(Unit) {
        contentAlpha.animateTo(1f, tween(450, easing = FastOutSlowInEasing))
        logoScale.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
        delay(950)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LuxuryNavyObsidian)
            .clickable { onFinished() }
            .testTag("opening_splash_screen")
    ) {
        // Atmospheric Supreme Court & Lady Justice Backdrop
        Image(
            painter = painterResource(id = R.drawable.splash_justice_bg_1798202143762),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.62f)
        )

        // Moody Sovereign Gradient Overlay for crisp text contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            LuxuryNavyObsidian.copy(alpha = 0.84f),
                            LuxuryNavyPrimary.copy(alpha = 0.56f),
                            LuxuryNavyObsidian.copy(alpha = 0.82f),
                            LuxuryNavyObsidian.copy(alpha = 0.96f)
                        )
                    )
                )
        )

        // Decorative Radial Center Aura
        Box(
            modifier = Modifier
                .size(340.dp)
                .scale(glowScale)
                .align(Alignment.Center)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            LuxuryGold.copy(alpha = 0.20f),
                            LuxuryNavyRoyal.copy(alpha = 0.12f),
                            Color.Transparent
                        )
                    )
                )
        )

        // Bottom Gold & Navy Sculptural Wave
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(86.dp)
                .align(Alignment.BottomCenter)
        ) {
            val w = size.width
            val h = size.height
            val goldWave = Path().apply {
                moveTo(0f, h * 0.62f)
                cubicTo(w * 0.34f, h * 0.14f, w * 0.66f, h * 0.88f, w, h * 0.38f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                path = goldWave,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        LuxuryGold.copy(alpha = 0.38f),
                        LuxuryGoldChampagne.copy(alpha = 0.72f),
                        LuxuryGold.copy(alpha = 0.42f)
                    )
                )
            )
            val navyWave = Path().apply {
                moveTo(0f, h * 0.74f)
                cubicTo(w * 0.34f, h * 0.28f, w * 0.68f, h * 0.96f, w, h * 0.52f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                path = navyWave,
                color = LuxuryNavyObsidian.copy(alpha = 0.94f)
            )
            val goldRim = Path().apply {
                moveTo(0f, h * 0.62f)
                cubicTo(w * 0.34f, h * 0.14f, w * 0.66f, h * 0.88f, w, h * 0.38f)
            }
            drawPath(
                path = goldRim,
                color = LuxuryGoldChampagne.copy(alpha = 0.85f),
                style = Stroke(width = 1.6.dp.toPx())
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 28.dp, vertical = 22.dp)
                .navigationBarsPadding()
                .alpha(contentAlpha.value),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Sovereign Badge
            Surface(
                shape = RoundedCornerShape(50),
                color = LuxuryNavyObsidian.copy(alpha = 0.70f),
                border = BorderStroke(1.dp, LuxuryGoldChampagne.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = LuxuryGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "ISO 9001:2015 CERTIFIED PLATFORM",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            letterSpacing = 0.8.sp
                        ),
                        fontWeight = FontWeight.Bold,
                        color = LuxuryGoldChampagne
                    )
                }
            }

            // Centerpiece Crest + Wordmark
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = LuxuryNavyObsidian.copy(alpha = 0.78f),
                    border = BorderStroke(1.6.dp, LuxuryGold.copy(alpha = 0.90f)),
                    shadowElevation = 20.dp,
                    modifier = Modifier
                        .size(116.dp)
                        .scale(logoScale.value)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(8.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.img_vakeeldesk_crest_sticker),
                            contentDescription = "VakeelDesk Logo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(20.dp))
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Vakeel",
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontFamily = FrauncesFontFamily,
                                fontSize = 38.sp
                            ),
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Desk",
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontFamily = FrauncesFontFamily,
                                fontSize = 38.sp
                            ),
                            fontWeight = FontWeight.Bold,
                            color = LuxuryGold
                        )
                    }

                    // Gold hairline rules flanking LEGAL & TAX SIMPLIFIED
                    Row(
                        modifier = Modifier.fillMaxWidth(0.86f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            thickness = 1.dp,
                            color = LuxuryGold.copy(alpha = 0.72f)
                        )
                        Text(
                            text = "LEGAL & TAX SIMPLIFIED",
                            style = MaterialTheme.typography.labelMedium.copy(
                                letterSpacing = 1.9.sp,
                                fontSize = 10.5.sp
                            ),
                            fontWeight = FontWeight.Bold,
                            color = LuxuryGoldChampagne
                        )
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            thickness = 1.dp,
                            color = LuxuryGold.copy(alpha = 0.72f)
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Built for Legal Partners. Free by Design.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.86f),
                        textAlign = TextAlign.Center
                    )
                }

                // Trust Stats Row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SplashTrustPill(Icons.Rounded.VerifiedUser, "11,512+ Adv")
                    SplashTrustPill(Icons.Rounded.Star, "239+ CA/CS")
                }

                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { progressAnim },
                    color = LuxuryGold,
                    trackColor = Color.White.copy(alpha = 0.16f),
                    modifier = Modifier
                        .width(164.dp)
                        .height(3.5.dp)
                        .clip(CircleShape)
                )
            }

            // Bottom Trust Attribution above wave
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Text(
                    text = "Powered By : Desire Kids Trust - 2018",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = LuxuryGoldChampagne.copy(alpha = 0.92f)
                )
                Text(
                    text = "Tap anywhere to continue",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = Color.White.copy(alpha = 0.56f)
                )
            }
        }
    }
}

@Composable
private fun SplashTrustPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = Color.White.copy(alpha = 0.10f),
        border = BorderStroke(0.9.dp, LuxuryGoldChampagne.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, tint = LuxuryGold, modifier = Modifier.size(13.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}
