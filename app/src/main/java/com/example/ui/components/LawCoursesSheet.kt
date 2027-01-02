package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DynamicResourceEntity
import com.example.data.VakeelDeskAcademyData
import com.example.data.VakilsearchCatalog
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.LuxuryBorderSubtle
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryGoldDeep
import com.example.ui.theme.LuxuryGoldLight
import com.example.ui.theme.LuxuryNavyObsidian
import com.example.ui.theme.LuxuryNavyPrimary
import com.example.ui.theme.LuxuryNavySecondary
import com.example.ui.theme.LuxuryRoyalBlue
import com.example.ui.theme.LuxurySuccess
import com.example.ui.theme.VakilAmber
import com.example.ui.theme.VakilEmerald
import com.example.ui.theme.VakilGold
import com.example.ui.theme.VakilOnGold

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LawCoursesSheet(
    initialTab: Int = 0,
    defaultName: String,
    defaultPhone: String,
    defaultEmail: String,
    isBusy: Boolean,
    customPosterPath: String = "",
    customCourses: List<DynamicResourceEntity> = emptyList(),
    allDynamicResources: List<DynamicResourceEntity> = emptyList(),
    supportPhone: String = "",
    onOpenCounsellor: () -> Unit = {},
    onDismiss: () -> Unit,
    onSubmitAdmission: (
        studentName: String,
        fatherName: String,
        phone: String,
        email: String,
        cityState: String,
        courseName: String,
        qualification: String,
        emiRequired: Boolean,
        hostelRequired: Boolean,
        attachedDocs: List<String>,
        registrationFeeInr: Long
    ) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    // 0 = Admissions, 1 = 17 FREE Courses, 2 = AIBE Prep, 3 = AOR Prep, 4 = Judiciary Prep
    var activeTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 4)) }
    var showAdmissionForm by remember { mutableStateOf(false) }

    var selectedCourse by remember { mutableStateOf("BA.LL.B (5-Year Course)") }
    var studentName by remember { mutableStateOf(defaultName) }
    var fatherName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf(defaultPhone) }
    var email by remember { mutableStateOf(defaultEmail) }
    var cityState by remember { mutableStateOf("Uttar Pradesh") }
    var qualification by remember { mutableStateOf("12th Pass") }
    var qualificationExpanded by remember { mutableStateOf(false) }
    var stateExpanded by remember { mutableStateOf(false) }
    var emiRequired by remember { mutableStateOf(true) }
    var hostelRequired by remember { mutableStateOf(true) }
    var consentChecked by remember { mutableStateOf(true) }
    var attachedDocs by remember { mutableStateOf<List<String>>(emptyList()) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val openExternalUrl: (String) -> Unit = { url ->
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }
    }

    val docPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            val names = uris.map { extractDisplayName(context, it) }
            attachedDocs = (attachedDocs + names).distinct().take(8)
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
                .padding(horizontal = 16.dp)
                .navigationBarsPadding()
                .padding(bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Hero Header Card: VakeelDesk Academy
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.55f)),
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(LuxuryNavyObsidian, LuxuryNavyPrimary, Color(0xFF1D4380))
                            )
                        )
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (activeTab == 0 && showAdmissionForm) {
                            IconButton(
                                onClick = { showAdmissionForm = false },
                                modifier = Modifier.testTag("academy_form_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back to Academy Overview",
                                    tint = Color.White
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .background(LuxuryGold, RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.School,
                                    contentDescription = null,
                                    tint = VakilOnGold,
                                    modifier = Modifier.size(23.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (activeTab == 0 && showAdmissionForm) "Admission Application" else "VakeelDesk Academy",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = FrauncesFontFamily,
                                    fontSize = 18.sp
                                ),
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (activeTab == 0 && showAdmissionForm)
                                    "DBRAU Agra • 2026-27 Batch"
                                else
                                    "Courses • AIBE • AOR • Judiciary • Admissions",
                                style = MaterialTheme.typography.labelSmall,
                                color = LuxuryGoldLight,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close VakeelDesk Academy",
                            tint = Color.White
                        )
                    }
                }
            }

            // Clean Compact Tab Bar (hidden only while filling the dedicated admission form)
            if (!(activeTab == 0 && showAdmissionForm)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    listOf(
                        Triple(1, "FREE (${17 + customCourses.size})", "courses_tab_free"),
                        Triple(2, "AIBE", "courses_tab_aibe"),
                        Triple(3, "AOR", "courses_tab_aor"),
                        Triple(4, "Judiciary (24)", "courses_tab_judiciary"),
                        Triple(0, "Admissions", "courses_tab_admission")
                    ).forEach { (idx, label, tag) ->
                        val selected = activeTab == idx
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) LuxuryNavyPrimary else Color(0xFFF1F5F9),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (selected) LuxuryGold else Color(0xFFD5DFED)
                            ),
                            onClick = {
                                activeTab = idx
                                if (idx != 0) showAdmissionForm = false
                            },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag(tag)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    color = if (selected) LuxuryGoldLight else LuxuryNavyPrimary,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }

            when (activeTab) {
                0 -> {
                    if (!showAdmissionForm) {
                        // === ADMISSIONS OVERVIEW ===
                        val customPosterBitmap = rememberLocalImageBitmap(customPosterPath, maxDimensionPx = 1080)
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = LuxuryNavyObsidian,
                            shadowElevation = 4.dp,
                            border = BorderStroke(1.2.dp, LuxuryGold.copy(alpha = 0.65f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (customPosterBitmap != null) {
                                Image(
                                    bitmap = customPosterBitmap,
                                    contentDescription = "VakeelDesk Legal Academy Admission Poster",
                                    contentScale = ContentScale.FillWidth,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(18.dp))
                                )
                            } else {
                                Image(
                                    painter = painterResource(id = R.drawable.vakeeldesk_academy_poster),
                                    contentDescription = "VakeelDesk Legal Academy Admission 2026-27 Poster",
                                    contentScale = ContentScale.FillWidth,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(18.dp))
                                )
                            }
                        }

                        // Crisp White DBRAU Card with 3-column KPI Stats
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color.White,
                            shadowElevation = 3.dp,
                            border = BorderStroke(1.dp, LuxuryBorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(Color(0xFFECFDF5), RoundedCornerShape(10.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Verified,
                                            contentDescription = null,
                                            tint = VakilEmerald,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Dr. Bhimrao Ambedkar University, Agra",
                                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.5.sp),
                                            fontWeight = FontWeight.ExtraBold,
                                            color = LuxuryNavyObsidian
                                        )
                                        Text(
                                            text = "BA.LL.B (5-Yr) • LL.B (3-Yr) • LL.M (2-Yr)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = LuxuryRoyalBlue,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                // 3-Column KPI Stat Strip
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AcademyKpiBox(
                                        value = "₹2,000 / Mo",
                                        label = "Easy EMI Plan",
                                        accent = LuxuryNavyPrimary,
                                        bg = Color(0xFFF0F5FF),
                                        modifier = Modifier.weight(1f)
                                    )
                                    AcademyKpiBox(
                                        value = "₹1,000",
                                        label = "Reg. Fee",
                                        accent = Color(0xFF92400E),
                                        bg = Color(0xFFFFFBEB),
                                        modifier = Modifier.weight(1f)
                                    )
                                    AcademyKpiBox(
                                        value = "₹1,000",
                                        label = "Seat Block",
                                        accent = Color(0xFF065F46),
                                        bg = Color(0xFFECFDF5),
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                // Compact Checkmark Highlights
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(
                                        "Free Hostel Stay",
                                        "Bar Council Enrolment Track",
                                        "100% Transparent Fees (No Hidden Charges)"
                                    ).forEach { highlight ->
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = Color(0xFFF8FAFF),
                                            border = BorderStroke(1.dp, LuxuryGoldDeep.copy(alpha = 0.28f))
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CheckCircle,
                                                    contentDescription = null,
                                                    tint = VakilEmerald,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Text(
                                                    text = highlight,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                                    fontWeight = FontWeight.Bold,
                                                    color = LuxuryNavyPrimary
                                                )
                                            }
                                        }
                                    }
                                }

                                // Full-width Primary Admission Action
                                Button(
                                    onClick = { showAdmissionForm = true },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = LuxuryNavyPrimary,
                                        contentColor = LuxuryGoldLight
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("academy_apply_admission_button")
                                ) {
                                    Text(
                                        text = "Apply for Admission",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.5.sp,
                                        maxLines = 1
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                                }

                                // Single-line Amber Verification Advisory
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFFFFFBEB),
                                    border = BorderStroke(1.dp, VakilAmber.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState())
                                            .padding(horizontal = 8.dp, vertical = 7.dp),
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Rounded.Info,
                                            contentDescription = null,
                                            tint = Color(0xFF92400E),
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = "Verify fees, hostel allotment, and 75% attendance rules before paying.",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp, lineHeight = 12.sp),
                                            color = Color(0xFF92400E),
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }

                        // Quick Navigation to the 4 Academy Tracks (FREE, AIBE, AOR, Judiciary)
                        Text(
                            text = "Explore Learning Tracks",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryNavyPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AcademyQuickJumpButton(
                                label = "FREE Courses",
                                icon = Icons.Rounded.MenuBook,
                                accent = Color(0xFF065F46),
                                onClick = { activeTab = 1 },
                                testTag = "academy_jump_free",
                                modifier = Modifier.weight(1f)
                            )
                            AcademyQuickJumpButton(
                                label = "AIBE Prep",
                                icon = Icons.Rounded.Quiz,
                                accent = LuxuryNavyPrimary,
                                onClick = { activeTab = 2 },
                                testTag = "academy_jump_aibe",
                                modifier = Modifier.weight(1f)
                            )
                            AcademyQuickJumpButton(
                                label = "AOR Prep",
                                icon = Icons.Rounded.Verified,
                                accent = Color(0xFF7C3AED),
                                onClick = { activeTab = 3 },
                                testTag = "academy_jump_aor",
                                modifier = Modifier.weight(1f)
                            )
                            AcademyQuickJumpButton(
                                label = "Judiciary",
                                icon = Icons.Rounded.Balance,
                                accent = Color(0xFF9A3412),
                                onClick = { activeTab = 4 },
                                testTag = "academy_jump_judiciary",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        // === DEDICATED ADMISSION APPLICATION FORM (Matches WA0055 Target Design) ===
                        Text(
                            text = "Select Law Program *",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = LuxuryNavyPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                "BA.LL.B (5-Year Course)" to "BA.LL.B (5-Yr)",
                                "LL.B (3-Year Course)" to "LL.B (3-Yr)",
                                "LL.M (2-Year Postgraduate)" to "LL.M (2-Yr)"
                            ).forEach { (fullName, shortLabel) ->
                                val selected = selectedCourse == fullName
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) LuxuryNavyPrimary else Color(0xFFF4F7FC),
                                    border = BorderStroke(
                                        width = if (selected) 1.3.dp else 1.dp,
                                        color = if (selected) LuxuryGold else LuxuryBorderSubtle
                                    ),
                                    onClick = { selectedCourse = fullName },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("course_program_${shortLabel.lowercase().replace(Regex("[^a-z0-9]"), "_")}")
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                                        Text(
                                            text = shortLabel,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (selected) LuxuryGoldLight else LuxuryNavyPrimary,
                                            maxLines = 1,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = studentName,
                            onValueChange = { studentName = it.take(80) },
                            label = { Text("Full Name (as per 10th Marksheet) *") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("course_student_name_input")
                        )

                        OutlinedTextField(
                            value = fatherName,
                            onValueChange = { fatherName = it.take(80) },
                            label = { Text("Father / Guardian Name *") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = phone,
                            onValueChange = { raw -> phone = raw.filter { it.isDigit() || it == ' ' }.take(14) },
                            label = { Text("Mobile Number (WhatsApp) *") },
                            prefix = { Text("+91 ", fontWeight = FontWeight.Bold, color = LuxuryNavyPrimary) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("course_phone_input")
                        )

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it.take(100) },
                            label = { Text("Email Address *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Highest Qualification Dropdown
                        ExposedDropdownMenuBox(
                            expanded = qualificationExpanded,
                            onExpandedChange = { qualificationExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = qualification,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Highest Qualification *") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = qualificationExpanded) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                                    .testTag("course_qualification_dropdown")
                            )
                            ExposedDropdownMenu(
                                expanded = qualificationExpanded,
                                onDismissRequest = { qualificationExpanded = false }
                            ) {
                                listOf("12th Pass", "12th Appearing", "Graduate (Any Stream)", "Postgraduate", "Other")
                                    .forEach { q ->
                                        DropdownMenuItem(
                                            text = { Text(q) },
                                            onClick = {
                                                qualification = q
                                                qualificationExpanded = false
                                            }
                                        )
                                    }
                            }
                        }

                        // State / City Dropdown
                        ExposedDropdownMenuBox(
                            expanded = stateExpanded,
                            onExpandedChange = { stateExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = cityState,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("State / City *") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = stateExpanded) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                                    .testTag("course_state_dropdown")
                            )
                            ExposedDropdownMenu(
                                expanded = stateExpanded,
                                onDismissRequest = { stateExpanded = false }
                            ) {
                                VakilsearchCatalog.indianStates.forEach { st ->
                                    DropdownMenuItem(
                                        text = { Text(st) },
                                        onClick = {
                                            cityState = st
                                            stateExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        // EMI & Free Hostel Compact Toggles
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFF6F9FF),
                            border = BorderStroke(1.dp, Color(0xFFDCE6F5)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "Easy EMI Plan (₹2,000/month)",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = LuxuryNavyPrimary
                                    )
                                    Switch(checked = emiRequired, onCheckedChange = { emiRequired = it })
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "Free Hostel Stay Required",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = LuxuryNavyPrimary
                                    )
                                    Switch(checked = hostelRequired, onCheckedChange = { hostelRequired = it })
                                }
                            }
                        }

                        // Dashed-Border Document Upload Box (Zero-permission SAF picker)
                        val dashColor = LuxuryRoyalBlue.copy(alpha = 0.5f)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFF8FAFF))
                                .drawBehind {
                                    drawRoundRect(
                                        color = dashColor,
                                        cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                                        style = Stroke(
                                            width = 1.5.dp.toPx(),
                                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                                        )
                                    )
                                }
                                .clickable { docPickerLauncher.launch(arrayOf("application/pdf", "image/*")) }
                                .padding(horizontal = 14.dp, vertical = 16.dp)
                                .testTag("course_upload_docs_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CloudUpload,
                                    contentDescription = "Upload Documents",
                                    tint = LuxuryRoyalBlue,
                                    modifier = Modifier.size(26.dp)
                                )
                                Text(
                                    text = "Upload Photo & 10th/12th Marksheet (Optional)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = LuxuryNavyPrimary,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Tap to attach PDF or Images (up to 8 files)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LuxuryNavySecondary.copy(alpha = 0.72f)
                                )
                            }
                        }

                        if (attachedDocs.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                attachedDocs.forEach { docName ->
                                    InputChip(
                                        selected = true,
                                        onClick = { attachedDocs = attachedDocs - docName },
                                        label = { Text(docName.take(26), maxLines = 1) },
                                        trailingIcon = {
                                            Icon(Icons.Rounded.Close, contentDescription = "Remove $docName", modifier = Modifier.size(14.dp))
                                        }
                                    )
                                }
                            }
                        }

                        // Compact Summary Strip
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = LuxuryNavyObsidian,
                            border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Reg. Fee: ₹1,000  |  Easy EMI: ₹2,000/mo  |  Seat Booking: ₹1,000",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                fontWeight = FontWeight.ExtraBold,
                                color = LuxuryGoldLight,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 10.dp)
                            )
                        }

                        // Agreement Checkbox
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
                                text = "I confirm the above details are accurate and agree to be contacted regarding admission counselling.",
                                style = MaterialTheme.typography.bodySmall,
                                color = LuxuryNavyPrimary
                            )
                        }

                        if (errorText != null) {
                            Text(errorText ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }

                        Button(
                            onClick = {
                                when {
                                    studentName.trim().isEmpty() -> errorText = "Please enter student full name."
                                    fatherName.trim().isEmpty() -> errorText = "Please enter father's or guardian's name."
                                    phone.count { it.isDigit() } < 10 -> errorText = "Please enter a valid 10-digit mobile number."
                                    !consentChecked -> errorText = "Please accept the declaration checkbox to continue."
                                    else -> {
                                        errorText = null
                                        onSubmitAdmission(
                                            studentName.trim(),
                                            fatherName.trim(),
                                            if (phone.trim().startsWith("+91")) phone.trim() else "+91 ${phone.trim()}",
                                            email.trim(),
                                            cityState.trim(),
                                            selectedCourse,
                                            qualification.trim(),
                                            emiRequired,
                                            hostelRequired,
                                            attachedDocs,
                                            1000L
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
                                .testTag("law_course_submit_button")
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(modifier = Modifier.size(22.dp), color = VakilOnGold, strokeWidth = 2.dp)
                            } else {
                                Text("Submit Admission Form", fontWeight = FontWeight.ExtraBold)
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                        }

                        var showHelpDialog by remember { mutableStateOf(false) }
                        val supportEmail = com.example.data.AppButtonControlConfig.DEFAULT_SUPPORT_EMAIL
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = {
                                    runCatching {
                                        val mailIntent = Intent(
                                            Intent.ACTION_SENDTO,
                                            Uri.parse("mailto:$supportEmail?subject=" + Uri.encode("VakeelDesk Academy Admission Help"))
                                        )
                                        context.startActivity(mailIntent)
                                    }.onFailure {
                                        showHelpDialog = true
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, LuxuryRoyalBlue.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("academy_help_email_button")
                            ) {
                                Icon(Icons.Rounded.Email, contentDescription = "Email Support", tint = LuxuryRoyalBlue, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Need Help? Email", color = LuxuryRoyalBlue, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            OutlinedButton(
                                onClick = {
                                    val cleanNum = supportPhone.filter { it.isDigit() || it == '+' }
                                    if (cleanNum.length >= 8) {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleanNum")))
                                        }.onFailure { showHelpDialog = true }
                                    } else {
                                        showHelpDialog = true
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, LuxurySuccess.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("academy_help_call_button")
                            ) {
                                Icon(Icons.Rounded.Call, contentDescription = "Call Support", tint = LuxurySuccess, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Call Desk", color = LuxurySuccess, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        if (showHelpDialog) {
                            AlertDialog(
                                onDismissRequest = { showHelpDialog = false },
                                title = { Text("Academy Admission Help", fontWeight = FontWeight.ExtraBold) },
                                text = {
                                    val phoneLine = if (supportPhone.isNotBlank()) "Phone: $supportPhone\n" else "Phone line can be set from Admin → Buttons & Links.\n"
                                    Text("${phoneLine}Email: $supportEmail\n\nTap Email Support to write directly to the VakeelDesk Academy admissions desk.")
                                },
                                confirmButton = {
                                    TextButton(onClick = {
                                        showHelpDialog = false
                                        runCatching {
                                            context.startActivity(
                                                Intent(
                                                    Intent.ACTION_SENDTO,
                                                    Uri.parse("mailto:$supportEmail?subject=" + Uri.encode("VakeelDesk Academy Admission Help"))
                                                )
                                            )
                                        }
                                    }) { Text("Email Support", fontWeight = FontWeight.Bold) }
                                },
                                dismissButton = {
                                    TextButton(onClick = { showHelpDialog = false }) { Text("Close") }
                                }
                            )
                        }
                    }
                }
                1 -> FreeCoursesAcademyTab(customCourses = customCourses, onOpenUrl = openExternalUrl)
                2 -> AibeAcademyTab(
                    customAibePyqs = allDynamicResources.filter { it.resourceType == "AIBE_PYQ" },
                    customAibeSyllabus = allDynamicResources.filter { it.resourceType == "AIBE_SYLLABUS" },
                    onOpenUrl = openExternalUrl
                )
                3 -> AorPreparationTab(onOpenUrl = openExternalUrl)
                else -> JudiciaryResourcesTab(
                    customLatestJudgements = allDynamicResources.filter { it.resourceType == "LATEST_JUDGEMENT" },
                    onOpenUrl = openExternalUrl
                )
            }

            if (activeTab != 0) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Transparent,
                    shadowElevation = 4.dp,
                    border = BorderStroke(1.5.dp, LuxuryGold),
                    onClick = {
                        activeTab = 0
                        showAdmissionForm = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("academy_bottom_admission_cta")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        LuxuryNavyObsidian,
                                        LuxuryNavyPrimary,
                                        LuxuryNavySecondary
                                    )
                                )
                            )
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(LuxuryGold.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.School,
                                contentDescription = null,
                                tint = LuxuryGold,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ADMISSIONS OPEN",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = LuxuryGold,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = "Admission Registration (DBRAU Agra)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "BA.LL.B 5-Yr • ₹2,000/mo EMI • Free Hostel",
                                style = MaterialTheme.typography.labelSmall,
                                color = LuxuryGoldLight,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = VakilGold,
                            shadowElevation = 2.dp
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = "Apply",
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
    }
}

@Composable
private fun AcademyKpiBox(
    value: String,
    label: String,
    accent: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.22f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                fontWeight = FontWeight.ExtraBold,
                color = accent,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                fontWeight = FontWeight.SemiBold,
                color = LuxuryNavySecondary.copy(alpha = 0.8f),
                maxLines = 1,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun AcademyQuickJumpButton(
    label: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.24f)),
        shadowElevation = 2.dp,
        onClick = onClick,
        modifier = modifier.testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(accent.copy(alpha = 0.11f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(19.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                fontWeight = FontWeight.ExtraBold,
                color = LuxuryNavyObsidian,
                maxLines = 1,
                textAlign = TextAlign.Center,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
