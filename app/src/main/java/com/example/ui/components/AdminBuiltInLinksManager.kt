package com.example.ui.components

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppButtonControlConfig
import com.example.data.PanIndiaPropertyDirectoryData
import com.example.data.PublicDirectoriesData
import com.example.data.VakeelDeskAcademyData
import com.example.ui.theme.LuxuryBorderSubtle
import com.example.ui.theme.LuxuryNavyPrimary
import com.example.ui.theme.LuxuryNavySecondary
import com.example.ui.theme.LuxuryRoyalBlue
import com.example.ui.theme.VakilCrimson
import com.example.ui.theme.VakilEmerald
import com.example.ui.theme.VakilGold
import com.example.ui.theme.VakilOnGold

data class BuiltInEditableLink(
    val key: String,
    val category: String,
    val defaultTitle: String,
    val defaultUrl: String
)

private fun slugKey(raw: String): String =
    raw.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').take(40)

fun allBuiltInEditableLinks(): List<BuiltInEditableLink> = buildList {
    VakeelDeskAcademyData.defaultCourtPortals.forEach {
        add(BuiltInEditableLink("court_${it.id}", "Courts", it.shortTitle, it.url))
    }
    VakeelDeskAcademyData.highCourtPortals.forEach {
        add(BuiltInEditableLink("hc_${it.id}", "High Courts", it.title, it.url))
    }
    VakeelDeskAcademyData.tribunalPortals.forEach {
        add(BuiltInEditableLink("trib_${it.id}", "Tribunals", it.title, it.url))
    }
    VakeelDeskAcademyData.njdgPortals.forEach {
        add(BuiltInEditableLink("njdg_${it.id}", "NJDG", it.title, it.url))
    }
    VakeelDeskAcademyData.ecosystemLinks.forEach {
        add(BuiltInEditableLink("eco_${it.id}", "Ecosystem", it.title, it.url))
    }
    VakeelDeskAcademyData.freeCourses.forEach {
        add(BuiltInEditableLink("course_${it.id}", "Courses", it.title, it.directUrl.ifBlank { it.portalUrl }))
    }
    VakeelDeskAcademyData.aibeResources.forEachIndexed { idx, res ->
        add(BuiltInEditableLink("aibe_$idx", "AIBE", res.title, res.url))
    }
    VakeelDeskAcademyData.aorResources.forEachIndexed { idx, res ->
        add(BuiltInEditableLink("aor_$idx", "AOR", res.title, res.url))
    }
    VakeelDeskAcademyData.judiciaryResources.forEach { res ->
        add(BuiltInEditableLink("jud_${res.id}", "Judiciary", res.name, res.url))
    }
    PublicDirectoriesData.allStateUtFirPortals.forEach { fir ->
        add(BuiltInEditableLink("fir_${slugKey(fir.stateUt)}", "FIR", fir.stateUt, fir.directFirUrl ?: fir.portalUrl))
    }
    PublicDirectoriesData.nationalLegalServices.forEachIndexed { idx, svc ->
        add(BuiltInEditableLink("legalaid_$idx", "Legal Aid", svc.title, svc.url))
    }
    PanIndiaPropertyDirectoryData.allPortals.forEach { prop ->
        add(BuiltInEditableLink("prop_${prop.id}", "Property", prop.title, prop.url))
    }
}

