package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import android.content.Intent
import android.net.Uri
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CaCsServiceItem
import com.example.data.DynamicResourceEntity
import com.example.data.LegalServiceItem
import com.example.data.ServiceCategory
import com.example.data.ServicePlan
import com.example.data.UserProfile
import com.example.data.VakilsearchCatalog
import com.example.ui.components.Home3DIconKind
import com.example.ui.components.InstitutionalBuilding3DIcon
import com.example.ui.components.LuxuryDarkSummaryBanner
import com.example.ui.components.LuxuryFilterChip
import com.example.ui.components.LuxuryPillSearchField
import com.example.ui.components.LuxurySegmentTab
import com.example.ui.components.LuxurySegmentedBar
import com.example.ui.components.Service3DBadgeIcon
import com.example.ui.components.SubPageSkyHeroHeader
import com.example.ui.components.extractDisplayName
import com.example.ui.components.formatInr
import com.example.ui.components.luxuryBounceClick
import com.example.ui.theme.LuxuryBackground
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryGoldDeep
import com.example.ui.theme.LuxuryGoldLight
import com.example.ui.theme.LuxuryNavyPrimary
import com.example.ui.theme.LuxuryNavySecondary
import com.example.ui.theme.LuxuryOrange
import com.example.ui.theme.LuxuryPinkGold
import com.example.ui.theme.LuxuryRoyalBlue
import com.example.ui.theme.LuxurySuccess
import com.example.ui.theme.LuxuryTeal
import com.example.ui.theme.LuxuryViolet
import com.example.ui.theme.VakilEmerald
import com.example.ui.theme.VakilGold
import com.example.ui.theme.VakilNavy
import com.example.ui.theme.VakilOnGold

private val caCsCategories = listOf(
    "All",
    "Company & LLP",
    "GST",
    "ITR & Balance Sheet",
    "Trademark & ISO",
    "FSSAI & Licenses",
    "ROC, DSC & NGO"
)

