package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Api
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CourtCaseApiClient
import com.example.data.CourtLevel
import com.example.data.TrackedCaseEntity
import com.example.data.UiState
import com.example.ui.theme.LuxuryBorderSubtle
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryGoldChampagne
import com.example.ui.theme.LuxuryGoldDeep
import com.example.ui.theme.LuxuryGoldLight
import com.example.ui.theme.LuxuryNavyObsidian
import com.example.ui.theme.LuxuryNavyPrimary
import com.example.ui.theme.LuxuryNavySecondary
import com.example.ui.theme.LuxuryRoyalBlue
import com.example.ui.theme.LuxurySuccess
import com.example.ui.theme.VakilAmber
import com.example.ui.theme.VakilCrimson
import com.example.ui.theme.VakilOnGold

private val caseStatusStages = listOf(
    "Filed / Notice Issued",
    "Arguments Scheduled",
    "Evidence / Cross-Exam",
    "Order Reserved",
    "Disposed / Closed"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CaseTrackerTabContent(
    casesState: UiState<List<TrackedCaseEntity>>,
    courtsApiBaseUrl: String = "",
    isBusy: Boolean = false,
    onFetchCaseFromApi: (courtLevel: CourtLevel, cnrOrCaseNo: String, onDone: () -> Unit) -> Unit = { _, _, _ -> },
    onAddCase: (
        caseNumber: String,
        caseTitle: String,
        courtName: String,
        caseType: String,
        currentStatus: String,
        nextHearingDate: String,
        latestUpdate: String
    ) -> Unit,
    onAddHearingUpdate: (
        trackedCase: TrackedCaseEntity,
        newStatus: String,
        newHearingDate: String,
        updateNote: String
    ) -> Unit,
    onToggleAlerts: (TrackedCaseEntity) -> Unit,
    onDeleteCase: (String) -> Unit
) {
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }
    var updateTarget by remember { mutableStateOf<TrackedCaseEntity?>(null) }
    var selectedCourtLevel by remember { mutableStateOf(CourtLevel.DISTRICT_COURT) }
    var apiCnrInput by remember { mutableStateOf("") }
    var apiError by remember { mutableStateOf<String?>(null) }

    val hasLiveCourtsApi = courtsApiBaseUrl.trim().startsWith("https://", ignoreCase = true)

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("case_tracker_tab")
    ) {
        item {
            LuxuryDarkSummaryBanner {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "All Indian Courts Case Tracker",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "Supreme Court • High Courts • District • Virtual • Consumer • NCLT",
                            style = MaterialTheme.typography.labelSmall,
                            color = LuxuryGoldChampagne.copy(alpha = 0.90f)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, LuxuryGoldDeep),
                        modifier = Modifier
                            .luxuryBounceClick { showAddDialog = true }
                            .testTag("add_tracked_case_btn")
                    ) {
                        Row(
                            modifier = Modifier
                                .background(Brush.horizontalGradient(listOf(LuxuryGoldLight, LuxuryGold)))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = VakilOnGold, modifier = Modifier.size(16.dp))
                            Text("Add Case", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, color = VakilOnGold)
                        }
                    }
                }
            }
        }

        // All Indian Courts Live API Lookup Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                shadowElevation = 3.dp,
                border = BorderStroke(1.dp, Color(0xFFDCE6F5)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("all_courts_api_card")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (hasLiveCourtsApi) Icons.Rounded.CheckCircle else Icons.Rounded.Api,
                                contentDescription = null,
                                tint = if (hasLiveCourtsApi) LuxurySuccess else LuxuryRoyalBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Live All-Courts Case Status API",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = LuxuryNavyPrimary
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (hasLiveCourtsApi) Color(0xFFECFDF5) else Color(0xFFEFF6FF)
                        ) {
                            Text(
                                text = if (hasLiveCourtsApi) "API LIVE" else "PORTALS READY",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                fontWeight = FontWeight.ExtraBold,
                                color = if (hasLiveCourtsApi) LuxurySuccess else LuxuryRoyalBlue,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CourtLevel.entries.forEach { level ->
                            LuxuryFilterChip(
                                selected = selectedCourtLevel == level,
                                onClick = { selectedCourtLevel = level },
                                label = level.label
                            )
                        }
                    }

                    OutlinedTextField(
                        value = apiCnrInput,
                        onValueChange = { apiCnrInput = it.uppercase().take(32) },
                        label = { Text("Enter 16-Digit CNR / Diary / Case No.") },
                        placeholder = { Text("e.g., DLCT01-004812-2026 or SLP(C) 1204/2026") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("courts_api_cnr_input")
                    )

                    if (apiError != null) {
                        Text(apiError.orEmpty(), color = VakilCrimson, style = MaterialTheme.typography.labelSmall)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (apiCnrInput.trim().length < 4) {
                                    apiError = "Enter a valid CNR or Case Number first."
                                } else {
                                    apiError = null
                                    onFetchCaseFromApi(selectedCourtLevel, apiCnrInput.trim()) {
                                        apiCnrInput = ""
                                    }
                                }
                            },
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = LuxuryNavyPrimary, contentColor = LuxuryGold),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("courts_api_fetch_button")
                        ) {
                            Icon(Icons.Rounded.CloudSync, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Fetch & Track", fontWeight = FontWeight.ExtraBold, maxLines = 1)
                        }

                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse(selectedCourtLevel.officialPortalUrl))
                                    )
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, LuxuryRoyalBlue),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("courts_open_official_portal_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Official Portal", fontWeight = FontWeight.Bold, color = LuxuryRoyalBlue, maxLines = 1)
                        }
                    }
                }
            }
        }

        when (casesState) {
            is UiState.Loading -> {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = LuxuryNavyPrimary)
                    }
                }
            }
            is UiState.Error -> {
                item {
                    Text(casesState.message, color = VakilCrimson, style = MaterialTheme.typography.bodyMedium)
                }
            }
            is UiState.Success -> {
                val cases = casesState.data
                if (cases.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, LuxuryBorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.Gavel, contentDescription = null, tint = LuxuryNavyPrimary, modifier = Modifier.size(34.dp))
                                Text("No Court Cases Tracked Yet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    "Add your CNR / Case Number to monitor next hearing dates, orders, and case timeline.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LuxuryNavySecondary.copy(alpha = 0.74f)
                                )
                            }
                        }
                    }
                } else {
                    items(cases, key = { it.id }) { c ->
                        TrackedCaseCard(
                            trackedCase = c,
                            onUpdateClick = { updateTarget = c },
                            onToggleAlerts = { onToggleAlerts(c) },
                            onDelete = { onDeleteCase(c.id) }
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(22.dp)) }
    }

    if (showAddDialog) {
        AddTrackedCaseDialog(
            onDismiss = { showAddDialog = false },
            onSave = { num, title, court, type, status, nextDate, update ->
                onAddCase(num, title, court, type, status, nextDate, update)
                showAddDialog = false
            }
        )
    }

    updateTarget?.let { target ->
        UpdateCaseHearingDialog(
            trackedCase = target,
            onDismiss = { updateTarget = null },
            onSave = { status, nextDate, note ->
                onAddHearingUpdate(target, status, nextDate, note)
                updateTarget = null
            }
        )
    }
}

