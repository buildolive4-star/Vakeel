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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.Verified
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.ui.theme.LuxuryNavyGlass
import com.example.ui.theme.LuxuryNavyPrimary
import com.example.ui.theme.LuxuryNavySecondary
import com.example.ui.theme.LuxuryPinkGold
import com.example.ui.theme.LuxuryRoyalBlue
import com.example.ui.theme.LuxurySuccess
import com.example.ui.theme.LuxurySuccessGlow
import com.example.ui.theme.VakilOnGold
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun LuxuryHomeHeader(
    session: ActiveSession?,
    roleLabel: String,
    activeNotificationCount: Int,
    pulse: Float,
    onOpenNotifications: () -> Unit,
    onOpenSearchShortcut: () -> Unit,
    onOpenAuthSwitch: () -> Unit,
    onOpenMatchEnquiry: () -> Unit,
    onOpenTrackRequest: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(LuxuryNavyPrimary, LuxuryNavySecondary)
                )
            )
            .padding(top = 14.dp, bottom = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: 3D Golden Scales + VakeelDesk + LEGAL SERVICES SIMPLIFIED
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = LuxuryNavyGlass.copy(alpha = 0.88f),
                    border = BorderStroke(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(LuxuryGoldLight, LuxuryGoldDeep.copy(alpha = 0.45f))
                        )
                    ),
                    shadowElevation = 6.dp,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        GoldenJusticeScales3D(
                            modifier = Modifier.size(34.dp),
                            swayAngleDeg = 0f,
                            shieldGlowAlpha = 0.7f
                        )
                    }
                }
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Vakeel",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryGold
                        )
                        Text(
                            text = "Desk",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                    Text(
                        text = "LEGAL SERVICES SIMPLIFIED",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.1.sp,
                            fontSize = 9.5.sp
                        ),
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = 0.74f),
                        maxLines = 1
                    )
                }
            }

            // Right: Notification Bell, Search Shortcut, Profile Avatar Chip
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                    modifier = Modifier
                        .size(38.dp)
                        .luxuryBounceClick { onOpenSearchShortcut() }
                        .testTag("home_header_search_shortcut")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Quick search",
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.10f))
                        .luxuryBounceClick { onOpenNotifications() }
                        .testTag("home_notifications_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Notifications,
                        contentDescription = "Notifications",
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                    if (activeNotificationCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 6.dp, end = 6.dp)
                        ) {
                            PulsingLiveDot(
                                coreColor = LuxuryGold,
                                glowColor = LuxuryGoldLight,
                                pulse = pulse,
                                size = 7.dp
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = LuxuryGold,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .luxuryBounceClick { onOpenAuthSwitch() }
                        .testTag("home_account_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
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

        // Horizontally scrolling Professional Availability Bar with pulsing emerald dot
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = LuxurySuccess.copy(alpha = 0.22f),
                border = BorderStroke(1.dp, LuxurySuccessGlow.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PulsingLiveDot(
                        coreColor = LuxurySuccessGlow,
                        glowColor = LuxurySuccess,
                        pulse = pulse,
                        size = 7.dp
                    )
                    Text(
                        text = "Advocates & CA/CS Experts Available",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = LuxuryGold.copy(alpha = 0.18f),
                border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.55f)),
                modifier = Modifier
                    .luxuryBounceClick { onOpenMatchEnquiry() }
                    .testTag("home_10min_match_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = LuxuryGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "10-Min Expert Match",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = LuxuryGoldLight
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = Color.White.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                modifier = Modifier
                    .luxuryBounceClick { onOpenTrackRequest() }
                    .testTag("home_track_request_chip")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TrackChanges,
                        contentDescription = "Track request",
                        tint = LuxuryGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Track Case",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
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
    phase: Float,
    reducedMotion: Boolean,
    onOpenCourtMarriage: () -> Unit,
    onOpenRentAgreement: () -> Unit,
    onOpenVehicleChallan: () -> Unit
) {
    val rad = phase * 2f * PI.toFloat()
    val float1 = if (reducedMotion) 0f else sin(rad) * 3.5f
    val float2 = if (reducedMotion) 0f else sin(rad + 1.8f) * 3.5f
    val float3 = if (reducedMotion) 0f else sin(rad + 3.4f) * 3.5f

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "What do you need help with?",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Professional legal solutions, just a tap away.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Luxury3DActionCard(
                title = "Court\nMarriage",
                priceLabel = formatInr(courtMarriagePrice),
                glowColor = LuxuryPinkGold,
                secondaryGlow = LuxuryGold,
                floatOffsetPx = float1,
                onClick = onOpenCourtMarriage,
                modifier = Modifier
                    .weight(1f)
                    .testTag("top_btn_court_marriage")
            ) {
                CourtMarriage3DIcon(modifier = Modifier.size(54.dp))
            }

            Luxury3DActionCard(
                title = "Rent\nAgreement",
                priceLabel = formatInr(rentAgreementPrice),
                glowColor = LuxuryRoyalBlue,
                secondaryGlow = Color(0xFF60A5FA),
                floatOffsetPx = float2,
                onClick = onOpenRentAgreement,
                modifier = Modifier
                    .weight(1f)
                    .testTag("top_btn_rent_agreement")
            ) {
                RentAgreement3DIcon(modifier = Modifier.size(54.dp))
            }

            Luxury3DActionCard(
                title = "Vehicle /\nChallan",
                priceLabel = formatInr(challanPrice),
                glowColor = LuxurySuccess,
                secondaryGlow = LuxurySuccessGlow,
                floatOffsetPx = float3,
                onClick = onOpenVehicleChallan,
                modifier = Modifier
                    .weight(1f)
                    .testTag("top_btn_vehicle_challan")
            ) {
                VehicleChallan3DIcon(modifier = Modifier.size(54.dp))
            }
        }
    }
}

@Composable
private fun Luxury3DActionCard(
    title: String,
    priceLabel: String,
    glowColor: Color,
    secondaryGlow: Color,
    floatOffsetPx: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconContent: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.2.dp,
            brush = Brush.verticalGradient(
                colors = listOf(glowColor.copy(alpha = 0.55f), secondaryGlow.copy(alpha = 0.22f))
            )
        ),
        shadowElevation = 7.dp,
        modifier = modifier.luxuryBounceClick { onClick() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            glowColor.copy(alpha = 0.13f),
                            Color.Transparent
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier.graphicsLayer { translationY = floatOffsetPx },
                    contentAlignment = Alignment.Center
                ) {
                    iconContent()
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    lineHeight = 17.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = glowColor.copy(alpha = 0.14f),
                    border = BorderStroke(0.8.dp, glowColor.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = "From $priceLabel",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = glowColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun QuickAccessGlassGrid(
    caCsCatalogCount: Int,
    directoryAdvocatesCount: Int,
    pulse: Float,
    onOpenCaCsCatalog: () -> Unit,
    onGoToDirectory: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
            border = BorderStroke(
                width = 1.2.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        LuxuryNavyPrimary.copy(alpha = 0.35f + 0.25f * pulse),
                        LuxuryRoyalBlue.copy(alpha = 0.25f)
                    )
                )
            ),
            shadowElevation = 5.dp,
            modifier = Modifier
                .weight(1f)
                .luxuryBounceClick { onOpenCaCsCatalog() }
                .testTag("home_cacs_catalog_btn")
        ) {
            Row(
                modifier = Modifier
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                LuxuryRoyalBlue.copy(alpha = 0.08f),
                                Color.Transparent
                            )
                        )
                    )
                    .padding(horizontal = 12.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                InstitutionalBuilding3DIcon(modifier = Modifier.size(38.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "CA / CS Services",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${if (caCsCatalogCount > 0) caCsCatalogCount else 239}+ Tax & ROC services",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
            border = BorderStroke(
                width = 1.2.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        LuxuryGold.copy(alpha = 0.45f + 0.35f * pulse),
                        LuxuryGoldDeep.copy(alpha = 0.35f)
                    )
                )
            ),
            shadowElevation = 5.dp,
            modifier = Modifier
                .weight(1f)
                .luxuryBounceClick { onGoToDirectory() }
                .testTag("home_advocate_directory_btn")
        ) {
            Row(
                modifier = Modifier
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                LuxuryGold.copy(alpha = 0.14f),
                                Color.Transparent
                            )
                        )
                    )
                    .padding(horizontal = 12.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                JudgeGavel3DIcon(modifier = Modifier.size(38.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Advocate Directory",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${if (directoryAdvocatesCount > 0) directoryAdvocatesCount else 11512}+ Bar-enrolled pros",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2
                    )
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
        targetValue = if (isFocused || isExpanded) LuxuryGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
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
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
            border = BorderStroke(
                width = if (isFocused || isExpanded) 1.5.dp else 1.dp,
                color = borderColor
            ),
            shadowElevation = if (isFocused || isExpanded) 8.dp else 3.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_search_bar")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search legal services",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(19.dp)
                            .graphicsLayer {
                                val s = 0.94f + 0.08f * pulse
                                scaleX = s
                                scaleY = s
                            }
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (query.isEmpty()) {
                        Text(
                            text = "Search legal services, advocates, GST, agreements...",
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
                        cursorBrush = SolidColor(LuxuryNavyPrimary),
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
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                IconButton(
                    onClick = {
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
                    },
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(LuxuryGold.copy(alpha = 0.22f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = "Voice search",
                        tint = LuxuryNavyPrimary,
                        modifier = Modifier.size(18.dp)
                    )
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
        shape = RoundedCornerShape(26.dp),
        color = LuxuryNavyPrimary,
        border = BorderStroke(
            width = 1.4.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    LuxuryGold.copy(alpha = 0.65f),
                    LuxuryRoyalBlue.copy(alpha = 0.45f),
                    LuxuryGoldLight.copy(alpha = 0.55f)
                )
            )
        ),
        shadowElevation = 12.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_legal_1796998587767),
                contentDescription = "VakeelDesk cinematic legal consultation banner",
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
                                LuxuryNavyPrimary.copy(alpha = 0.65f)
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
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = LuxuryGold.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.55f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = null,
                                    tint = LuxuryGold,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "BAR & ICAI VERIFIED DESK",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = LuxuryGold
                                )
                            }
                        }

                        Text(
                            text = "Expert Legal Advice.\nAnytime, Anywhere.",
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White,
                            lineHeight = 29.sp
                        )
                    }

                    // 3D Golden Justice Scales + Floating Shield emblem
                    Box(
                        modifier = Modifier
                            .padding(start = 6.dp)
                            .graphicsLayer { translationY = floatY },
                        contentAlignment = Alignment.Center
                    ) {
                        GoldenJusticeScales3D(
                            modifier = Modifier.size(96.dp),
                            swayAngleDeg = swayDeg,
                            shieldGlowAlpha = 0.65f + 0.35f * pulse
                        )
                    }
                }

                Text(
                    text = "Connect with verified Advocates, CA & CS professionals for confidential expert guidance.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.86f)
                )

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
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("hero_audio_call_button")
                    ) {
                        Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "AUDIO – ${formatInr(pricingConfig.audioCallFeeInr)}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }

                    OutlinedButton(
                        onClick = onGoToConsult,
                        border = BorderStroke(1.2.dp, LuxuryGoldLight.copy(alpha = 0.65f)),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("hero_video_call_button")
                    ) {
                        Icon(Icons.Rounded.Videocam, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "VIDEO – ${formatInr(pricingConfig.videoCallFeeInr)}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }

                // Bottom frosted glass stats bar
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HeroTrustStat(formatInr(pricingConfig.audioCallFeeInr), "Audio Call")
                        Box(modifier = Modifier.width(1.dp).height(26.dp).background(Color.White.copy(alpha = 0.18f)))
                        HeroTrustStat(formatInr(pricingConfig.videoCallFeeInr), "Video Call")
                        Box(modifier = Modifier.width(1.dp).height(26.dp).background(Color.White.copy(alpha = 0.18f)))
                        HeroTrustStat("100%", "Verified Pros")
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroTrustStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = LuxuryGold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.80f)
        )
    }
}
