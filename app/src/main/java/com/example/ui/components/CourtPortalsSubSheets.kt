package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppButtonControlConfig
import com.example.data.CourtLevel
import com.example.data.CourtPortalLink
import com.example.data.DynamicResourceEntity
import com.example.data.EciSearchRequest
import com.example.data.EciSearchResultItem
import com.example.data.TrackedCaseEntity
import com.example.data.UiState
import com.example.data.VakeelDeskAcademyData
import com.example.ui.theme.LuxuryBorderSubtle
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryGoldChampagne
import com.example.ui.theme.LuxuryNavyObsidian
import com.example.ui.theme.LuxuryNavyPrimary
import com.example.ui.theme.LuxuryNavySecondary
import com.example.ui.theme.LuxuryRoyalBlue
import com.example.ui.theme.LuxurySuccess
import com.example.ui.theme.VakilCrimson
import com.example.ui.theme.VakilGold
import com.example.ui.theme.VakilOnGold

@Composable
fun HighCourtsDirectorySheet(
    customHighCourts: List<DynamicResourceEntity> = emptyList(),
    buttonControl: AppButtonControlConfig = AppButtonControlConfig(),
    onDismiss: () -> Unit
) {
    CourtPortalDrillDownSheet(
        title = "25 High Courts of India",
        subtitle = "Tap any High Court button to open its official portal directly",
        baseItems = VakeelDeskAcademyData.highCourtPortals,
        customItems = customHighCourts,
        keyPrefix = "hc_",
        buttonControl = buttonControl,
        columns = 4,
        testTagPrefix = "hc_portal",
        onDismiss = onDismiss
    )
}

@Composable
fun TribunalsDirectorySheet(
    buttonControl: AppButtonControlConfig = AppButtonControlConfig(),
    onDismiss: () -> Unit
) {
    CourtPortalDrillDownSheet(
        title = "National & Tax Tribunals (11)",
        subtitle = "NCLT • NCLAT • CAT • DRT • CESTAT • NGT • ITAT • SAT • APTEL • TDSAT • GSTAT",
        baseItems = VakeelDeskAcademyData.tribunalPortals,
        customItems = emptyList(),
        keyPrefix = "trib_",
        buttonControl = buttonControl,
        columns = 4,
        testTagPrefix = "tribunal_portal",
        onDismiss = onDismiss
    )
}