@Composable
private fun TrackedCaseCard(
    trackedCase: TrackedCaseEntity,
    onUpdateClick: () -> Unit,
    onToggleAlerts: () -> Unit,
    onDelete: () -> Unit
) {
    val historyEntries = remember(trackedCase.historyLog) {
        trackedCase.historyLog.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
    }
    val statusAccent = when {
        trackedCase.currentStatus.contains("Disposed", ignoreCase = true) -> LuxurySuccess
        trackedCase.currentStatus.contains("Order", ignoreCase = true) -> VakilAmber
        else -> LuxuryRoyalBlue
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, LuxuryBorderSubtle),
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tracked_case_card_${trackedCase.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header Row: CNR/Case No + Status + Alert Bell
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFFEFF6FF),
                            border = BorderStroke(1.dp, Color(0xFFBFDBFE))
                        ) {
                            Text(
                                text = trackedCase.caseNumber,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                fontWeight = FontWeight.ExtraBold,
                                color = LuxuryRoyalBlue,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = statusAccent.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = trackedCase.currentStatus,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                fontWeight = FontWeight.Bold,
                                color = statusAccent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = trackedCase.caseTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = LuxuryNavyObsidian
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = LuxuryNavySecondary.copy(alpha = 0.7f), modifier = Modifier.size(13.dp))
                        Text(
                            text = "${trackedCase.courtName} • ${trackedCase.caseType}",
                            style = MaterialTheme.typography.labelSmall,
                            color = LuxuryNavySecondary.copy(alpha = 0.76f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(onClick = onToggleAlerts) {
                    Icon(
                        imageVector = if (trackedCase.alertsEnabled) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                        contentDescription = if (trackedCase.alertsEnabled) "Hearing alerts ON" else "Hearing alerts OFF",
                        tint = if (trackedCase.alertsEnabled) LuxuryGoldDeep else LuxuryNavySecondary.copy(alpha = 0.45f)
                    )
                }
            }

            // Next Hearing Date Highlight Banner
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFFFFAEB),
                border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = VakilOnGold, modifier = Modifier.size(18.dp))
                        Column {
                            Text(
                                text = "अगली सुनवाई / Next Hearing Date",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = LuxuryNavySecondary.copy(alpha = 0.75f)
                            )
                            Text(
                                text = trackedCase.nextHearingDate,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = LuxuryNavyObsidian
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (trackedCase.alertsEnabled) Color(0xFFECFDF5) else Color(0xFFF1F5F9)
                    ) {
                        Text(
                            text = if (trackedCase.alertsEnabled) "Alerts ON" else "Muted",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            fontWeight = FontWeight.Bold,
                            color = if (trackedCase.alertsEnabled) LuxurySuccess else LuxuryNavySecondary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            // Important Latest Update
            if (trackedCase.latestUpdate.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFF6F9FF),
                    border = BorderStroke(1.dp, LuxuryBorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Latest Update / Order Note",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryRoyalBlue
                        )
                        Text(
                            text = trackedCase.latestUpdate,
                            style = MaterialTheme.typography.bodySmall,
                            color = LuxuryNavyObsidian
                        )
                    }
                }
            }

            // Case History Timeline
            if (historyEntries.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Rounded.History, contentDescription = null, tint = LuxuryNavyPrimary, modifier = Modifier.size(14.dp))
                        Text(
                            text = "Case History (${historyEntries.size})",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryNavyPrimary
                        )
                    }
                    historyEntries.take(4).forEach { entry ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(start = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 6.dp)
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(LuxuryGoldDeep)
                            )
                            Text(
                                text = entry,
                                style = MaterialTheme.typography.bodySmall,
                                color = LuxuryNavySecondary.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onUpdateClick,
                    colors = ButtonDefaults.buttonColors(containerColor = LuxuryNavyPrimary, contentColor = LuxuryGold),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Rounded.EditNote, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Update Hearing / Status", fontWeight = FontWeight.ExtraBold)
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Remove case",
                        tint = LuxuryNavySecondary.copy(alpha = 0.65f)
                    )
                }
            }
        }
    }
}

