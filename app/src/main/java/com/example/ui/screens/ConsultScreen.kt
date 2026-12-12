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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Videocam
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
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppPricingConfig
import com.example.data.ExpertConsultation
import com.example.data.ExpertRole
import com.example.data.ExpertSpecialist
import com.example.data.VakilsearchCatalog
import com.example.ui.components.AvatarMonogram
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.formatInr
import com.example.ui.theme.VakilEmerald
import com.example.ui.theme.VakilGold
import com.example.ui.theme.VakilNavy
import com.example.ui.theme.VakilNavyDark
import com.example.ui.theme.VakilOnGold

@Composable
fun ConsultScreen(
    experts: List<ExpertSpecialist>,
    pricingConfig: AppPricingConfig,
    consultations: List<ExpertConsultation>,
    isBusy: Boolean,
    onBookConsultation: (
        expert: ExpertSpecialist,
        mode: String,
        date: String,
        slot: String,
        language: String,
        topicSummary: String,
        onDone: () -> Unit
    ) -> Unit,
    onMarkCompleted: (String) -> Unit,
    onCancelConsultation: (String) -> Unit,
    onRescheduleConsultation: (String, String, String) -> Unit
) {
    var selectedRole by remember { mutableStateOf<ExpertRole?>(null) }
    var bookingTarget by remember { mutableStateOf<Pair<ExpertSpecialist, String>?>(null) }
    var reschedulingItem by remember { mutableStateOf<ExpertConsultation?>(null) }

    val filteredExperts = remember(experts, selectedRole) {
        experts.filter { selectedRole == null || it.role == selectedRole }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("consult_screen"),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Consultation Fee & Trust Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(VakilNavyDark)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_expert_consult_1796998587760),
                    contentDescription = "Verified VakeelDesk consultation banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    VakilNavyDark.copy(alpha = 0.95f),
                                    VakilNavy.copy(alpha = 0.80f),
                                    VakilNavyDark.copy(alpha = 0.45f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "VakeelDesk INSTANT CONSULTATION",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = VakilGold
                    )
                    Text(
                        text = "Verified ADV, CA &\nCS On Demand",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = VakilGold,
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Rounded.Call, contentDescription = null, tint = VakilOnGold, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Audio • ${formatInr(pricingConfig.audioCallFeeInr)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = VakilOnGold
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, VakilGold.copy(alpha = 0.65f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Rounded.Videocam, contentDescription = null, tint = VakilGold, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Video • ${formatInr(pricingConfig.videoCallFeeInr)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. My Booked Consultations
        if (consultations.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "My Booked Consultations",
                    subtitle = "${consultations.size} active/past session(s)",
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
            items(consultations, key = { it.id }) { booking ->
                BookedConsultationCard(
                    booking = booking,
                    onReschedule = { reschedulingItem = booking },
                    onComplete = { onMarkCompleted(booking.id) },
                    onCancel = { onCancelConsultation(booking.id) },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }

        // 3. Filter Verified Specialists
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Verified ADV, CA & CS (${filteredExperts.size})",
                    subtitle = "Admin-verified Bar Council, ICAI & ICSI professionals",
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedRole == null,
                            onClick = { selectedRole = null },
                            label = { Text("All Verified") },
                            modifier = Modifier.testTag("expert_filter_all")
                        )
                    }
                    items(ExpertRole.entries) { role ->
                        FilterChip(
                            selected = selectedRole == role,
                            onClick = { selectedRole = if (selectedRole == role) null else role },
                            label = { Text(role.label) },
                            modifier = Modifier.testTag("expert_filter_${role.key.lowercase()}")
                        )
                    }
                }
            }
        }

        // 4. Specialist Directory
        items(filteredExperts, key = { it.id }) { expert ->
            ExpertSpecialistCard(
                expert = expert,
                onBookAudio = { bookingTarget = expert to "AUDIO" },
                onBookVideo = { bookingTarget = expert to "VIDEO" },
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }
    }

    bookingTarget?.let { (expert, initialMode) ->
        BookConsultationSheet(
            expert = expert,
            initialMode = initialMode,
            isBusy = isBusy,
            onDismiss = { bookingTarget = null },
            onConfirm = { mode, date, slot, lang, topic ->
                onBookConsultation(expert, mode, date, slot, lang, topic) {
                    bookingTarget = null
                }
            }
        )
    }

    reschedulingItem?.let { booking ->
        RescheduleConsultationSheet(
            booking = booking,
            onDismiss = { reschedulingItem = null },
            onConfirm = { newDate, newSlot ->
                onRescheduleConsultation(booking.id, newDate, newSlot)
                reschedulingItem = null
            }
        )
    }
}

@Composable
private fun ExpertSpecialistCard(
    expert: ExpertSpecialist,
    onBookAudio: () -> Unit,
    onBookVideo: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("expert_card_${expert.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AvatarMonogram(name = expert.name)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = expert.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = Color(0xFFD97706),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = " ${expert.rating}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(
                        text = expert.practiceArea,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${expert.credentials} • ${expert.experienceYears} yrs • ${expert.city}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                VerifiedBadge(text = "ID: ${expert.licenseNumber}")
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Translate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = expert.languages.joinToString(", "),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = VakilEmerald,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "Next slot: ${expert.nextAvailable} • ${expert.consultationsDone} consultations",
                    style = MaterialTheme.typography.labelSmall,
                    color = VakilEmerald
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Direct Audio ₹99 & Video ₹499 Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onBookAudio,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.2.dp, VakilNavy),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("book_audio_${expert.id}")
                ) {
                    Icon(Icons.Rounded.Call, contentDescription = null, tint = VakilNavy, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Audio ${formatInr(expert.audioFeeInr)}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = VakilNavy
                    )
                }
                Button(
                    onClick = onBookVideo,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VakilNavy,
                        contentColor = VakilGold
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("book_video_${expert.id}")
                ) {
                    Icon(Icons.Rounded.Videocam, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Video ${formatInr(expert.videoFeeInr)}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun BookedConsultationCard(
    booking: ExpertConsultation,
    onReschedule: () -> Unit,
    onComplete: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isScheduled = booking.status == "SCHEDULED"
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (isScheduled) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("booked_consultation_${booking.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = booking.expertName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${booking.practiceArea} • Paid ${formatInr(booking.feeInr)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(label = booking.status, statusKey = booking.status)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${booking.scheduledDate} • ${booking.scheduledSlot}",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (booking.consultationMode == "VIDEO") Icons.Rounded.Videocam else Icons.Rounded.Call,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${booking.consultationMode} CALL",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                text = "Topic: ${booking.topicSummary}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (isScheduled) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onReschedule,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Reschedule", style = MaterialTheme.typography.labelMedium)
                    }
                    Button(
                        onClick = onComplete,
                        colors = ButtonDefaults.buttonColors(containerColor = VakilEmerald),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Mark Done", style = MaterialTheme.typography.labelMedium)
                    }
                    TextButton(onClick = onCancel) {
                        Text("Cancel", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun BookConsultationSheet(
    expert: ExpertSpecialist,
    initialMode: String,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (mode: String, date: String, slot: String, language: String, topicSummary: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var mode by remember(expert.id, initialMode) { mutableStateOf(initialMode) }
    var selectedDate by remember { mutableStateOf(VakilsearchCatalog.consultationDates.first()) }
    var selectedSlot by remember { mutableStateOf(VakilsearchCatalog.consultationSlots.first()) }
    var selectedLang by remember { mutableStateOf(expert.languages.first()) }
    var topicSummary by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    val activeFee = if (mode == "AUDIO") expert.audioFeeInr else expert.videoFeeInr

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
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    AvatarMonogram(name = expert.name)
                    Column {
                        Text(text = expert.name, style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "${expert.practiceArea} • ${expert.licenseNumber}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close booking")
                }
            }

            Text(text = "Select Consultation Mode & Fee", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(
                    Triple("AUDIO", "Audio Call", expert.audioFeeInr),
                    Triple("VIDEO", "Video Call", expert.videoFeeInr)
                ).forEach { (key, label, price) ->
                    val selected = mode == key
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) VakilNavy else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) VakilGold else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { mode = key }
                            .testTag("consult_mode_${key.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (key == "VIDEO") Icons.Rounded.Videocam else Icons.Rounded.Call,
                                contentDescription = null,
                                tint = if (selected) VakilGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = formatInr(price),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (selected) VakilGold else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            Text(text = "Select Date", style = MaterialTheme.typography.titleSmall)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(VakilsearchCatalog.consultationDates) { date ->
                    FilterChip(
                        selected = selectedDate == date,
                        onClick = { selectedDate = date },
                        label = { Text(date) }
                    )
                }
            }

            Text(text = "Select Time Slot (IST)", style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                VakilsearchCatalog.consultationSlots.forEach { slot ->
                    FilterChip(
                        selected = selectedSlot == slot,
                        onClick = { selectedSlot = slot },
                        label = { Text(slot) }
                    )
                }
            }

            Text(text = "Preferred Language", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                expert.languages.forEach { lang ->
                    FilterChip(
                        selected = selectedLang == lang,
                        onClick = { selectedLang = lang },
                        label = { Text(lang) }
                    )
                }
            }

            OutlinedTextField(
                value = topicSummary,
                onValueChange = { topicSummary = it.take(500) },
                label = { Text("Brief Legal, Court or Tax Question *") },
                placeholder = { Text("e.g., Court Marriage process, Challan Lok Adalat, or GST notice") },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("consultation_topic_input")
            )

            if (errorText != null) {
                Text(
                    text = errorText ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = {
                    val clean = topicSummary.trim()
                    if (clean.isEmpty()) {
                        errorText = "Please describe your question briefly so the expert can prepare."
                    } else {
                        errorText = null
                        onConfirm(mode, selectedDate, selectedSlot, selectedLang, clean)
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(
                    containerColor = VakilGold,
                    contentColor = VakilOnGold
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("confirm_consultation_booking_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = VakilOnGold,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Book ${if (mode == "AUDIO") "Audio" else "Video"} Call • ${formatInr(activeFee)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun RescheduleConsultationSheet(
    booking: ExpertConsultation,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var date by remember { mutableStateOf(booking.scheduledDate) }
    var slot by remember { mutableStateOf(booking.scheduledSlot) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Reschedule with ${booking.expertName}",
                style = MaterialTheme.typography.headlineSmall
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(VakilsearchCatalog.consultationDates) { d ->
                    FilterChip(selected = date == d, onClick = { date = d }, label = { Text(d) })
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                VakilsearchCatalog.consultationSlots.forEach { s ->
                    FilterChip(selected = slot == s, onClick = { slot = s }, label = { Text(s) })
                }
            }
            Button(
                onClick = { onConfirm(date, slot) },
                colors = ButtonDefaults.buttonColors(containerColor = VakilGold, contentColor = VakilOnGold),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Update Slot", fontWeight = FontWeight.Bold)
            }
        }
    }
}
