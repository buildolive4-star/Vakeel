package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
import com.example.ui.components.AnimatedCounterText
import com.example.ui.components.ClientReviewsSection
import com.example.ui.components.ConsultationHeroBanner
import com.example.ui.components.Home3DIconKind
import com.example.ui.components.HomeNotificationsSheet
import com.example.ui.components.LegalFaqAccordionSection
import com.example.ui.components.LuxuryHomeHeader
import com.example.ui.components.PartnerMembershipSection
import com.example.ui.components.QuickAccessGlassGrid
import com.example.ui.components.QuickLegalActionsSection
import com.example.ui.components.SectionHeader
import com.example.ui.components.Service3DBadgeIcon
import com.example.ui.components.SmartSearchGlassBar
import com.example.ui.components.SpecializedSolutionsSection
import com.example.ui.components.StatusPill
import com.example.ui.components.formatInr
import com.example.ui.components.luxuryBounceClick
import com.example.ui.components.rememberGlowPulse
import com.example.ui.components.rememberLuxuryMotionPhase
import com.example.ui.components.rememberReducedMotion
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryNavyPrimary
import com.example.ui.theme.LuxuryNavySecondary
import com.example.ui.theme.LuxuryOrange
import com.example.ui.theme.LuxuryRoyalBlue
import com.example.ui.theme.LuxurySuccess
import com.example.ui.theme.LuxuryTeal
import com.example.ui.theme.LuxuryViolet
import com.example.ui.theme.VakilAmber
import com.example.ui.theme.VakilCrimson
import com.example.ui.theme.VakilGold
import com.example.ui.theme.VakilNavy
import com.example.ui.theme.VakilOnGold
import kotlinx.coroutines.launch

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
    onOpenCalculator: () -> Unit,
    onShowMessage: (String) -> Unit = {}
) {
    val reducedMotion = rememberReducedMotion()
    val motionPhase by rememberLuxuryMotionPhase(reducedMotion)
    val glowPulse by rememberGlowPulse(reducedMotion)
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    var showNotificationsSheet by remember { mutableStateOf(false) }
    var searchExpandSignal by remember { mutableIntStateOf(0) }

    val activeApps = applications.count { it.status != "COMPLETED" && it.status != "CANCELLED" }
    val upcomingCalls = consultations.count { it.status == "SCHEDULED" }
    val pendingTasks = compliances.count { !it.completed }
    val popularServices = remember(services) {
        services.filter { it.popular }.ifEmpty { services.take(6) }
    }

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
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("home_screen_list"),
        contentPadding = PaddingValues(bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1 & 2. Luxury Dark Navy Header + Scrolling Availability Strip
        item {
            LuxuryHomeHeader(
                session = session,
                roleLabel = roleLabel,
                activeNotificationCount = activeApps + upcomingCalls + pendingTasks,
                pulse = glowPulse,
                onOpenNotifications = { showNotificationsSheet = true },
                onOpenSearchShortcut = {
                    searchExpandSignal++
                    coroutineScope.launch { listState.animateScrollToItem(3) }
                },
                onOpenAuthSwitch = onOpenAuthSwitch,
                onOpenMatchEnquiry = { onOpenMatchEnquiry("General Legal Consultation") },
                onOpenTrackRequest = onOpenTrackRequest
            )
        }

        // Logged-In Professional Verification & Client Leads Banner (preserved)
        if (professionalProfile != null || isPro) {
            item {
                val status = VerificationStatus.fromKey(
                    professionalProfile?.verificationStatus ?: VerificationStatus.APPROVED.key
                )
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, LuxuryNavyPrimary.copy(alpha = 0.35f)),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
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

        // 3. Hero Section - 3D Quick Legal Actions
        item {
            QuickLegalActionsSection(
                courtMarriagePrice = courtMarriagePrice,
                rentAgreementPrice = rentAgreementPrice,
                challanPrice = challanPrice,
                phase = motionPhase,
                reducedMotion = reducedMotion,
                onOpenCourtMarriage = onOpenCourtMarriage,
                onOpenRentAgreement = onOpenRentAgreement,
                onOpenVehicleChallan = onOpenVehicleChallan
            )
        }

        // 4. Quick Access Glassmorphism Grid (CA/CS 239+ & Advocate Directory 11,512+)
        item {
            QuickAccessGlassGrid(
                caCsCatalogCount = caCsCatalogCount,
                directoryAdvocatesCount = directoryAdvocatesCount,
                pulse = glowPulse,
                onOpenCaCsCatalog = onOpenCaCsCatalog,
                onGoToDirectory = onGoToDirectory
            )
        }

        // 5. Smart Search Bar with Voice, Suggestions & Live Results
        item {
            SmartSearchGlassBar(
                services = services,
                pulse = glowPulse,
                externalExpandSignal = searchExpandSignal,
                onOpenService = onOpenService,
                onGoToServices = onGoToServices,
                onShowMessage = onShowMessage
            )
        }

        // 6. Cinematic Consultation Hero Banner with 3D Golden Justice Scales
        item {
            ConsultationHeroBanner(
                pricingConfig = pricingConfig,
                phase = motionPhase,
                pulse = glowPulse,
                reducedMotion = reducedMotion,
                onGoToConsult = onGoToConsult
            )
        }

        // 7. My VakeelDesk Activity Dashboard Card
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .luxuryBounceClick { onGoToFilings() }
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
                            fontWeight = FontWeight.ExtraBold
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(LuxuryRoyalBlue.copy(alpha = 0.08f))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                .luxuryBounceClick { onOpenTrackRequest() }
                        ) {
                            Text(
                                text = "Track All",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = LuxuryRoyalBlue
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Track all requests",
                                tint = LuxuryRoyalBlue,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ActivityCounterTile(
                            count = activeApps,
                            label = "Active Requests",
                            iconKind = Home3DIconKind.ACTIVITY_REQUESTS,
                            accent = LuxuryRoyalBlue,
                            reducedMotion = reducedMotion,
                            modifier = Modifier.weight(1f)
                        )
                        ActivityCounterTile(
                            count = upcomingCalls,
                            label = "Expert Calls",
                            iconKind = Home3DIconKind.ACTIVITY_CALLS,
                            accent = LuxurySuccess,
                            reducedMotion = reducedMotion,
                            modifier = Modifier.weight(1f)
                        )
                        ActivityCounterTile(
                            count = pendingTasks,
                            label = "Due Tasks",
                            iconKind = Home3DIconKind.ACTIVITY_TASKS,
                            accent = LuxuryNavyPrimary,
                            reducedMotion = reducedMotion,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 8. Explore Legal & Tax Services (3-Column 9-Category 3D Grid)
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionHeader(
                    title = "Explore Legal & Tax Services",
                    subtitle = "Everything you need for personal and business legal matters."
                )
                val gridItems = remember(services) {
                    listOf(
                        ExploreCategoryTile(
                            title = "Court & Docs",
                            subtitle = "Marriage, Bail, Challan",
                            iconKind = Home3DIconKind.COURT_DOCS,
                            tint = VakilCrimson
                        ) { onExploreCategory(ServiceCategory.COURT_PERSONAL) },
                        ExploreCategoryTile(
                            title = "Agreements",
                            subtitle = "Rent, NDA, Contracts",
                            iconKind = Home3DIconKind.AGREEMENTS,
                            tint = VakilAmber
                        ) { onExploreCategory(ServiceCategory.LEGAL_DOCS) },
                        ExploreCategoryTile(
                            title = "Business Reg.",
                            subtitle = "MSME, LLP, OPC",
                            iconKind = Home3DIconKind.BUSINESS_REG,
                            tint = LuxuryNavyPrimary
                        ) { onExploreCategory(ServiceCategory.BUSINESS_SETUP) },
                        ExploreCategoryTile(
                            title = "Tax & GST",
                            subtitle = "GSTIN, GSTR, ITR",
                            iconKind = Home3DIconKind.TAX_GST,
                            tint = LuxuryRoyalBlue
                        ) { onExploreCategory(ServiceCategory.TAX_GST) },
                        ExploreCategoryTile(
                            title = "Intellectual IP",
                            subtitle = "TM Filing, Brand IP",
                            iconKind = Home3DIconKind.INTELLECTUAL_PROP,
                            tint = LuxuryViolet
                        ) { onExploreCategory(ServiceCategory.TRADEMARK_IP) },
                        ExploreCategoryTile(
                            title = "Compliance",
                            subtitle = "FSSAI, IEC, ROC",
                            iconKind = Home3DIconKind.COMPLIANCE,
                            tint = LuxuryTeal
                        ) { onExploreCategory(ServiceCategory.LICENSES) },
                        ExploreCategoryTile(
                            title = "Startup Desk",
                            subtitle = "DPIIT, ESOP, Cap",
                            iconKind = Home3DIconKind.STARTUP,
                            tint = LuxurySuccess
                        ) { onExploreCategory(ServiceCategory.BUSINESS_SETUP) },
                        ExploreCategoryTile(
                            title = "Legal Notices",
                            subtitle = "Recovery & Reply",
                            iconKind = Home3DIconKind.LEGAL_NOTICES,
                            tint = LuxuryOrange
                        ) {
                            val notice = services.firstOrNull { it.id == "legal_notice" }
                            if (notice != null) onOpenService(notice)
                            else onExploreCategory(ServiceCategory.LEGAL_DOCS)
                        },
                        ExploreCategoryTile(
                            title = "Company Reg.",
                            subtitle = "Pvt Ltd & Incorporation",
                            iconKind = Home3DIconKind.COMPANY_REG,
                            tint = LuxuryNavySecondary
                        ) {
                            val pvt = services.firstOrNull { it.id == "pvt_ltd" }
                            if (pvt != null) onOpenService(pvt)
                            else onExploreCategory(ServiceCategory.BUSINESS_SETUP)
                        }
                    )
                }

                gridItems.chunked(3).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { tile ->
                            Explore3DCategoryCard(tile = tile, modifier = Modifier.weight(1f))
                        }
                    }
                }

                OutlinedButton(
                    onClick = onGoToServices,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.30f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "View All Services",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // 9. Popular Fixed-Fee Services Horizontal Carousel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    title = "Popular Fixed-Fee Services",
                    subtitle = "Transparent rates with live tracking",
                    actionLabel = "All ${services.size}",
                    onActionClick = onGoToServices,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(popularServices, key = { it.id }) { service ->
                        Popular3DServiceCard(
                            service = service,
                            onClick = { onOpenService(service) }
                        )
                    }
                }
            }
        }

        // 10. Specialized Legal Solutions (2-Column 8-Area Grid)
        item {
            SpecializedSolutionsSection(
                onSelectSolution = { solution ->
                    onOpenMatchEnquiry(solution.matchCategory)
                }
            )
        }

        // 11. Free Legal & Tax Tools
        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionHeader(
                    title = "Free Legal & Tax Tools",
                    subtitle = "Instant MCA & Trademark checks + GST estimator"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Tool3DActionCard(
                        iconKind = Home3DIconKind.TM_CHECKER,
                        title = "Name & TM\nChecker",
                        subtitle = "MCA rules + Class",
                        accent = LuxuryNavyPrimary,
                        onClick = onOpenNameChecker,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tool_name_checker_card")
                    )
                    Tool3DActionCard(
                        iconKind = Home3DIconKind.GST_CALCULATOR,
                        title = "GST Calculator\n& Setup",
                        subtitle = "5–28% & Govt fee",
                        accent = LuxuryRoyalBlue,
                        onClick = onOpenCalculator,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tool_calculator_card")
                    )
                }
            }
        }

        // 12. For Advocates & CA/CS Partners Section
        item {
            PartnerMembershipSection(
                isProfessionalSignedIn = isPro,
                pulse = glowPulse,
                onSelectPlan = {
                    if (isPro) onOpenPartnerLeads() else onOpenAuthSwitch()
                }
            )
        }

        // Client Reviews & FAQs preserved seamlessly
        item {
            ClientReviewsSection(
                reviews = reviews,
                onOpenWriteReview = onOpenWriteReview
            )
        }

        item {
            LegalFaqAccordionSection()
        }
    }

    if (showNotificationsSheet) {
        HomeNotificationsSheet(
            applications = applications,
            consultations = consultations,
            compliances = compliances,
            onTrackRequest = onOpenTrackRequest,
            onOpenWorkspace = onGoToFilings,
            onDismiss = { showNotificationsSheet = false }
        )
    }
}