@Composable
private fun AddTrackedCaseDialog(
    onDismiss: () -> Unit,
    onSave: (
        caseNumber: String,
        caseTitle: String,
        courtName: String,
        caseType: String,
        currentStatus: String,
        nextHearingDate: String,
        latestUpdate: String
    ) -> Unit
) {
    var caseNumber by remember { mutableStateOf("") }
    var caseTitle by remember { mutableStateOf("") }
    var courtName by remember { mutableStateOf("Tis Hazari District Court, Delhi") }
    var caseType by remember { mutableStateOf("Civil / Property") }
    var status by remember { mutableStateOf(caseStatusStages.first()) }
    var nextHearingDate by remember { mutableStateOf("28 Dec 2026") }
    var latestUpdate by remember { mutableStateOf("Case registered and notice served to respondent.") }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Text("Track Court Case (CNR / Case No.)", fontWeight = FontWeight.ExtraBold, color = LuxuryNavyPrimary)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = caseNumber,
                    onValueChange = { caseNumber = it.uppercase().take(30) },
                    label = { Text("CNR / Case Number *") },
                    placeholder = { Text("e.g., DLCT01-004812-2026") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("new_case_number_input")
                )
                OutlinedTextField(
                    value = caseTitle,
                    onValueChange = { caseTitle = it.take(100) },
                    label = { Text("Case Title / Parties *") },
                    placeholder = { Text("e.g., Verma vs. Sharma Builders") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("new_case_title_input")
                )
                OutlinedTextField(
                    value = courtName,
                    onValueChange = { courtName = it.take(90) },
                    label = { Text("Court Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = caseType,
                        onValueChange = { caseType = it.take(40) },
                        label = { Text("Case Type") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = nextHearingDate,
                        onValueChange = { nextHearingDate = it.take(30) },
                        label = { Text("Next Hearing *") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    caseStatusStages.forEach { st ->
                        val selected = status == st
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) LuxuryNavyPrimary else Color(0xFFF1F5F9),
                            modifier = Modifier.clip(RoundedCornerShape(50)).clickable { status = st }
                        ) {
                            Text(
                                text = st,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) LuxuryGold else LuxuryNavyPrimary,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = latestUpdate,
                    onValueChange = { latestUpdate = it.take(220) },
                    label = { Text("Initial Update / Order Note") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorText != null) {
                    Text(errorText.orEmpty(), color = VakilCrimson, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        caseNumber.trim().isEmpty() -> errorText = "Enter CNR or Case Number."
                        caseTitle.trim().isEmpty() -> errorText = "Enter Case Title."
                        else -> onSave(
                            caseNumber.trim(),
                            caseTitle.trim(),
                            courtName.trim().ifEmpty { "District Court" },
                            caseType.trim().ifEmpty { "Civil" },
                            status,
                            nextHearingDate.trim().ifEmpty { "Awaiting Date" },
                            latestUpdate.trim()
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = LuxuryNavyPrimary, contentColor = LuxuryGold),
                modifier = Modifier.testTag("save_tracked_case_btn")
            ) {
                Text("Add Case", fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun UpdateCaseHearingDialog(
    trackedCase: TrackedCaseEntity,
    onDismiss: () -> Unit,
    onSave: (newStatus: String, newHearingDate: String, updateNote: String) -> Unit
) {
    var status by remember { mutableStateOf(trackedCase.currentStatus) }
    var nextHearingDate by remember { mutableStateOf(trackedCase.nextHearingDate) }
    var updateNote by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Text("Update Case Hearing", fontWeight = FontWeight.ExtraBold, color = LuxuryNavyPrimary)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "${trackedCase.caseNumber} • ${trackedCase.caseTitle}",
                    style = MaterialTheme.typography.labelMedium,
                    color = LuxuryRoyalBlue
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    caseStatusStages.forEach { st ->
                        val selected = status == st
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) LuxuryNavyPrimary else Color(0xFFF1F5F9),
                            modifier = Modifier.clip(RoundedCornerShape(50)).clickable { status = st }
                        ) {
                            Text(
                                text = st,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) LuxuryGold else LuxuryNavyPrimary,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = nextHearingDate,
                    onValueChange = { nextHearingDate = it.take(30) },
                    label = { Text("Next Hearing Date") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = updateNote,
                    onValueChange = { updateNote = it.take(250) },
                    label = { Text("Court Proceeding / Order Note") },
                    placeholder = { Text("e.g., Written statement filed; adjourned for arguments") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        status,
                        nextHearingDate.trim().ifEmpty { trackedCase.nextHearingDate },
                        updateNote.trim().ifEmpty { "Status updated to $status" }
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = LuxuryNavyPrimary, contentColor = LuxuryGold)
            ) {
                Text("Save Update", fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