@Composable
fun AdminBuiltInLinksManagerCard(
    labels: Map<String, String>,
    urlOverrides: Map<String, String>,
    hiddenKeys: Set<String>,
    onUpdateLink: (key: String, newLabel: String?, newUrl: String?) -> Unit,
    onToggleHidden: (key: String, hide: Boolean) -> Unit,
    onResetLink: (key: String) -> Unit
) {
    val allItems = remember { allBuiltInEditableLinks() }
    val categories = remember(allItems) { listOf("All") + allItems.map { it.category }.distinct() }
    var selectedCategory by remember { mutableStateOf("Courts") }
    var query by remember { mutableStateOf("") }
    var showManager by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<BuiltInEditableLink?>(null) }

    val modifiedCount = remember(labels, urlOverrides, hiddenKeys, allItems) {
        allItems.count { it.key in labels || it.key in urlOverrides || it.key in hiddenKeys }
    }

    val filtered = remember(allItems, selectedCategory, query) {
        val q = query.trim().lowercase()
        allItems.filter { item ->
            val catMatch = selectedCategory == "All" || item.category == selectedCategory
            val qMatch = q.isEmpty() ||
                item.defaultTitle.lowercase().contains(q) ||
                item.defaultUrl.lowercase().contains(q) ||
                item.category.lowercase().contains(q)
            catMatch && qMatch
        }
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, LuxuryRoyalBlue.copy(alpha = 0.35f)),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(LuxuryRoyalBlue.copy(alpha = 0.12f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Link, contentDescription = null, tint = LuxuryRoyalBlue, modifier = Modifier.size(20.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Built-in Portals & Links (${allItems.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryNavyPrimary
                        )
                        Text(
                            text = if (modifiedCount > 0) {
                                "$modifiedCount edited/hidden • Tap Publish Changes to sync"
                            } else {
                                "Edit, hide/remove, or restore any pre-built court, course, FIR or property link"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (modifiedCount > 0) VakilEmerald else LuxuryNavySecondary.copy(alpha = 0.72f)
                        )
                    }
                }
                OutlinedButton(
                    onClick = { showManager = !showManager },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("admin_builtin_links_toggle_btn")
                ) {
                    Text(
                        text = if (showManager) "Close" else "Manage",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            if (showManager) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it.take(60) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    placeholder = { Text("Search built-in links...") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_builtin_links_search")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { cat ->
                        LuxuryFilterChip(
                            label = cat,
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat }
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    filtered.take(40).forEach { item ->
                        val effectiveTitle = labels[item.key]?.takeIf { it.isNotBlank() } ?: item.defaultTitle
                        val effectiveUrl = urlOverrides[item.key]?.takeIf { it.isNotBlank() } ?: item.defaultUrl
                        val isHidden = item.key in hiddenKeys
                        val isModified = item.key in labels || item.key in urlOverrides || isHidden

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = when {
                                isHidden -> Color(0xFFFEF2F2)
                                isModified -> Color(0xFFF0FDF4)
                                else -> Color(0xFFF8FAFF)
                            },
                            border = BorderStroke(
                                1.dp,
                                when {
                                    isHidden -> VakilCrimson.copy(alpha = 0.4f)
                                    isModified -> VakilEmerald.copy(alpha = 0.4f)
                                    else -> LuxuryBorderSubtle
                                }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 10.dp, top = 8.dp, bottom = 8.dp, end = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Surface(shape = RoundedCornerShape(4.dp), color = LuxuryNavyPrimary.copy(alpha = 0.08f)) {
                                            Text(
                                                text = item.category,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                                                fontWeight = FontWeight.ExtraBold,
                                                color = LuxuryNavyPrimary,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                            )
                                        }
                                        if (isHidden) {
                                            Text(
                                                text = "HIDDEN",
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                                                fontWeight = FontWeight.ExtraBold,
                                                color = VakilCrimson
                                            )
                                        } else if (isModified) {
                                            Text(
                                                text = "EDITED",
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                                                fontWeight = FontWeight.ExtraBold,
                                                color = VakilEmerald
                                            )
                                        }
                                    }
                                    Text(
                                        text = effectiveTitle,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isHidden) VakilCrimson else LuxuryNavyPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = effectiveUrl,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = LuxuryRoyalBlue,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = { editingItem = item },
                                    modifier = Modifier.testTag("admin_edit_builtin_${item.key}")
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit ${item.defaultTitle}", tint = LuxuryNavyPrimary, modifier = Modifier.size(18.dp))
                                }
                                if (isHidden || isModified) {
                                    IconButton(
                                        onClick = {
                                            if (isHidden) onToggleHidden(item.key, false) else onResetLink(item.key)
                                        },
                                        modifier = Modifier.testTag("admin_restore_builtin_${item.key}")
                                    ) {
                                        Icon(Icons.Rounded.Restore, contentDescription = "Restore ${item.defaultTitle}", tint = VakilEmerald, modifier = Modifier.size(18.dp))
                                    }
                                } else {
                                    IconButton(
                                        onClick = { onToggleHidden(item.key, true) },
                                        modifier = Modifier.testTag("admin_hide_builtin_${item.key}")
                                    ) {
                                        Icon(Icons.Rounded.VisibilityOff, contentDescription = "Hide ${item.defaultTitle}", tint = VakilCrimson, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                    if (filtered.size > 40) {
                        Text(
                            text = "Showing first 40 of ${filtered.size}. Use the search bar or category chips to find specific links.",
                            style = MaterialTheme.typography.labelSmall,
                            color = LuxuryNavySecondary.copy(alpha = 0.72f)
                        )
                    }
                }
            }
        }
    }

    editingItem?.let { item ->
        var editTitle by remember(item.key) { mutableStateOf(labels[item.key]?.takeIf { it.isNotBlank() } ?: item.defaultTitle) }
        var editUrl by remember(item.key) { mutableStateOf(urlOverrides[item.key]?.takeIf { it.isNotBlank() } ?: item.defaultUrl) }
        val isHidden = item.key in hiddenKeys

        AlertDialog(
            onDismissRequest = { editingItem = null },
            title = { Text("Edit Built-in Link", fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Category: ${item.category} • Default: ${item.defaultTitle}",
                        style = MaterialTheme.typography.labelSmall,
                        color = LuxuryNavySecondary.copy(alpha = 0.78f)
                    )
                    OutlinedTextField(
                        value = editTitle,
                        onValueChange = { editTitle = it.take(100) },
                        label = { Text("Display Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editUrl,
                        onValueChange = { editUrl = it.trim() },
                        label = { Text("Official URL") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                onResetLink(item.key)
                                editingItem = null
                            },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reset", maxLines = 1, softWrap = false)
                        }
                        OutlinedButton(
                            onClick = {
                                onToggleHidden(item.key, !isHidden)
                                editingItem = null
                            },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text(
                                text = if (isHidden) "Show Link" else "Hide/Delete",
                                color = if (isHidden) VakilEmerald else VakilCrimson,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmedTitle = editTitle.trim().takeIf { it.isNotEmpty() && it != item.defaultTitle }
                        val trimmedUrl = editUrl.trim().takeIf { it.isNotEmpty() && it != item.defaultUrl }
                        onUpdateLink(item.key, trimmedTitle, trimmedUrl)
                        editingItem = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VakilGold, contentColor = VakilOnGold)
                ) {
                    Text("Apply", fontWeight = FontWeight.ExtraBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingItem = null }) { Text("Cancel") }
            }
        )
    }
}
