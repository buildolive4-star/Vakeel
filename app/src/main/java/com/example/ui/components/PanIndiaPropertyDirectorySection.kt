package com.example.ui.components

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PanIndiaPropertyDirectoryData
import com.example.data.PanIndiaPropertyPortal
import com.example.data.PropertyPortalCategory
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.LuxuryBorderSubtle
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryGoldChampagne
import com.example.ui.theme.LuxuryGoldLight
import com.example.ui.theme.LuxuryNavyObsidian
import com.example.ui.theme.LuxuryNavyPrimary
import com.example.ui.theme.LuxuryNavySecondary
import com.example.ui.theme.LuxuryRoyalBlue
import com.example.ui.theme.VakilAmber
import com.example.ui.theme.VakilEmerald
import com.example.ui.theme.VakilGold
import com.example.ui.theme.VakilOnGold

@Composable
fun PanIndiaPropertyDirectorySection(
    startingFeeInr: Long,
    onHireExpertClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var selectedCategory by remember { mutableStateOf(PropertyPortalCategory.STATE_LAND_RECORDS) }
    var searchQuery by remember { mutableStateOf("") }
    var showGuidance by remember { mutableStateOf(false) }

    val quickStates = remember {
        listOf(
            "Uttar Pradesh", "Delhi", "Maharashtra", "Haryana",
            "Gujarat", "Karnataka", "Tamil Nadu", "Rajasthan",
            "Bihar", "Madhya Pradesh", "Telangana", "West Bengal"
        )
    }

    val openPortalUrl: (String) -> Unit = { url ->
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }.onFailure {
            Toast.makeText(context, "Unable to open link", Toast.LENGTH_SHORT).show()
        }
    }

    val trimmedQuery = searchQuery.trim()
    val filteredPortals = remember(selectedCategory, trimmedQuery) {
        if (trimmedQuery.isNotEmpty()) {
            val q = trimmedQuery.lowercase()
            PanIndiaPropertyDirectoryData.allPortals.filter { p ->
                p.title.lowercase().contains(q) ||
                    p.subtitle.lowercase().contains(q) ||
                    p.subCategory.lowercase().contains(q) ||
                    p.coverage.lowercase().contains(q) ||
                    p.displayDomain.lowercase().contains(q) ||
                    p.category.title.lowercase().contains(q)
            }
        } else {
            PanIndiaPropertyDirectoryData.portalsByCategory(selectedCategory)
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Executive PAN-India Stats Banner
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.Transparent,
            border = BorderStroke(1.3.dp, LuxuryGold.copy(alpha = 0.85f)),
            shadowElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(LuxuryNavyObsidian, Color(0xFF0A2E73), LuxuryNavySecondary)
                        )
                    )
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(LuxuryGold.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Public,
                            contentDescription = null,
                            tint = LuxuryGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Official PAN-India Portal Directory",
                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = FrauncesFontFamily),
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "${PanIndiaPropertyDirectoryData.allPortals.size} Verified Govt Land, Registry, RERA & Court Portals",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = LuxuryGoldChampagne
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DirectoryStatPill("${PanIndiaPropertyDirectoryData.nationalPortals.size}", "National", Modifier.weight(1f))
                    DirectoryStatPill("${PanIndiaPropertyDirectoryData.stateLandRecordPortals.size}", "Land RoR", Modifier.weight(1f))
                    DirectoryStatPill("${PanIndiaPropertyDirectoryData.registrationPortals.size}", "Registry", Modifier.weight(1f))
                    DirectoryStatPill("${PanIndiaPropertyDirectoryData.reraPortals.size}", "RERA", Modifier.weight(1f))
                }
            }
        }

        // Instant Search across all 83 portals
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it.take(60) },
            placeholder = { Text("Search state, RERA, Bhulekh, CERSAI, eCourts...") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search portals",
                    tint = LuxuryRoyalBlue
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(
                            imageVector = Icons.Rounded.Clear,
                            contentDescription = "Clear search",
                            tint = LuxuryNavyPrimary
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("pan_india_portal_search")
        )

        // Quick State Jump Strip (1 tap shows Land + Registration + RERA for that state)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val isAll = trimmedQuery.isEmpty()
            Surface(
                shape = RoundedCornerShape(50),
                color = if (isAll) LuxuryNavyPrimary else Color(0xFFF1F5F9),
                border = BorderStroke(1.dp, if (isAll) LuxuryGold else LuxuryBorderSubtle),
                onClick = { searchQuery = "" },
                modifier = Modifier.height(48.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                ) {
                    Text(
                        text = "All States",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isAll) LuxuryGoldChampagne else LuxuryNavyPrimary
                    )
                }
            }
            quickStates.forEach { stateName ->
                val selected = trimmedQuery.equals(stateName, ignoreCase = true)
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (selected) LuxuryRoyalBlue else Color.White,
                    border = BorderStroke(1.dp, if (selected) LuxuryRoyalBlue else LuxuryBorderSubtle),
                    onClick = { searchQuery = if (selected) "" else stateName },
                    modifier = Modifier.height(48.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        Text(
                            text = stateName,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) Color.White else LuxuryNavyPrimary
                        )
                    }
                }
            }
        }

        // Uniform 2x2 Category Selector Grid (shown when not filtering globally)
        if (trimmedQuery.isEmpty()) {
            val categories = listOf(
                Triple(PropertyPortalCategory.STATE_LAND_RECORDS, Icons.Rounded.Landscape, VakilEmerald),
                Triple(PropertyPortalCategory.REGISTRATION, Icons.Rounded.Description, LuxuryRoyalBlue),
                Triple(PropertyPortalCategory.RERA, Icons.Rounded.Apartment, VakilAmber),
                Triple(PropertyPortalCategory.NATIONAL, Icons.Rounded.AccountBalance, LuxuryNavyPrimary)
            )
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                categories.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        rowItems.forEach { (cat, icon, accent) ->
                            val isSelected = selectedCategory == cat
                            val count = PanIndiaPropertyDirectoryData.portalsByCategory(cat).size
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) LuxuryNavyPrimary else Color(0xFFF4F7FC),
                                border = BorderStroke(
                                    width = if (isSelected) 1.4.dp else 1.dp,
                                    color = if (isSelected) LuxuryGold else LuxuryBorderSubtle
                                ),
                                shadowElevation = if (isSelected) 2.dp else 0.dp,
                                onClick = { selectedCategory = cat },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("portal_cat_${cat.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = if (isSelected) LuxuryGold else accent,
                                            modifier = Modifier.size(17.dp)
                                        )
                                        Text(
                                            text = cat.shortTitle,
                                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isSelected) Color.White else LuxuryNavyObsidian,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (isSelected) LuxuryGold else accent.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = "$count",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isSelected) VakilOnGold else accent,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Matching portals across India (${filteredPortals.size})",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = LuxuryNavyObsidian
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFE8F1FF),
                    onClick = { searchQuery = "" }
                ) {
                    Text(
                        text = "Reset",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = LuxuryRoyalBlue,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Section Heading
        if (trimmedQuery.isEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selectedCategory.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = LuxuryNavyObsidian
                )
                Text(
                    text = "${filteredPortals.size} Official Links",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = LuxuryRoyalBlue
                )
            }
        }

        // Portal List / Empty State
        if (filteredPortals.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFF8FAFC),
                border = BorderStroke(1.dp, LuxuryBorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = LuxuryRoyalBlue,
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = "No matching portal found",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = LuxuryNavyObsidian
                    )
                    Text(
                        text = "Try searching another state name (e.g., Uttar Pradesh, Maharashtra, Gujarat) or check the NGDRS directory.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                filteredPortals.forEach { portal ->
                    PanIndiaPortalCard(
                        portal = portal,
                        onOpen = { openPortalUrl(portal.url) },
                        onCopy = {
                            clipboard.setText(AnnotatedString(portal.url))
                            Toast.makeText(context, "Portal URL copied", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }

        // Expandable Legal Due Diligence Guidelines & Sources (from Read Me sheet)
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFFFFFBEB),
            border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.65f)),
            onClick = { showGuidance = !showGuidance },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("pan_india_guidance_toggle")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = Color(0xFFB45309),
                            modifier = Modifier.size(19.dp)
                        )
                        Column {
                            Text(
                                text = "Due Diligence Cautions & Official Sources",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = LuxuryNavyObsidian
                            )
                            Text(
                                text = "RoR limitation, Court/CERSAI caution & Govt sources",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = Color(0xFF92400E)
                            )
                        }
                    }
                    Icon(
                        imageVector = if (showGuidance) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (showGuidance) "Collapse guidance" else "Expand guidance",
                        tint = LuxuryNavyPrimary
                    )
                }

                AnimatedVisibility(visible = showGuidance) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        PanIndiaPropertyDirectoryData.guidanceItems.forEach { item ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                                onClick = { item.url?.let(openPortalUrl) },
                                enabled = item.url != null,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = LuxuryNavyObsidian
                                        )
                                        Text(
                                            text = item.detail,
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (item.url != null) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                            contentDescription = "Open source",
                                            tint = LuxuryRoyalBlue,
                                            modifier = Modifier
                                                .padding(start = 8.dp, top = 2.dp)
                                                .size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Highlighted Hire Advocate Due Diligence CTA
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.Transparent,
            border = BorderStroke(1.4.dp, LuxuryGold),
            shadowElevation = 3.dp,
            onClick = onHireExpertClick,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("pan_india_hire_expert_cta")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(LuxuryNavyObsidian, LuxuryNavyPrimary, LuxuryNavySecondary)
                        )
                    )
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(LuxuryGold.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = LuxuryGold,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Need Certified Title Search Report?",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = "Hire Advocate for 12/30-Yr EC, Litigation & Physical Check",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = LuxuryGoldLight
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = VakilGold
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = formatInr(startingFeeInr),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = VakilOnGold
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = VakilOnGold,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DirectoryStatPill(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color.White.copy(alpha = 0.1f),
        border = BorderStroke(0.8.dp, LuxuryGold.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = LuxuryGold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                color = Color.White.copy(alpha = 0.9f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PanIndiaPortalCard(
    portal: PanIndiaPropertyPortal,
    onOpen: () -> Unit,
    onCopy: () -> Unit
) {
    val (accentColor, bgColor, icon) = remember(portal.category) {
        when (portal.category) {
            PropertyPortalCategory.STATE_LAND_RECORDS -> Triple(VakilEmerald, Color(0xFFECFDF5), Icons.Rounded.Landscape)
            PropertyPortalCategory.REGISTRATION -> Triple(LuxuryRoyalBlue, Color(0xFFEEF5FF), Icons.Rounded.Description)
            PropertyPortalCategory.RERA -> Triple(Color(0xFFB45309), Color(0xFFFFFBEB), Icons.Rounded.Apartment)
            PropertyPortalCategory.NATIONAL -> Triple(LuxuryNavyPrimary, Color(0xFFF1F5F9), Icons.Rounded.AccountBalance)
        }
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFDCE6F4)),
        shadowElevation = 1.dp,
        onClick = onOpen,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pan_india_portal_${portal.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 11.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(bgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(21.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = accentColor.copy(alpha = 0.13f)
                    ) {
                        Text(
                            text = portal.category.badgeLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = accentColor,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                    Text(
                        text = portal.subCategory,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = portal.title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = LuxuryNavyObsidian,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = portal.subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = portal.displayDomain,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    fontWeight = FontWeight.Bold,
                    color = LuxuryRoyalBlue,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onCopy) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "Copy ${portal.title} URL",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(17.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .padding(end = 6.dp)
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = "Open ${portal.title}",
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
