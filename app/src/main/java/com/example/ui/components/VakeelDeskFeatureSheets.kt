package com.example.ui.components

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ApplicationStage
import com.example.data.ServiceApplication
import com.example.data.VakilsearchCatalog
import com.example.ui.theme.VakilAmber
import com.example.ui.theme.VakilEmerald
import com.example.ui.theme.VakilEmeraldSoft
import com.example.ui.theme.VakilGold
import com.example.ui.theme.VakilNavy
import com.example.ui.theme.VakilOnGold

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TrackRequestSheet(
    defaultRef: String = "VD-1042",
    onLookup: (String, (ServiceApplication?) -> Unit) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf(defaultRef) }
    var trackedApp by remember { mutableStateOf<ServiceApplication?>(null) }
    var searchedOnce by remember { mutableStateOf(false) }

    fun runSearch(ref: String) {
        val clean = ref.trim().uppercase()
        query = clean
        if (clean.isNotEmpty()) {
            onLookup(clean) { found ->
                trackedApp = found
                searchedOnce = true
            }
        }
    }

    LaunchedEffect(Unit) {
        runSearch(defaultRef)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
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
                    Icon(Icons.Rounded.TrackChanges, contentDescription = null, tint = VakilNavy, modifier = Modifier.size(26.dp))
                    Column {
                        Text("Track Service Request", style = MaterialTheme.typography.headlineSmall)
                        Text(
                            "Live 4-step filing & 10-min expert assignment status",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close tracking sheet")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it.uppercase().take(24) },
                    label = { Text("Tracking / Reference ID") },
                    placeholder = { Text("e.g. VD-1042") },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("track_request_input")
                )
                Button(
                    onClick = { runSearch(query) },
                    colors = ButtonDefaults.buttonColors(containerColor = VakilNavy, contentColor = VakilGold),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(54.dp)
                        .testTag("track_request_lookup_btn")
                ) {
                    Text("Track", fontWeight = FontWeight.Bold)
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("VD-1042", "VD-1043", "VD-1044").forEach { sampleRef ->
                    FilterChip(
                        selected = query == sampleRef,
                        onClick = { runSearch(sampleRef) },
                        label = { Text(sampleRef) }
                    )
                }
            }

            val app = trackedApp
            if (app != null) {
                val stage = ApplicationStage.fromKey(app.status)
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = app.referenceCode,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = VakilNavy,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = app.serviceTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${app.businessName} • ${app.state} • ${formatInr(app.amountInr)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            StatusPill(label = stage.label, statusKey = app.status)
                        }

                        if (!app.assignedAdvocateName.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = VakilEmeraldSoft,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Assigned Expert: ${app.assignedAdvocateName}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = VakilEmerald,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }

                        HorizontalDivider()

                        val milestones = listOf(
                            "1. Request Placed & Tracking ID Issued",
                            "2. Expert Assigned (10-Min Assignment)",
                            "3. Document Verification & Govt / Court Filing",
                            "4. Certificate / Order Delivered"
                        )
                        milestones.forEachIndexed { index, label ->
                            val reached = stage.stepIndex >= index
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(if (reached) VakilEmerald else MaterialTheme.colorScheme.surfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (reached) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    } else {
                                        Text(
                                            text = "${index + 1}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = if (reached) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (reached) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (!app.notes.isNullOrBlank()) {
                            Text(
                                text = app.notes,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else if (searchedOnce) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No application found for \"$query\". Try VD-1042, VD-1043, VD-1044 or any new booking ID from your Workspace tab.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MatchEnquirySheet(
    initialCategory: String,
    defaultName: String,
    defaultPhone: String,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (
        fullName: String,
        phone: String,
        city: String,
        category: String,
        mode: String,
        urgency: String,
        description: String
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var fullName by remember { mutableStateOf(defaultName) }
    var phone by remember { mutableStateOf(defaultPhone) }
    var city by remember { mutableStateOf("Delhi NCR") }
    var selectedCategory by remember(initialCategory) {
        mutableStateOf(
            if (initialCategory in VakilsearchCatalog.matchCategories) initialCategory
            else VakilsearchCatalog.matchCategories.first()
        )
    }
    var mode by remember { mutableStateOf("Phone Call") }
    var urgency by remember { mutableStateOf("Immediate / Urgent Hearing") }
    var description by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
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
                    Icon(Icons.Rounded.Bolt, contentDescription = null, tint = VakilAmber, modifier = Modifier.size(26.dp))
                    Column {
                        Text("10-Min Expert Match", style = MaterialTheme.typography.headlineSmall)
                        Text(
                            "Instant assignment to a Bar-verified Advocate or CA/CS",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close expert match")
                }
            }

            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it.take(80) },
                label = { Text("Full Name *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("match_name_input")
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = phone,
                    onValueChange = { raw -> phone = raw.filter { it.isDigit() || it == '+' || it == ' ' }.take(20) },
                    label = { Text("Mobile / WhatsApp *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("match_phone_input")
                )
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it.take(50) },
                    label = { Text("City / Court") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Text("Legal / Compliance Category", style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                VakilsearchCatalog.matchCategories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    )
                }
            }

            Text("Preferred Consultation Mode", style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Phone Call", "Video Consultation", "Office Visit", "Court Assistance").forEach { m ->
                    FilterChip(selected = mode == m, onClick = { mode = m }, label = { Text(m) })
                }
            }

            Text("Urgency", style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Normal", "Within 24 Hours", "Immediate / Urgent Hearing").forEach { u ->
                    FilterChip(selected = urgency == u, onClick = { urgency = u }, label = { Text(u) })
                }
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it.take(500) },
                label = { Text("Brief Case / Requirement Description") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth().testTag("match_desc_input")
            )

            if (errorText != null) {
                Text(errorText ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = {
                    when {
                        fullName.trim().isEmpty() -> errorText = "Please enter your full name."
                        phone.count { it.isDigit() } < 8 -> errorText = "Please enter a valid 10-digit mobile number."
                        else -> {
                            errorText = null
                            onSubmit(fullName, phone, city, selectedCategory, mode, urgency, description)
                        }
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = VakilGold, contentColor = VakilOnGold),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("match_submit_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), color = VakilOnGold, strokeWidth = 2.dp)
                } else {
                    Text("Assign Expert in 10 Mins", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun WriteReviewDialog(
    defaultName: String,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (name: String, city: String, stars: Int, text: String) -> Unit
) {
    var name by remember { mutableStateOf(defaultName) }
    var city by remember { mutableStateOf("Delhi NCR") }
    var stars by remember { mutableIntStateOf(5) }
    var reviewText by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Write a Client Review") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Rating:", style = MaterialTheme.typography.labelLarge)
                    (1..5).forEach { value ->
                        IconButton(
                            onClick = { stars = value },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = if (value <= stars) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                contentDescription = "$value stars",
                                tint = VakilGold
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(60) },
                    label = { Text("Your Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("review_name_input")
                )
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it.take(40) },
                    label = { Text("City *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("review_city_input")
                )
                OutlinedTextField(
                    value = reviewText,
                    onValueChange = { reviewText = it.take(350) },
                    label = { Text("Your Experience with VakeelDesk *") },
                    minLines = 3,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth().testTag("review_text_input")
                )
                if (errorText != null) {
                    Text(errorText ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        name.trim().isEmpty() -> errorText = "Enter your name."
                        reviewText.trim().length < 8 -> errorText = "Please share a brief review (min 8 chars)."
                        else -> {
                            errorText = null
                            onSubmit(name.trim(), city.trim().ifEmpty { "India" }, stars, reviewText.trim())
                        }
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = VakilGold, contentColor = VakilOnGold),
                modifier = Modifier.testTag("submit_review_button")
            ) {
                Text("Publish Review", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdvocatePartnerLeadsSheet(
    professionalName: String,
    applications: List<ServiceApplication>,
    onAcceptLead: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val openLeads = remember(applications) {
        applications.filter { it.status != "COMPLETED" && it.status != "CANCELLED" }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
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
                    Icon(Icons.Rounded.Gavel, contentDescription = null, tint = VakilNavy, modifier = Modifier.size(26.dp))
                    Column {
                        Text("Partner Client Leads", style = MaterialTheme.typography.headlineSmall)
                        Text(
                            "Signed in as $professionalName • ${openLeads.size} active cases",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close leads drawer")
                }
            }

            if (openLeads.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No open leads right now. New Court Marriage, Rent Agreement, Challan, and CA/CS requests appear here immediately.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            } else {
                openLeads.forEach { lead ->
                    val unassigned = lead.assignedAdvocateName.isNullOrBlank()
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${lead.referenceCode} • ${lead.serviceTitle}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${lead.applicantName} • ${lead.state} • ${formatInr(lead.amountInr)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                StatusPill(label = lead.status.replace('_', ' '), statusKey = lead.status)
                            }
                            if (!lead.notes.isNullOrBlank()) {
                                Text(
                                    text = lead.notes,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (unassigned) {
                                Button(
                                    onClick = { onAcceptLead(lead.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = VakilNavy, contentColor = VakilGold),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("accept_lead_${lead.id}")
                                ) {
                                    Text("Accept Case & Start Review", fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = VakilEmeraldSoft,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Assigned to: ${lead.assignedAdvocateName}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = VakilEmerald,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
