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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CaCsServiceItem
import com.example.data.LegalServiceItem
import com.example.data.ServiceCategory
import com.example.data.ServicePlan
import com.example.data.UserProfile
import com.example.data.VakilsearchCatalog
import com.example.ui.components.categoryIcon
import com.example.ui.components.formatInr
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
    selectedCategory: ServiceCategory?,
    showCaCsMode: Boolean,
    defaultUserName: String,
    defaultPhone: String,
    isBusy: Boolean,
    onToggleCaCsMode: (Boolean) -> Unit,
    onSelectCategory: (ServiceCategory?) -> Unit,
    onSelectService: (LegalServiceItem) -> Unit,
    onBookCaCsService: (
        item: CaCsServiceItem,
        clientName: String,
        phone: String,
        city: String,
        onDone: () -> Unit
    ) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCaCsCat by remember { mutableStateOf("All") }
    var selectedCaCsItem by remember { mutableStateOf<CaCsServiceItem?>(null) }

    val filteredServices = remember(services, selectedCategory, searchQuery) {
        services.filter { item ->
            val catMatch = selectedCategory == null || item.category == selectedCategory
            val q = searchQuery.trim().lowercase()
            val textMatch = q.isEmpty() ||
                item.title.lowercase().contains(q) ||
                item.subtitle.lowercase().contains(q) ||
                item.category.label.lowercase().contains(q)
            catMatch && textMatch
        }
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
            .testTag("services_screen")
    ) {
        // Header + Mode Switcher + Search
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column {
                Text(
                    text = "VakeelDesk Services",
                    style = MaterialTheme.typography.headlineLarge
                )
                Text(
                    text = if (showCaCsMode) {
                        "${caCsCatalog.size} CA & CS filings with transparent Govt + Service fee"
                    } else {
                        "${services.size} flagship legal, court & compliance services"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Segmented Switcher: Featured Services vs CA/CS 239 Catalog
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    false to "Featured (${services.size})",
                    true to "CA / CS Catalog (${caCsCatalog.size})"
                ).forEach { (isCaCs, label) ->
                    val selected = showCaCsMode == isCaCs
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) VakilNavy else Color.Transparent)
                            .clickable { onToggleCaCsMode(isCaCs) }
                            .padding(vertical = 10.dp)
                            .testTag(if (isCaCs) "tab_cacs_catalog" else "tab_featured_services"),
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

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it.take(60) },
                placeholder = {
                    Text(
                        if (showCaCsMode) "Search GST, ITR, Pvt Ltd, FSSAI, ISO, Uttar Pradesh..."
                        else "Search Court Marriage, Rent, Challan, GST..."
                    )
                },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("services_search_input")
            )
        }

        if (showCaCsMode) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                items(caCsCategories) { cat ->
                    FilterChip(
                        selected = selectedCaCsCat == cat,
                        onClick = { selectedCaCsCat = cat },
                        label = { Text(cat) },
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
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        Text(
                            text = "Showing ${filteredCaCs.size} CA & CS compliance items",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    items(filteredCaCs, key = { "${it.sr}_${it.name}" }) { item ->
                        CaCsServiceCard(
                            item = item,
                            onBookClick = { selectedCaCsItem = item }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(20.dp)) }
                }
            }
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { onSelectCategory(null) },
                        label = { Text("All (${services.size})") },
                        modifier = Modifier.testTag("filter_cat_all")
                    )
                }
                items(ServiceCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { onSelectCategory(if (selectedCategory == cat) null else cat) },
                        label = { Text(cat.shortLabel) },
                        modifier = Modifier.testTag("filter_cat_${cat.key.lowercase()}")
                    )
                }
            }

            if (filteredServices.isEmpty()) {
                EmptyServicesState("Try clearing your search or choosing another category.")
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredServices, key = { it.id }) { service ->
                        ServiceCatalogCard(
                            service = service,
                            onClick = { onSelectService(service) }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(20.dp)) }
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
            onSubmit = { clientName, phone, city ->
                onBookCaCsService(item, clientName, phone, city) {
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
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "No matching services found",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CaCsServiceCard(
    item: CaCsServiceItem,
    onBookClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onBookClick() }
            .testTag("cacs_card_${item.sr}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(VakilNavy.copy(alpha = 0.09f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccountBalance,
                        contentDescription = null,
                        tint = VakilNavy,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "#${item.sr}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = item.category,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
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
                Column {
                    Text(
                        text = "Govt: ${formatInr(item.govtFeeInr)} • Service: ${formatInr(item.serviceFeeInr)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Total ${formatInr(item.totalFeeInr)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = VakilNavy
                ) {
                    Text(
                        text = "Book Now",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = VakilGold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CaCsBookingSheet(
    item: CaCsServiceItem,
    defaultName: String,
    defaultPhone: String,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (clientName: String, phone: String, city: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var clientName by remember { mutableStateOf(defaultName) }
    var phone by remember { mutableStateOf(defaultPhone) }
    var city by remember { mutableStateOf("Delhi NCR") }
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
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = item.category.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close CA/CS booking")
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = VakilNavy,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Govt Fee: ${formatInr(item.govtFeeInr)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Text(
                            text = "Professional Fee: ${formatInr(item.serviceFeeInr)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("TOTAL", style = MaterialTheme.typography.labelSmall, color = VakilGold)
                        Text(
                            text = formatInr(item.totalFeeInr),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = VakilGold
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Description, contentDescription = null, tint = VakilNavy, modifier = Modifier.size(16.dp))
                        Text("Key Documents Needed", style = MaterialTheme.typography.titleSmall)
                    }
                    Text(
                        text = item.docsHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            OutlinedTextField(
                value = clientName,
                onValueChange = { clientName = it.take(80) },
                label = { Text("Applicant / Business Name *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("cacs_name_input")
            )
            OutlinedTextField(
                value = phone,
                onValueChange = { raw -> phone = raw.filter { it.isDigit() || it == '+' || it == ' ' }.take(20) },
                label = { Text("Mobile / WhatsApp Number *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("cacs_phone_input")
            )
            OutlinedTextField(
                value = city,
                onValueChange = { city = it.take(50) },
                label = { Text("City / State") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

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
                            onSubmit(clientName.trim(), phone.trim(), city.trim())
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
                    Text("Confirm Filing • ${formatInr(item.totalFeeInr)}", fontWeight = FontWeight.Bold)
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
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("service_card_${service.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = categoryIcon(service.category),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = service.category.shortLabel.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = Color(0xFFD97706),
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = " ${service.rating}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(
                        text = service.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = service.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = formatInr(service.startingPriceInr),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = VakilEmerald.copy(alpha = 0.12f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = VakilEmerald,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = service.turnaroundLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VakilEmerald
                                )
                            }
                        }
                    }
                    Text(
                        text = service.govtFeeNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = VakilNavy
                ) {
                    Text(
                        text = "View Plans",
                        style = MaterialTheme.typography.labelLarge,
                        color = VakilGold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                    )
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
    var formError by remember { mutableStateOf<String?>(null) }

    val activePlan = service.plans.getOrElse(selectedPlanIdx) { service.plans.first() }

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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = service.category.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = service.title,
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "${service.turnaroundLabel} • ${service.govtFeeNote}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close service details")
                }
            }

            Text(text = "Choose Your Package", style = MaterialTheme.typography.titleMedium)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                service.plans.forEachIndexed { idx, plan ->
                    val selected = idx == selectedPlanIdx
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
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
                                        fontWeight = FontWeight.Bold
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
                                    color = MaterialTheme.colorScheme.primary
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
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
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
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Documents Checklist",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                    service.requiredDocs.forEach { doc ->
                        Text(
                            text = "• $doc",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            HorizontalDivider()

            Text(text = "Applicant & Filing Details", style = MaterialTheme.typography.titleMedium)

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
                            onSubmit(activePlan, cleanBiz, cleanApp, cleanPhone, selectedState, notes.trim().ifEmpty { null })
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
                        text = "Submit Request • ${formatInr(activePlan.priceInr)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
