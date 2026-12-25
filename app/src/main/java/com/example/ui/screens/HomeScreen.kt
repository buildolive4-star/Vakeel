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
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.Calculate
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
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.example.data.VakeelDeskAcademyData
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
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.ui.theme.LuxurySuccess
import com.example.ui.theme.LuxuryViolet
import com.example.ui.theme.VakilGold
import com.example.ui.theme.VakilOnGold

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
    verifiedTicketAdvocates: List<ProfessionalProfileEntity> = emptyList(),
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
            onOpenEmergencyHelp = onOpenEmergencyHelp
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
            onGoToConsult = onGoToConsult
        )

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
                onClick = onOpenCaCsCatalog,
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

        // 5b. VERIFIED TICKET ADVOCATES SPOTLIGHT
        if (verifiedTicketAdvocates.isNotEmpty()) {
            HomeSectionLabel(title = "VERIFIED TICKET ADVOCATES", modifier = Modifier.padding(horizontal = 14.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                verifiedTicketAdvocates.take(3).forEach { adv ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFECFDF5),
                        border = BorderStroke(1.dp, LuxurySuccess.copy(alpha = 0.45f)),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .luxuryBounceClick { onOpenVehicleChallan() }
                            .testTag("home_ticket_advocate_${adv.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            androidx.compose.foundation.layout.Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(LuxuryNavyPrimary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = "Verified Ticket Advocate",
                                    tint = LuxuryGold,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = adv.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = LuxuryNavyObsidian,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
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
                                    text = "${adv.city} • ${adv.experienceYears} yrs • ${adv.licenseNumber}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = Color(0xFF065F46),
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = adv.practiceArea,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                    color = LuxuryNavyPrimary.copy(alpha = 0.72f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = LuxuryNavyPrimary,
                                border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.65f)),
                                onClick = { onGoToConsult() },
                                modifier = Modifier.testTag("home_ticket_advocate_consult_${adv.id}")
                            ) {
                                androidx.compose.foundation.layout.Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp)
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

        // 6. AI & CASE TOOLS (Balanced 2-card row; Drafts accessible via Quick Access & Hub)
        HomeSectionLabel(title = "AI & CASE TOOLS", modifier = Modifier.padding(horizontal = 14.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.Transparent,
                border = BorderStroke(1.2.dp, LuxuryGold.copy(alpha = 0.80f)),
                shadowElevation = 5.dp,
                modifier = Modifier
                    .weight(1.1f)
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
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = "Ask Legal AI",
                        tint = LuxuryGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ask Legal AI",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "हिंदी / English Counsel",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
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
                border = BorderStroke(1.dp, LuxuryRoyalBlue.copy(alpha = 0.34f)),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .weight(1f)
                    .luxuryBounceClick { onOpenCaseTracker() }
                    .testTag("home_case_tracker_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TrackChanges,
                        contentDescription = "Case Status",
                        tint = LuxuryRoyalBlue,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Case Status",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryNavyObsidian,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "All Courts Portal",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = LuxuryRoyalBlue,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 7. FREE LEGAL RESOURCES (FIR Directory & National Legal Services)
        HomeSectionLabel(title = "FREE LEGAL RESOURCES", modifier = Modifier.padding(horizontal = 14.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {

            Surface(
                shape = RoundedCornerShape(15.dp),
                color = LuxuryNavyPrimary,
                border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.65f)),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .luxuryBounceClick { onOpenFirDirectory() }
                    .testTag("home_fir_directory_btn")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalPolice,
                            contentDescription = "Official FIR Search & Download Directory",
                            tint = LuxuryGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Official FIR Search & Download Directory",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "All 36 States & UTs • Direct FIR & Digital Police",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = LuxuryGoldChampagne,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Open Official FIR Directory",
                        tint = LuxuryGold,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(15.dp),
                color = Color(0xFFECFDF5),
                border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.45f)),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .luxuryBounceClick { onOpenNationalLegalServices() }
                    .testTag("home_national_legal_services_btn")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalance,
                            contentDescription = "National Legal Services Directory",
                            tint = Color(0xFF065F46),
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "National Legal Services Directory",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF064E3B),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "41 Govt Portals • Tele-Law • NALSA • eCourts • RTI",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = Color(0xFF047857),
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Open National Legal Services Directory",
                        tint = Color(0xFF065F46),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // 8. LEARNING & CAREER (VakeelDesk Academy banner on top, 4 category buttons below)
        HomeSectionLabel(title = "LEARNING & CAREER", modifier = Modifier.padding(horizontal = 14.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(15.dp),
                color = Color(0xFFFFFBF0),
                border = BorderStroke(1.2.dp, LuxuryGold.copy(alpha = 0.85f)),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .luxuryBounceClick { onOpenAcademyTab(0) }
                    .testTag("home_law_courses_btn")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        androidx.compose.foundation.layout.Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(LuxuryNavyPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.School,
                                contentDescription = "VakeelDesk Academy",
                                tint = LuxuryGold,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "VakeelDesk Academy",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = LuxuryNavyObsidian,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "DBRAU Admissions • BA.LL.B • ₹2,000/mo EMI • Free Hostel",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = LuxuryRoyalBlue,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Surface(shape = RoundedCornerShape(50), color = VakilGold) {
                        Text(
                            text = "Apply",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = VakilOnGold,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AcademyCategoryCard(
                    title = "FREE Courses",
                    badge = "17 Certificates",
                    icon = Icons.Rounded.MenuBook,
                    accent = Color(0xFF065F46),
                    bgColor = Color(0xFFECFDF5),
                    onClick = { onOpenAcademyTab(1) },
                    testTag = "home_free_courses_btn",
                    modifier = Modifier.weight(1f)
                )
                AcademyCategoryCard(
                    title = "AIBE Prep",
                    badge = "MCQ & Bare Acts",
                    icon = Icons.Rounded.Quiz,
                    accent = LuxuryNavyPrimary,
                    bgColor = Color(0xFFEEF2FF),
                    onClick = { onOpenAcademyTab(2) },
                    testTag = "home_aibe_prep_btn",
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AcademyCategoryCard(
                    title = "AOR Prep",
                    badge = "SC AOR & SCR",
                    icon = Icons.Rounded.Verified,
                    accent = Color(0xFF7C3AED),
                    bgColor = Color(0xFFF5F3FF),
                    onClick = { onOpenAcademyTab(3) },
                    testTag = "home_aor_prep_btn",
                    modifier = Modifier.weight(1f)
                )
                AcademyCategoryCard(
                    title = "Judiciary Prep",
                    badge = "24 Free Portals",
                    icon = Icons.Rounded.Balance,
                    accent = Color(0xFF9A3412),
                    bgColor = Color(0xFFFFF7ED),
                    onClick = { onOpenAcademyTab(4) },
                    testTag = "home_judiciary_btn",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 9. VAKEELDESK ECOSYSTEM (Lawyer's Loan, Doc. Dispatch, Health & Wellness, LawMart Store)
        HomeSectionLabel(title = "VAKEELDESK ECOSYSTEM", modifier = Modifier.padding(horizontal = 14.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val ecoList = VakeelDeskAcademyData.ecosystemLinks
            ecoList.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pair.forEach { eco ->
                        val (iconVec, accentCol, bgCol) = when (eco.id) {
                            "lawyers_loan" -> Triple(Icons.Rounded.AccountBalanceWallet, LuxuryNavyPrimary, Color(0xFFF2F7FF))
                            "doc_dispatch" -> Triple(Icons.Rounded.LocalShipping, Color(0xFFB45309), Color(0xFFFFFBEB))
                            "health_wellness" -> Triple(Icons.Rounded.HealthAndSafety, Color(0xFF047857), Color(0xFFECFDF5))
                            else -> Triple(Icons.Rounded.Storefront, LuxuryViolet, Color(0xFFF5F3FF))
                        }
                        EcosystemHomeCard(
                            title = eco.title,
                            subtitle = eco.subtitle,
                            icon = iconVec,
                            accent = accentCol,
                            bgColor = bgCol,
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
    badge: String,
    icon: ImageVector,
    accent: Color,
    bgColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        shadowElevation = 2.dp,
        modifier = modifier
            .luxuryBounceClick { onClick() }
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                    fontWeight = FontWeight.ExtraBold,
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                    color = LuxuryNavyPrimary.copy(alpha = 0.72f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun EcosystemHomeCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    bgColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.30f)),
        shadowElevation = 2.dp,
        modifier = modifier
            .luxuryBounceClick { onClick() }
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                    fontWeight = FontWeight.ExtraBold,
                    color = LuxuryNavyObsidian,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                    color = accent,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

