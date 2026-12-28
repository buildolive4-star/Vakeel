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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalPolice
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DynamicResourceEntity
import com.example.data.FirStatePortal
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
import com.example.ui.theme.VakilGold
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

private data class DirectoryTileData(
    val id: String,
    val title: String,
    val badge: String,
    val icon: ImageVector,
    val iconTint: Color,
    val highlighted: Boolean = false,
    val testTag: String,
    val onClick: () -> Unit
)

@Composable
private fun DirectoryCompactTile(
    item: DirectoryTileData,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (item.highlighted) Color(0xFFFFFBEB) else Color.White,
        border = BorderStroke(
            width = if (item.highlighted) 1.3.dp else 1.dp,
            color = if (item.highlighted) LuxuryGold else LuxuryBorderSubtle
        ),
        shadowElevation = 2.dp,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = item.onClick)
            .testTag(item.testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (item.highlighted) LuxuryGold.copy(alpha = 0.22f)
                        else item.iconTint.copy(alpha = 0.10f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.title,
                    tint = if (item.highlighted) Color(0xFFB45309) else item.iconTint,
                    modifier = Modifier.size(19.dp)
                )
            }
            Text(
                text = item.title,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, lineHeight = 13.sp),
                fontWeight = FontWeight.Bold,
                color = LuxuryNavyObsidian,
                textAlign = TextAlign.Center,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = if (item.highlighted) VakilGold else item.iconTint.copy(alpha = 0.10f)
            ) {
                Text(
                    text = item.badge,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                    fontWeight = FontWeight.Bold,
                    color = if (item.highlighted) VakilOnGold else item.iconTint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfficialFirDirectorySheet(
    customFirPortals: List<DynamicResourceEntity> = emptyList(),
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf("") }
    var filterMode by remember { mutableStateOf(FirFilterMode.ALL) }
    var selectedPortalOptions by remember { mutableStateOf<FirStatePortal?>(null) }

    val filteredCustom = remember(customFirPortals, searchQuery) {
        val q = searchQuery.trim().lowercase()
        customFirPortals.filter { dyn ->
            q.isEmpty() || dyn.title.lowercase().contains(q) || dyn.subtitle.lowercase().contains(q)
        }
    }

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

    val customTiles = remember(filteredCustom) {
        filteredCustom.map { dyn ->
            DirectoryTileData(
                id = dyn.id,
                title = dyn.title,
                badge = dyn.badge.ifBlank { "Admin" },
                icon = Icons.Rounded.LocalPolice,
                iconTint = LuxuryRoyalBlue,
                highlighted = dyn.highlighted,
                testTag = "fir_custom_${dyn.id}",
                onClick = {
                    val url = dyn.targetUrl.trim().ifBlank { PublicDirectoriesData.MASTER_DIGITAL_POLICE_URL }
                    openExternalUrl(context, url)
                }
            )
        }
    }

    val directTiles = remember(filteredDirect) {
        filteredDirect.mapIndexed { idx, link ->
            DirectoryTileData(
                id = "direct_$idx",
                title = "${link.stateUt}: ${link.label}",
                badge = "Direct FIR",
                icon = Icons.Rounded.VerifiedUser,
                iconTint = LuxuryRoyalBlue,
                highlighted = true,
                testTag = "fir_direct_$idx",
                onClick = { openExternalUrl(context, link.url) }
            )
        }
    }

    val stateTiles = remember(filteredStates) {
        filteredStates.map { portal ->
            val hasSecond = portal.directFirUrl != null || portal.secondaryUrl != null
            DirectoryTileData(
                id = "state_${portal.stateUt}",
                title = portal.stateUt,
                badge = if (hasSecond) "${portal.type} • 2 Links" else portal.type,
                icon = Icons.Rounded.LocalPolice,
                iconTint = if (portal.type == "State") LuxuryNavyPrimary else Color(0xFF9A3412),
                highlighted = portal.directFirUrl != null,
                testTag = "fir_state_${portal.stateUt.lowercase().replace(Regex("[^a-z0-9]"), "_")}",
                onClick = {
                    if (hasSecond || !portal.note.isNullOrBlank()) {
                        selectedPortalOptions = portal
                    } else {
                        openExternalUrl(context, portal.portalUrl)
                    }
                }
            )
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
                            text = "FIR Search & Download",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = FrauncesFontFamily,
                                fontSize = 16.5.sp
                            ),
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "All 36 States & UTs • MHA Digital Police",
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
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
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
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Open MHA Digital Police Directory",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                if (customTiles.isNotEmpty()) {
                    item {
                        Text(
                            text = "Added by Admin (${customTiles.size})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryNavyPrimary
                        )
                    }
                    items(customTiles.chunked(3), key = { row -> "c_${row.first().id}" }) { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { tile ->
                                DirectoryCompactTile(item = tile, modifier = Modifier.weight(1f))
                            }
                            repeat(3 - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                if (directTiles.isNotEmpty() && (filterMode == FirFilterMode.DIRECT || searchQuery.isNotBlank())) {
                    item {
                        Text(
                            text = "Direct FIR Entry Portals (${directTiles.size})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryNavyPrimary,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    items(directTiles.chunked(3), key = { row -> "d_${row.first().id}" }) { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { tile ->
                                DirectoryCompactTile(item = tile, modifier = Modifier.weight(1f))
                            }
                            repeat(3 - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                if (stateTiles.isNotEmpty()) {
                    item {
                        Text(
                            text = "State & UT Police Portals (${stateTiles.size})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryNavyPrimary,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    items(stateTiles.chunked(3), key = { row -> "s_${row.first().id}" }) { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { tile ->
                                DirectoryCompactTile(item = tile, modifier = Modifier.weight(1f))
                            }
                            repeat(3 - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                if (stateTiles.isEmpty() && directTiles.isEmpty() && customTiles.isEmpty()) {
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
                                Icon(Icons.Rounded.Search, contentDescription = null, tint = LuxuryRoyalBlue, modifier = Modifier.size(30.dp))
                                Text("No matching state or FIR portal found", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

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

    selectedPortalOptions?.let { portal ->
        AlertDialog(
            onDismissRequest = { selectedPortalOptions = null },
            containerColor = Color.White,
            title = {
                Text("${portal.stateUt} (${portal.type})", fontWeight = FontWeight.ExtraBold, color = LuxuryNavyPrimary)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = portal.portalUrl.removePrefix("https://").trimEnd('/'),
                        style = MaterialTheme.typography.labelMedium,
                        color = LuxuryRoyalBlue,
                        fontWeight = FontWeight.Bold
                    )
                    if (!portal.note.isNullOrBlank()) {
                        Text(portal.note, style = MaterialTheme.typography.bodySmall, color = LuxuryNavySecondary)
                    }
                    Button(
                        onClick = {
                            selectedPortalOptions = null
                            openExternalUrl(context, portal.portalUrl)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = LuxuryNavyPrimary, contentColor = LuxuryGoldChampagne),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Open Official Portal", fontWeight = FontWeight.Bold)
                    }
                    if (portal.directFirUrl != null) {
                        OutlinedButton(
                            onClick = {
                                val u = portal.directFirUrl
                                selectedPortalOptions = null
                                openExternalUrl(context, u)
                            },
                            border = BorderStroke(1.dp, LuxuryRoyalBlue),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text(portal.directFirLabel ?: "Direct FIR Link", fontWeight = FontWeight.Bold, color = LuxuryRoyalBlue)
                        }
                    } else if (portal.secondaryUrl != null) {
                        OutlinedButton(
                            onClick = {
                                val u = portal.secondaryUrl
                                selectedPortalOptions = null
                                openExternalUrl(context, u)
                            },
                            border = BorderStroke(1.dp, LuxuryRoyalBlue),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text(portal.secondaryLabel ?: "Secondary Portal", fontWeight = FontWeight.Bold, color = LuxuryRoyalBlue)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedPortalOptions = null }) { Text("Close") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NationalLegalServicesSheet(
    customLegalServices: List<DynamicResourceEntity> = emptyList(),
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    val filteredCustom = remember(customLegalServices, searchQuery, selectedCategory) {
        if (selectedCategory != "All") emptyList()
        else {
            val q = searchQuery.trim().lowercase()
            customLegalServices.filter { dyn ->
                q.isEmpty() || dyn.title.lowercase().contains(q) || dyn.subtitle.lowercase().contains(q)
            }
        }
    }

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

    val gridTiles = remember(filteredCustom, filteredServices) {
        val adminTiles = filteredCustom.map { dyn ->
            DirectoryTileData(
                id = "nls_custom_${dyn.id}",
                title = dyn.title,
                badge = dyn.badge.ifBlank { "Admin" },
                icon = Icons.Rounded.Public,
                iconTint = LuxuryRoyalBlue,
                highlighted = dyn.highlighted,
                testTag = "nls_custom_${dyn.id}",
                onClick = {
                    val u = dyn.targetUrl.trim().ifBlank { "https://nalsa.gov.in" }
                    openExternalUrl(context, u)
                }
            )
        }
        val builtInTiles = filteredServices.mapIndexed { idx, item ->
            val (icon, tint) = when (item.category) {
                "Free Legal Aid" -> Icons.Rounded.SupportAgent to LuxurySuccess
                "Court Services" -> Icons.Rounded.Gavel to LuxuryNavyPrimary
                "Police & FIR" -> Icons.Rounded.LocalPolice to LuxuryRoyalBlue
                "Cyber & Emergency" -> Icons.Rounded.Security to VakilCrimson
                "Rights & Consumer" -> Icons.Rounded.VerifiedUser to Color(0xFF7C3AED)
                else -> Icons.Rounded.AccountBalance to Color(0xFFB45309)
            }
            DirectoryTileData(
                id = "nls_$idx",
                title = item.title,
                badge = if (item.isPhoneLink) "Helpline" else item.feeNote.take(14),
                icon = icon,
                iconTint = tint,
                highlighted = idx < 3 && selectedCategory == "All",
                testTag = "nls_tile_$idx",
                onClick = { openExternalUrl(context, item.url) }
            )
        }
        adminTiles + builtInTiles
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
                                contentDescription = "National Legal Services",
                                tint = LuxuryGold,
                                modifier = Modifier.size(23.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "National Legal Services",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = FrauncesFontFamily,
                                fontSize = 16.5.sp
                            ),
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${PublicDirectoriesData.nationalLegalServices.size + customLegalServices.size} Official Govt, Legal Aid & Citizen Portals",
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

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                QuickHelplineDialChip("112 Emergency", VakilCrimson) { openExternalUrl(context, "tel:112") }
                QuickHelplineDialChip("1930 Cyber Fraud", LuxuryRoyalBlue) { openExternalUrl(context, "tel:1930") }
                QuickHelplineDialChip("15100 NALSA Aid", LuxurySuccess) { openExternalUrl(context, "tel:15100") }
                QuickHelplineDialChip("14454 Tele-Law", LuxuryNavyPrimary) { openExternalUrl(context, "tel:14454") }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search Tele-Law, eCourts, NALSA, RTI, Cyber...", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = LuxuryRoyalBlue) },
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
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                if (gridTiles.isEmpty()) {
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
                                Icon(Icons.Rounded.Search, contentDescription = null, tint = LuxuryRoyalBlue, modifier = Modifier.size(30.dp))
                                Text("No matching government service found", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    items(gridTiles.chunked(3), key = { row -> row.first().id }) { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { tile ->
                                DirectoryCompactTile(item = tile, modifier = Modifier.weight(1f))
                            }
                            repeat(3 - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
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