private data class ExploreCategoryTile(
    val title: String,
    val subtitle: String,
    val iconKind: Home3DIconKind,
    val tint: Color,
    val onClick: () -> Unit
)

@Composable
private fun ActivityCounterTile(
    count: Int,
    label: String,
    iconKind: Home3DIconKind,
    accent: Color,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.08f),
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    )
                )
            )
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Service3DBadgeIcon(
            kind = iconKind,
            accent = accent,
            modifier = Modifier.size(30.dp)
        )
        AnimatedCounterText(
            targetValue = count,
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = accent,
            reducedMotion = reducedMotion
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun Explore3DCategoryCard(
    tile: ExploreCategoryTile,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, tile.tint.copy(alpha = 0.16f)),
        shadowElevation = 3.dp,
        modifier = modifier
            .luxuryBounceClick { tile.onClick() }
            .testTag("category_tile_${tile.title.lowercase().replace(" ", "_")}")
    ) {
        Column(
            modifier = Modifier.padding(11.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(tile.tint.copy(alpha = 0.10f))
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                Service3DBadgeIcon(
                    kind = tile.iconKind,
                    accent = tile.tint,
                    modifier = Modifier.size(34.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = tile.title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = tile.subtitle,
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
private fun Popular3DServiceCard(
    service: LegalServiceItem,
    onClick: () -> Unit
) {
    val (iconKind, accent) = when (service.id) {
        "court_marriage" -> Home3DIconKind.COURT_DOCS to VakilCrimson
        "rent_agreement" -> Home3DIconKind.AGREEMENTS to LuxuryRoyalBlue
        "vehicle_challan" -> Home3DIconKind.COURT_DOCS to LuxurySuccess
        "gst_reg", "itr_filing", "gst_returns" -> Home3DIconKind.TAX_GST to LuxuryRoyalBlue
        "trademark_reg" -> Home3DIconKind.INTELLECTUAL_PROP to LuxuryViolet
        else -> Home3DIconKind.COMPANY_REG to LuxuryNavyPrimary
    }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
        modifier = Modifier
            .width(256.dp)
            .luxuryBounceClick { onClick() }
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
                Service3DBadgeIcon(
                    kind = iconKind,
                    accent = accent,
                    modifier = Modifier.size(42.dp)
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = LuxuryGold.copy(alpha = 0.18f),
                    border = BorderStroke(0.8.dp, LuxuryGold.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = VakilAmber,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = service.rating,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = VakilOnGold
                        )
                    }
                }
            }

            Text(
                text = service.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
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
                    tint = LuxurySuccess,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = service.turnaroundLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = LuxurySuccess,
                    fontWeight = FontWeight.Bold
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
                    shape = RoundedCornerShape(12.dp),
                    color = LuxuryNavyPrimary,
                    border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.65f))
                ) {
                    Text(
                        text = "Apply Now",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = LuxuryGold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun Tool3DActionCard(
    iconKind: Home3DIconKind,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.22f)),
        shadowElevation = 4.dp,
        modifier = modifier.luxuryBounceClick { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Service3DBadgeIcon(
                kind = iconKind,
                accent = accent,
                modifier = Modifier.size(44.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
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
