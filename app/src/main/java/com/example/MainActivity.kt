package com.example

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.BusinessCenter
import androidx.compose.material.icons.outlined.FolderCopy
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.unit.sp
import com.example.ui.theme.VakilCrimson
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AccountRole
import com.example.data.AdminPolicy
import com.example.data.FirestoreCloudSync
import com.example.data.GoogleSignInHelper
import com.example.data.LegalServiceItem
import com.example.data.RecommendedSpecialist
import com.example.data.ServiceCategory
import com.example.data.UiState
import com.example.data.VakilsearchDatabase
import com.example.data.VakilsearchRepository
import com.example.data.VerificationStatus
import com.example.data.configureAppCheck
import com.example.data.parsedButtonControl
import com.example.ui.components.AdvocatePartnerLeadsSheet
import com.example.ui.components.AiLegalAssistantSheet
import com.example.ui.components.AllIndiaCourtsSheet
import com.example.ui.components.BciDisclaimerGateScreen
import com.example.ui.components.CourtMarriageSheet
import com.example.ui.components.EmergencyLegalHelpSheet
import com.example.ui.components.EnotaryAssuranceSheet
import com.example.ui.components.EsahayakStampSheet
import com.example.ui.components.LawCoursesSheet
import com.example.ui.components.LegalDocGeneratorSheet
import com.example.ui.components.MatchEnquirySheet
import com.example.ui.components.NameAndTrademarkCheckerSheet
import com.example.ui.components.NationalLegalServicesSheet
import com.example.ui.components.OfficialFirDirectorySheet
import com.example.ui.components.PartnerVisitingCardSheet
import com.example.ui.components.PendingRazorpayPayment
import com.example.ui.components.PropertyRegistrationSheet
import com.example.ui.components.PropertyVerificationSheet
import com.example.ui.components.RazorpayCheckoutSheet
import com.example.ui.components.RentAgreementSheet
import com.example.ui.components.StartupAndGstCalculatorSheet
import com.example.ui.components.TrackRequestSheet
import com.example.ui.components.VehicleChallanSheet
import com.example.ui.components.WriteReviewDialog
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ConsultScreen
import com.example.ui.screens.FilingsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ServiceApplicationSheet
import com.example.ui.screens.ServicesScreen
import com.example.ui.theme.LuxuryDockInactive
import com.example.ui.theme.LuxuryDockSurface
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryGoldBurnished
import com.example.ui.theme.LuxuryGoldChampagne
import com.example.ui.theme.LuxuryGoldDeep
import com.example.ui.theme.LuxuryGoldLight
import com.example.ui.theme.LuxuryNavyObsidian
import com.example.ui.theme.LuxuryNavyPrimary
import com.example.ui.theme.VakilOnGold
import com.example.ui.theme.VakilsearchTheme
import com.example.viewmodel.AiLegalViewModel
import com.example.viewmodel.VakilsearchViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            VakilsearchTheme {
                VakeelDeskAppRoot()
            }
        }
    }
}

private enum class MainTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", "Home", Icons.Filled.Home, Icons.Outlined.Home),
    SERVICES("services", "Services", Icons.Filled.BusinessCenter, Icons.Outlined.BusinessCenter),
    CONSULT("consult", "Consult", Icons.Filled.SupportAgent, Icons.Outlined.SupportAgent),
    FILINGS("filings", "My Work", Icons.Filled.FolderCopy, Icons.Outlined.FolderCopy),
    ADMIN("admin", "Admin", Icons.Filled.AdminPanelSettings, Icons.Outlined.AdminPanelSettings)
}

