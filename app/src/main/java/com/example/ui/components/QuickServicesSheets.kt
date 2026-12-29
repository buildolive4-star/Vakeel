package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Api
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Diversity3
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.TempleHindu
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.RentAgreementApiClient
import com.example.data.RentAgreementApiRequest
import com.example.data.VakilsearchCatalog
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.LuxuryBorderSubtle
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryGoldChampagne
import com.example.ui.theme.LuxuryNavyObsidian
import com.example.ui.theme.LuxuryNavyPrimary
import com.example.ui.theme.LuxuryNavySecondary
import com.example.ui.theme.LuxuryRoyalBlue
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
                border = BorderStroke(1.dp, LuxuryBorderSubtle)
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

@Composable
private fun FormSectionBadge(step: String, title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = LuxuryNavyPrimary
            ) {
                Text(
                    text = step,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = VakilGold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = LuxuryNavyObsidian
            )
        }
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = LuxuryNavySecondary.copy(alpha = 0.72f)
        )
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
    val context = androidx.compose.ui.platform.LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var marriageType by remember { mutableStateOf("Arya Samaj - Court Marriage") }
    var applicationMode by remember { mutableStateOf("Notice of Intended Marriage (30-Day)") }
    var marriageStatus by remember { mutableStateOf("Not Married") }
    var groomName by remember { mutableStateOf("") }
    var groomParentName by remember { mutableStateOf("") }
    var groomAge by remember { mutableStateOf("24") }
    var applicantGender by remember { mutableStateOf("Male") }
    var brideName by remember { mutableStateOf("") }
    var brideParentName by remember { mutableStateOf("") }
    var brideAge by remember { mutableStateOf("22") }
    var religion by remember { mutableStateOf("Hindu") }
    var sroOffice by remember { mutableStateOf("") }
    var preferredDate by remember { mutableStateOf("18 Dec 2026") }
    var contactTime by remember { mutableStateOf("Anytime") }
    var witnessNeeded by remember { mutableStateOf("Yes") }
    var city by remember { mutableStateOf("New Delhi") }
    var state by remember { mutableStateOf("Delhi NCR") }
    var stateDropdownExpanded by remember { mutableStateOf(false) }
    var fullAddress by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf(defaultPhone) }
    var email by remember { mutableStateOf("") }
    var uploadedDocName by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var consentChecked by remember { mutableStateOf(true) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val cmDocPicker = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) uploadedDocName = extractDisplayName(context, uri)
    }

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
                .padding(horizontal = 16.dp)
                .navigationBarsPadding()
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LuxurySheetHeaderCard(
                stickerRes = R.drawable.img_sticker_court_marriage,
                title = "Court Marriage Registration",
                subtitle = "100% Legal • PAN India Registrar & Advocate Support",
                accentGradient = listOf(Color(0xFFFFF5F8), Color(0xFFFFE5EE)),
                borderTint = Color(0xFFF48FB1),
                onDismiss = onDismiss
            )

            Text(
                text = "Marriage Type *",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = LuxuryNavyObsidian
            )
            val marriageTypeItems = remember {
                listOf(
                    Triple("Arya Samaj - Court Marriage", "Arya Samaj", Icons.Rounded.TempleHindu to Color(0xFFB45309)),
                    Triple("Nikah/Muslim Marriage - Court Marriage", "Nikah / Court", Icons.Rounded.AccountBalance to Color(0xFF047857)),
                    Triple("Special Marriage - Act-1954", "Special Act", Icons.Rounded.Gavel to LuxuryNavyPrimary),
                    Triple("Tatkal Same-Day - Court Marriage", "Tatkal Same-Day", Icons.Rounded.Bolt to Color(0xFFDC2626)),
                    Triple("Hindu Marriage", "Hindu Act", Icons.Rounded.Favorite to Color(0xFFBE185D)),
                    Triple("Interfaith Marriage", "Interfaith", Icons.Rounded.Diversity3 to LuxuryRoyalBlue)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                marriageTypeItems.chunked(3).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { (fullValue, shortLabel, iconTint) ->
                            QuickSheetIconTile(
                                label = shortLabel,
                                icon = iconTint.first,
                                iconTint = iconTint.second,
                                selected = marriageType == fullValue,
                                onClick = { marriageType = fullValue },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Text(
                text = "Application Type *",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = LuxuryNavyObsidian
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "Notice of Intended Marriage (30-Day)" to "30-Day Notice",
                    "Solemnization & Registration" to "Solemnization & Reg."
                ).forEach { (fullValue, shortLabel) ->
                    val selected = applicationMode == fullValue
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) LuxuryNavyPrimary else Color(0xFFF4F7FC),
                        border = BorderStroke(
                            width = if (selected) 1.4.dp else 1.dp,
                            color = if (selected) LuxuryGold else LuxuryBorderSubtle
                        ),
                        onClick = { applicationMode = fullValue },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("cm_mode_${shortLabel.lowercase().replace(Regex("[^a-z0-9]"), "_")}")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                            Text(
                                text = shortLabel,
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold,
                                color = if (selected) LuxuryGoldChampagne else LuxuryNavyPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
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
                    Text(
                        text = when {
                            marriageType.contains("Nikah", ignoreCase = true) ->
                                "Nikah / Muslim Marriage: Nikahnama verification, Qazi solemnization & civil court marriage registration."
                            marriageType.contains("Special", ignoreCase = true) ->
                                "Special Marriage Act-1954: 30-day statutory notice & inter-faith / civil marriage certificate."
                            marriageType.contains("Tatkal", ignoreCase = true) ->
                                "Tatkal Same-Day Court Marriage: Priority same-day solemnization & registrar filing across PAN India."
                            else ->
                                "Arya Samaj / Court Marriage: Fast 1–2 working days solemnization & SDM / Registrar certificate."
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = VakilNavy
                    )
                    Text(
                        text = "Required Docs: Aadhaar/Passport/Voter ID • 10th Marksheet/Birth Proof • 4 Photos + 2 Witnesses • Advocate Affidavit",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Applicant & Partner Details
            FormSectionBadge(
                step = "STEP 1",
                title = "Applicant & Partner Details",
                subtitle = "Legal age verification: Groom 21+ & Bride 18+"
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = groomName,
                    onValueChange = { groomName = it.take(80) },
                    label = { Text("Applicant / Groom Name *") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1.45f)
                        .testTag("cm_groom_input")
                )
                OutlinedTextField(
                    value = groomAge,
                    onValueChange = { raw -> groomAge = raw.filter { it.isDigit() }.take(2) },
                    label = { Text("Age *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(0.55f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = brideName,
                    onValueChange = { brideName = it.take(80) },
                    label = { Text("Partner / Bride Name *") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1.45f)
                        .testTag("cm_bride_input")
                )
                OutlinedTextField(
                    value = brideAge,
                    onValueChange = { raw -> brideAge = raw.filter { it.isDigit() }.take(2) },
                    label = { Text("Age *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(0.55f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = groomParentName,
                    onValueChange = { groomParentName = it.take(80) },
                    label = { Text("Groom Father / Mother") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = brideParentName,
                    onValueChange = { brideParentName = it.take(80) },
                    label = { Text("Bride Father / Mother") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Text("Religion", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Hindu", "Muslim", "Sikh", "Christian", "Other / Inter-faith").forEach { r ->
                    LuxuryFilterChip(selected = religion == r, onClick = { religion = r }, label = r)
                }
            }

            Text("Applicant Gender *", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Male", "Female", "Other").forEach { g ->
                    LuxuryFilterChip(selected = applicantGender == g, onClick = { applicantGender = g }, label = g)
                }
            }

            Text("Marriage Status *", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Not Married", "Divorced", "Widowed").forEach { st ->
                    LuxuryFilterChip(selected = marriageStatus == st, onClick = { marriageStatus = st }, label = st)
                }
            }

            // Location & Schedule
            FormSectionBadge(
                step = "STEP 2",
                title = "Location & Appointment Schedule",
                subtitle = "PAN India registrar & advocate assistance across all states"
            )

            ExposedDropdownMenuBox(
                expanded = stateDropdownExpanded,
                onExpandedChange = { stateDropdownExpanded = it }
            ) {
                OutlinedTextField(
                    value = state,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("State / Location (PAN INDIA) *") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = stateDropdownExpanded) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                        .testTag("cm_state_dropdown")
                )
                ExposedDropdownMenu(
                    expanded = stateDropdownExpanded,
                    onDismissRequest = { stateDropdownExpanded = false }
                ) {
                    VakilsearchCatalog.indianStates.forEach { st ->
                        DropdownMenuItem(
                            text = { Text(st) },
                            onClick = {
                                state = st
                                stateDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it.take(50) },
                    label = { Text("City / Court *") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = preferredDate,
                    onValueChange = { preferredDate = it.take(30) },
                    label = { Text("Preferred Marriage Date") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = fullAddress,
                onValueChange = { fullAddress = it.take(200) },
                label = { Text("Full Current Address *") },
                placeholder = { Text("House No, Street, Locality, PIN") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Preferred Contact Time", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Anytime", "Morning", "Afternoon", "Evening").forEach { t ->
                    LuxuryFilterChip(selected = contactTime == t, onClick = { contactTime = t }, label = t)
                }
            }

            Text("Witness Arrangement Needed?", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Yes", "No").forEach { w ->
                    LuxuryFilterChip(selected = witnessNeeded == w, onClick = { witnessNeeded = w }, label = w)
                }
            }

            OutlinedTextField(
                value = phone,
                onValueChange = { raw -> phone = raw.filter { it.isDigit() || it == '+' || it == ' ' }.take(20) },
                label = { Text("WhatsApp / Mobile Number *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cm_phone_input")
            )

            OutlinedTextField(
                value = sroOffice,
                onValueChange = { sroOffice = it.take(90) },
                label = { Text("Sub-Registrar / Marriage Officer Office (Optional)") },
                placeholder = { Text("e.g., SDM Saket / SRO Noida") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = email,
                onValueChange = { email = it.take(100) },
                label = { Text("Email Address (Optional)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it.take(300) },
                    label = { Text("Notes (Inter-religion / NRI / Special request)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = { cmDocPicker.launch(arrayOf("application/pdf", "image/*")) },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(52.dp).testTag("cm_upload_doc_btn")
                ) {
                    Text(if (uploadedDocName.isBlank()) "Attach ID" else "ID Added", fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
            if (uploadedDocName.isNotBlank()) {
                Text("Attached: $uploadedDocName", style = MaterialTheme.typography.labelSmall, color = VakilEmerald, fontWeight = FontWeight.SemiBold)
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { consentChecked = !consentChecked }
            ) {
                Checkbox(
                    checked = consentChecked,
                    onCheckedChange = { consentChecked = it }
                )
                Text(
                    text = "I agree that VakeelDesk may contact me regarding my Court Marriage enquiry. *",
                    style = MaterialTheme.typography.bodySmall,
                    color = LuxuryNavyPrimary
                )
            }

            if (errorText != null) {
                Text(errorText ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = {
                    val gAgeInt = groomAge.toIntOrNull() ?: 0
                    val bAgeInt = brideAge.toIntOrNull() ?: 0
                    when {
                        groomName.trim().isEmpty() || brideName.trim().isEmpty() ->
                            errorText = "Please enter both Applicant/Groom and Partner/Bride full names."
                        gAgeInt < 21 || bAgeInt < 18 ->
                            errorText = "Minimum legal marriage age is 21+ for Groom and 18+ for Bride."
                        city.trim().isEmpty() || fullAddress.trim().isEmpty() ->
                            errorText = "Please enter your City and Full Address."
                        phone.count { it.isDigit() } < 8 ->
                            errorText = "Please enter a valid mobile number."
                        !consentChecked ->
                            errorText = "Please accept the contact consent checkbox to proceed."
                        else -> {
                            errorText = null
                            val structuredNotes = buildString {
                                append("Mode: $applicationMode | Gender: $applicantGender | Religion: $religion")
                                append(" | Ages: $groomAge / $brideAge | Status: $marriageStatus")
                                if (groomParentName.isNotBlank()) append(" | Groom Parent: ${groomParentName.trim()}")
                                if (brideParentName.isNotBlank()) append(" | Bride Parent: ${brideParentName.trim()}")
                                if (sroOffice.isNotBlank()) append(" | SRO: ${sroOffice.trim()}")
                                if (email.isNotBlank()) append(" | Email: ${email.trim()}")
                                append(" | Address: ${fullAddress.trim()} | Contact Time: $contactTime | Witness: $witnessNeeded")
                                if (uploadedDocName.isNotBlank()) append(" | Doc: $uploadedDocName")
                                if (notes.isNotBlank()) append(" | Note: ${notes.trim()}")
                            }
                            onSubmit(
                                brideName.trim(),
                                groomName.trim(),
                                marriageType,
                                preferredDate.trim(),
                                city.trim(),
                                state,
                                phone.trim(),
                                structuredNotes,
                                fee
                            )
                        }
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = VakilGold, contentColor = VakilOnGold),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("cm_submit_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), color = VakilOnGold, strokeWidth = 2.dp)
                } else {
                    Text("Book Your Appointment • ${formatInr(fee)}", fontWeight = FontWeight.ExtraBold)
                }
            }
            Text(
                text = "Professional Fees – As Determined by the Advocate",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            OfficialPortalLinksBlock(
                title = "Official Court Marriage Portals",
                portals = listOf(
                    OfficialPortalLink("IGRSUP Marriage Reg.", "UP Marriage Registration Portal", "https://igrsup.gov.in"),
                    OfficialPortalLink("e-District Delhi", "NCT Delhi Marriage Certificate", "https://edistrict.delhigovt.nic.in")
                )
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
    onOpenEsahayakStamp: ((landlord: String, tenant: String, phone: String, state: String) -> Unit)? = null,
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
        serviceFee: Long,
        apiRequest: RentAgreementApiRequest
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // 1. Agreement Info
    var agreementType by remember { mutableStateOf("Residential") }
    var agreementDate by remember { mutableStateOf("18 Dec 2026") }
    var city by remember { mutableStateOf("Noida") }
    var state by remember { mutableStateOf("Delhi NCR") }

    // 2. Property Info
    var propertyConfig by remember { mutableStateOf("2 BHK") }
    var noticePeriod by remember { mutableStateOf("1 Month") }
    var propertyAddress by remember { mutableStateOf("") }
    var furnishedItems by remember { mutableStateOf("") }

    // 3. Tenancy & Financial Terms
    var tenancyStartDate by remember { mutableStateOf("01 Jan 2027") }
    var tenureMonths by remember { mutableIntStateOf(11) }
    var monthlyRentText by remember { mutableStateOf("18000") }
    var rentDueDay by remember { mutableStateOf("5th") }
    var depositText by remember { mutableStateOf("36000") }
    var maintenanceIncluded by remember { mutableStateOf(false) }
    var lockInMonthsText by remember { mutableStateOf("0") }
    var annualEscalationText by remember { mutableStateOf("5") }
    var lateInterestText by remember { mutableStateOf("1.5") }
    var additionalClauses by remember { mutableStateOf("") }

    // 4. Landlord Details
    var landlordPartyType by remember { mutableStateOf("Individual") }
    var landlordName by remember { mutableStateOf("") }
    var landlordIdType by remember { mutableStateOf("Aadhaar") }
    var landlordIdNumber by remember { mutableStateOf("") }
    var landlordAddress by remember { mutableStateOf("") }
    var showCoLandlord by remember { mutableStateOf(false) }
    var coLandlordName by remember { mutableStateOf("") }

    // 5. Tenant Details
    var tenantPartyType by remember { mutableStateOf("Individual") }
    var tenantName by remember { mutableStateOf("") }
    var tenantIdType by remember { mutableStateOf("Aadhaar") }
    var tenantIdNumber by remember { mutableStateOf("") }
    var tenantAddress by remember { mutableStateOf("") }
    var showCoTenant by remember { mutableStateOf(false) }
    var coTenantName by remember { mutableStateOf("") }

    // Contact & Preview
    val context = androidx.compose.ui.platform.LocalContext.current
    var phone by remember { mutableStateOf(defaultPhone) }
    var paymentMode by remember { mutableStateOf("Bank Transfer / UPI") }
    var maintenanceAmount by remember { mutableStateOf("") }
    var clauseNoSubletting by remember { mutableStateOf(true) }
    var clausePaintingDeduction by remember { mutableStateOf(true) }
    var clauseNoPets by remember { mutableStateOf(false) }
    var clausePoliceVerification by remember { mutableStateOf(true) }
    var witness1Name by remember { mutableStateOf("") }
    var witness2Name by remember { mutableStateOf("") }
    var attachedRaDoc by remember { mutableStateOf("") }
    var showPreviewDialog by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val raDocPicker = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) attachedRaDoc = extractDisplayName(context, uri)
    }

    val monthlyRent = monthlyRentText.toLongOrNull() ?: 0L
    val deposit = depositText.toLongOrNull() ?: 0L
    val stampDutyAmount = 0L // Excluded per client requirement (varies by state & lease)
    val apiConfigured = adminApiUrl.isNotBlank() || RentAgreementApiClient.hasConfiguredBuildConfigUrl()
    val idTypes = listOf("Aadhaar", "PAN", "Voter ID", "Driving License", "Passport")
    val partyTypes = listOf("Individual", "Company", "Partnership")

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
                subtitle = "₹499 E-Stamp Draft • Delhi NCR, UP & Haryana • Live API",
                accentGradient = listOf(Color(0xFFF0F7FF), Color(0xFFDFEEFF)),
                borderTint = Color(0xFF93C5FD),
                onDismiss = onDismiss
            )

            // API Bridge Status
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
                            "Rent Agreement API Connected — live JSON sync & e-stamp active"
                        } else {
                            "Rent Agreement API Ready — Admin can paste Live API URL in Settings anytime"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // SECTION 1: Agreement Info
            FormSectionBadge(
                step = "1",
                title = "Agreement Details",
                subtitle = "Available across Delhi NCR, Uttar Pradesh & Haryana"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickSheetIconTile(
                    label = "Residential Property",
                    icon = Icons.Rounded.Home,
                    iconTint = LuxuryRoyalBlue,
                    selected = agreementType == "Residential",
                    onClick = { agreementType = "Residential" },
                    modifier = Modifier.weight(1f)
                )
                QuickSheetIconTile(
                    label = "Commercial Property",
                    icon = Icons.Rounded.Business,
                    iconTint = Color(0xFFB45309),
                    selected = agreementType == "Commercial",
                    onClick = { agreementType = "Commercial" },
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                listOf("Delhi NCR", "Uttar Pradesh", "Haryana").forEach { st ->
                    QuickSheetIconTile(
                        label = st,
                        icon = Icons.Rounded.LocationCity,
                        iconTint = LuxuryNavyPrimary,
                        selected = state == st,
                        onClick = {
                            state = st
                            if (st == "Haryana" && city == "Noida") city = "Gurugram"
                            else if (st == "Uttar Pradesh" && city == "Gurugram") city = "Noida"
                            else if (st == "Delhi NCR" && (city == "Gurugram" || city == "Lucknow")) city = "New Delhi"
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = agreementDate,
                    onValueChange = { agreementDate = it.take(24) },
                    label = { Text("Date of Agreement *") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it.take(50) },
                    label = { Text("City *") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(color = Color(0xFFE5ECF6))

            // SECTION 2: Property Details
            FormSectionBadge(
                step = "2",
                title = "Property",
                subtitle = "Where the rented property is located & furnished inventory"
            )
            Text("Property Configuration", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                listOf("1 BHK", "2 BHK", "3 BHK", "Floor / Shop").forEach { cfg ->
                    QuickSheetIconTile(
                        label = cfg,
                        icon = Icons.Rounded.Apartment,
                        iconTint = LuxuryRoyalBlue,
                        selected = propertyConfig == cfg,
                        onClick = { propertyConfig = cfg },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            OutlinedTextField(
                value = propertyAddress,
                onValueChange = { propertyAddress = it.take(240) },
                label = { Text("Property Address *") },
                placeholder = { Text("e.g., Flat 302, Sector 62, Noida 201309") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ra_address_input")
            )
            OutlinedTextField(
                value = furnishedItems,
                onValueChange = { furnishedItems = it.take(300) },
                label = { Text("Furnished Items (Optional — e.g., 2 ACs, Bed, Fridge)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            HorizontalDivider(color = Color(0xFFE5ECF6))

            // SECTION 3: Tenancy & Financial Terms
            FormSectionBadge(
                step = "3",
                title = "Tenancy & Rent Terms",
                subtitle = "1, 3 & 5 yr terms count 1 month less (11 / 35 / 59 mos) to save stamp duty"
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
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = tenancyStartDate,
                    onValueChange = { tenancyStartDate = it.take(24) },
                    label = { Text("Tenancy Start Date *") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = monthlyRentText,
                    onValueChange = { raw -> monthlyRentText = raw.filter { it.isDigit() }.take(7) },
                    label = { Text("Monthly Rent (₹) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = depositText,
                    onValueChange = { raw -> depositText = raw.filter { it.isDigit() }.take(8) },
                    label = { Text("Security Deposit (₹) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = lockInMonthsText,
                    onValueChange = { raw -> lockInMonthsText = raw.filter { it.isDigit() }.take(2) },
                    label = { Text("Lock-in (Months)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Text("Rent Due Day (Each Month)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("1st", "5th", "10th", "15th", "30th").forEach { day ->
                    LuxuryFilterChip(selected = rentDueDay == day, onClick = { rentDueDay = day }, label = day)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = annualEscalationText,
                    onValueChange = { raw -> annualEscalationText = raw.filter { it.isDigit() }.take(2) },
                    label = { Text("Annual Escalation (%)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = lateInterestText,
                    onValueChange = { raw -> lateInterestText = raw.filter { it.isDigit() || it == '.' }.take(4) },
                    label = { Text("Late Interest (% / mo)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            val noticeScrollState = rememberScrollState()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Notice Period for Vacating", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                if (noticeScrollState.maxValue > 0) {
                    val hintText = when {
                        noticeScrollState.value == 0 -> "Swipe →"
                        noticeScrollState.value >= noticeScrollState.maxValue -> "← Swipe"
                        else -> "← Swipe →"
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFFEEF5FF),
                        border = BorderStroke(0.8.dp, LuxuryRoyalBlue.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = hintText,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryRoyalBlue,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(noticeScrollState),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("15 Days", "1 Month", "2 Months", "3 Months").forEach { np ->
                    val selected = noticePeriod == np
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) LuxuryNavyPrimary else Color(0xFFF4F7FC),
                        border = BorderStroke(
                            width = if (selected) 1.3.dp else 1.dp,
                            color = if (selected) LuxuryGold else LuxuryBorderSubtle
                        ),
                        onClick = { noticePeriod = np },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                            Text(
                                text = np,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold,
                                color = if (selected) LuxuryGoldChampagne else LuxuryNavyPrimary,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Society Maintenance Included in Rent?", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                Switch(checked = maintenanceIncluded, onCheckedChange = { maintenanceIncluded = it })
            }
            val paymentScrollState = rememberScrollState()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Payment Mode", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                if (paymentScrollState.maxValue > 0) {
                    val hintText = when {
                        paymentScrollState.value == 0 -> "Swipe →"
                        paymentScrollState.value >= paymentScrollState.maxValue -> "← Swipe"
                        else -> "← Swipe →"
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFFEEF5FF),
                        border = BorderStroke(0.8.dp, LuxuryRoyalBlue.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = hintText,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryRoyalBlue,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(paymentScrollState),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "Bank Transfer / UPI" to "Bank Transfer / UPI",
                    "Account Payee Cheque" to "Payee Cheque",
                    "ECS / Auto-Debit" to "ECS / Auto-Debit"
                ).forEach { (fullValue, displayLabel) ->
                    val selected = paymentMode == fullValue
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) LuxuryNavyPrimary else Color(0xFFF4F7FC),
                        border = BorderStroke(
                            width = if (selected) 1.3.dp else 1.dp,
                            color = if (selected) LuxuryGold else LuxuryBorderSubtle
                        ),
                        onClick = { paymentMode = fullValue },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                            Text(
                                text = displayLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold,
                                color = if (selected) LuxuryGoldChampagne else LuxuryNavyPrimary,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
            OutlinedTextField(
                value = maintenanceAmount,
                onValueChange = { raw -> maintenanceAmount = raw.filter { it.isDigit() }.take(6) },
                label = { Text("Monthly Maintenance ₹ (if separate)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Text("Standard Legal Clauses", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Row(modifier = Modifier.fillMaxWidth().clickable { clauseNoSubletting = !clauseNoSubletting }, verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = clauseNoSubletting, onCheckedChange = { clauseNoSubletting = it })
                Text("No Sub-Letting Restriction", style = MaterialTheme.typography.bodySmall)
            }
            Row(modifier = Modifier.fillMaxWidth().clickable { clausePaintingDeduction = !clausePaintingDeduction }, verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = clausePaintingDeduction, onCheckedChange = { clausePaintingDeduction = it })
                Text("1-Month Painting / Repair Deduction", style = MaterialTheme.typography.bodySmall)
            }
            Row(modifier = Modifier.fillMaxWidth().clickable { clauseNoPets = !clauseNoPets }, verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = clauseNoPets, onCheckedChange = { clauseNoPets = it })
                Text("No Pets Allowed", style = MaterialTheme.typography.bodySmall)
            }
            Row(modifier = Modifier.fillMaxWidth().clickable { clausePoliceVerification = !clausePoliceVerification }, verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = clausePoliceVerification, onCheckedChange = { clausePoliceVerification = it })
                Text("Mandatory Police Verification (UPCop / Delhi Police)", style = MaterialTheme.typography.bodySmall)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = witness1Name,
                    onValueChange = { witness1Name = it.take(60) },
                    label = { Text("Witness 1 Name") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = witness2Name,
                    onValueChange = { witness2Name = it.take(60) },
                    label = { Text("Witness 2 Name") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = additionalClauses,
                    onValueChange = { additionalClauses = it.take(300) },
                    label = { Text("Additional Clauses (Optional)") },
                    placeholder = { Text("Parking slot, lock-in exceptions...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = { raDocPicker.launch(arrayOf("application/pdf", "image/*")) },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(52.dp).testTag("ra_upload_doc_btn")
                ) {
                    Text(if (attachedRaDoc.isBlank()) "Attach ID" else "Added", fontWeight = FontWeight.Bold)
                }
            }
            if (attachedRaDoc.isNotBlank()) {
                Text("Attached: $attachedRaDoc", style = MaterialTheme.typography.labelSmall, color = VakilEmerald, fontWeight = FontWeight.SemiBold)
            }

            HorizontalDivider(color = Color(0xFFE5ECF6))

            // SECTION 4: Landlord Details
            FormSectionBadge(
                step = "4",
                title = "Landlord (Owner) Details",
                subtitle = "Legal owner / lessor executing the agreement"
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                partyTypes.forEach { pt ->
                    LuxuryFilterChip(selected = landlordPartyType == pt, onClick = { landlordPartyType = pt }, label = pt)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = landlordName,
                    onValueChange = { landlordName = it.take(80) },
                    label = { Text("Landlord Name *") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ra_landlord_input")
                )
                OutlinedTextField(
                    value = landlordIdNumber,
                    onValueChange = { landlordIdNumber = it.uppercase().take(24) },
                    label = { Text("$landlordIdType No. *") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = landlordAddress,
                onValueChange = { landlordAddress = it.take(200) },
                label = { Text("Landlord Current Address *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            TextButton(onClick = { showCoLandlord = !showCoLandlord }) {
                Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (showCoLandlord) "Remove Co-Landlord" else "+ Add Co-Landlord (Optional)")
            }
            if (showCoLandlord) {
                OutlinedTextField(
                    value = coLandlordName,
                    onValueChange = { coLandlordName = it.take(80) },
                    label = { Text("Co-Landlord Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            HorizontalDivider(color = Color(0xFFE5ECF6))

            // SECTION 5: Tenant Details
            FormSectionBadge(
                step = "5",
                title = "Tenant Details",
                subtitle = "Lessee / occupant signing the agreement"
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                partyTypes.forEach { pt ->
                    LuxuryFilterChip(selected = tenantPartyType == pt, onClick = { tenantPartyType = pt }, label = pt)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = tenantName,
                    onValueChange = { tenantName = it.take(80) },
                    label = { Text("Tenant Name *") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ra_tenant_input")
                )
                OutlinedTextField(
                    value = tenantIdNumber,
                    onValueChange = { tenantIdNumber = it.uppercase().take(24) },
                    label = { Text("$tenantIdType No. *") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = tenantAddress,
                onValueChange = { tenantAddress = it.take(200) },
                label = { Text("Tenant Current Address *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            TextButton(onClick = { showCoTenant = !showCoTenant }) {
                Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (showCoTenant) "Remove Co-Tenant" else "+ Add Co-Tenant (Optional)")
            }
            if (showCoTenant) {
                OutlinedTextField(
                    value = coTenantName,
                    onValueChange = { coTenantName = it.take(80) },
                    label = { Text("Co-Tenant Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            OutlinedTextField(
                value = phone,
                onValueChange = { raw -> phone = raw.filter { it.isDigit() || it == '+' || it == ' ' }.take(20) },
                label = { Text("WhatsApp / Mobile Number for Delivery *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ra_phone_input")
            )

            // Fee Summary Banner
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
                            text = "Total Lease Value: ${formatInr(totalLeaseValue)} ($tenureMonths Mos)",
                            style = MaterialTheme.typography.labelSmall,
                            color = VakilGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Drafting ${formatInr(serviceFeeInr)} • Stamp Duty excluded (varies by state & lease)",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White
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

            // Preview + Proceed to Pay Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { showPreviewDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.2.dp, LuxuryRoyalBlue),
                    modifier = Modifier
                        .height(54.dp)
                        .testTag("ra_preview_button")
                ) {
                    Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Preview", fontWeight = FontWeight.Bold, color = LuxuryRoyalBlue)
                }

                Button(
                    onClick = {
                        when {
                            propertyAddress.trim().isEmpty() ->
                                errorText = "Enter the complete rented property address."
                            monthlyRent <= 0L ->
                                errorText = "Enter a valid monthly rent."
                            landlordName.trim().isEmpty() || landlordIdNumber.trim().isEmpty() || landlordAddress.trim().isEmpty() ->
                                errorText = "Complete Landlord Name, ID Number, and Address."
                            tenantName.trim().isEmpty() || tenantIdNumber.trim().isEmpty() || tenantAddress.trim().isEmpty() ->
                                errorText = "Complete Tenant Name, ID Number, and Address."
                            phone.count { it.isDigit() } < 8 ->
                                errorText = "Enter a valid mobile number."
                            else -> {
                                errorText = null
                                val combinedClauses = buildString {
                                    append("Property: $propertyConfig | Notice Period: $noticePeriod | Payment: $paymentMode")
                                    if (maintenanceAmount.isNotBlank()) append(" | Maint: ₹$maintenanceAmount/mo")
                                    val stdClauses = listOfNotNull(
                                        "No Sub-letting".takeIf { clauseNoSubletting },
                                        "Painting Deduction".takeIf { clausePaintingDeduction },
                                        "No Pets".takeIf { clauseNoPets },
                                        "Police Verification".takeIf { clausePoliceVerification }
                                    )
                                    if (stdClauses.isNotEmpty()) append(" | Clauses: ${stdClauses.joinToString(", ")}")
                                    if (witness1Name.isNotBlank() || witness2Name.isNotBlank()) {
                                        append(" | Witnesses: ${listOf(witness1Name, witness2Name).filter { it.isNotBlank() }.joinToString(", ")}")
                                    }
                                    if (attachedRaDoc.isNotBlank()) append(" | Doc: $attachedRaDoc")
                                    if (additionalClauses.isNotBlank()) append(" | ${additionalClauses.trim()}")
                                }
                                val apiReq = RentAgreementApiRequest(
                                    landlordName = landlordName.trim(),
                                    tenantName = tenantName.trim(),
                                    propertyAddress = propertyAddress.trim(),
                                    city = city.trim(),
                                    state = state,
                                    monthlyRentInr = monthlyRent,
                                    securityDepositInr = deposit,
                                    tenureMonths = tenureMonths,
                                    stampDutyInr = stampDutyAmount,
                                    referenceCode = "",
                                    phone = phone.trim(),
                                    agreementType = agreementType,
                                    agreementDate = agreementDate.trim(),
                                    tenancyStartDate = tenancyStartDate.trim(),
                                    furnishedItems = furnishedItems.trim(),
                                    rentDueDay = rentDueDay,
                                    maintenanceIncluded = maintenanceIncluded,
                                    lockInMonths = lockInMonthsText.toIntOrNull() ?: 0,
                                    annualEscalationPct = annualEscalationText.trim().ifBlank { "5" },
                                    lateInterestPct = lateInterestText.trim(),
                                    additionalClauses = combinedClauses,
                                    landlordPartyType = landlordPartyType,
                                    landlordIdType = landlordIdType,
                                    landlordIdNumber = landlordIdNumber.trim(),
                                    landlordAddress = landlordAddress.trim(),
                                    coLandlordName = if (showCoLandlord) coLandlordName.trim() else "",
                                    tenantPartyType = tenantPartyType,
                                    tenantIdType = tenantIdType,
                                    tenantIdNumber = tenantIdNumber.trim(),
                                    tenantAddress = tenantAddress.trim(),
                                    coTenantName = if (showCoTenant) coTenantName.trim() else ""
                                )
                                onSubmit(
                                    landlordName.trim(),
                                    tenantName.trim(),
                                    propertyAddress.trim(),
                                    city.trim(),
                                    state,
                                    monthlyRent,
                                    deposit,
                                    tenureMonths,
                                    stampDutyAmount,
                                    phone.trim(),
                                    serviceFeeInr,
                                    apiReq
                                )
                            }
                        }
                    },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = VakilGold, contentColor = VakilOnGold),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .testTag("ra_submit_button")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = VakilOnGold, strokeWidth = 2.dp)
                    } else {
                        Text("Pay ${formatInr(serviceFeeInr)} • Generate", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }

            if (onOpenEsahayakStamp != null) {
                OutlinedButton(
                    onClick = { onOpenEsahayakStamp(landlordName.trim(), tenantName.trim(), phone.trim(), state) },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.2.dp, LuxuryRoyalBlue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("ra_order_estamp_button")
                ) {
                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp), tint = LuxuryRoyalBlue)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Order Official e-Stamp Certificate", fontWeight = FontWeight.Bold, color = LuxuryRoyalBlue)
                }
            }
        }
    }

    if (showPreviewDialog) {
        AlertDialog(
            onDismissRequest = { showPreviewDialog = false },
            containerColor = Color.White,
            title = {
                Text("Rent Agreement Draft Preview", fontWeight = FontWeight.ExtraBold, color = LuxuryNavyPrimary)
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "$agreementType • $propertyConfig ($tenureMonths Months)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = LuxuryRoyalBlue
                    )
                    Text("Date: $agreementDate | Start: $tenancyStartDate | Location: $city, $state", style = MaterialTheme.typography.bodySmall)
                    Text("Property: ${propertyAddress.ifBlank { "(Not entered yet)" }}", style = MaterialTheme.typography.bodySmall)
                    if (furnishedItems.isNotBlank()) {
                        Text("Furnished Items: $furnishedItems", style = MaterialTheme.typography.bodySmall)
                    }
                    HorizontalDivider(color = Color(0xFFE5ECF6))
                    Text(
                        text = "Monthly Rent: ${formatInr(monthlyRent)} (Due $rentDueDay) • Security Deposit: ${formatInr(deposit)}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Notice: $noticePeriod • Maintenance: ${if (maintenanceIncluded) "Included" else "Excluded"} • Lock-in: ${lockInMonthsText}m • Escalation: $annualEscalationText%/yr",
                        style = MaterialTheme.typography.labelSmall
                    )
                    HorizontalDivider(color = Color(0xFFE5ECF6))
                    Text(
                        text = "Landlord ($landlordPartyType): ${landlordName.ifBlank { "—" }} | $landlordIdType: ${landlordIdNumber.ifBlank { "—" }}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text("Address: ${landlordAddress.ifBlank { "—" }}", style = MaterialTheme.typography.labelSmall)
                    if (showCoLandlord && coLandlordName.isNotBlank()) {
                        Text("Co-Landlord: $coLandlordName", style = MaterialTheme.typography.labelSmall)
                    }
                    Text(
                        text = "Tenant ($tenantPartyType): ${tenantName.ifBlank { "—" }} | $tenantIdType: ${tenantIdNumber.ifBlank { "—" }}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text("Address: ${tenantAddress.ifBlank { "—" }}", style = MaterialTheme.typography.labelSmall)
                    if (showCoTenant && coTenantName.isNotBlank()) {
                        Text("Co-Tenant: $coTenantName", style = MaterialTheme.typography.labelSmall)
                    }
                    if (additionalClauses.isNotBlank()) {
                        HorizontalDivider(color = Color(0xFFE5ECF6))
                        Text("Clauses: $additionalClauses", style = MaterialTheme.typography.labelSmall)
                    }
                    Text(
                        text = "Fee: ${formatInr(serviceFeeInr)} (Stamp Duty excluded, charged at actuals)",
                        style = MaterialTheme.typography.labelSmall,
                        color = VakilEmerald,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showPreviewDialog = false }) {
                    Text("Close Preview", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun VehicleChallanSheet(
    startingPriceInr: Long,
    defaultName: String,
    defaultPhone: String,
    isBusy: Boolean,
    verifiedTicketAdvocates: List<com.example.data.ProfessionalProfileEntity> = emptyList(),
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
    val context = androidx.compose.ui.platform.LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var vehicleNumber by remember { mutableStateOf("") }
    var challanNumber by remember { mutableStateOf("") }
    var chassisLast5 by remember { mutableStateOf("") }
    var engineLast5 by remember { mutableStateOf("") }
    var smsAlertsEnabled by remember { mutableStateOf(true) }
    var challanType by remember { mutableStateOf("Court / Lok Adalat Settlement") }
    var estimatedFineText by remember { mutableStateOf("2000") }
    var applicantName by remember { mutableStateOf(defaultName) }
    var state by remember { mutableStateOf("Delhi Traffic Police") }
    var phone by remember { mutableStateOf(defaultPhone) }
    var callbackSlot by remember { mutableStateOf("10 AM - 12 PM") }
    var uploadedChallanDoc by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }
    var selectedAdvocateCard by remember { mutableStateOf<AdvocateVisitingCardData?>(null) }

    val challanPdfPicker = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            uploadedChallanDoc = extractDisplayName(context, uri)
        }
    }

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
                .padding(horizontal = 16.dp)
                .navigationBarsPadding()
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LuxurySheetHeaderCard(
                stickerRes = R.drawable.img_sticker_vehicle_challan,
                title = "Vehicle / Court Challan",
                subtitle = "E-Court & Lok Adalat ₹299 • Virtual Court & RC/DL ₹499+",
                accentGradient = listOf(Color(0xFFEEFDF6), Color(0xFFD2F9E6)),
                borderTint = Color(0xFF6EE7B7),
                onDismiss = onDismiss
            )

            // 1 Line mein 3 concise Challan Service Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                listOf(
                    "Court / Lok Adalat Settlement" to "Lok Adalat",
                    "Virtual Court Notice Disposal" to "Virtual Court",
                    "RC / DL Seizure Release" to "RC/DL Release"
                ).forEach { (fullValue, shortLabel) ->
                    val selected = challanType == fullValue
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) LuxuryNavyPrimary else Color(0xFFF4F7FC),
                        border = BorderStroke(
                            width = if (selected) 1.4.dp else 1.dp,
                            color = if (selected) LuxuryGold else LuxuryBorderSubtle
                        ),
                        onClick = { challanType = fullValue },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("challan_type_${shortLabel.lowercase().replace(Regex("[^a-z0-9]"), "_")}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        ) {
                            Text(
                                text = shortLabel,
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold,
                                color = if (selected) LuxuryGoldChampagne else LuxuryNavyPrimary,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = vehicleNumber,
                    onValueChange = { vehicleNumber = it.uppercase().filter { ch -> ch.isLetterOrDigit() }.take(14) },
                    label = { Text("Vehicle No. *") },
                    placeholder = { Text("DL01AB1234") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ch_vehicle_input")
                )
                OutlinedTextField(
                    value = challanNumber,
                    onValueChange = { challanNumber = it.uppercase().take(24) },
                    label = { Text("Challan No.") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = applicantName,
                    onValueChange = { applicantName = it.take(80) },
                    label = { Text("Owner Name *") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1.25f)
                        .testTag("ch_applicant_input")
                )
                OutlinedTextField(
                    value = estimatedFineText,
                    onValueChange = { raw -> estimatedFineText = raw.filter { it.isDigit() }.take(6) },
                    label = { Text("Fine (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(0.75f)
                )
            }

            OutlinedTextField(
                value = phone,
                onValueChange = { raw -> phone = raw.filter { it.isDigit() || it == '+' || it == ' ' }.take(20) },
                label = { Text("Mobile Number (WhatsApp Receipt) *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ch_phone_input")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = chassisLast5,
                    onValueChange = { chassisLast5 = it.uppercase().filter { ch -> ch.isLetterOrDigit() }.take(5) },
                    label = { Text("Chassis Last 5 (Opt)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = engineLast5,
                    onValueChange = { engineLast5 = it.uppercase().filter { ch -> ch.isLetterOrDigit() }.take(5) },
                    label = { Text("Engine Last 5 (Opt)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth().clickable { smsAlertsEnabled = !smsAlertsEnabled },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "SMS & WhatsApp reminders for Lok Adalat & hearings",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = LuxuryNavyPrimary,
                    modifier = Modifier.weight(1f)
                )
                Switch(checked = smsAlertsEnabled, onCheckedChange = { smsAlertsEnabled = it })
            }

            Text("Traffic Police Zone / Jurisdiction", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = LuxuryNavyObsidian)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("Noida / GBN", "Ghaziabad", "Delhi Traffic Police").forEach { st ->
                    val selected = state == st
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) LuxuryNavyPrimary else Color(0xFFF4F7FC),
                        border = BorderStroke(
                            width = if (selected) 1.3.dp else 1.dp,
                            color = if (selected) LuxuryGold else LuxuryBorderSubtle
                        ),
                        onClick = { state = st },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                            Text(
                                text = st,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold,
                                color = if (selected) LuxuryGoldChampagne else LuxuryNavyPrimary,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            Text("Preferred Callback Slot", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = LuxuryNavyObsidian)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("10 AM - 12 PM", "12 - 2 PM", "2 - 4 PM").forEach { slot ->
                    LuxuryFilterChip(selected = callbackSlot == slot, onClick = { callbackSlot = slot }, label = slot)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it.take(240) },
                    label = { Text("Notice Notes (Optional)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = { challanPdfPicker.launch(arrayOf("application/pdf", "image/*")) },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("ch_upload_pdf_button")
                ) {
                    Text(if (uploadedChallanDoc.isBlank()) "Upload Challan PDF" else "PDF Added", fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
            if (uploadedChallanDoc.isNotBlank()) {
                Text(
                    text = "Attached: $uploadedChallanDoc",
                    style = MaterialTheme.typography.labelSmall,
                    color = VakilEmerald,
                    fontWeight = FontWeight.SemiBold
                )
            }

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
                            val fullNotes = buildString {
                                append("Slot: $callbackSlot")
                                if (chassisLast5.isNotBlank()) append(" | Chassis: $chassisLast5")
                                if (engineLast5.isNotBlank()) append(" | Engine: $engineLast5")
                                append(" | Alerts: ${if (smsAlertsEnabled) "ON" else "OFF"}")
                                if (uploadedChallanDoc.isNotBlank()) append(" | Doc: $uploadedChallanDoc")
                                if (notes.isNotBlank()) append(" | ${notes.trim()}")
                            }
                            onSubmit(
                                vehicleNumber,
                                challanNumber.ifBlank { null },
                                challanType,
                                estimatedFineText.toLongOrNull() ?: 0L,
                                applicantName,
                                state,
                                phone,
                                fullNotes,
                                serviceFee
                            )
                        }
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = VakilGold, contentColor = VakilOnGold),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("ch_submit_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), color = VakilOnGold, strokeWidth = 2.dp)
                } else {
                    Text("Hire Legal Assistant • $feeLabel", fontWeight = FontWeight.ExtraBold)
                }
            }

            OfficialPortalLinksBlock(
                title = "Official Traffic & Challan Portals",
                portals = listOf(
                    OfficialPortalLink("Parivahan e-Challan", "Check RC & Pending Challans", "https://echallan.parivahan.gov.in"),
                    OfficialPortalLink("Virtual Courts", "Online Traffic Court Settlement", "https://vcourts.gov.in")
                )
            )

            // Pay Challan Yourself moved to bottom
            OutlinedButton(
                onClick = {
                    runCatching {
                        context.startActivity(
                            android.content.Intent(
                                android.content.Intent.ACTION_VIEW,
                                android.net.Uri.parse("https://qr.challanpay.in/qr/RSP2857500DDIO")
                            )
                        )
                    }
                },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.2.dp, VakilEmerald),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("pay_challan_yourself_button")
            ) {
                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = VakilEmerald, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Pay Challan Yourself", fontWeight = FontWeight.ExtraBold, color = VakilEmerald)
            }
        }
    }

    selectedAdvocateCard?.let { cardData ->
        AdvocateVisitingCardSheet(
            card = cardData,
            onDismiss = { selectedAdvocateCard = null }
        )
    }
}

@Composable
private fun QuickSheetIconTile(
    label: String,
    icon: ImageVector,
    iconTint: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) LuxuryNavyPrimary else Color.White,
        border = BorderStroke(
            width = if (selected) 1.3.dp else 1.dp,
            color = if (selected) LuxuryGold else LuxuryBorderSubtle
        ),
        shadowElevation = if (selected) 3.dp else 1.dp,
        onClick = onClick,
        modifier = modifier
            .height(60.dp)
            .testTag("quick_tile_${label.lowercase().replace(Regex("[^a-z0-9]"), "_")}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (selected) LuxuryGold.copy(alpha = 0.22f)
                        else iconTint.copy(alpha = 0.11f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (selected) Color(0xFFFFD54F) else iconTint,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold,
                color = if (selected) LuxuryGoldChampagne else LuxuryNavyPrimary,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}
