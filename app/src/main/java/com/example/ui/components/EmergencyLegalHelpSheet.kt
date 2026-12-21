package com.example.ui.components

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material.icons.rounded.FireTruck
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocalPolice
import androidx.compose.material.icons.rounded.NoCrash
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ExpertSpecialist
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.LuxuryBackground
import com.example.ui.theme.LuxuryBorderSubtle
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryGoldChampagne
import com.example.ui.theme.LuxuryNavyObsidian
import com.example.ui.theme.LuxuryNavyPrimary
import com.example.ui.theme.LuxuryNavySecondary
import com.example.ui.theme.LuxuryOrange
import com.example.ui.theme.LuxuryPinkGold
import com.example.ui.theme.LuxuryRoyalBlue
import com.example.ui.theme.LuxurySuccess
import com.example.ui.theme.LuxuryTeal
import com.example.ui.theme.LuxuryViolet
import com.example.ui.theme.VakilAmber
import com.example.ui.theme.VakilCrimson
import com.example.ui.theme.VakilCrimsonSoft
import com.example.ui.theme.VakilOnGold

data class GovtHelplineItem(
    val id: String,
    val title: String,
    val number: String,
    val alternateNumber: String? = null,
    val hindiPurpose: String,
    val englishPurpose: String,
    val icon: ImageVector,
    val accent: Color
)

private val nationalLegalEmergencyHelplines = listOf(
    GovtHelplineItem("erss", "All-in-One Emergency (ERSS)", "112", null, "सभी आपातकालीन सहायता", "National Emergency Response", Icons.Rounded.Emergency, Color(0xFFB91C1C)),
    GovtHelplineItem("nalsa", "NALSA Legal Aid Helpline", "15100", null, "मुफ्त कानूनी सहायता", "Free Legal Aid & Advice", Icons.Rounded.Gavel, LuxuryNavyPrimary),
    GovtHelplineItem("police", "Police Emergency", "100", "112", "पुलिस सहायता (112 भी)", "Emergency Police Support", Icons.Rounded.LocalPolice, Color(0xFF1D4ED8)),
    GovtHelplineItem("women_police", "Women Police Helpline", "1091", null, "महिला पुलिस सहायता", "Women Police Protection", Icons.Rounded.Shield, LuxuryPinkGold),
    GovtHelplineItem("women_helpline", "Women Helpline", "181", null, "महिला हेल्पलाइन 24×7", "Women Safety & Rescue", Icons.Rounded.VolunteerActivism, Color(0xFFDB2777)),
    GovtHelplineItem("child", "Child Helpline", "1098", null, "चाइल्ड हेल्पलाइन", "Child Protection & Aid", Icons.Rounded.HealthAndSafety, LuxuryOrange),
    GovtHelplineItem("cyber_fraud", "Cyber Financial Fraud", "1930", null, "साइबर क्राइम व धोखाधड़ी", "Report Online Fraud 24×7", Icons.Rounded.Bolt, LuxuryViolet),
    GovtHelplineItem("cyber_old", "Legacy Cyber Fraud Line", "155260", "1930", "पुराना नंबर; 1930 इस्तेमाल करें", "Older Cyber Line (Use 1930)", Icons.Rounded.SupportAgent, LuxuryNavySecondary),
    GovtHelplineItem("senior_citizen", "Elderly Citizen Helpline", "14567", null, "बुजुर्गों की सहायता (Elder Line)", "Senior Care, Pension & Legal", Icons.Rounded.VolunteerActivism, LuxuryTeal),
    GovtHelplineItem("tele_manas", "Tele-MANAS Mental Health", "14416", null, "मानसिक स्वास्थ्य सहायता", "24×7 Mental Health Support", Icons.Rounded.HealthAndSafety, Color(0xFF0F766E))
)

