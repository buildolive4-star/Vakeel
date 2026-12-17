package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FreeLegalCourse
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
import com.example.ui.theme.VakilEmerald
import com.example.ui.theme.VakilGold
import com.example.ui.theme.VakilOnGold

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LawCoursesSheet(
    defaultName: String,
    defaultPhone: String,
    defaultEmail: String,
    isBusy: Boolean,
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
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Admission Desk, 1 = Free Courses

    var selectedCourse by remember { mutableStateOf("BA.LL.B (5-Year Course)") }
    var studentName by remember { mutableStateOf(defaultName) }
    var fatherName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf(defaultPhone) }
    var email by remember { mutableStateOf(defaultEmail) }
    var cityState by remember { mutableStateOf("Delhi NCR / Uttar Pradesh") }
    var qualification by remember { mutableStateOf("12th Pass") }
    var emiRequired by remember { mutableStateOf(true) }
    var hostelRequired by remember { mutableStateOf(true) }
    var attachedDocs by remember { mutableStateOf<List<String>>(emptyList()) }
    var errorText by remember { mutableStateOf<String?>(null) }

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
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Header Card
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
                        .padding(horizontal = 14.dp, vertical = 12.dp),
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
                                .size(42.dp)
                                .background(LuxuryGold, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.School,
                                contentDescription = null,
                                tint = VakilOnGold,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Law Courses & Admissions",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = FrauncesFontFamily,
                                    fontSize = 18.5.sp
                                ),
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "BA.LL.B / LL.M Admission + FREE Legal Courses",
                                style = MaterialTheme.typography.labelSmall,
                                color = LuxuryGoldLight
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close Law Courses",
                            tint = Color.White
                        )
                    }
                }
            }

            // Segmented Switcher
            LuxurySegmentedBar(
                tabs = listOf(
                    LuxurySegmentTab("Admission (₹1,000)", "courses_tab_admission"),
                    LuxurySegmentTab("FREE Courses (${VakilsearchCatalog.freeLegalCourses.size})", "courses_tab_free")
                ),
                selectedIndex = activeTab,
                onSelect = { activeTab = it }
            )

            if (activeTab == 0) {
                // Featured University Tie-Up Card
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFFFFFBF0),
                    border = BorderStroke(1.2.dp, LuxuryGold.copy(alpha = 0.65f)),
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
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = null,
                                tint = VakilEmerald,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Dr. Bhimrao Ambedkar University",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = LuxuryNavyPrimary
                                )
                                Text(
                                    text = "University Tie-Up • BA.LL.B (5-Yr) • LL.B • LL.M",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LuxuryRoyalBlue,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                "Registration Fee: ₹1,000 Only",
                                "Total 1-Year Fee: ₹25,000",
                                "Univ. Seat Block: ₹2,000",
                                "Monthly EMI Available",
                                "Non-Attending Option",
                                "Free Hostel Stay",
                                "Bar Council License Eligible",
                                "No Hidden Charges"
                            ).forEach { highlight ->
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.White,
                                    border = BorderStroke(1.dp, LuxuryGoldDeep.copy(alpha = 0.35f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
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
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                            fontWeight = FontWeight.Bold,
                                            color = LuxuryNavyPrimary
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse(VakilsearchCatalog.AMBEDKAR_UNIVERSITY_URL))
                                    )
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, LuxuryRoyalBlue),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("open_university_link_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "View Dr. Bhimrao Ambedkar University Info",
                                fontWeight = FontWeight.Bold,
                                color = LuxuryRoyalBlue
                            )
                        }
                    }
                }

                // Course Selector
                Text(
                    text = "Select Law Program *",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = LuxuryNavyPrimary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "BA.LL.B (5-Year Course)",
                        "LL.B (3-Year Course)",
                        "LL.M (2-Year Postgraduate)"
                    ).forEach { course ->
                        LuxuryFilterChip(
                            selected = selectedCourse == course,
                            onClick = { selectedCourse = course },
                            label = course
                        )
                    }
                }

                // Admission Form Fields
                OutlinedTextField(
                    value = studentName,
                    onValueChange = { studentName = it.take(80) },
                    label = { Text("Student Full Name *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("course_student_name_input")
                )
                OutlinedTextField(
                    value = fatherName,
                    onValueChange = { fatherName = it.take(80) },
                    label = { Text("Father's / Guardian Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { raw -> phone = raw.filter { it.isDigit() || it == '+' || it == ' ' }.take(20) },
                        label = { Text("Mobile / WhatsApp *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("course_phone_input")
                    )
                    OutlinedTextField(
                        value = qualification,
                        onValueChange = { qualification = it.take(40) },
                        label = { Text("Last Qualification") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it.take(100) },
                        label = { Text("Email Address") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = cityState,
                        onValueChange = { cityState = it.take(60) },
                        label = { Text("City / State") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                // EMI & Free Hostel Toggles
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFF6F9FF),
                    border = BorderStroke(1.dp, Color(0xFFDCE6F5)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Monthly EMI Plan", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = LuxuryNavyPrimary)
                                Text("Pay ₹25,000/yr in easy monthly installments", style = MaterialTheme.typography.labelSmall, color = LuxuryNavySecondary.copy(alpha = 0.72f))
                            }
                            Switch(checked = emiRequired, onCheckedChange = { emiRequired = it })
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Free Hostel Stay", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = LuxuryNavyPrimary)
                                Text("Hostel stay without any extra charge", style = MaterialTheme.typography.labelSmall, color = LuxuryNavySecondary.copy(alpha = 0.72f))
                            }
                            Switch(checked = hostelRequired, onCheckedChange = { hostelRequired = it })
                        }
                    }
                }

                // Document Upload (Zero-permission SAF picker)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFF8FAFF),
                    border = BorderStroke(1.dp, LuxuryBorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Upload Admission Documents (Optional)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = LuxuryNavyPrimary
                                )
                                Text(
                                    text = "10th / 12th Marksheet, Aadhaar, Passport Photo (PDF/Image)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LuxuryNavySecondary.copy(alpha = 0.72f)
                                )
                            }
                            OutlinedButton(
                                onClick = { docPickerLauncher.launch(arrayOf("application/pdf", "image/*")) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("course_upload_docs_button")
                            ) {
                                Icon(Icons.Rounded.AttachFile, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Upload", fontWeight = FontWeight.Bold)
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
                    }
                }

                if (errorText != null) {
                    Text(errorText ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Button(
                    onClick = {
                        when {
                            studentName.trim().isEmpty() -> errorText = "Please enter student full name."
                            fatherName.trim().isEmpty() -> errorText = "Please enter father's or guardian's name."
                            phone.count { it.isDigit() } < 8 -> errorText = "Please enter a valid mobile number."
                            else -> {
                                errorText = null
                                onSubmitAdmission(
                                    studentName.trim(),
                                    fatherName.trim(),
                                    phone.trim(),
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
                        Text("Register & Pay ₹1,000 (Razorpay)", fontWeight = FontWeight.ExtraBold)
                    }
                }

                // Quick Jump to Free Legal Courses
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFECFDF5),
                    border = BorderStroke(1.dp, LuxurySuccess.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Want Completely FREE Legal Courses?",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = LuxuryNavyPrimary
                            )
                            Text(
                                text = "${VakilsearchCatalog.freeLegalCourses.size} free Govt & NLU legal knowledge portals inside.",
                                style = MaterialTheme.typography.labelSmall,
                                color = LuxuryNavySecondary.copy(alpha = 0.78f)
                            )
                        }
                        OutlinedButton(
                            onClick = { activeTab = 1 },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, LuxurySuccess)
                        ) {
                            Text("View FREE", color = LuxurySuccess, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            } else {
                // FREE Legal Knowledge Courses Tab
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFECFDF5),
                    border = BorderStroke(1.dp, LuxurySuccess.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(LuxurySuccess.copy(alpha = 0.16f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = LuxurySuccess, modifier = Modifier.size(20.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "100% FREE Legal Knowledge Courses",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = LuxuryNavyPrimary
                            )
                            Text(
                                text = "Official Govt of India SWAYAM, DoJ, NLU & Parliament portals — zero cost.",
                                style = MaterialTheme.typography.labelSmall,
                                color = LuxuryNavySecondary.copy(alpha = 0.78f)
                            )
                        }
                    }
                }

                VakilsearchCatalog.freeLegalCourses.forEach { course ->
                    FreeLegalCourseCard(
                        course = course,
                        onOpenLink = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(course.url)))
                            }
                        }
                    )
                }
            }

            DesireKidsTrustFooter(darkBackground = false)
        }
    }
}

@Composable
private fun FreeLegalCourseCard(
    course: FreeLegalCourse,
    onOpenLink: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, Color(0xFFDCE6F5)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("free_course_${course.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = LuxurySuccess.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "FREE • ${course.level.uppercase()}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        fontWeight = FontWeight.ExtraBold,
                        color = LuxurySuccess,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = course.duration,
                    style = MaterialTheme.typography.labelSmall,
                    color = LuxuryNavySecondary.copy(alpha = 0.7f),
                    fontWeight = FontWeight.SemiBold
                )
            }
            Text(
                text = course.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = LuxuryNavyPrimary
            )
            Text(
                text = course.provider,
                style = MaterialTheme.typography.labelSmall,
                color = LuxuryRoyalBlue,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = course.summary,
                style = MaterialTheme.typography.bodySmall,
                color = LuxuryNavySecondary.copy(alpha = 0.8f)
            )
            OutlinedButton(
                onClick = onOpenLink,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, LuxuryRoyalBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Start Free Course", fontWeight = FontWeight.ExtraBold, color = LuxuryRoyalBlue)
            }
        }
    }
}
