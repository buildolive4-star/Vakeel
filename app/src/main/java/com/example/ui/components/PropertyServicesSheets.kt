package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.ViewQuilt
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PanIndiaPropertyDirectoryData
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
import com.example.ui.theme.VakilOnGold

data class OfficialPortalLink(
    val title: String,
    val subtitle: String,
    val url: String
)

@Composable
internal fun OfficialPortalLinksBlock(
    title: String,
    portals: List<OfficialPortalLink>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFFF4F7FC),
        border = BorderStroke(1.dp, LuxuryBorderSubtle),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Link,
                    contentDescription = null,
                    tint = LuxuryRoyalBlue,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = LuxuryNavyObsidian
                )
            }
            val cols = if (portals.size <= 3) portals.size.coerceAtLeast(2) else 4
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                portals.chunked(cols).forEach { rowPortals ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowPortals.forEach { portal ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFFF8FAFF),
                                border = BorderStroke(1.dp, LuxuryRoyalBlue.copy(alpha = 0.28f)),
                                shadowElevation = 1.dp,
                                onClick = {
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(portal.url)))
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(if (cols <= 2) 1.6f else 1f)
                                    .testTag("portal_link_${portal.title.lowercase().replace(Regex("[^a-z0-9]"), "_")}")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 6.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(LuxuryRoyalBlue.copy(alpha = 0.12f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                            contentDescription = "Open ${portal.title}",
                                            tint = LuxuryRoyalBlue,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Text(
                                        text = portal.title,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, lineHeight = 12.sp),
                                        fontWeight = FontWeight.ExtraBold,
                                        color = LuxuryNavyPrimary,
                                        maxLines = 2,
                                        textAlign = TextAlign.Center,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        repeat(cols - rowPortals.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PropertySheetHeader(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accentGradient: List<Color>,
    borderTint: Color,
    onDismiss: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, borderTint.copy(alpha = 0.5f)),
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
                    color = LuxuryNavyPrimary,
                    border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.7f)),
                    shadowElevation = 2.dp
                ) {
                    Box(
                        modifier = Modifier.size(44.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = LuxuryGoldChampagne,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = FrauncesFontFamily,
                            fontSize = 18.sp
                        ),
                        fontWeight = FontWeight.Bold,
                        color = LuxuryNavyObsidian
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = LuxuryNavyPrimary.copy(alpha = 0.8f)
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PropertyVerificationSheet(
    startingFeeInr: Long = 999L,
    defaultName: String = "",
    defaultPhone: String = "",
    defaultEmail: String = "",
    isBusy: Boolean = false,
    onDismiss: () -> Unit,
    onSubmit: (
        applicantName: String,
        phone: String,
        state: String,
        propertyTitle: String,
        notes: String,
        feeInr: Long,
        onReceiptReady: (String) -> Unit
    ) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    // 0 = PAN-India Official Portals (83), 1 = Hire Legal Verification Form
    var activeTab by remember { mutableIntStateOf(0) }

    // Section 1: Applicant
    var applicantName by remember { mutableStateOf(defaultName) }
    var applicantPhone by remember { mutableStateOf(defaultPhone.filter { it.isDigit() }.takeLast(10)) }
    var applicantEmail by remember { mutableStateOf(defaultEmail) }
    var purpose by remember { mutableStateOf("Purchase / Buying Property") }

    // Section 2: Property Identification
    var propertyType by remember { mutableStateOf("Residential Flat / Apartment") }
    var selectedState by remember { mutableStateOf("Uttar Pradesh") }
    var stateExpanded by remember { mutableStateOf(false) }
    var district by remember { mutableStateOf("Noida (Gautam Buddha Nagar)") }
    var propertyAddress by remember { mutableStateOf("") }
    var khasraPlotNo by remember { mutableStateOf("") }
    var authority by remember { mutableStateOf("Noida Authority") }
    var authorityExpanded by remember { mutableStateOf(false) }
    var areaValue by remember { mutableStateOf("") }
    var areaUnit by remember { mutableStateOf("Sq. Ft.") }

    // Section 3: Ownership & Title
    var ownerName by remember { mutableStateOf("") }
    var fatherSpouseName by remember { mutableStateOf("") }
    var titleDocType by remember { mutableStateOf("Sale Deed (Bainama)") }
    var chainYears by remember { mutableStateOf("12 Years (Barah Sala - Standard)") }
    var regNumber by remember { mutableStateOf("") }
    var regDate by remember { mutableStateOf("") }
    var reraNumber by remember { mutableStateOf("") }

    // Section 4: Verification Scope
    val allScopes = remember {
        listOf(
            "IGRSUP Encumbrance / Barah Sala Check" to "Verify non-encumbrance & registered charges",
            "UP Bhulekh Land Record Verification" to "Cross-check Khatauni, Khasra & mutation",
            "UP RERA Project Check" to "Registration status, complaints & timeline",
            "Authority No-Dues / Allotment Check" to "GDA / Noida / GNIDA / YEIDA dues & layout",
            "Court Litigation Search" to "e-Courts search for disputes, stays & notices",
            "Physical Site Inspection" to "Boundary verification, possession & photo report"
        )
    }
    val selectedScopes = remember {
        mutableStateMapOf(
            "IGRSUP Encumbrance / Barah Sala Check" to true,
            "UP Bhulekh Land Record Verification" to true
        )
    }

    // Section 5: Documents
    val docSlots = remember {
        listOf(
            "sale_deed" to "Sale Deed / Title Deed",
            "khatauni" to "Khatauni / Mutation Copy",
            "utility_bill" to "Electricity / Property Tax Bill",
            "seller_id" to "Seller ID Proof",
            "approved_map" to "Approved Map / OC / CC"
        )
    }
    val attachedDocs = remember { mutableStateMapOf<String, String>() }
    var activeUploadSlot by remember { mutableStateOf<String?>(null) }
    val docPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        val slot = activeUploadSlot
        if (uri != null && slot != null) {
            attachedDocs[slot] = extractDisplayName(context, uri)
        }
        activeUploadSlot = null
    }

    var declarationAccepted by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var submittedRefId by remember { mutableStateOf<String?>(null) }

    val authorities = remember {
        listOf(
            "Sub-Registrar Office (SRO)", "GDA (Ghaziabad Development Authority)", "Noida Authority",
            "Greater Noida Authority (GNIDA)", "YEIDA", "DDA / MCD (Delhi)",
            "MHADA / CIDCO / BMC (Maharashtra)", "BDA / BBMP (Karnataka)",
            "HUDA / HSVP (Haryana)", "State Revenue / Tehsil Office", "Other Authority"
        )
    }

    val completedSections = remember(
        applicantName, applicantPhone, applicantEmail,
        propertyAddress, khasraPlotNo, areaValue,
        ownerName, fatherSpouseName, regNumber, regDate,
        selectedScopes.values.toList(), declarationAccepted
    ) {
        var count = 0
        if (applicantName.isNotBlank() && applicantPhone.length == 10 && applicantEmail.contains("@")) count++
        if (propertyAddress.isNotBlank() && khasraPlotNo.isNotBlank() && areaValue.isNotBlank()) count++
        if (ownerName.isNotBlank() && fatherSpouseName.isNotBlank() && regNumber.isNotBlank() && regDate.isNotBlank()) count++
        if (selectedScopes.values.any { it }) count++
        if (declarationAccepted) count++
        count
    }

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
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PropertySheetHeader(
                icon = Icons.AutoMirrored.Rounded.FactCheck,
                title = "PAN INDIA Property Verification",
                subtitle = "${PanIndiaPropertyDirectoryData.allPortals.size} Official Portals • Land Records, Registry & RERA",
                accentGradient = listOf(Color(0xFFE8F1FF), Color(0xFFD0E4FF)),
                borderTint = LuxuryRoyalBlue,
                onDismiss = onDismiss
            )

            // Crisp 2-Tab Switcher: Official Portals Directory vs Expert Legal Verification Form
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (activeTab == 0) LuxuryNavyPrimary else Color(0xFFF1F5F9),
                    border = BorderStroke(
                        width = if (activeTab == 0) 1.4.dp else 1.dp,
                        color = if (activeTab == 0) LuxuryGold else LuxuryBorderSubtle
                    ),
                    onClick = { activeTab = 0 },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("pv_tab_directory")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Public,
                            contentDescription = null,
                            tint = if (activeTab == 0) LuxuryGold else LuxuryRoyalBlue,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "PAN-India Portals (${PanIndiaPropertyDirectoryData.allPortals.size})",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = if (activeTab == 0) Color.White else LuxuryNavyObsidian,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (activeTab == 1) LuxuryNavyPrimary else Color(0xFFF1F5F9),
                    border = BorderStroke(
                        width = if (activeTab == 1) 1.4.dp else 1.dp,
                        color = if (activeTab == 1) LuxuryGold else LuxuryBorderSubtle
                    ),
                    onClick = { activeTab = 1 },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("pv_tab_expert_form")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = if (activeTab == 1) LuxuryGold else VakilEmerald,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Expert Verify • ${formatInr(startingFeeInr)}",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = if (activeTab == 1) Color.White else LuxuryNavyObsidian,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (activeTab == 0) {
                PanIndiaPropertyDirectorySection(
                    startingFeeInr = startingFeeInr,
                    onHireExpertClick = { activeTab = 1 }
                )
            } else if (submittedRefId != null) {
                val refId = submittedRefId!!
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFECFDF5),
                    border = BorderStroke(1.2.dp, VakilEmerald),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Submitted",
                            tint = VakilEmerald,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = "Verification Request Submitted",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF065F46)
                        )
                        Text(
                            text = "Reference ID: $refId",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryNavyObsidian
                        )
                        Text(
                            text = "Standard turnaround time for State Land Record, SRO Encumbrance & RERA due diligence report is 3–5 working days.",
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            color = Color(0xFF047857)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { clipboard.setText(AnnotatedString(refId)) },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Copy ID")
                            }
                            Button(
                                onClick = { activeTab = 0 },
                                colors = ButtonDefaults.buttonColors(containerColor = LuxuryNavyPrimary),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Browse Portals", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                // Progress tracker
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Form Progress",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = LuxuryNavyPrimary
                        )
                        Text(
                            text = "$completedSections / 5 sections ready",
                            style = MaterialTheme.typography.labelSmall,
                            color = LuxuryRoyalBlue,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LinearProgressIndicator(
                        progress = { completedSections / 5f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = LuxuryRoyalBlue,
                        trackColor = Color(0xFFE2E8F0)
                    )
                }

                // 1. Applicant Details
                PvSectionTitle("1", "Applicant / Buyer Details")
                OutlinedTextField(
                    value = applicantName,
                    onValueChange = { applicantName = it.take(80) },
                    label = { Text("Full Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("pv_name_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = applicantPhone,
                        onValueChange = { applicantPhone = it.filter { ch -> ch.isDigit() }.take(10) },
                        label = { Text("Mobile (+91) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("pv_phone_input")
                    )
                    OutlinedTextField(
                        value = applicantEmail,
                        onValueChange = { applicantEmail = it.take(100) },
                        label = { Text("Email *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Text("Purpose of Verification *", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = LuxuryNavyObsidian)
                val purposeOptions = listOf(
                    "Purchase / Buying Property" to "Buying Property",
                    "Home Loan / Mortgage" to "Home Loan / Bank",
                    "Long-Term Lease / Rent" to "Lease / Rent",
                    "General Legal Due Diligence" to "Due Diligence"
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    purposeOptions.chunked(2).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowItems.forEach { (fullVal, shortLabel) ->
                                val selected = purpose == fullVal
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) LuxuryNavyPrimary else Color(0xFFF4F7FC),
                                    border = BorderStroke(
                                        width = if (selected) 1.3.dp else 1.dp,
                                        color = if (selected) LuxuryGold else LuxuryBorderSubtle
                                    ),
                                    onClick = { purpose = fullVal },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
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
                    }
                }

                // 2. Property Identification
                PvSectionTitle("2", "Property Identification Details")
                val propTypeGrid = listOf(
                    "Residential Flat / Apartment" to "Residential Flat",
                    "Residential / Industrial Plot" to "Plot / Land",
                    "Independent Builder Floor" to "Builder Floor",
                    "Commercial Shop / Office" to "Commercial",
                    "Agricultural Land (Khasra/Khatauni)" to "Agricultural Land"
                )
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    propTypeGrid.chunked(2).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            rowItems.forEach { (fullValue, shortLabel) ->
                                val selected = propertyType == fullValue
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) LuxuryNavyPrimary else Color(0xFFF4F7FC),
                                    border = BorderStroke(
                                        width = if (selected) 1.3.dp else 1.dp,
                                        color = if (selected) LuxuryGold else LuxuryBorderSubtle
                                    ),
                                    onClick = { propertyType = fullValue },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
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
                            if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
                ExposedDropdownMenuBox(
                    expanded = stateExpanded,
                    onExpandedChange = { stateExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedState,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("State / UT *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = stateExpanded) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = stateExpanded,
                        onDismissRequest = { stateExpanded = false }
                    ) {
                        VakilsearchCatalog.indianStates.forEach { st ->
                            DropdownMenuItem(text = { Text(st) }, onClick = { selectedState = st; stateExpanded = false })
                        }
                    }
                }
                OutlinedTextField(
                    value = district,
                    onValueChange = { district = it.take(80) },
                    label = { Text("District / City *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = propertyAddress,
                    onValueChange = { propertyAddress = it.take(220) },
                    label = { Text("Complete Property Address *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("pv_address_input")
                )
                OutlinedTextField(
                    value = khasraPlotNo,
                    onValueChange = { khasraPlotNo = it.take(80) },
                    label = { Text("Khasra / Khatauni or Plot / Flat No. *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                ExposedDropdownMenuBox(
                    expanded = authorityExpanded,
                    onExpandedChange = { authorityExpanded = it }
                ) {
                    OutlinedTextField(
                        value = authority,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Sub-Registrar Office / Authority *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = authorityExpanded) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = authorityExpanded,
                        onDismissRequest = { authorityExpanded = false }
                    ) {
                        authorities.forEach { a ->
                            DropdownMenuItem(text = { Text(a) }, onClick = { authority = a; authorityExpanded = false })
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = areaValue,
                        onValueChange = { areaValue = it.filter { ch -> ch.isDigit() || ch == '.' }.take(12) },
                        label = { Text("Total Area *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = areaUnit,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Unit") },
                        singleLine = true,
                        modifier = Modifier.weight(0.8f)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Sq. Ft.", "Sq. Yards (Gaj)", "Sq. Meters", "Hectare", "Bigha", "Acre")
                        .chunked(3)
                        .forEach { rowUnits ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                rowUnits.forEach { u ->
                                    val selected = areaUnit == u
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (selected) LuxuryNavyPrimary else Color(0xFFF4F7FC),
                                        border = BorderStroke(
                                            width = if (selected) 1.3.dp else 1.dp,
                                            color = if (selected) LuxuryGold else LuxuryBorderSubtle
                                        ),
                                        onClick = { areaUnit = u },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                                            Text(
                                                text = u,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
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
                        }
                }

                // 3. Ownership & Title
                PvSectionTitle("3", "Ownership & Title Details")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = ownerName,
                        onValueChange = { ownerName = it.take(80) },
                        label = { Text("Current Owner Name(s) *") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fatherSpouseName,
                        onValueChange = { fatherSpouseName = it.take(80) },
                        label = { Text("Father's / Spouse's *") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Text("Title Document Type", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = LuxuryNavyObsidian)
                val titleDocs = listOf(
                    "Sale Deed (Bainama)" to "Sale Deed",
                    "Conveyance Deed" to "Conveyance",
                    "Lease Deed" to "Lease Deed",
                    "Gift Deed" to "Gift Deed",
                    "Allotment Letter" to "Allotment Letter"
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    titleDocs.chunked(3).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowItems.forEach { (fullValue, shortLabel) ->
                                val selected = titleDocType == fullValue
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) LuxuryNavyPrimary else Color(0xFFF4F7FC),
                                    border = BorderStroke(
                                        width = if (selected) 1.3.dp else 1.dp,
                                        color = if (selected) LuxuryGold else LuxuryBorderSubtle
                                    ),
                                    onClick = { titleDocType = fullValue },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                                        Text(
                                            text = shortLabel,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold,
                                            color = if (selected) LuxuryGoldChampagne else LuxuryNavyPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                            if (rowItems.size < 3) {
                                repeat(3 - rowItems.size) { Spacer(modifier = Modifier.weight(1f)) }
                            }
                        }
                    }
                }
                Text("Chain of Title Search Duration", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = LuxuryNavyObsidian)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "12 Years (Barah Sala - Standard)" to "12 Years",
                        "20 Years (Extended)" to "20 Years",
                        "30 Years (Full Title)" to "30 Years"
                    ).forEach { (fullValue, shortLabel) ->
                        val selected = chainYears == fullValue
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) LuxuryNavyPrimary else Color(0xFFF4F7FC),
                            border = BorderStroke(
                                width = if (selected) 1.3.dp else 1.dp,
                                color = if (selected) LuxuryGold else LuxuryBorderSubtle
                            ),
                            onClick = { chainYears = fullValue },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                                Text(
                                    text = shortLabel,
                                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold,
                                    color = if (selected) LuxuryGoldChampagne else LuxuryNavyPrimary,
                                    maxLines = 1,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = regNumber,
                        onValueChange = { regNumber = it.take(40) },
                        label = { Text("Reg / Bahi No. *") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = regDate,
                        onValueChange = { regDate = it.take(24) },
                        label = { Text("Reg Date *") },
                        placeholder = { Text("DD/MM/YYYY") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = reraNumber,
                    onValueChange = { reraNumber = it.uppercase().take(40) },
                    label = { Text("UP RERA Reg. Number (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // 4. Verification Scope
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PvSectionTitle("4", "Verification Scope *")
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        TextButton(onClick = { allScopes.forEach { selectedScopes[it.first] = true } }) {
                            Text("All", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        TextButton(onClick = { allScopes.forEach { selectedScopes[it.first] = false } }) {
                            Text("Clear", fontSize = 11.sp)
                        }
                    }
                }
                allScopes.forEach { (scopeTitle, scopeDesc) ->
                    val checked = selectedScopes[scopeTitle] == true
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (checked) Color(0xFFEEF5FF) else Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, if (checked) LuxuryRoyalBlue else Color(0xFFE2E8F0)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedScopes[scopeTitle] = !checked }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { selectedScopes[scopeTitle] = it }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(scopeTitle, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = LuxuryNavyObsidian)
                                Text(scopeDesc, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                // 5. Supporting Documents (zero-permission picker)
                PvSectionTitle("5", "Document Upload (Optional)")
                docSlots.forEach { (slotKey, slotLabel) ->
                    val fileName = attachedDocs[slotKey]
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (fileName != null) Color(0xFFECFDF5) else Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, if (fileName != null) VakilEmerald else Color(0xFFE2E8F0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(slotLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = fileName ?: "PDF / JPG / PNG (optional)",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = if (fileName != null) Color(0xFF047857) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            TextButton(
                                onClick = {
                                    activeUploadSlot = slotKey
                                    docPicker.launch(arrayOf("application/pdf", "image/*"))
                                }
                            ) {
                                Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (fileName == null) "Attach" else "Change", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // 6. Declaration
                Row(
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { declarationAccepted = !declarationAccepted }
                ) {
                    Checkbox(checked = declarationAccepted, onCheckedChange = { declarationAccepted = it })
                    Text(
                        text = "I declare the details and documents provided are accurate and authorize due diligence verification across IGRSUP, UP Bhulekh, UP RERA & relevant authorities. *",
                        style = MaterialTheme.typography.bodySmall,
                        color = LuxuryNavyPrimary,
                        modifier = Modifier.padding(top = 10.dp)
                    )
                }

                if (errorText != null) {
                    Text(errorText ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Button(
                    onClick = {
                        val scopes = selectedScopes.filterValues { it }.keys.toList()
                        when {
                            applicantName.isBlank() -> errorText = "Full Name is required."
                            applicantPhone.length != 10 || applicantPhone.first() !in '6'..'9' ->
                                errorText = "Enter a valid 10-digit Indian mobile number."
                            !Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$").matches(applicantEmail.trim()) ->
                                errorText = "Enter a valid email address."
                            propertyAddress.isBlank() || khasraPlotNo.isBlank() ->
                                errorText = "Enter complete Property Address and Khasra/Plot/Flat No."
                            (areaValue.toDoubleOrNull() ?: 0.0) <= 0.0 ->
                                errorText = "Enter a valid property area."
                            ownerName.isBlank() || fatherSpouseName.isBlank() || regNumber.isBlank() || regDate.isBlank() ->
                                errorText = "Complete Owner Name, Father/Spouse Name, Reg/Bahi No., and Reg Date."
                            scopes.isEmpty() -> errorText = "Select at least one verification scope check."
                            !declarationAccepted -> errorText = "Please accept the declaration checkbox."
                            else -> {
                                errorText = null
                                val stateLabel = selectedState.ifBlank { "India" }
                                val notes = buildString {
                                    append("Purpose: $purpose | Type: $propertyType | Dist: $district | SRO: $authority")
                                    append(" | Plot/Khasra: $khasraPlotNo | Area: $areaValue $areaUnit")
                                    append(" | Owner: $ownerName (S/W/o $fatherSpouseName) | Deed: $titleDocType ($chainYears)")
                                    append(" | Reg: $regNumber dt $regDate")
                                    if (reraNumber.isNotBlank()) append(" | RERA: $reraNumber")
                                    append(" | Scope: ${scopes.joinToString(", ")}")
                                    if (attachedDocs.isNotEmpty()) append(" | Docs: ${attachedDocs.values.joinToString(", ")}")
                                }
                                onSubmit(
                                    applicantName.trim(),
                                    "+91 $applicantPhone",
                                    stateLabel,
                                    "$propertyType • $khasraPlotNo",
                                    notes,
                                    startingFeeInr
                                ) { refId ->
                                    submittedRefId = refId
                                }
                            }
                        }
                    },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = VakilGold, contentColor = VakilOnGold),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("pv_submit_button")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = VakilOnGold, strokeWidth = 2.dp)
                    } else {
                        Text("Submit Property Verification • ${formatInr(startingFeeInr)}", fontWeight = FontWeight.ExtraBold)
                    }
                }

                HorizontalDivider(color = Color(0xFFE5ECF6))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFEEF5FF),
                    border = BorderStroke(1.2.dp, LuxuryRoyalBlue.copy(alpha = 0.5f)),
                    onClick = { activeTab = 0 },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pv_form_jump_to_portals")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Browse ${PanIndiaPropertyDirectoryData.allPortals.size} Official PAN-India Portals",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = LuxuryNavyObsidian
                            )
                            Text(
                                text = "National • 31 State Land RoR • 17 Registry • 24 RERA",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = LuxuryRoyalBlue,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Open PAN-India Portals",
                            tint = LuxuryRoyalBlue,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PvSectionTitle(num: String, title: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = 4.dp)
    ) {
        Surface(shape = CircleShape, color = LuxuryNavyPrimary, modifier = Modifier.size(22.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Text(num, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = LuxuryGoldChampagne)
            }
        }
        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = LuxuryNavyObsidian)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PropertyRegistrationSheet(
    startingPriceInr: Long = 499L,
    defaultName: String = "",
    defaultPhone: String = "",
    isBusy: Boolean = false,
    onDismiss: () -> Unit,
    onSubmit: (
        applicantName: String,
        phone: String,
        state: String,
        propertyTitle: String,
        notes: String,
        feeInr: Long
    ) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var deedType by remember { mutableStateOf("Sale Deed") }
    var state by remember { mutableStateOf("Uttar Pradesh") }
    var stateExpanded by remember { mutableStateOf(false) }
    var districtOrSro by remember { mutableStateOf("SRO Noida / Ghaziabad") }
    var propertyAddress by remember { mutableStateOf("") }
    var considerationValue by remember { mutableStateOf("") }
    var buyerName by remember { mutableStateOf(defaultName) }
    var sellerName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf(defaultPhone) }
    var attachedDoc by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    val docPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) attachedDoc = extractDisplayName(context, uri)
    }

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
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PropertySheetHeader(
                icon = Icons.Rounded.HomeWork,
                title = "Property Registration",
                subtitle = "Sale Deed, Gift Deed, Flat & Plot Sub-Registrar Filing",
                accentGradient = listOf(Color(0xFFEEF4FF), Color(0xFFDDEAFF)),
                borderTint = LuxuryRoyalBlue,
                onDismiss = onDismiss
            )

            Text("Deed / Registration Type *", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = LuxuryNavyObsidian)
            val deedGridOptions = remember {
                listOf(
                    Triple("Sale Deed", "Sale Deed", Icons.Rounded.Description to Color(0xFF1E3A8A)),
                    Triple("Gift Deed", "Gift Deed", Icons.Rounded.CardGiftcard to Color(0xFFBE185D)),
                    Triple("Flat / Builder Floor", "Flat / Floor", Icons.Rounded.Apartment to Color(0xFF7C3AED)),
                    Triple("Plot / Land", "Plot / Land", Icons.Rounded.Landscape to Color(0xFF047857)),
                    Triple("Lease Deed", "Lease Deed", Icons.Rounded.Key to Color(0xFFB45309)),
                    Triple("Power of Attorney", "Power of Att.", Icons.Rounded.Assignment to Color(0xFF0F766E)),
                    Triple("Partition Deed", "Partition Deed", Icons.Rounded.ViewQuilt to Color(0xFF4338CA)),
                    Triple("Relinquishment Deed", "Relinquish", Icons.Rounded.Handshake to Color(0xFF9F1239))
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                deedGridOptions.chunked(4).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { (fullType, shortLabel, iconTint) ->
                            val selected = deedType == fullType
                            val tint = iconTint.second
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) LuxuryNavyPrimary else Color(0xFFF8FAFF),
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) LuxuryGold else tint.copy(alpha = 0.28f)
                                ),
                                shadowElevation = if (selected) 3.dp else 1.dp,
                                onClick = { deedType = fullType },
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .testTag("prop_deed_square_${shortLabel.lowercase().replace(Regex("[^a-z0-9]"), "_")}")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 4.dp, vertical = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(if (selected) LuxuryGold.copy(alpha = 0.22f) else tint.copy(alpha = 0.12f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = iconTint.first,
                                            contentDescription = fullType,
                                            tint = if (selected) LuxuryGold else tint,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Text(
                                        text = shortLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, lineHeight = 11.sp),
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (selected) LuxuryGoldChampagne else LuxuryNavyPrimary,
                                        maxLines = 2,
                                        textAlign = TextAlign.Center,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        repeat(4 - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            ExposedDropdownMenuBox(
                expanded = stateExpanded,
                onExpandedChange = { stateExpanded = it }
            ) {
                OutlinedTextField(
                    value = state,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("State / UT *") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = stateExpanded) },
                    modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = stateExpanded,
                    onDismissRequest = { stateExpanded = false }
                ) {
                    VakilsearchCatalog.indianStates.forEach { st ->
                        DropdownMenuItem(text = { Text(st) }, onClick = { state = st; stateExpanded = false })
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = districtOrSro,
                    onValueChange = { districtOrSro = it.take(80) },
                    label = { Text("District / SRO *") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = considerationValue,
                    onValueChange = { considerationValue = it.filter { ch -> ch.isDigit() }.take(12) },
                    label = { Text("Deal Value (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(0.9f)
                )
            }

            OutlinedTextField(
                value = propertyAddress,
                onValueChange = { propertyAddress = it.take(220) },
                label = { Text("Property Address *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("pr_address_input")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = buyerName,
                    onValueChange = { buyerName = it.take(80) },
                    label = { Text("Buyer / First Party *") },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("pr_buyer_input")
                )
                OutlinedTextField(
                    value = sellerName,
                    onValueChange = { sellerName = it.take(80) },
                    label = { Text("Seller / Second Party") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it.filter { ch -> ch.isDigit() || ch == '+' || ch == ' ' }.take(20) },
                label = { Text("WhatsApp / Mobile Number *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("pr_phone_input")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it.take(240) },
                    label = { Text("Notes / Preferred Date") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = { docPicker.launch(arrayOf("application/pdf", "image/*")) },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(52.dp)
                ) {
                    Text(if (attachedDoc.isBlank()) "Attach Doc" else "Attached", fontWeight = FontWeight.Bold)
                }
            }
            if (attachedDoc.isNotBlank()) {
                Text("Attached: $attachedDoc", style = MaterialTheme.typography.labelSmall, color = VakilEmerald, fontWeight = FontWeight.SemiBold)
            }

            if (errorText != null) {
                Text(errorText ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = {
                    when {
                        propertyAddress.isBlank() -> errorText = "Enter the property address."
                        buyerName.isBlank() -> errorText = "Enter Buyer / First Party name."
                        phone.count { it.isDigit() } < 8 -> errorText = "Enter a valid mobile number."
                        else -> {
                            errorText = null
                            val fullNotes = buildString {
                                append("Deed: $deedType | SRO: $districtOrSro | Address: ${propertyAddress.trim()}")
                                if (considerationValue.isNotBlank()) append(" | Value: ₹$considerationValue")
                                if (sellerName.isNotBlank()) append(" | Seller: ${sellerName.trim()}")
                                if (attachedDoc.isNotBlank()) append(" | Doc: $attachedDoc")
                                if (notes.isNotBlank()) append(" | Note: ${notes.trim()}")
                            }
                            onSubmit(
                                buyerName.trim(),
                                phone.trim(),
                                state,
                                "$deedType • $districtOrSro",
                                fullNotes,
                                startingPriceInr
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
                    .testTag("pr_submit_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), color = VakilOnGold, strokeWidth = 2.dp)
                } else {
                    Text("Book Property Registration • ${formatInr(startingPriceInr)}", fontWeight = FontWeight.ExtraBold)
                }
            }

            Text(
                text = "Stamp duty, registration & SRO government fees are payable separately at actuals.",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
