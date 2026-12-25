package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalPolice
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
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FirDirectLink
import com.example.data.FirStatePortal
import com.example.data.NationalLegalServiceLink
import com.example.data.PublicDirectoriesData
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.LuxuryBackground
import com.example.ui.theme.LuxuryBorderSubtle
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryGoldChampagne
import com.example.ui.theme.LuxuryNavyObsidian
import com.example.ui.theme.LuxuryNavyPrimary
import com.example.ui.theme.LuxuryNavyRoyal
import com.example.ui.theme.LuxuryNavySecondary
import com.example.ui.theme.LuxuryRoyalBlue
import com.example.ui.theme.LuxurySuccess
import com.example.ui.theme.VakilCrimson
import com.example.ui.theme.VakilOnGold

private fun openExternalUrl(context: Context, url: String) {
    runCatching {
        val action = if (url.startsWith("tel:")) Intent.ACTION_DIAL else Intent.ACTION_VIEW
        context.startActivity(Intent(action, Uri.parse(url)))
    }
}

private enum class FirFilterMode(val label: String) {
    ALL("All (36)"),
    DIRECT("Direct Links (8)"),
    STATES("States (28)"),
    UTS("UTs (8)")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfficialFirDirectorySheet(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf("") }
    var filterMode by remember { mutableStateOf(FirFilterMode.ALL) }

    val filteredStates = remember(searchQuery, filterMode) {
        val q = searchQuery.trim().lowercase()
        PublicDirectoriesData.allStateUtFirPortals.filter { portal ->
            val matchesFilter = when (filterMode) {
                FirFilterMode.ALL -> true
                FirFilterMode.DIRECT -> false
                FirFilterMode.STATES -> portal.type == "State"
                FirFilterMode.UTS -> portal.type == "UT"
            }
            val matchesQuery = q.isEmpty() ||
                portal.stateUt.lowercase().contains(q) ||
                portal.portalUrl.lowercase().contains(q) ||
                (portal.note?.lowercase()?.contains(q) == true)
            matchesFilter && matchesQuery
        }
    }

    val filteredDirect = remember(searchQuery, filterMode) {
        val q = searchQuery.trim().lowercase()
        if (filterMode == FirFilterMode.STATES || filterMode == FirFilterMode.UTS) {
            emptyList()
        } else {
            PublicDirectoriesData.firDirectLinks.filter { link ->
                q.isEmpty() ||
                    link.stateUt.lowercase().contains(q) ||
                    link.label.lowercase().contains(q) ||
                    link.url.lowercase().contains(q)
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = LuxuryBackground,
        dragHandle = null,
        modifier = Modifier.fillMaxHeight(0.93f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Luxury Navy & Gold Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(LuxuryNavyObsidian, LuxuryNavyPrimary, LuxuryNavyRoyal)
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = LuxuryGold.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.55f)),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.LocalPolice,
                                contentDescription = "FIR Directory",
                                tint = LuxuryGold,
                                modifier = Modifier.size(23.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Official FIR Search & Download Directory",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = FrauncesFontFamily,
                                fontSize = 16.sp
                            ),
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "All 36 States & UTs • MHA / NCRB Digital Police",
                            style = MaterialTheme.typography.labelSmall,
                            color = LuxuryGoldChampagne,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_fir_directory_sheet")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = Color.White
                        )
                    }
                }
            }

            // Search Input
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search state, UT, e.g. Delhi, UP, Bihar...", fontSize = 13.sp) },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = LuxuryRoyalBlue)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = LuxuryNavyPrimary,
                    unfocusedBorderColor = LuxuryBorderSubtle,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .testTag("fir_directory_search_input")
            )

            // Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FirFilterMode.entries.forEach { mode ->
                    val selected = filterMode == mode
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) LuxuryNavyPrimary else Color.White,
                        border = BorderStroke(
                            1.dp,
                            if (selected) LuxuryGold else LuxuryBorderSubtle
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { filterMode = mode }
                            .testTag("fir_filter_${mode.name.lowercase()}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 12.dp)
                        ) {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) LuxuryGoldChampagne else LuxuryNavySecondary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp),
                modifier = Modifier.weight(1f)
            ) {
                // Legal Notice + Master Portal Card
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFFFFBF0),
                        border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = LuxuryNavyPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "BNSS Sec. 173(2) & Zero FIR Notice",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = LuxuryNavyObsidian
                                )
                            }
                            Text(
                                text = PublicDirectoriesData.FIR_LEGAL_NOTICE,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                                color = LuxuryNavySecondary,
                                lineHeight = 16.sp
                            )
                            Button(
                                onClick = {
                                    openExternalUrl(context, PublicDirectoriesData.MASTER_DIGITAL_POLICE_URL)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = LuxuryNavyPrimary,
                                    contentColor = LuxuryGoldChampagne
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("fir_open_master_digital_police")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "  Open MHA Digital Police Directory",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Direct FIR Links Section
                if (filteredDirect.isNotEmpty() && (filterMode == FirFilterMode.DIRECT || searchQuery.isNotBlank())) {
                    item {
                        Text(
                            text = "Direct FIR Search & Entry Routes (${filteredDirect.size})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryNavyPrimary,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    items(filteredDirect, key = { "direct_${it.label}_${it.url}" }) { link ->
                        FirDirectLinkCard(link = link, onOpen = { openExternalUrl(context, link.url) })
                    }
                }

                // All 36 States / UTs Section
                if (filteredStates.isNotEmpty()) {
                    item {
                        Text(
                            text = "Official State / UT Citizen Portals (${filteredStates.size})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryNavyPrimary,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    items(filteredStates, key = { "state_${it.stateUt}" }) { portal ->
                        FirStatePortalCard(
                            portal = portal,
                            onOpenUrl = { url -> openExternalUrl(context, url) }
                        )
                    }
                }

                // Empty State
                if (filteredStates.isEmpty() && filteredDirect.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, LuxuryBorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = LuxuryRoyalBlue,
                                    modifier = Modifier.size(30.dp)
                                )
                                Text(
                                    text = "No matching state or FIR portal found",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = LuxuryNavyObsidian
                                )
                                Text(
                                    text = "Try searching Delhi, Uttar Pradesh, Bihar, or switch to All (36).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LuxuryNavySecondary
                                )
                            }
                        }
                    }
                }

                // Compliance Footer
                item {
                    Text(
                        text = "Opens official external government portals. Login/OTP/CAPTCHA may be required by respective police departments.",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        color = LuxuryNavySecondary.copy(alpha = 0.8f),
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FirDirectLinkCard(
    link: FirDirectLink,
    onOpen: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFFF2F7FF),
        border = BorderStroke(1.dp, LuxuryRoyalBlue.copy(alpha = 0.42f)),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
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
                Surface(
                    shape = RoundedCornerShape(50),
                    color = LuxuryRoyalBlue.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = link.stateUt,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = LuxuryRoyalBlue,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = link.confirmation,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    fontWeight = FontWeight.SemiBold,
                    color = LuxurySuccess
                )
            }
            Text(
                text = link.label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = LuxuryNavyObsidian
            )
            Text(
                text = link.note,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                color = LuxuryNavySecondary
            )
            Button(
                onClick = onOpen,
                colors = ButtonDefaults.buttonColors(
                    containerColor = LuxuryGold,
                    contentColor = VakilOnGold
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = "Open Official Portal",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.5.sp
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = null,
                    modifier = Modifier
                        .padding(start = 6.dp)
                        .size(15.dp)
                )
            }
        }
    }
}

