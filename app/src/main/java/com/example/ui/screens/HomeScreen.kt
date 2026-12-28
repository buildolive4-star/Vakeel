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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.LocalPolice
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AccountRole
import com.example.data.ActiveSession
import com.example.data.AppContentConfig
import com.example.data.AppPricingConfig
import com.example.data.ClientReview
import com.example.data.ComplianceTask
import com.example.data.DynamicResourceEntity
import com.example.data.ExpertConsultation
import com.example.data.ExpertRole
import com.example.data.LegalServiceItem
import com.example.data.ProfessionalProfileEntity
import com.example.data.ServiceApplication
import com.example.data.ServiceCategory
import com.example.data.VakeelDeskAcademyData
import com.example.ui.components.AdvocateVisitingCardData
import com.example.ui.components.AdvocateVisitingCardSheet
import com.example.ui.components.CompactActivityStrip
import com.example.ui.components.CompactSearchPill
import com.example.ui.components.ConsultationHeroBanner
import com.example.ui.components.DesireKidsTrustFooter
import com.example.ui.components.HomeNotificationsSheet
import com.example.ui.components.LuxuryHomeHeader
import com.example.ui.components.QuickLegalActionsSection
import com.example.ui.components.SingleScreenQuickHub
import com.example.ui.components.SmartSearchModalSheet
import com.example.ui.components.UploadedPhotoAvatar
import com.example.ui.components.luxuryBounceClick
import com.example.ui.components.luxurySheenSweep
import com.example.ui.components.rememberGlowPulse
import com.example.ui.components.rememberLocalImageBitmap
import com.example.ui.components.rememberLuxuryMotionPhase
import com.example.ui.components.rememberReducedMotion
import com.example.ui.components.toVisitingCardData
import com.example.ui.theme.LuxuryBorderSubtle
import com.example.ui.theme.LuxuryGlassSurface
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryGoldChampagne
import com.example.ui.theme.LuxuryNavyObsidian
import com.example.ui.theme.LuxuryNavyPrimary
import com.example.ui.theme.LuxuryNavyRoyal
import com.example.ui.theme.LuxuryRoyalBlue
import com.example.ui.theme.LuxurySuccess
import com.example.ui.theme.LuxuryViolet
import com.example.ui.theme.VakilGold
import com.example.ui.theme.VakilOnGold

