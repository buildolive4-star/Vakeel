package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ActiveSession
import com.example.data.ApplicationStage
import com.example.data.CompliancePreset
import com.example.data.ComplianceTask
import com.example.data.CourtLevel
import com.example.data.EciSearchRequest
import com.example.data.EciSearchResultItem
import com.example.data.EntityTypeOption
import com.example.data.ServiceApplication
import com.example.data.TrackedCaseEntity
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.VakilsearchCatalog
import com.example.ui.components.AvatarMonogram
import com.example.ui.components.CaseTrackerTabContent
import com.example.ui.components.DesireKidsTrustFooter
import com.example.ui.components.GoogleGLogo
import com.example.ui.components.Home3DIconKind
import com.example.ui.components.LuxuryDarkSummaryBanner
import com.example.ui.components.LuxurySegmentTab
import com.example.ui.components.LuxurySegmentedBar
import com.example.ui.components.Service3DBadgeIcon
import com.example.ui.components.StatusPill
import com.example.ui.components.SubPageSkyHeroHeader
import com.example.ui.components.formatInr
import com.example.ui.components.luxuryBounceClick
import com.example.ui.theme.LuxuryBackground
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryGoldDeep
import com.example.ui.theme.LuxuryGoldLight
import com.example.ui.theme.LuxuryNavyPrimary
import com.example.ui.theme.LuxuryNavySecondary
import com.example.ui.theme.LuxuryRoyalBlue
import com.example.ui.theme.LuxurySuccess
import com.example.ui.theme.VakilEmerald
import com.example.ui.theme.VakilGold
import com.example.ui.theme.VakilNavy
import com.example.ui.theme.VakilOnGold

