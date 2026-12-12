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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppPricingConfig
import com.example.data.DirectoryAdvocate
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
import kotlin.math.ceil

private const val ADVOCATES_PAGE_SIZE = 24
private val practiceAreaFilters = listOf("All", "Civil and Criminal", "Civil", "Criminal")

@Composable
fun ConsultScreen(
    experts: List<ExpertSpecialist>,
    directoryAdvocates: List<DirectoryAdvocate>,
    showDirectoryMode: Boolean,
    pricingConfig: AppPricingConfig,
    consultations: List<ExpertConsultation>,
    defaultUserName: String,
    defaultPhone: String,
    isBusy: Boolean,
    onToggleDirectoryMode: (Boolean) -> Unit,
    onBookConsultation: (
        expert: ExpertSpecialist,
        mode: String,
        date: String,
        slot: String,
        language: String,
        topicSummary: String,
        onDone: () -> Unit
    ) -> Unit,
    onBookDirectoryAdvocate: (
        advocate: DirectoryAdvocate,
        mode: String,
        clientName: String,
        phone: String,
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

    var dirQuery by remember { mutableStateOf("") }
    var dirPractice by remember { mutableStateOf("All") }
    var dirState by remember { mutableStateOf("All") }
    var dirPage by remember { mutableIntStateOf(1) }
    var directoryBookingTarget by remember { mutableStateOf<DirectoryAdvocate?>(null) }

    val filteredExperts = remember(experts, selectedRole) {
        experts.filter { selectedRole == null || it.role == selectedRole }
    }

    val filteredDirectory = remember(directoryAdvocates, dirQuery, dirPractice, dirState) {
        val q = dirQuery.trim().lowercase()
        directoryAdvocates.filter { adv ->
            val pMatch = dirPractice == "All" || adv.practiceArea.equals(dirPractice, ignoreCase = true)
            val sMatch = dirState == "All" ||
                adv.barCouncil.equals(dirState, ignoreCase = true) ||
                adv.barCouncil.contains(dirState, ignoreCase = true)
            val qMatch = q.isEmpty() ||
                adv.name.lowercase().contains(q) ||
                adv.enrollmentNo.lowercase().contains(q) ||
                adv.courts.lowercase().contains(q) ||
                adv.barCouncil.lowercase().contains(q)
            pMatch && sMatch && qMatch
        }
    }

    LaunchedEffect(dirQuery, dirPractice, dirState) {
        dirPage = 1
    }

    val totalPages = ceil(filteredDirectory.size.coerceAtLeast(1) / ADVOCATES_PAGE_SIZE.toDouble()).toInt()
    val safePage = dirPage.coerceIn(1, totalPages)
    val startIdx = (safePage - 1) * ADVOCATES_PAGE_SIZE
    val endIdx = (startIdx + ADVOCATES_PAGE_SIZE).coerceAtMost(filteredDirectory.size)
    val pagedAdvocates = remember(filteredDirectory, safePage) {
        if (filteredDirectory.isEmpty()) emptyList() else filteredDirectory.subList(startIdx, endIdx)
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

        // 2. Mode Switcher: Verified ADV/CA/CS vs 11,512 Bar-Council Directory
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    false to "Verified Pros (${experts.size})",
                    true to "Bar Directory (${directoryAdvocates.size})"
                ).forEach { (isDir, label) ->
                    val selected = showDirectoryMode == isDir
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) VakilNavy else Color.Transparent)
                            .clickable { onToggleDirectoryMode(isDir) }
                            .padding(vertical = 10.dp)
                            .testTag(if (isDir) "consult_tab_directory" else "consult_tab_verified"),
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

        // 3. My Booked Consultations (when present)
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

        if (showDirectoryMode) {
            // Bar-Council Advocate Directory (11,512)
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionHeader(
                        title = "Bar-Council Advocate Directory",
                        subtitle = "${filteredDirectory.size} advocates matching filters"
                    )
                    OutlinedTextField(
                        value = dirQuery,
                        onValueChange = { dirQuery = it.take(60) },
                        placeholder = { Text("Search advocate name, enrollment no., court...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        trailingIcon = {
                            if (dirQuery.isNotEmpty()) {
                                IconButton(onClick = { dirQuery = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("directory_search_input")
                    )
                }
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(practiceAreaFilters) { area ->
                        FilterChip(
                            selected = dirPractice == area,
                            onClick = { dirPractice = area },
                            label = { Text(area) }
                        )
                    }
                }
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(VakilsearchCatalog.barCouncilStates) { st ->
                        FilterChip(
                            selected = dirState == st,
                            onClick = { dirState = st },
                            label = { Text(st) }
                        )
                    }
                }
            }

            if (filteredDirectory.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Text(
                            text = "No Bar-Council advocates matched your search/state filter.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            } else {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Showing ${startIdx + 1}–$endIdx of ${filteredDirectory.size}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Page $safePage / $totalPages",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                items(pagedAdvocates, key = { "${it.enrollmentNo}_${it.name}" }) { adv ->
                    DirectoryAdvocateCard(
                        advocate = adv,
                        onConsult = { directoryBookingTarget = adv },
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }

                // Pagination Controls
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { if (safePage > 1) dirPage = safePage - 1 },
                            enabled = safePage > 1,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("directory_prev_page")
                        ) {
                            Text("← Previous")
                        }
                        Button(
                            onClick = { if (safePage < totalPages) dirPage = safePage + 1 },
                            enabled = safePage < totalPages,
                            colors = ButtonDefaults.buttonColors(containerColor = VakilNavy, contentColor = VakilGold),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("directory_next_page")
                        ) {
                            Text("Next Page →", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            // Verified Specialists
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

            items(filteredExperts, key = { it.id }) { expert ->
                ExpertSpecialistCard(
                    expert = expert,
                    onBookAudio = { bookingTarget = expert to "AUDIO" },
                    onBookVideo = { bookingTarget = expert to "VIDEO" },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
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

    directoryBookingTarget?.let { adv ->
        DirectoryAdvocateCallbackSheet(
            advocate = adv,
            pricingConfig = pricingConfig,
            defaultName = defaultUserName,
            defaultPhone = defaultPhone,
            isBusy = isBusy,
            onDismiss = { directoryBookingTarget = null },
            onConfirm = { mode, clientName, phone, topic ->
                onBookDirectoryAdvocate(adv, mode, clientName, phone, topic) {
                    directoryBookingTarget = null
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
private fun DirectoryAdvocateCard(
    advocate: DirectoryAdvocate,
    onConsult: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AvatarMonogram(name = advocate.name)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = advocate.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Bar Council of ${advocate.barCouncil}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${advocate.practiceArea} • ${advocate.courts}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                VerifiedBadge(text = "Enrol: ${advocate.enrollmentNo}")
                Button(
                    onClick = onConsult,
                    colors = ButtonDefaults.buttonColors(containerColor = VakilNavy, contentColor = VakilGold),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Icon(Icons.Rounded.Gavel, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Consult / Callback", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DirectoryAdvocateCallbackSheet(
    advocate: DirectoryAdvocate,
    pricingConfig: AppPricingConfig,
    defaultName: String,
    defaultPhone: String,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (mode: String, clientName: String, phone: String, topic: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var mode by remember { mutableStateOf("AUDIO") }
    var clientName by remember { mutableStateOf(defaultName) }
    var phone by remember { mutableStateOf(defaultPhone) }
    var topic by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    val fee = if (mode == "AUDIO") pricingConfig.audioCallFeeInr else pricingConfig.videoCallFeeInr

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
                    AvatarMonogram(name = advocate.name)
                    Column {
                        Text(advocate.name, style = MaterialTheme.typography.titleLarge)
                        Text(
                            "${advocate.barCouncil} • ${advocate.enrollmentNo}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close callback sheet")
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = VakilNavy, modifier = Modifier.size(18.dp))
                    Text(
                        text = "${advocate.practiceArea} • ${advocate.courts}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(
                    Triple("AUDIO", "Audio Call", pricingConfig.audioCallFeeInr),
                    Triple("VIDEO", "Video Call", pricingConfig.videoCallFeeInr)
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
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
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

            OutlinedTextField(
                value = clientName,
                onValueChange = { clientName = it.take(80) },
                label = { Text("Your Full Name *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = phone,
                onValueChange = { raw -> phone = raw.filter { it.isDigit() || it == '+' || it == ' ' }.take(20) },
                label = { Text("Mobile / WhatsApp Number *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = topic,
                onValueChange = { topic = it.take(400) },
                label = { Text("Brief Legal Question *") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            if (errorText != null) {
                Text(errorText ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = {
                    when {
                        clientName.trim().isEmpty() -> errorText = "Enter your full name."
                        phone.count { it.isDigit() } < 8 -> errorText = "Enter a valid mobile number."
                        topic.trim().isEmpty() -> errorText = "Briefly enter your legal matter."
                        else -> {
                            errorText = null
                            onConfirm(mode, clientName.trim(), phone.trim(), topic.trim())
                        }
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = VakilGold, contentColor = VakilOnGold),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(54.dp)
            ) {
                if (isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), color = VakilOnGold, strokeWidth = 2.dp)
                } else {
                    Text("Request Callback • ${formatInr(fee)}", fontWeight = FontWeight.Bold)
                }
            }
        }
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