@Composable
fun HomeScreen(
    session: ActiveSession?,
    professionalProfile: ProfessionalProfileEntity?,
    pricingConfig: AppPricingConfig,
    contentConfig: AppContentConfig = AppContentConfig(),
    dynamicResources: List<DynamicResourceEntity> = emptyList(),
    approvedExperts: List<ProfessionalProfileEntity> = emptyList(),
    services: List<LegalServiceItem>,
    caCsCatalogCount: Int,
    directoryAdvocatesCount: Int,
    applications: List<ServiceApplication>,
    consultations: List<ExpertConsultation>,
    compliances: List<ComplianceTask>,
    reviews: List<ClientReview>,
    verifiedTicketAdvocates: List<ProfessionalProfileEntity> = emptyList(),
    onOpenCourtMarriage: () -> Unit,
    onOpenRentAgreement: () -> Unit,
    onOpenVehicleChallan: () -> Unit,
    onOpenPropertyRegistration: () -> Unit = {},
    onOpenPropertyVerification: () -> Unit = {},
    onOpenEnotary: () -> Unit = {},
    onOpenCaCsCatalog: () -> Unit,
    onGoToCaCsExperts: () -> Unit = {},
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
    onOpenAiAssistant: () -> Unit = {},
    onOpenDocGenerator: () -> Unit = {},
    onOpenCaseTracker: () -> Unit = {},
    onOpenEmergencyHelp: () -> Unit = {},
    onOpenLawCourses: () -> Unit = {},
    onOpenAcademyTab: (Int) -> Unit = { onOpenLawCourses() },
    onOpenEsahayakStamp: () -> Unit = {},
    onOpenFirDirectory: () -> Unit = {},
    onOpenNationalLegalServices: () -> Unit = {},
    onShowMessage: (String) -> Unit = {}
) {
    val reducedMotion = rememberReducedMotion()
    val motionPhase by rememberLuxuryMotionPhase(reducedMotion)
    val glowPulse by rememberGlowPulse(reducedMotion)

    var showNotificationsSheet by remember { mutableStateOf(false) }
    var showSearchSheet by remember { mutableStateOf(false) }
    var triggerVoiceInSearch by remember { mutableStateOf(false) }
    var selectedVisitingCard by remember { mutableStateOf<AdvocateVisitingCardData?>(null) }

    val activeApps = applications.count { it.status != "COMPLETED" && it.status != "CANCELLED" }
    val upcomingCalls = consultations.count { it.status == "SCHEDULED" }
    val pendingTasks = compliances.count { !it.completed }
    val popularServices = remember(services) {
        services.filter { it.popular }.ifEmpty { services.take(6) }
    }

    val courtMarriagePrice = services.firstOrNull { it.id == "court_marriage" }?.startingPriceInr ?: 101L
    val rentAgreementPrice = services.firstOrNull { it.id == "rent_agreement" }?.startingPriceInr ?: 499L
    val challanPrice = services.firstOrNull { it.id == "vehicle_challan" }?.startingPriceInr ?: 299L

    val isPro = session?.role == AccountRole.PROFESSIONAL.key
    val friendlyFirstName = remember(session?.displayName) {
        val skipPrefixes = setOf("md", "md.", "mohd", "mohd.", "mr", "mr.", "ms", "ms.", "dr", "dr.", "adv", "adv.", "smt", "shri")
        val tokens = session?.displayName.orEmpty().split(Regex("\\s+")).filter { it.isNotBlank() }
        tokens.firstOrNull { it.lowercase() !in skipPrefixes } ?: tokens.firstOrNull().orEmpty()
    }
    val roleLabel = when (AccountRole.fromKey(session?.role ?: "GUEST")) {
        AccountRole.ADMIN -> "Admin"
        AccountRole.CO_ADMIN -> "Co-Admin"
        AccountRole.PROFESSIONAL -> "ADV/CA/CS"
        AccountRole.CLIENT -> friendlyFirstName.ifEmpty { "Account" }
        AccountRole.GUEST -> "Sign In"
    }

    val homeContext = androidx.compose.ui.platform.LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 8.dp)
            .testTag("home_screen_list"),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        // 1. Hero Header + Availability Chips
        LuxuryHomeHeader(
            session = session,
            roleLabel = roleLabel,
            activeNotificationCount = activeApps + upcomingCalls + pendingTasks,
            phase = motionPhase,
            pulse = glowPulse,
            reducedMotion = reducedMotion,
            onOpenNotifications = { showNotificationsSheet = true },
            onOpenSearchShortcut = {
                triggerVoiceInSearch = false
                showSearchSheet = true
            },
            onOpenAuthSwitch = onOpenAuthSwitch,
            onGoToConsult = onGoToConsult,
            onOpenMatchEnquiry = { onOpenMatchEnquiry("General Legal Consultation") },
            onOpenTrackRequest = onOpenTrackRequest,
            onOpenEmergencyHelp = onOpenEmergencyHelp,
            contentConfig = contentConfig
        )

        // 2. Top Search Bar
        CompactSearchPill(
            pulse = glowPulse,
            onOpenSearchSheet = {
                triggerVoiceInSearch = false
                showSearchSheet = true
            },
            onVoiceSearchClick = {
                triggerVoiceInSearch = true
                showSearchSheet = true
            }
        )

        // 3. Priority Consult Banner
        ConsultationHeroBanner(
            pricingConfig = pricingConfig,
            phase = motionPhase,
            pulse = glowPulse,
            reducedMotion = reducedMotion,
            onGoToConsult = onGoToConsult,
            contentConfig = contentConfig
        )

        if (contentConfig.liveAnnouncement.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFFFFBEB),
                border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.7f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .testTag("home_live_announcement")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Campaign,
                        contentDescription = "Live Announcement",
                        tint = LuxuryNavyPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = contentConfig.liveAnnouncement,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = LuxuryNavyObsidian,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        val homeBanners = remember(dynamicResources) {
            dynamicResources.filter { it.resourceType == "HOME_BANNER" }
        }
        if (homeBanners.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(homeBanners, key = { it.id }) { banner ->
                    val bannerBitmap = rememberLocalImageBitmap(banner.imagePath, maxDimensionPx = 900)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = LuxuryNavyPrimary,
                        border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.65f)),
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .width(276.dp)
                            .luxuryBounceClick {
                                if (banner.targetUrl.isNotBlank()) {
                                    runCatching {
                                        homeContext.startActivity(
                                            android.content.Intent(
                                                android.content.Intent.ACTION_VIEW,
                                                android.net.Uri.parse(banner.targetUrl)
                                            )
                                        )
                                    }
                                }
                            }
                            .testTag("home_promo_banner_${banner.id}")
                    ) {
                        Column {
                            if (bannerBitmap != null) {
                                Image(
                                    bitmap = bannerBitmap,
                                    contentDescription = banner.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(104.dp)
                                )
                            }
                            Column(
                                modifier = Modifier.padding(11.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                if (banner.badge.isNotBlank()) {
                                    Surface(shape = RoundedCornerShape(50), color = VakilGold) {
                                        Text(
                                            text = banner.badge.uppercase(),
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                                            fontWeight = FontWeight.ExtraBold,
                                            color = VakilOnGold,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = banner.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (banner.subtitle.isNotBlank()) {
                                    Text(
                                        text = banner.subtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LuxuryGoldChampagne,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (professionalProfile != null || isPro) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = LuxuryNavyPrimary,
                border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .clickable { onOpenPartnerLeads() }
                    .testTag("open_partner_leads_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Gavel, contentDescription = null, tint = LuxuryGold, modifier = Modifier.size(15.dp))
                        Text(
                            text = "Partner Desk • Accept Leads ($activeApps)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Text(
                        text = "Open >",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = LuxuryGold
                    )
                }
            }
        }

        // 4. QUICK ACCESS (Compact 4-button row matching structured category layout)
        HomeSectionLabel(title = "QUICK ACCESS", modifier = Modifier.padding(horizontal = 14.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickAccessMiniButton(
                label = "Advocates",
                icon = Icons.Rounded.Gavel,
                tint = LuxuryNavyPrimary,
                onClick = onGoToDirectory,
                testTag = "quick_access_advocates",
                modifier = Modifier.weight(1f)
            )
            QuickAccessMiniButton(
                label = "CA / CS",
                icon = Icons.Rounded.Calculate,
                tint = LuxuryViolet,
                onClick = onGoToCaCsExperts,
                testTag = "quick_access_cacs",
                modifier = Modifier.weight(1f)
            )
            QuickAccessMiniButton(
                label = "Drafts",
                icon = Icons.Rounded.Description,
                tint = Color(0xFF047857),
                onClick = onOpenDocGenerator,
                testTag = "quick_access_drafts",
                modifier = Modifier.weight(1f)
            )
            QuickAccessMiniButton(
                label = "Case Track",
                icon = Icons.Rounded.TrackChanges,
                tint = LuxuryRoyalBlue,
                onClick = onOpenCaseTracker,
                testTag = "quick_access_case_track",
                modifier = Modifier.weight(1f)
            )
        }

        // 5. LEGAL SERVICES (Flagship Services Deck)
        HomeSectionLabel(title = "LEGAL SERVICES", modifier = Modifier.padding(horizontal = 14.dp))
        QuickLegalActionsSection(
            courtMarriagePrice = courtMarriagePrice,
            rentAgreementPrice = rentAgreementPrice,
            challanPrice = challanPrice,
            propertyRegistrationPrice = 499L,
            caCsCatalogCount = caCsCatalogCount,
            directoryAdvocatesCount = directoryAdvocatesCount,
            phase = motionPhase,
            pulse = glowPulse,
            reducedMotion = reducedMotion,
            onOpenCourtMarriage = onOpenCourtMarriage,
            onOpenRentAgreement = onOpenRentAgreement,
            onOpenVehicleChallan = onOpenVehicleChallan,
            onOpenPropertyRegistration = onOpenPropertyRegistration,
            onOpenPropertyVerification = onOpenPropertyVerification,
            onOpenCaCsCatalog = onOpenCaCsCatalog,
            onGoToDirectory = onGoToDirectory,
            contentConfig = contentConfig
        )

        // 5b. RECOMMENDED & VERIFIED LEGAL / TAX EXPERTS SLIDER
        val recommendedSliderExperts = remember(approvedExperts, verifiedTicketAdvocates) {
            (approvedExperts.filter { it.isRecommended } + verifiedTicketAdvocates)
                .distinctBy { it.id }
                .ifEmpty { approvedExperts }
        }
        if (recommendedSliderExperts.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                HomeSectionLabel(
                    title = "VERIFIED LEGAL & TAX EXPERTS",
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "See all >",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = LuxuryRoyalBlue,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { onGoToConsult() }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_recommended_experts_slider")
            ) {
                items(recommendedSliderExperts, key = { it.id }) { adv ->
                    val roleOption = ExpertRole.fromKey(adv.role)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White,
                        border = BorderStroke(
                            1.1.dp,
                            if (adv.isTicketVerified) LuxurySuccess.copy(alpha = 0.55f) else LuxuryGold.copy(alpha = 0.6f)
                        ),
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .width(262.dp)
                            .luxuryBounceClick { selectedVisitingCard = adv.toVisitingCardData() }
                            .testTag("home_ticket_advocate_${adv.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                UploadedPhotoAvatar(
                                    photoPath = adv.photoPath,
                                    fallbackMonogram = adv.name.trim().take(2).uppercase().ifBlank { "VD" },
                                    contentDescription = adv.name,
                                    size = 46.dp,
                                    cornerRadius = 12.dp
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Surface(shape = RoundedCornerShape(50), color = LuxuryNavyPrimary) {
                                            Text(
                                                text = roleOption.shortCode,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                                                fontWeight = FontWeight.ExtraBold,
                                                color = LuxuryGold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        Surface(shape = RoundedCornerShape(50), color = LuxurySuccess) {
                                            Text(
                                                text = "VERIFIED",
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = adv.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = LuxuryNavyObsidian,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${adv.city} • ${adv.experienceYears} yrs • ${adv.licenseNumber}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = Color(0xFF065F46),
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Text(
                                text = adv.practiceArea,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                color = LuxuryNavyPrimary.copy(alpha = 0.82f),
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = adv.chargesLabel.ifBlank { "Audio ₹99 • Video ₹499" },
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = LuxuryRoyalBlue,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = LuxuryNavyPrimary,
                                    border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.65f)),
                                    onClick = {
                                        if (roleOption == ExpertRole.CA || roleOption == ExpertRole.CS) {
                                            onGoToCaCsExperts()
                                        } else {
                                            onGoToConsult()
                                        }
                                    },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("home_ticket_advocate_consult_${adv.id}")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    ) {
                                        Text(
                                            text = "Consult",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = LuxuryGoldChampagne,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. AI & CASE TOOLS (Ask Legal AI + eNotary + Case Status matching user Home sample)
        HomeSectionLabel(title = "AI & CASE TOOLS", modifier = Modifier.padding(horizontal = 14.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.Transparent,
                border = BorderStroke(1.2.dp, LuxuryGold.copy(alpha = 0.80f)),
                shadowElevation = 5.dp,
                modifier = Modifier
                    .weight(1.18f)
                    .height(62.dp)
                    .luxuryBounceClick { onOpenAiAssistant() }
                    .testTag("home_ai_legal_assistant_btn")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(LuxuryNavyObsidian, LuxuryNavyPrimary, LuxuryNavyRoyal)
                            )
                        )
                        .luxurySheenSweep(
                            phase = motionPhase,
                            reducedMotion = reducedMotion,
                            sheenColor = LuxuryGoldChampagne,
                            alpha = 0.24f
                        )
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = "Ask Legal AI",
                        tint = LuxuryGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ask Legal AI",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.5.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "हिंदी / English",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = LuxuryGoldChampagne,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFFFFBF0),
                border = BorderStroke(1.2.dp, LuxuryGold.copy(alpha = 0.85f)),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .weight(0.76f)
                    .height(62.dp)
                    .luxuryBounceClick { onOpenEnotary() }
                    .testTag("home_enotary_btn")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_sticker_advocate_gavel),
                        contentDescription = "eNotary",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "eNotary",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        fontWeight = FontWeight.ExtraBold,
                        color = LuxuryNavyObsidian,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = LuxuryGlassSurface,
                border = BorderStroke(1.dp, LuxuryRoyalBlue.copy(alpha = 0.34f)),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .weight(1.06f)
                    .height(62.dp)
                    .luxuryBounceClick { onOpenCaseTracker() }
                    .testTag("home_case_tracker_btn")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TrackChanges,
                        contentDescription = "Case Status",
                        tint = LuxuryRoyalBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Case Status",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.5.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryNavyObsidian,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "All Courts",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = LuxuryRoyalBlue,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 7. FREE LEGAL RESOURCES (FIR Search & Download + National Legal Services in 1 clean row)
        HomeSectionLabel(title = "FREE LEGAL RESOURCES", modifier = Modifier.padding(horizontal = 14.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(15.dp),
                color = LuxuryNavyPrimary,
                border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.65f)),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .weight(1f)
                    .luxuryBounceClick { onOpenFirDirectory() }
                    .testTag("home_fir_directory_btn")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalPolice,
                        contentDescription = "FIR Search & Download",
                        tint = LuxuryGold,
                        modifier = Modifier.size(19.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "FIR Search & Download",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp, lineHeight = 13.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "36 States & UTs",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = LuxuryGoldChampagne,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Open Official FIR Directory",
                        tint = LuxuryGold,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(15.dp),
                color = Color(0xFFECFDF5),
                border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.45f)),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .weight(1f)
                    .luxuryBounceClick { onOpenNationalLegalServices() }
                    .testTag("home_national_legal_services_btn")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccountBalance,
                        contentDescription = "National Legal Services",
                        tint = Color(0xFF065F46),
                        modifier = Modifier.size(19.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "National Legal Services",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp, lineHeight = 13.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF064E3B),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "41 Govt • NALSA • RTI",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = Color(0xFF047857),
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Open National Legal Services Directory",
                        tint = Color(0xFF065F46),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        // 8. LEARNING & CAREER (VakeelDesk Academy banner photo on top, 4 category buttons below)
        HomeSectionLabel(title = "LEARNING & CAREER", modifier = Modifier.padding(horizontal = 14.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val customAcademyBitmap = rememberLocalImageBitmap(contentConfig.academyBannerPath, maxDimensionPx = 900)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFFFFBF0),
                border = BorderStroke(1.2.dp, LuxuryGold.copy(alpha = 0.85f)),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .luxuryBounceClick { onOpenAcademyTab(0) }
                    .testTag("home_law_courses_btn")
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(126.dp)
                            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                            .background(LuxuryNavyPrimary)
                    ) {
                        if (customAcademyBitmap != null) {
                            Image(
                                bitmap = customAcademyBitmap,
                                contentDescription = "VakeelDesk Academy Law Admissions Poster",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.vakeeldesk_academy_poster),
                                contentDescription = "VakeelDesk Academy Law Admissions Poster",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = LuxuryNavyObsidian.copy(alpha = 0.88f),
                            border = BorderStroke(0.8.dp, LuxuryGold.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(8.dp)
                        ) {
                            Text(
                                text = "Admission Assistance",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                fontWeight = FontWeight.ExtraBold,
                                color = LuxuryGoldChampagne,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = contentConfig.academyTitle.ifBlank { "VakeelDesk Academy" },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = LuxuryNavyObsidian,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = contentConfig.academySubtitle.ifBlank { "DBRAU BA.LL.B • ₹2,000/mo EMI • Free Hostel" },
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, lineHeight = 14.sp),
                                color = LuxuryRoyalBlue,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(shape = RoundedCornerShape(50), color = VakilGold) {
                            Text(
                                text = "Apply",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = VakilOnGold,
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AcademyCategoryCard(
                    title = "FREE Courses",
                    icon = Icons.Rounded.MenuBook,
                    accent = Color(0xFF065F46),
                    onClick = { onOpenAcademyTab(1) },
                    testTag = "home_free_courses_btn",
                    modifier = Modifier.weight(1f)
                )
                AcademyCategoryCard(
                    title = "AIBE Prep",
                    icon = Icons.Rounded.Quiz,
                    accent = LuxuryNavyPrimary,
                    onClick = { onOpenAcademyTab(2) },
                    testTag = "home_aibe_prep_btn",
                    modifier = Modifier.weight(1f)
                )
                AcademyCategoryCard(
                    title = "AOR Prep",
                    icon = Icons.Rounded.Verified,
                    accent = Color(0xFF7C3AED),
                    onClick = { onOpenAcademyTab(3) },
                    testTag = "home_aor_prep_btn",
                    modifier = Modifier.weight(1f)
                )
                AcademyCategoryCard(
                    title = "Judiciary",
                    icon = Icons.Rounded.Balance,
                    accent = Color(0xFF9A3412),
                    onClick = { onOpenAcademyTab(4) },
                    testTag = "home_judiciary_btn",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 9. VAKEELDESK ECOSYSTEM (Single-row clean square icon tiles matching Quick Access)
        HomeSectionLabel(title = "VAKEELDESK ECOSYSTEM", modifier = Modifier.padding(horizontal = 14.dp))
        val ecoList = remember {
            VakeelDeskAcademyData.ecosystemLinks.filterNot { it.id == "health_wellness" }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ecoList.forEach { eco ->
                val (iconVec, accentCol) = when (eco.id) {
                    "lawyers_loan" -> Icons.Rounded.AccountBalanceWallet to LuxuryNavyPrimary
                    "doc_dispatch" -> Icons.Rounded.LocalShipping to Color(0xFFB45309)
                    "health_wellness" -> Icons.Rounded.HealthAndSafety to Color(0xFF047857)
                    else -> Icons.Rounded.Storefront to LuxuryViolet
                }
                EcosystemHomeCard(
                    title = eco.title,
                    icon = iconVec,
                    accent = accentCol,
                    onClick = {
                        runCatching {
                            homeContext.startActivity(
                                android.content.Intent(
                                    android.content.Intent.ACTION_VIEW,
                                    android.net.Uri.parse(eco.url)
                                )
                            )
                        }
                    },
                    testTag = "home_eco_${eco.id}",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 10. MY WORK SNAPSHOT & EXPLORE HUB
        HomeSectionLabel(title = "MY WORK & QUICK HUB", modifier = Modifier.padding(horizontal = 14.dp))
        CompactActivityStrip(
            activeApps = activeApps,
            upcomingCalls = upcomingCalls,
            pendingTasks = pendingTasks,
            reducedMotion = reducedMotion,
            onGoToFilings = onGoToFilings,
            onOpenTrackRequest = onOpenTrackRequest
        )

        SingleScreenQuickHub(
            services = services,
            popularServices = popularServices,
            reviews = reviews,
            isPro = isPro,
            onExploreCategory = onExploreCategory,
            onOpenService = onOpenService,
            onOpenMatchEnquiry = onOpenMatchEnquiry,
            onOpenNameChecker = onOpenNameChecker,
            onOpenCalculator = onOpenCalculator,
            onOpenAiAssistant = onOpenAiAssistant,
            onOpenDocGenerator = onOpenDocGenerator,
            onOpenCaseTracker = onOpenCaseTracker,
            onOpenEmergencyHelp = onOpenEmergencyHelp,
            onOpenFirDirectory = onOpenFirDirectory,
            onOpenNationalLegalServices = onOpenNationalLegalServices,
            onOpenPartnerLeads = onOpenPartnerLeads,
            onOpenAuthSwitch = onOpenAuthSwitch,
            onOpenWriteReview = onOpenWriteReview
        )

        DesireKidsTrustFooter(
            darkBackground = false,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
        )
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

    if (showSearchSheet) {
        SmartSearchModalSheet(
            services = services,
            initialVoiceTrigger = triggerVoiceInSearch,
            onOpenService = onOpenService,
            onGoToServices = onGoToServices,
            onShowMessage = onShowMessage,
            onDismiss = {
                showSearchSheet = false
                triggerVoiceInSearch = false
            }
        )
    }

    selectedVisitingCard?.let { cardData ->
        AdvocateVisitingCardSheet(
            card = cardData,
            onBookCallback = onGoToConsult,
            onDismiss = { selectedVisitingCard = null }
        )
    }
}

@Composable
private fun HomeSectionLabel(
    title: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .size(width = 3.dp, height = 13.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(LuxuryGold)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.5.sp,
                letterSpacing = 0.8.sp
            ),
            fontWeight = FontWeight.ExtraBold,
            color = LuxuryNavyPrimary
        )
    }
}

@Composable
private fun QuickAccessMiniButton(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.24f)),
        shadowElevation = 2.dp,
        modifier = modifier
            .luxuryBounceClick { onClick() }
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(tint.copy(alpha = 0.11f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tint,
                    modifier = Modifier.size(19.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                fontWeight = FontWeight.ExtraBold,
                color = LuxuryNavyObsidian,
                maxLines = 1,
                textAlign = TextAlign.Center,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AcademyCategoryCard(
    title: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.24f)),
        shadowElevation = 2.dp,
        modifier = modifier
            .luxuryBounceClick { onClick() }
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.11f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(19.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, lineHeight = 12.sp),
                fontWeight = FontWeight.ExtraBold,
                color = LuxuryNavyObsidian,
                maxLines = 1,
                textAlign = TextAlign.Center,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EcosystemHomeCard(
    title: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.24f)),
        shadowElevation = 2.dp,
        modifier = modifier
            .luxuryBounceClick { onClick() }
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.11f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(19.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                fontWeight = FontWeight.ExtraBold,
                color = LuxuryNavyObsidian,
                maxLines = 1,
                textAlign = TextAlign.Center,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

