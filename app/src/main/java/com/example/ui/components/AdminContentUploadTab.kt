package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppButtonControlConfig
import com.example.data.AppContentConfig
import com.example.data.DynamicResourceEntity
import com.example.data.ExpertRole
import com.example.data.ProfessionalProfileEntity
import com.example.data.parsedButtonControl
import com.example.ui.theme.LuxuryBorderSubtle
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryGoldLight
import com.example.ui.theme.LuxuryNavyObsidian
import com.example.ui.theme.LuxuryNavyPrimary
import com.example.ui.theme.LuxuryNavySecondary
import com.example.ui.theme.LuxuryRoyalBlue
import com.example.ui.theme.VakilCrimson
import com.example.ui.theme.VakilEmerald
import com.example.ui.theme.VakilGold
import com.example.ui.theme.VakilOnGold

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminContentUploadTab(
    contentConfig: AppContentConfig,
    dynamicResources: List<DynamicResourceEntity>,
    isBusy: Boolean,
    onSaveContentConfig: (AppContentConfig) -> Unit,
    onSaveDynamicResource: (
        id: String?,
        resourceType: String,
        title: String,
        subtitle: String,
        badge: String,
        targetUrl: String,
        imagePath: String,
        highlighted: Boolean,
        onDone: () -> Unit
    ) -> Unit,
    onDeleteDynamicResource: (String) -> Unit
) {
    val context = LocalContext.current

    var heroHeadline by remember(contentConfig.updatedAtMillis) { mutableStateOf(contentConfig.heroHeadline) }
    var heroHighlight by remember(contentConfig.updatedAtMillis) { mutableStateOf(contentConfig.heroHighlightWord) }
    var heroSubtitle by remember(contentConfig.updatedAtMillis) { mutableStateOf(contentConfig.heroSubtitle) }
    var priorityTag by remember(contentConfig.updatedAtMillis) { mutableStateOf(contentConfig.priorityTag) }
    var priorityTitle by remember(contentConfig.updatedAtMillis) { mutableStateOf(contentConfig.priorityTitle) }
    var prioritySubtitle by remember(contentConfig.updatedAtMillis) { mutableStateOf(contentConfig.prioritySubtitle) }
    var servicesHubTitle by remember(contentConfig.updatedAtMillis) { mutableStateOf(contentConfig.servicesHubTitle) }
    var servicesHubSubtitle by remember(contentConfig.updatedAtMillis) { mutableStateOf(contentConfig.servicesHubSubtitle) }
    var liveAnnouncement by remember(contentConfig.updatedAtMillis) { mutableStateOf(contentConfig.liveAnnouncement) }
    var academyBannerPath by remember(contentConfig.updatedAtMillis) { mutableStateOf(contentConfig.academyBannerPath) }
    var academyTitle by remember(contentConfig.updatedAtMillis) { mutableStateOf(contentConfig.academyTitle) }
    var academySubtitle by remember(contentConfig.updatedAtMillis) { mutableStateOf(contentConfig.academySubtitle) }

    val initialButtons = remember(contentConfig.updatedAtMillis, contentConfig.buttonConfigJson) {
        contentConfig.parsedButtonControl()
    }
    var enotaryUrl by remember(contentConfig.updatedAtMillis, contentConfig.buttonConfigJson) { mutableStateOf(initialButtons.enotaryUrl) }
    var docDispatchUrl by remember(contentConfig.updatedAtMillis, contentConfig.buttonConfigJson) { mutableStateOf(initialButtons.docDispatchUrl) }
    var lawyersLoanUrl by remember(contentConfig.updatedAtMillis, contentConfig.buttonConfigJson) { mutableStateOf(initialButtons.lawyersLoanUrl) }
    var lawMartUrl by remember(contentConfig.updatedAtMillis, contentConfig.buttonConfigJson) { mutableStateOf(initialButtons.lawMartUrl) }
    var propertyVerifyUrl by remember(contentConfig.updatedAtMillis, contentConfig.buttonConfigJson) { mutableStateOf(initialButtons.propertyVerifyUrl) }
    var supportPhone by remember(contentConfig.updatedAtMillis, contentConfig.buttonConfigJson) { mutableStateOf(initialButtons.supportPhone) }
    var hiddenKeys by remember(contentConfig.updatedAtMillis, contentConfig.buttonConfigJson) { mutableStateOf(initialButtons.hiddenKeys) }
    var customLabels by remember(contentConfig.updatedAtMillis, contentConfig.buttonConfigJson) { mutableStateOf(initialButtons.labels) }
    var urlOverrides by remember(contentConfig.updatedAtMillis, contentConfig.buttonConfigJson) { mutableStateOf(initialButtons.urlOverrides) }
    var labelEnotary by remember(contentConfig.updatedAtMillis, contentConfig.buttonConfigJson) { mutableStateOf(initialButtons.labels["tool_enotary"].orEmpty()) }
    var labelDocDispatch by remember(contentConfig.updatedAtMillis, contentConfig.buttonConfigJson) { mutableStateOf(initialButtons.labels["eco_doc_dispatch"].orEmpty()) }
    var labelPropertyVerify by remember(contentConfig.updatedAtMillis, contentConfig.buttonConfigJson) { mutableStateOf(initialButtons.labels["tool_property_verify"].orEmpty()) }
    var labelDigitalCard by remember(contentConfig.updatedAtMillis, contentConfig.buttonConfigJson) { mutableStateOf(initialButtons.labels["tool_visiting_card"].orEmpty()) }
    var showButtonControlCard by remember { mutableStateOf(false) }

    var editingResource by remember { mutableStateOf<DynamicResourceEntity?>(null) }
    var showResourceDialog by remember { mutableStateOf(false) }
    var resourceFilter by remember { mutableStateOf("ALL") }

    val academyPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            copyImageUriToInternalStorage(context, uri, prefix = "academy_banner")?.let { saved ->
                academyBannerPath = saved
            }
        }
    }

    val resourceTypes = listOf(
        "ALL" to "All",
        "COURT_PORTAL" to "Courts",
        "HIGH_COURT" to "High Courts",
        "AIBE_PYQ" to "AIBE PYQs",
        "AIBE_SYLLABUS" to "AIBE Syllabus",
        "LATEST_JUDGEMENT" to "Latest Judgements",
        "COURSE" to "Courses",
        "FIR_PORTAL" to "FIR Portals",
        "LEGAL_SERVICE" to "Legal Portals",
        "HOME_BANNER" to "Promo Banners",
        "SERVICE_BUTTON" to "Service Buttons"
    )
    val filteredResources = remember(dynamicResources, resourceFilter) {
        if (resourceFilter == "ALL") dynamicResources else dynamicResources.filter { it.resourceType == resourceFilter }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_content_upload_tab"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = LuxuryNavyObsidian,
                border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .background(LuxuryGold, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Campaign,
                            contentDescription = null,
                            tint = VakilOnGold,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "User App Content & Media Control",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "Update Home headlines, announcement ticker, Academy poster & upload custom courses, portals or banners.",
                            style = MaterialTheme.typography.bodySmall,
                            color = LuxuryGoldLight.copy(alpha = 0.88f)
                        )
                    }
                }
            }
        }

        // 1. Live Home & Header Editor
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.White,
                border = BorderStroke(1.dp, LuxuryBorderSubtle),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Text(
                        text = "Home Screen Copy & Announcement",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = LuxuryNavyPrimary
                    )
                    OutlinedTextField(
                        value = liveAnnouncement,
                        onValueChange = { liveAnnouncement = it },
                        label = { Text("Live Announcement Banner (leave blank to hide)") },
                        placeholder = { Text("e.g., National Lok Adalat Camp Open • 50% Challan Relief") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_live_announcement_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = heroHeadline,
                            onValueChange = { heroHeadline = it },
                            label = { Text("Hero Headline") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = heroHighlight,
                            onValueChange = { heroHighlight = it },
                            label = { Text("Gold Word") },
                            singleLine = true,
                            modifier = Modifier.weight(0.8f)
                        )
                    }
                    OutlinedTextField(
                        value = heroSubtitle,
                        onValueChange = { heroSubtitle = it },
                        label = { Text("Hero Subtitle") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = priorityTag,
                            onValueChange = { priorityTag = it },
                            label = { Text("Desk Badge") },
                            singleLine = true,
                            modifier = Modifier.weight(0.8f)
                        )
                        OutlinedTextField(
                            value = priorityTitle,
                            onValueChange = { priorityTitle = it },
                            label = { Text("Priority Card Title") },
                            singleLine = true,
                            modifier = Modifier.weight(1.2f)
                        )
                    }
                    OutlinedTextField(
                        value = prioritySubtitle,
                        onValueChange = { prioritySubtitle = it },
                        label = { Text("Priority Card Subtitle") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = servicesHubTitle,
                            onValueChange = { servicesHubTitle = it },
                            label = { Text("Services Hub Title") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = servicesHubSubtitle,
                            onValueChange = { servicesHubSubtitle = it },
                            label = { Text("Services Hub Subtitle") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 2. Academy Banner Photo & Copy Upload
        item {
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.School,
                            contentDescription = null,
                            tint = LuxuryNavyPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "VakeelDesk Academy Banner & Poster",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryNavyPrimary
                        )
                    }

                    val pickedAcademyBitmap = rememberLocalImageBitmap(academyBannerPath, maxDimensionPx = 900)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = LuxuryNavyObsidian,
                        border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(145.dp)
                    ) {
                        if (pickedAcademyBitmap != null) {
                            Image(
                                bitmap = pickedAcademyBitmap,
                                contentDescription = "Custom VakeelDesk Academy poster",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(14.dp))
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.vakeeldesk_academy_poster),
                                contentDescription = "Default VakeelDesk Academy poster",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(14.dp))
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                academyPhotoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("admin_upload_academy_banner_button")
                        ) {
                            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Upload Photo", fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                        if (academyBannerPath.isNotBlank()) {
                            OutlinedButton(
                                onClick = { academyBannerPath = "" },
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Use Default", color = VakilCrimson, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = academyTitle,
                        onValueChange = { academyTitle = it },
                        label = { Text("Academy Card Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = academySubtitle,
                        onValueChange = { academySubtitle = it },
                        label = { Text("Academy Card Subtitle") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Expandable Home Buttons, Links & Visibility Control
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFF6F9FF),
                        border = BorderStroke(1.dp, LuxuryRoyalBlue.copy(alpha = 0.28f)),
                        onClick = { showButtonControlCard = !showButtonControlCard },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_toggle_button_control")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Home Buttons, Links & Visibility Control",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = LuxuryNavyPrimary
                                )
                                Text(
                                    text = "Edit eNotary, Doc. Dispatch, Property Verify URLs & show/hide buttons",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LuxuryNavySecondary.copy(alpha = 0.72f)
                                )
                            }
                            Text(
                                text = if (showButtonControlCard) "Hide" else "Configure",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = LuxuryRoyalBlue
                            )
                        }
                    }

                    if (showButtonControlCard) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF9FBFF), RoundedCornerShape(12.dp))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = docDispatchUrl,
                                onValueChange = { docDispatchUrl = it },
                                label = { Text("Doc. Dispatch Official URL") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = enotaryUrl,
                                onValueChange = { enotaryUrl = it },
                                label = { Text("eNotary Portal URL") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = propertyVerifyUrl,
                                onValueChange = { propertyVerifyUrl = it },
                                label = { Text("Custom Property Verify URL (optional)") },
                                placeholder = { Text("Leave blank to open built-in 83-portal directory") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = lawyersLoanUrl,
                                    onValueChange = { lawyersLoanUrl = it },
                                    label = { Text("Lawyer's Loan URL") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = lawMartUrl,
                                    onValueChange = { lawMartUrl = it },
                                    label = { Text("LawMart URL") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            OutlinedTextField(
                                value = supportPhone,
                                onValueChange = { raw -> supportPhone = raw.filter { it.isDigit() || it == '+' || it == ' ' }.take(18) },
                                label = { Text("Academy Call Desk Phone (optional)") },
                                placeholder = { Text("Used by Need Help? Call Desk button") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = labelPropertyVerify,
                                    onValueChange = { labelPropertyVerify = it },
                                    label = { Text("Label: Property Verify") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = labelEnotary,
                                    onValueChange = { labelEnotary = it },
                                    label = { Text("Label: eNotary") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = labelDocDispatch,
                                    onValueChange = { labelDocDispatch = it },
                                    label = { Text("Label: Doc Dispatch") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = labelDigitalCard,
                                    onValueChange = { labelDigitalCard = it },
                                    label = { Text("Label: Digital Card") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Text(
                                text = "Show / Hide Home Tiles",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = LuxuryNavyPrimary
                            )
                            val toggleDefs = listOf(
                                "qa_advocates" to "Advocates",
                                "qa_cacs" to "CA / CS",
                                "qa_drafts" to "Drafts",
                                "qa_case_track" to "Case Track",
                                "tool_property_verify" to "Property Verify",
                                "tool_enotary" to "eNotary",
                                "tool_visiting_card" to "Digital Card",
                                "eco_lawyers_loan" to "Lawyer's Loan",
                                "eco_doc_dispatch" to "Doc. Dispatch",
                                "eco_lawmart_store" to "LawMart Store"
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                toggleDefs.forEach { (key, title) ->
                                    val isVisible = key !in hiddenKeys
                                    FilterChip(
                                        selected = isVisible,
                                        onClick = {
                                            hiddenKeys = if (isVisible) hiddenKeys + key else hiddenKeys - key
                                        },
                                        label = { Text(if (isVisible) "✓ $title" else "Hidden: $title", fontSize = 11.sp) }
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val reset = AppContentConfig()
                                val defButtons = AppButtonControlConfig()
                                heroHeadline = reset.heroHeadline
                                heroHighlight = reset.heroHighlightWord
                                heroSubtitle = reset.heroSubtitle
                                priorityTag = reset.priorityTag
                                priorityTitle = reset.priorityTitle
                                prioritySubtitle = reset.prioritySubtitle
                                servicesHubTitle = reset.servicesHubTitle
                                servicesHubSubtitle = reset.servicesHubSubtitle
                                liveAnnouncement = reset.liveAnnouncement
                                academyBannerPath = ""
                                academyTitle = reset.academyTitle
                                academySubtitle = reset.academySubtitle
                                enotaryUrl = defButtons.enotaryUrl
                                docDispatchUrl = defButtons.docDispatchUrl
                                lawyersLoanUrl = defButtons.lawyersLoanUrl
                                lawMartUrl = defButtons.lawMartUrl
                                propertyVerifyUrl = ""
                                supportPhone = ""
                                hiddenKeys = emptySet()
                                customLabels = emptyMap()
                                urlOverrides = emptyMap()
                                labelEnotary = ""
                                labelDocDispatch = ""
                                labelPropertyVerify = ""
                                labelDigitalCard = ""
                                onSaveContentConfig(reset)
                            },
                            modifier = Modifier
                                .weight(0.9f)
                                .height(48.dp)
                        ) {
                            Text("Reset", fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                val labelMap = customLabels.toMutableMap().apply {
                                    remove("tool_enotary")
                                    remove("eco_doc_dispatch")
                                    remove("tool_property_verify")
                                    remove("tool_visiting_card")
                                    if (labelEnotary.isNotBlank()) put("tool_enotary", labelEnotary.trim())
                                    if (labelDocDispatch.isNotBlank()) put("eco_doc_dispatch", labelDocDispatch.trim())
                                    if (labelPropertyVerify.isNotBlank()) put("tool_property_verify", labelPropertyVerify.trim())
                                    if (labelDigitalCard.isNotBlank()) put("tool_visiting_card", labelDigitalCard.trim())
                                }
                                val encodedButtons = AppButtonControlConfig(
                                    enotaryUrl = enotaryUrl.trim().ifBlank { AppButtonControlConfig.DEFAULT_ENOTARY_URL },
                                    docDispatchUrl = docDispatchUrl.trim().ifBlank { AppButtonControlConfig.DEFAULT_DOC_DISPATCH_URL },
                                    lawyersLoanUrl = lawyersLoanUrl.trim().ifBlank { AppButtonControlConfig.DEFAULT_LAWYERS_LOAN_URL },
                                    lawMartUrl = lawMartUrl.trim().ifBlank { AppButtonControlConfig.DEFAULT_LAWMART_URL },
                                    propertyVerifyUrl = propertyVerifyUrl.trim(),
                                    supportPhone = supportPhone.trim(),
                                    labels = labelMap,
                                    urlOverrides = urlOverrides,
                                    hiddenKeys = hiddenKeys
                                ).toJsonString()
                                onSaveContentConfig(
                                    contentConfig.copy(
                                        heroHeadline = heroHeadline,
                                        heroHighlightWord = heroHighlight,
                                        heroSubtitle = heroSubtitle,
                                        priorityTag = priorityTag,
                                        priorityTitle = priorityTitle,
                                        prioritySubtitle = prioritySubtitle,
                                        servicesHubTitle = servicesHubTitle,
                                        servicesHubSubtitle = servicesHubSubtitle,
                                        liveAnnouncement = liveAnnouncement,
                                        academyBannerPath = academyBannerPath,
                                        academyTitle = academyTitle,
                                        academySubtitle = academySubtitle,
                                        buttonConfigJson = encodedButtons
                                    )
                                )
                            },
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VakilGold,
                                contentColor = VakilOnGold
                            ),
                            modifier = Modifier
                                .weight(1.4f)
                                .height(48.dp)
                                .testTag("admin_save_content_button")
                        ) {
                            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Publish Changes", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }

        // 2b. Built-in Portals & Links Manager (Edit / Hide / Restore pre-bundled links)
        item {
            AdminBuiltInLinksManagerCard(
                labels = customLabels,
                urlOverrides = urlOverrides,
                hiddenKeys = hiddenKeys,
                onUpdateLink = { key, newLabel, newUrl ->
                    customLabels = customLabels.toMutableMap().apply {
                        if (newLabel != null) put(key, newLabel) else remove(key)
                    }
                    urlOverrides = urlOverrides.toMutableMap().apply {
                        if (newUrl != null) put(key, newUrl) else remove(key)
                    }
                    val updatedButtons = AppButtonControlConfig(
                        enotaryUrl = enotaryUrl.trim().ifBlank { AppButtonControlConfig.DEFAULT_ENOTARY_URL },
                        docDispatchUrl = docDispatchUrl.trim().ifBlank { AppButtonControlConfig.DEFAULT_DOC_DISPATCH_URL },
                        lawyersLoanUrl = lawyersLoanUrl.trim().ifBlank { AppButtonControlConfig.DEFAULT_LAWYERS_LOAN_URL },
                        lawMartUrl = lawMartUrl.trim().ifBlank { AppButtonControlConfig.DEFAULT_LAWMART_URL },
                        propertyVerifyUrl = propertyVerifyUrl.trim(),
                        supportPhone = supportPhone.trim(),
                        labels = customLabels,
                        urlOverrides = urlOverrides,
                        hiddenKeys = hiddenKeys
                    ).toJsonString()
                    onSaveContentConfig(contentConfig.copy(buttonConfigJson = updatedButtons))
                },
                onToggleHidden = { key, hide ->
                    hiddenKeys = if (hide) hiddenKeys + key else hiddenKeys - key
                    val updatedButtons = AppButtonControlConfig(
                        enotaryUrl = enotaryUrl.trim().ifBlank { AppButtonControlConfig.DEFAULT_ENOTARY_URL },
                        docDispatchUrl = docDispatchUrl.trim().ifBlank { AppButtonControlConfig.DEFAULT_DOC_DISPATCH_URL },
                        lawyersLoanUrl = lawyersLoanUrl.trim().ifBlank { AppButtonControlConfig.DEFAULT_LAWYERS_LOAN_URL },
                        lawMartUrl = lawMartUrl.trim().ifBlank { AppButtonControlConfig.DEFAULT_LAWMART_URL },
                        propertyVerifyUrl = propertyVerifyUrl.trim(),
                        supportPhone = supportPhone.trim(),
                        labels = customLabels,
                        urlOverrides = urlOverrides,
                        hiddenKeys = hiddenKeys
                    ).toJsonString()
                    onSaveContentConfig(contentConfig.copy(buttonConfigJson = updatedButtons))
                },
                onResetLink = { key ->
                    customLabels = customLabels - key
                    urlOverrides = urlOverrides - key
                    hiddenKeys = hiddenKeys - key
                    val updatedButtons = AppButtonControlConfig(
                        enotaryUrl = enotaryUrl.trim().ifBlank { AppButtonControlConfig.DEFAULT_ENOTARY_URL },
                        docDispatchUrl = docDispatchUrl.trim().ifBlank { AppButtonControlConfig.DEFAULT_DOC_DISPATCH_URL },
                        lawyersLoanUrl = lawyersLoanUrl.trim().ifBlank { AppButtonControlConfig.DEFAULT_LAWYERS_LOAN_URL },
                        lawMartUrl = lawMartUrl.trim().ifBlank { AppButtonControlConfig.DEFAULT_LAWMART_URL },
                        propertyVerifyUrl = propertyVerifyUrl.trim(),
                        supportPhone = supportPhone.trim(),
                        labels = customLabels,
                        urlOverrides = urlOverrides,
                        hiddenKeys = hiddenKeys
                    ).toJsonString()
                    onSaveContentConfig(contentConfig.copy(buttonConfigJson = updatedButtons))
                }
            )
        }

        // 3. Upload Dynamic Courses, FIR Portals, National Legal Services & Home Banners
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Uploaded Portals, Courses & Banners (${dynamicResources.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = LuxuryNavyPrimary
                    )
                    Text(
                        text = "Items added here appear directly in User Panel directories, Academy & Home.",
                        style = MaterialTheme.typography.labelSmall,
                        color = LuxuryNavySecondary.copy(alpha = 0.72f)
                    )
                }
                Button(
                    onClick = {
                        editingResource = null
                        showResourceDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LuxuryNavyPrimary,
                        contentColor = LuxuryGoldLight
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("admin_add_dynamic_resource_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Upload Item", fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                resourceTypes.forEach { (key, label) ->
                    LuxuryFilterChip(
                        label = label,
                        selected = resourceFilter == key,
                        onClick = { resourceFilter = key }
                    )
                }
            }
        }

        if (filteredResources.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, LuxuryBorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No custom items uploaded in this category yet. Tap 'Upload Item' above to publish a new Course, FIR Portal, Legal Service Portal, or Home Banner.",
                        style = MaterialTheme.typography.bodySmall,
                        color = LuxuryNavySecondary.copy(alpha = 0.72f),
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        } else {
            items(filteredResources, key = { it.id }) { res ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, LuxuryBorderSubtle),
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (res.imagePath.isNotBlank()) {
                            UploadedPhotoAvatar(
                                photoPath = res.imagePath,
                                fallbackMonogram = res.title.take(2).uppercase(),
                                contentDescription = res.title,
                                size = 46.dp,
                                cornerRadius = 12.dp
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .background(LuxuryNavyPrimary.copy(alpha = 0.08f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Image,
                                    contentDescription = null,
                                    tint = LuxuryNavyPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                StatusPill(
                                    label = res.resourceType.replace('_', ' '),
                                    statusKey = "GOVT_FILING"
                                )
                                if (res.badge.isNotBlank()) {
                                    StatusPill(label = res.badge, statusKey = "APPROVED")
                                }
                            }
                            Text(
                                text = res.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = LuxuryNavyPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (res.subtitle.isNotBlank()) {
                                Text(
                                    text = res.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LuxuryNavySecondary.copy(alpha = 0.72f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                editingResource = res
                                showResourceDialog = true
                            }
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit ${res.title}", tint = LuxuryNavyPrimary)
                        }
                        IconButton(onClick = { onDeleteDynamicResource(res.id) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete ${res.title}", tint = VakilCrimson)
                        }
                    }
                }
            }
        }
    }

    if (showResourceDialog) {
        DynamicResourceEditorDialog(
            initial = editingResource,
            isBusy = isBusy,
            onDismiss = { showResourceDialog = false },
            onSave = { id, type, title, subtitle, badge, url, imgPath, highlighted ->
                onSaveDynamicResource(id, type, title, subtitle, badge, url, imgPath, highlighted) {
                    showResourceDialog = false
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DynamicResourceEditorDialog(
    initial: DynamicResourceEntity?,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        id: String?,
        resourceType: String,
        title: String,
        subtitle: String,
        badge: String,
        targetUrl: String,
        imagePath: String,
        highlighted: Boolean
    ) -> Unit
) {
    val context = LocalContext.current
    var resourceType by remember { mutableStateOf(initial?.resourceType ?: "COURSE") }
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var subtitle by remember { mutableStateOf(initial?.subtitle.orEmpty()) }
    var badge by remember { mutableStateOf(initial?.badge ?: "NEW") }
    var targetUrl by remember { mutableStateOf(initial?.targetUrl.orEmpty()) }
    var imagePath by remember { mutableStateOf(initial?.imagePath.orEmpty()) }
    var highlighted by remember { mutableStateOf(initial?.highlighted ?: true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            copyImageUriToInternalStorage(context, uri, prefix = "dyn_res")?.let { path ->
                imagePath = path
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) "Upload New Item to User App" else "Edit Uploaded Item",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Destination Section", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        "COURT_PORTAL" to "Court Portal",
                        "HIGH_COURT" to "High Court (State)",
                        "AIBE_PYQ" to "AIBE PYQ",
                        "AIBE_SYLLABUS" to "AIBE Syllabus",
                        "LATEST_JUDGEMENT" to "Latest Judgement",
                        "COURSE" to "Academy Course",
                        "FIR_PORTAL" to "FIR Portal",
                        "LEGAL_SERVICE" to "Legal Service Portal",
                        "HOME_BANNER" to "Home Promo Banner",
                        "SERVICE_BUTTON" to "Service Button"
                    ).forEach { (key, label) ->
                        FilterChip(
                            selected = resourceType == key,
                            onClick = { resourceType = key },
                            label = { Text(label, fontSize = 11.sp) }
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; errorMsg = null },
                    label = { Text("Title *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text("Subtitle / Description") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = badge,
                        onValueChange = { badge = it },
                        label = { Text("Badge (e.g. FREE / NEW)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = targetUrl,
                        onValueChange = { targetUrl = it; errorMsg = null },
                        label = { Text("Official URL (Optional)") },
                        singleLine = true,
                        modifier = Modifier.weight(1.3f)
                    )
                }

                if (imagePath.isNotBlank()) {
                    val bmp = rememberLocalImageBitmap(imagePath, maxDimensionPx = 640)
                    if (bmp != null) {
                        Image(
                            bitmap = bmp,
                            contentDescription = "Selected resource photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (imagePath.isBlank()) "Attach Photo" else "Change Photo")
                    }
                    if (imagePath.isNotBlank()) {
                        TextButton(onClick = { imagePath = "" }, modifier = Modifier.height(48.dp)) {
                            Text("Remove", color = VakilCrimson)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Highlight / Pin at Top", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Switch(checked = highlighted, onCheckedChange = { highlighted = it })
                }

                if (errorMsg != null) {
                    Text(errorMsg!!, color = VakilCrimson, style = MaterialTheme.typography.labelSmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.trim().isEmpty()) {
                        errorMsg = "Enter a title."
                        return@Button
                    }
                    onSave(initial?.id, resourceType, title, subtitle, badge, targetUrl, imagePath, highlighted)
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = VakilGold, contentColor = VakilOnGold)
            ) {
                Text("Publish", fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminExpertEditorDialog(
    initial: ProfessionalProfileEntity?,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        id: String?,
        name: String,
        role: ExpertRole,
        credentials: String,
        licenseNumber: String,
        experienceYears: Int,
        practiceArea: String,
        languagesCsv: String,
        city: String,
        phone: String,
        email: String,
        chargesLabel: String,
        photoPath: String,
        nextAvailable: String,
        isRecommended: Boolean,
        isTicketVerified: Boolean
    ) -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var role by remember { mutableStateOf(initial?.let { ExpertRole.fromKey(it.role) } ?: ExpertRole.LAWYER) }
    var credentials by remember { mutableStateOf(initial?.credentials ?: "B.A. LL.B, Advocate") }
    var licenseNumber by remember { mutableStateOf(initial?.licenseNumber.orEmpty()) }
    var expText by remember { mutableStateOf((initial?.experienceYears ?: 8).toString()) }
    var practiceArea by remember { mutableStateOf(initial?.practiceArea ?: "Civil, Criminal, Property & Family Law") }
    var languagesCsv by remember { mutableStateOf(initial?.languagesCsv ?: "English,Hindi") }
    var city by remember { mutableStateOf(initial?.city ?: "Delhi NCR") }
    var phone by remember { mutableStateOf(initial?.phone.orEmpty()) }
    var email by remember { mutableStateOf(initial?.email.orEmpty()) }
    var chargesLabel by remember { mutableStateOf(initial?.chargesLabel ?: "Audio ₹99 • Video ₹499") }
    var photoPath by remember { mutableStateOf(initial?.photoPath.orEmpty()) }
    var nextAvailable by remember { mutableStateOf(initial?.nextAvailable ?: "Available Today") }
    var isRecommended by remember { mutableStateOf(initial?.isRecommended ?: true) }
    var isTicketVerified by remember { mutableStateOf(initial?.isTicketVerified ?: false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            copyImageUriToInternalStorage(context, uri, prefix = "expert")?.let { saved ->
                photoPath = saved
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) "Add Verified Expert (ADV / CA / CS)" else "Edit Expert Profile",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    UploadedPhotoAvatar(
                        photoPath = photoPath,
                        fallbackMonogram = name.trim().take(2).uppercase().ifBlank { "VD" },
                        size = 56.dp,
                        cornerRadius = 14.dp
                    )
                    OutlinedButton(
                        onClick = {
                            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (photoPath.isBlank()) "Upload Expert Photo" else "Change Photo", fontWeight = FontWeight.Bold)
                    }
                    if (photoPath.isNotBlank()) {
                        TextButton(onClick = { photoPath = "" }, modifier = Modifier.height(48.dp)) {
                            Text("Clear", color = VakilCrimson)
                        }
                    }
                }

                Text("Expert Category", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ExpertRole.entries.forEach { option ->
                        FilterChip(
                            selected = role == option,
                            onClick = { role = option },
                            label = { Text(option.shortCode, fontWeight = FontWeight.Bold) }
                        )
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorMsg = null },
                    label = { Text("Full Name (e.g. Adv. / CA / CS ...) *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = licenseNumber,
                        onValueChange = { licenseNumber = it; errorMsg = null },
                        label = { Text("Bar / ICAI / ICSI No. *") },
                        singleLine = true,
                        modifier = Modifier.weight(1.2f)
                    )
                    OutlinedTextField(
                        value = expText,
                        onValueChange = { expText = it.filter(Char::isDigit).take(2) },
                        label = { Text("Exp (Yrs)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(0.7f)
                    )
                }
                OutlinedTextField(
                    value = credentials,
                    onValueChange = { credentials = it },
                    label = { Text("Credentials / Degree") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = practiceArea,
                    onValueChange = { practiceArea = it },
                    label = { Text("Practice Area / Expertise") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = chargesLabel,
                    onValueChange = { chargesLabel = it },
                    label = { Text("Consultation Charges Label") },
                    placeholder = { Text("e.g., Audio ₹99 • Video ₹499") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = city,
                        onValueChange = { city = it },
                        label = { Text("City / Court") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Phone / WhatsApp") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email (Optional)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = nextAvailable,
                        onValueChange = { nextAvailable = it },
                        label = { Text("Next Available") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = languagesCsv,
                    onValueChange = { languagesCsv = it },
                    label = { Text("Languages (comma-separated)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Feature in Home Recommended Slider", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Switch(checked = isRecommended, onCheckedChange = { isRecommended = it })
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Ticket / Challan Spotlight", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Switch(checked = isTicketVerified, onCheckedChange = { isTicketVerified = it })
                }

                if (errorMsg != null) {
                    Text(errorMsg!!, color = VakilCrimson, style = MaterialTheme.typography.labelSmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.trim().isEmpty() || licenseNumber.trim().isEmpty()) {
                        errorMsg = "Name and Bar / ICAI / ICSI registration number are required."
                        return@Button
                    }
                    onSave(
                        initial?.id,
                        name,
                        role,
                        credentials,
                        licenseNumber,
                        expText.toIntOrNull() ?: 5,
                        practiceArea,
                        languagesCsv,
                        city,
                        phone,
                        email,
                        chargesLabel,
                        photoPath,
                        nextAvailable,
                        isRecommended,
                        isTicketVerified
                    )
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = VakilGold, contentColor = VakilOnGold)
            ) {
                Text("Save & Publish", fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