@Composable
fun ServicesScreen(
    services: List<LegalServiceItem>,
    caCsCatalog: List<CaCsServiceItem>,
    dynamicServiceButtons: List<DynamicResourceEntity> = emptyList(),
    selectedCategory: ServiceCategory?,
    showCaCsMode: Boolean,
    defaultUserName: String,
    defaultPhone: String,
    isBusy: Boolean,
    onToggleCaCsMode: (Boolean) -> Unit,
    onSelectCategory: (ServiceCategory?) -> Unit,
    onSelectService: (LegalServiceItem) -> Unit,
    onOpenLawCourses: () -> Unit = {},
    onOpenCaseTracker: () -> Unit = {},
    onBookCaCsService: (
        item: CaCsServiceItem,
        clientName: String,
        phone: String,
        city: String,
        attachedDocs: List<String>,
        onDone: () -> Unit
    ) -> Unit
) {
    val servicesContext = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCaCsCat by remember { mutableStateOf("All") }
    var selectedCaCsItem by remember { mutableStateOf<CaCsServiceItem?>(null) }

    val filteredServices = remember(services, selectedCategory, searchQuery) {
        val q = searchQuery.trim().lowercase()
        val tokens = q.split(Regex("\\s+")).filter { it.isNotBlank() }
        services.mapNotNull { item ->
            val catMatch = selectedCategory == null || item.category == selectedCategory
            if (!catMatch) return@mapNotNull null
            if (q.isEmpty()) return@mapNotNull 0 to item

            val title = item.title.lowercase()
            val shortTitle = item.shortTitle.lowercase()
            val subtitle = item.subtitle.lowercase()
            val docs = item.requiredDocs.joinToString(" ").lowercase()
            val haystack = "$title $shortTitle $subtitle $docs"
            if (!tokens.all { haystack.contains(it) }) return@mapNotNull null

            val score = when {
                title.startsWith(q) || shortTitle.startsWith(q) -> 0
                title.contains(q) || shortTitle.contains(q) -> 1
                subtitle.contains(q) -> 2
                else -> 3
            }
            score to item
        }.sortedBy { it.first }.map { it.second }
    }

    val filteredCaCs = remember(caCsCatalog, selectedCaCsCat, searchQuery) {
        val q = searchQuery.trim().lowercase()
        caCsCatalog.filter { item ->
            val catMatch = selectedCaCsCat == "All" || item.category == selectedCaCsCat
            val textMatch = q.isEmpty() ||
                item.name.lowercase().contains(q) ||
                item.category.lowercase().contains(q)
            catMatch && textMatch
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LuxuryBackground)
            .testTag("services_screen")
    ) {
        // Unified Sky-Courthouse Hero Header with Crest Logo + Mode Switcher + Pill Search
        SubPageSkyHeroHeader(
            title = "Legal & Tax Desk",
            subtitle = if (showCaCsMode) {
                "${caCsCatalog.size} CA & CS filings • Transparent Govt + Service fee"
            } else {
                "${services.size} flagship court, business & compliance plans"
            },
            badgeLabel = if (showCaCsMode) "${caCsCatalog.size} CA/CS" else "VERIFIED",
            showAdvocateSticker = true,
            bottomSlot = {
                LuxurySegmentedBar(
                    tabs = listOf(
                        LuxurySegmentTab("Featured (${services.size})", "tab_featured_services"),
                        LuxurySegmentTab("CA / CS Catalog (${caCsCatalog.size})", "tab_cacs_catalog")
                    ),
                    selectedIndex = if (showCaCsMode) 1 else 0,
                    onSelect = { idx -> onToggleCaCsMode(idx == 1) }
                )

                LuxuryPillSearchField(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it.take(60) },
                    placeholder = if (showCaCsMode) {
                        "Search GST, ITR, Pvt Ltd, FSSAI, ISO, Uttar Pradesh..."
                    } else {
                        "Search Court Marriage, Rent Agreement, Challan, GST..."
                    },
                    testTag = "services_search_input"
                )
            }
        )

        if (showCaCsMode) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(caCsCategories) { cat ->
                    LuxuryFilterChip(
                        selected = selectedCaCsCat == cat,
                        onClick = { selectedCaCsCat = cat },
                        label = cat,
                        modifier = Modifier.testTag("cacs_cat_${cat.lowercase().replace(" ", "_")}")
                    )
                }
            }

            if (filteredCaCs.isEmpty()) {
                EmptyServicesState(
                    message = "No matching CA / CS services found for \"$searchQuery\"."
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Showing ${filteredCaCs.size} ICAI & ICSI compliance filings",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = LuxuryNavyPrimary
                            )
                            Text(
                                text = "Tap to book",
                                style = MaterialTheme.typography.labelSmall,
                                color = LuxuryGoldDeep,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    items(filteredCaCs, key = { "${it.sr}_${it.name}" }) { item ->
                        CaCsServiceCard(
                            item = item,
                            onBookClick = { selectedCaCsItem = item }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(22.dp)) }
                }
            }
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    LuxuryFilterChip(
                        selected = selectedCategory == null,
                        onClick = { onSelectCategory(null) },
                        label = "All (${services.size})",
                        modifier = Modifier.testTag("filter_cat_all")
                    )
                }
                items(ServiceCategory.entries) { cat ->
                    LuxuryFilterChip(
                        selected = selectedCategory == cat,
                        onClick = { onSelectCategory(if (selectedCategory == cat) null else cat) },
                        label = cat.shortLabel,
                        modifier = Modifier.testTag("filter_cat_${cat.key.lowercase()}")
                    )
                }
            }

            if (filteredServices.isEmpty()) {
                EmptyServicesState("Try clearing your search or choosing another category.")
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color(0xFFF6F9FF),
                            border = BorderStroke(1.2.dp, LuxuryRoyalBlue.copy(alpha = 0.45f)),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .luxuryBounceClick { onOpenCaseTracker() }
                                .testTag("services_all_courts_status_btn")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .background(LuxuryRoyalBlue, RoundedCornerShape(12.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AccountBalance,
                                            contentDescription = "All India Courts & Case Status",
                                            tint = Color.White,
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "All India Courts & Case Status",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = LuxuryNavyPrimary,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = "Supreme Court • 25 High Courts • 11 Tribunals • NJDG • eCourts",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = LuxuryRoyalBlue,
                                            maxLines = 2
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = "Open All India Courts",
                                    tint = LuxuryRoyalBlue,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    if (dynamicServiceButtons.isNotEmpty()) {
                        items(dynamicServiceButtons, key = { "dyn_svc_${it.id}" }) { customBtn ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (customBtn.highlighted) Color(0xFFFFFBF0) else Color.White,
                                border = BorderStroke(
                                    1.dp,
                                    if (customBtn.highlighted) LuxuryGold else Color(0xFFDCE6F5)
                                ),
                                shadowElevation = 2.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .luxuryBounceClick {
                                        if (customBtn.targetUrl.isNotBlank()) {
                                            runCatching {
                                                servicesContext.startActivity(
                                                    Intent(Intent.ACTION_VIEW, Uri.parse(customBtn.targetUrl))
                                                )
                                            }
                                        }
                                    }
                                    .testTag("dynamic_service_button_${customBtn.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        if (customBtn.badge.isNotBlank()) {
                                            Surface(shape = RoundedCornerShape(50), color = VakilGold) {
                                                Text(
                                                    text = customBtn.badge.uppercase(),
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = VakilOnGold,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = customBtn.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = LuxuryNavyPrimary
                                        )
                                        if (customBtn.subtitle.isNotBlank()) {
                                            Text(
                                                text = customBtn.subtitle,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = LuxuryNavySecondary.copy(alpha = 0.74f)
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = "Open ${customBtn.title}",
                                        tint = LuxuryNavyPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = LuxuryNavyPrimary,
                            border = BorderStroke(1.2.dp, LuxuryGold.copy(alpha = 0.7f)),
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .luxuryBounceClick { onOpenLawCourses() }
                                .testTag("services_law_courses_banner")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .background(LuxuryGold, RoundedCornerShape(12.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.School,
                                            contentDescription = "Law Courses",
                                            tint = VakilOnGold,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "VakeelDesk Academy",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = "BA.LL.B / LL.M • ₹2,000/mo EMI • 17 FREE Courses • AIBE & Judiciary",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = LuxuryGoldLight,
                                            maxLines = 2
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = "Open VakeelDesk Academy",
                                    tint = LuxuryGold,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                    items(filteredServices, key = { it.id }) { service ->
                        ServiceCatalogCard(
                            service = service,
                            onClick = { onSelectService(service) }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(22.dp)) }
                }
            }
        }
    }

    selectedCaCsItem?.let { item ->
        CaCsBookingSheet(
            item = item,
            defaultName = defaultUserName,
            defaultPhone = defaultPhone,
            isBusy = isBusy,
            onDismiss = { selectedCaCsItem = null },
            onSubmit = { clientName, phone, city, attachedDocs ->
                onBookCaCsService(item, clientName, phone, city, attachedDocs) {
                    selectedCaCsItem = null
                }
            }
        )
    }
}

@Composable
private fun EmptyServicesState(message: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            shadowElevation = 3.dp,
            border = BorderStroke(1.dp, Color(0xFFDCE6F5))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEAF2FF)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = LuxuryNavyPrimary
                    )
                }
                Text(
                    text = "No matching services found",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = LuxuryNavyPrimary
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = LuxuryNavySecondary.copy(alpha = 0.72f)
                )
            }
        }
    }
}

