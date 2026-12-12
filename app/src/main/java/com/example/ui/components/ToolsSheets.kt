package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.VakilsearchCatalog
import com.example.ui.theme.VakilAmber
import com.example.ui.theme.VakilAmberSoft
import com.example.ui.theme.VakilEmerald
import com.example.ui.theme.VakilEmeraldSoft
import com.example.ui.theme.VakilGold
import com.example.ui.theme.VakilNavy
import com.example.ui.theme.VakilOnGold

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NameAndTrademarkCheckerSheet(
    onDismiss: () -> Unit,
    onApplyTrademark: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var brandQuery by remember { mutableStateOf("") }
    var selectedIndustry by remember { mutableStateOf("Tech / SaaS") }
    val industries = listOf(
        "Tech / SaaS" to "Class 9 & Class 42",
        "E-Commerce / Retail" to "Class 35",
        "Food / Cafe" to "Class 30 & Class 43",
        "Apparel / Fashion" to "Class 25",
        "Education / EdTech" to "Class 41",
        "Healthcare" to "Class 44"
    )

    val trimmed = brandQuery.trim()
    val restrictedWords = listOf("india", "national", "bank", "royal", "govt", "republic", "reserve")
    val hasRestricted = restrictedWords.any { trimmed.lowercase().contains(it) }
    val isDistinctive = trimmed.length >= 4 && !hasRestricted && trimmed.split(" ").size <= 4
    val matchedClass = industries.firstOrNull { it.first == selectedIndustry }?.second ?: "Class 35"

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
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Name & Trademark Checker",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "Check MCA naming readiness & NICE trademark class",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close checker")
                }
            }

            OutlinedTextField(
                value = brandQuery,
                onValueChange = { brandQuery = it.take(60) },
                label = { Text("Proposed Company or Brand Name") },
                placeholder = { Text("e.g., VakeelDesk Pay or Aarav Botanics") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("name_checker_input")
            )

            Text(
                text = "Select Business Sector",
                style = MaterialTheme.typography.titleSmall
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                industries.forEach { (sector, _) ->
                    FilterChip(
                        selected = selectedIndustry == sector,
                        onClick = { selectedIndustry = sector },
                        label = { Text(sector) }
                    )
                }
            }

            if (trimmed.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isDistinctive) VakilEmeraldSoft else VakilAmberSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (isDistinctive) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = if (isDistinctive) VakilEmerald else VakilAmber
                            )
                            Text(
                                text = if (isDistinctive) "Strong MCA & TM Distinctiveness" else "Requires Naming Modification",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isDistinctive) VakilEmerald else VakilAmber
                            )
                        }
                        Text(
                            text = if (hasRestricted) {
                                "Contains restricted MCA/Emblems keywords (e.g., India, National, Bank). Government approval is required unless removed."
                            } else if (trimmed.length < 4) {
                                "Short names under 4 characters frequently face Section 9/11 similarity objections. Add a distinctive prefix or suffix."
                            } else {
                                "\"$trimmed\" follows MCA uniqueness heuristics and is ready for official IP India search under $matchedClass."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Recommended TM Class",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = matchedClass,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = VakilNavy
                            )
                        }
                    }
                }
            }

            Text(
                text = "Popular NICE Trademark Classes",
                style = MaterialTheme.typography.titleSmall
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                VakilsearchCatalog.trademarkClasses.take(5).forEach { (cls, desc) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = cls,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = desc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Button(
                onClick = { onApplyTrademark(trimmed) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = VakilGold,
                    contentColor = VakilOnGold
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("proceed_trademark_button")
            ) {
                Text(
                    text = "File Trademark Starting ₹1,499",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun StartupAndGstCalculatorSheet(
    onDismiss: () -> Unit,
    onStartRegistration: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var activeTab by remember { mutableIntStateOf(0) } // 0 = GST Calculator, 1 = Incorporation Cost
    var amountInput by remember { mutableStateOf("25000") }
    var gstRate by remember { mutableIntStateOf(18) }
    var inclusiveMode by remember { mutableStateOf(false) }

    var selectedEntity by remember { mutableStateOf("Private Limited") }
    var directorsCount by remember { mutableIntStateOf(2) }
    val entities = listOf("Private Limited", "LLP", "OPC", "Proprietorship")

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
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Calculate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "GST & Startup Fee Estimator",
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close calculator")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf("GST Calculator", "Company Setup Cost").forEachIndexed { idx, label ->
                    val selected = activeTab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) VakilNavy else MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { activeTab = idx }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) VakilGold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (activeTab == 0) {
                OutlinedTextField(
                    value = amountInput,
                    onValueChange = { raw ->
                        amountInput = raw.filter { it.isDigit() }.take(9)
                    },
                    label = { Text("Invoice Amount (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("gst_amount_input")
                )

                Text(text = "GST Slab", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(5, 12, 18, 28).forEach { slab ->
                        FilterChip(
                            selected = gstRate == slab,
                            onClick = { gstRate = slab },
                            label = { Text("$slab%") }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !inclusiveMode,
                        onClick = { inclusiveMode = false },
                        label = { Text("Exclusive of GST") }
                    )
                    FilterChip(
                        selected = inclusiveMode,
                        onClick = { inclusiveMode = true },
                        label = { Text("Inclusive of GST") }
                    )
                }

                val baseVal = amountInput.toDoubleOrNull() ?: 0.0
                val netAmount = if (inclusiveMode) baseVal / (1.0 + gstRate / 100.0) else baseVal
                val gstAmount = if (inclusiveMode) baseVal - netAmount else baseVal * (gstRate / 100.0)
                val totalAmount = netAmount + gstAmount
                val halfGst = gstAmount / 2.0

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = VakilNavy,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CalcLine("Taxable Value", formatInr(netAmount.toLong()), light = true)
                        CalcLine("CGST (${gstRate / 2.0}%)", formatInr(halfGst.toLong()), light = true)
                        CalcLine("SGST (${gstRate / 2.0}%)", formatInr(halfGst.toLong()), light = true)
                        HorizontalDivider(color = VakilGold.copy(alpha = 0.35f))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Total Invoice Value",
                                style = MaterialTheme.typography.titleMedium,
                                color = androidx.compose.ui.graphics.Color.White
                            )
                            Text(
                                text = formatInr(totalAmount.toLong()),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = VakilGold
                            )
                        }
                    }
                }
            } else {
                Text(text = "Choose Business Structure", style = MaterialTheme.typography.titleSmall)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    entities.forEach { entity ->
                        FilterChip(
                            selected = selectedEntity == entity,
                            onClick = { selectedEntity = entity },
                            label = { Text(entity) }
                        )
                    }
                }

                Text(text = "Number of Directors / Partners", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1, 2, 3, 4).forEach { count ->
                        FilterChip(
                            selected = directorsCount == count,
                            onClick = { directorsCount = count },
                            label = { Text("$count") }
                        )
                    }
                }

                val profFee = when (selectedEntity) {
                    "Private Limited" -> 6999L
                    "LLP" -> 4999L
                    "OPC" -> 5499L
                    else -> 999L
                }
                val dscExtra = if (selectedEntity == "Proprietorship") 0L else (directorsCount * 1200L)
                val govtEst = when (selectedEntity) {
                    "Private Limited" -> 2500L
                    "LLP" -> 1500L
                    "OPC" -> 2000L
                    else -> 0L
                }
                val totalEst = profFee + dscExtra + govtEst

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CalcLine("VakeelDesk Professional Fee", formatInr(profFee), light = false)
                        CalcLine("DSC Tokens ($directorsCount × ₹1,200)", formatInr(dscExtra), light = false)
                        CalcLine("Estimated MCA / Stamp Duty", formatInr(govtEst), light = false)
                        HorizontalDivider()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Estimated Total", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = formatInr(totalEst),
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            Button(
                onClick = onStartRegistration,
                colors = ButtonDefaults.buttonColors(
                    containerColor = VakilGold,
                    contentColor = VakilOnGold
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("calculator_cta_button")
            ) {
                Text(
                    text = if (activeTab == 0) "Explore GST Services" else "Start $selectedEntity Registration",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun CalcLine(label: String, value: String, light: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = if (light) androidx.compose.ui.graphics.Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = if (light) androidx.compose.ui.graphics.Color.White else MaterialTheme.colorScheme.onSurface
        )
    }
}
