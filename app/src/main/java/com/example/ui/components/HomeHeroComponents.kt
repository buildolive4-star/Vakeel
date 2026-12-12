package com.example.ui.components

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AccountRole
import com.example.data.ActiveSession
import com.example.data.AppPricingConfig
import com.example.data.LegalServiceItem
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryGoldDeep
import com.example.ui.theme.LuxuryGoldLight
import com.example.ui.theme.LuxuryNavyPrimary
import com.example.ui.theme.LuxuryNavySecondary
import com.example.ui.theme.LuxuryPinkGold
import com.example.ui.theme.LuxuryRoyalBlue
import com.example.ui.theme.LuxurySuccess
import com.example.ui.theme.LuxurySuccessGlow
import com.example.ui.theme.LuxuryViolet
import com.example.ui.theme.VakilAmber
import com.example.ui.theme.VakilCrimson
import com.example.ui.theme.VakilOnGold
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun LuxuryHomeHeader(
    session: ActiveSession?,
    roleLabel: String,
    activeNotificationCount: Int,
    phase: Float,
    pulse: Float,
    reducedMotion: Boolean,
    onOpenNotifications: () -> Unit,
    onOpenSearchShortcut: () -> Unit,
    onOpenAuthSwitch: () -> Unit,
    onGoToConsult: () -> Unit,
    onOpenMatchEnquiry: () -> Unit,
    onOpenTrackRequest: () -> Unit
) {
    val rad = phase * 2f * PI.toFloat()
    val stickerFloatY = if (reducedMotion) 0f else sin(rad) * 3.5f

    Column(modifier = Modifier.fillMaxWidth()) {
        // Bright Sky-Courthouse Hero matching 3rd mockup with 1st crest logo + 2nd advocate sticker
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFD6E9FF),
                            Color(0xFFECF4FF),
                            Color(0xFFF8FAFF)
                        )
                    )
                )
        ) {
            // Subtle courthouse architecture + sweeping blue & gold curve at bottom
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height

                // Soft sunlit courthouse column backdrop on right half
                val pediment = Path().apply {
                    moveTo(w * 0.42f, h * 0.46f)
                    lineTo(w * 0.68f, h * 0.30f)
                    lineTo(w * 0.96f, h * 0.46f)
                    close()
                }
                drawPath(pediment, color = Color(0xFFBBD3F2).copy(alpha = 0.35f))
                for (i in 0..5) {
                    val x = w * (0.45f + i * 0.085f)
                    drawRect(
                        color = Color(0xFFC5DAF5).copy(alpha = 0.42f),
                        topLeft = Offset(x, h * 0.47f),
                        size = Size(w * 0.036f, h * 0.44f)
                    )
                }

                // Soft glowing clouds at bottom left
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.85f), Color.Transparent)
                    ),
                    radius = w * 0.42f,
                    center = Offset(w * 0.22f, h * 0.78f)
                )

                // Sweeping Golden & Royal Navy swoosh wave along bottom edge
                val goldWave = Path().apply {
                    moveTo(0f, h * 0.90f)
                    cubicTo(w * 0.35f, h * 0.99f, w * 0.68f, h * 0.82f, w, h * 0.72f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(
                    path = goldWave,
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFFFDF5D7), LuxuryGoldLight.copy(alpha = 0.75f), LuxuryGoldDeep)
                    )
                )

                val navyWave = Path().apply {
                    moveTo(0f, h * 0.93f)
                    cubicTo(w * 0.36f, h * 1.01f, w * 0.70f, h * 0.85f, w, h * 0.76f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(
                    path = navyWave,
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFFF4F7FC), LuxuryRoyalBlue, LuxuryNavyPrimary)
                    )
                )

                val curveRim = Path().apply {
                    moveTo(w * 0.16f, h * 0.93f)
                    cubicTo(w * 0.45f, h * 0.99f, w * 0.72f, h * 0.84f, w, h * 0.74f)
                }
                drawPath(
                    path = curveRim,
                    brush = Brush.horizontalGradient(colors = listOf(LuxuryGoldLight, LuxuryGoldDeep)),
                    style = Stroke(width = 2.6.dp.toPx())
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Top Brand + Search + Notification Badge + Golden Google Pill Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_vakeeldesk_crest_sticker),
                            contentDescription = "VakeelDesk royal crest logo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(48.dp)
                        )
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Vakeel",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = LuxuryNavyPrimary
                                )
                                Text(
                                    text = " Desk",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = LuxuryGoldDeep
                                )
                            }
                            Text(
                                text = "Your Complete Legal & Tax Solution",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                fontWeight = FontWeight.SemiBold,
                                color = LuxuryNavySecondary.copy(alpha = 0.82f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.92f),
                            shadowElevation = 4.dp,
                            border = BorderStroke(1.dp, Color(0xFFDCE6F5)),
                            modifier = Modifier
                                .size(36.dp)
                                .luxuryBounceClick { onOpenSearchShortcut() }
                                .testTag("home_header_search_shortcut")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = "Quick search",
                                    tint = LuxuryNavyPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .luxuryBounceClick { onOpenNotifications() }
                                .testTag("home_notifications_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.92f),
                                shadowElevation = 4.dp,
                                border = BorderStroke(1.dp, Color(0xFFDCE6F5)),
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Notifications,
                                        contentDescription = "Notifications",
                                        tint = LuxuryNavyPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            if (activeNotificationCount > 0) {
                                Surface(
                                    shape = CircleShape,
                                    color = VakilCrimson,
                                    border = BorderStroke(1.dp, Color.White),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(17.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = activeNotificationCount.coerceAtMost(9).toString(),
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.Transparent,
                            border = BorderStroke(1.2.dp, LuxuryGoldDeep.copy(alpha = 0.65f)),
                            shadowElevation = 5.dp,
                            modifier = Modifier
                                .luxuryBounceClick { onOpenAuthSwitch() }
                                .testTag("home_account_chip")
                        ) {
                            Row(
                                modifier = Modifier
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(LuxuryGoldLight, LuxuryGold, Color(0xFFF5B700))
                                        )
                                    )
                                    .padding(horizontal = 9.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                if (session?.authProvider == "GOOGLE") {
                                    Surface(
                                        shape = CircleShape,
                                        color = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            GoogleGLogo(size = 12.dp)
                                        }
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (session?.role == AccountRole.GUEST.key) LuxuryNavyPrimary
                                                else LuxurySuccess
                                            )
                                    )
                                }
                                Text(
                                    text = roleLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = VakilOnGold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Hero Content Split: Headline + Consult Now CTA on Left, 2nd Advocate Sticker on Right
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1.08f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = LuxuryNavyPrimary, fontWeight = FontWeight.ExtraBold)) {
                                    append("Get Expert Legal\nSupport ")
                                }
                                withStyle(SpanStyle(color = LuxuryGoldDeep, fontWeight = FontWeight.ExtraBold)) {
                                    append("Anytime")
                                }
                            },
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 21.sp,
                                lineHeight = 26.sp
                            )
                        )
                        Text(
                            text = "Your Legal Matters,\nOur Priority",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = LuxuryNavySecondary.copy(alpha = 0.85f),
                            lineHeight = 19.sp
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.Transparent,
                            border = BorderStroke(1.2.dp, LuxuryGoldDeep.copy(alpha = 0.65f)),
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .luxuryBounceClick { onGoToConsult() }
                        ) {
                            Row(
                                modifier = Modifier
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(LuxuryGoldLight, LuxuryGold, Color(0xFFF5B700))
                                        )
                                    )
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Consult Now",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = VakilOnGold
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = VakilOnGold,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    // 2nd Sticker (Advocate holding Justice Scales & Gavel + Supreme Court)
                    Image(
                        painter = painterResource(id = R.drawable.img_vakeeldesk_advocate_sticker),
                        contentDescription = "Verified Advocate with Justice Scales and Gavel",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .weight(0.92f)
                            .height(172.dp)
                            .graphicsLayer { translationY = stickerFloatY }
                    )
                }
            }
        }

        // Floating Availability Pills Row straddling directly below hero curve
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, LuxurySuccess.copy(alpha = 0.30f)),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = LuxurySuccess,
                        modifier = Modifier.size(16.dp)
                    )
                    PulsingLiveDot(
                        coreColor = LuxurySuccess,
                        glowColor = LuxurySuccessGlow,
                        pulse = pulse,
                        size = 6.dp
                    )
                    Text(
                        text = "Advocates & CA/CS Experts Available",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xFFFFF8E1),
                border = BorderStroke(1.dp, LuxuryGoldDeep.copy(alpha = 0.45f)),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .luxuryBounceClick { onOpenMatchEnquiry() }
                    .testTag("home_10min_match_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = LuxuryGoldDeep,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "10-Min Expert",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = VakilOnGold
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .luxuryBounceClick { onOpenTrackRequest() }
                    .testTag("home_track_request_chip")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TrackChanges,
                        contentDescription = "Track request",
                        tint = LuxuryRoyalBlue,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "Track Case",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun QuickLegalActionsSection(
    courtMarriagePrice: Long,
    rentAgreementPrice: Long,
    challanPrice: Long,
    caCsCatalogCount: Int,
    directoryAdvocatesCount: Int,
    phase: Float,
    pulse: Float,
    reducedMotion: Boolean,
    onOpenCourtMarriage: () -> Unit,
    onOpenRentAgreement: () -> Unit,
    onOpenVehicleChallan: () -> Unit,
    onOpenCaCsCatalog: () -> Unit,
    onGoToDirectory: () -> Unit
) {
    val rad = phase * 2f * PI.toFloat()
    val float1 = if (reducedMotion) 0f else sin(rad) * 3.5f
    val float2 = if (reducedMotion) 0f else sin(rad + 1.8f) * 3.5f
    val float3 = if (reducedMotion) 0f else sin(rad + 3.4f) * 3.5f

    // Elevated white container matching 3rd mockup ("What do you need help with?" + 3 cards + 2 wide access cards)
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)),
        shadowElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.5.dp)
                            .height(38.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(LuxuryGold, LuxuryGoldDeep)
                                )
                            )
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "What do you need help with?",
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.5.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Professional legal solutions, just a tap away.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                JudgeGavel3DIcon(modifier = Modifier.size(38.dp))
            }

            // Top 3 Pastel-Glass 3D Service Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Pastel3DActionCard(
                    title = "Court\nMarriage",
                    priceLabel = formatInr(courtMarriagePrice),
                    bgGradient = listOf(Color(0xFFFFF4F7), Color(0xFFFFE5EE)),
                    borderColor = Color(0xFFF48FB1),
                    pillBorderColor = Color(0xFFF48FB1),
                    arrowCircleColor = Color(0xFFBE123C),
                    priceTextColor = Color(0xFF9F1239),
                    floatOffsetPx = float1,
                    onClick = onOpenCourtMarriage,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("top_btn_court_marriage")
                ) {
                    CourtMarriage3DIcon(modifier = Modifier.size(50.dp))
                }

                Pastel3DActionCard(
                    title = "Rent\nAgreement",
                    priceLabel = formatInr(rentAgreementPrice),
                    bgGradient = listOf(Color(0xFFF0F7FF), Color(0xFFDFEEFF)),
                    borderColor = Color(0xFF93C5FD),
                    pillBorderColor = Color(0xFF93C5FD),
                    arrowCircleColor = Color(0xFF1D4ED8),
                    priceTextColor = Color(0xFF1E40AF),
                    floatOffsetPx = float2,
                    onClick = onOpenRentAgreement,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("top_btn_rent_agreement")
                ) {
                    RentAgreement3DIcon(modifier = Modifier.size(50.dp))
                }

                Pastel3DActionCard(
                    title = "Vehicle /\nChallan",
                    priceLabel = formatInr(challanPrice),
                    bgGradient = listOf(Color(0xFFECFDF5), Color(0xFFD5FAEA)),
                    borderColor = Color(0xFF6EE7B7),
                    pillBorderColor = Color(0xFF6EE7B7),
                    arrowCircleColor = Color(0xFF047857),
                    priceTextColor = Color(0xFF065F46),
                    floatOffsetPx = float3,
                    onClick = onOpenVehicleChallan,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("top_btn_vehicle_challan")
                ) {
                    VehicleChallan3DIcon(modifier = Modifier.size(50.dp))
                }
            }

            // Bottom 2 Wide Glassmorphism Access Cards inside container
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.Transparent,
                    border = BorderStroke(
                        width = 1.dp,
                        color = LuxuryRoyalBlue.copy(alpha = 0.22f + 0.16f * pulse)
                    ),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .weight(1f)
                        .luxuryBounceClick { onOpenCaCsCatalog() }
                        .testTag("home_cacs_catalog_btn")
                ) {
                    Row(
                        modifier = Modifier
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xFFF3F4FF), Color(0xFFEAE8FF))
                                )
                            )
                            .padding(horizontal = 10.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        InstitutionalBuilding3DIcon(modifier = Modifier.size(34.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "CA / CS Services",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = LuxuryNavyPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${if (caCsCatalogCount > 0) caCsCatalogCount else 239}+ Tax & ROC Services",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = LuxuryNavySecondary.copy(alpha = 0.78f),
                                maxLines = 2,
                                lineHeight = 13.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(LuxuryViolet),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.Transparent,
                    border = BorderStroke(
                        width = 1.dp,
                        color = LuxuryGoldDeep.copy(alpha = 0.30f + 0.25f * pulse)
                    ),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .weight(1f)
                        .luxuryBounceClick { onGoToDirectory() }
                        .testTag("home_advocate_directory_btn")
                ) {
                    Row(
                        modifier = Modifier
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xFFFFFAF0), Color(0xFFFEF0D1))
                                )
                            )
                            .padding(horizontal = 10.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        JudgeGavel3DIcon(modifier = Modifier.size(34.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Advocate Services",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = LuxuryNavyPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${if (directoryAdvocatesCount > 0) directoryAdvocatesCount else 11512}+ Bar-enrolled",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = LuxuryNavySecondary.copy(alpha = 0.78f),
                                maxLines = 2,
                                lineHeight = 13.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(VakilAmber),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Pastel3DActionCard(
    title: String,
    priceLabel: String,
    bgGradient: List<Color>,
    borderColor: Color,
    pillBorderColor: Color,
    arrowCircleColor: Color,
    priceTextColor: Color,
    floatOffsetPx: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconContent: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = BorderStroke(1.2.dp, borderColor.copy(alpha = 0.75f)),
        shadowElevation = 4.dp,
        modifier = modifier.luxuryBounceClick { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(colors = bgGradient))
                .padding(horizontal = 6.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                modifier = Modifier.graphicsLayer { translationY = floatOffsetPx },
                contentAlignment = Alignment.Center
            ) {
                iconContent()
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                fontWeight = FontWeight.Bold,
                color = LuxuryNavyPrimary,
                textAlign = TextAlign.Center,
                lineHeight = 15.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.White.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, pillBorderColor.copy(alpha = 0.85f))
            ) {
                Row(
                    modifier = Modifier.padding(start = 7.dp, end = 4.dp, top = 3.dp, bottom = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "From $priceLabel",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        fontWeight = FontWeight.ExtraBold,
                        color = priceTextColor,
                        maxLines = 1
                    )
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(arrowCircleColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SmartSearchGlassBar(
    services: List<LegalServiceItem>,
    pulse: Float,
    externalExpandSignal: Int,
    onOpenService: (LegalServiceItem) -> Unit,
    onGoToServices: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var isFocused by remember { mutableStateOf(false) }
    var isExpanded by remember(externalExpandSignal) { mutableStateOf(externalExpandSignal > 0) }
    val recentSearches = remember { mutableStateListOf("Court Marriage", "Rent Agreement", "GST") }

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
                .orEmpty()
            if (spoken.isNotEmpty()) {
                query = spoken
                isExpanded = true
                if (!recentSearches.contains(spoken)) {
                    recentSearches.add(0, spoken)
                }
            }
        }
    }

    val borderColor by animateColorAsState(
        targetValue = if (isFocused || isExpanded) LuxuryGoldDeep else MaterialTheme.colorScheme.outlineVariant,
        label = "search_border"
    )

    val matchingServices = remember(query, services) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) emptyList()
        else services.filter {
            it.title.lowercase().contains(q) ||
                it.shortTitle.lowercase().contains(q) ||
                it.subtitle.lowercase().contains(q) ||
                it.category.label.lowercase().contains(q)
        }.take(4)
    }

    val suggestions = listOf("Court Marriage", "Rent Agreement", "Challan", "GST Registration", "Trademark", "Pvt Ltd")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(
                width = if (isFocused || isExpanded) 1.5.dp else 1.dp,
                color = borderColor
            ),
            shadowElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_search_bar")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search legal services",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .size(21.dp)
                        .graphicsLayer {
                            val s = 0.96f + 0.06f * pulse
                            scaleX = s
                            scaleY = s
                        }
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (query.isEmpty()) {
                        Text(
                            text = "Search legal services, advocate...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = {
                            query = it
                            isExpanded = true
                        },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { state ->
                                isFocused = state.isFocused
                                if (state.isFocused) isExpanded = true
                            }
                    )
                }

                if (query.isNotEmpty()) {
                    IconButton(
                        onClick = { query = "" },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Golden circular microphone button matching 3rd mockup
                Surface(
                    shape = CircleShape,
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, LuxuryGoldDeep.copy(alpha = 0.6f)),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .size(40.dp)
                        .luxuryBounceClick {
                            val speechIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak legal service name...")
                            }
                            val resolved = speechIntent.resolveActivity(context.packageManager)
                            if (resolved != null) {
                                runCatching { voiceLauncher.launch(speechIntent) }
                                    .onFailure { onShowMessage("Voice input unavailable on this device — type to search.") }
                            } else {
                                isExpanded = true
                                onShowMessage("Voice input unavailable on this emulator — tap a suggestion below.")
                            }
                        }
                ) {
                    Box(
                        modifier = Modifier.background(
                            Brush.verticalGradient(
                                colors = listOf(LuxuryGoldLight, LuxuryGold, Color(0xFFE6A100))
                            )
                        ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = "Voice search",
                            tint = VakilOnGold,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = isExpanded || query.isNotBlank(),
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (matchingServices.isNotEmpty()) {
                        Text(
                            text = "Matching Services",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        matchingServices.forEach { svc ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        if (!recentSearches.contains(svc.shortTitle)) {
                                            recentSearches.add(0, svc.shortTitle)
                                        }
                                        onOpenService(svc)
                                    }
                                    .padding(horizontal = 8.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = svc.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${svc.turnaroundLabel} • Starts ${formatInr(svc.startingPriceInr)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LuxurySuccess
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = "Quick Suggestions",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        suggestions.forEach { tag ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
                                modifier = Modifier.clickable { query = tag }
                            ) {
                                Text(
                                    text = tag,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    if (recentSearches.isNotEmpty()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Recent:",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            recentSearches.take(4).forEach { recent ->
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = LuxuryGold.copy(alpha = 0.16f),
                                    modifier = Modifier.clickable { query = recent }
                                ) {
                                    Text(
                                        text = recent,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = VakilOnGold,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { isExpanded = false }) {
                            Text("Close")
                        }
                        TextButton(onClick = onGoToServices) {
                            Text("Browse Full Catalog →", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ConsultationHeroBanner(
    pricingConfig: AppPricingConfig,
    phase: Float,
    pulse: Float,
    reducedMotion: Boolean,
    onGoToConsult: () -> Unit
) {
    val rad = phase * 2f * PI.toFloat()
    val swayDeg = if (reducedMotion) 0f else sin(rad) * 3.8f
    val floatY = if (reducedMotion) 0f else sin(rad + 0.8f) * 4.5f

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = LuxuryNavyPrimary,
        border = BorderStroke(
            width = 1.8.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    LuxuryGoldLight,
                    LuxuryGold,
                    LuxuryGoldDeep,
                    LuxuryGoldLight.copy(alpha = 0.7f)
                )
            )
        ),
        shadowElevation = 12.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_legal_1796998587767),
                contentDescription = "VakeelDesk verified legal and tax consultation banner",
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                LuxuryNavyPrimary.copy(alpha = 0.96f),
                                LuxuryNavySecondary.copy(alpha = 0.85f),
                                LuxuryNavyPrimary.copy(alpha = 0.60f)
                            )
                        )
                    )
            )
            HeroAtmosphericCanvas(
                phase = phase,
                pulse = pulse,
                modifier = Modifier.matchParentSize()
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = LuxuryNavySecondary.copy(alpha = 0.75f),
                            border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.65f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = LuxuryGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "BAR & ICAI VERIFIED\nDESK",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = LuxuryGoldLight,
                                    lineHeight = 12.sp
                                )
                            }
                        }

                        Text(
                            text = "Expert Legal\nSupport",
                            style = MaterialTheme.typography.headlineLarge.copy(fontSize = 24.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            lineHeight = 28.sp
                        )

                        Text(
                            text = "Confidential ADV, CA & CS guidance",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.82f)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .padding(start = 6.dp)
                            .graphicsLayer { translationY = floatY },
                        contentAlignment = Alignment.Center
                    ) {
                        GoldenJusticeScales3D(
                            modifier = Modifier.size(102.dp),
                            swayAngleDeg = swayDeg,
                            shieldGlowAlpha = 0.72f + 0.28f * pulse
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onGoToConsult,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LuxuryGold,
                            contentColor = VakilOnGold
                        ),
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1.1f)
                            .testTag("hero_audio_call_button")
                    ) {
                        Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Audio ${formatInr(pricingConfig.audioCallFeeInr)}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }

                    OutlinedButton(
                        onClick = onGoToConsult,
                        border = BorderStroke(1.2.dp, LuxuryGoldLight.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("hero_video_call_button")
                    ) {
                        Icon(Icons.Rounded.Videocam, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Video ${formatInr(pricingConfig.videoCallFeeInr)}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