@Composable
fun FilingsScreen(
    session: ActiveSession?,
    profileState: UiState<UserProfile?>,
    applicationsState: UiState<List<ServiceApplication>>,
    compliancesState: UiState<List<ComplianceTask>>,
    trackedCasesState: UiState<List<TrackedCaseEntity>>,
    courtsApiBaseUrl: String = "",
    courtsApiKey: String = "",
    eciSearchResults: List<EciSearchResultItem> = emptyList(),
    initialSegment: Int = 0,
    isBusy: Boolean,
    onExploreServices: () -> Unit,
    onAdvanceApplication: (ServiceApplication) -> Unit,
    onCancelApplication: (String) -> Unit,
    onDeleteApplication: (String) -> Unit,
    onAddCompliance: (title: String, category: String, due: String, priority: String, notes: String?) -> Unit,
    onToggleCompliance: (ComplianceTask) -> Unit,
    onDeleteCompliance: (String) -> Unit,
    onFetchCaseFromApi: (courtLevel: CourtLevel, cnrOrCaseNo: String, onDone: () -> Unit) -> Unit = { _, _, _ -> },
    onExecuteEciSearch: (request: EciSearchRequest, onDone: () -> Unit) -> Unit = { _, _ -> },
    onSaveEciResult: (courtLevel: CourtLevel, item: EciSearchResultItem) -> Unit = { _, _ -> },
    onClearEciResults: () -> Unit = {},
    onAddTrackedCase: (
        caseNumber: String,
        caseTitle: String,
        courtName: String,
        caseType: String,
        currentStatus: String,
        nextHearingDate: String,
        latestUpdate: String
    ) -> Unit,
    onUpdateTrackedCaseHearing: (
        trackedCase: TrackedCaseEntity,
        newStatus: String,
        newHearingDate: String,
        updateNote: String
    ) -> Unit,
    onToggleTrackedCaseAlerts: (TrackedCaseEntity) -> Unit,
    onDeleteTrackedCase: (String) -> Unit,
    onSaveProfile: (
        fullName: String,
        email: String?,
        phone: String?,
        companyName: String?,
        entityType: String,
        state: String?,
        gstin: String?
    ) -> Unit,
    onLogout: () -> Unit,
    onClearLocalData: () -> Unit
) {
    var activeSegment by remember(initialSegment) { mutableIntStateOf(initialSegment) }
    var showAddComplianceDialog by remember { mutableStateOf(false) }

    val appsCount = (applicationsState as? UiState.Success)?.data?.size ?: 0
    val casesCount = (trackedCasesState as? UiState.Success)?.data?.size ?: 0
    val pendingComplianceCount = (compliancesState as? UiState.Success)?.data?.count { !it.completed } ?: 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LuxuryBackground)
            .testTag("filings_screen")
    ) {
        // Unified Sky-Courthouse Workspace Header with Crest + Advocate Sticker + Tabs
        SubPageSkyHeroHeader(
            title = "My Workspace",
            subtitle = "$appsCount filings • $casesCount court cases • $pendingComplianceCount tasks",
            badgeLabel = "LIVE TRACKER",
            showAdvocateSticker = true,
            bottomSlot = {
                LuxurySegmentedBar(
                    tabs = listOf(
                        LuxurySegmentTab("Filings", "workspace_tab_applications"),
                        LuxurySegmentTab("Cases ($casesCount)", "workspace_tab_cases"),
                        LuxurySegmentTab("Compliance", "workspace_tab_compliance"),
                        LuxurySegmentTab("Profile", "workspace_tab_profile")
                    ),
                    selectedIndex = activeSegment,
                    onSelect = { activeSegment = it }
                )
            }
        )

        when (activeSegment) {
            0 -> ApplicationsTab(
                state = applicationsState,
                onExploreServices = onExploreServices,
                onAdvance = onAdvanceApplication,
                onCancel = onCancelApplication,
                onDelete = onDeleteApplication
            )
            1 -> CaseTrackerTabContent(
                casesState = trackedCasesState,
                courtsApiBaseUrl = courtsApiBaseUrl,
                courtsApiKey = courtsApiKey,
                eciSearchResults = eciSearchResults,
                isBusy = isBusy,
                onFetchCaseFromApi = onFetchCaseFromApi,
                onExecuteEciSearch = onExecuteEciSearch,
                onSaveEciResult = onSaveEciResult,
                onClearEciResults = onClearEciResults,
                onAddCase = onAddTrackedCase,
                onAddHearingUpdate = onUpdateTrackedCaseHearing,
                onToggleAlerts = onToggleTrackedCaseAlerts,
                onDeleteCase = onDeleteTrackedCase
            )
            2 -> ComplianceTab(
                state = compliancesState,
                onOpenCustomDialog = { showAddComplianceDialog = true },
                onQuickAddPreset = { preset ->
                    onAddCompliance(
                        preset.title,
                        preset.category,
                        preset.dueDateLabel,
                        preset.priority,
                        preset.notes
                    )
                },
                onToggle = onToggleCompliance,
                onDelete = onDeleteCompliance
            )
            else -> ProfileTab(
                session = session,
                profileState = profileState,
                isBusy = isBusy,
                onSaveProfile = onSaveProfile,
                onLogout = onLogout,
                onClearLocalData = onClearLocalData
            )
        }
    }

    if (showAddComplianceDialog) {
        AddComplianceDialog(
            onDismiss = { showAddComplianceDialog = false },
            onAdd = { title, cat, due, prio, notes ->
                onAddCompliance(title, cat, due, prio, notes)
                showAddComplianceDialog = false
            }
        )
    }
}

@Composable
private fun ApplicationsTab(
    state: UiState<List<ServiceApplication>>,
    onExploreServices: () -> Unit,
    onAdvance: (ServiceApplication) -> Unit,
    onCancel: (String) -> Unit,
    onDelete: (String) -> Unit
) {
    when (state) {
        is UiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = LuxuryNavyPrimary)
            }
        }
        is UiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = state.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
        is UiState.Success -> {
            if (state.data.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color.White,
                        shadowElevation = 4.dp,
                        border = BorderStroke(1.dp, Color(0xFFDCE6F5)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_empty_filings_1796998587894),
                                contentDescription = "No active filings yet",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(160.dp)
                                    .clip(RoundedCornerShape(22.dp))
                            )
                            Text(
                                text = "No Active Filings Yet",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = LuxuryNavyPrimary
                            )
                            Text(
                                text = "Start a Court Marriage, Rent Agreement, Challan, Pvt Ltd or GST request to track live milestones here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = LuxuryNavySecondary.copy(alpha = 0.76f),
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = onExploreServices,
                                colors = ButtonDefaults.buttonColors(containerColor = VakilGold, contentColor = VakilOnGold),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("empty_explore_services_button")
                            ) {
                                Text("Explore Services", fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(state.data, key = { it.id }) { app ->
                        ApplicationTrackingCard(
                            app = app,
                            onAdvance = { onAdvance(app) },
                            onCancel = { onCancel(app.id) },
                            onDelete = { onDelete(app.id) }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(22.dp)) }
                }
            }
        }
    }
}