@Composable
private fun VakeelDeskAppRoot() {
    val viewModel: VakilsearchViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val db = VakilsearchDatabase.getInstance(app)
                val cloudSync = FirestoreCloudSync(app.applicationContext, db.vakilsearchDao())
                VakilsearchViewModel(VakilsearchRepository(db.vakilsearchDao(), cloudSync), app)
            }
        }
    )

    val aiViewModel: AiLegalViewModel = viewModel()
    val aiAssistantState by aiViewModel.assistantState.collectAsStateWithLifecycle()
    val aiDocDraftState by aiViewModel.docDraftState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val uiScope = rememberCoroutineScope()
    val hostContext = androidx.compose.ui.platform.LocalContext.current

    val sessionState by viewModel.activeSessionState.collectAsStateWithLifecycle()
    val hasAdminAccount by viewModel.hasAdminAccount.collectAsStateWithLifecycle()
    val adminAccounts by viewModel.adminAccounts.collectAsStateWithLifecycle()
    val savedGoogleAccounts by viewModel.savedGoogleAccounts.collectAsStateWithLifecycle()
    val pricingConfig by viewModel.pricingConfig.collectAsStateWithLifecycle()
    val contentConfig by viewModel.contentConfig.collectAsStateWithLifecycle()
    val dynamicResources by viewModel.dynamicResources.collectAsStateWithLifecycle()
    val activeServices by viewModel.activeServices.collectAsStateWithLifecycle()
    val allManagedServices by viewModel.allManagedServices.collectAsStateWithLifecycle()
    val approvedExperts by viewModel.approvedExperts.collectAsStateWithLifecycle()
    val allProfessionals by viewModel.allProfessionals.collectAsStateWithLifecycle()
    val currentProProfile by viewModel.currentProfessionalProfile.collectAsStateWithLifecycle()
    val caCsCatalog by viewModel.caCsCatalog.collectAsStateWithLifecycle()
    val directoryAdvocates by viewModel.directoryAdvocates.collectAsStateWithLifecycle()
    val reviews by viewModel.reviews.collectAsStateWithLifecycle()
    val visitingCards by viewModel.visitingCards.collectAsStateWithLifecycle()
    val broadcastNotifications by viewModel.broadcastNotifications.collectAsStateWithLifecycle()

    val profileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val applicationsState by viewModel.applicationsState.collectAsStateWithLifecycle()
    val consultationsState by viewModel.consultationsState.collectAsStateWithLifecycle()
    val compliancesState by viewModel.compliancesState.collectAsStateWithLifecycle()
    val trackedCasesState by viewModel.trackedCasesState.collectAsStateWithLifecycle()
    val eciSearchResults by viewModel.eciSearchResults.collectAsStateWithLifecycle()
    val esahayakState by viewModel.esahayakState.collectAsStateWithLifecycle()
    val cloudSyncStatus by viewModel.cloudSyncStatus.collectAsStateWithLifecycle()
    val isBusy by viewModel.busy.collectAsStateWithLifecycle()

    val panelMode = BuildConfig.APP_PANEL_MODE
    val isAdminOnlyBuild = panelMode == "ADMIN"
    val isUserOnlyBuild = panelMode == "USER"

    val uiContext = LocalContext.current
    val appContext = uiContext.applicationContext
    val disclaimerPrefs = remember(appContext) {
        appContext.getSharedPreferences("vakeeldesk_user_prefs", Context.MODE_PRIVATE)
    }
    var bciDisclaimerAccepted by remember {
        mutableStateOf(isAdminOnlyBuild || disclaimerPrefs.getBoolean("bci_disclaimer_accepted_v1", false))
    }
    var showOpeningSplash by remember { mutableStateOf(true) }

    LaunchedEffect(viewModel) {
        viewModel.feedback.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    if (showOpeningSplash) {
        com.example.ui.components.OpeningSplashScreen(
            onFinished = { showOpeningSplash = false }
        )
        return
    }

    if (!bciDisclaimerAccepted) {
        BciDisclaimerGateScreen(
            onAgree = {
                disclaimerPrefs.edit().putBoolean("bci_disclaimer_accepted_v1", true).apply()
                bciDisclaimerAccepted = true
            }
        )
        return
    }

    when (val sState = sessionState) {
        is UiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return
        }
        is UiState.Error -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(sState.message, color = MaterialTheme.colorScheme.error)
            }
            return
        }
        is UiState.Success -> {
            val activeSession = sState.data
            val activeRole = AccountRole.fromKey(activeSession?.role.orEmpty())
            val isMainAdmin = activeRole == AccountRole.ADMIN
            val hasAdminAccess = activeRole.hasAdminAccess()

            if (activeSession == null || (isAdminOnlyBuild && !hasAdminAccess)) {
                AuthScreen(
                    hasAdminAccount = hasAdminAccount,
                    savedGoogleAccounts = savedGoogleAccounts,
                    isBusy = isBusy,
                    onLogin = { email, pwd, onErr -> viewModel.login(email, pwd, onErr) },
                    onGoogleSignIn = { name, email, role, phone, expRole, lic, city, verifiedByGoogle, onErr ->
                        viewModel.signInWithGoogle(name, email, role, phone, expRole, lic, city, verifiedByGoogle, onErr)
                    },
                    onRegisterClient = { name, email, phone, pwd, onErr ->
                        viewModel.registerClient(name, email, phone, pwd, onErr)
                    },
                    onRegisterProfessional = { name, email, phone, pwd, role, lic, cred, exp, area, city, langs, onErr ->
                        viewModel.registerProfessional(
                            name, email, phone, pwd, role, lic, cred, exp, area, city, langs, onErr
                        )
                    },
                    onClaimFirstAdmin = { name, email, phone, pwd, onErr ->
                        viewModel.claimFirstAdmin(name, email, phone, pwd, onErr)
                    },
                    onContinueAsGuest = { viewModel.continueAsGuest() },
                    panelMode = panelMode
                )
                return
            }

            val isAdmin = hasAdminAccess
            val visibleTabs = remember(isAdmin, panelMode) {
                when {
                    isAdminOnlyBuild -> listOf(MainTab.ADMIN)
                    isUserOnlyBuild -> MainTab.entries.filter { it != MainTab.ADMIN }
                    isAdmin -> MainTab.entries
                    else -> MainTab.entries.filter { it != MainTab.ADMIN }
                }
            }

            val userProfile = (profileState as? UiState.Success)?.data
            val applications = (applicationsState as? UiState.Success)?.data.orEmpty()
            val consultations = (consultationsState as? UiState.Success)?.data.orEmpty()
            val compliances = (compliancesState as? UiState.Success)?.data.orEmpty()

            val defaultUserName = activeSession.displayName.takeIf { it != "Guest User" }
                ?: userProfile?.fullName.orEmpty()
            val defaultUserPhone = activeSession.phone.ifBlank { userProfile?.phone.orEmpty() }

            var currentTab by remember(isAdmin, panelMode) {
                mutableStateOf(
                    when {
                        isAdminOnlyBuild -> MainTab.ADMIN
                        isAdmin && !isUserOnlyBuild -> MainTab.ADMIN
                        else -> MainTab.HOME
                    }
                )
            }
            var selectedCategory by remember { mutableStateOf<ServiceCategory?>(null) }
            var showCaCsCatalogMode by remember { mutableStateOf(false) }
            var showDirectoryMode by remember { mutableStateOf(false) }
            var consultRoleFilterKey by remember { mutableStateOf("ALL") }
            var activeServiceForSheet by remember { mutableStateOf<LegalServiceItem?>(null) }
            var prefillBrandName by remember { mutableStateOf("") }
            var showCourtMarriageSheet by remember { mutableStateOf(false) }
            var showRentAgreementSheet by remember { mutableStateOf(false) }
            var showVehicleChallanSheet by remember { mutableStateOf(false) }
            var showPropertyRegistrationSheet by remember { mutableStateOf(false) }
            var showPropertyVerificationSheet by remember { mutableStateOf(false) }
            var showNameChecker by remember { mutableStateOf(false) }
            var showCalculator by remember { mutableStateOf(false) }
            var showTrackSheet by remember { mutableStateOf(false) }
            var trackDefaultRef by remember { mutableStateOf("VD-1042") }
            var matchCategoryToOpen by remember { mutableStateOf<String?>(null) }
            var showWriteReviewDialog by remember { mutableStateOf(false) }
            var showPartnerLeadsSheet by remember { mutableStateOf(false) }
            var showAiAssistantSheet by remember { mutableStateOf(false) }
            var showDocGeneratorSheet by remember { mutableStateOf(false) }
            var showEmergencyHelpSheet by remember { mutableStateOf(false) }
            var showLawCoursesSheet by remember { mutableStateOf(false) }
            var lawCoursesInitialTab by remember { mutableStateOf(0) }
            var showEsahayakStampSheet by remember { mutableStateOf(false) }
            var showFirDirectorySheet by remember { mutableStateOf(false) }
            var showNationalLegalServicesSheet by remember { mutableStateOf(false) }
            var showVisitingCardCreatorSheet by remember { mutableStateOf(false) }
            var showCaseTrackerSheet by remember { mutableStateOf(false) }
            var showEnotarySheet by remember { mutableStateOf(false) }
            var stampPrefillFirstParty by remember { mutableStateOf("") }
            var stampPrefillSecondParty by remember { mutableStateOf("") }
            var stampPrefillPhone by remember { mutableStateOf("") }
            var stampPrefillStateCode by remember { mutableStateOf("DL") }
            var pendingPayment by remember { mutableStateOf<PendingRazorpayPayment?>(null) }
            var filingsInitialSegment by remember { mutableStateOf(0) }

            BackHandler(enabled = !isAdminOnlyBuild && currentTab != MainTab.HOME) {
                currentTab = MainTab.HOME
            }

            val myWorkBadgeCount = applications.count { it.status != "COMPLETED" && it.status != "CANCELLED" } +
                consultations.count { it.status == "SCHEDULED" } +
                compliances.count { !it.completed }

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavRail = maxWidth >= 700.dp

                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    containerColor = MaterialTheme.colorScheme.background,
                    bottomBar = {
                        if (!useNavRail && !isAdminOnlyBuild) {
                            VakeelFloatingBottomBar(
                                tabs = visibleTabs,
                                currentTab = currentTab,
                                myWorkBadgeCount = myWorkBadgeCount,
                                onSelectTab = { currentTab = it }
                            )
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useNavRail && !isAdminOnlyBuild) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                visibleTabs.forEach { tab ->
                                    val selected = currentTab == tab
                                    val badgeCount = if (tab == MainTab.FILINGS) myWorkBadgeCount else 0
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { currentTab = tab },
                                        icon = {
                                            Box {
                                                Icon(
                                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tab.label
                                                )
                                                if (badgeCount > 0) {
                                                    Box(
                                                        modifier = Modifier
                                                            .align(Alignment.TopEnd)
                                                            .offset(x = 6.dp, y = (-4).dp)
                                                            .size(15.dp)
                                                            .clip(CircleShape)
                                                            .background(VakilCrimson),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = badgeCount.coerceAtMost(9).toString(),
                                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = Color.White
                                                        )
                                                    }
                                                }
                                            }
                                        },
                                        label = { Text(tab.label) },
                                        modifier = Modifier.testTag("nav_rail_${tab.route}")
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .widthIn(max = 860.dp)
                            ) {
                                when (currentTab) {
                                    MainTab.HOME -> HomeScreen(
                                        session = activeSession,
                                        professionalProfile = currentProProfile,
                                        pricingConfig = pricingConfig,
                                        contentConfig = contentConfig,
                                        dynamicResources = dynamicResources,
                                        broadcastNotifications = broadcastNotifications,
                                        approvedExperts = allProfessionals.filter {
                                            it.verificationStatus == VerificationStatus.APPROVED.key
                                        },
                                        services = activeServices,
                                        caCsCatalogCount = caCsCatalog.size,
                                        directoryAdvocatesCount = directoryAdvocates.size,
                                        applications = applications,
                                        consultations = consultations,
                                        compliances = compliances,
                                        reviews = reviews,
                                        verifiedTicketAdvocates = allProfessionals.filter {
                                            it.verificationStatus == VerificationStatus.APPROVED.key && it.isTicketVerified
                                        },
                                        visitingCards = visitingCards,
                                        onOpenCourtMarriage = { showCourtMarriageSheet = true },
                                        onOpenRentAgreement = { showRentAgreementSheet = true },
                                        onOpenVehicleChallan = { showVehicleChallanSheet = true },
                                        onOpenPropertyRegistration = { showPropertyRegistrationSheet = true },
                                        onOpenPropertyVerification = { showPropertyVerificationSheet = true },
                                        onOpenEnotary = {
                                            val directUrl = contentConfig.parsedButtonControl().enotaryUrl
                                                .ifBlank { com.example.data.AppButtonControlConfig.DEFAULT_ENOTARY_URL }
                                            runCatching {
                                                hostContext.startActivity(
                                                    android.content.Intent(
                                                        android.content.Intent.ACTION_VIEW,
                                                        android.net.Uri.parse(directUrl)
                                                    )
                                                )
                                            }.onFailure {
                                                uiScope.launch {
                                                    snackbarHostState.showSnackbar("Could not open eNotary portal link.")
                                                }
                                            }
                                        },
                                        onOpenCaCsCatalog = {
                                            showCaCsCatalogMode = true
                                            currentTab = MainTab.SERVICES
                                        },
                                        onGoToCaCsExperts = {
                                            consultRoleFilterKey = "CA_CS"
                                            showDirectoryMode = false
                                            currentTab = MainTab.CONSULT
                                        },
                                        onOpenTrackRequest = {
                                            trackDefaultRef = applications.firstOrNull()?.referenceCode ?: "VD-1042"
                                            showTrackSheet = true
                                        },
                                        onOpenMatchEnquiry = { cat -> matchCategoryToOpen = cat },
                                        onOpenPartnerLeads = { showPartnerLeadsSheet = true },
                                        onOpenWriteReview = { showWriteReviewDialog = true },
                                        onExploreCategory = { category ->
                                            showCaCsCatalogMode = false
                                            selectedCategory = category
                                            currentTab = MainTab.SERVICES
                                        },
                                        onOpenService = { service ->
                                            when (service.id) {
                                                "court_marriage" -> showCourtMarriageSheet = true
                                                "rent_agreement" -> showRentAgreementSheet = true
                                                "vehicle_challan" -> showVehicleChallanSheet = true
                                                else -> {
                                                    prefillBrandName = ""
                                                    activeServiceForSheet = service
                                                }
                                            }
                                        },
                                        onGoToServices = {
                                            showCaCsCatalogMode = false
                                            selectedCategory = null
                                            currentTab = MainTab.SERVICES
                                        },
                                        onGoToConsult = {
                                            consultRoleFilterKey = "ALL"
                                            showDirectoryMode = false
                                            currentTab = MainTab.CONSULT
                                        },
                                        onGoToDirectory = {
                                            consultRoleFilterKey = "ALL"
                                            showDirectoryMode = true
                                            currentTab = MainTab.CONSULT
                                        },
                                        onGoToFilings = {
                                            filingsInitialSegment = 0
                                            currentTab = MainTab.FILINGS
                                        },
                                        onOpenAuthSwitch = { viewModel.logout() },
                                        onOpenNameChecker = { showNameChecker = true },
                                        onOpenCalculator = { showCalculator = true },
                                        onOpenAiAssistant = { showAiAssistantSheet = true },
                                        onOpenDocGenerator = { showDocGeneratorSheet = true },
                                        onOpenCaseTracker = { showCaseTrackerSheet = true },
                                        onOpenEmergencyHelp = { showEmergencyHelpSheet = true },
                                        onOpenLawCourses = {
                                            lawCoursesInitialTab = 0
                                            showLawCoursesSheet = true
                                        },
                                        onOpenAcademyTab = { tabIdx ->
                                            lawCoursesInitialTab = tabIdx
                                            showLawCoursesSheet = true
                                        },
                                        onOpenEsahayakStamp = {
                                            stampPrefillFirstParty = defaultUserName
                                            stampPrefillSecondParty = ""
                                            stampPrefillPhone = defaultUserPhone
                                            stampPrefillStateCode = "DL"
                                            showEsahayakStampSheet = true
                                        },
                                        onOpenVisitingCard = { showVisitingCardCreatorSheet = true },
                                        onOpenFirDirectory = { showFirDirectorySheet = true },
                                        onOpenNationalLegalServices = { showNationalLegalServicesSheet = true },
                                        onShowMessage = { msg ->
                                            uiScope.launch { snackbarHostState.showSnackbar(msg) }
                                        }
                                    )

                                    MainTab.SERVICES -> ServicesScreen(
                                        services = activeServices,
                                        caCsCatalog = caCsCatalog,
                                        dynamicServiceButtons = dynamicResources.filter { it.resourceType == "SERVICE_BUTTON" },
                                        selectedCategory = selectedCategory,
                                        showCaCsMode = showCaCsCatalogMode,
                                        defaultUserName = defaultUserName,
                                        defaultPhone = defaultUserPhone,
                                        isBusy = isBusy,
                                        onToggleCaCsMode = { showCaCsCatalogMode = it },
                                        onSelectCategory = { selectedCategory = it },
                                        onOpenLawCourses = { showLawCoursesSheet = true },
                                        onOpenCaseTracker = { showCaseTrackerSheet = true },
                                        onSelectService = { service ->
                                            when (service.id) {
                                                "court_marriage" -> showCourtMarriageSheet = true
                                                "rent_agreement" -> showRentAgreementSheet = true
                                                "vehicle_challan" -> showVehicleChallanSheet = true
                                                else -> {
                                                    prefillBrandName = ""
                                                    activeServiceForSheet = service
                                                }
                                            }
                                        },
                                        onBookCaCsService = { item, clientName, phone, city, attachedDocs, onDone ->
                                            pendingPayment = PendingRazorpayPayment(
                                                title = item.name,
                                                subtitle = "$clientName • ${item.category}" +
                                                    if (attachedDocs.isNotEmpty()) " • ${attachedDocs.size} doc(s)" else "",
                                                amountInr = item.totalFeeInr,
                                                feeCaption = "CA/CS Filing & Professional Desk • Razorpay Checkout",
                                                onPaid = { payRef ->
                                                    pendingPayment = null
                                                    viewModel.submitCaCsBooking(
                                                        service = item,
                                                        clientName = clientName,
                                                        phone = phone,
                                                        city = city,
                                                        attachedDocs = attachedDocs,
                                                        paymentRef = payRef,
                                                        onSuccess = { srn ->
                                                            onDone()
                                                            trackDefaultRef = srn
                                                            currentTab = MainTab.FILINGS
                                                        }
                                                    )
                                                }
                                            )
                                        }
                                    )

                                    MainTab.CONSULT -> ConsultScreen(
                                        experts = approvedExperts,
                                        directoryAdvocates = directoryAdvocates,
                                        showDirectoryMode = showDirectoryMode,
                                        selectedRoleFilterKey = consultRoleFilterKey,
                                        onSelectRoleFilter = { consultRoleFilterKey = it },
                                        pricingConfig = pricingConfig,
                                        consultations = consultations,
                                        defaultUserName = defaultUserName,
                                        defaultPhone = defaultUserPhone,
                                        isBusy = isBusy,
                                        onToggleDirectoryMode = { showDirectoryMode = it },
                                        onBookConsultation = { expert, mode, date, slot, lang, topic, onDone ->
                                            val callbackFee = if (mode == "AUDIO") expert.audioFeeInr else expert.videoFeeInr
                                            val modeLabel = if (mode == "AUDIO") "Audio Callback" else "Video Callback"
                                            pendingPayment = PendingRazorpayPayment(
                                                title = "$modeLabel • ${expert.name}",
                                                subtitle = "$date • $slot ($lang)",
                                                amountInr = callbackFee,
                                                feeCaption = "Callback Appointment Fee • Direct expert connect is FREE",
                                                onPaid = { payRef ->
                                                    pendingPayment = null
                                                    viewModel.bookExpertConsultation(
                                                        expert = expert,
                                                        mode = mode,
                                                        scheduledDate = date,
                                                        scheduledSlot = slot,
                                                        language = lang,
                                                        topicSummary = "$topic | Razorpay Ref: $payRef",
                                                        onSuccess = onDone
                                                    )
                                                }
                                            )
                                        },
                                        onBookDirectoryAdvocate = { adv, mode, name, phone, topic, onDone ->
                                            val callbackFee = if (mode == "AUDIO") pricingConfig.audioCallFeeInr else pricingConfig.videoCallFeeInr
                                            val modeLabel = if (mode == "AUDIO") "Audio Callback" else "Video Callback"
                                            pendingPayment = PendingRazorpayPayment(
                                                title = "$modeLabel • ${adv.name}",
                                                subtitle = "${adv.courts} • ${adv.barCouncil}",
                                                amountInr = callbackFee,
                                                feeCaption = "Callback Appointment Fee • Direct expert connect is FREE",
                                                onPaid = { payRef ->
                                                    pendingPayment = null
                                                    viewModel.bookDirectoryAdvocate(
                                                        advocate = adv,
                                                        mode = mode,
                                                        clientName = name,
                                                        phone = phone,
                                                        topicSummary = "$topic | Razorpay Ref: $payRef",
                                                        onSuccess = onDone
                                                    )
                                                }
                                            )
                                        },
                                        onMarkCompleted = { id ->
                                            viewModel.updateConsultationStatus(id, "COMPLETED")
                                        },
                                        onCancelConsultation = { id ->
                                            viewModel.updateConsultationStatus(id, "CANCELLED")
                                        },
                                        onRescheduleConsultation = { id, newDate, newSlot ->
                                            viewModel.rescheduleConsultation(id, newDate, newSlot)
                                        },
                                        visitingCardsCount = visitingCards.size,
                                        onOpenVisitingCard = { showVisitingCardCreatorSheet = true }
                                    )

                                    MainTab.FILINGS -> FilingsScreen(
                                        session = activeSession,
                                        profileState = profileState,
                                        applicationsState = applicationsState,
                                        compliancesState = compliancesState,
                                        initialSegment = filingsInitialSegment,
                                        isBusy = isBusy,
                                        onExploreServices = { currentTab = MainTab.SERVICES },
                                        onAdvanceApplication = { app -> viewModel.advanceApplicationStage(app) },
                                        onCancelApplication = { id -> viewModel.cancelApplication(id) },
                                        onDeleteApplication = { id -> viewModel.deleteApplication(id) },
                                        onAddCompliance = { title, cat, due, prio, notes ->
                                            viewModel.addComplianceTask(title, cat, due, prio, notes)
                                        },
                                        onToggleCompliance = { task -> viewModel.toggleComplianceTask(task) },
                                        onDeleteCompliance = { id -> viewModel.deleteComplianceTask(id) },
                                        onSaveProfile = { name, email, phone, company, entity, st, gstin ->
                                            viewModel.saveBusinessProfile(
                                                fullName = name,
                                                email = email,
                                                phone = phone,
                                                companyName = company,
                                                entityType = entity,
                                                state = st,
                                                gstin = gstin
                                            )
                                        },
                                        onLogout = { viewModel.logout() },
                                        onClearLocalData = { viewModel.clearAllLocalData() }
                                    )

                                    MainTab.ADMIN -> AdminPanelScreen(
                                        pricingConfig = pricingConfig,
                                        contentConfig = contentConfig,
                                        dynamicResources = dynamicResources,
                                        managedServices = allManagedServices,
                                        professionals = allProfessionals,
                                        applications = applications,
                                        consultations = consultations,
                                        visitingCards = visitingCards,
                                        broadcastNotifications = broadcastNotifications,
                                        isBusy = isBusy,
                                        onUpdatePricingConfig = { audio, video, rentUrl, courtsUrl, courtsKey, stampKey, rzpKey, rzpLink ->
                                            viewModel.adminUpdatePricingConfig(
                                                audioCallFeeInr = audio,
                                                videoCallFeeInr = video,
                                                rentAgreementApiBaseUrl = rentUrl,
                                                courtsApiBaseUrl = courtsUrl,
                                                courtsApiKey = courtsKey,
                                                esahayakStampApiKey = stampKey,
                                                razorpayKeyId = rzpKey,
                                                razorpayPaymentLinkUrl = rzpLink
                                            )
                                        },
                                        onUpdateService = { id, title, start, std, turnaround, active, docsCsv ->
                                            viewModel.adminUpdateService(
                                                id = id,
                                                title = title,
                                                startingPriceInr = start,
                                                standardPriceInr = std,
                                                turnaroundLabel = turnaround,
                                                isActive = active,
                                                requiredDocsCsv = docsCsv
                                            )
                                        },
                                        onAddService = { title, sub, cat, start, std, note, turnaround, docsCsv ->
                                            viewModel.adminAddService(
                                                title = title,
                                                subtitle = sub,
                                                category = cat,
                                                startingPriceInr = start,
                                                standardPriceInr = std,
                                                govtFeeNote = note,
                                                turnaroundLabel = turnaround,
                                                requiredDocsCsv = docsCsv
                                            )
                                        },
                                        onDeleteService = { serviceId ->
                                            viewModel.adminDeleteService(serviceId)
                                        },
                                        onApproveProfessional = { proId ->
                                            viewModel.adminSetProfessionalVerification(proId, VerificationStatus.APPROVED)
                                        },
                                        onRejectProfessional = { proId, reason ->
                                            viewModel.adminSetProfessionalVerification(proId, VerificationStatus.REJECTED, reason)
                                        },
                                        onToggleTicketVerified = { proId, verified ->
                                            viewModel.adminSetProfessionalTicketVerified(proId, verified)
                                        },
                                        onToggleRecommended = { proId, recommended ->
                                            viewModel.adminSetProfessionalRecommended(proId, recommended)
                                        },
                                        onSaveExpertProfile = { id, name, role, cred, lic, exp, area, langs, city, ph, email, charges, photo, nextAvail, rec, ticket, onDone ->
                                            viewModel.adminSaveExpertProfile(
                                                id = id,
                                                name = name,
                                                role = role,
                                                credentials = cred,
                                                licenseNumber = lic,
                                                experienceYears = exp,
                                                practiceArea = area,
                                                languagesCsv = langs,
                                                city = city,
                                                phone = ph,
                                                email = email,
                                                chargesLabel = charges,
                                                photoPath = photo,
                                                nextAvailable = nextAvail,
                                                isRecommended = rec,
                                                isTicketVerified = ticket,
                                                onDone = onDone
                                            )
                                        },
                                        onDeleteExpertProfile = { proId ->
                                            viewModel.adminDeleteExpertProfile(proId)
                                        },
                                        onSaveContentConfig = { cfg ->
                                            viewModel.adminSaveContentConfig(cfg)
                                        },
                                        onSaveDynamicResource = { id, type, title, sub, badge, url, img, hl, onDone ->
                                            viewModel.adminSaveDynamicResource(
                                                id = id,
                                                resourceType = type,
                                                title = title,
                                                subtitle = sub,
                                                badge = badge,
                                                targetUrl = url,
                                                imagePath = img,
                                                highlighted = hl,
                                                onDone = onDone
                                            )
                                        },
                                        onDeleteDynamicResource = { resId ->
                                            viewModel.adminDeleteDynamicResource(resId)
                                        },
                                        onAdvanceApplication = { app -> viewModel.advanceApplicationStage(app) },
                                        onCancelApplication = { id -> viewModel.cancelApplication(id) },
                                        onDeleteApplication = { id -> viewModel.deleteApplication(id) },
                                        onCompleteConsultation = { id -> viewModel.updateConsultationStatus(id, "COMPLETED") },
                                        onCancelConsultation = { id -> viewModel.updateConsultationStatus(id, "CANCELLED") },
                                        onDeleteConsultation = { id -> viewModel.deleteConsultation(id) },
                                        onOpenVisitingCardCreator = { showVisitingCardCreatorSheet = true },
                                        onDeleteVisitingCard = { id -> viewModel.deleteVisitingCard(id) },
                                        onSendBroadcastNotification = { title, message, audience, category, actionUrl, onDone ->
                                            viewModel.adminSendBroadcastNotification(title, message, audience, category, actionUrl, onDone)
                                        },
                                        onDeleteBroadcastNotification = { id ->
                                            viewModel.adminDeleteBroadcastNotification(id)
                                        },
                                        onLogout = if (isAdminOnlyBuild) { { viewModel.logout() } } else null,
                                        isMainAdmin = isMainAdmin,
                                        adminAccounts = adminAccounts,
                                        onCreateCoAdmin = { name, pwd, email, phone, onErr, onOk ->
                                            viewModel.adminCreateCoAdmin(name, pwd, email, phone, onErr, onOk)
                                        },
                                        onDeleteCoAdmin = { id -> viewModel.adminDeleteCoAdmin(id) },
                                        cloudSyncStatus = cloudSyncStatus,
                                        onConnectGoogleCloud = {
                                            uiScope.launch {
                                                val res = GoogleSignInHelper.requestLiveGoogleSignIn(uiContext)
                                                res.fold(
                                                    onSuccess = { profile ->
                                                        if (!AdminPolicy.isMainAdminEmail(profile.email)) {
                                                            snackbarHostState.showSnackbar("Signed in as ${profile.email} — use consult.vakeeldesk@gmail.com or buildolive4@gmail.com for Admin Cloud push.")
                                                        } else {
                                                            viewModel.refreshCloudSyncAndPushCatalog(pushAdminCatalog = true)
                                                        }
                                                    },
                                                    onFailure = { err ->
                                                        snackbarHostState.showSnackbar(err.message ?: "Google Cloud Sign-In failed.")
                                                    }
                                                )
                                            }
                                        },
                                        onPushAllToCloud = {
                                            viewModel.refreshCloudSyncAndPushCatalog(pushAdminCatalog = true)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (showCourtMarriageSheet) {
                val cmPrice = activeServices.firstOrNull { it.id == "court_marriage" }?.startingPriceInr ?: 101L
                CourtMarriageSheet(
                    startingPriceInr = cmPrice,
                    defaultPhone = defaultUserPhone,
                    isBusy = isBusy,
                    onDismiss = { showCourtMarriageSheet = false },
                    onSubmit = { bride, groom, type, date, city, st, phone, notes, fee ->
                        pendingPayment = PendingRazorpayPayment(
                            title = "Court Marriage Appointment",
                            subtitle = "$bride & $groom • $type ($st)",
                            amountInr = fee,
                            feeCaption = "Professional Fees – As Determined by the Advocate",
                            onPaid = { payRef ->
                                pendingPayment = null
                                val enrichedNotes = buildString {
                                    if (!notes.isNullOrBlank()) append(notes).append(" | ")
                                    append("Razorpay Ref: $payRef")
                                }
                                viewModel.submitCourtMarriage(
                                    brideName = bride,
                                    groomName = groom,
                                    marriageType = type,
                                    preferredDate = date,
                                    city = city,
                                    state = st,
                                    phone = phone,
                                    notes = enrichedNotes,
                                    feeInr = fee,
                                    onSuccess = {
                                        showCourtMarriageSheet = false
                                        currentTab = MainTab.FILINGS
                                    }
                                )
                            }
                        )
                    }
                )
            }

            if (showRentAgreementSheet) {
                val raPrice = activeServices.firstOrNull { it.id == "rent_agreement" }?.startingPriceInr ?: 499L
                RentAgreementSheet(
                    serviceFeeInr = raPrice,
                    adminApiUrl = pricingConfig.rentAgreementApiBaseUrl,
                    defaultPhone = defaultUserPhone,
                    isBusy = isBusy,
                    onDismiss = { showRentAgreementSheet = false },
                    onOpenEsahayakStamp = { landlord, tenant, ph, st ->
                        stampPrefillFirstParty = landlord.ifBlank { defaultUserName }
                        stampPrefillSecondParty = tenant
                        stampPrefillPhone = ph.ifBlank { defaultUserPhone }
                        stampPrefillStateCode = when {
                            st.contains("Haryana", ignoreCase = true) -> "HR"
                            st.contains("Uttar Pradesh", ignoreCase = true) -> "UP"
                            else -> "DL"
                        }
                        showEsahayakStampSheet = true
                    },
                    onSubmit = { landlord, tenant, addr, city, st, rent, dep, tenure, stamp, phone, fee, apiReq ->
                        pendingPayment = PendingRazorpayPayment(
                            title = "Rent Agreement ($tenure Months)",
                            subtitle = "$landlord & $tenant • $city, $st",
                            amountInr = fee,
                            feeCaption = "Stamp Duty excluded (charged at actuals) • Drafting & API Sync",
                            onPaid = { payRef ->
                                pendingPayment = null
                                viewModel.submitRentAgreement(
                                    landlordName = landlord,
                                    tenantName = tenant,
                                    propertyAddress = addr,
                                    city = city,
                                    state = st,
                                    monthlyRentInr = rent,
                                    securityDepositInr = dep,
                                    tenureMonths = tenure,
                                    stampDutyInr = stamp,
                                    phone = phone,
                                    serviceFeeInr = fee,
                                    extraRequest = apiReq.copy(paymentRef = payRef),
                                    onSuccess = {
                                        showRentAgreementSheet = false
                                        currentTab = MainTab.FILINGS
                                    }
                                )
                            }
                        )
                    }
                )
            }

            if (showVehicleChallanSheet) {
                val chPrice = activeServices.firstOrNull { it.id == "vehicle_challan" }?.startingPriceInr ?: 299L
                VehicleChallanSheet(
                    startingPriceInr = chPrice,
                    defaultName = defaultUserName,
                    defaultPhone = defaultUserPhone,
                    isBusy = isBusy,
                    verifiedTicketAdvocates = allProfessionals.filter {
                        it.verificationStatus == VerificationStatus.APPROVED.key && it.isTicketVerified
                    },
                    onDismiss = { showVehicleChallanSheet = false },
                    onSubmit = { veh, chNo, type, fine, name, st, phone, notes, fee ->
                        pendingPayment = PendingRazorpayPayment(
                            title = "Traffic Challan • $veh",
                            subtitle = "$type • $st",
                            amountInr = fee,
                            feeCaption = "e-Court/Lok Adalat ₹299 • Virtual Court & RC/DL ₹499+",
                            onPaid = { payRef ->
                                pendingPayment = null
                                val enrichedNotes = buildString {
                                    if (!notes.isNullOrBlank()) append(notes).append(" | ")
                                    append("Razorpay Ref: $payRef")
                                }
                                viewModel.submitVehicleChallan(
                                    vehicleNumber = veh,
                                    challanNumber = chNo,
                                    challanType = type,
                                    estimatedFineInr = fine,
                                    applicantName = name,
                                    state = st,
                                    phone = phone,
                                    notes = enrichedNotes,
                                    serviceFeeInr = fee,
                                    onSuccess = {
                                        showVehicleChallanSheet = false
                                        currentTab = MainTab.FILINGS
                                    }
                                )
                            }
                        )
                    }
                )
            }

            if (showPropertyRegistrationSheet) {
                PropertyRegistrationSheet(
                    startingPriceInr = 499L,
                    defaultName = defaultUserName,
                    defaultPhone = defaultUserPhone,
                    isBusy = isBusy,
                    onDismiss = { showPropertyRegistrationSheet = false },
                    onSubmit = { applicantName, phone, st, propertyTitle, notes, fee ->
                        val syntheticService = com.example.data.LegalServiceItem(
                            id = "property_registration",
                            title = "Property Registration",
                            shortTitle = "Property Reg.",
                            subtitle = "Sale Deed, Gift Deed, Flat & Plot Sub-Registrar Filing",
                            category = com.example.data.ServiceCategory.LEGAL_DOCS,
                            startingPriceInr = fee,
                            govtFeeNote = "Stamp duty & SRO govt fees payable separately at actuals",
                            turnaroundLabel = "2-5 Days",
                            rating = "4.9",
                            popular = true,
                            requiredDocs = listOf("Title Deed", "ID Proof", "e-Stamp"),
                            plans = listOf(
                                com.example.data.ServicePlan(
                                    name = "Assistance Fee",
                                    priceInr = fee,
                                    highlights = listOf("Deed review", "SRO slot booking", "Advocate assistance")
                                )
                            )
                        )
                        pendingPayment = PendingRazorpayPayment(
                            title = "Property Registration",
                            subtitle = "$propertyTitle • $st",
                            amountInr = fee,
                            feeCaption = "Stamp duty & SRO govt fees payable separately at actuals",
                            onPaid = { payRef ->
                                pendingPayment = null
                                viewModel.submitServiceApplication(
                                    service = syntheticService,
                                    plan = syntheticService.plans.first(),
                                    businessName = propertyTitle,
                                    applicantName = applicantName,
                                    phone = phone,
                                    state = st,
                                    notes = "$notes | Razorpay Ref: $payRef",
                                    onSuccess = {
                                        showPropertyRegistrationSheet = false
                                        currentTab = MainTab.FILINGS
                                    }
                                )
                            }
                        )
                    }
                )
            }

            if (showPropertyVerificationSheet) {
                PropertyVerificationSheet(
                    startingFeeInr = 999L,
                    defaultName = defaultUserName,
                    defaultPhone = defaultUserPhone,
                    defaultEmail = activeSession?.email.orEmpty(),
                    isBusy = isBusy,
                    onDismiss = { showPropertyVerificationSheet = false },
                    onSubmit = { applicantName, phone, st, propertyTitle, notes, fee, onReceiptReady ->
                        val syntheticService = com.example.data.LegalServiceItem(
                            id = "property_verification",
                            title = "Property Verification & Due Diligence",
                            shortTitle = "Property Verify",
                            subtitle = "IGRSUP, UP Bhulekh, UP RERA & Title Check",
                            category = com.example.data.ServiceCategory.LEGAL_DOCS,
                            startingPriceInr = fee,
                            govtFeeNote = "Official search & certified copy fees payable at actuals if required",
                            turnaroundLabel = "3-5 Days",
                            rating = "4.9",
                            popular = true,
                            requiredDocs = listOf("Sale Deed", "Khatauni", "Utility Bill"),
                            plans = listOf(
                                com.example.data.ServicePlan(
                                    name = "Due Diligence Report",
                                    priceInr = fee,
                                    highlights = listOf("IGRSUP EC check", "Bhulekh mutation", "RERA & litigation check")
                                )
                            )
                        )
                        viewModel.submitServiceApplication(
                            service = syntheticService,
                            plan = syntheticService.plans.first(),
                            businessName = propertyTitle,
                            applicantName = applicantName,
                            phone = phone,
                            state = st,
                            notes = notes,
                            onSuccess = { srn ->
                                onReceiptReady(srn)
                            }
                        )
                    }
                )
            }

            activeServiceForSheet?.let { service ->
                ServiceApplicationSheet(
                    service = service,
                    defaultBusinessName = prefillBrandName,
                    userProfile = userProfile,
                    userDisplayName = defaultUserName,
                    isBusy = isBusy,
                    onDismiss = { activeServiceForSheet = null },
                    onSubmit = { plan, bizName, applicant, phone, state, notes ->
                        pendingPayment = PendingRazorpayPayment(
                            title = "${service.title} (${plan.name})",
                            subtitle = "$bizName • $state",
                            amountInr = plan.priceInr,
                            feeCaption = service.govtFeeNote,
                            onPaid = { payRef ->
                                pendingPayment = null
                                val enrichedNotes = buildString {
                                    if (!notes.isNullOrBlank()) append(notes).append(" | ")
                                    append("Razorpay Ref: $payRef")
                                }
                                viewModel.submitServiceApplication(
                                    service = service,
                                    plan = plan,
                                    businessName = bizName,
                                    applicantName = applicant,
                                    phone = phone,
                                    state = state,
                                    notes = enrichedNotes,
                                    onSuccess = { srn ->
                                        activeServiceForSheet = null
                                        trackDefaultRef = srn
                                        currentTab = MainTab.FILINGS
                                    }
                                )
                            }
                        )
                    }
                )
            }

            if (showNameChecker) {
                NameAndTrademarkCheckerSheet(
                    onDismiss = { showNameChecker = false },
                    onApplyTrademark = { checkedName ->
                        showNameChecker = false
                        prefillBrandName = checkedName
                        activeServiceForSheet = activeServices.firstOrNull { it.id == "trademark_reg" }
                    }
                )
            }

            if (showCalculator) {
                StartupAndGstCalculatorSheet(
                    onDismiss = { showCalculator = false },
                    onStartRegistration = {
                        showCalculator = false
                        showCaCsCatalogMode = false
                        selectedCategory = null
                        currentTab = MainTab.SERVICES
                    }
                )
            }

            if (showTrackSheet) {
                TrackRequestSheet(
                    defaultRef = trackDefaultRef,
                    onLookup = { ref, callback ->
                        viewModel.trackRequestByReference(ref, callback)
                    },
                    onDismiss = { showTrackSheet = false }
                )
            }

            matchCategoryToOpen?.let { cat ->
                MatchEnquirySheet(
                    initialCategory = cat,
                    defaultName = defaultUserName,
                    defaultPhone = defaultUserPhone,
                    isBusy = isBusy,
                    onDismiss = { matchCategoryToOpen = null },
                    onSubmit = { fullName, phone, city, category, mode, urgency, desc ->
                        viewModel.submitMatchEnquiry(
                            fullName = fullName,
                            phone = phone,
                            city = city,
                            category = category,
                            mode = mode,
                            urgency = urgency,
                            description = desc,
                            onSuccess = { srn ->
                                matchCategoryToOpen = null
                                trackDefaultRef = srn
                                showTrackSheet = true
                            }
                        )
                    }
                )
            }

            if (showWriteReviewDialog) {
                WriteReviewDialog(
                    defaultName = defaultUserName,
                    isBusy = isBusy,
                    onDismiss = { showWriteReviewDialog = false },
                    onSubmit = { name, city, stars, text ->
                        viewModel.submitReview(
                            reviewerName = name,
                            city = city,
                            stars = stars,
                            reviewText = text,
                            onSuccess = { showWriteReviewDialog = false }
                        )
                    }
                )
            }

            if (showPartnerLeadsSheet) {
                AdvocatePartnerLeadsSheet(
                    professionalName = currentProProfile?.name ?: activeSession.displayName,
                    applications = applications,
                    onAcceptLead = { appId ->
                        viewModel.acceptClientLead(
                            applicationId = appId,
                            advocateName = currentProProfile?.name ?: activeSession.displayName
                        )
                    },
                    onDismiss = { showPartnerLeadsSheet = false }
                )
            }

            if (showAiAssistantSheet) {
                AiLegalAssistantSheet(
                    uiState = aiAssistantState,
                    onSelectLanguage = { aiViewModel.setLanguageMode(it) },
                    onAskQuestion = { aiViewModel.askLegalQuestion(it) },
                    onClearChat = { aiViewModel.clearChat() },
                    onSpecialistAction = { spec ->
                        showAiAssistantSheet = false
                        when (spec) {
                            RecommendedSpecialist.COURT_MARRIAGE -> showCourtMarriageSheet = true
                            RecommendedSpecialist.RENT_AGREEMENT -> showRentAgreementSheet = true
                            RecommendedSpecialist.CHALLAN -> showVehicleChallanSheet = true
                            RecommendedSpecialist.EMERGENCY -> showEmergencyHelpSheet = true
                            RecommendedSpecialist.ADVOCATE,
                            RecommendedSpecialist.CA,
                            RecommendedSpecialist.CS -> {
                                showDirectoryMode = false
                                currentTab = MainTab.CONSULT
                            }
                        }
                    },
                    onDismiss = { showAiAssistantSheet = false }
                )
            }

            if (showDocGeneratorSheet) {
                LegalDocGeneratorSheet(
                    uiState = aiDocDraftState,
                    defaultUserName = defaultUserName,
                    onGenerateWithAi = { type, lang, p1, p2, citySt, amt, date, terms ->
                        aiViewModel.generateDocumentWithAi(type, lang, p1, p2, citySt, amt, date, terms)
                    },
                    onSetDirectDraft = { aiViewModel.setDirectDraftText(it) },
                    onConsultAdvocateReview = {
                        showDocGeneratorSheet = false
                        showDirectoryMode = false
                        currentTab = MainTab.CONSULT
                    },
                    onShowMessage = { msg ->
                        uiScope.launch { snackbarHostState.showSnackbar(msg) }
                    },
                    onDismiss = { showDocGeneratorSheet = false }
                )
            }

            if (showEmergencyHelpSheet) {
                EmergencyLegalHelpSheet(
                    availableExperts = approvedExperts,
                    defaultName = defaultUserName,
                    defaultPhone = defaultUserPhone,
                    isBusy = isBusy,
                    onSubmitEmergencyRequest = { name, phone, city, type, details, onDone ->
                        viewModel.submitEmergencyLegalRequest(
                            fullName = name,
                            phone = phone,
                            city = city,
                            emergencyType = type,
                            details = details,
                            onSuccess = { srn ->
                                onDone()
                                trackDefaultRef = srn
                                currentTab = MainTab.CONSULT
                            }
                        )
                    },
                    onConnectExpert = {
                        showEmergencyHelpSheet = false
                        showDirectoryMode = false
                        currentTab = MainTab.CONSULT
                    },
                    onDismiss = { showEmergencyHelpSheet = false }
                )
            }

            if (showLawCoursesSheet) {
                LawCoursesSheet(
                    initialTab = lawCoursesInitialTab,
                    customPosterPath = contentConfig.academyBannerPath,
                    customCourses = dynamicResources.filter { it.resourceType == "COURSE" },
                    allDynamicResources = dynamicResources,
                    defaultName = defaultUserName,
                    defaultPhone = defaultUserPhone,
                    defaultEmail = activeSession.email.ifBlank { userProfile?.email.orEmpty() },
                    supportPhone = contentConfig.parsedButtonControl().supportPhone,
                    isBusy = isBusy,
                    onDismiss = { showLawCoursesSheet = false },
                    onSubmitAdmission = { studentName, fatherName, phone, email, cityState, courseName, qualification, emiRequired, hostelRequired, attachedDocs, feeInr ->
                        pendingPayment = PendingRazorpayPayment(
                            title = "Law Admission • $courseName",
                            subtitle = "$studentName • Dr. Bhimrao Ambedkar University",
                            amountInr = feeInr,
                            feeCaption = "₹2,000/month EMI • Free Hostel • No Hidden Charges",
                            onPaid = { payRef ->
                                pendingPayment = null
                                viewModel.submitLawCourseAdmission(
                                    studentName = studentName,
                                    fatherName = fatherName,
                                    phone = phone,
                                    email = email,
                                    cityState = cityState,
                                    courseName = courseName,
                                    qualification = qualification,
                                    emiRequired = emiRequired,
                                    hostelRequired = hostelRequired,
                                    attachedDocs = attachedDocs,
                                    registrationFeeInr = feeInr,
                                    paymentRef = payRef,
                                    onSuccess = { srn ->
                                        showLawCoursesSheet = false
                                        trackDefaultRef = srn
                                        currentTab = MainTab.FILINGS
                                    }
                                )
                            }
                        )
                    }
                )
            }

            if (showEsahayakStampSheet) {
                EsahayakStampSheet(
                    uiState = esahayakState,
                    configuredApiKey = pricingConfig.esahayakStampApiKey,
                    defaultFirstPartyName = stampPrefillFirstParty,
                    defaultFirstPartyPhone = stampPrefillPhone,
                    defaultSecondPartyName = stampPrefillSecondParty,
                    defaultStateCode = stampPrefillStateCode,
                    onDismiss = { showEsahayakStampSheet = false },
                    onRefreshDashboard = { viewModel.refreshEsahayakDashboard() },
                    onLoadStateCatalog = { code -> viewModel.loadEsahayakStateCatalog(code) },
                    onLoadSros = { stCode, dCode -> viewModel.loadEsahayakSros(stCode, dCode) },
                    onValidate = { input -> viewModel.validateEsahayakOrder(input) },
                    onCreateOrder = { ref, input, ack -> viewModel.createEsahayakOrder(ref, input, ack) },
                    onLoadOrderStamps = { orderId -> viewModel.refreshEsahayakOrderStamps(orderId) },
                    onCancelOrder = { orderId -> viewModel.cancelEsahayakOrder(orderId) },
                    onSimulateStamp = { orderId, stampId, outcome -> viewModel.simulateEsahayakStamp(orderId, stampId, outcome) },
                    onOpenCertificate = { stampId, format, onUrlReady ->
                        viewModel.fetchEsahayakCertificate(stampId, format) { cert ->
                            cert.documentUrl?.let(onUrlReady)
                        }
                    }
                )
            }

            if (showFirDirectorySheet) {
                OfficialFirDirectorySheet(
                    customFirPortals = dynamicResources.filter { it.resourceType == "FIR_PORTAL" },
                    onDismiss = { showFirDirectorySheet = false }
                )
            }

            if (showNationalLegalServicesSheet) {
                NationalLegalServicesSheet(
                    customLegalServices = dynamicResources.filter { it.resourceType == "LEGAL_SERVICE" },
                    onDismiss = { showNationalLegalServicesSheet = false }
                )
            }

            if (showVisitingCardCreatorSheet) {
                PartnerVisitingCardSheet(
                    cards = visitingCards,
                    activeSession = activeSession,
                    isBusy = isBusy,
                    onSaveCard = { id, fullName, designation, enrollmentNo, barFirm, practice, expYears, cityCourt, chamber, phone, wa, email, web, photo, onSaved ->
                        viewModel.saveVisitingCard(
                            id = id,
                            fullName = fullName,
                            designation = designation,
                            enrollmentNumber = enrollmentNo,
                            barCouncilOrFirm = barFirm,
                            practiceAreas = practice,
                            experienceYears = expYears,
                            cityCourt = cityCourt,
                            chamberAddress = chamber,
                            phone = phone,
                            whatsapp = wa,
                            email = email,
                            websiteOrPortal = web,
                            photoPath = photo,
                            onSaved = onSaved
                        )
                    },
                    onDeleteCard = { cardId -> viewModel.deleteVisitingCard(cardId) },
                    onDismiss = { showVisitingCardCreatorSheet = false }
                )
            }

            if (showCaseTrackerSheet) {
                AllIndiaCourtsSheet(
                    casesState = trackedCasesState,
                    courtPortals = dynamicResources.filter { it.resourceType == "COURT_PORTAL" },
                    highCourtResources = dynamicResources.filter { it.resourceType == "HIGH_COURT" },
                    buttonControl = contentConfig.parsedButtonControl(),
                    courtsApiBaseUrl = pricingConfig.courtsApiBaseUrl,
                    courtsApiKey = pricingConfig.courtsApiKey,
                    eciSearchResults = eciSearchResults,
                    isBusy = isBusy,
                    onFetchCaseFromApi = { level, cnr, onDone ->
                        viewModel.fetchCourtCaseFromApi(level, cnr) { onDone() }
                    },
                    onExecuteEciSearch = { req, onDone ->
                        viewModel.executeEciSearch(req) { onDone() }
                    },
                    onSaveEciResult = { level, item ->
                        viewModel.saveEciResultToTracker(level, item)
                    },
                    onClearEciResults = { viewModel.clearEciSearchResults() },
                    onAddCase = { num, title, court, type, status, nextDate, update ->
                        viewModel.addTrackedCase(num, title, court, type, status, nextDate, update)
                    },
                    onAddHearingUpdate = { c, status, nextDate, note ->
                        viewModel.updateTrackedCaseHearing(c, status, nextDate, note)
                    },
                    onToggleAlerts = { c -> viewModel.toggleTrackedCaseAlerts(c) },
                    onDeleteCase = { id -> viewModel.deleteTrackedCase(id) },
                    onDismiss = { showCaseTrackerSheet = false }
                )
            }

            if (showEnotarySheet) {
                EnotaryAssuranceSheet(
                    defaultName = defaultUserName,
                    defaultPhone = defaultUserPhone,
                    officialPortalUrl = contentConfig.parsedButtonControl().enotaryUrl,
                    isBusy = isBusy,
                    onDismiss = { showEnotarySheet = false },
                    onSubmitNotaryRequest = { docType, applicantName, phone, cityState, notes ->
                        val syntheticService = LegalServiceItem(
                            id = "enotary_attestation",
                            title = "eNotary & Affidavit Attestation",
                            shortTitle = "eNotary",
                            subtitle = docType,
                            category = ServiceCategory.LEGAL_DOCS,
                            startingPriceInr = 299L,
                            govtFeeNote = "Notary attestation fee only (no e-Stamp paper bundled)",
                            turnaroundLabel = "Same Day",
                            rating = "4.9",
                            popular = true,
                            requiredDocs = listOf("ID Proof", "Draft Affidavit"),
                            plans = listOf(
                                com.example.data.ServicePlan(
                                    name = "Online Attestation",
                                    priceInr = 299L,
                                    highlights = listOf("Sworn affidavit", "Notary Public oath", "Signed PDF & courier")
                                )
                            )
                        )
                        pendingPayment = PendingRazorpayPayment(
                            title = "eNotary • $docType",
                            subtitle = "$applicantName • $cityState",
                            amountInr = 299L,
                            feeCaption = "Online Notary Attestation Fee • No stamp paper bundled",
                            onPaid = { payRef ->
                                pendingPayment = null
                                val fullNotes = buildString {
                                    append("Document: ").append(docType)
                                    if (notes.isNotBlank()) append(" | ").append(notes)
                                    append(" | Razorpay Ref: ").append(payRef)
                                }
                                viewModel.submitServiceApplication(
                                    service = syntheticService,
                                    plan = syntheticService.plans.first(),
                                    businessName = docType,
                                    applicantName = applicantName,
                                    phone = phone,
                                    state = cityState,
                                    notes = fullNotes,
                                    onSuccess = { srn ->
                                        showEnotarySheet = false
                                        trackDefaultRef = srn
                                        currentTab = MainTab.FILINGS
                                    }
                                )
                            }
                        )
                    }
                )
            }

            pendingPayment?.let { payment ->
                RazorpayCheckoutSheet(
                    payment = payment,
                    pricingConfig = pricingConfig,
                    onDismiss = { pendingPayment = null }
                )
            }
        }
    }
}

@Composable
private fun VakeelFloatingBottomBar(
    tabs: List<MainTab>,
    currentTab: MainTab,
    myWorkBadgeCount: Int = 0,
    onSelectTab: (MainTab) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 14.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = Color.Transparent,
            border = BorderStroke(
                width = 1.2.dp,
                brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                    colors = listOf(
                        LuxuryGoldBurnished.copy(alpha = 0.50f),
                        LuxuryGoldChampagne.copy(alpha = 0.92f),
                        LuxuryGoldBurnished.copy(alpha = 0.50f)
                    )
                )
            ),
            shadowElevation = 14.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 580.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        androidx.compose.ui.graphics.Brush.horizontalGradient(
                            colors = listOf(
                                LuxuryNavyObsidian.copy(alpha = 0.97f),
                                LuxuryDockSurface.copy(alpha = 0.97f),
                                LuxuryNavyPrimary.copy(alpha = 0.97f)
                            )
                        )
                    )
                    .padding(horizontal = 7.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val selected = currentTab == tab
                    val contentColor by animateColorAsState(
                        targetValue = if (selected) VakilOnGold else LuxuryDockInactive,
                        label = "nav_pill_fg"
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (selected) 1.10f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "nav_icon_scale"
                    )

                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color.Transparent,
                        border = if (selected) {
                            BorderStroke(1.dp, LuxuryGoldChampagne.copy(alpha = 0.9f))
                        } else null,
                        shadowElevation = if (selected) 5.dp else 0.dp,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(24.dp))
                            .then(
                                if (selected) {
                                    Modifier.background(
                                        androidx.compose.ui.graphics.Brush.horizontalGradient(
                                            colors = listOf(
                                                LuxuryGoldChampagne,
                                                LuxuryGold,
                                                Color(0xFFF0AE00)
                                            )
                                        )
                                    )
                                } else Modifier
                            )
                            .clickable { onSelectTab(tab) }
                            .testTag("nav_${tab.route}")
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            val badgeCount = if (tab == MainTab.FILINGS) myWorkBadgeCount else 0
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label,
                                    tint = contentColor,
                                    modifier = Modifier
                                        .size(21.dp)
                                        .graphicsLayer {
                                            scaleX = iconScale
                                            scaleY = iconScale
                                        }
                                )
                                if (badgeCount > 0) {
                                    Surface(
                                        shape = CircleShape,
                                        color = VakilCrimson,
                                        border = BorderStroke(1.2.dp, if (selected) LuxuryNavyObsidian else Color.White),
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .offset(x = 8.dp, y = (-5).dp)
                                            .size(16.dp)
                                            .testTag("nav_my_work_badge")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = if (badgeCount > 9) "9+" else badgeCount.toString(),
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                color = contentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
