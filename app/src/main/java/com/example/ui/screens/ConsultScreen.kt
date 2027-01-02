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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppPricingConfig
import com.example.data.DirectoryAdvocate
import com.example.data.ExpertConsultation
import com.example.data.ExpertRole
import com.example.data.ExpertSpecialist
import com.example.data.VakilsearchCatalog
import com.example.ui.components.AdvocateVisitingCardData
import com.example.ui.components.AdvocateVisitingCardSheet
import com.example.ui.components.AvatarMonogram
import com.example.ui.components.toVisitingCardData
import com.example.ui.components.GoldenJusticeScales3D
import com.example.ui.components.JudgeGavel3DIcon
import com.example.ui.components.LuxuryDarkSummaryBanner
import com.example.ui.components.LuxuryFilterChip
import com.example.ui.components.LuxuryPillSearchField
import com.example.ui.components.LuxurySegmentTab
import com.example.ui.components.LuxurySegmentedBar
import com.example.ui.components.PulsingLiveDot
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.SubPageSkyHeroHeader
import com.example.ui.components.UploadedPhotoAvatar
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.formatInr
import com.example.ui.components.luxuryBounceClick
import com.example.ui.components.rememberGlowPulse
import com.example.ui.components.rememberLuxuryMotionPhase
import com.example.ui.components.rememberReducedMotion
import com.example.ui.theme.LuxuryBackground
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryGoldChampagne
import com.example.ui.theme.LuxuryGoldDeep
import com.example.ui.theme.LuxuryGoldLight
import com.example.ui.theme.LuxuryNavyObsidian
import com.example.ui.theme.LuxuryNavyPrimary
import com.example.ui.theme.LuxuryNavySecondary
import com.example.ui.theme.LuxuryRoyalBlue
import com.example.ui.theme.LuxurySuccess
import com.example.ui.theme.LuxurySuccessGlow
import com.example.ui.theme.VakilEmerald
import com.example.ui.theme.VakilGold
import com.example.ui.theme.VakilNavy
import com.example.ui.theme.VakilOnGold
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.sin

private const val ADVOCATES_PAGE_SIZE = 24
private val practiceAreaFilters = listOf("All", "Civil", "Criminal")