@Composable
private fun ApplicationTrackingCard(
    app: ServiceApplication,
    onAdvance: () -> Unit,
    onCancel: () -> Unit,
    onDelete: () -> Unit
) {
    val stage = ApplicationStage.fromKey(app.status)
    val isTerminal = stage == ApplicationStage.COMPLETED || stage == ApplicationStage.CANCELLED
    val progress = when (stage) {
        ApplicationStage.SUBMITTED -> 0.25f
        ApplicationStage.DOCS_VERIFICATION -> 0.55f
        ApplicationStage.GOVT_FILING -> 0.80f
        ApplicationStage.COMPLETED -> 1.0f
        ApplicationStage.CANCELLED -> 0f
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        shadowElevation = 4.dp,
        border = BorderStroke(1.dp, Color(0xFFDCE6F5)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("application_card_${app.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Service3DBadgeIcon(
                        kind = Home3DIconKind.ACTIVITY_REQUESTS,
                        accent = LuxuryRoyalBlue,
                        modifier = Modifier.size(40.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFFEFF6FF),
                            border = BorderStroke(1.dp, Color(0xFFBFDBFE))
                        ) {
                            Text(
                                text = "SRN: ${app.referenceCode}",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = LuxuryRoyalBlue,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = app.serviceTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryNavyPrimary
                        )
                        Text(
                            text = "${app.businessName} • ${app.state}",
                            style = MaterialTheme.typography.bodySmall,
                            color = LuxuryNavySecondary.copy(alpha = 0.74f)
                        )
                    }
                }
                StatusPill(label = stage.label, statusKey = stage.key)
            }

            if (stage != ApplicationStage.CANCELLED) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF6F9FF))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { progress },
                        color = if (stage == ApplicationStage.COMPLETED) LuxurySuccess else LuxuryRoyalBlue,
                        trackColor = Color(0xFFDCE6F5),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(50))
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf("Submitted", "Docs Check", "Govt Filing", "Done").forEachIndexed { idx, lbl ->
                            val reached = stage.stepIndex >= idx
                            Text(
                                text = lbl,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = if (reached) LuxuryNavyPrimary else LuxuryNavySecondary.copy(alpha = 0.50f),
                                fontWeight = if (reached) FontWeight.ExtraBold else FontWeight.Medium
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
                Text(
                    text = "${app.planName} Plan • ${formatInr(app.amountInr)}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = LuxuryNavyPrimary
                )
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete application",
                        tint = LuxuryNavySecondary.copy(alpha = 0.65f)
                    )
                }
            }

            if (!isTerminal) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onAdvance,
                        colors = ButtonDefaults.buttonColors(containerColor = LuxuryNavyPrimary, contentColor = LuxuryGold),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("advance_app_${app.id}")
                    ) {
                        val nextLabel = when (stage) {
                            ApplicationStage.SUBMITTED -> "Mark Docs Verified"
                            ApplicationStage.DOCS_VERIFICATION -> "Move to Govt Filing"
                            else -> "Mark Completed"
                        }
                        Text(nextLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold)
                    }
                    OutlinedButton(
                        onClick = onCancel,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f))
                    ) {
                        Text("Cancel", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ComplianceTab(
    state: UiState<List<ComplianceTask>>,
    onOpenCustomDialog: () -> Unit,
    onQuickAddPreset: (CompliancePreset) -> Unit,
    onToggle: (ComplianceTask) -> Unit,
    onDelete: (String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Quick Statutory Presets Strip
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Statutory Calendar Presets",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryNavyPrimary
                        )
                        Text(
                            text = "1-tap add Indian GST, Tax & ROC due dates",
                            style = MaterialTheme.typography.labelSmall,
                            color = LuxuryNavySecondary.copy(alpha = 0.72f)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, LuxuryGoldDeep.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .luxuryBounceClick { onOpenCustomDialog() }
                            .testTag("add_custom_compliance_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(LuxuryGoldLight, LuxuryGold, Color(0xFFF5B700))
                                    )
                                )
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = VakilOnGold, modifier = Modifier.size(16.dp))
                            Text(
                                "Custom",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = VakilOnGold
                            )
                        }
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(VakilsearchCatalog.compliancePresets) { preset ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White,
                            shadowElevation = 3.dp,
                            border = BorderStroke(1.dp, Color(0xFFDCE6F5)),
                            modifier = Modifier
                                .width(205.dp)
                                .luxuryBounceClick { onQuickAddPreset(preset) }
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatusPill(label = preset.category.replace('_', ' '), statusKey = preset.priority)
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFEFF6FF)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = "Add preset",
                                            tint = LuxuryNavyPrimary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = preset.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = LuxuryNavyPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Due: ${preset.dueDateLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LuxuryNavySecondary.copy(alpha = 0.72f)
                                )
                            }
                        }
                    }
                }
            }
        }

        when (state) {
            is UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = LuxuryNavyPrimary)
                    }
                }
            }
            is UiState.Error -> {
                item {
                    Text(
                        text = state.message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            is UiState.Success -> {
                val tasks = state.data
                if (tasks.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, Color(0xFFDCE6F5)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Service3DBadgeIcon(
                                    kind = Home3DIconKind.ACTIVITY_TASKS,
                                    accent = LuxurySuccess,
                                    modifier = Modifier.size(44.dp)
                                )
                                Text(
                                    text = "Your Compliance Checklist is Clear",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = LuxuryNavyPrimary
                                )
                                Text(
                                    text = "Tap any Indian statutory preset above (GSTR-3B, Advance Tax, ROC) or add a custom filing reminder.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LuxuryNavySecondary.copy(alpha = 0.75f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    val doneCount = tasks.count { it.completed }
                    item {
                        LuxuryDarkSummaryBanner {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Service3DBadgeIcon(
                                        kind = Home3DIconKind.ACTIVITY_TASKS,
                                        accent = LuxuryGold,
                                        modifier = Modifier.size(40.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "Compliance Readiness",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "$doneCount of ${tasks.size} obligations filed",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.80f)
                                        )
                                    }
                                }
                                Text(
                                    text = "${(doneCount * 100) / tasks.size}%",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = LuxuryGold
                                )
                            }
                        }
                    }

                    items(tasks, key = { it.id }) { task ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White,
                            shadowElevation = 2.dp,
                            border = BorderStroke(1.dp, Color(0xFFDCE6F5)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .luxuryBounceClick { onToggle(task) }
                                .testTag("compliance_task_${task.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(13.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = if (task.completed) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = if (task.completed) "Completed" else "Pending",
                                    tint = if (task.completed) VakilEmerald else LuxuryNavyPrimary,
                                    modifier = Modifier.size(25.dp)
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        textDecoration = if (task.completed) TextDecoration.LineThrough else TextDecoration.None,
                                        color = if (task.completed) LuxuryNavySecondary.copy(alpha = 0.52f) else LuxuryNavyPrimary
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Rounded.Schedule,
                                                contentDescription = null,
                                                tint = LuxuryNavySecondary.copy(alpha = 0.65f),
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text(
                                                text = task.dueDateLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = LuxuryNavySecondary.copy(alpha = 0.75f)
                                            )
                                        }
                                        StatusPill(label = task.priority, statusKey = task.priority)
                                    }
                                }
                                IconButton(onClick = { onDelete(task.id) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete reminder",
                                        tint = LuxuryNavySecondary.copy(alpha = 0.6f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(22.dp)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfileTab(
    session: ActiveSession?,
    profileState: UiState<UserProfile?>,
    isBusy: Boolean,
    onSaveProfile: (
        fullName: String,
        email: String?,
        phone: String?,
        companyName: String?,
        entityType: String,
        state: String?,
        gstin: String?
    ) -> Unit,
    onLogout: () -> Unit,
    onClearLocalData: () -> Unit
) {
    val profile = (profileState as? UiState.Success)?.data
    var showResetDialog by remember { mutableStateOf(false) }

    var fullName by remember(profile?.updatedAtMillis) {
        mutableStateOf(profile?.fullName.orEmpty())
    }
    var email by remember(profile?.updatedAtMillis) {
        mutableStateOf(profile?.email.orEmpty())
    }
    var companyName by remember(profile?.updatedAtMillis) {
        mutableStateOf(profile?.companyName.orEmpty())
    }
    var phone by remember(profile?.updatedAtMillis) {
        mutableStateOf(profile?.phone.orEmpty())
    }
    var state by remember(profile?.updatedAtMillis) {
        mutableStateOf(profile?.state ?: "Maharashtra")
    }
    var gstin by remember(profile?.updatedAtMillis) {
        mutableStateOf(profile?.gstin.orEmpty())
    }
    var entityType by remember(profile?.updatedAtMillis) {
        mutableStateOf(profile?.entityType ?: EntityTypeOption.STARTUP.key)
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            LuxuryDarkSummaryBanner {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AvatarMonogram(
                        name = fullName.ifBlank { session?.displayName ?: "VakeelDesk" },
                        containerColor = LuxuryGold,
                        contentColor = VakilOnGold
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = fullName.ifBlank { session?.displayName ?: "VakeelDesk Member" },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                                Icon(
                                    imageVector = Icons.Rounded.Security,
                                    contentDescription = null,
                                    tint = LuxuryGold,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            val providerLabel = if (session?.authProvider == "GOOGLE") "Google Verified" else "Local Account"
                            Text(
                                text = "Role: ${session?.role ?: "GUEST"} • $providerLabel",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.84f)
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFFFDF7),
                        border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.7f)),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_vakeeldesk_crest_sticker),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.padding(4.dp)
                        )
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                shadowElevation = 3.dp,
                border = BorderStroke(1.dp, Color(0xFFDCE6F5)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Business Entity Details",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = LuxuryNavyPrimary
                    )

                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it.take(100) },
                        label = { Text("Founder / Contact Name") },
                        placeholder = { Text("e.g., Aarav Sharma") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_name_input")
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it.take(150) },
                        label = { Text("Business Email (Optional)") },
                        placeholder = { Text("founder@company.in") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = companyName,
                        onValueChange = { companyName = it.take(120) },
                        label = { Text("Company / Brand Name") },
                        placeholder = { Text("e.g., Horizon FinTech Pvt Ltd") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_company_input")
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(text = "Entity Structure", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            EntityTypeOption.entries.forEach { option ->
                                FilterChip(
                                    selected = entityType == option.key,
                                    onClick = { entityType = option.key },
                                    label = { Text(option.label) }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { raw -> phone = raw.filter { it.isDigit() || it == '+' || it == ' ' }.take(20) },
                        label = { Text("Mobile Number") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = gstin,
                        onValueChange = { gstin = it.uppercase().take(20) },
                        label = { Text("GSTIN (Optional)") },
                        placeholder = { Text("29ABCDE1234F1Z5") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            onSaveProfile(
                                fullName.ifBlank { "Founder" },
                                email.ifBlank { null },
                                phone.ifBlank { null },
                                companyName.ifBlank { null },
                                entityType,
                                state.ifBlank { null },
                                gstin.ifBlank { null }
                            )
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = VakilGold, contentColor = VakilOnGold),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("save_profile_button")
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Save Business Profile", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }

        item {
            HorizontalDivider(color = Color(0xFFDCE6F5), modifier = Modifier.padding(vertical = 2.dp))
            Button(
                onClick = onLogout,
                colors = ButtonDefaults.buttonColors(containerColor = VakilNavy, contentColor = VakilGold),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("switch_account_logout_button")
            ) {
                Text(
                    text = if (session?.role == "GUEST") "Sign In / Register (Client & ADV/CA/CS)" else "Switch Account / Sign Out",
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = { showResetDialog = true },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("reset_local_data_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteSweep,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Reset Local Workspace Data",
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            DesireKidsTrustFooter(darkBackground = false)
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset Local Data?") },
            text = {
                Text("This will clear your locally saved applications, booked consultations, compliance reminders, and business profile on this device.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetDialog = false
                        onClearLocalData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Clear All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddComplianceDialog(
    onDismiss: () -> Unit,
    onAdd: (title: String, category: String, due: String, priority: String, notes: String?) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var due by remember { mutableStateOf("20 Jan 2027") }
    var category by remember { mutableStateOf("GST") }
    var priority by remember { mutableStateOf("HIGH") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Compliance Reminder", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(120) },
                    label = { Text("Filing Title *") },
                    placeholder = { Text("e.g., GSTR-3B Monthly Return") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = due,
                    onValueChange = { due = it.take(40) },
                    label = { Text("Due Date *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Category", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("GST", "INCOME_TAX", "ROC_MCA", "TRADEMARK", "LABOR_PF").forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.replace('_', ' ')) }
                        )
                    }
                }
                Text("Priority", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("HIGH", "MEDIUM", "LOW").forEach { prio ->
                        FilterChip(
                            selected = priority == prio,
                            onClick = { priority = prio },
                            label = { Text(prio) }
                        )
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it.take(400) },
                    label = { Text("Notes (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.trim().isNotEmpty() && due.trim().isNotEmpty()) {
                        onAdd(title.trim(), category, due.trim(), priority, notes.trim().ifEmpty { null })
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = VakilGold, contentColor = VakilOnGold)
            ) {
                Text("Save", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