private val specialCitizenSupportHelplines = listOf(
    GovtHelplineItem("tele_law", "Tele-Law Legal Assistance", "14454", null, "टेली-लॉ कानूनी सहायता", "Pre-Litigation Legal Advice", Icons.Rounded.Gavel, LuxuryRoyalBlue),
    GovtHelplineItem("human_rights", "NHRC Human Rights Helpline", "14433", null, "मानवाधिकार शिकायत", "National Human Rights Comm.", Icons.Rounded.HealthAndSafety, LuxuryViolet),
    GovtHelplineItem("consumer", "National Consumer Helpline", "1915", null, "ग्राहक शिकायत", "Consumer Grievance & Fraud", Icons.Rounded.SupportAgent, LuxuryRoyalBlue),
    GovtHelplineItem("disaster", "State Disaster Relief", "1070", null, "राज्य आपदा सहायता", "State Disaster Management", Icons.Rounded.Emergency, VakilAmber),
    GovtHelplineItem("ambulance", "National Ambulance Service", "102", null, "मेडिकल इमरजेंसी", "Emergency Medical Ambulance", Icons.Rounded.LocalHospital, VakilCrimson),
    GovtHelplineItem("fire", "Fire Emergency", "101", null, "आग लगने पर", "Fire Brigade & Rescue", Icons.Rounded.FireTruck, LuxuryOrange),
    GovtHelplineItem("road_accident", "Road Accident Helpline", "1073", null, "सड़क दुर्घटना सहायता", "Highway & Accident Rescue", Icons.Rounded.NoCrash, VakilAmber),
    GovtHelplineItem("manas_narcotics", "MANAS Narcotics Helpline", "1933", null, "नशा निरोधक हेल्पलाइन", "National Narcotics Helpline", Icons.Rounded.Shield, Color(0xFF991B1B))
)

private val indianGovtHelplines = nationalLegalEmergencyHelplines + specialCitizenSupportHelplines

