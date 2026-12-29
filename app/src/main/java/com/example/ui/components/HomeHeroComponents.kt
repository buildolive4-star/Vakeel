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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AccountRole
import com.example.data.ActiveSession
import com.example.data.AppContentConfig
import com.example.data.AppPricingConfig
import com.example.data.LegalServiceItem
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.LuxuryBorderSubtle
import com.example.ui.theme.LuxuryGlassSurface
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryGoldBurnished
import com.example.ui.theme.LuxuryGoldChampagne
import com.example.ui.theme.LuxuryGoldDeep
import com.example.ui.theme.LuxuryGoldLight
import com.example.ui.theme.LuxuryNavyObsidian
import com.example.ui.theme.LuxuryNavyPrimary
import com.example.ui.theme.LuxuryNavyRoyal
import com.example.ui.theme.LuxuryNavySecondary
import com.example.ui.theme.LuxuryPearlMid
import com.example.ui.theme.LuxuryPearlTop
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
    onOpenTrackRequest: () -> Unit,
    onOpenEmergencyHelp: () -> Unit = {},
    contentConfig: AppContentConfig = AppContentConfig()
) {
    val rad = phase * 2f * PI.toFloat()
    val stickerFloatY = if (reducedMotion) 0f else sin(rad) * 2.4f

    Column(modifier = Modifier.fillMaxWidth()) {
        // Sovereign Pearl-Sapphire Hero with studio rim light behind Advocate Couple & royal gold-navy wave
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            LuxuryPearlTop,
                            LuxuryPearlMid,
                            Color(0xFFF8FAFF)
                        )
                    )
                )
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height

                // Warm champagne studio halo behind the Advocate Couple on the right
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            LuxuryGoldChampagne.copy(alpha = 0.44f * (0.85f + 0.15f * pulse)),
                            Color(0xFFD2E5FF).copy(alpha = 0.28f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.77f, h * 0.54f),
                        radius = w * 0.36f
                    ),
                    center = Offset(w * 0.77f, h * 0.54f),
                    radius = w * 0.36f
                )

                // Architectural Courthouse pediment & fluted columns watermark
                val pediment = Path().apply {
                    moveTo(w * 0.44f, h * 0.44f)
                    lineTo(w * 0.71f, h * 0.25f)
                    lineTo(w * 0.98f, h * 0.44f)
                    close()
                }
                drawPath(pediment, color = Color(0xFFB3CEF0).copy(alpha = 0.30f))
                drawPath(
                    path = pediment,
                    color = LuxuryGoldDeep.copy(alpha = 0.22f),
                    style = Stroke(width = 1.dp.toPx())
                )
                for (i in 0..5) {
                    val x = w * (0.47f + i * 0.084f)
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFBED5F3).copy(alpha = 0.42f),
                                Color(0xFFD8E7FA).copy(alpha = 0.14f)
                            )
                        ),
                        topLeft = Offset(x, h * 0.45f),
                        size = Size(w * 0.030f, h * 0.42f)
                    )
                }

                // Sweeping Champagne Gold & Royal Obsidian-Navy sculptural wave along base
                val goldWave = Path().apply {
                    moveTo(0f, h * 0.87f)
                    cubicTo(w * 0.34f, h * 0.99f, w * 0.67f, h * 0.79f, w, h * 0.66f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(
                    path = goldWave,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFFFEF7DE),
                            LuxuryGoldChampagne.copy(alpha = 0.85f),
                            LuxuryGoldDeep
                        )
                    )
                )

                val navyWave = Path().apply {
                    moveTo(0f, h * 0.91f)
                    cubicTo(w * 0.36f, h * 1.01f, w * 0.70f, h * 0.83f, w, h * 0.72f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(
                    path = navyWave,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFFF4F7FC),
                            LuxuryNavyRoyal,
                            LuxuryNavyObsidian
                        )
                    )
                )

                val curveRim = Path().apply {
                    moveTo(w * 0.10f, h * 0.91f)
                    cubicTo(w * 0.44f, h * 0.99f, w * 0.72f, h * 0.82f, w, h * 0.70f)
                }
                drawPath(
                    path = curveRim,
                    brush = Brush.horizontalGradient(
                        colors = listOf(LuxuryGoldChampagne, LuxuryGold, LuxuryGoldBurnished)
                    ),
                    style = Stroke(width = 2.4.dp.toPx())
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Frosted Sovereign Glass Top Command Bar
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = LuxuryGlassSurface.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.92f)),
                    shadowElevation = 5.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFFFFDF7),
                                border = BorderStroke(1.2.dp, LuxuryGold.copy(alpha = 0.88f)),
                                shadowElevation = 3.dp,
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(2.dp)) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_vakeeldesk_crest_sticker),
                                        contentDescription = "VakeelDesk royal crest logo",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                            }
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Vakeel",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = FrauncesFontFamily,
                                            fontSize = 17.sp,
                                            letterSpacing = (-0.3).sp
                                        ),
                                        fontWeight = FontWeight.Bold,
                                        color = LuxuryNavyObsidian
                                    )
                                    Text(
                                        text = "Desk",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = FrauncesFontFamily,
                                            fontSize = 17.sp,
                                            letterSpacing = (-0.3).sp
                                        ),
                                        fontWeight = FontWeight.Bold,
                                        color = LuxuryGoldBurnished
                                    )
                                }
                                Text(
                                    text = "LEGAL & TAX SIMPLIFIED",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 8.sp,
                                        letterSpacing = 0.9.sp
                                    ),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = LuxuryNavySecondary.copy(alpha = 0.70f),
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
                                color = Color(0xFFF2F6FD),
                                border = BorderStroke(1.dp, LuxuryBorderSubtle),
                                modifier = Modifier
                                    .size(34.dp)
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
                                    .size(36.dp)
                                    .luxuryBounceClick { onOpenNotifications() }
                                    .testTag("home_notifications_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFFF2F6FD),
                                    border = BorderStroke(1.dp, LuxuryBorderSubtle),
                                    modifier = Modifier.size(34.dp)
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
                                        border = BorderStroke(1.2.dp, Color.White),
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(16.dp)
                                            .graphicsLayer {
                                                val s = 0.94f + 0.10f * pulse
                                                scaleX = s
                                                scaleY = s
                                            }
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
                                border = BorderStroke(1.dp, LuxuryGoldDeep.copy(alpha = 0.72f)),
                                shadowElevation = 3.dp,
                                modifier = Modifier
                                    .luxuryBounceClick { onOpenAuthSwitch() }
                                    .testTag("home_account_chip")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(LuxuryGoldChampagne, LuxuryGold, Color(0xFFF2B200))
                                            )
                                        )
                                        .padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    val chipText = when {
                                        session?.role == AccountRole.GUEST.key -> "Sign In"
                                        session?.role == AccountRole.ADMIN.key -> "Admin"
                                        session?.role == AccountRole.CO_ADMIN.key -> "Co-Admin"
                                        session?.role == AccountRole.PROFESSIONAL.key -> "ADV/CA/CS"
                                        else -> "Hi, $roleLabel"
                                    }
                                    Surface(
                                        shape = CircleShape,
                                        color = LuxuryNavyObsidian.copy(alpha = 0.14f),
                                        modifier = Modifier.size(18.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.Person,
                                                contentDescription = "Account",
                                                tint = VakilOnGold,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = chipText,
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
                }

                // Editorial Sovereign Hero Split Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1.16f),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(
                                    SpanStyle(
                                        fontFamily = FrauncesFontFamily,
                                        color = LuxuryNavyObsidian,
                                        fontWeight = FontWeight.Bold
                                    )
                                ) {
                                    append(contentConfig.heroHeadline.ifBlank { "Get Expert Legal\nSupport" })
                                    if (contentConfig.heroHighlightWord.isNotBlank()) append(" ")
                                }
                                if (contentConfig.heroHighlightWord.isNotBlank()) {
                                    withStyle(
                                        SpanStyle(
                                            fontFamily = FrauncesFontFamily,
                                            color = LuxuryGoldBurnished,
                                            fontWeight = FontWeight.Bold
                                        )
                                    ) {
                                        append(contentConfig.heroHighlightWord)
                                    }
                                }
                            },
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 19.sp,
                                lineHeight = 23.sp,
                                letterSpacing = (-0.3).sp
                            ),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = contentConfig.heroSubtitle.ifBlank { "4.9★ Rated • Verified Advocates, CA & CS" },
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            fontWeight = FontWeight.SemiBold,
                            color = LuxuryNavySecondary.copy(alpha = 0.84f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.Transparent,
                            border = BorderStroke(1.2.dp, LuxuryGoldBurnished.copy(alpha = 0.72f)),
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .clip(RoundedCornerShape(50))
                                .luxuryBounceClick { onGoToConsult() }
                        ) {
                            Row(
                                modifier = Modifier
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(LuxuryNavyObsidian, LuxuryNavyPrimary, LuxuryNavyRoyal)
                                        )
                                    )
                                    .luxurySheenSweep(
                                        phase = phase,
                                        reducedMotion = reducedMotion,
                                        sheenColor = LuxuryGoldChampagne,
                                        alpha = 0.26f
                                    )
                                    .padding(horizontal = 14.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = "Consult Now",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = LuxuryGoldChampagne
                                )
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(LuxuryGold),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        tint = VakilOnGold,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                    }

                    Image(
                        painter = painterResource(id = R.drawable.img_vakeeldesk_advocate_sticker),
                        contentDescription = "VakeelDesk Advocate Couple",
                        contentScale = ContentScale.Fit,
                        alignment = Alignment.BottomCenter,
                        modifier = Modifier
                            .weight(0.96f)
                            .height(122.dp)
                            .graphicsLayer { translationY = stickerFloatY }
                    )
                }
            }
        }

        // Full-Width 3-Pill Availability & Live Action Ribbon
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = LuxuryGlassSurface,
                border = BorderStroke(1.dp, LuxurySuccess.copy(alpha = 0.36f)),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .weight(0.95f)
                    .height(38.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    PulsingLiveDot(
                        coreColor = LuxurySuccess,
                        glowColor = LuxurySuccessGlow,
                        pulse = pulse,
                        size = 6.dp
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Experts Live",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        fontWeight = FontWeight.Bold,
                        color = LuxuryNavyObsidian,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = Color.Transparent,
                border = BorderStroke(1.dp, VakilCrimson.copy(alpha = 0.65f)),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .weight(1.15f)
                    .height(38.dp)
                    .luxuryBounceClick { onOpenEmergencyHelp() }
                    .testTag("home_emergency_sos_chip")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(Color(0xFF991B1B), VakilCrimson)))
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Emergency,
                        contentDescription = "Emergency Legal Help and Government Helplines",
                        tint = LuxuryGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "SOS & Emergency",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = LuxuryGlassSurface,
                border = BorderStroke(1.dp, LuxuryRoyalBlue.copy(alpha = 0.30f)),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .weight(0.90f)
                    .height(38.dp)
                    .luxuryBounceClick { onOpenTrackRequest() }
                    .testTag("home_track_request_chip")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TrackChanges,
                        contentDescription = "Track request",
                        tint = LuxuryRoyalBlue,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Track SRN",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        fontWeight = FontWeight.Bold,
                        color = LuxuryNavyPrimary,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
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
    propertyRegistrationPrice: Long = 499L,
    caCsCatalogCount: Int,
    directoryAdvocatesCount: Int,
    phase: Float,
    pulse: Float,
    reducedMotion: Boolean,
    onOpenCourtMarriage: () -> Unit,
    onOpenRentAgreement: () -> Unit,
    onOpenVehicleChallan: () -> Unit,
    onOpenPropertyRegistration: () -> Unit = {},
    onOpenPropertyVerification: () -> Unit = {},
    onOpenCaCsCatalog: () -> Unit,
    onGoToDirectory: () -> Unit,
    contentConfig: AppContentConfig = AppContentConfig()
) {
    val rad = phase * 2f * PI.toFloat()
    val float1 = if (reducedMotion) 0f else sin(rad) * 2.4f
    val float2 = if (reducedMotion) 0f else sin(rad + 1.8f) * 2.4f
    val float3 = if (reducedMotion) 0f else sin(rad + 3.4f) * 2.4f
    val float4 = if (reducedMotion) 0f else sin(rad + 4.8f) * 2.4f

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = LuxuryGlassSurface,
        border = BorderStroke(1.dp, LuxuryBorderSubtle.copy(alpha = 0.9f)),
        shadowElevation = 7.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .luxuryTopSpecularRim(cornerRadius = 24.dp)
                .padding(11.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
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
                            .width(3.5.dp)
                            .height(30.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Brush.verticalGradient(listOf(LuxuryGoldChampagne, LuxuryGold, LuxuryGoldBurnished)))
                    )
                    Column {
                        Text(
                            text = contentConfig.servicesHubTitle.ifBlank { "What do you need help with?" },
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = FrauncesFontFamily,
                                fontSize = 15.5.sp
                            ),
                            fontWeight = FontWeight.Bold,
                            color = LuxuryNavyObsidian
                        )
                        Text(
                            text = contentConfig.servicesHubSubtitle.ifBlank { "Instant court, property & compliance desk" },
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFFF8E6),
                    border = BorderStroke(0.9.dp, LuxuryGold.copy(alpha = 0.55f))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_sticker_advocate_gavel),
                        contentDescription = "Verified Legal Desk",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .padding(4.dp)
                            .size(28.dp)
                    )
                }
            }

            // 4 Elevated 3D Glassmorphic Flagship Action Cards (matching user Home sample)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Pastel3DActionCard(
                    title = "Court\nMarriage",
                    priceLabel = formatInr(courtMarriagePrice),
                    bgGradient = listOf(Color(0xFFFFF6F9), Color(0xFFFFE6F0)),
                    glowColor = Color(0xFFF43F5E),
                    borderColor = Color(0xFFF9A8D4),
                    badgeBg = Color(0xFF9F1239),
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
                        modifier = Modifier.size(32.dp)
                    )
                }

                Pastel3DActionCard(
                    title = "Rent\nAgreement",
                    priceLabel = formatInr(rentAgreementPrice),
                    bgGradient = listOf(Color(0xFFF2F8FF), Color(0xFFDEECFF)),
                    glowColor = Color(0xFF2563EB),
                    borderColor = Color(0xFF93C5FD),
                    badgeBg = Color(0xFF1E3A8A),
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
                        modifier = Modifier.size(32.dp)
                    )
                }

                Pastel3DActionCard(
                    title = "Pay\nChallan",
                    priceLabel = formatInr(challanPrice),
                    bgGradient = listOf(Color(0xFFEEFDF6), Color(0xFFD2F9E6)),
                    glowColor = Color(0xFF059669),
                    borderColor = Color(0xFF6EE7B7),
                    badgeBg = Color(0xFF065F46),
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
                        modifier = Modifier.size(32.dp)
                    )
                }

                Pastel3DActionCard(
                    title = "Property\nReg.",
                    priceLabel = formatInr(propertyRegistrationPrice),
                    bgGradient = listOf(Color(0xFFF2F6FF), Color(0xFFDBEAFE)),
                    glowColor = Color(0xFF1D4ED8),
                    borderColor = Color(0xFF93C5FD),
                    badgeBg = Color(0xFF1E3A8A),
                    floatOffsetPx = float4,
                    onClick = onOpenPropertyRegistration,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("top_btn_property_registration")
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_sticker_rent_agreement),
                        contentDescription = "Property Registration",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            // 2 Non-Truncating Executive Access Cards (Tax & ROC + Verified Advocates)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, LuxuryViolet.copy(alpha = 0.28f + 0.16f * pulse)),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .weight(1f)
                        .luxuryBounceClick { onOpenCaCsCatalog() }
                        .testTag("home_cacs_catalog_btn")
                ) {
                    Row(
                        modifier = Modifier
                            .background(Brush.horizontalGradient(listOf(Color(0xFFF5F4FF), Color(0xFFE8E6FF))))
                            .luxuryTopSpecularRim(cornerRadius = 16.dp)
                            .padding(horizontal = 9.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_sticker_cacs_tax),
                            contentDescription = "CA CS Services",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(24.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Tax & ROC",
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                                fontWeight = FontWeight.ExtraBold,
                                color = LuxuryNavyObsidian,
                                maxLines = 1,
                                softWrap = false
                            )
                            Text(
                                text = "${if (caCsCatalogCount > 0) caCsCatalogCount else 239}+ CA / CS",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                fontWeight = FontWeight.SemiBold,
                                color = LuxuryViolet,
                                maxLines = 1
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(18.dp)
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
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, LuxuryGoldDeep.copy(alpha = 0.36f + 0.24f * pulse)),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .weight(1f)
                        .luxuryBounceClick { onGoToDirectory() }
                        .testTag("home_advocate_directory_btn")
                ) {
                    Row(
                        modifier = Modifier
                            .background(Brush.horizontalGradient(listOf(Color(0xFFFFFBF0), Color(0xFFFEEDCB))))
                            .luxuryTopSpecularRim(cornerRadius = 16.dp)
                            .padding(horizontal = 9.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_sticker_advocate_gavel),
                            contentDescription = "Advocate Services",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(24.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Advocates",
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                                fontWeight = FontWeight.ExtraBold,
                                color = LuxuryNavyObsidian,
                                maxLines = 1,
                                softWrap = false
                            )
                            Text(
                                text = "${if (directoryAdvocatesCount > 0) directoryAdvocatesCount else 11512}+ Verified",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                fontWeight = FontWeight.SemiBold,
                                color = LuxuryGoldBurnished,
                                maxLines = 1
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(18.dp)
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

            // Bottom PAN INDIA Property Verification Highlighted Action Bar
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.Transparent,
                border = BorderStroke(1.4.dp, LuxuryGold),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .luxuryBounceClick { onOpenPropertyVerification() }
                    .testTag("home_property_verification_btn")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(Color(0xFF0A2E73), Color(0xFF1D4ED8), Color(0xFF0F4C81))))
                        .padding(horizontal = 12.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(LuxuryGold),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = "PAN INDIA Property Verification",
                            tint = VakilOnGold,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "PAN INDIA Property Verification",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "83 Official Portals • Land Records, Registry & RERA",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                            fontWeight = FontWeight.SemiBold,
                            color = LuxuryGoldChampagne,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(LuxuryGold),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = VakilOnGold,
                            modifier = Modifier.size(16.dp)
                        )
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
    glowColor: Color,
    borderColor: Color,
    badgeBg: Color,
    floatOffsetPx: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconContent: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        border = BorderStroke(1.1.dp, borderColor.copy(alpha = 0.80f)),
        shadowElevation = 4.dp,
        modifier = modifier.luxuryBounceClick { onClick() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(colors = bgGradient))
                .luxuryTopSpecularRim(cornerRadius = 18.dp)
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            glowColor.copy(alpha = 0.16f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.28f),
                        radius = size.width * 0.55f
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.28f),
                    radius = size.width * 0.55f
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 3.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier.graphicsLayer { translationY = floatOffsetPx },
                    contentAlignment = Alignment.Center
                ) {
                    iconContent()
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                    fontWeight = FontWeight.ExtraBold,
                    color = LuxuryNavyObsidian,
                    textAlign = TextAlign.Center,
                    lineHeight = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = badgeBg,
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.padding(start = 5.dp, end = 2.dp, top = 2.5.dp, bottom = 2.5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Text(
                            text = priceLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = LuxuryGoldChampagne,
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
        color = LuxuryGlassSurface,
        border = BorderStroke(
            width = 1.15.dp,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    LuxuryBorderSubtle,
                    LuxuryGold.copy(alpha = 0.42f + 0.25f * pulse),
                    LuxuryBorderSubtle
                )
            )
        ),
        shadowElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .luxuryBounceClick { onOpenSearchSheet() }
            .testTag("home_search_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 5.dp, top = 5.dp, bottom = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(LuxuryNavyPrimary.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search legal services",
                    tint = LuxuryNavyPrimary,
                    modifier = Modifier
                        .size(16.dp)
                        .graphicsLayer {
                            val s = 0.96f + 0.05f * pulse
                            scaleX = s
                            scaleY = s
                        }
                )
            }
            Text(
                text = "Search Court Marriage, Rent, GST, Advocate...",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable { onVoiceSearchClick() }
                    .testTag("home_voice_search_button")
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.Transparent,
                    border = BorderStroke(1.2.dp, LuxuryGoldBurnished.copy(alpha = 0.7f)),
                    shadowElevation = 4.dp,
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(
                        modifier = Modifier.background(
                            Brush.verticalGradient(listOf(LuxuryGoldChampagne, LuxuryGold, Color(0xFFE09E00)))
                        ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = "Voice search",
                            tint = VakilOnGold,
                            modifier = Modifier.size(17.dp)
                        )
                    }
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
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }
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
            onShowMessage("Voice input unavailable on this device — tap a suggestion below.")
        }
    }

    androidx.compose.runtime.LaunchedEffect(initialVoiceTrigger) {
        if (initialVoiceTrigger) {
            launchVoice()
        } else {
            runCatching { focusRequester.requestFocus() }
        }
    }

    val matchingServices = remember(query, services) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) {
            services.take(5)
        } else {
            val tokens = q.split(Regex("\\s+")).filter { it.isNotBlank() }
            services.mapNotNull { item ->
                val title = item.title.lowercase()
                val shortTitle = item.shortTitle.lowercase()
                val subtitle = item.subtitle.lowercase()
                val docs = item.requiredDocs.joinToString(" ").lowercase()
                val haystack = "$title $shortTitle $subtitle $docs"
                // Avoid matching shared category labels (e.g. "Court, Marriage & Challan") so
                // searching "Challan" does not return Court Marriage or Bail services.
                val matchesAllTokens = tokens.all { token -> haystack.contains(token) }
                if (!matchesAllTokens) return@mapNotNull null

                val score = when {
                    title.startsWith(q) || shortTitle.startsWith(q) -> 0
                    title.contains(q) || shortTitle.contains(q) -> 1
                    subtitle.contains(q) -> 2
                    else -> 3
                }
                score to item
            }
                .sortedBy { it.first }
                .map { it.second }
                .take(8)
        }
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
                        .padding(start = 14.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (query.isEmpty()) {
                            Text(
                                text = "Search Court Marriage, Rent, GST, Bail...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    val trimmed = query.trim()
                                    if (trimmed.isNotEmpty() && !recentSearches.contains(trimmed)) {
                                        recentSearches.add(0, trimmed)
                                    }
                                    keyboardController?.hide()
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester)
                                .testTag("smart_search_input")
                        )
                    }
                    if (query.isNotEmpty()) {
                        IconButton(
                            onClick = { query = "" },
                            modifier = Modifier.testTag("smart_search_clear_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable { launchVoice() }
                            .testTag("smart_search_voice_btn")
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = LuxuryGold,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Mic,
                                    contentDescription = "Speak to search",
                                    tint = VakilOnGold,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                suggestions.forEach { tag ->
                    val isSelected = query.trim().equals(tag, ignoreCase = true)
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { query = tag }
                    ) {
                        Text(
                            text = tag,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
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
                        contentDescription = "Recent searches",
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    recentSearches.take(4).forEach { recent ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = LuxuryGold.copy(alpha = 0.18f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { query = recent }
                        ) {
                            Text(
                                text = recent,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = VakilOnGold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            HorizontalDivider()

            if (query.trim().isNotEmpty()) {
                Text(
                    text = if (matchingServices.isEmpty()) {
                        "No services matching \"${query.trim()}\""
                    } else {
                        "${matchingServices.size} matching ${if (matchingServices.size == 1) "service" else "services"} for \"${query.trim()}\""
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 280.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (matchingServices.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Try searching \"Challan\", \"Court Marriage\", \"Rent\", or \"GST\".",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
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
                                .padding(horizontal = 8.dp, vertical = 10.dp),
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
                }
            }

            TextButton(
                onClick = {
                    onDismiss()
                    onGoToServices()
                },
                modifier = Modifier
                    .align(Alignment.End)
                    .testTag("smart_search_browse_all_btn")
            ) {
                Text("Browse All Services >", fontWeight = FontWeight.Bold)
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
    onGoToConsult: () -> Unit,
    contentConfig: AppContentConfig = AppContentConfig()
) {
    val rad = phase * 2f * PI.toFloat()
    val swayDeg = if (reducedMotion) 0f else sin(rad) * 3.8f
    val floatY = if (reducedMotion) 0f else sin(rad + 0.8f) * 3.5f

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = LuxuryNavyObsidian,
        border = BorderStroke(
            width = 1.6.dp,
            brush = Brush.linearGradient(
                colors = listOf(LuxuryGoldChampagne, LuxuryGold, LuxuryGoldBurnished, LuxuryGoldChampagne.copy(alpha = 0.8f))
            )
        ),
        shadowElevation = 10.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .luxurySheenSweep(
                    phase = phase,
                    reducedMotion = reducedMotion,
                    sheenColor = LuxuryGoldChampagne,
                    alpha = 0.14f
                )
        ) {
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
                                LuxuryNavyObsidian.copy(alpha = 0.96f),
                                LuxuryNavyPrimary.copy(alpha = 0.88f),
                                LuxuryNavyRoyal.copy(alpha = 0.68f)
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
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = LuxuryNavySecondary.copy(alpha = 0.85f),
                            border = BorderStroke(0.9.dp, LuxuryGoldChampagne.copy(alpha = 0.65f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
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
                                    text = "${contentConfig.priorityTag.ifBlank { "PRIORITY DESK" }} • VERIFIED EXPERTS",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.sp,
                                        letterSpacing = 0.6.sp
                                    ),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = LuxuryGoldChampagne,
                                    maxLines = 1
                                )
                            }
                        }

                        Text(
                            text = contentConfig.priorityTitle.ifBlank { "Expert Legal Support" },
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = FrauncesFontFamily,
                                fontSize = 20.sp
                            ),
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 2
                        )

                        Text(
                            text = contentConfig.prioritySubtitle.ifBlank { "15-Min Slot • Verified Experts • 15–30 min SLA" },
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                            fontWeight = FontWeight.SemiBold,
                            color = LuxuryGoldChampagne.copy(alpha = 0.94f),
                            maxLines = 2
                        )
                    }

                    Box(
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .graphicsLayer { translationY = floatY },
                        contentAlignment = Alignment.Center
                    ) {
                        GoldenJusticeScales3D(
                            modifier = Modifier.size(72.dp),
                            swayAngleDeg = swayDeg,
                            shieldGlowAlpha = 0.78f + 0.22f * pulse
                        )
                    }
                }

                // Full-width row so Audio Callback and Video Callback never clip on any screen width
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, LuxuryGoldChampagne),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .luxuryBounceClick { onGoToConsult() }
                            .testTag("hero_audio_call_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(LuxuryGoldChampagne, LuxuryGold, Color(0xFFEBA800))
                                    )
                                )
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = null, tint = VakilOnGold, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Audio Callback ${formatInr(pricingConfig.audioCallFeeInr)}",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                fontWeight = FontWeight.ExtraBold,
                                color = VakilOnGold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, LuxuryGoldChampagne.copy(alpha = 0.78f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .luxuryBounceClick { onGoToConsult() }
                            .testTag("hero_video_call_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Rounded.Videocam, contentDescription = null, tint = LuxuryGoldChampagne, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Video Callback ${formatInr(pricingConfig.videoCallFeeInr)}+",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
