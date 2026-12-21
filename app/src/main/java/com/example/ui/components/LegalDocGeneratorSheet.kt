package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.LuxuryBackground
import com.example.ui.theme.LuxuryBorderSubtle
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryGoldChampagne
import com.example.ui.theme.LuxuryGoldDeep
import com.example.ui.theme.LuxuryNavyObsidian
import com.example.ui.theme.LuxuryNavyPrimary
import com.example.ui.theme.LuxuryNavyRoyal
import com.example.ui.theme.LuxuryNavySecondary
import com.example.ui.theme.LuxuryRoyalBlue
import com.example.ui.theme.VakilCrimson
import com.example.ui.theme.VakilCrimsonSoft
import com.example.ui.theme.VakilOnGold
import com.example.viewmodel.AiDocDraftUiState

enum class LegalDocTemplateType(
    val title: String,
    val partyOneLabel: String,
    val partyTwoLabel: String,
    val amountLabel: String,
    val defaultTermsHint: String
) {
    RENT_AGREEMENT(
        title = "Rent Agreement",
        partyOneLabel = "Landlord / Owner Full Name *",
        partyTwoLabel = "Tenant Full Name *",
        amountLabel = "Monthly Rent & Deposit (e.g., ₹18,000/mo, Deposit ₹36,000, 11 mos)",
        defaultTermsHint = "Property address, notice period (1 month), electricity/water charges..."
    ),
    AFFIDAVIT(
        title = "Affidavit",
        partyOneLabel = "Deponent Full Name (S/o, D/o, W/o) *",
        partyTwoLabel = "Authority / Department (Optional)",
        amountLabel = "Age & Occupation (e.g., 30 yrs, Self-Employed)",
        defaultTermsHint = "Purpose (Name Change, Address Proof, Income, Gap Year, Date of Birth)..."
    ),
    POWER_OF_ATTORNEY(
        title = "Power of Attorney",
        partyOneLabel = "Principal / Executant Name *",
        partyTwoLabel = "Attorney / Agent Full Name *",
        amountLabel = "POA Type (General / Special POA)",
        defaultTermsHint = "Specific powers granted (Property sale/registration, bank, court appearance)..."
    ),
    LEGAL_NOTICE(
        title = "Legal Notice",
        partyOneLabel = "Sender / Client Full Name *",
        partyTwoLabel = "Notice Recipient / Opposite Party *",
        amountLabel = "Claim / Dues Amount (e.g., ₹1,50,000)",
        defaultTermsHint = "Cause of action (Cheque Bounce Sec 138, Recovery, Tenant Eviction, Consumer)..."
    ),
    NDA_AGREEMENT(
        title = "NDA & Other Agreements",
        partyOneLabel = "First Party / Disclosing Entity *",
        partyTwoLabel = "Second Party / Receiving Entity *",
        amountLabel = "Agreement Type & Duration (e.g., Mutual NDA • 2 Years)",
        defaultTermsHint = "Confidential information scope, non-compete/payment terms, jurisdiction..."
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LegalDocGeneratorSheet(
    uiState: AiDocDraftUiState,
    defaultUserName: String,
    onGenerateWithAi: (
        documentType: String,
        language: String,
        partyOne: String,
        partyTwo: String,
        cityState: String,
        amountOrValue: String,
        effectiveDate: String,
        extraTerms: String
    ) -> Unit,
    onSetDirectDraft: (String) -> Unit,
    onConsultAdvocateReview: () -> Unit,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedType by remember { mutableStateOf(LegalDocTemplateType.RENT_AGREEMENT) }
    var docLanguage by remember { mutableStateOf("English") }
    var partyOne by remember { mutableStateOf(defaultUserName) }
    var partyTwo by remember { mutableStateOf("") }
    var cityState by remember { mutableStateOf("New Delhi, Delhi NCR") }
    var amountOrValue by remember { mutableStateOf("") }
    var effectiveDate by remember { mutableStateOf("18 Dec 2026") }
    var extraTerms by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = LuxuryBackground,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .navigationBarsPadding()
                .imePadding()
                .testTag("legal_doc_generator_sheet")
        ) {
            // Sovereign Executive Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(LuxuryNavyObsidian, LuxuryNavyPrimary, LuxuryNavyRoyal)
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(LuxuryGold),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Description,
                                contentDescription = null,
                                tint = VakilOnGold,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Legal Document Generator",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = FrauncesFontFamily,
                                    fontSize = 18.sp
                                ),
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Rent Agreement • Affidavit • POA • Legal Notice • NDA",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = LuxuryGoldChampagne.copy(alpha = 0.90f)
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close document generator", tint = Color.White)
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                // FREE 5,000+ Legal Draft Format Available (English & Hindi Google Drive Bundles)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFFFFBF0),
                    border = BorderStroke(1.2.dp, LuxuryGold.copy(alpha = 0.72f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("free_5000_legal_drafts_card")
                ) {
                    Column(
                        modifier = Modifier.padding(11.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "FREE 5,000+ Legal Draft Formats Available",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryNavyObsidian
                        )
                        Text(
                            text = "Ready-to-edit English & Hindi drafts on Google Drive (Advocate review advised before filing).",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = LuxuryNavySecondary.copy(alpha = 0.8f)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    runCatching {
                                        context.startActivity(
                                            Intent(
                                                Intent.ACTION_VIEW,
                                                Uri.parse("https://drive.google.com/drive/folders/1-RSQqN3O-srYJ1t26pJSjjoPznwecX7T")
                                            )
                                        )
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = LuxuryNavyPrimary, contentColor = LuxuryGold),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("open_english_drafts_drive")
                            ) {
                                Text("English (5100+)", fontWeight = FontWeight.ExtraBold, maxLines = 1, fontSize = 12.sp)
                            }
                            Button(
                                onClick = {
                                    runCatching {
                                        context.startActivity(
                                            Intent(
                                                Intent.ACTION_VIEW,
                                                Uri.parse("https://drive.google.com/drive/folders/1_iNe1zbXlAv5Q2MVomPUNorKbTVk1lSs")
                                            )
                                        )
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = LuxuryGold, contentColor = VakilOnGold),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("open_hindi_drafts_drive")
                            ) {
                                Text("Hindi Drafts", fontWeight = FontWeight.ExtraBold, maxLines = 1, fontSize = 12.sp)
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(
                                        Intent(
                                            Intent.ACTION_VIEW,
                                            Uri.parse("https://drive.google.com/file/d/1sb41Oh0k1yHguVI1qN7M9SBI377D0IOC/view?usp=drivesdk")
                                        )
                                    )
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, LuxuryRoyalBlue.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("open_drafts_master_guide")
                        ) {
                            Text("Open Complete Draft Bundle Guide (PDF)", color = LuxuryRoyalBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }

                // Document Type Pills
                Text(
                    text = "1. Select Document Type",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = LuxuryNavyObsidian
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LegalDocTemplateType.entries.forEach { docType ->
                        val selected = selectedType == docType
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) LuxuryNavyPrimary else Color.White,
                            border = BorderStroke(
                                1.dp,
                                if (selected) LuxuryGold else LuxuryBorderSubtle
                            ),
                            shadowElevation = if (selected) 3.dp else 1.dp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { selectedType = docType }
                                .testTag("doc_type_${docType.name.lowercase()}")
                        ) {
                            Text(
                                text = docType.title,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (selected) LuxuryGoldChampagne else LuxuryNavyPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                // Language Toggle
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Draft Language:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = LuxuryNavySecondary
                    )
                    listOf("English", "Hindi (हिंदी)").forEach { lang ->
                        val selected = docLanguage == lang
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) Color(0xFFFFF8E1) else Color.White,
                            border = BorderStroke(
                                1.dp,
                                if (selected) LuxuryGoldDeep else LuxuryBorderSubtle
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { docLanguage = lang }
                        ) {
                            Text(
                                text = lang,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (selected) VakilOnGold else LuxuryNavySecondary,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // Structured Form Fields
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, LuxuryBorderSubtle),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "2. Enter Document Details",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryNavyPrimary
                        )
                        OutlinedTextField(
                            value = partyOne,
                            onValueChange = { partyOne = it.take(100) },
                            label = { Text(selectedType.partyOneLabel) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("doc_party_one_input")
                        )
                        OutlinedTextField(
                            value = partyTwo,
                            onValueChange = { partyTwo = it.take(100) },
                            label = { Text(selectedType.partyTwoLabel) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("doc_party_two_input")
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = cityState,
                                onValueChange = { cityState = it.take(70) },
                                label = { Text("City & State *") },
                                singleLine = true,
                                modifier = Modifier.weight(1.2f)
                            )
                            OutlinedTextField(
                                value = effectiveDate,
                                onValueChange = { effectiveDate = it.take(30) },
                                label = { Text("Date") },
                                singleLine = true,
                                modifier = Modifier.weight(0.8f)
                            )
                        }
                        OutlinedTextField(
                            value = amountOrValue,
                            onValueChange = { amountOrValue = it.take(120) },
                            label = { Text(selectedType.amountLabel) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = extraTerms,
                            onValueChange = { extraTerms = it.take(400) },
                            label = { Text("Specific Clauses / Property / Facts") },
                            placeholder = { Text(selectedType.defaultTermsHint) },
                            minLines = 2,
                            maxLines = 4,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("doc_extra_terms_input")
                        )

                        if (validationError != null) {
                            Text(
                                text = validationError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = VakilCrimson
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (partyOne.trim().isEmpty()) {
                                        validationError = "Please enter ${selectedType.partyOneLabel.removeSuffix(" *")}."
                                        return@Button
                                    }
                                    if (selectedType != LegalDocTemplateType.AFFIDAVIT && partyTwo.trim().isEmpty()) {
                                        validationError = "Please enter ${selectedType.partyTwoLabel.removeSuffix(" *")}."
                                        return@Button
                                    }
                                    validationError = null
                                    onGenerateWithAi(
                                        selectedType.title,
                                        docLanguage,
                                        partyOne.trim(),
                                        partyTwo.trim(),
                                        cityState.trim().ifEmpty { "New Delhi, India" },
                                        amountOrValue.trim(),
                                        effectiveDate.trim().ifEmpty { "Today" },
                                        extraTerms.trim()
                                    )
                                },
                                enabled = !uiState.isGenerating,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = LuxuryNavyPrimary,
                                    contentColor = LuxuryGold
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1.25f)
                                    .height(50.dp)
                                    .testTag("doc_generate_ai_btn")
                            ) {
                                if (uiState.isGenerating) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = LuxuryGold,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Drafting...", fontWeight = FontWeight.ExtraBold)
                                } else {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(17.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("AI Legal Draft", fontWeight = FontWeight.ExtraBold)
                                }
                            }

                            OutlinedButton(
                                onClick = {
                                    if (partyOne.trim().isEmpty()) {
                                        validationError = "Please enter ${selectedType.partyOneLabel.removeSuffix(" *")}."
                                        return@OutlinedButton
                                    }
                                    validationError = null
                                    onSetDirectDraft(
                                        buildStructuredTemplateDraft(
                                            type = selectedType,
                                            partyOne = partyOne.trim(),
                                            partyTwo = partyTwo.trim().ifEmpty { "[Second Party Name]" },
                                            cityState = cityState.trim().ifEmpty { "New Delhi, India" },
                                            amountOrValue = amountOrValue.trim().ifEmpty { "[As Mutually Agreed]" },
                                            effectiveDate = effectiveDate.trim().ifEmpty { "Today" },
                                            extraTerms = extraTerms.trim()
                                        )
                                    )
                                },
                                enabled = !uiState.isGenerating,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, LuxuryNavyPrimary.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .weight(0.95f)
                                    .height(50.dp)
                                    .testTag("doc_instant_template_btn")
                            ) {
                                Text("Quick Format", fontWeight = FontWeight.Bold, color = LuxuryNavyPrimary)
                            }
                        }
                    }
                }

                if (uiState.errorMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = VakilCrimsonSoft,
                        border = BorderStroke(1.dp, VakilCrimson.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = uiState.errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = VakilCrimson,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                // Generated Document Preview & Export Actions
                if (uiState.generatedText.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White,
                        border = BorderStroke(1.2.dp, LuxuryGoldDeep.copy(alpha = 0.55f)),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("doc_preview_card")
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
                                Text(
                                    text = "Generated ${selectedType.title} Draft",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = LuxuryNavyObsidian
                                )
                                StatusPill(
                                    label = if (uiState.isGenerating) "Streaming..." else "Ready",
                                    statusKey = if (uiState.isGenerating) "GOVT_FILING" else "COMPLETED"
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFFAFBFD),
                                border = BorderStroke(1.dp, LuxuryBorderSubtle),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = uiState.generatedText,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = FontFamily.Serif,
                                        lineHeight = 20.sp
                                    ),
                                    color = LuxuryNavyObsidian,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                        cm?.setPrimaryClip(
                                            ClipData.newPlainText("VakeelDesk ${selectedType.title}", uiState.generatedText)
                                        )
                                        onShowMessage("Document draft copied to clipboard")
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("doc_copy_btn")
                                ) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("Copy", fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = {
                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_SUBJECT, "VakeelDesk Draft — ${selectedType.title}")
                                            putExtra(Intent.EXTRA_TEXT, uiState.generatedText)
                                        }
                                        context.startActivity(Intent.createChooser(shareIntent, "Share Legal Document"))
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = LuxuryGold,
                                        contentColor = VakilOnGold
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("doc_share_btn")
                                ) {
                                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("Share / Export", fontWeight = FontWeight.ExtraBold)
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFEFF6FF),
                                border = BorderStroke(1.dp, LuxuryRoyalBlue.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .luxuryBounceClick { onConsultAdvocateReview() }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.Gavel, contentDescription = null, tint = LuxuryRoyalBlue, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = "Need E-Stamp / Advocate Vetting? Tap to Consult Verified Advocate >",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = LuxuryNavyPrimary
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

private fun buildStructuredTemplateDraft(
    type: LegalDocTemplateType,
    partyOne: String,
    partyTwo: String,
    cityState: String,
    amountOrValue: String,
    effectiveDate: String,
    extraTerms: String
): String {
    val customBlock = if (extraTerms.isNotBlank()) {
        "\nADDITIONAL TERMS & SPECIFIC CLAUSES:\n$extraTerms\n"
    } else ""

    return when (type) {
        LegalDocTemplateType.RENT_AGREEMENT -> """
            RESIDENTIAL / COMMERCIAL RENT AGREEMENT
            
            This Rent Agreement is made and executed at $cityState on $effectiveDate
            
            BETWEEN:
            1. $partyOne (hereinafter referred to as the "LANDLORD / LESSOR", which expression shall include heirs, legal representatives, and assigns) of the FIRST PART;
            
            AND
            2. $partyTwo (hereinafter referred to as the "TENANT / LESSEE") of the SECOND PART.
            
            TERMS & CONDITIONS:
            1. RENT & DEPOSIT: The Tenant agrees to pay rent and security deposit as follows: $amountOrValue. Rent shall be payable in advance on or before the 7th day of each English calendar month.
            2. TENURE & NOTICE: Either party may terminate this Agreement by serving one (1) calendar month prior written notice.
            3. UTILITIES & MAINTENANCE: Electricity, water, and society maintenance charges as per actual meter/bill shall be borne by the Tenant during occupancy.
            4. NO SUBLETTING: The Tenant shall not sublet, assign, or part with possession of the demised premises without prior written consent of the Landlord.
            5. JURISDICTION: Courts at $cityState shall have exclusive jurisdiction.
            $customBlock
            IN WITNESS WHEREOF, the parties have signed this Agreement on $effectiveDate.
            
            LANDLORD: _______________________ ($partyOne)
            TENANT:   _______________________ ($partyTwo)
            
            WITNESS 1: ______________________   WITNESS 2: ______________________
        """.trimIndent()

        LegalDocTemplateType.AFFIDAVIT -> """
            AFFIDAVIT (BEFORE NOTARY PUBLIC / EXECUTIVE MAGISTRATE)
            Place: $cityState | Date: $effectiveDate
            
            I, $partyOne ($amountOrValue), residing at $cityState, do hereby solemnly affirm and declare on oath as under:
            
            1. That I am a citizen of India and competent to swear this Affidavit.
            2. That this Affidavit is being submitted before ${partyTwo.ifBlank { "the Concerned Authority" }}.
            3. That all facts and particulars stated herein are true, accurate, and correct to the best of my personal knowledge and belief.
            $customBlock
            VERIFICATION:
            Verified at $cityState on $effectiveDate that the contents of paragraphs 1 to 3 of the above Affidavit are true and correct to my knowledge and nothing material has been concealed therefrom.
            
            DEPONENT: _______________________ ($partyOne)
            IDENTIFIED BY / NOTARY SEAL: _______________________
        """.trimIndent()

        LegalDocTemplateType.POWER_OF_ATTORNEY -> """
            POWER OF ATTORNEY ($amountOrValue)
            Executed at $cityState on $effectiveDate
            
            KNOW ALL MEN BY THESE PRESENTS that I, $partyOne (hereinafter called the "PRINCIPAL / EXECUTANT"), do hereby nominate, constitute, and appoint $partyTwo (hereinafter called the "ATTORNEY / AGENT") as my true and lawful Attorney to act on my behalf in respect of the matters below:
            
            1. To represent me before government authorities, sub-registrar offices, banks, or courts within $cityState.
            2. To sign, verify, file, and receive necessary applications, affidavits, and acknowledgments strictly for the authorised purpose.
            3. All lawful acts done by the Attorney under this deed shall be ratified and confirmed by me as if done personally.
            4. This Power of Attorney shall remain valid until expressly revoked in writing by the Principal.
            $customBlock
            EXECUTANT (PRINCIPAL): ___________________ ($partyOne)
            ACCEPTED BY (ATTORNEY): __________________ ($partyTwo)
            
            WITNESS 1: ______________________   WITNESS 2: ______________________
        """.trimIndent()

        LegalDocTemplateType.LEGAL_NOTICE -> """
            REGISTERED A.D. / EMAIL / SPEED POST — LEGAL NOTICE
            Date: $effectiveDate | Place: $cityState
            
            TO:
            $partyTwo
            
            FROM:
            $partyOne
            
            SUBJECT: LEGAL NOTICE DEMANDING IMMEDIATE COMPLIANCE / SETTLEMENT ($amountOrValue)
            
            Sir / Madam,
            1. That my/our claim arises out of the transaction / dispute at $cityState involving the value/claim of $amountOrValue.
            2. Despite repeated requests and reminders, you have failed and neglected to honour your legal obligation.
            $customBlock
            3. You are hereby called upon to settle the claim and comply within fifteen (15) days from receipt of this Notice, failing which appropriate civil and/or criminal legal proceedings shall be initiated against you at your sole risk, cost, and consequences before the competent courts at $cityState.
            
            Copy kept in record for future legal reference.
            
            SENDER / ADVOCATE: _______________________ ($partyOne)
        """.trimIndent()

        LegalDocTemplateType.NDA_AGREEMENT -> """
            NON-DISCLOSURE & CONFIDENTIALITY AGREEMENT
            Executed at $cityState on $effectiveDate
            
            BETWEEN:
            1. $partyOne ("DISCLOSING PARTY")
            AND
            2. $partyTwo ("RECEIVING PARTY")
            
            SCOPE & DURATION: $amountOrValue
            
            1. CONFIDENTIAL INFORMATION: Includes all business plans, client lists, financial data, source code, trade secrets, and proprietary documents disclosed orally, electronically, or in writing.
            2. NON-DISCLOSURE OBLIGATION: The Receiving Party shall maintain strict confidentiality and shall not disclose or use Confidential Information for any purpose other than the authorised business evaluation.
            3. RETURN / DESTRUCTION: Upon written request or termination, all confidential materials shall be promptly returned or permanently destroyed.
            4. GOVERNING LAW: Governed by the laws of India, with exclusive jurisdiction of courts at $cityState.
            $customBlock
            FOR FIRST PARTY:  _______________________ ($partyOne)
            FOR SECOND PARTY: _______________________ ($partyTwo)
            
            WITNESS 1: ______________________   WITNESS 2: ______________________
        """.trimIndent()
    }
}