@Composable
private fun CaCsServiceCard(
    item: CaCsServiceItem,
    onBookClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        shadowElevation = 3.dp,
        border = BorderStroke(1.dp, Color(0xFFDBEAFE)),
        modifier = Modifier
            .fillMaxWidth()
            .luxuryBounceClick { onBookClick() }
            .testTag("cacs_card_${item.sr}")
    ) {
        Column(
            modifier = Modifier.padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_sticker_cacs_tax),
                    contentDescription = "CA / CS Service",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(44.dp)
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFFEFF6FF),
                            border = BorderStroke(1.dp, Color(0xFFBFDBFE))
                        ) {
                            Text(
                                text = "#${item.sr}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = LuxuryRoyalBlue,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFFFEF3C7),
                            border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = item.category,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = VakilOnGold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = LuxuryNavyPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF6F9FF))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                ) {
                    Text(
                        text = "Govt: ${formatInr(item.govtFeeInr)} • Fee: ${formatInr(item.serviceFeeInr)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = LuxuryNavySecondary.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Total ${formatInr(item.totalFeeInr)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = LuxuryNavyPrimary,
                        maxLines = 1
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, LuxuryGoldDeep.copy(alpha = 0.65f))
                ) {
                    Row(
                        modifier = Modifier
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(LuxuryGoldLight, LuxuryGold, Color(0xFFF5B700))
                                )
                            )
                            .padding(horizontal = 13.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Book Now",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = VakilOnGold,
                            maxLines = 1,
                            softWrap = false
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = VakilOnGold,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun CaCsBookingSheet(
    item: CaCsServiceItem,
    defaultName: String,
    defaultPhone: String,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (clientName: String, phone: String, city: String, attachedDocs: List<String>) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var clientName by remember { mutableStateOf(defaultName) }
    var phone by remember { mutableStateOf(defaultPhone) }
    var city by remember { mutableStateOf("Delhi NCR") }
    var attachedDocs by remember { mutableStateOf<List<String>>(emptyList()) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val docPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            val names = uris.map { extractDisplayName(context, it) }
            attachedDocs = (attachedDocs + names).distinct().take(10)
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
                    Image(
                        painter = painterResource(id = R.drawable.img_vakeeldesk_crest_sticker),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(36.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = item.category.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryRoyalBlue
                        )
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryNavyPrimary
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close CA/CS booking")
                }
            }

            LuxuryDarkSummaryBanner {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "Govt Fee: ${formatInr(item.govtFeeInr)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                        Text(
                            text = "Professional Fee: ${formatInr(item.serviceFeeInr)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("TOTAL FEE", style = MaterialTheme.typography.labelSmall, color = LuxuryGoldLight)
                        Text(
                            text = formatInr(item.totalFeeInr),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryGold
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFF6F9FF),
                border = BorderStroke(1.dp, Color(0xFFDCE6F5)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Description,
                            contentDescription = null,
                            tint = LuxuryNavyPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            "Key Documents Needed",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = LuxuryNavyPrimary
                        )
                    }
                    Text(
                        text = item.docsHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = LuxuryNavySecondary.copy(alpha = 0.8f)
                    )
                }
            }

            OutlinedTextField(
                value = clientName,
                onValueChange = { clientName = it.take(80) },
                label = { Text("Applicant / Business Name *") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cacs_name_input")
            )
            OutlinedTextField(
                value = phone,
                onValueChange = { raw -> phone = raw.filter { it.isDigit() || it == '+' || it == ' ' }.take(20) },
                label = { Text("Mobile / WhatsApp Number *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cacs_phone_input")
            )
            OutlinedTextField(
                value = city,
                onValueChange = { city = it.take(50) },
                label = { Text("City / State") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Zero-permission SAF Document Upload for CA & Company Registration
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFF6F9FF),
                border = BorderStroke(1.dp, Color(0xFFDCE6F5)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Upload Required Documents",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = LuxuryNavyPrimary
                            )
                            Text(
                                text = "Attach PAN, Aadhaar, Address Proof or PDF/Images",
                                style = MaterialTheme.typography.labelSmall,
                                color = LuxuryNavySecondary.copy(alpha = 0.72f)
                            )
                        }
                        OutlinedButton(
                            onClick = { docPickerLauncher.launch(arrayOf("application/pdf", "image/*")) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("cacs_upload_docs_button")
                        ) {
                            Icon(Icons.Rounded.AttachFile, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Upload", fontWeight = FontWeight.Bold)
                        }
                    }
                    if (attachedDocs.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            attachedDocs.forEach { docName ->
                                InputChip(
                                    selected = true,
                                    onClick = { attachedDocs = attachedDocs - docName },
                                    label = { Text(docName.take(26), maxLines = 1) },
                                    trailingIcon = {
                                        Icon(Icons.Rounded.Close, contentDescription = "Remove $docName", modifier = Modifier.size(14.dp))
                                    }
                                )
                            }
                        }
                    }
                }
            }

            if (errorText != null) {
                Text(errorText ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = {
                    when {
                        clientName.trim().isEmpty() -> errorText = "Please enter your name or business name."
                        phone.count { it.isDigit() } < 8 -> errorText = "Please enter a valid mobile number."
                        else -> {
                            errorText = null
                            onSubmit(clientName.trim(), phone.trim(), city.trim(), attachedDocs)
                        }
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = VakilGold, contentColor = VakilOnGold),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("cacs_submit_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), color = VakilOnGold, strokeWidth = 2.dp)
                } else {
                    Text("Proceed to Pay • ${formatInr(item.totalFeeInr)}", fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

@Composable
private fun ServiceCatalogCard(
    service: LegalServiceItem,
    onClick: () -> Unit
) {
    val (accent, iconKind) = remember(service.category) {
        when (service.category) {
            ServiceCategory.COURT_PERSONAL -> LuxuryPinkGold to Home3DIconKind.COURT_DOCS
            ServiceCategory.BUSINESS_SETUP -> LuxuryRoyalBlue to Home3DIconKind.BUSINESS_REG
            ServiceCategory.TAX_GST -> LuxuryTeal to Home3DIconKind.TAX_GST
            ServiceCategory.TRADEMARK_IP -> LuxuryViolet to Home3DIconKind.INTELLECTUAL_PROP
            ServiceCategory.LEGAL_DOCS -> LuxuryRoyalBlue to Home3DIconKind.AGREEMENTS
            ServiceCategory.LICENSES -> LuxuryOrange to Home3DIconKind.COMPLIANCE
        }
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        shadowElevation = 3.dp,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.24f)),
        modifier = Modifier
            .fillMaxWidth()
            .luxuryBounceClick { onClick() }
            .testTag("service_card_${service.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                val stickerRes = when {
                    service.id == "court_marriage" -> R.drawable.img_sticker_court_marriage
                    service.id == "rent_agreement" -> R.drawable.img_sticker_rent_agreement
                    service.id == "vehicle_challan" -> R.drawable.img_sticker_vehicle_challan
                    service.category == ServiceCategory.TAX_GST -> R.drawable.img_sticker_cacs_tax
                    service.category == ServiceCategory.COURT_PERSONAL -> R.drawable.img_sticker_advocate_gavel
                    else -> null
                }
                if (stickerRes != null) {
                    Image(
                        painter = painterResource(id = stickerRes),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(46.dp)
                    )
                } else {
                    Service3DBadgeIcon(
                        kind = iconKind,
                        accent = accent,
                        modifier = Modifier.size(44.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = accent.copy(alpha = 0.10f),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.30f))
                        ) {
                            Text(
                                text = service.category.shortLabel.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                color = accent,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFFFFFBEB),
                            border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.55f))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = LuxuryGoldDeep,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = " ${service.rating}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = VakilOnGold
                                )
                            }
                        }
                    }
                    Text(
                        text = service.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = LuxuryNavyPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = service.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = LuxuryNavySecondary.copy(alpha = 0.74f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFF6F9FF))
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = formatInr(service.startingPriceInr),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryNavyPrimary,
                            maxLines = 1
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = LuxurySuccess.copy(alpha = 0.13f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = LuxurySuccess,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = service.turnaroundLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    fontWeight = FontWeight.Bold,
                                    color = LuxurySuccess,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    Text(
                        text = service.govtFeeNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = LuxuryNavySecondary.copy(alpha = 0.70f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, LuxuryGoldDeep.copy(alpha = 0.65f))
                ) {
                    Row(
                        modifier = Modifier
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(LuxuryGoldLight, LuxuryGold, Color(0xFFF5B700))
                                )
                            )
                            .padding(horizontal = 13.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "View Plans",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = VakilOnGold,
                            maxLines = 1,
                            softWrap = false
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = VakilOnGold,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ServiceApplicationSheet(
    service: LegalServiceItem,
    defaultBusinessName: String,
    userProfile: UserProfile?,
    userDisplayName: String,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (
        plan: ServicePlan,
        businessName: String,
        applicantName: String,
        phone: String,
        state: String,
        notes: String?
    ) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedPlanIdx by remember(service.id) {
        mutableIntStateOf(if (service.plans.size > 1) 1 else 0)
    }
    var businessName by remember(service.id, defaultBusinessName) {
        mutableStateOf(
            defaultBusinessName.ifBlank { userProfile?.companyName.orEmpty() }
        )
    }
    var applicantName by remember(service.id) {
        mutableStateOf(
            userProfile?.fullName?.takeIf { it.isNotBlank() } ?: userDisplayName
        )
    }
    var phone by remember(service.id) {
        mutableStateOf(userProfile?.phone.orEmpty())
    }
    var selectedState by remember(service.id) {
        mutableStateOf(userProfile?.state?.takeIf { it.isNotBlank() } ?: "Maharashtra")
    }
    var notes by remember(service.id) { mutableStateOf("") }
    var attachedDocs by remember(service.id) { mutableStateOf<List<String>>(emptyList()) }
    var formError by remember { mutableStateOf<String?>(null) }

    val docPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            val names = uris.map { extractDisplayName(context, it) }
            attachedDocs = (attachedDocs + names).distinct().take(10)
        }
    }

    val activePlan = service.plans.getOrElse(selectedPlanIdx) { service.plans.first() }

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
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_vakeeldesk_crest_sticker),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(38.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = service.category.label.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = LuxuryRoyalBlue,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = service.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryNavyPrimary
                        )
                        Text(
                            text = "${service.turnaroundLabel} • ${service.govtFeeNote}",
                            style = MaterialTheme.typography.bodySmall,
                            color = LuxuryNavySecondary.copy(alpha = 0.72f)
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close service details")
                }
            }

            Text(
                text = "Choose Your Package",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = LuxuryNavyPrimary
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                service.plans.forEachIndexed { idx, plan ->
                    val selected = idx == selectedPlanIdx
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) Color(0xFFF3F8FF) else Color(0xFFFAFAFC),
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) LuxuryNavyPrimary else Color(0xFFDCE6F5)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedPlanIdx = idx }
                            .testTag("service_plan_${plan.name.lowercase().replace(" ", "_")}")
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = plan.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = LuxuryNavyPrimary
                                    )
                                    if (plan.badge != null) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = VakilGold
                                        ) {
                                            Text(
                                                text = plan.badge,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = VakilOnGold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = formatInr(plan.priceInr),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = LuxuryNavyPrimary
                                )
                            }
                            plan.highlights.forEach { bullet ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = VakilEmerald,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = bullet,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = LuxuryNavySecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFF6F9FF),
                border = BorderStroke(1.dp, Color(0xFFDCE6F5)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Description,
                            contentDescription = null,
                            tint = LuxuryNavyPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Documents Checklist",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = LuxuryNavyPrimary
                        )
                    }
                    service.requiredDocs.forEach { doc ->
                        Text(
                            text = "• $doc",
                            style = MaterialTheme.typography.bodySmall,
                            color = LuxuryNavySecondary.copy(alpha = 0.82f)
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (attachedDocs.isEmpty()) "Attach PDF / Photo Docs (Optional)" else "${attachedDocs.size} file(s) attached",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = LuxuryRoyalBlue
                        )
                        OutlinedButton(
                            onClick = { docPickerLauncher.launch(arrayOf("application/pdf", "image/*")) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("service_upload_docs_button")
                        ) {
                            Icon(Icons.Rounded.AttachFile, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Upload Docs", fontWeight = FontWeight.Bold)
                        }
                    }
                    if (attachedDocs.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            attachedDocs.forEach { docName ->
                                InputChip(
                                    selected = true,
                                    onClick = { attachedDocs = attachedDocs - docName },
                                    label = { Text(docName.take(26), maxLines = 1) },
                                    trailingIcon = {
                                        Icon(Icons.Rounded.Close, contentDescription = "Remove $docName", modifier = Modifier.size(14.dp))
                                    }
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = Color(0xFFE5ECF6))

            Text(
                text = "Applicant & Filing Details",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = LuxuryNavyPrimary
            )

            OutlinedTextField(
                value = businessName,
                onValueChange = { businessName = it.take(120) },
                label = { Text("Business / Brand / Proposed Name *") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("apply_business_name_input")
            )

            OutlinedTextField(
                value = applicantName,
                onValueChange = { applicantName = it.take(100) },
                label = { Text("Applicant Full Name *") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("apply_applicant_name_input")
            )

            OutlinedTextField(
                value = phone,
                onValueChange = { raw -> phone = raw.filter { it.isDigit() || it == '+' || it == ' ' }.take(20) },
                label = { Text("Mobile Number (WhatsApp / Call) *") },
                placeholder = { Text("+91 98765 43210") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("apply_phone_input")
            )

            Text(text = "State of Registration *", style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                VakilsearchCatalog.indianStates.take(8).forEach { st ->
                    FilterChip(
                        selected = selectedState == st,
                        onClick = { selectedState = st },
                        label = { Text(st) }
                    )
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it.take(500) },
                label = { Text("Additional Notes (Optional)") },
                placeholder = { Text("e.g., 2 directors, preferred launch timeline...") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            if (formError != null) {
                Text(
                    text = formError ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = {
                    val cleanBiz = businessName.trim()
                    val cleanApp = applicantName.trim()
                    val cleanPhone = phone.trim()
                    when {
                        cleanBiz.isEmpty() -> formError = "Please enter your business or brand name."
                        cleanApp.isEmpty() -> formError = "Please enter the applicant's full name."
                        cleanPhone.count { it.isDigit() } < 6 -> formError = "Enter a valid phone number."
                        else -> {
                            formError = null
                            val combinedNotes = buildString {
                                if (notes.trim().isNotEmpty()) append(notes.trim())
                                if (attachedDocs.isNotEmpty()) {
                                    if (isNotEmpty()) append(" | ")
                                    append("Uploaded Docs: ${attachedDocs.joinToString(", ")}")
                                }
                            }.ifEmpty { null }
                            onSubmit(activePlan, cleanBiz, cleanApp, cleanPhone, selectedState, combinedNotes)
                        }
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
                    .testTag("submit_service_application_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = VakilOnGold,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Submitting Application...", fontWeight = FontWeight.Bold)
                } else {
                    Text(
                        text = "Proceed to Pay • ${formatInr(activePlan.priceInr)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}
