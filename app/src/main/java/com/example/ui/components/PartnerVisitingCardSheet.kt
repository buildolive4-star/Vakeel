package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ActiveSession
import com.example.data.VisitingCardEntity
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.LuxuryBorderSubtle
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryGoldChampagne
import com.example.ui.theme.LuxuryNavyObsidian
import com.example.ui.theme.LuxuryNavyPrimary
import com.example.ui.theme.LuxuryNavySecondary
import com.example.ui.theme.VakilCrimson
import com.example.ui.theme.VakilGold
import com.example.ui.theme.VakilOnGold

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PartnerVisitingCardSheet(
    cards: List<VisitingCardEntity>,
    activeSession: ActiveSession?,
    isBusy: Boolean,
    onSaveCard: (
        id: String?,
        fullName: String,
        designation: String,
        enrollmentNumber: String,
        barCouncilOrFirm: String,
        practiceAreas: String,
        experienceYears: Int,
        cityCourt: String,
        chamberAddress: String,
        phone: String,
        whatsapp: String,
        email: String,
        websiteOrPortal: String,
        photoPath: String,
        onDone: (VisitingCardEntity) -> Unit
    ) -> Unit,
    onDeleteCard: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember { mutableIntStateOf(if (cards.isEmpty()) 1 else 0) }
    var editingId by remember { mutableStateOf<String?>(null) }
    var previewCard by remember { mutableStateOf<AdvocateVisitingCardData?>(null) }

    var fullName by remember { mutableStateOf(activeSession?.displayName?.takeIf { it != "Guest" }.orEmpty()) }
    var designation by remember { mutableStateOf("ADVOCATE & LEGAL CONSULTANT") }
    var enrollmentNumber by remember { mutableStateOf("") }
    var barCouncilOrFirm by remember { mutableStateOf("") }
    var practiceAreas by remember { mutableStateOf("Civil, Criminal, Property & Family") }
    var experienceYears by remember { mutableStateOf("5") }
    var cityCourt by remember { mutableStateOf("District & High Court") }
    var chamberAddress by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf(activeSession?.phone.orEmpty()) }
    var whatsapp by remember { mutableStateOf(activeSession?.phone.orEmpty()) }
    var email by remember { mutableStateOf(activeSession?.email.orEmpty()) }
    var websiteOrPortal by remember { mutableStateOf("") }
    var photoPath by remember { mutableStateOf("") }
    var formError by remember { mutableStateOf<String?>(null) }

    val loadIntoForm: (VisitingCardEntity?) -> Unit = { existing ->
        editingId = existing?.id
        fullName = existing?.fullName ?: activeSession?.displayName?.takeIf { it != "Guest" }.orEmpty()
        designation = existing?.designation ?: "ADVOCATE & LEGAL CONSULTANT"
        enrollmentNumber = existing?.enrollmentNumber.orEmpty()
        barCouncilOrFirm = existing?.barCouncilOrFirm.orEmpty()
        practiceAreas = existing?.practiceAreas ?: "Civil, Criminal, Property & Family"
        experienceYears = (existing?.experienceYears ?: 5).toString()
        cityCourt = existing?.cityCourt ?: "District & High Court"
        chamberAddress = existing?.chamberAddress.orEmpty()
        phone = existing?.phone ?: activeSession?.phone.orEmpty()
        whatsapp = existing?.whatsapp ?: activeSession?.phone.orEmpty()
        email = existing?.email ?: activeSession?.email.orEmpty()
        websiteOrPortal = existing?.websiteOrPortal.orEmpty()
        photoPath = existing?.photoPath.orEmpty()
        formError = null
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            copyImageUriToInternalStorage(context, uri, prefix = "vcard")?.let { saved ->
                photoPath = saved
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .testTag("partner_visiting_card_sheet")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(LuxuryNavyObsidian, LuxuryNavyPrimary)))
                    .padding(horizontal = 18.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Badge,
                            contentDescription = "VakeelDesk Legal Partner",
                            tint = LuxuryGold,
                            modifier = Modifier.size(26.dp)
                        )
                        Column {
                            Text(
                                text = "VakeelDesk Legal Partner",
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = FrauncesFontFamily),
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Create & share your card image with clients",
                                style = MaterialTheme.typography.labelSmall,
                                color = LuxuryGoldChampagne
                            )
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("partner_vcard_close")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                    }
                }
            }

            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Saved Cards (${cards.size})", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Text(
                            text = if (editingId == null) "Create Card" else "Edit Card",
                            fontWeight = FontWeight.Bold
                        )
                    }
                )
            }

            if (selectedTab == 0) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            loadIntoForm(null)
                            selectedTab = 1
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = VakilGold, contentColor = VakilOnGold),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("partner_vcard_create_new_btn")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Create New Visiting Card", fontWeight = FontWeight.ExtraBold)
                    }

                    if (cards.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFFF8FAFC),
                            border = BorderStroke(1.dp, LuxuryBorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "No visiting cards created yet",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = LuxuryNavyObsidian
                                )
                                Text(
                                    text = "Create your own Advocate / CA / CS visiting card once and share it anytime via WhatsApp or Share Sheet.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LuxuryNavySecondary.copy(alpha = 0.78f)
                                )
                            }
                        }
                    } else {
                        cards.forEach { card ->
                            val cardData = remember(card) { card.toVisitingCardData() }
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = Color(0xFFFDFBF6),
                                border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.45f)),
                                shadowElevation = 2.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        UploadedPhotoAvatar(
                                            photoPath = card.photoPath,
                                            fallbackMonogram = card.fullName.take(2).uppercase().ifBlank { "VD" },
                                            size = 48.dp,
                                            cornerRadius = 12.dp
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = card.fullName,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = LuxuryNavyObsidian,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (card.isVerified) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Verified,
                                                        contentDescription = "Verified",
                                                        tint = LuxuryGold,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = card.designation,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFFB45309),
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = listOfNotNull(
                                                    card.enrollmentNumber.takeIf { it.isNotBlank() },
                                                    card.cityCourt.takeIf { it.isNotBlank() }
                                                ).joinToString(" • ").ifBlank { card.practiceAreas },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = LuxuryNavySecondary.copy(alpha = 0.78f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = { previewCard = cardData },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                        ) {
                                            Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(15.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("View", fontSize = 11.sp, maxLines = 1)
                                        }
                                        Button(
                                            onClick = { shareVisitingCardImage(context, cardData, preferWhatsApp = true) },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D)),
                                            modifier = Modifier
                                                .weight(1.25f)
                                                .height(48.dp)
                                        ) {
                                            Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(15.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("WhatsApp", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                        }
                                        OutlinedButton(
                                            onClick = { shareVisitingCardImage(context, cardData, preferWhatsApp = false) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                        ) {
                                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(15.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Share", fontSize = 11.sp, maxLines = 1)
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        TextButton(
                                            onClick = {
                                                loadIntoForm(card)
                                                selectedTab = 1
                                            },
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Icon(Icons.Rounded.Edit, contentDescription = "Edit Card", modifier = Modifier.size(15.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Edit")
                                        }
                                        TextButton(
                                            onClick = { onDeleteCard(card.id) },
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Icon(Icons.Rounded.Delete, contentDescription = "Delete Card", tint = VakilCrimson, modifier = Modifier.size(15.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Delete", color = VakilCrimson)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        UploadedPhotoAvatar(
                            photoPath = photoPath,
                            fallbackMonogram = fullName.trim().take(2).uppercase().ifBlank { "VD" },
                            size = 56.dp,
                            cornerRadius = 14.dp
                        )
                        OutlinedButton(
                            onClick = {
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (photoPath.isBlank()) "Upload Photo / Logo" else "Change Photo")
                        }
                        if (photoPath.isNotBlank()) {
                            TextButton(onClick = { photoPath = "" }, modifier = Modifier.height(48.dp)) {
                                Text("Clear", color = VakilCrimson)
                            }
                        }
                    }

                    Text("Role / Designation", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            "ADVOCATE & LEGAL CONSULTANT",
                            "CHARTERED ACCOUNTANT (CA)",
                            "COMPANY SECRETARY (CS)",
                            "IP & TRADEMARK ATTORNEY"
                        ).forEach { preset ->
                            FilterChip(
                                selected = designation == preset,
                                onClick = { designation = preset },
                                label = { Text(preset.substringBefore(" &").substringBefore(" ("), fontSize = 11.sp) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it; formError = null },
                        label = { Text("Full Name (e.g. Adv. Rajesh Verma) *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("vcard_input_name")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = enrollmentNumber,
                            onValueChange = { enrollmentNumber = it },
                            label = { Text("Bar / ICAI / ICSI No.") },
                            singleLine = true,
                            modifier = Modifier.weight(1.2f)
                        )
                        OutlinedTextField(
                            value = experienceYears,
                            onValueChange = { experienceYears = it.filter(Char::isDigit).take(2) },
                            label = { Text("Exp (Yrs)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(0.7f)
                        )
                    }
                    OutlinedTextField(
                        value = barCouncilOrFirm,
                        onValueChange = { barCouncilOrFirm = it },
                        label = { Text("Bar Council / Law Firm / Chamber Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = practiceAreas,
                        onValueChange = { practiceAreas = it },
                        label = { Text("Practice Areas / Services") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = cityCourt,
                        onValueChange = { cityCourt = it },
                        label = { Text("Primary Court & City") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = chamberAddress,
                        onValueChange = { chamberAddress = it },
                        label = { Text("Chamber / Office Address") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Phone Number") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = whatsapp,
                            onValueChange = { whatsapp = it },
                            label = { Text("WhatsApp No.") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = websiteOrPortal,
                            onValueChange = { websiteOrPortal = it },
                            label = { Text("Website (Optional)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (formError != null) {
                        Text(formError!!, color = VakilCrimson, style = MaterialTheme.typography.labelSmall)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (fullName.trim().isEmpty()) {
                                    formError = "Enter your full name to preview card."
                                } else {
                                    previewCard = AdvocateVisitingCardData(
                                        name = fullName.trim(),
                                        titleSubtitle = designation,
                                        courtLocation = cityCourt.ifBlank { "India" },
                                        enrollmentNumber = enrollmentNumber.ifBlank { barCouncilOrFirm.ifBlank { "VakeelDesk Partner" } },
                                        chamberAddress = listOfNotNull(
                                            chamberAddress.takeIf { it.isNotBlank() },
                                            practiceAreas.takeIf { it.isNotBlank() }
                                        ).joinToString(" • ").ifBlank { "Registered Practice" },
                                        phone = phone.ifBlank { whatsapp },
                                        email = email,
                                        practiceArea = practiceAreas,
                                        experienceLabel = "${experienceYears.toIntOrNull() ?: 5}+ yrs experience",
                                        isVerified = false,
                                        photoPath = photoPath
                                    )
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Preview", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                if (fullName.trim().isEmpty()) {
                                    formError = "Partner full name is required."
                                    return@Button
                                }
                                onSaveCard(
                                    editingId,
                                    fullName,
                                    designation,
                                    enrollmentNumber,
                                    barCouncilOrFirm,
                                    practiceAreas,
                                    experienceYears.toIntOrNull() ?: 5,
                                    cityCourt,
                                    chamberAddress,
                                    phone,
                                    whatsapp,
                                    email,
                                    websiteOrPortal,
                                    photoPath
                                ) { saved ->
                                    editingId = saved.id
                                    selectedTab = 0
                                    previewCard = saved.toVisitingCardData()
                                }
                            },
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = VakilGold, contentColor = VakilOnGold),
                            modifier = Modifier
                                .weight(1.3f)
                                .height(48.dp)
                                .testTag("partner_vcard_save_btn")
                        ) {
                            Text(if (isBusy) "Saving..." else "Save & Share", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
    }

    previewCard?.let { cardData ->
        AdvocateVisitingCardSheet(
            card = cardData,
            onBookCallback = null,
            onDismiss = { previewCard = null }
        )
    }
}
