package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AccountRole
import com.example.data.ActiveSession
import com.example.data.AppPricingConfig
import com.example.data.ClientReview
import com.example.data.ComplianceTask
import com.example.data.ExpertConsultation
import com.example.data.LegalServiceItem
import com.example.data.ProfessionalProfileEntity
import com.example.data.ServiceApplication
import com.example.data.ServiceCategory
import com.example.data.VerificationStatus
import com.example.ui.components.ClientReviewsSection
import com.example.ui.components.GoogleGLogo
import com.example.ui.components.LegalFaqAccordionSection
import com.example.ui.components.PartnerMembershipSection
import com.example.ui.components.SectionHeader
import com.example.ui.components.SpecializedSolutionsSection
import com.example.ui.components.StatusPill
import com.example.ui.components.VakilBrandLogo
import com.example.ui.components.categoryIcon
import com.example.ui.components.formatInr
import com.example.ui.theme.VakilAmber
import com.example.ui.theme.VakilCrimson
import com.example.ui.theme.VakilEmerald
import com.example.ui.theme.VakilGold
import com.example.ui.theme.VakilNavy
import com.example.ui.theme.VakilNavyDark
import com.example.ui.theme.VakilOnGold
import com.example.ui.theme.VakilSapphire

@Composable
fun HomeScreen(
    session: ActiveSession?,
    professionalProfile: ProfessionalProfileEntity?,
    pricingConfig: AppPricingConfig,
    services: List<LegalServiceItem>,
    caCsCatalogCount: Int,
    directoryAdvocatesCount: Int,
    applications: List<ServiceApplication>,
    consultations: List<ExpertConsultation>,
    compliances: List<ComplianceTask>,
    reviews: List<ClientReview>,
    onOpenCourtMarriage: () -> Unit,
    onOpenRentAgreement: () -> Unit,
    onOpenVehicleChallan: () -> Unit,
    onOpenCaCsCatalog: () -> Unit,
    onOpenTrackRequest: () -> Unit,
    onOpenMatchEnquiry: (String) -> Unit,
    onOpenPartnerLeads: () -> Unit,
    onOpenWriteReview: () -> Unit,
    onExploreCategory: (ServiceCategory) -> Unit,
    onOpenService: (LegalServiceItem) -> Unit,
    onGoToServices: () -> Unit,
    onGoToConsult: () -> Unit,
    onGoToDirectory: () -> Unit,
    onGoToFilings: () -> Unit,
    onOpenAuthSwitch: () -> Unit,
    onOpenNameChecker: () -> Unit,
    onOpenCalculator: () -> Unit
) {
    val activeApps = applications.count { it.status != "COMPLETED" && it.status != "CANCELLED" }
    val upcomingCalls = consultations.count { it.status == "SCHEDULED" }
    val pendingTasks = compliances.count { !it.completed }
    val popularServices = services.filter { it.popular }.ifEmpty { services.take(6) }

    val courtMarriagePrice = services.firstOrNull { it.id == "court_marriage" }?.startingPriceInr ?: 7999L
    val rentAgreementPrice = services.firstOrNull { it.id == "rent_agreement" }?.startingPriceInr ?: 499L
    val challanPrice = services.firstOrNull { it.id == "vehicle_challan" }?.startingPriceInr ?: 299L

    val isPro = session?.role == AccountRole.PROFESSIONAL.key
    val roleLabel = when (AccountRole.fromKey(session?.role ?: "GUEST")) {
        AccountRole.ADMIN -> "Admin"
        AccountRole.PROFESSIONAL -> "ADV/CA/CS"
        AccountRole.CLIENT -> session?.displayName?.split(" ")?.firstOrNull().orEmpty().ifEmpty { "Account" }
        AccountRole.GUEST -> "Sign In"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_screen_list"),
        contentPadding = PaddingValues(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Slate-900 Brand Top Header matching HTML Prototype
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(VakilNavyDark)
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    VakilBrandLogo(lightOnDark = true)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .clickable { onOpenTrackRequest() }
                                .testTag("home_track_request_chip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.TrackChanges,
                                    contentDescription = "Track request",
                                    tint = VakilGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Track",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = VakilGold,
                            modifier = Modifier
                                .clickable { onOpenAuthSwitch() }
                                .testTag("home_account_chip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                if (session?.authProvider == "GOOGLE") {
                                    Surface(shape = CircleShape, color = Color.White, modifier = Modifier.size(17.dp)) {
                                        Box(contentAlignment = Alignment.Center) {
                                            GoogleGLogo(size = 12.dp)
                                        }
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(if (session?.role == AccountRole.GUEST.key) VakilNavy else VakilEmerald)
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

                // Live 10-Min Assignment Badge + Quick Match CTA
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF34D399))
                        )
                        Text(
                            text = "Advocates & CA/CS Experts • 10-Min Assignment",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.9f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF10B981).copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, Color(0xFF34D399).copy(alpha = 0.55f)),
                        modifier = Modifier
                            .clickable { onOpenMatchEnquiry("General Legal Consultation") }
                            .testTag("home_10min_match_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Bolt, contentDescription = null, tint = Color(0xFF6EE7B7), modifier = Modifier.size(13.dp))
                            Text(
                                text = "10-Min Match",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF6EE7B7)
                            )
                        }
                    }
                }
            }
        }

        // Logged-In Professional Verification & Client Leads Banner
        if (professionalProfile != null || isPro) {
            item {
                val status = VerificationStatus.fromKey(
                    professionalProfile?.verificationStatus ?: VerificationStatus.APPROVED.key
                )
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, VakilNavy.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = if (professionalProfile != null) {
                                        "${professionalProfile.name} (${professionalProfile.licenseNumber})"
                                    } else {
                                        session?.displayName ?: "ADV / CA / CS Partner"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = when (status) {
                                        VerificationStatus.PENDING -> "Verification pending Admin approval before going live."
                                        VerificationStatus.APPROVED -> "Verified Partner! Accept incoming client requests below."
                                        VerificationStatus.REJECTED -> professionalProfile?.rejectionReason ?: "Application needs credential update."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            StatusPill(label = status.label, statusKey = status.key)
                        }
                        Button(
                            onClick = onOpenPartnerLeads,
                            colors = ButtonDefaults.buttonColors(containerColor = VakilNavy, contentColor = VakilGold),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("open_partner_leads_button")
                        ) {
                            Icon(Icons.Rounded.Gavel, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("View & Accept Client Leads ($activeApps)", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 2. TOP 3 QUICK ACTION BUTTONS + CA/CS 239 CATALOG CTA
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Quick Legal Actions",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TopPriorityActionButton(
                        title = "Court\nMarriage",
                        priceLabel = formatInr(courtMarriagePrice),
                        icon = Icons.Rounded.Favorite,
                        accent = Color(0xFFBE185D),
                        onClick = onOpenCourtMarriage,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("top_btn_court_marriage")
                    )
                    TopPriorityActionButton(
                        title = "Rent\nAgreement",
                        priceLabel = formatInr(rentAgreementPrice),
                        icon = Icons.Rounded.HomeWork,
                        accent = VakilSapphire,
                        onClick = onOpenRentAgreement,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("top_btn_rent_agreement")
                    )
                    TopPriorityActionButton(
                        title = "Vehicle /\nCourt Challan",
                        priceLabel = formatInr(challanPrice),
                        icon = Icons.Rounded.DirectionsCar,
                        accent = VakilEmerald,
                        onClick = onOpenVehicleChallan,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("top_btn_vehicle_challan")
                    )
                }

                // Direct CA / CS 239 Services & 11,512 Advocate Directory Pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = VakilNavy.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, VakilNavy.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onOpenCaCsCatalog() }
                            .testTag("home_cacs_catalog_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = VakilNavy, modifier = Modifier.size(18.dp))
                            Column {
                                Text("CA / CS Services", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "${if (caCsCatalogCount > 0) caCsCatalogCount else 239} Tax & ROC filings",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = VakilAmber.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, VakilAmber.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onGoToDirectory() }
                            .testTag("home_advocate_directory_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Gavel, contentDescription = null, tint = Color(0xFFB45309), modifier = Modifier.size(18.dp))
                            Column {
                                Text("Advocate Directory", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "${if (directoryAdvocatesCount > 0) directoryAdvocatesCount else 11512} Bar enrolled",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Quick Search Bar
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clickable { onGoToServices() }
                    .testTag("home_search_bar")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search VakeelDesk services",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Search Court Marriage, Rent Agreement, Challan, GST, ITR...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // 4. VakeelDesk Hero Banner (Audio ₹99 & Video ₹499 Consult Spotlight)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(VakilNavyDark)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_legal_1796998587767),
                    contentDescription = "VakeelDesk instant legal and tax consultation",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    VakilNavyDark.copy(alpha = 0.95f),
                                    VakilNavy.copy(alpha = 0.82f),
                                    VakilNavyDark.copy(alpha = 0.45f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = VakilGold.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, VakilGold.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = "VERIFIED ADVOCATES, CA & CS ON DEMAND",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = VakilGold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = "Talk to Verified ADV,\nCA & CS Instantly",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White
                    )
                    Text(
                        text = "100% confidential legal, court, tax & compliance guidance — zero hidden charges.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.fillMaxWidth(0.88f)
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Button(
                            onClick = onGoToConsult,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VakilGold,
                                contentColor = VakilOnGold
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier.testTag("hero_audio_call_button")
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text(
                                text = " Audio ${formatInr(pricingConfig.audioCallFeeInr)}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        OutlinedButton(
                            onClick = onGoToConsult,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier.testTag("hero_video_call_button")
                        ) {
                            Icon(Icons.Rounded.Videocam, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Text(
                                text = " Video ${formatInr(pricingConfig.videoCallFeeInr)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.10f))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TrustStat(formatInr(pricingConfig.audioCallFeeInr), "Audio Call")
                        TrustStat(formatInr(pricingConfig.videoCallFeeInr), "Video Call")
                        TrustStat("Bar / ICAI", "Verified Pros")
                    }
                }
            }
        }

        // 5. My Workspace Snapshot
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clickable { onGoToFilings() }
                    .testTag("home_workspace_snapshot")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "My VakeelDesk Activity",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Track all",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        WorkspaceMetricTile(activeApps.toString(), "Active Requests", VakilSapphire, Modifier.weight(1f))
                        WorkspaceMetricTile(upcomingCalls.toString(), "Expert Calls", VakilEmerald, Modifier.weight(1f))
                        WorkspaceMetricTile(pendingTasks.toString(), "Due Tasks", VakilNavy, Modifier.weight(1f))
                    }
                }
            }
        }

        // 6. Explore All Categories 2x3 Grid
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionHeader(
                    title = "Explore Legal & Tax Services",
                    subtitle = "Court matters, agreements & business filings",
                    actionLabel = "View All",
                    onActionClick = onGoToServices
                )
                val gridItems = listOf(
                    CategoryTileData("Court & Challan", "Marriage, Bail, Challan", Icons.Rounded.Gavel, VakilCrimson) {
                        onExploreCategory(ServiceCategory.COURT_PERSONAL)
                    },
                    CategoryTileData("Agreements", "Rent, Notice, Drafts", Icons.Rounded.Description, Color(0xFFB45309)) {
                        onExploreCategory(ServiceCategory.LEGAL_DOCS)
                    },
                    CategoryTileData("Business Setup", "Pvt Ltd, LLP, MSME", Icons.Rounded.Business, VakilNavy) {
                        onExploreCategory(ServiceCategory.BUSINESS_SETUP)
                    },
                    CategoryTileData("Tax & GST", "GSTIN, GSTR, ITR", Icons.AutoMirrored.Rounded.ReceiptLong, VakilSapphire) {
                        onExploreCategory(ServiceCategory.TAX_GST)
                    },
                    CategoryTileData("Trademark & IP", "TM Filing, Brand IP", Icons.Rounded.WorkspacePremium, Color(0xFF7C3AED)) {
                        onExploreCategory(ServiceCategory.TRADEMARK_IP)
                    },
                    CategoryTileData("Govt Licenses", "FSSAI, IEC & More", Icons.Rounded.VerifiedUser, Color(0xFF0F766E)) {
                        onExploreCategory(ServiceCategory.LICENSES)
                    }
                )
                gridItems.chunked(3).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { tile ->
                            QuickCategoryTile(data = tile, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // 7. Popular Services Carousel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    title = "Popular Fixed-Fee Services",
                    subtitle = "Live transparent rates managed by VakeelDesk",
                    actionLabel = "All ${services.size}",
                    onActionClick = onGoToServices,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(popularServices, key = { it.id }) { service ->
                        TrendingServiceCard(
                            service = service,
                            onClick = { onOpenService(service) }
                        )
                    }
                }
            }
        }

        // 8. Specialized Legal Solutions (8 Practice Areas -> 10-Min Match)
        item {
            SpecializedSolutionsSection(
                onSelectSolution = { solution ->
                    onOpenMatchEnquiry(solution.matchCategory)
                }
            )
        }

        // 9. Smart Calculators
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionHeader(
                    title = "Free Legal & Tax Tools",
                    subtitle = "Instant MCA readiness & GST estimators"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ToolActionCard(
                        icon = Icons.Rounded.WorkspacePremium,
                        title = "Name & TM\nChecker",
                        subtitle = "MCA rules + Class",
                        accent = VakilNavy,
                        onClick = onOpenNameChecker,
                        modifier = Modifier.weight(1f).testTag("tool_name_checker_card")
                    )
                    ToolActionCard(
                        icon = Icons.Rounded.Calculate,
                        title = "GST & Setup\nCalculator",
                        subtitle = "5–28% & Govt fee",
                        accent = VakilSapphire,
                        onClick = onOpenCalculator,
                        modifier = Modifier.weight(1f).testTag("tool_calculator_card")
                    )
                }
            }
        }

        // 10. For Advocates & CA/CS Partners Membership Plans
        item {
            PartnerMembershipSection(
                isProfessionalSignedIn = isPro,
                onSelectPlan = {
                    if (isPro) onOpenPartnerLeads() else onOpenAuthSwitch()
                }
            )
        }

        // 11. Client Reviews + Write a Review
        item {
            ClientReviewsSection(
                reviews = reviews,
                onOpenWriteReview = onOpenWriteReview
            )
        }

        // 12. Legal & Compliance FAQs Accordion
        item {
            LegalFaqAccordionSection()
        }
    }
}

@Composable
private fun TopPriorityActionButton(
    title: String,
    priceLabel: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.35f)),
        shadowElevation = 3.dp,
        modifier = modifier.clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(24.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = accent.copy(alpha = 0.12f)
            ) {
                Text(
                    text = "From $priceLabel",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    maxLines = 1
                )
            }
        }
    }
}

private data class CategoryTileData(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val tint: Color,
    val onClick: () -> Unit
)

@Composable
private fun TrustStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = VakilGold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.78f)
        )
    }
}

@Composable
private fun WorkspaceMetricTile(
    count: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = count,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = accent
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun QuickCategoryTile(
    data: CategoryTileData,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .clickable { data.onClick() }
            .testTag("category_tile_${data.title.lowercase().replace(" ", "_")}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(data.tint.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = data.icon,
                    contentDescription = data.title,
                    tint = data.tint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column {
                Text(
                    text = data.title,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = data.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun TrendingServiceCard(
    service: LegalServiceItem,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .width(248.dp)
            .clickable { onClick() }
            .testTag("trending_service_${service.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = categoryIcon(service.category),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = Color(0xFFD97706),
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = service.rating,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                text = service.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = service.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = VakilEmerald,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = service.turnaroundLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = VakilEmerald,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "Starts at",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatInr(service.startingPriceInr),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = VakilNavy
                ) {
                    Text(
                        text = "Apply",
                        style = MaterialTheme.typography.labelMedium,
                        color = VakilGold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ToolActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
