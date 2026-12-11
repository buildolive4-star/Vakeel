package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.BusinessCenter
import androidx.compose.material.icons.outlined.FolderCopy
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.LegalServiceItem
import com.example.data.ServiceCategory
import com.example.data.UiState
import com.example.data.VakilsearchCatalog
import com.example.data.VakilsearchDatabase
import com.example.data.VakilsearchRepository
import com.example.ui.components.NameAndTrademarkCheckerSheet
import com.example.ui.components.StartupAndGstCalculatorSheet
import com.example.ui.screens.ConsultScreen
import com.example.ui.screens.FilingsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ServiceApplicationSheet
import com.example.ui.screens.ServicesScreen
import com.example.ui.theme.VakilsearchTheme
import com.example.viewmodel.VakilsearchViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VakilsearchTheme {
                VakilsearchMainShell()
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
    CONSULT("consult", "Consult", Icons.Filled.Gavel, Icons.Outlined.Gavel),
    FILINGS("filings", "Workspace", Icons.Filled.FolderCopy, Icons.Outlined.FolderCopy)
}

@Composable
private fun VakilsearchMainShell() {
    val viewModel: VakilsearchViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val db = VakilsearchDatabase.getInstance(app)
                VakilsearchViewModel(VakilsearchRepository(db.vakilsearchDao()))
            }
        }
    )

    val snackbarHostState = remember { SnackbarHostState() }

    val profileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val applicationsState by viewModel.applicationsState.collectAsStateWithLifecycle()
    val consultationsState by viewModel.consultationsState.collectAsStateWithLifecycle()
    val compliancesState by viewModel.compliancesState.collectAsStateWithLifecycle()
    val isBusy by viewModel.busy.collectAsStateWithLifecycle()

    val userProfile = (profileState as? UiState.Success)?.data
    val applications = (applicationsState as? UiState.Success)?.data.orEmpty()
    val consultations = (consultationsState as? UiState.Success)?.data.orEmpty()
    val compliances = (compliancesState as? UiState.Success)?.data.orEmpty()
    val displayName = userProfile?.fullName?.takeIf { it.isNotBlank() } ?: "Founder"

    var currentTab by remember { mutableStateOf(MainTab.HOME) }
    var selectedCategory by remember { mutableStateOf<ServiceCategory?>(null) }
    var activeServiceForSheet by remember { mutableStateOf<LegalServiceItem?>(null) }
    var prefillBrandName by remember { mutableStateOf("") }
    var showNameChecker by remember { mutableStateOf(false) }
    var showCalculator by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.feedback.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    BackHandler(enabled = currentTab != MainTab.HOME) {
        currentTab = MainTab.HOME
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 700.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        MainTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("nav_${tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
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
                                userDisplayName = displayName,
                                userProfile = userProfile,
                                applications = applications,
                                consultations = consultations,
                                compliances = compliances,
                                onExploreCategory = { category ->
                                    selectedCategory = category
                                    currentTab = MainTab.SERVICES
                                },
                                onOpenService = { service ->
                                    prefillBrandName = ""
                                    activeServiceForSheet = service
                                },
                                onGoToServices = {
                                    selectedCategory = null
                                    currentTab = MainTab.SERVICES
                                },
                                onGoToConsult = { currentTab = MainTab.CONSULT },
                                onGoToFilings = { currentTab = MainTab.FILINGS },
                                onOpenNameChecker = { showNameChecker = true },
                                onOpenCalculator = { showCalculator = true }
                            )

                            MainTab.SERVICES -> ServicesScreen(
                                selectedCategory = selectedCategory,
                                onSelectCategory = { selectedCategory = it },
                                onSelectService = { service ->
                                    prefillBrandName = ""
                                    activeServiceForSheet = service
                                }
                            )

                            MainTab.CONSULT -> ConsultScreen(
                                consultations = consultations,
                                isBusy = isBusy,
                                onBookConsultation = { expert, mode, date, slot, lang, topic, onDone ->
                                    viewModel.bookExpertConsultation(
                                        expert = expert,
                                        mode = mode,
                                        scheduledDate = date,
                                        scheduledSlot = slot,
                                        language = lang,
                                        topicSummary = topic,
                                        onSuccess = onDone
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
                                }
                            )

                            MainTab.FILINGS -> FilingsScreen(
                                profileState = profileState,
                                applicationsState = applicationsState,
                                compliancesState = compliancesState,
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
                                onClearLocalData = { viewModel.clearAllLocalData() }
                            )
                        }
                    }
                }
            }
        }
    }

    activeServiceForSheet?.let { service ->
        ServiceApplicationSheet(
            service = service,
            defaultBusinessName = prefillBrandName,
            userProfile = userProfile,
            userDisplayName = userProfile?.fullName.orEmpty(),
            isBusy = isBusy,
            onDismiss = { activeServiceForSheet = null },
            onSubmit = { plan, bizName, applicant, phone, state, notes ->
                viewModel.submitServiceApplication(
                    service = service,
                    plan = plan,
                    businessName = bizName,
                    applicantName = applicant,
                    phone = phone,
                    state = state,
                    notes = notes,
                    onSuccess = {
                        activeServiceForSheet = null
                        currentTab = MainTab.FILINGS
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
                activeServiceForSheet = VakilsearchCatalog.services.firstOrNull { it.id == "trademark_reg" }
            }
        )
    }

    if (showCalculator) {
        StartupAndGstCalculatorSheet(
            onDismiss = { showCalculator = false },
            onStartRegistration = {
                showCalculator = false
                selectedCategory = null
                currentTab = MainTab.SERVICES
            }
        )
    }
}
