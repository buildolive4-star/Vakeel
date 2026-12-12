package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.AppPricingConfig
import com.example.data.ExpertConsultation
import com.example.data.ExpertRole
import com.example.data.ManagedServiceEntity
import com.example.data.ProfessionalProfileEntity
import com.example.data.ServiceApplication
import com.example.data.ServiceCategory
import com.example.data.VerificationStatus
import com.example.ui.components.AvatarMonogram
import com.example.ui.components.StatusPill
import com.example.ui.components.formatInr
import com.example.ui.theme.VakilCrimson
import com.example.ui.theme.VakilEmerald
import com.example.ui.theme.VakilGold
import com.example.ui.theme.VakilNavy
import com.example.ui.theme.VakilOnGold

@Composable
fun AdminPanelScreen(
    pricingConfig: AppPricingConfig,
    managedServices: List<ManagedServiceEntity>,
    professionals: List<ProfessionalProfileEntity>,
    applications: List<ServiceApplication>,
    consultations: List<ExpertConsultation>,
    isBusy: Boolean,
    onUpdatePricingConfig: (audioFee: Long, videoFee: Long, rentApiUrl: String) -> Unit,
    onUpdateService: (id: String, title: String, startPrice: Long, stdPrice: Long, turnaround: String, isActive: Boolean) -> Unit,
    onAddService: (title: String, subtitle: String, cat: ServiceCategory, startPrice: Long, stdPrice: Long, govtNote: String, turnaround: String) -> Unit,
    onApproveProfessional: (String) -> Unit,
    onRejectProfessional: (String, String) -> Unit,
    onAdvanceApplication: (ServiceApplication) -> Unit
) {
    var activeSegment by remember { mutableIntStateOf(0) }
    var editingService by remember { mutableStateOf<ManagedServiceEntity?>(null) }
    var showAddServiceDialog by remember { mutableStateOf(false) }
    var proFilter by remember { mutableStateOf("PENDING") }

    val pendingProsCount = professionals.count { it.verificationStatus == VerificationStatus.PENDING.key }
    val approvedProsCount = professionals.count { it.verificationStatus == VerificationStatus.APPROVED.key }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_panel_screen")
    ) {
        // Admin Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(VakilNavy),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = VakilGold)
                }
                Column {
                    Text("VakeelDesk Admin Panel", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "$pendingProsCount pending ADV/CA/CS • ${managedServices.size} services • ${applications.size} orders",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 3 Admin Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    "Pricing",
                    "Verify ($pendingProsCount)",
                    "Orders (${applications.size})"
                ).forEachIndexed { idx, label ->
                    val selected = activeSegment == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) VakilNavy else Color.Transparent)
                            .clickable { activeSegment = idx }
                            .padding(vertical = 10.dp)
                            .testTag("admin_tab_$idx"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) VakilGold else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        when (activeSegment) {
            0 -> AdminPricingAndServicesTab(
                pricingConfig = pricingConfig,
                managedServices = managedServices,
                isBusy = isBusy,
                onSaveConfig = onUpdatePricingConfig,
                onEditService = { editingService = it },
                onOpenAddService = { showAddServiceDialog = true }
            )

            1 -> AdminVerifyProfessionalsTab(
                professionals = professionals,
                selectedFilter = proFilter,
                approvedCount = approvedProsCount,
                pendingCount = pendingProsCount,
                onSelectFilter = { proFilter = it },
                onApprove = onApproveProfessional,
                onReject = onRejectProfessional
            )

            else -> AdminOrdersOverviewTab(
                applications = applications,
                consultations = consultations,
                onAdvanceApplication = onAdvanceApplication
            )
        }
    }

    editingService?.let { svc ->
        EditServicePricingDialog(
            service = svc,
            onDismiss = { editingService = null },
            onSave = { title, start, std, turnaround, active ->
                onUpdateService(svc.id, title, start, std, turnaround, active)
                editingService = null
            }
        )
    }

    if (showAddServiceDialog) {
        AddNewServiceDialog(
            onDismiss = { showAddServiceDialog = false },
            onAdd = { title, sub, cat, start, std, note, turnaround ->
                onAddService(title, sub, cat, start, std, note, turnaround)
                showAddServiceDialog = false
            }
        )
    }
}