@Composable
fun ConsultScreen(
    experts: List<ExpertSpecialist>,
    directoryAdvocates: List<DirectoryAdvocate>,
    showDirectoryMode: Boolean,
    selectedRoleFilterKey: String = "ALL",
    onSelectRoleFilter: (String) -> Unit = {},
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
    onRescheduleConsultation: (String, String, String) -> Unit,
    visitingCardsCount: Int = 0,
    onOpenVisitingCard: () -> Unit = {}
) {
    var activeRoleFilter by remember(selectedRoleFilterKey) { mutableStateOf(selectedRoleFilterKey) }
    var verifiedSearchQuery by remember { mutableStateOf("") }
    var selectedCityFilter by remember { mutableStateOf("All Cities") }
    var selectedSortMode by remember { mutableStateOf("Top Rated") }
    var bookingTarget by remember { mutableStateOf<Pair<ExpertSpecialist, String>?>(null) }
    var reschedulingItem by remember { mutableStateOf<ExpertConsultation?>(null) }

    var dirQuery by remember { mutableStateOf("") }
    var dirPractice by remember { mutableStateOf("All") }
    var dirState by remember { mutableStateOf("All") }
    var dirPage by remember { mutableIntStateOf(1) }
    var directoryBookingTarget by remember { mutableStateOf<DirectoryAdvocate?>(null) }
    var visitingCardTarget by remember { mutableStateOf<Pair<AdvocateVisitingCardData, (() -> Unit)?>?>(null) }

    val reducedMotion = rememberReducedMotion()
    val phase = rememberLuxuryMotionPhase(reducedMotion).value
    val pulse = rememberGlowPulse(reducedMotion).value
    val scalesSway = if (reducedMotion) 0f else sin(phase * 2f * PI.toFloat()) * 3f

    val availableCities = remember(experts) {
        listOf("All Cities") + experts.map { it.city }.distinct().sorted()
    }

    val filteredExperts = remember(experts, activeRoleFilter, verifiedSearchQuery, selectedCityFilter, selectedSortMode) {
        val q = verifiedSearchQuery.trim().lowercase()
        val matched = experts.filter { exp ->
            val roleOk = when (activeRoleFilter) {
                "ADV", "LAWYER" -> exp.role == ExpertRole.LAWYER
                "CA_CS" -> exp.role == ExpertRole.CA || exp.role == ExpertRole.CS
                "CA" -> exp.role == ExpertRole.CA
                "CS" -> exp.role == ExpertRole.CS
                "IP", "IP_ATTORNEY" -> exp.role == ExpertRole.IP_ATTORNEY
                else -> true
            }
            val cityOk = selectedCityFilter == "All Cities" || exp.city.equals(selectedCityFilter, ignoreCase = true)
            val queryOk = q.isEmpty() ||
                exp.name.lowercase().contains(q) ||
                exp.city.lowercase().contains(q) ||
                exp.practiceArea.lowercase().contains(q) ||
                exp.credentials.lowercase().contains(q)
            roleOk && cityOk && queryOk
        }
        when (selectedSortMode) {
            "Experience" -> matched.sortedByDescending { it.experienceYears }
            "Lowest Fee" -> matched.sortedBy { it.audioFeeInr }
            else -> matched.sortedByDescending { it.rating.toDoubleOrNull() ?: 4.8 }
        }
    }

    val filteredDirectory = remember(directoryAdvocates, dirQuery, dirPractice, dirState) {
        val q = dirQuery.trim().lowercase()
        directoryAdvocates.filter { adv ->
            val pMatch = dirPractice == "All" || adv.practiceArea.contains(dirPractice, ignoreCase = true)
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LuxuryBackground)
            .testTag("consult_screen")
    ) {
        // Unified Bright Sky-Courthouse Header with Crest Logo + Advocate Sticker + Segmented Tabs
        SubPageSkyHeroHeader(
            title = "Consult Desk",
            subtitle = "Bar Council, ICAI & ICSI Verified Experts On Demand",
            badgeLabel = "10-MIN MATCH",
            showAdvocateSticker = true,
            bottomSlot = {
                LuxurySegmentedBar(
                    tabs = listOf(
                        LuxurySegmentTab("Verified Pros (${experts.size})", "consult_tab_verified"),
                        LuxurySegmentTab("Bar Directory (${directoryAdvocates.size})", "consult_tab_directory")
                    ),
                    selectedIndex = if (showDirectoryMode) 1 else 0,
                    onSelect = { idx -> onToggleDirectoryMode(idx == 1) }
                )
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 8.dp, bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Luxury Atmospheric Instant Fee Banner with 3D Justice Scales
            item {
                LuxuryDarkSummaryBanner(
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    PulsingLiveDot(
                                        coreColor = LuxurySuccessGlow,
                                        glowColor = LuxurySuccess,
                                        pulse = pulse,
                                        size = 6.dp
                                    )
                                    Text(
                                        text = "PRIORITY CALLBACK DESK • 15–30 MIN SLA",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = LuxuryGold
                                    )
                                }
                                Text(
                                    text = "Direct Call: FREE  •  Scheduled Callback",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                                Text(
                                    text = "Pick a High Court, Supreme Court or Verified Advocate below to schedule a callback slot.",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = LuxuryGoldChampagne.copy(alpha = 0.92f),
                                    maxLines = 2
                                )
                            }

                            GoldenJusticeScales3D(
                                swayAngleDeg = scalesSway,
                                shieldGlowAlpha = 0.45f + 0.45f * pulse,
                                modifier = Modifier.size(66.dp)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.Transparent,
                                border = BorderStroke(1.dp, LuxuryGoldDeep.copy(alpha = 0.7f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(LuxuryGoldLight, LuxuryGold)
                                            )
                                        )
                                        .padding(horizontal = 8.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.Call,
                                        contentDescription = null,
                                        tint = VakilOnGold,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Audio Callback ${formatInr(pricingConfig.audioCallFeeInr)}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                        fontWeight = FontWeight.ExtraBold,
                                        color = VakilOnGold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.65f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.Videocam,
                                        contentDescription = null,
                                        tint = LuxuryGold,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Video Callback ${formatInr(pricingConfig.videoCallFeeInr)}+",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 1b. Highlighted Generate FREE Digital Visiting Card CTA
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.6.dp, LuxuryGold),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .luxuryBounceClick { onOpenVisitingCard() }
                        .testTag("consult_visiting_card_studio_btn")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(LuxuryNavyObsidian, LuxuryNavyPrimary, Color(0xFF1D4ED8))
                                )
                            )
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(LuxuryGold),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Badge,
                                contentDescription = "Generate FREE Digital Visiting Card",
                                tint = VakilOnGold,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Surface(shape = RoundedCornerShape(50), color = LuxuryGold) {
                                Text(
                                    text = if (visitingCardsCount > 0) "VAKEELDESK • $visitingCardsCount SAVED" else "VAKEELDESK LEGAL PARTNER",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = VakilOnGold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = "Generate Digital Visiting Card",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = "Create & Share with your clients",
                                style = MaterialTheme.typography.labelSmall,
                                color = LuxuryGoldChampagne
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = VakilGold,
                            shadowElevation = 2.dp,
                            modifier = Modifier.widthIn(min = 72.dp)
                        ) {
                            Text(
                                text = "Create",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = VakilOnGold,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                            )
                        }
                    }
                }
            }

            // 2. My Booked Consultations (when present)
            if (consultations.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "My Booked Consultations",
                        subtitle = "${consultations.size} active/past session(s)",
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                items(consultations, key = { it.id }) { booking ->
                    BookedConsultationCard(
                        booking = booking,
                        onReschedule = { reschedulingItem = booking },
                        onComplete = { onMarkCompleted(booking.id) },
                        onCancel = { onCancelConsultation(booking.id) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            if (showDirectoryMode) {
                // Bar-Council Advocate Directory (11,512)
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SectionHeader(
                            title = "Bar-Council Advocate Directory",
                            subtitle = "${filteredDirectory.size} Bar-enrolled advocates matching filters"
                        )
                        LuxuryPillSearchField(
                            query = dirQuery,
                            onQueryChange = { dirQuery = it.take(60) },
                            placeholder = "Search advocate name, enrollment no., court...",
                            testTag = "directory_search_input"
                        )
                    }
                }

                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(practiceAreaFilters) { area ->
                            LuxuryFilterChip(
                                selected = dirPractice == area,
                                onClick = { dirPractice = area },
                                label = area
                            )
                        }
                    }
                }

                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(VakilsearchCatalog.barCouncilStates) { st ->
                            LuxuryFilterChip(
                                selected = dirState == st,
                                onClick = { dirState = st },
                                label = st
                            )
                        }
                    }
                }

                if (filteredDirectory.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, Color(0xFFDCE6F5)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Text(
                                text = "No Bar-Council advocates matched your search/state filter.",
                                style = MaterialTheme.typography.bodySmall,
                                color = LuxuryNavySecondary.copy(alpha = 0.75f),
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    }
                } else {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Showing ${startIdx + 1}–$endIdx of ${filteredDirectory.size}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = LuxuryNavyPrimary
                            )
                            Text(
                                text = "Page $safePage / $totalPages",
                                style = MaterialTheme.typography.labelSmall,
                                color = LuxuryNavySecondary.copy(alpha = 0.72f)
                            )
                        }
                    }

                    items(pagedAdvocates, key = { "${it.enrollmentNo}_${it.name}" }) { adv ->
                        DirectoryAdvocateCard(
                            advocate = adv,
                            onViewCard = {
                                visitingCardTarget = adv.toVisitingCardData() to {
                                    directoryBookingTarget = adv
                                }
                            },
                            onConsult = { directoryBookingTarget = adv },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = { if (safePage > 1) dirPage = safePage - 1 },
                                enabled = safePage > 1,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Color(0xFFDCE6F5)),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("directory_prev_page")
                            ) {
                                Text("← Previous", fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { if (safePage < totalPages) dirPage = safePage + 1 },
                                enabled = safePage < totalPages,
                                colors = ButtonDefaults.buttonColors(containerColor = LuxuryNavyPrimary, contentColor = LuxuryGold),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("directory_next_page")
                            ) {
                                Text("Next Page >", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                // Verified Specialists — Find a Lawyer by City/State, Practice Area, Experience, Rating & Fee
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeader(
                            title = "Find a Verified Lawyer / Expert (${filteredExperts.size})",
                            subtitle = "Filter by City/State, Practice Area, Rating, Experience & Fee",
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        LuxuryPillSearchField(
                            query = verifiedSearchQuery,
                            onQueryChange = { verifiedSearchQuery = it.take(60) },
                            placeholder = "Search lawyer name, city, state or practice area...",
                            testTag = "verified_lawyer_search_input",
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        val roleChips = listOf(
                            "ALL" to "All Pros",
                            "ADV" to "ADV",
                            "CA" to "CA",
                            "CS" to "CS",
                            "IP" to "IP Attorney"
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(roleChips) { (key, label) ->
                                LuxuryFilterChip(
                                    selected = activeRoleFilter == key,
                                    onClick = {
                                        val next = if (key != "ALL" && activeRoleFilter == key) "ALL" else key
                                        activeRoleFilter = next
                                        onSelectRoleFilter(next)
                                    },
                                    label = label,
                                    modifier = Modifier.testTag("expert_filter_${key.lowercase()}")
                                )
                            }
                        }
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            items(availableCities) { cityName ->
                                LuxuryFilterChip(
                                    selected = selectedCityFilter == cityName,
                                    onClick = { selectedCityFilter = cityName },
                                    label = cityName
                                )
                            }
                        }
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            items(listOf("Top Rated", "Experience", "Lowest Fee")) { sortLabel ->
                                LuxuryFilterChip(
                                    selected = selectedSortMode == sortLabel,
                                    onClick = { selectedSortMode = sortLabel },
                                    label = "Sort: $sortLabel"
                                )
                            }
                        }
                    }
                }

                if (filteredExperts.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, Color(0xFFDCE6F5)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Text(
                                text = "No verified lawyers matched your city/practice filters. Try clearing filters or explore the 11,512+ Bar Directory tab.",
                                style = MaterialTheme.typography.bodySmall,
                                color = LuxuryNavySecondary.copy(alpha = 0.78f),
                                modifier = Modifier.padding(18.dp)
                            )
                        }
                    }
                } else {
                    items(filteredExperts, key = { it.id }) { expert ->
                        ExpertSpecialistCard(
                            expert = expert,
                            onViewCard = {
                                visitingCardTarget = expert.toVisitingCardData() to {
                                    bookingTarget = expert to "AUDIO"
                                }
                            },
                            onBookAudio = { bookingTarget = expert to "AUDIO" },
                            onBookVideo = { bookingTarget = expert to "VIDEO" },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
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

    visitingCardTarget?.let { (cardData, onBook) ->
        AdvocateVisitingCardSheet(
            card = cardData,
            onBookCallback = onBook,
            onDismiss = { visitingCardTarget = null }
        )
    }
}

@Composable
private fun DirectoryAdvocateCard(
    advocate: DirectoryAdvocate,
    onViewCard: () -> Unit,
    onConsult: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        shadowElevation = 3.dp,
        border = BorderStroke(1.dp, Color(0xFFFDE68A)),
        modifier = modifier
            .fillMaxWidth()
            .luxuryBounceClick { onViewCard() }
    ) {
        Column(
            modifier = Modifier.padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_sticker_advocate_gavel),
                    contentDescription = "Bar Council Advocate",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(42.dp)
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = advocate.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = LuxuryNavyPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Bar Council of ${advocate.barCouncil}",
                        style = MaterialTheme.typography.labelSmall,
                        color = LuxuryRoyalBlue,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${advocate.practiceArea} • ${advocate.courts}",
                        style = MaterialTheme.typography.bodySmall,
                        color = LuxuryNavySecondary.copy(alpha = 0.76f),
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
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, LuxuryGoldDeep.copy(alpha = 0.65f)),
                    modifier = Modifier.luxuryBounceClick { onConsult() }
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
                        Icon(
                            Icons.Rounded.Gavel,
                            contentDescription = null,
                            tint = VakilOnGold,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            "Consult / Callback",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = VakilOnGold
                        )
                    }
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
    var selectedDate by remember { mutableStateOf(VakilsearchCatalog.consultationDates.first()) }
    var selectedSlot by remember { mutableStateOf(VakilsearchCatalog.consultationSlots.first()) }
    var clientName by remember { mutableStateOf(defaultName) }
    var phone by remember { mutableStateOf(defaultPhone) }
    var topic by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    val fee = if (mode == "AUDIO") pricingConfig.audioCallFeeInr else pricingConfig.videoCallFeeInr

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
                    AvatarMonogram(name = advocate.name)
                    Column {
                        Text(advocate.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                        Text(
                            "${advocate.barCouncil} • ${advocate.enrollmentNo}",
                            style = MaterialTheme.typography.bodySmall,
                            color = LuxuryNavySecondary.copy(alpha = 0.72f)
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close callback sheet")
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFF0FDF4),
                border = BorderStroke(1.dp, Color(0xFF86EFAC)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Direct call to an advocate is FREE. Scheduling a confirmed callback with this specific High Court / Supreme Court / Verified Advocate is ${formatInr(pricingConfig.audioCallFeeInr)} (Audio) or ${formatInr(pricingConfig.videoCallFeeInr)}+ (Video).",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF14532D),
                    modifier = Modifier.padding(10.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFF6F9FF),
                border = BorderStroke(1.dp, Color(0xFFDCE6F5)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = LuxuryNavyPrimary, modifier = Modifier.size(18.dp))
                    Text(
                        text = "${advocate.practiceArea} • ${advocate.courts}",
                        style = MaterialTheme.typography.bodySmall,
                        color = LuxuryNavyPrimary
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(
                    Triple("AUDIO", "Audio Callback", pricingConfig.audioCallFeeInr),
                    Triple("VIDEO", "Video Callback", pricingConfig.videoCallFeeInr)
                ).forEach { (key, label, price) ->
                    val selected = mode == key
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) LuxuryNavyPrimary else Color(0xFFF6F9FF),
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) LuxuryGold else Color(0xFFDCE6F5)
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
                                color = if (selected) Color.White else LuxuryNavyPrimary
                            )
                            Text(
                                text = formatInr(price),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (selected) LuxuryGold else LuxuryNavyPrimary
                            )
                        }
                    }
                }
            }

            Text(text = "Choose Preferred Callback Date", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(VakilsearchCatalog.consultationDates) { date ->
                    FilterChip(
                        selected = selectedDate == date,
                        onClick = { selectedDate = date },
                        label = { Text(date, fontSize = 11.sp) }
                    )
                }
            }

            Text(text = "Choose Time Slot (IST)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(VakilsearchCatalog.consultationSlots) { slot ->
                    FilterChip(
                        selected = selectedSlot == slot,
                        onClick = { selectedSlot = slot },
                        label = { Text(slot, fontSize = 11.sp) }
                    )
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
                            val scheduledTopic = "[Slot: $selectedDate • $selectedSlot] ${topic.trim()}"
                            onConfirm(mode, clientName.trim(), phone.trim(), scheduledTopic)
                        }
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = VakilGold, contentColor = VakilOnGold),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                if (isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), color = VakilOnGold, strokeWidth = 2.dp)
                } else {
                    Text("Schedule Callback • ${formatInr(fee)}", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
private fun ExpertSpecialistCard(
    expert: ExpertSpecialist,
    onViewCard: () -> Unit,
    onBookAudio: () -> Unit,
    onBookVideo: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        shadowElevation = 4.dp,
        border = BorderStroke(1.dp, Color(0xFFDCE6F5)),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onViewCard)
            .testTag("expert_card_${expert.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                UploadedPhotoAvatar(
                    photoPath = expert.photoPath,
                    fallbackMonogram = expert.name.trim().take(2).uppercase().ifBlank { "VD" },
                    contentDescription = expert.name,
                    size = 48.dp,
                    cornerRadius = 14.dp
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = expert.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryNavyPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFFFFFBEB),
                            border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.55f))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = LuxuryGoldDeep,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = " ${expert.rating}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = VakilOnGold
                                )
                            }
                        }
                    }
                    Text(
                        text = expert.practiceArea,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = LuxuryRoyalBlue
                    )
                    Text(
                        text = "${expert.credentials} • ${expert.experienceYears} yrs • ${expert.city}",
                        style = MaterialTheme.typography.labelSmall,
                        color = LuxuryNavySecondary.copy(alpha = 0.72f)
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
                        tint = LuxuryNavySecondary.copy(alpha = 0.7f),
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = expert.languages.joinToString(", "),
                        style = MaterialTheme.typography.labelSmall,
                        color = LuxuryNavySecondary.copy(alpha = 0.75f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFECFDF5))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = LuxurySuccess,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Next slot: ${expert.nextAvailable} • ${expert.consultationsDone}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = LuxurySuccess,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (expert.chargesLabel.isNotBlank()) {
                    Text(
                        text = expert.chargesLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        fontWeight = FontWeight.ExtraBold,
                        color = LuxuryNavyPrimary,
                        maxLines = 1
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFF3F8FF),
                    border = BorderStroke(1.2.dp, LuxuryNavyPrimary),
                    modifier = Modifier
                        .weight(1f)
                        .luxuryBounceClick { onBookAudio() }
                        .testTag("book_audio_${expert.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Call, contentDescription = null, tint = LuxuryNavyPrimary, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "Audio Callback ${formatInr(expert.audioFeeInr)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.2.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryNavyPrimary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, LuxuryGoldDeep.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .weight(1f)
                        .luxuryBounceClick { onBookVideo() }
                        .testTag("book_video_${expert.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(LuxuryGoldLight, LuxuryGold, Color(0xFFF5B700))
                                )
                            )
                            .padding(horizontal = 5.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Videocam, contentDescription = null, tint = VakilOnGold, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "Video Callback ${formatInr(expert.videoFeeInr)}+",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.2.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = VakilOnGold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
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
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        shadowElevation = 3.dp,
        border = BorderStroke(
            width = 1.dp,
            color = if (isScheduled) LuxuryRoyalBlue.copy(alpha = 0.35f) else Color(0xFFDCE6F5)
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("booked_consultation_${booking.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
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
                        fontWeight = FontWeight.ExtraBold,
                        color = LuxuryNavyPrimary
                    )
                    Text(
                        text = "${booking.practiceArea} • Paid ${formatInr(booking.feeInr)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = LuxuryNavySecondary.copy(alpha = 0.75f)
                    )
                }
                StatusPill(label = booking.status, statusKey = booking.status)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF6F9FF))
                    .padding(horizontal = 12.dp, vertical = 9.dp),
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
                        tint = LuxuryNavyPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${booking.scheduledDate} • ${booking.scheduledSlot}",
                        style = MaterialTheme.typography.labelMedium,
                        color = LuxuryNavyPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (booking.consultationMode == "VIDEO") Icons.Rounded.Videocam else Icons.Rounded.Call,
                        contentDescription = null,
                        tint = LuxuryRoyalBlue,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "${booking.consultationMode} CALLBACK",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = LuxuryRoyalBlue
                    )
                }
            }

            Text(
                text = "Topic: ${booking.topicSummary}",
                style = MaterialTheme.typography.bodySmall,
                color = LuxuryNavySecondary.copy(alpha = 0.78f),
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
        containerColor = Color.White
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
                    UploadedPhotoAvatar(
                        photoPath = expert.photoPath,
                        fallbackMonogram = expert.name.trim().take(2).uppercase().ifBlank { "VD" },
                        contentDescription = expert.name,
                        size = 46.dp,
                        cornerRadius = 12.dp
                    )
                    Column {
                        Text(
                            text = expert.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryNavyPrimary
                        )
                        Text(
                            text = "${expert.practiceArea} • ${expert.licenseNumber}",
                            style = MaterialTheme.typography.bodySmall,
                            color = LuxuryNavySecondary.copy(alpha = 0.72f)
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close booking")
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFF0FDF4),
                border = BorderStroke(1.dp, Color(0xFF86EFAC)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Direct call to an advocate is FREE. Paid Audio (${formatInr(expert.audioFeeInr)}) / Video (${formatInr(expert.videoFeeInr)}+) schedules a confirmed callback slot with your chosen High Court, Supreme Court, or Verified Advocate.",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF14532D),
                    modifier = Modifier.padding(10.dp)
                )
            }

            Text(text = "Select Callback Appointment Mode & Fee", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(
                    Triple("AUDIO", "Audio Callback", expert.audioFeeInr),
                    Triple("VIDEO", "Video Callback", expert.videoFeeInr)
                ).forEach { (key, label, price) ->
                    val selected = mode == key
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) LuxuryNavyPrimary else Color(0xFFF6F9FF),
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) LuxuryGold else Color(0xFFDCE6F5)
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
                                tint = if (selected) LuxuryGold else LuxuryNavySecondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) Color.White else LuxuryNavyPrimary
                            )
                            Text(
                                text = formatInr(price),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (selected) LuxuryGold else LuxuryNavyPrimary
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
                        text = "Book ${if (mode == "AUDIO") "Audio" else "Video"} Callback • ${formatInr(activeFee)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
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
        containerColor = Color.White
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
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = LuxuryNavyPrimary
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
                Text("Update Slot", fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}
