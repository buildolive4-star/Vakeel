package com.example.ui.components

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
    val stickerFloatY = if (reducedMotion) 0f else sin(rad) * 2.5f

    Column(modifier = Modifier.fillMaxWidth()) {
        // Ultra-compact Sky-Courthouse Hero matching 3rd mockup with 1st crest logo + 2nd advocate sticker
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
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height

                // Courthouse columns silhouette
                val pediment = Path().apply {
                    moveTo(w * 0.44f, h * 0.44f)
                    lineTo(w * 0.70f, h * 0.28f)
                    lineTo(w * 0.96f, h * 0.44f)
                    close()
                }
                drawPath(pediment, color = Color(0xFFBBD3F2).copy(alpha = 0.35f))
                for (i in 0..5) {
                    val x = w * (0.47f + i * 0.082f)
                    drawRect(
                        color = Color(0xFFC5DAF5).copy(alpha = 0.40f),
                        topLeft = Offset(x, h * 0.45f),
                        size = Size(w * 0.032f, h * 0.42f)
                    )
                }

                // Sweeping Golden & Royal Navy curve along bottom edge
                val goldWave = Path().apply {
                    moveTo(0f, h * 0.88f)
                    cubicTo(w * 0.35f, h * 0.99f, w * 0.68f, h * 0.80f, w, h * 0.68f)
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
                    moveTo(0f, h * 0.92f)
                    cubicTo(w * 0.36f, h * 1.01f, w * 0.70f, h * 0.83f, w, h * 0.73f)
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
                    moveTo(w * 0.14f, h * 0.92f)
                    cubicTo(w * 0.45f, h * 0.99f, w * 0.72f, h * 0.82f, w, h * 0.71f)
                }
                drawPath(
                    path = curveRim,
                    brush = Brush.horizontalGradient(colors = listOf(LuxuryGoldLight, LuxuryGoldDeep)),
                    style = Stroke(width = 2.2.dp.toPx())
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Compact Top Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_vakeeldesk_crest_sticker),
                            contentDescription = "VakeelDesk royal crest logo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(38.dp)
                        )
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Vakeel",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = LuxuryNavyPrimary
                                )
                                Text(
                                    text = " Desk",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = LuxuryGoldDeep
                                )
                            }
                            Text(
                                text = "Your Complete Legal & Tax Solution",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                                fontWeight = FontWeight.SemiBold,
                                color = LuxuryNavySecondary.copy(alpha = 0.80f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.94f),
                            shadowElevation = 3.dp,
                            border = BorderStroke(1.dp, Color(0xFFDCE6F5)),
                            modifier = Modifier
                                .size(32.dp)
                                .luxuryBounceClick { onOpenSearchShortcut() }
                                .testTag("home_header_search_shortcut")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = "Quick search",
                                    tint = LuxuryNavyPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .luxuryBounceClick { onOpenNotifications() }
                                .testTag("home_notifications_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.94f),
                                shadowElevation = 3.dp,
                                border = BorderStroke(1.dp, Color(0xFFDCE6F5)),
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Notifications,
                                        contentDescription = "Notifications",
                                        tint = LuxuryNavyPrimary,
                                        modifier = Modifier.size(16.dp)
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
                                        .size(15.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = activeNotificationCount.coerceAtMost(9).toString(),
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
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
                            border = BorderStroke(1.dp, LuxuryGoldDeep.copy(alpha = 0.65f)),
                            shadowElevation = 4.dp,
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
                                    .padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (session?.authProvider == "GOOGLE") {
                                    Surface(
                                        shape = CircleShape,
                                        color = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            GoogleGLogo(size = 11.dp)
                                        }
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (session?.role == AccountRole.GUEST.key) LuxuryNavyPrimary
                                                else LuxurySuccess
                                            )
                                    )
                                }
                                Text(
                                    text = roleLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = VakilOnGold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Compact Hero Split Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1.15f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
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
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 18.sp,
                                lineHeight = 21.sp
                            )
                        )
                        Text(
                            text = "Your Legal Matters, Our Priority",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = LuxuryNavySecondary.copy(alpha = 0.85f),
                            maxLines = 1
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.Transparent,
                            border = BorderStroke(1.dp, LuxuryGoldDeep.copy(alpha = 0.65f)),
                            shadowElevation = 4.dp,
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
                                    .padding(horizontal = 13.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Consult Now",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = VakilOnGold
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = VakilOnGold,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }

                    Image(
                        painter = painterResource(id = R.drawable.img_vakeeldesk_advocate_sticker),
                        contentDescription = "VakeelDesk Advocate Couple",
                        contentScale = ContentScale.Fit,
                        alignment = Alignment.BottomCenter,
                        modifier = Modifier
                            .weight(0.95f)
                            .height(114.dp)
                            .graphicsLayer { translationY = stickerFloatY }
                    )
                }
            }
        }

        // Compact 1-Line Availability Pills Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.9.dp, LuxurySuccess.copy(alpha = 0.30f)),
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = LuxurySuccess,
                        modifier = Modifier.size(13.dp)
                    )
                    PulsingLiveDot(
                        coreColor = LuxurySuccess,
                        glowColor = LuxurySuccessGlow,
                        pulse = pulse,
                        size = 5.dp
                    )
                    Text(
                        text = "Advocates & CA/CS Available",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xFFFFF8E1),
                border = BorderStroke(0.9.dp, LuxuryGoldDeep.copy(alpha = 0.45f)),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .luxuryBounceClick { onOpenMatchEnquiry() }
                    .testTag("home_10min_match_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = LuxuryGoldDeep,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "10-Min Expert",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        fontWeight = FontWeight.ExtraBold,
                        color = VakilOnGold
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .luxuryBounceClick { onOpenTrackRequest() }
                    .testTag("home_track_request_chip")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TrackChanges,
                        contentDescription = "Track request",
                        tint = LuxuryRoyalBlue,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "Track",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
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
    val float1 = if (reducedMotion) 0f else sin(rad) * 2.5f
    val float2 = if (reducedMotion) 0f else sin(rad + 1.8f) * 2.5f
    val float3 = if (reducedMotion) 0f else sin(rad + 3.4f) * 2.5f

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)),
        shadowElevation = 5.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(28.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Brush.verticalGradient(listOf(LuxuryGold, LuxuryGoldDeep)))
                    )
                    Column {
                        Text(
                            text = "What do you need help with?",
                            style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.5.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Professional legal solutions, just a tap away.",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
                Image(
                    painter = painterResource(id = R.drawable.img_sticker_advocate_gavel),
                    contentDescription = "Verified Legal Desk",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(34.dp)
                )
            }

            // 3 Compact Pastel 3D Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                    Image(
                        painter = painterResource(id = R.drawable.img_sticker_court_marriage),
                        contentDescription = "Court Marriage",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(44.dp)
                    )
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
                    Image(
                        painter = painterResource(id = R.drawable.img_sticker_rent_agreement),
                        contentDescription = "Rent Agreement",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(44.dp)
                    )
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
                    Image(
                        painter = painterResource(id = R.drawable.img_sticker_vehicle_challan),
                        contentDescription = "Vehicle Challan",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(44.dp)
                    )
                }
            }

            // 2 Compact Wide Access Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, LuxuryRoyalBlue.copy(alpha = 0.22f + 0.16f * pulse)),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .weight(1f)
                        .luxuryBounceClick { onOpenCaCsCatalog() }
                        .testTag("home_cacs_catalog_btn")
                ) {
                    Row(
                        modifier = Modifier
                            .background(Brush.horizontalGradient(listOf(Color(0xFFF3F4FF), Color(0xFFEAE8FF))))
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_sticker_cacs_tax),
                            contentDescription = "CA CS Services",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(34.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "CA / CS Services",
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                                fontWeight = FontWeight.ExtraBold,
                                color = LuxuryNavyPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${if (caCsCatalogCount > 0) caCsCatalogCount else 239}+ Tax & ROC",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                color = LuxuryNavySecondary.copy(alpha = 0.78f),
                                maxLines = 1
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(19.dp)
                                .clip(CircleShape)
                                .background(LuxuryViolet),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, LuxuryGoldDeep.copy(alpha = 0.30f + 0.25f * pulse)),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .weight(1f)
                        .luxuryBounceClick { onGoToDirectory() }
                        .testTag("home_advocate_directory_btn")
                ) {
                    Row(
                        modifier = Modifier
                            .background(Brush.horizontalGradient(listOf(Color(0xFFFFFAF0), Color(0xFFFEF0D1))))
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_sticker_advocate_gavel),
                            contentDescription = "Advocate Services",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(34.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Advocate Services",
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                                fontWeight = FontWeight.ExtraBold,
                                color = LuxuryNavyPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${if (directoryAdvocatesCount > 0) directoryAdvocatesCount else 11512}+ Bar-enrolled",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                color = LuxuryNavySecondary.copy(alpha = 0.78f),
                                maxLines = 1
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(19.dp)
                                .clip(CircleShape)
                                .background(VakilAmber),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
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
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        border = BorderStroke(1.1.dp, borderColor.copy(alpha = 0.75f)),
        shadowElevation = 3.dp,
        modifier = modifier.luxuryBounceClick { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(colors = bgGradient))
                .padding(horizontal = 5.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier.graphicsLayer { translationY = floatOffsetPx },
                contentAlignment = Alignment.Center
            ) {
                iconContent()
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                fontWeight = FontWeight.Bold,
                color = LuxuryNavyPrimary,
                textAlign = TextAlign.Center,
                lineHeight = 13.5.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.White.copy(alpha = 0.94f),
                border = BorderStroke(0.9.dp, pillBorderColor.copy(alpha = 0.85f))
            ) {
                Row(
                    modifier = Modifier.padding(start = 6.dp, end = 3.dp, top = 2.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = priceLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        fontWeight = FontWeight.ExtraBold,
                        color = priceTextColor,
                        maxLines = 1
                    )
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(arrowCircleColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CompactSearchPill(
    pulse: Float,
    onOpenSearchSheet: () -> Unit,
    onVoiceSearchClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 5.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .luxuryBounceClick { onOpenSearchSheet() }
            .testTag("home_search_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 5.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "Search legal services",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(18.dp)
                    .graphicsLayer {
                        val s = 0.96f + 0.05f * pulse
                        scaleX = s
                        scaleY = s
                    }
            )
            Text(
                text = "Search legal services, advocate, GST, rent...",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Surface(
                shape = CircleShape,
                color = Color.Transparent,
                border = BorderStroke(1.dp, LuxuryGoldDeep.copy(alpha = 0.6f)),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .size(32.dp)
                    .luxuryBounceClick { onVoiceSearchClick() }
            ) {
                Box(
                    modifier = Modifier.background(
                        Brush.verticalGradient(listOf(LuxuryGoldLight, LuxuryGold, Color(0xFFE6A100)))
                    ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = "Voice search",
                        tint = VakilOnGold,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartSearchModalSheet(
    services: List<LegalServiceItem>,
    initialVoiceTrigger: Boolean,
    onOpenService: (LegalServiceItem) -> Unit,
    onGoToServices: () -> Unit,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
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
                if (!recentSearches.contains(spoken)) recentSearches.add(0, spoken)
            }
        }
    }

    fun launchVoice() {
        val speechIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak legal service name...")
        }
        if (speechIntent.resolveActivity(context.packageManager) != null) {
            runCatching { voiceLauncher.launch(speechIntent) }
                .onFailure { onShowMessage("Voice input unavailable on this device — type to search.") }
        } else {
            onShowMessage("Voice input unavailable on this emulator — tap a suggestion below.")
        }
    }

    androidx.compose.runtime.LaunchedEffect(initialVoiceTrigger) {
        if (initialVoiceTrigger) launchVoice()
    }

    val matchingServices = remember(query, services) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) services.take(5)
        else services.filter {
            it.title.lowercase().contains(q) ||
                it.shortTitle.lowercase().contains(q) ||
                it.subtitle.lowercase().contains(q) ||
                it.category.label.lowercase().contains(q)
        }.take(6)
    }

    val suggestions = listOf("Court Marriage", "Rent Agreement", "Challan", "GST Registration", "Trademark", "Pvt Ltd")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Smart Legal Search",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold
            )

            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                border = BorderStroke(1.2.dp, LuxuryGoldDeep.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (query.isEmpty()) {
                            Text(
                                text = "Search Court Marriage, Rent, GST, Bail...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear", modifier = Modifier.size(17.dp))
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = LuxuryGold,
                        modifier = Modifier
                            .size(36.dp)
                            .clickable { launchVoice() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Mic, contentDescription = "Speak", tint = VakilOnGold, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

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
                    Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    recentSearches.take(4).forEach { recent ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = LuxuryGold.copy(alpha = 0.18f),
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

            HorizontalDivider()

            matchingServices.forEach { svc ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            if (!recentSearches.contains(svc.shortTitle)) recentSearches.add(0, svc.shortTitle)
                            onDismiss()
                            onOpenService(svc)
                        }
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(svc.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${svc.turnaroundLabel} • Starts ${formatInr(svc.startingPriceInr)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = LuxurySuccess
                        )
                    }
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            }

            TextButton(
                onClick = {
                    onDismiss()
                    onGoToServices()
                },
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("Browse All Services →", fontWeight = FontWeight.Bold)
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
    val floatY = if (reducedMotion) 0f else sin(rad + 0.8f) * 3.5f

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = LuxuryNavyPrimary,
        border = BorderStroke(
            width = 1.6.dp,
            brush = Brush.linearGradient(
                colors = listOf(LuxuryGoldLight, LuxuryGold, LuxuryGoldDeep, LuxuryGoldLight.copy(alpha = 0.7f))
            )
        ),
        shadowElevation = 8.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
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
                                LuxuryNavySecondary.copy(alpha = 0.86f),
                                LuxuryNavyPrimary.copy(alpha = 0.62f)
                            )
                        )
                    )
            )
            HeroAtmosphericCanvas(
                phase = phase,
                pulse = pulse,
                modifier = Modifier.matchParentSize()
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = LuxuryNavySecondary.copy(alpha = 0.80f),
                        border = BorderStroke(0.9.dp, LuxuryGold.copy(alpha = 0.65f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = LuxuryGold,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "BAR & ICAI VERIFIED DESK",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                fontWeight = FontWeight.ExtraBold,
                                color = LuxuryGoldLight
                            )
                        }
                    }

                    Text(
                        text = "Expert Legal Support",
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = onGoToConsult,
                            colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold, contentColor = VakilOnGold),
                            shape = RoundedCornerShape(50),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .height(34.dp)
                                .testTag("hero_audio_call_button")
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Audio ${formatInr(pricingConfig.audioCallFeeInr)}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                        }

                        OutlinedButton(
                            onClick = onGoToConsult,
                            border = BorderStroke(1.dp, LuxuryGoldLight.copy(alpha = 0.72f)),
                            shape = RoundedCornerShape(50),
                            contentPadding = PaddingValues(horizontal = 11.dp, vertical = 6.dp),
                            modifier = Modifier
                                .height(34.dp)
                                .testTag("hero_video_call_button")
                        ) {
                            Icon(Icons.Rounded.Videocam, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Video ${formatInr(pricingConfig.videoCallFeeInr)}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .padding(start = 6.dp)
                        .graphicsLayer { translationY = floatY },
                    contentAlignment = Alignment.Center
                ) {
                    GoldenJusticeScales3D(
                        modifier = Modifier.size(72.dp),
                        swayAngleDeg = swayDeg,
                        shieldGlowAlpha = 0.75f + 0.25f * pulse
                    )
                }
            }
        }
    }
}