@Composable
private fun AdminPricingAndServicesTab(
    pricingConfig: AppPricingConfig,
    managedServices: List<ManagedServiceEntity>,
    isBusy: Boolean,
    onSaveConfig: (Long, Long, String) -> Unit,
    onEditService: (ManagedServiceEntity) -> Unit,
    onOpenAddService: () -> Unit
) {
    var audioFeeText by remember(pricingConfig.updatedAtMillis) {
        mutableStateOf(pricingConfig.audioCallFeeInr.toString())
    }
    var videoFeeText by remember(pricingConfig.updatedAtMillis) {
        mutableStateOf(pricingConfig.videoCallFeeInr.toString())
    }
    var rentApiUrl by remember(pricingConfig.updatedAtMillis) {
        mutableStateOf(pricingConfig.rentAgreementApiBaseUrl)
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Call Fees + Rent Agreement API Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "ADV / CA / CS Consultation Fees & API",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = audioFeeText,
                            onValueChange = { audioFeeText = it.filter { ch -> ch.isDigit() }.take(5) },
                            label = { Text("Audio Call (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("admin_audio_fee_input")
                        )
                        OutlinedTextField(
                            value = videoFeeText,
                            onValueChange = { videoFeeText = it.filter { ch -> ch.isDigit() }.take(5) },
                            label = { Text("Video Call (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("admin_video_fee_input")
                        )
                    }
                    OutlinedTextField(
                        value = rentApiUrl,
                        onValueChange = { rentApiUrl = it.take(200) },
                        label = { Text("Rent Agreement API Base URL (HTTPS)") },
                        placeholder = { Text("https://api.yourdomain.com/v1/") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("admin_rent_api_url_input")
                    )
                    Button(
                        onClick = {
                            onSaveConfig(
                                audioFeeText.toLongOrNull() ?: 99L,
                                videoFeeText.toLongOrNull() ?: 499L,
                                rentApiUrl.trim()
                            )
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = VakilGold, contentColor = VakilOnGold),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("admin_save_config_button")
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save Call Fees & API Config", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Services List Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Manage Services & Pricing", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Tap Edit to update live prices instantly", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Button(
                    onClick = onOpenAddService,
                    colors = ButtonDefaults.buttonColors(containerColor = VakilNavy, contentColor = VakilGold),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("admin_add_service_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add New", fontWeight = FontWeight.Bold)
                }
            }
        }

        items(managedServices, key = { it.id }) { svc ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(svc.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            if (!svc.isActive) {
                                StatusPill(label = "HIDDEN", statusKey = "REJECTED")
                            }
                        }
                        Text(
                            text = "Start: ${formatInr(svc.startingPriceInr)} • Standard: ${formatInr(svc.standardPriceInr)} • ${svc.turnaroundLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    OutlinedButton(
                        onClick = { onEditService(svc) },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("admin_edit_svc_${svc.id}")
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit service", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Edit", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(20.dp)) }
    }
}

@Composable
private fun AdminVerifyProfessionalsTab(
    professionals: List<ProfessionalProfileEntity>,
    selectedFilter: String,
    approvedCount: Int,
    pendingCount: Int,
    onSelectFilter: (String) -> Unit,
    onApprove: (String) -> Unit,
    onReject: (String, String) -> Unit
) {
    val filtered = remember(professionals, selectedFilter) {
        if (selectedFilter == "ALL") professionals
        else professionals.filter { it.verificationStatus == selectedFilter }
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = selectedFilter == "PENDING",
                    onClick = { onSelectFilter("PENDING") },
                    label = { Text("Pending ($pendingCount)") }
                )
                FilterChip(
                    selected = selectedFilter == "APPROVED",
                    onClick = { onSelectFilter("APPROVED") },
                    label = { Text("Verified ($approvedCount)") }
                )
                FilterChip(
                    selected = selectedFilter == "REJECTED",
                    onClick = { onSelectFilter("REJECTED") },
                    label = { Text("Rejected") }
                )
                FilterChip(
                    selected = selectedFilter == "ALL",
                    onClick = { onSelectFilter("ALL") },
                    label = { Text("All") }
                )
            }
        }

        if (filtered.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No ADV / CA / CS profiles in this filter.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(24.dp)
                    )
                }
            }
        } else {
            items(filtered, key = { it.id }) { pro ->
                val roleLabel = ExpertRole.fromKey(pro.role).label
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_pro_card_${pro.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                AvatarMonogram(name = pro.name)
                                Column {
                                    Text(pro.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("$roleLabel • ${pro.experienceYears} yrs • ${pro.city}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            StatusPill(
                                label = VerificationStatus.fromKey(pro.verificationStatus).label,
                                statusKey = pro.verificationStatus
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("Reg / License ID: ${pro.licenseNumber}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                Text("Credentials: ${pro.credentials}", style = MaterialTheme.typography.bodySmall)
                                Text("Practice: ${pro.practiceArea}", style = MaterialTheme.typography.bodySmall)
                                if (pro.phone.isNotBlank() || pro.email.isNotBlank()) {
                                    Text("Contact: ${pro.phone} • ${pro.email}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (pro.verificationStatus != VerificationStatus.APPROVED.key) {
                                Button(
                                    onClick = { onApprove(pro.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = VakilEmerald, contentColor = Color.White),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("admin_approve_${pro.id}")
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Verify & Approve", fontWeight = FontWeight.Bold)
                                }
                            }
                            if (pro.verificationStatus != VerificationStatus.REJECTED.key) {
                                OutlinedButton(
                                    onClick = { onReject(pro.id, "Credentials could not be verified.") },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, VakilCrimson.copy(alpha = 0.6f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("admin_reject_${pro.id}")
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = null, tint = VakilCrimson, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (pro.verificationStatus == VerificationStatus.APPROVED.key) "Revoke" else "Reject",
                                        color = VakilCrimson,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(20.dp)) }
    }
}

@Composable
private fun AdminOrdersOverviewTab(
    applications: List<ServiceApplication>,
    consultations: List<ExpertConsultation>,
    onAdvanceApplication: (ServiceApplication) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = VakilNavy,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${applications.size}", style = MaterialTheme.typography.headlineSmall, color = VakilGold, fontWeight = FontWeight.ExtraBold)
                        Text("Service Orders", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${consultations.size}", style = MaterialTheme.typography.headlineSmall, color = VakilGold, fontWeight = FontWeight.ExtraBold)
                        Text("Booked Calls", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val totalRev = applications.sumOf { it.amountInr } + consultations.sumOf { it.feeInr }
                        Text(formatInr(totalRev), style = MaterialTheme.typography.headlineSmall, color = VakilGold, fontWeight = FontWeight.ExtraBold)
                        Text("Order Value", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                    }
                }
            }
        }

        if (applications.isEmpty()) {
            item {
                Text(
                    text = "No client service orders yet. New Court Marriage, Rent Agreement, Challan, and filing requests will appear here.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            }
        } else {
            items(applications, key = { it.id }) { app ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${app.referenceCode} • ${app.serviceTitle}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            StatusPill(label = app.status.replace('_', ' '), statusKey = app.status)
                        }
                        Text("${app.businessName} • ${app.phone} • ${formatInr(app.amountInr)}", style = MaterialTheme.typography.bodySmall)
                        if (!app.assignedAdvocateName.isNullOrBlank()) {
                            Text(
                                text = "Assigned Expert: ${app.assignedAdvocateName}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = VakilEmerald
                            )
                        }
                        if (!app.notes.isNullOrBlank()) {
                            Text(app.notes, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (app.status != "COMPLETED" && app.status != "CANCELLED") {
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            Button(
                                onClick = { onAdvanceApplication(app) },
                                colors = ButtonDefaults.buttonColors(containerColor = VakilNavy, contentColor = VakilGold),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Advance Order Stage", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(20.dp)) }
    }
}

@Composable
private fun EditServicePricingDialog(
    service: ManagedServiceEntity,
    onDismiss: () -> Unit,
    onSave: (title: String, startPrice: Long, stdPrice: Long, turnaround: String, isActive: Boolean) -> Unit
) {
    var title by remember { mutableStateOf(service.title) }
    var startPrice by remember { mutableStateOf(service.startingPriceInr.toString()) }
    var stdPrice by remember { mutableStateOf(service.standardPriceInr.toString()) }
    var turnaround by remember { mutableStateOf(service.turnaroundLabel) }
    var isActive by remember { mutableStateOf(service.isActive) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update Service & Price") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(120) },
                    label = { Text("Service Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = startPrice,
                        onValueChange = { startPrice = it.filter { ch -> ch.isDigit() }.take(7) },
                        label = { Text("Starter (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = stdPrice,
                        onValueChange = { stdPrice = it.filter { ch -> ch.isDigit() }.take(7) },
                        label = { Text("Standard (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = turnaround,
                    onValueChange = { turnaround = it.take(40) },
                    label = { Text("Turnaround Time") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Visible to Clients", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = isActive, onCheckedChange = { isActive = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        title,
                        startPrice.toLongOrNull() ?: service.startingPriceInr,
                        stdPrice.toLongOrNull() ?: service.standardPriceInr,
                        turnaround,
                        isActive
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = VakilGold, contentColor = VakilOnGold)
            ) {
                Text("Save", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddNewServiceDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, ServiceCategory, Long, Long, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(ServiceCategory.COURT_PERSONAL) }
    var startPrice by remember { mutableStateOf("999") }
    var stdPrice by remember { mutableStateOf("1999") }
    var govtNote by remember { mutableStateOf("Fixed professional fee") }
    var turnaround by remember { mutableStateOf("2–3 Days") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Legal Service") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(120) },
                    label = { Text("Service Title *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it.take(200) },
                    label = { Text("Short Description") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ServiceCategory.entries.forEach { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat.shortLabel) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = startPrice,
                        onValueChange = { startPrice = it.filter { ch -> ch.isDigit() }.take(7) },
                        label = { Text("Starter (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = stdPrice,
                        onValueChange = { stdPrice = it.filter { ch -> ch.isDigit() }.take(7) },
                        label = { Text("Standard (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = turnaround,
                    onValueChange = { turnaround = it.take(40) },
                    label = { Text("Turnaround") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.trim().isNotEmpty()) {
                        onAdd(
                            title.trim(),
                            subtitle.trim(),
                            category,
                            startPrice.toLongOrNull() ?: 999L,
                            stdPrice.toLongOrNull() ?: 1999L,
                            govtNote,
                            turnaround
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = VakilGold, contentColor = VakilOnGold)
            ) {
                Text("Publish", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
