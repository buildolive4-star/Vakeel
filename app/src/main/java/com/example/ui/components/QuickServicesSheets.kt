package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.Api
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.BuildConfig
import com.example.R
import com.example.data.VakilsearchCatalog
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.LuxuryBorderSubtle
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryGoldBurnished
import com.example.ui.theme.LuxuryGoldChampagne
import com.example.ui.theme.LuxuryNavyObsidian
import com.example.ui.theme.LuxuryNavyPrimary
import com.example.ui.theme.LuxuryNavyRoyal
import com.example.ui.theme.VakilEmerald
import com.example.ui.theme.VakilGold
import com.example.ui.theme.VakilNavy
import com.example.ui.theme.VakilOnGold

@Composable
private fun LuxurySheetHeaderCard(
    stickerRes: Int,
    title: String,
    subtitle: String,
    accentGradient: List<Color>,
    borderTint: Color,
    onDismiss: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, borderTint.copy(alpha = 0.45f)),
        shadowElevation = 3.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(accentGradient))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, borderTint.copy(alpha = 0.35f)),
                    shadowElevation = 2.dp
                ) {
                    Image(
                        painter = painterResource(id = stickerRes),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .padding(5.dp)
                            .size(38.dp)
                    )
                }
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = FrauncesFontFamily,
                            fontSize = 18.5.sp
                        ),
                        fontWeight = FontWeight.Bold,
                        color = LuxuryNavyObsidian
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = LuxuryNavyPrimary.copy(alpha = 0.78f)
                    )
                }
            }
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.92f),
                border = BorderStroke(1.dp, LuxuryBorderSubtle),
                modifier = Modifier.size(34.dp)
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = LuxuryNavyObsidian,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CourtMarriageSheet(
    startingPriceInr: Long,
    defaultPhone: String,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (
        brideName: String,
        groomName: String,
        marriageType: String,
        preferredDate: String,
        city: String,
        state: String,
        phone: String,
        notes: String?,
        feeInr: Long
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var marriageType by remember { mutableStateOf("Arya Samaj - Court Marriage") }
    var groomName by remember { mutableStateOf("") }
    var brideName by remember { mutableStateOf("") }
    var preferredDate by remember { mutableStateOf("18 Dec 2026") }
    var city by remember { mutableStateOf("New Delhi") }
    var state by remember { mutableStateOf("Delhi NCR") }
    var phone by remember { mutableStateOf(defaultPhone) }
    var notes by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    val fee = startingPriceInr.coerceAtLeast(101L)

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
            LuxurySheetHeaderCard(
                stickerRes = R.drawable.img_sticker_court_marriage,
                title = "Court Marriage Desk",
                subtitle = "100% Legal • PAN India Registrar & Advocate Support",
                accentGradient = listOf(Color(0xFFFFF5F8), Color(0xFFFFE5EE)),
                borderTint = Color(0xFFF48FB1),
                onDismiss = onDismiss
            )

            Text("Select Registration Procedure", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = LuxuryNavyObsidian)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    "Arya Samaj - Court Marriage",
                    "Nikah/Muslim Marriage - Court Marriage",
                    "Special Marriage - Act-1954",
                    "Tatkal Same-Day - Court Marriage"
                ).forEach { opt ->
                    LuxuryFilterChip(
                        selected = marriageType == opt,
                        onClick = { marriageType = opt },
                        label = opt
                    )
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
                    Text(
                        text = when {
                            marriageType.contains("Nikah", ignoreCase = true) ->
                                "Nikah / Muslim Marriage: Nikahnama verification, Qazi solemnization & civil court marriage registration."
                            marriageType.contains("Special", ignoreCase = true) ->
                                "Special Marriage Act-1954: 30-day statutory notice & inter-faith / civil marriage certificate."
                            marriageType.contains("Tatkal", ignoreCase = true) ->
                                "Tatkal Same-Day Court Marriage: Priority same-day solemnization & registrar filing across PAN India."
                            else ->
                                "Arya Samaj - Court Marriage: 1–2 working days solemnization & SDM / Registrar certificate."
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = VakilNavy
                    )
                    Text(
                        text = "Docs: 1) Aadhaar/Passport/Voter ID  2) 10th Marksheet/Birth Proof  3) 4 Photos + 2 Witnesses  4) Advocate Affidavit",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            OutlinedTextField(
                value = groomName,
                onValueChange = { groomName = it.take(80) },
                label = { Text("Groom Full Name (21+ yrs) *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("cm_groom_input")
            )
            OutlinedTextField(
                value = brideName,
                onValueChange = { brideName = it.take(80) },
                label = { Text("Bride Full Name (18+ yrs) *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("cm_bride_input")
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = preferredDate,
                    onValueChange = { preferredDate = it.take(30) },
                    label = { Text("Preferred Date") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it.take(50) },
                    label = { Text("City / Court") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Text("State / Location (PAN INDIA)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = LuxuryNavyObsidian)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                VakilsearchCatalog.indianStates.forEach { st ->
                    LuxuryFilterChip(selected = state == st, onClick = { state = st }, label = st)
                }
            }
            OutlinedTextField(
                value = phone,
                onValueChange = { raw -> phone = raw.filter { it.isDigit() || it == '+' || it == ' ' }.take(20) },
                label = { Text("WhatsApp / Mobile Number *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("cm_phone_input")
            )
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it.take(300) },
                label = { Text("Additional Details (Witness / Inter-religion / NRI)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (errorText != null) {
                Text(errorText ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = {
                    when {
                        groomName.trim().isEmpty() || brideName.trim().isEmpty() ->
                            errorText = "Please enter both Groom and Bride full names."
                        phone.count { it.isDigit() } < 8 ->
                            errorText = "Please enter a valid mobile number."
                        else -> {
                            errorText = null
                            onSubmit(groomName, brideName, marriageType, preferredDate, city, state, phone, notes.ifBlank { null }, fee)
                        }
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = VakilGold, contentColor = VakilOnGold),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("cm_submit_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), color = VakilOnGold, strokeWidth = 2.dp)
                } else {
                    Text("Register Court Marriage • ${formatInr(fee)}", fontWeight = FontWeight.Bold)
                }
            }
            Text(
                text = "Professional Fees – As Determined by the Advocate",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RentAgreementSheet(
    serviceFeeInr: Long,
    adminApiUrl: String,
    defaultPhone: String,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (
        landlordName: String,
        tenantName: String,
        propertyAddress: String,
        city: String,
        state: String,
        monthlyRent: Long,
        securityDeposit: Long,
        tenureMonths: Int,
        stampDuty: Long,
        phone: String,
        serviceFee: Long
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var landlordName by remember { mutableStateOf("") }
    var tenantName by remember { mutableStateOf("") }
    var propertyAddress by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("Noida") }
    var state by remember { mutableStateOf("Delhi NCR") }
    var monthlyRentText by remember { mutableStateOf("18000") }
    var depositText by remember { mutableStateOf("36000") }
    var tenureMonths by remember { mutableIntStateOf(11) }
    var phone by remember { mutableStateOf(defaultPhone) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val monthlyRent = monthlyRentText.toLongOrNull() ?: 0L
    val deposit = depositText.toLongOrNull() ?: 0L
    val stampDutyAmount = 0L
    val apiConfigured = adminApiUrl.isNotBlank() || com.example.data.RentAgreementApiClient.hasConfiguredBuildConfigUrl()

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
            LuxurySheetHeaderCard(
                stickerRes = R.drawable.img_sticker_rent_agreement,
                title = "Online Rent Agreement",
                subtitle = "Instant E-Stamp Draft • Ready for Rent Agreement API",
                accentGradient = listOf(Color(0xFFF0F7FF), Color(0xFFDFEEFF)),
                borderTint = Color(0xFF93C5FD),
                onDismiss = onDismiss
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (apiConfigured) VakilEmerald.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, if (apiConfigured) VakilEmerald.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (apiConfigured) Icons.Rounded.CheckCircle else Icons.Rounded.Api,
                        contentDescription = null,
                        tint = if (apiConfigured) VakilEmerald else VakilNavy,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (apiConfigured) {
                            "Rent Agreement API Connected — live e-stamp sync active"
                        } else {
                            "API Bridge Ready — set Rent Agreement API URL in Admin Settings anytime"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            OutlinedTextField(
                value = landlordName,
                onValueChange = { landlordName = it.take(80) },
                label = { Text("Landlord / Owner Full Name *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("ra_landlord_input")
            )
            OutlinedTextField(
                value = tenantName,
                onValueChange = { tenantName = it.take(80) },
                label = { Text("Tenant Full Name *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("ra_tenant_input")
            )
            OutlinedTextField(
                value = propertyAddress,
                onValueChange = { propertyAddress = it.take(220) },
                label = { Text("Rented Property Complete Address *") },
                minLines = 2,
                maxLines = 3,
                modifier = Modifier.fillMaxWidth().testTag("ra_address_input")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = monthlyRentText,
                    onValueChange = { raw -> monthlyRentText = raw.filter { it.isDigit() }.take(7) },
                    label = { Text("Monthly Rent (₹) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = depositText,
                    onValueChange = { raw -> depositText = raw.filter { it.isDigit() }.take(8) },
                    label = { Text("Security Deposit (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it.take(50) },
                    label = { Text("City") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { raw -> phone = raw.filter { it.isDigit() || it == '+' || it == ' ' }.take(20) },
                    label = { Text("Mobile Number *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("ra_phone_input")
                )
            }

            Text("Agreement Tenure & State", style = MaterialTheme.typography.titleSmall)
            Text(
                text = "1, 3 & 5 yr terms count 1 month less (11 / 35 / 59 mos) to save stamp duty",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(11, 35, 59).forEach { mos ->
                    LuxuryFilterChip(
                        selected = tenureMonths == mos,
                        onClick = { tenureMonths = mos },
                        label = "$mos Months"
                    )
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Delhi NCR", "Uttar Pradesh").forEach { st ->
                    LuxuryFilterChip(selected = state == st, onClick = { state = st }, label = st)
                }
            }

            val totalLeaseValue = monthlyRent * tenureMonths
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
                    Column(
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Total Lease Value: ${formatInr(totalLeaseValue)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = VakilGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Drafting ${formatInr(serviceFeeInr)} • Stamp Duty excluded (varies by state & lease)",
                            style = MaterialTheme.typography.bodySmall,
                            color = androidx.compose.ui.graphics.Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = formatInr(serviceFeeInr),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = VakilGold
                    )
                }
            }

            if (errorText != null) {
                Text(errorText ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = {
                    when {
                        landlordName.trim().isEmpty() || tenantName.trim().isEmpty() ->
                            errorText = "Enter both Landlord and Tenant names."
                        propertyAddress.trim().isEmpty() ->
                            errorText = "Enter the complete property address."
                        monthlyRent <= 0L ->
                            errorText = "Enter a valid monthly rent."
                        phone.count { it.isDigit() } < 8 ->
                            errorText = "Enter a valid mobile number."
                        else -> {
                            errorText = null
                            onSubmit(
                                landlordName, tenantName, propertyAddress, city, state,
                                monthlyRent, deposit, tenureMonths, stampDutyAmount, phone, serviceFeeInr
                            )
                        }
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = VakilGold, contentColor = VakilOnGold),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("ra_submit_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), color = VakilOnGold, strokeWidth = 2.dp)
                } else {
                    Text("Generate Rent Agreement • ${formatInr(serviceFeeInr)}", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun VehicleChallanSheet(
    startingPriceInr: Long,
    defaultName: String,
    defaultPhone: String,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (
        vehicleNumber: String,
        challanNumber: String?,
        challanType: String,
        estimatedFineInr: Long,
        applicantName: String,
        state: String,
        phone: String,
        notes: String?,
        serviceFeeInr: Long
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var vehicleNumber by remember { mutableStateOf("") }
    var challanNumber by remember { mutableStateOf("") }
    var challanType by remember { mutableStateOf("Court / Lok Adalat Settlement") }
    var estimatedFineText by remember { mutableStateOf("2000") }
    var applicantName by remember { mutableStateOf(defaultName) }
    var state by remember { mutableStateOf("Delhi NCR") }
    var phone by remember { mutableStateOf(defaultPhone) }
    var notes by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    val isHigherTier = challanType.contains("Virtual Court", ignoreCase = true) ||
        challanType.contains("RC / DL", ignoreCase = true)
    val serviceFee = if (isHigherTier) 499L else startingPriceInr
    val feeLabel = if (isHigherTier) "${formatInr(serviceFee)}+" else formatInr(serviceFee)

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
            LuxurySheetHeaderCard(
                stickerRes = R.drawable.img_sticker_vehicle_challan,
                title = "Vehicle / Court Challan",
                subtitle = "E-Court & Lok Adalat ₹299 • Virtual Court & RC/DL ₹499+",
                accentGradient = listOf(Color(0xFFEEFDF6), Color(0xFFD2F9E6)),
                borderTint = Color(0xFF6EE7B7),
                onDismiss = onDismiss
            )

            Text("Challan Settlement Type", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = LuxuryNavyObsidian)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    "Regular Traffic E-Challan",
                    "Court / Lok Adalat Settlement",
                    "Virtual Court Notice Disposal",
                    "RC / DL Seizure Release"
                ).forEach { opt ->
                    val optFee = if (opt.contains("Virtual Court") || opt.contains("RC / DL")) "₹499+" else "₹299"
                    LuxuryFilterChip(
                        selected = challanType == opt,
                        onClick = { challanType = opt },
                        label = "$opt ($optFee)"
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Supports Virtual Court Contest • Lok Adalat Up to 70% Rebate • District Court NOC & Receipt",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = VakilNavy,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }

            OutlinedTextField(
                value = vehicleNumber,
                onValueChange = { vehicleNumber = it.uppercase().filter { ch -> ch.isLetterOrDigit() }.take(14) },
                label = { Text("Vehicle Registration Number *") },
                placeholder = { Text("e.g., DL01AB1234 / UP16CD5678") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("ch_vehicle_input")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = challanNumber,
                    onValueChange = { challanNumber = it.uppercase().take(24) },
                    label = { Text("Challan No. (Optional)") },
                    singleLine = true,
                    modifier = Modifier.weight(1.2f)
                )
                OutlinedTextField(
                    value = estimatedFineText,
                    onValueChange = { raw -> estimatedFineText = raw.filter { it.isDigit() }.take(6) },
                    label = { Text("Est. Fine (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(0.8f)
                )
            }

            OutlinedTextField(
                value = applicantName,
                onValueChange = { applicantName = it.take(80) },
                label = { Text("Vehicle Owner / Applicant Name *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("ch_applicant_input")
            )

            OutlinedTextField(
                value = phone,
                onValueChange = { raw -> phone = raw.filter { it.isDigit() || it == '+' || it == ' ' }.take(20) },
                label = { Text("Mobile Number (WhatsApp Receipt) *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("ch_phone_input")
            )

            Text("State / RTO Jurisdiction", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = LuxuryNavyObsidian)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Delhi NCR", "Uttar Pradesh", "Haryana").forEach { st ->
                    LuxuryFilterChip(selected = state == st, onClick = { state = st }, label = st)
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it.take(300) },
                label = { Text("Offense / Court Notice Notes (Optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (errorText != null) {
                Text(errorText ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = {
                    when {
                        vehicleNumber.trim().length < 6 ->
                            errorText = "Enter a valid vehicle number (e.g., DL01AB1234)."
                        applicantName.trim().isEmpty() ->
                            errorText = "Enter vehicle owner or applicant name."
                        phone.count { it.isDigit() } < 8 ->
                            errorText = "Enter a valid mobile number."
                        else -> {
                            errorText = null
                            onSubmit(
                                vehicleNumber,
                                challanNumber.ifBlank { null },
                                challanType,
                                estimatedFineText.toLongOrNull() ?: 0L,
                                applicantName,
                                state,
                                phone,
                                notes.ifBlank { null },
                                serviceFee
                            )
                        }
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = VakilGold, contentColor = VakilOnGold),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(54.dp).testTag("ch_submit_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), color = VakilOnGold, strokeWidth = 2.dp)
                } else {
                    Text("Submit Challan Request • $feeLabel", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