private val emergencyCategories = listOf(
    "Arrest / Bail Urgent",
    "Police Station / FIR Help",
    "Women / Domestic Safety",
    "Road Accident / MACT",
    "Urgent Court Stay / Notice"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyLegalHelpSheet(
    availableExperts: List<ExpertSpecialist>,
    defaultName: String,
    defaultPhone: String,
    isBusy: Boolean,
    onSubmitEmergencyRequest: (
        fullName: String,
        phone: String,
        city: String,
        emergencyType: String,
        details: String,
        onDone: () -> Unit
    ) -> Unit,
    onConnectExpert: (ExpertSpecialist) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedCategory by remember { mutableStateOf(emergencyCategories.first()) }
    var fullName by remember { mutableStateOf(defaultName) }
    var phone by remember { mutableStateOf(defaultPhone) }
    var city by remember { mutableStateOf("Delhi NCR") }
    var details by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    fun dialNumber(num: String) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$num"))
        context.startActivity(intent)
    }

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
                .testTag("emergency_legal_help_sheet")
        ) {
            // High-Contrast Urgent SOS Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFF7F1D1D), Color(0xFFB91C1C), LuxuryNavyObsidian)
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
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Emergency,
                                contentDescription = null,
                                tint = LuxuryGold,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Emergency Legal Help & SOS",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = FrauncesFontFamily,
                                    fontSize = 18.sp
                                ),
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "तत्काल कानूनी सहायता • Priority Advocate + Govt Helplines",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = LuxuryGoldChampagne
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close emergency help", tint = Color.White)
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Government Helplines (All 8 Official Indian Helplines with 1-Tap Dial)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "अन्य महत्वपूर्ण सरकारी हेल्पलाइन (India)",
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = FrauncesFontFamily),
                                fontWeight = FontWeight.Bold,
                                color = LuxuryNavyObsidian
                            )
                            Text(
                                text = "Tap any number to dial immediately (24×7 Toll-Free)",
                                style = MaterialTheme.typography.labelSmall,
                                color = LuxuryNavySecondary.copy(alpha = 0.75f)
                            )
                        }
                    }

                    Text(
                        text = "1. National Legal & Emergency Helplines (${nationalLegalEmergencyHelplines.size})",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = LuxuryNavyObsidian
                    )
                    nationalLegalEmergencyHelplines.forEach { helpline ->
                        GovtHelplineRowCard(helpline = helpline, onDial = ::dialNumber)
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "2. Special Legal & Citizen Support (${specialCitizenSupportHelplines.size})",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = LuxuryNavyObsidian
                    )
                    specialCitizenSupportHelplines.forEach { helpline ->
                        GovtHelplineRowCard(helpline = helpline, onDial = ::dialNumber)
                    }
                }

                // 2. Priority Emergency Legal Consultation Form
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    border = BorderStroke(1.2.dp, VakilCrimson.copy(alpha = 0.35f)),
                    shadowElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Bolt, contentDescription = null, tint = VakilCrimson, modifier = Modifier.size(18.dp))
                            Text(
                                text = "Priority Emergency Advocate Request",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = LuxuryNavyObsidian
                            )
                        }
                        Text(
                            text = "प्राथमिकता के आधार पर तुरंत कानूनी परामर्श — Bar-verified advocate callback in under 5 minutes.",
                            style = MaterialTheme.typography.bodySmall,
                            color = LuxuryNavySecondary.copy(alpha = 0.78f)
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            emergencyCategories.forEach { cat ->
                                val selected = selectedCategory == cat
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (selected) VakilCrimson else Color(0xFFFFF5F5),
                                    border = BorderStroke(1.dp, if (selected) VakilCrimson else VakilCrimson.copy(alpha = 0.28f)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable { selectedCategory = cat }
                                ) {
                                    Text(
                                        text = cat,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) Color.White else VakilCrimson,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it.take(80) },
                            label = { Text("Your Full Name *") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("emergency_name_input")
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { raw -> phone = raw.filter { it.isDigit() || it == '+' || it == ' ' }.take(20) },
                                label = { Text("Mobile Number *") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1.1f)
                                    .testTag("emergency_phone_input")
                            )
                            OutlinedTextField(
                                value = city,
                                onValueChange = { city = it.take(50) },
                                label = { Text("City / Station") },
                                singleLine = true,
                                modifier = Modifier.weight(0.9f)
                            )
                        }
                        OutlinedTextField(
                            value = details,
                            onValueChange = { details = it.take(350) },
                            label = { Text("Brief Emergency Situation *") },
                            placeholder = { Text("e.g., Police station inquiry / Urgent anticipatory bail needed...") },
                            minLines = 2,
                            maxLines = 4,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("emergency_details_input")
                        )

                        if (errorText != null) {
                            Text(errorText.orEmpty(), color = VakilCrimson, style = MaterialTheme.typography.bodySmall)
                        }

                        Button(
                            onClick = {
                                when {
                                    fullName.trim().isEmpty() -> errorText = "Enter your full name."
                                    phone.count { it.isDigit() } < 8 -> errorText = "Enter a valid mobile number."
                                    details.trim().isEmpty() -> errorText = "Briefly describe your urgent legal issue."
                                    else -> {
                                        errorText = null
                                        onSubmitEmergencyRequest(
                                            fullName.trim(),
                                            phone.trim(),
                                            city.trim().ifEmpty { "India" },
                                            selectedCategory,
                                            details.trim()
                                        ) {
                                            onDismiss()
                                        }
                                    }
                                }
                            },
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VakilCrimson,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("emergency_submit_btn")
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Rounded.Emergency, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Request Priority Emergency Callback", fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }

                // 3. Available On-Duty Advocates Now
                if (availableExperts.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Available Advocates On Duty Now",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryNavyObsidian
                        )
                        availableExperts.take(4).forEach { expert ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, LuxuryBorderSubtle),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    AvatarMonogram(
                                        name = expert.name,
                                        containerColor = LuxuryNavyPrimary,
                                        contentColor = LuxuryGold
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = expert.name,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = LuxuryNavyObsidian,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${expert.practiceArea} • ${expert.city} • ${expert.experienceYears} yrs",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = LuxuryNavySecondary.copy(alpha = 0.74f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "● ${expert.nextAvailable}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = LuxurySuccess
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = LuxuryGold,
                                        modifier = Modifier.luxuryBounceClick { onConnectExpert(expert) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Rounded.Gavel, contentDescription = null, tint = VakilOnGold, modifier = Modifier.size(13.dp))
                                            Text("Consult", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = VakilOnGold)
                                        }
                                    }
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

@Composable
private fun GovtHelplineRowCard(
    helpline: GovtHelplineItem,
    onDial: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, helpline.accent.copy(alpha = 0.25f)),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("helpline_card_${helpline.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(helpline.accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = helpline.icon,
                    contentDescription = helpline.title,
                    tint = helpline.accent,
                    modifier = Modifier.size(18.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = helpline.title,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                    fontWeight = FontWeight.ExtraBold,
                    color = LuxuryNavyObsidian,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${helpline.hindiPurpose} • ${helpline.englishPurpose}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = LuxuryNavySecondary.copy(alpha = 0.78f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = helpline.accent,
                    modifier = Modifier
                        .luxuryBounceClick { onDial(helpline.number) }
                        .testTag("dial_helpline_${helpline.number}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Call,
                            contentDescription = "Call ${helpline.title} ${helpline.number}",
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = helpline.number,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }
                if (helpline.alternateNumber != null) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = VakilCrimsonSoft,
                        border = BorderStroke(1.dp, VakilCrimson.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .luxuryBounceClick { onDial(helpline.alternateNumber) }
                            .testTag("dial_helpline_${helpline.alternateNumber}")
                    ) {
                        Text(
                            text = helpline.alternateNumber,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = VakilCrimson,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }
    }
}