@Composable
private fun FirStatePortalCard(
    portal: FirStatePortal,
    onOpenUrl: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, LuxuryBorderSubtle),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = portal.stateUt,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = LuxuryNavyObsidian
                    )
                    Text(
                        text = portal.portalUrl.removePrefix("https://").trimEnd('/'),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        color = LuxuryRoyalBlue,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (portal.type == "State") LuxuryNavyPrimary.copy(alpha = 0.08f) else Color(0xFFFFF7ED),
                    border = BorderStroke(
                        0.8.dp,
                        if (portal.type == "State") LuxuryNavyPrimary.copy(alpha = 0.25f) else LuxuryGold.copy(alpha = 0.65f)
                    )
                ) {
                    Text(
                        text = portal.type,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        fontWeight = FontWeight.Bold,
                        color = if (portal.type == "State") LuxuryNavyPrimary else Color(0xFF9A3412),
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
            }
            if (!portal.note.isNullOrBlank()) {
                Text(
                    text = portal.note,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = LuxuryNavySecondary
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onOpenUrl(portal.portalUrl) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LuxuryNavyPrimary,
                        contentColor = LuxuryGoldChampagne
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text(
                        text = "Open Official Portal",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier
                            .padding(start = 5.dp)
                            .size(14.dp)
                    )
                }
                if (portal.directFirUrl != null) {
                    OutlinedButton(
                        onClick = { onOpenUrl(portal.directFirUrl) },
                        border = BorderStroke(1.dp, LuxuryRoyalBlue),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(0.85f)
                            .height(48.dp)
                    ) {
                        Text(
                            text = portal.directFirLabel ?: "FIR Route",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = LuxuryRoyalBlue,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else if (portal.secondaryUrl != null) {
                    OutlinedButton(
                        onClick = { onOpenUrl(portal.secondaryUrl) },
                        border = BorderStroke(1.dp, LuxuryRoyalBlue),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(0.85f)
                            .height(48.dp)
                    ) {
                        Text(
                            text = portal.secondaryLabel ?: "Portal 2",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = LuxuryRoyalBlue,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NationalLegalServicesSheet(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    val filteredServices = remember(searchQuery, selectedCategory) {
        val q = searchQuery.trim().lowercase()
        PublicDirectoriesData.nationalLegalServices.filter { item ->
            val matchesCat = selectedCategory == "All" || item.category == selectedCategory
            val matchesQuery = q.isEmpty() ||
                item.title.lowercase().contains(q) ||
                item.authority.lowercase().contains(q) ||
                item.category.lowercase().contains(q) ||
                item.description.lowercase().contains(q)
            matchesCat && matchesQuery
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = LuxuryBackground,
        dragHandle = null,
        modifier = Modifier.fillMaxHeight(0.93f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Luxury Navy & Gold Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(LuxuryNavyObsidian, LuxuryNavyPrimary, Color(0xFF064E3B))
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = LuxuryGold.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.55f)),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.AccountBalance,
                                contentDescription = "National Legal Services Directory",
                                tint = LuxuryGold,
                                modifier = Modifier.size(23.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "National Legal Services Directory",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = FrauncesFontFamily,
                                fontSize = 16.sp
                            ),
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${PublicDirectoriesData.nationalLegalServices.size} Official Govt, Court, Legal Aid & Citizen Portals",
                            style = MaterialTheme.typography.labelSmall,
                            color = LuxuryGoldChampagne,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_national_legal_services_sheet")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = Color.White
                        )
                    }
                }
            }

            // Quick Dial Helplines Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                QuickHelplineDialChip("112 Emergency", VakilCrimson) {
                    openExternalUrl(context, "tel:112")
                }
                QuickHelplineDialChip("1930 Cyber Fraud", LuxuryRoyalBlue) {
                    openExternalUrl(context, "tel:1930")
                }
                QuickHelplineDialChip("15100 NALSA Aid", LuxurySuccess) {
                    openExternalUrl(context, "tel:15100")
                }
                QuickHelplineDialChip("14454 Tele-Law", LuxuryNavyPrimary) {
                    openExternalUrl(context, "tel:14454")
                }
            }

            // Search Input
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search Tele-Law, eCourts, NALSA, RTI, Cyber...", fontSize = 13.sp) },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = LuxuryRoyalBlue)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = LuxuryNavyPrimary,
                    unfocusedBorderColor = LuxuryBorderSubtle,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .testTag("national_legal_services_search_input")
            )

            // Category Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                PublicDirectoriesData.nationalLegalServiceCategories.forEach { cat ->
                    val selected = selectedCategory == cat
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) LuxuryNavyPrimary else Color.White,
                        border = BorderStroke(1.dp, if (selected) LuxuryGold else LuxuryBorderSubtle),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { selectedCategory = cat }
                            .testTag("nls_cat_${cat.lowercase().replace(" ", "_").replace("&", "and")}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 12.dp)
                        ) {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) LuxuryGoldChampagne else LuxuryNavySecondary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filteredServices, key = { "${it.category}_${it.title}_${it.url}" }) { item ->
                    NationalLegalServiceCard(
                        item = item,
                        onOpen = { openExternalUrl(context, item.url) }
                    )
                }

                if (filteredServices.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, LuxuryBorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = LuxuryRoyalBlue,
                                    modifier = Modifier.size(30.dp)
                                )
                                Text(
                                    text = "No matching government service found",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = LuxuryNavyObsidian
                                )
                                Text(
                                    text = "Try Tele-Law, eCourts, NALSA, RTI, or switch category to All.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LuxuryNavySecondary
                                )
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Official external government links compiled for citizen convenience. VakeelDesk is not affiliated with government agencies; service eligibility & portal terms apply.",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        color = LuxuryNavySecondary.copy(alpha = 0.8f),
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickHelplineDialChip(
    label: String,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = accent.copy(alpha = 0.1f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Call,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = accent,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun NationalLegalServiceCard(
    item: NationalLegalServiceLink,
    onOpen: () -> Unit
) {
    val accent = when (item.category) {
        "Free Legal Aid" -> LuxurySuccess
        "Court Services" -> LuxuryNavyPrimary
        "Police & FIR" -> LuxuryRoyalBlue
        "Cyber & Emergency" -> VakilCrimson
        "Rights & Consumer" -> Color(0xFF7C3AED)
        "Citizen Services" -> Color(0xFFB45309)
        else -> LuxuryNavySecondary
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.24f)),
        shadowElevation = 1.5.dp,
        modifier = Modifier.fillMaxWidth()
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
                Surface(
                    shape = RoundedCornerShape(50),
                    color = accent.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = item.category,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        fontWeight = FontWeight.ExtraBold,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = item.feeNote,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    fontWeight = FontWeight.SemiBold,
                    color = LuxuryNavySecondary,
                    maxLines = 1
                )
            }
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = LuxuryNavyObsidian
            )
            Text(
                text = item.authority,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                fontWeight = FontWeight.Bold,
                color = LuxuryRoyalBlue
            )
            Text(
                text = item.description,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                color = LuxuryNavySecondary,
                lineHeight = 16.sp
            )
            if (item.note.isNotBlank()) {
                Text(
                    text = "Note: ${item.note}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    color = Color(0xFF9A3412)
                )
            }
            Button(
                onClick = onOpen,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (item.isPhoneLink) LuxurySuccess else LuxuryNavyPrimary,
                    contentColor = if (item.isPhoneLink) Color.White else LuxuryGoldChampagne
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(
                    imageVector = if (item.isPhoneLink) Icons.Rounded.Call else Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = if (item.isPhoneLink) "  Call Helpline Now" else "  Open Official Portal",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }
    }
}
