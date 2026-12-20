package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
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
import com.example.ui.components.CompactActivityStrip
import com.example.ui.components.CompactSearchPill
import com.example.ui.components.ConsultationHeroBanner
import com.example.ui.components.DesireKidsTrustFooter
import com.example.ui.components.HomeNotificationsSheet
import com.example.ui.components.LuxuryHomeHeader
import com.example.ui.components.QuickLegalActionsSection
import com.example.ui.components.SingleScreenQuickHub
import com.example.ui.components.SmartSearchModalSheet
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.example.ui.components.luxuryBounceClick
import com.example.ui.components.luxurySheenSweep
import com.example.ui.components.rememberGlowPulse
import com.example.ui.components.rememberLuxuryMotionPhase
import com.example.ui.components.rememberReducedMotion
import com.example.ui.theme.LuxuryBorderSubtle
import com.example.ui.theme.LuxuryGlassSurface
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryGoldChampagne
import com.example.ui.theme.LuxuryNavyObsidian
import com.example.ui.theme.LuxuryNavyPrimary
import com.example.ui.theme.LuxuryNavyRoyal
import com.example.ui.theme.LuxuryRoyalBlue
import com.example.ui.theme.LuxuryViolet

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
    onOpenAiAssistant: () -> Unit = {},
    onOpenDocGenerator: () -> Unit = {},
    onOpenCaseTracker: () -> Unit = {},
    onOpenEmergencyHelp: () -> Unit = {},
    onOpenLawCourses: () -> Unit = {},
    onOpenEsahayakStamp: () -> Unit = {},
    onShowMessage: (String) -> Unit = {}
) {
    val reducedMotion = rememberReducedMotion()
    val motionPhase by rememberLuxuryMotionPhase(reducedMotion)
    val glowPulse by rememberGlowPulse(reducedMotion)

    var showNotificationsSheet by remember { mutableStateOf(false) }
    var showSearchSheet by remember { mutableStateOf(false) }
    var triggerVoiceInSearch by remember { mutableStateOf(false) }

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
    val roleLabel = when (AccountRole.fromKey(session?.role ?: "GUEST")) {
        AccountRole.ADMIN -> "Admin"
        AccountRole.PROFESSIONAL -> "ADV/CA/CS"
        AccountRole.CLIENT -> session?.displayName?.split(" ")?.firstOrNull().orEmpty().ifEmpty { "Account" }
        AccountRole.GUEST -> "Sign In"
    }

    // Single-screen compact dashboard so everything is reachable without vertical scrolling
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 8.dp)
            .testTag("home_screen_list"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // 1. Bright Sky-Courthouse Hero + Top Brand Bar + Availability Strip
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
            onOpenEmergencyHelp = onOpenEmergencyHelp
        )

        // Compact 1-Line Partner Leads Banner when logged in as ADV/CA/CS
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
                            color = androidx.compose.ui.graphics.Color.White
                        )
                    }
                    Text(
                        text = "Open →",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = LuxuryGold
                    )
                }
            }
        }

        // 2. Unified Quick Legal Actions Card (3 Pastel 3D Cards + 2 Wide Access Cards)
        QuickLegalActionsSection(
            courtMarriagePrice = courtMarriagePrice,
            rentAgreementPrice = rentAgreementPrice,
            challanPrice = challanPrice,
            caCsCatalogCount = caCsCatalogCount,
            directoryAdvocatesCount = directoryAdvocatesCount,
            phase = motionPhase,
            pulse = glowPulse,
            reducedMotion = reducedMotion,
            onOpenCourtMarriage = onOpenCourtMarriage,
            onOpenRentAgreement = onOpenRentAgreement,
            onOpenVehicleChallan = onOpenVehicleChallan,
            onOpenCaCsCatalog = onOpenCaCsCatalog,
            onGoToDirectory = onGoToDirectory
        )

        // 2B. Compact Smart Legal Suite Strip (AI Legal Assistant + Document Generator + Case Tracker)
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
                border = BorderStroke(1.1.dp, LuxuryGold.copy(alpha = 0.72f)),
                shadowElevation = 5.dp,
                modifier = Modifier
                    .weight(1.28f)
                    .luxuryBounceClick { onOpenAiAssistant() }
                    .testTag("home_ai_legal_assistant_btn")
            ) {
                Row(
                    modifier = Modifier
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
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = "AI Legal Assistant",
                        tint = LuxuryGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "AI Legal Help",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "हिंदी / EN Ask AI",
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
                color = LuxuryGlassSurface,
                border = BorderStroke(1.dp, LuxuryViolet.copy(alpha = 0.34f)),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .weight(0.92f)
                    .luxuryBounceClick { onOpenDocGenerator() }
                    .testTag("home_doc_generator_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Description,
                        contentDescription = "Legal Document Generator",
                        tint = LuxuryViolet,
                        modifier = Modifier.size(17.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Doc Draft",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryNavyObsidian,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "NDA, POA",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = LuxuryViolet,
                            maxLines = 1
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = LuxuryGlassSurface,
                border = BorderStroke(1.dp, LuxuryRoyalBlue.copy(alpha = 0.34f)),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .weight(0.92f)
                    .luxuryBounceClick { onOpenCaseTracker() }
                    .testTag("home_case_tracker_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TrackChanges,
                        contentDescription = "Court Case Tracker",
                        tint = LuxuryRoyalBlue,
                        modifier = Modifier.size(17.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Case Track",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryNavyObsidian,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Hearings",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = LuxuryRoyalBlue,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // 2C. Law Courses (BA.LL.B / LL.M Admission + FREE Courses) Banner
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFFFFFBF0),
            border = BorderStroke(1.1.dp, LuxuryGold.copy(alpha = 0.72f)),
            shadowElevation = 3.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .luxuryBounceClick { onOpenLawCourses() }
                .testTag("home_law_courses_btn")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.School,
                        contentDescription = "Law Courses & Admissions",
                        tint = LuxuryNavyPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "BA.LL.B / LL.M Admission + FREE Courses",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryNavyObsidian,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Dr. Bhimrao Ambedkar Univ. • Reg ₹1,000 • ₹25k/yr • Free Hostel • EMI",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = LuxuryRoyalBlue,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "Open Law Courses",
                    tint = LuxuryNavyPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // 2D. eSahayak e-Stamp API v2.1 Desk Banner
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFFF2F7FF),
            border = BorderStroke(1.dp, LuxuryRoyalBlue.copy(alpha = 0.38f)),
            shadowElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .luxuryBounceClick { onOpenEsahayakStamp() }
                .testTag("home_esahayak_stamp_btn")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = "eSahayak e-Stamp Desk",
                        tint = LuxuryRoyalBlue,
                        modifier = Modifier.size(21.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Official e-Stamp Desk (eSahayak API v2.1)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryNavyObsidian,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Live state availability • Quote & validate • PDF certificates",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = LuxuryRoyalBlue,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "Open e-Stamp Desk",
                    tint = LuxuryRoyalBlue,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // 3. Compact Smart Search Pill + Voice Button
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

        // 4. BAR & ICAI VERIFIED DESK Dark Navy Banner with 3D Golden Justice Scales
        ConsultationHeroBanner(
            pricingConfig = pricingConfig,
            phase = motionPhase,
            pulse = glowPulse,
            reducedMotion = reducedMotion,
            onGoToConsult = onGoToConsult
        )

        // 5. Compact 1-Line Activity Strip (Animated Counters + Track CTA)
        CompactActivityStrip(
            activeApps = activeApps,
            upcomingCalls = upcomingCalls,
            pendingTasks = pendingTasks,
            reducedMotion = reducedMotion,
            onGoToFilings = onGoToFilings,
            onOpenTrackRequest = onOpenTrackRequest
        )

        // 6. Interactive Single-Screen Quick Hub (Categories, Popular, Solutions, Tools, Partners, Reviews & FAQ)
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
}