@Composable
fun NjdgPortalsSheet(
    buttonControl: AppButtonControlConfig = AppButtonControlConfig(),
    onDismiss: () -> Unit
) {
    CourtPortalDrillDownSheet(
        title = "Judicial Data Grids (NJDG)",
        subtitle = "National pendency & case statistics portals (District, High Court & Supreme Court)",
        baseItems = VakeelDeskAcademyData.njdgPortals,
        customItems = emptyList(),
        keyPrefix = "njdg_",
        buttonControl = buttonControl,
        columns = 3,
        testTagPrefix = "njdg_portal",
        onDismiss = onDismiss
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CourtPortalDrillDownSheet(
    title: String,
    subtitle: String,
    baseItems: List<CourtPortalLink>,
    customItems: List<DynamicResourceEntity>,
    keyPrefix: String,
    buttonControl: AppButtonControlConfig,
    columns: Int,
    testTagPrefix: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf("") }

    val mergedItems = remember(baseItems, customItems, buttonControl) {
        val added = customItems.filter { it.targetUrl.isNotBlank() }.map { res ->
            CourtPortalLink(
                id = res.id,
                shortTitle = res.title,
                title = res.title,
                subtitle = res.subtitle.ifBlank { "Official Portal" },
                url = res.targetUrl,
                accentHex = 0xFF1E3A8A,
                jurisdiction = res.subtitle,
                category = res.badge
            )
        }
        val filteredBase = baseItems.mapNotNull { base ->
            val key = "$keyPrefix${base.id}"
            if (!buttonControl.isVisible(key)) null
            else base.copy(
                shortTitle = buttonControl.labelFor(key, base.shortTitle),
                title = buttonControl.labelFor(key, base.title),
                url = buttonControl.urlFor(key, base.url)
            )
        }
        (added + filteredBase).distinctBy { it.url.trim().lowercase() }
    }

    val filteredItems = remember(mergedItems, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) mergedItems
        else mergedItems.filter {
            it.title.lowercase().contains(q) ||
                it.shortTitle.lowercase().contains(q) ||
                it.jurisdiction.lowercase().contains(q) ||
                it.subtitle.lowercase().contains(q)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(LuxuryNavyPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalance,
                            contentDescription = title,
                            tint = LuxuryGold,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryNavyObsidian
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = LuxuryNavySecondary.copy(alpha = 0.74f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close $title")
                }
            }

            if (mergedItems.size > 4) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it.take(50) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    placeholder = { Text("Search court or state...") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("${testTagPrefix}_search")
                )
            }

            LazyColumn(
                contentPadding = PaddingValues(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp)
            ) {
                items(filteredItems.chunked(columns).size) { rowIdx ->
                    val rowItems = filteredItems.chunked(columns)[rowIdx]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { portal ->
                            val tint = Color(portal.accentHex)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFFF8FAFF),
                                border = BorderStroke(1.dp, tint.copy(alpha = 0.28f)),
                                shadowElevation = 2.dp,
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(portal.url)))
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .testTag("${testTagPrefix}_${portal.id}")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 4.dp, vertical = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(tint.copy(alpha = 0.12f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AccountBalance,
                                            contentDescription = portal.title,
                                            tint = tint,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = portal.shortTitle,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, lineHeight = 11.sp),
                                        fontWeight = FontWeight.ExtraBold,
                                        color = LuxuryNavyPrimary,
                                        maxLines = 2,
                                        textAlign = TextAlign.Center,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        repeat(columns - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllIndiaCourtsSheet(
    casesState: UiState<List<TrackedCaseEntity>>,
    courtPortals: List<DynamicResourceEntity>,
    highCourtResources: List<DynamicResourceEntity>,
    buttonControl: AppButtonControlConfig = AppButtonControlConfig(),
    courtsApiBaseUrl: String,
    courtsApiKey: String,
    eciSearchResults: List<EciSearchResultItem>,
    isBusy: Boolean,
    onFetchCaseFromApi: (courtLevel: CourtLevel, cnrOrCaseNo: String, onDone: () -> Unit) -> Unit,
    onExecuteEciSearch: (request: EciSearchRequest, onDone: () -> Unit) -> Unit,
    onSaveEciResult: (courtLevel: CourtLevel, item: EciSearchResultItem) -> Unit,
    onClearEciResults: () -> Unit,
    onAddCase: (String, String, String, String, String, String, String) -> Unit,
    onAddHearingUpdate: (TrackedCaseEntity, String, String, String) -> Unit,
    onToggleAlerts: (TrackedCaseEntity) -> Unit,
    onDeleteCase: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFFF6F8FC)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Gavel,
                        contentDescription = null,
                        tint = LuxuryNavyPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                    Column {
                        Text(
                            text = "All India Courts & Case Status",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryNavyObsidian
                        )
                        Text(
                            text = "42 Official Govt Court Portals • Case Tracker",
                            style = MaterialTheme.typography.labelSmall,
                            color = LuxuryRoyalBlue
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close Courts Status")
                }
            }

            CaseTrackerTabContent(
                casesState = casesState,
                courtPortals = courtPortals,
                highCourtResources = highCourtResources,
                buttonControl = buttonControl,
                courtsApiBaseUrl = courtsApiBaseUrl,
                courtsApiKey = courtsApiKey,
                eciSearchResults = eciSearchResults,
                isBusy = isBusy,
                onFetchCaseFromApi = onFetchCaseFromApi,
                onExecuteEciSearch = onExecuteEciSearch,
                onSaveEciResult = onSaveEciResult,
                onClearEciResults = onClearEciResults,
                onAddCase = onAddCase,
                onAddHearingUpdate = onAddHearingUpdate,
                onToggleAlerts = onToggleAlerts,
                onDeleteCase = onDeleteCase
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnotaryAssuranceSheet(
    defaultName: String,
    defaultPhone: String,
    officialPortalUrl: String,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmitNotaryRequest: (
        documentType: String,
        applicantName: String,
        phone: String,
        cityState: String,
        notes: String
    ) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val docTypes = listOf(
        "General / Name Change Affidavit",
        "Address Proof Affidavit",
        "Income / Gap Certificate Affidavit",
        "GPA / Power of Attorney Attestation",
        "True Copy Document Attestation"
    )
    var selectedDocType by remember { mutableStateOf(docTypes.first()) }
    var applicantName by remember { mutableStateOf(defaultName) }
    var phone by remember { mutableStateOf(defaultPhone) }
    var cityState by remember { mutableStateOf("Delhi NCR") }
    var notes by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(LuxuryNavyPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = LuxuryGold, modifier = Modifier.size(22.dp))
                    }
                    Column {
                        Text(
                            text = "eNotary & Online Attestation",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryNavyObsidian
                        )
                        Text(
                            text = "Sworn Affidavits, Notary Public Oath & Attestation Only",
                            style = MaterialTheme.typography.labelSmall,
                            color = LuxuryRoyalBlue
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close eNotary")
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFECFDF5),
                border = BorderStroke(1.dp, LuxurySuccess.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = LuxurySuccess, modifier = Modifier.size(18.dp))
                    Text(
                        text = "Dedicated Notarization Desk — for e-Stamp Paper purchase, use the dedicated e-Stamp tool on Home.",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF065F46),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    val safeUrl = officialPortalUrl
                        .takeIf { it.isNotBlank() && !it.contains("enotary.tech", ignoreCase = true) }
                        ?: "https://legalaffairs.gov.in/"
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)))
                    }
                },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, LuxuryRoyalBlue.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("enotary_official_portal_btn")
            ) {
                Text("Open Govt Dept. of Legal Affairs (Notary Portal)", fontWeight = FontWeight.Bold, color = LuxuryRoyalBlue)
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = LuxuryRoyalBlue, modifier = Modifier.size(16.dp))
            }

            Text(
                text = "Book Advocate / Notary Attestation",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = LuxuryNavyPrimary
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                docTypes.forEach { docType ->
                    val selected = selectedDocType == docType
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) LuxuryNavyPrimary else Color(0xFFF6F9FF),
                        border = BorderStroke(1.dp, if (selected) LuxuryGold else LuxuryBorderSubtle),
                        onClick = { selectedDocType = docType },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = docType,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                            color = if (selected) LuxuryGoldChampagne else LuxuryNavyPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            OutlinedTextField(
                value = applicantName,
                onValueChange = { applicantName = it.take(80); errorMsg = null },
                label = { Text("Deponent / Applicant Name *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("enotary_name_input")
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = phone,
                    onValueChange = { raw -> phone = raw.filter { it.isDigit() || it == '+' || it == ' ' }.take(16); errorMsg = null },
                    label = { Text("Mobile *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("enotary_phone_input")
                )
                OutlinedTextField(
                    value = cityState,
                    onValueChange = { cityState = it.take(40) },
                    label = { Text("City / State") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it.take(200) },
                label = { Text("Purpose / Details (Optional)") },
                maxLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            if (errorMsg != null) {
                Text(errorMsg!!, color = VakilCrimson, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = {
                    when {
                        applicantName.trim().isEmpty() -> errorMsg = "Enter applicant name."
                        phone.count { it.isDigit() } < 8 -> errorMsg = "Enter valid mobile number."
                        else -> onSubmitNotaryRequest(
                            selectedDocType,
                            applicantName.trim(),
                            phone.trim(),
                            cityState.trim().ifEmpty { "India" },
                            notes.trim()
                        )
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = VakilGold, contentColor = VakilOnGold),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("enotary_submit_btn")
            ) {
                Text("Request eNotary Attestation • ₹299", fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}
