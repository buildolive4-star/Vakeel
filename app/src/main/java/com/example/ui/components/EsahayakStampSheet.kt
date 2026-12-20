package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.EsahayakStampApiClient
import com.example.data.EsahayakStampInput
import com.example.data.EsahayakStateAvailability
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryGoldChampagne
import com.example.ui.theme.LuxuryNavyObsidian
import com.example.ui.theme.LuxuryNavyPrimary
import com.example.ui.theme.LuxuryNavySecondary
import com.example.ui.theme.LuxuryRoyalBlue
import com.example.ui.theme.LuxurySuccess
import com.example.ui.theme.VakilAmber
import com.example.ui.theme.VakilCrimson
import com.example.ui.theme.VakilGold
import com.example.ui.theme.VakilOnGold
import com.example.viewmodel.EsahayakStampUiState
import kotlin.math.roundToLong

private val fallbackStampStates = listOf(
    EsahayakStateAvailability("DL", "Delhi", true, true, false),
    EsahayakStateAvailability("UP", "Uttar Pradesh", true, true, false),
    EsahayakStateAvailability("HR", "Haryana", true, true, false),
    EsahayakStateAvailability("MH", "Maharashtra", true, true, true),
    EsahayakStateAvailability("KA", "Karnataka", true, true, false)
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EsahayakStampSheet(
    uiState: EsahayakStampUiState,
    configuredApiKey: String,
    defaultFirstPartyName: String = "",
    defaultFirstPartyPhone: String = "",
    defaultSecondPartyName: String = "",
    defaultPurpose: String = "Rent / Leave & Licence Agreement",
    defaultStateCode: String = "DL",
    onDismiss: () -> Unit,
    onRefreshDashboard: () -> Unit,
    onLoadStateCatalog: (String) -> Unit,
    onLoadSros: (stateCode: String, districtCode: String) -> Unit,
    onValidate: (EsahayakStampInput) -> Unit,
    onCreateOrder: (reference: String, stamp: EsahayakStampInput, acknowledgeWarnings: Boolean) -> Unit,
    onLoadOrderStamps: (String) -> Unit,
    onCancelOrder: (String) -> Unit,
    onSimulateStamp: (orderId: String, stampId: String, outcome: String) -> Unit,
    onOpenCertificate: (stampId: String, format: String, onUrlReady: (String) -> Unit) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val hasKey = EsahayakStampApiClient.hasConfiguredKey(configuredApiKey)
    val isSandbox = EsahayakStampApiClient.isSandboxKey(configuredApiKey)

    var activeTab by remember { mutableIntStateOf(0) }
    var selectedStateCode by remember(defaultStateCode) { mutableStateOf(defaultStateCode.ifBlank { "DL" }) }
    var category by remember { mutableStateOf("e_stamp") }
    var articleCode by remember { mutableStateOf("DL-RG-31") }
    var denominationText by remember { mutableStateOf("500") }
    var quantityText by remember { mutableStateOf("1") }
    var districtCode by remember { mutableStateOf("") }
    var sroCode by remember { mutableStateOf("") }
    var firstPartyName by remember(defaultFirstPartyName) { mutableStateOf(defaultFirstPartyName) }
    var firstPartyAddress by remember { mutableStateOf("") }
    var firstPartyPhone by remember(defaultFirstPartyPhone) { mutableStateOf(defaultFirstPartyPhone) }
    var payerGender by remember { mutableStateOf("MALE") }
    var secondPartyName by remember(defaultSecondPartyName) { mutableStateOf(defaultSecondPartyName) }
    var purpose by remember(defaultPurpose) { mutableStateOf(defaultPurpose) }
    var orderRef by remember { mutableStateOf("VD-EST-${System.currentTimeMillis().toString().takeLast(5)}") }
    var ackWarnings by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    val displayStates = uiState.states.ifEmpty { fallbackStampStates }

    LaunchedEffect(hasKey) {
        if (hasKey && uiState.states.isEmpty()) {
            onRefreshDashboard()
            onLoadStateCatalog(selectedStateCode)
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
            // Header
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(LuxuryNavyObsidian, LuxuryNavyPrimary)))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = LuxuryGold, modifier = Modifier.size(17.dp))
                            Text(
                                text = "eSahayak e-Stamp Desk",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                        Text(
                            text = "API v2.1.0 • One Order = One State • Idempotent",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = LuxuryGoldChampagne
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = when {
                            !hasKey -> VakilAmber.copy(alpha = 0.2f)
                            isSandbox -> Color(0xFF1D4ED8).copy(alpha = 0.3f)
                            else -> LuxurySuccess.copy(alpha = 0.25f)
                        }
                    ) {
                        Text(
                            text = when {
                                !hasKey -> "KEY NEEDED"
                                isSandbox -> "SANDBOX"
                                else -> "LIVE"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                    }
                }
            }

            if (!hasKey) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFFFBEB),
                    border = BorderStroke(1.dp, VakilAmber.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Add ESAHAYAK_STAMP_API_KEY (sk_test_... for sandbox or sk_live_... for live) in AI Studio Secrets panel or Admin Desk → Settings to call live e-Stamp APIs.",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF92400E),
                        modifier = Modifier.padding(11.dp)
                    )
                }
            }

            // Tab Switcher
            LuxurySegmentedBar(
                tabs = listOf(
                    LuxurySegmentTab("Order e-Stamp", "estamp_tab_order"),
                    LuxurySegmentTab("Wallet & Orders (${uiState.orders.size})", "estamp_tab_orders")
                ),
                selectedIndex = activeTab,
                onSelect = {
                    activeTab = it
                    if (it == 1 && hasKey) onRefreshDashboard()
                }
            )

            if (uiState.isLoading) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = LuxuryRoyalBlue)
                    Text("Syncing with eSahayak Stamp API…", style = MaterialTheme.typography.labelSmall, color = LuxuryRoyalBlue)
                }
            }

            uiState.errorMessage?.let { err ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFEF2F2),
                    border = BorderStroke(1.dp, VakilCrimson.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = VakilCrimson, modifier = Modifier.size(18.dp))
                        Text(err, style = MaterialTheme.typography.labelSmall, color = VakilCrimson)
                    }
                }
            }

            uiState.statusMessage?.let { msg ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFECFDF5),
                    border = BorderStroke(1.dp, LuxurySuccess.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = LuxurySuccess, modifier = Modifier.size(18.dp))
                        Text(msg, style = MaterialTheme.typography.labelSmall, color = LuxurySuccess, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            if (activeTab == 0) {
                // State Selection
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("1. Select State (One Order = One State)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = LuxuryNavyPrimary)
                    TextButton(onClick = onRefreshDashboard, enabled = !uiState.isLoading) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("Live States", style = MaterialTheme.typography.labelSmall)
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    displayStates.forEach { st ->
                        val suffix = if (st.active) "" else " (Off)"
                        LuxuryFilterChip(
                            selected = selectedStateCode.equals(st.code, ignoreCase = true),
                            onClick = {
                                selectedStateCode = st.code
                                districtCode = ""
                                sroCode = ""
                                if (hasKey) onLoadStateCatalog(st.code)
                            },
                            label = "${st.name}$suffix"
                        )
                    }
                }

                // Category
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LuxuryFilterChip(selected = category == "e_stamp", onClick = { category = "e_stamp" }, label = "e-Stamp")
                    LuxuryFilterChip(selected = category == "traditional_stamp", onClick = { category = "traditional_stamp" }, label = "Traditional Stamp")
                }

                // Article Code + Live Catalogue Chips
                if (uiState.articles.isNotEmpty()) {
                    Text("Available Articles (${uiState.articles.size})", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = LuxuryRoyalBlue)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        uiState.articles.take(12).forEach { art ->
                            LuxuryFilterChip(
                                selected = articleCode == art.code,
                                onClick = {
                                    articleCode = art.code
                                    if (denominationText.toDoubleOrNull().let { it == null || it < art.minimumAmount }) {
                                        denominationText = art.minimumAmount.roundToLong().toString()
                                    }
                                },
                                label = "${art.code} (min ₹${art.minimumAmount.roundToLong()})"
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = articleCode,
                    onValueChange = { articleCode = it.take(40) },
                    label = { Text("Article Code * (e.g., DL-RG-31, Affidavit, 5)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("estamp_article_input")
                )

                // Optional District / SRO
                if (uiState.districts.isNotEmpty()) {
                    Text("District (Jurisdiction)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = LuxuryNavyPrimary)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        uiState.districts.take(16).forEach { d ->
                            LuxuryFilterChip(
                                selected = districtCode == d.code,
                                onClick = {
                                    districtCode = d.code
                                    sroCode = ""
                                    onLoadSros(selectedStateCode, d.code)
                                },
                                label = d.name
                            )
                        }
                    }
                }
                if (uiState.sros.isNotEmpty()) {
                    Text("Sub-Registrar Office (SRO)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = LuxuryNavyPrimary)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        uiState.sros.take(16).forEach { s ->
                            LuxuryFilterChip(selected = sroCode == s.code, onClick = { sroCode = s.code }, label = s.name)
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = denominationText,
                        onValueChange = { denominationText = it.filter { c -> c.isDigit() || c == '.' }.take(8) },
                        label = { Text("Face Value (₹) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("estamp_denom_input")
                    )
                    OutlinedTextField(
                        value = quantityText,
                        onValueChange = { quantityText = it.filter { c -> c.isDigit() }.take(3) },
                        label = { Text("Qty") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(0.55f)
                    )
                }

                val denomVal = denominationText.toDoubleOrNull() ?: 0.0
                if (denomVal > 500.0) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Payer Gender (>₹500):", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        listOf("MALE", "FEMALE", "OTHER").forEach { g ->
                            LuxuryFilterChip(selected = payerGender == g, onClick = { payerGender = g }, label = g)
                        }
                    }
                }

                OutlinedTextField(
                    value = firstPartyName,
                    onValueChange = { firstPartyName = it.take(80) },
                    label = { Text("First Party Name * (Landlord / Applicant)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("estamp_first_party_input")
                )
                OutlinedTextField(
                    value = firstPartyAddress,
                    onValueChange = { firstPartyAddress = it.take(160) },
                    label = { Text("First Party Address (Recommended)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = firstPartyPhone,
                        onValueChange = { firstPartyPhone = it.filter { c -> c.isDigit() || c == '+' }.take(15) },
                        label = { Text("Payer Phone") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = secondPartyName,
                        onValueChange = { secondPartyName = it.take(80) },
                        label = { Text("Second Party (Tenant)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = purpose,
                    onValueChange = { purpose = it.take(120) },
                    label = { Text("Purpose / Instrument Description") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = orderRef,
                    onValueChange = { orderRef = it.take(40) },
                    label = { Text("Order Reference (PO / Tracking ID)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Validation Quote Card
                uiState.validation?.let { v ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (v.valid) Color(0xFFF0FDF4) else Color(0xFFFEF2F2),
                        border = BorderStroke(1.dp, if (v.valid) LuxurySuccess else VakilCrimson),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(
                                text = if (v.valid) "Validation Quote Ready" else "Validation Issues Found",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (v.valid) LuxurySuccess else VakilCrimson
                            )
                            v.quote?.let { q ->
                                Text("Face Value: ₹${q.faceValueTotal.roundToLong()} • Service Fee: ₹${q.serviceFeeTotal.roundToLong()} • GST (18%): ₹${q.gstTotal.roundToLong()}", style = MaterialTheme.typography.labelSmall)
                                Text("Total Payable: ₹${q.grandTotal.roundToLong()}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, color = LuxuryNavyPrimary)
                            }
                            v.issues.forEach { issue ->
                                Text(
                                    text = "• [${issue.code}] ${issue.message}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (issue.isWarning) Color(0xFF92400E) else VakilCrimson
                                )
                            }
                            if (v.issues.any { it.isWarning }) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = ackWarnings, onCheckedChange = { ackWarnings = it })
                                    Text("Acknowledge warnings and proceed", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }

                localError?.let { Text(it, color = VakilCrimson, style = MaterialTheme.typography.labelSmall) }

                fun buildInputOrError(): EsahayakStampInput? {
                    val dVal = denominationText.toDoubleOrNull() ?: 0.0
                    val qty = (quantityText.toIntOrNull() ?: 1).coerceIn(1, 1000)
                    return when {
                        articleCode.trim().isEmpty() -> {
                            localError = "Enter an Article Code."
                            null
                        }
                        dVal <= 0.0 -> {
                            localError = "Enter a valid stamp denomination (₹)."
                            null
                        }
                        firstPartyName.trim().isEmpty() -> {
                            localError = "Enter First Party Name."
                            null
                        }
                        else -> {
                            localError = null
                            EsahayakStampInput(
                                clientReference = "${orderRef.trim()}-1",
                                state = selectedStateCode,
                                category = category,
                                articleCode = articleCode.trim(),
                                denomination = dVal,
                                firstPartyName = firstPartyName.trim(),
                                firstPartyAddress = firstPartyAddress.trim(),
                                firstPartyPhone = firstPartyPhone.trim(),
                                firstPartyGender = if (dVal > 500.0) payerGender else "",
                                secondPartyName = secondPartyName.trim(),
                                purpose = purpose.trim(),
                                districtCode = districtCode,
                                sroCode = sroCode,
                                stampDutyPayer = "FIRST_PARTY",
                                payerGender = if (dVal > 500.0) payerGender else "",
                                quantity = qty
                            )
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { buildInputOrError()?.let { onValidate(it) } },
                        enabled = !uiState.isLoading,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, LuxuryRoyalBlue),
                        modifier = Modifier.weight(1f).height(50.dp).testTag("estamp_validate_button")
                    ) {
                        Text("Validate & Quote", fontWeight = FontWeight.Bold, color = LuxuryRoyalBlue, maxLines = 1)
                    }
                    Button(
                        onClick = { buildInputOrError()?.let { onCreateOrder(orderRef.trim(), it, ackWarnings) } },
                        enabled = !uiState.isLoading,
                        colors = ButtonDefaults.buttonColors(containerColor = VakilGold, contentColor = VakilOnGold),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1.1f).height(50.dp).testTag("estamp_place_order_button")
                    ) {
                        Text("Place e-Stamp Order", fontWeight = FontWeight.ExtraBold, maxLines = 1)
                    }
                }
            } else {
                // Wallet & Orders Tab
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Prepaid Wallet & Stamp Orders", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = LuxuryNavyPrimary)
                    OutlinedButton(onClick = onRefreshDashboard, enabled = !uiState.isLoading) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Refresh")
                    }
                }

                uiState.wallet?.let { w ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = LuxuryNavyObsidian,
                        border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = LuxuryGold, modifier = Modifier.size(18.dp))
                                    Text("STAMP_DUTY Wallet", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                }
                                if (w.simulated) {
                                    Text("SIMULATED (SANDBOX)", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), fontWeight = FontWeight.ExtraBold, color = LuxuryGoldChampagne)
                                }
                            }
                            Text(
                                text = "Available: ${formatInr(w.available.roundToLong())}  •  Held: ${formatInr(w.held.roundToLong())}  •  Total: ${formatInr(w.balance.roundToLong())}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                            Text(
                                text = "Service-Fee Wallet Avl: ${formatInr(w.serviceFeeAvailable.roundToLong())} (GST settled at top-up)",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = LuxuryGoldChampagne.copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                if (uiState.orders.isEmpty()) {
                    Text(
                        text = "No stamp orders fetched yet. Place an order or tap Refresh after configuring ESAHAYAK_STAMP_API_KEY.",
                        style = MaterialTheme.typography.bodySmall,
                        color = LuxuryNavySecondary.copy(alpha = 0.72f),
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    uiState.orders.forEach { order ->
                        val loadedStamps = uiState.orderStamps[order.id] ?: order.stamps
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFFF6F9FF),
                            border = BorderStroke(1.dp, Color(0xFFDCE6F5)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = order.reference ?: "Order ${order.id.take(10)}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = LuxuryNavyPrimary
                                        )
                                        Text(
                                            text = "${order.state ?: "India"} • ${order.requestedCount} stamp(s) • ${order.verifiedCount} verified",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = LuxuryNavySecondary.copy(alpha = 0.75f)
                                        )
                                    }
                                    StatusPill(label = order.status, statusKey = if (order.status == "FULFILLED") "APPROVED" else "PENDING")
                                }

                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(onClick = { onLoadOrderStamps(order.id) }, shape = RoundedCornerShape(10.dp)) {
                                        Text("Load Stamps", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    }
                                    if (order.status == "PLACED") {
                                        OutlinedButton(
                                            onClick = { onCancelOrder(order.id) },
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, VakilCrimson)
                                        ) {
                                            Text("Cancel Order", style = MaterialTheme.typography.labelSmall, color = VakilCrimson)
                                        }
                                    }
                                }

                                loadedStamps.forEach { st ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color.White,
                                        border = BorderStroke(1.dp, Color(0xFFE5ECF6)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = st.clientReference ?: st.id.take(12),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = LuxuryNavyPrimary
                                                )
                                                Text(
                                                    text = "${st.status} • ₹${st.amount.roundToLong()}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (st.status == "VERIFIED") LuxurySuccess else LuxuryRoyalBlue,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            st.uin?.let {
                                                Text("UIN: $it", style = MaterialTheme.typography.labelSmall, color = LuxuryNavySecondary)
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                if (isSandbox && st.status != "VERIFIED" && st.status != "CANCELLED") {
                                                    OutlinedButton(
                                                        onClick = { onSimulateStamp(order.id, st.id, "verified") },
                                                        shape = RoundedCornerShape(8.dp)
                                                    ) {
                                                        Icon(Icons.Rounded.Science, contentDescription = null, modifier = Modifier.size(14.dp))
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text("Simulate Verify", style = MaterialTheme.typography.labelSmall)
                                                    }
                                                }
                                                if (st.status == "VERIFIED") {
                                                    Button(
                                                        onClick = {
                                                            onOpenCertificate(st.id, "pdf") { url ->
                                                                runCatching {
                                                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                                                }
                                                            }
                                                        },
                                                        colors = ButtonDefaults.buttonColors(containerColor = LuxuryNavyPrimary, contentColor = LuxuryGold),
                                                        shape = RoundedCornerShape(8.dp)
                                                    ) {
                                                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(14.dp))
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text("PDF Certificate", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                                        Spacer(modifier = Modifier.width(3.dp))
                                                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(12.dp))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            DesireKidsTrustFooter()
        }
    }
}
