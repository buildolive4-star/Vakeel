package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.LuxuryBorderSubtle
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryGoldChampagne
import com.example.ui.theme.LuxuryNavyObsidian
import com.example.ui.theme.LuxuryNavyPrimary
import com.example.ui.theme.LuxuryNavyRoyal
import com.example.ui.theme.LuxuryNavySecondary
import com.example.ui.theme.VakilCrimson

@Composable
fun BciDisclaimerGateScreen(
    onAgree: () -> Unit
) {
    // Prevent hardware Back press from bypassing mandatory Bar Council of India confirmation
    BackHandler(enabled = true) { }

    val cardAlpha = remember { Animatable(0f) }
    val cardScale = remember { Animatable(0.95f) }

    LaunchedEffect(Unit) {
        cardAlpha.animateTo(1f, tween(320, easing = FastOutSlowInEasing))
        cardScale.animateTo(1f, tween(340, easing = FastOutSlowInEasing))
    }

    val acknowledgmentPoints = remember {
        listOf(
            "There has been no advertisement, personal communication, solicitation, invitation or inducement of any sort whatsoever from us or any of our members to solicit any work through this platform;",
            "You wish to gain more information about us for your own information and use;",
            "The information about us is provided to you on your specific request and any information obtained or materials downloaded from this app is completely at your own volition and any transmission, receipt or use of this app does not create any lawyer-client relationship; and that",
            "We are not liable for any consequence of any action taken by you relying on the material / information provided on this platform."
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        LuxuryNavyObsidian,
                        LuxuryNavyPrimary,
                        LuxuryNavyRoyal,
                        LuxuryNavyObsidian
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 18.dp)
            .testTag("bci_disclaimer_gate_screen"),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFFFFFDF9),
            border = BorderStroke(1.3.dp, LuxuryGold.copy(alpha = 0.78f)),
            shadowElevation = 20.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 540.dp)
                .alpha(cardAlpha.value)
                .graphicsLayer {
                    scaleX = cardScale.value
                    scaleY = cardScale.value
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header Brand + BCI Title
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = LuxuryNavyPrimary,
                        border = BorderStroke(1.dp, LuxuryGold),
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(5.dp)) {
                            Image(
                                painter = painterResource(id = R.drawable.img_vakeeldesk_crest_sticker),
                                contentDescription = "VakeelDesk Logo",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(10.dp))
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Disclaimer & Confirmation",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = FrauncesFontFamily,
                                fontSize = 20.sp
                            ),
                            fontWeight = FontWeight.Bold,
                            color = VakilCrimson
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Gavel,
                                contentDescription = null,
                                tint = LuxuryNavyPrimary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Bar Council of India Notice • First-Time Entry",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                fontWeight = FontWeight.SemiBold,
                                color = LuxuryNavySecondary
                            )
                        }
                    }
                }

                HorizontalDivider(color = LuxuryBorderSubtle)

                // Scrollable BCI Disclaimer Content
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "As per the rules of the Bar Council of India, we are not permitted to solicit work and advertise. By clicking on the \"I AGREE\" button below, you acknowledge the following:",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 13.5.sp,
                            lineHeight = 20.sp
                        ),
                        fontWeight = FontWeight.Medium,
                        color = LuxuryNavyObsidian
                    )

                    acknowledgmentPoints.forEach { point ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "•",
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp),
                                fontWeight = FontWeight.Bold,
                                color = LuxuryNavyPrimary
                            )
                            Text(
                                text = point,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp
                                ),
                                color = LuxuryNavySecondary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Independent legal advice advisory box
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFFF8E6),
                        border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = LuxuryNavyPrimary,
                                modifier = Modifier
                                    .padding(top = 1.dp)
                                    .size(16.dp)
                            )
                            Text(
                                text = "If you have any legal issues, you, in all cases, must seek independent legal advice.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 12.5.sp,
                                    lineHeight = 18.sp
                                ),
                                fontWeight = FontWeight.SemiBold,
                                color = LuxuryNavyObsidian,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                // ONLY I AGREE button (no Disagree / Skip option)
                Button(
                    onClick = onAgree,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LuxuryNavyPrimary,
                        contentColor = LuxuryGoldChampagne
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("bci_disclaimer_agree_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = LuxuryGold,
                        modifier = Modifier.size(19.dp)
                    )
                    Text(
                        text = "  I AGREE",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 15.sp,
                            letterSpacing = 0.8.sp
                        ),
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}
