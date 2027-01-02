package com.example.ui.components

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DirectoryAdvocate
import com.example.data.ExpertSpecialist
import com.example.data.ProfessionalProfileEntity
import com.example.data.VisitingCardEntity
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.LuxuryBorderSubtle
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryGoldChampagne
import com.example.ui.theme.LuxuryNavyObsidian
import com.example.ui.theme.LuxuryNavyPrimary
import com.example.ui.theme.LuxuryNavySecondary
import com.example.ui.theme.VakilGold
import com.example.ui.theme.VakilOnGold

data class AdvocateVisitingCardData(
    val name: String,
    val titleSubtitle: String,
    val courtLocation: String,
    val enrollmentNumber: String,
    val chamberAddress: String,
    val phone: String = "",
    val email: String = "",
    val practiceArea: String = "",
    val experienceLabel: String = "",
    val isVerified: Boolean = true,
    val photoPath: String = ""
)

fun ProfessionalProfileEntity.toVisitingCardData(): AdvocateVisitingCardData {
    val cleanRole = when (role.uppercase()) {
        "CA" -> "CHARTERED ACCOUNTANT & TAX ADVISOR"
        "CS" -> "COMPANY SECRETARY & COMPLIANCE EXPERT"
        "IP_ATTORNEY" -> "IP ATTORNEY & TRADEMARK CONSULTANT"
        else -> "ADVOCATE & LEGAL CONSULTANT"
    }
    val exp = if (experienceYears > 0) "$experienceYears+ yrs experience" else ""
    return AdvocateVisitingCardData(
        name = name,
        titleSubtitle = cleanRole,
        courtLocation = city.ifBlank { "India" },
        enrollmentNumber = licenseNumber.ifBlank { "Verified Partner" },
        chamberAddress = listOfNotNull(
            practiceArea.takeIf { it.isNotBlank() },
            city.takeIf { it.isNotBlank() }
        ).joinToString(" • ").ifBlank { "Registered Chamber • VakeelDesk Network" },
        phone = phone.trim(),
        email = email.trim(),
        practiceArea = practiceArea,
        experienceLabel = exp,
        isVerified = verificationStatus.equals("APPROVED", ignoreCase = true) || isTicketVerified,
        photoPath = photoPath
    )
}

fun ExpertSpecialist.toVisitingCardData(): AdvocateVisitingCardData {
    val cleanRole = when (role.key.uppercase()) {
        "CA" -> "CHARTERED ACCOUNTANT & TAX ADVISOR"
        "CS" -> "COMPANY SECRETARY & COMPLIANCE EXPERT"
        "IP_ATTORNEY" -> "IP ATTORNEY & TRADEMARK CONSULTANT"
        else -> "ADVOCATE & LEGAL CONSULTANT"
    }
    return AdvocateVisitingCardData(
        name = name,
        titleSubtitle = cleanRole,
        courtLocation = city.ifBlank { "India" },
        enrollmentNumber = licenseNumber.ifBlank { "Verified Specialist" },
        chamberAddress = "${credentials} • ${city}",
        practiceArea = practiceArea,
        experienceLabel = "${experienceYears} yrs • ${consultationsDone} consults",
        isVerified = true,
        photoPath = photoPath
    )
}

fun DirectoryAdvocate.toVisitingCardData(): AdvocateVisitingCardData = AdvocateVisitingCardData(
    name = name,
    titleSubtitle = "ADVOCATE & LEGAL CONSULTANT",
    courtLocation = courts.ifBlank { barCouncil },
    enrollmentNumber = enrollmentNo.ifBlank { barRef },
    chamberAddress = listOfNotNull(
        courts.takeIf { it.isNotBlank() },
        "Bar Council of $barCouncil".takeIf { barCouncil.isNotBlank() }
    ).joinToString(", "),
    practiceArea = practiceArea,
    isVerified = true
)

fun VisitingCardEntity.toVisitingCardData(): AdvocateVisitingCardData {
    val exp = if (experienceYears > 0) "$experienceYears+ yrs experience" else ""
    val chamber = listOfNotNull(
        chamberAddress.takeIf { it.isNotBlank() },
        practiceAreas.takeIf { it.isNotBlank() },
        barCouncilOrFirm.takeIf { it.isNotBlank() }
    ).joinToString(" • ").ifBlank { "Registered Chamber • VakeelDesk Network" }
    return AdvocateVisitingCardData(
        name = fullName,
        titleSubtitle = designation.ifBlank { "ADVOCATE & LEGAL CONSULTANT" }.uppercase(),
        courtLocation = cityCourt.ifBlank { "India" },
        enrollmentNumber = enrollmentNumber.ifBlank { barCouncilOrFirm.ifBlank { "Verified Partner" } },
        chamberAddress = chamber,
        phone = phone.ifBlank { whatsapp },
        email = email,
        practiceArea = practiceAreas,
        experienceLabel = exp,
        isVerified = isVerified,
        photoPath = photoPath
    )
}

fun buildVisitingCardShareText(card: AdvocateVisitingCardData): String = buildString {
    appendLine("━━━━━━━━━━━━━━━━━━━━━━")
    appendLine("⚖️ *${card.name}*")
    appendLine(card.titleSubtitle)
    if (card.enrollmentNumber.isNotBlank()) {
        appendLine("Enrolment / Reg: ${card.enrollmentNumber}")
    }
    if (card.courtLocation.isNotBlank()) {
        appendLine("Court / City: ${card.courtLocation}")
    }
    if (card.practiceArea.isNotBlank()) {
        appendLine("Practice Areas: ${card.practiceArea}")
    }
    if (card.experienceLabel.isNotBlank()) {
        appendLine("Experience: ${card.experienceLabel}")
    }
    if (card.chamberAddress.isNotBlank()) {
        appendLine("Chamber: ${card.chamberAddress}")
    }
    if (card.phone.isNotBlank()) {
        appendLine("Phone / WhatsApp: ${card.phone}")
    }
    if (card.email.isNotBlank()) {
        appendLine("Email: ${card.email}")
    }
    appendLine("━━━━━━━━━━━━━━━━━━━━━━")
    append("Shared via VakeelDesk Legal Partner")
}

fun shareVisitingCardChooser(context: android.content.Context, card: AdvocateVisitingCardData) {
    val shareText = buildVisitingCardShareText(card)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "${card.name} - VakeelDesk Legal Partner")
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    runCatching {
        context.startActivity(Intent.createChooser(intent, "Share Visiting Card with Client"))
    }.onFailure {
        Toast.makeText(context, "No share app available on this device.", Toast.LENGTH_SHORT).show()
    }
}

fun shareVisitingCardToWhatsApp(context: android.content.Context, card: AdvocateVisitingCardData) {
    val shareText = buildVisitingCardShareText(card)
    val waIntent = Intent(
        Intent.ACTION_VIEW,
        Uri.parse("https://wa.me/?text=${Uri.encode(shareText)}")
    )
    runCatching {
        context.startActivity(waIntent)
    }.onFailure {
        shareVisitingCardChooser(context, card)
    }
}

private fun buildMonogram(fullName: String): String {
    val ignored = setOf("adv", "adv.", "ca", "cs", "dr", "dr.", "mr", "mr.", "ms", "ms.", "smt", "shri")
    val words = fullName
        .replace(".", " ")
        .split(Regex("\\s+"))
        .map { it.trim() }
        .filter { it.isNotEmpty() && it.lowercase() !in ignored }
    return when {
        words.size >= 2 -> "${words[0].first().uppercaseChar()}${words[1].first().uppercaseChar()}"
        words.size == 1 -> words[0].take(2).uppercase()
        else -> "VD"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdvocateVisitingCardSheet(
    card: AdvocateVisitingCardData,
    onBookCallback: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val monogram = remember(card.name) { buildMonogram(card.name) }
    val digitsOnlyPhone = remember(card.phone) { card.phone.filter { it.isDigit() } }
    val hasPhone = digitsOnlyPhone.length >= 10
    val hasEmail = card.email.contains("@") && card.email.contains(".")
    val mapQuery = remember(card.chamberAddress, card.courtLocation) {
        (card.courtLocation.ifBlank { card.chamberAddress }).trim()
    }
    val hasMap = mapQuery.isNotBlank()

    val launchSafe: (Intent, String) -> Unit = { intent, fallbackMsg ->
        runCatching { context.startActivity(intent) }
            .onFailure { Toast.makeText(context, fallbackMsg, Toast.LENGTH_SHORT).show() }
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
                .testTag("advocate_visiting_card_sheet"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Navy Dotted Header Banner with Overlapping Monogram
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                // Dark Navy Dotted Strip
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(82.dp)
                        .background(LuxuryNavyObsidian)
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val spacing = 22.dp.toPx()
                        var x = spacing / 2f
                        while (x < size.width) {
                            var y = spacing / 2f
                            while (y < size.height) {
                                drawCircle(
                                    color = Color(0xFF94A3B8).copy(alpha = 0.22f),
                                    radius = 1.6.dp.toPx(),
                                    center = Offset(x, y)
                                )
                                y += spacing
                            }
                            x += spacing
                        }
                    }

                    Text(
                        text = "VakeelDesk Legal Partner",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = FrauncesFontFamily,
                            fontSize = 14.5.sp,
                            letterSpacing = 0.4.sp
                        ),
                        fontWeight = FontWeight.Bold,
                        color = LuxuryGold,
                        maxLines = 1,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 14.dp)
                    )

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .testTag("visiting_card_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close visiting card",
                            tint = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }

                // Centered Rounded-Square Navy Monogram with Gold Checkmark
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .size(100.dp)
                ) {
                    UploadedPhotoAvatar(
                        photoPath = card.photoPath,
                        fallbackMonogram = monogram,
                        contentDescription = card.name,
                        size = 96.dp,
                        cornerRadius = 22.dp,
                        borderColor = Color.White
                    )
                    if (card.isVerified) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFD4AF37),
                            border = BorderStroke(2.5.dp, Color.White),
                            modifier = Modifier
                                .size(28.dp)
                                .align(Alignment.BottomEnd)
                                .offset(x = (-2).dp, y = (-2).dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Verified",
                                    tint = LuxuryNavyObsidian,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 12.dp, bottom = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = card.name,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = FrauncesFontFamily,
                            fontSize = 24.sp
                        ),
                        fontWeight = FontWeight.Bold,
                        color = LuxuryNavyObsidian,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = card.titleSubtitle,
                        style = MaterialTheme.typography.labelMedium.copy(
                            letterSpacing = 1.1.sp,
                            fontSize = 11.5.sp
                        ),
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFC59B27),
                        textAlign = TextAlign.Center
                    )
                    if (card.courtLocation.isNotBlank()) {
                        Text(
                            text = card.courtLocation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF475569),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Enrolment Pill
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFF1F5F9),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = "Bar Enrolment",
                            tint = Color(0xFFC59B27),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Enrolment: ${card.enrollmentNumber}",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                            fontWeight = FontWeight.SemiBold,
                            color = LuxuryNavyPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                // 4 Quick Action Buttons (Call, WhatsApp, Email, Map)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    VisitingCardActionTile(
                        label = "Call",
                        icon = Icons.Rounded.Call,
                        circleColor = LuxuryNavyObsidian,
                        enabled = hasPhone,
                        testTag = "visiting_card_call",
                        onClick = {
                            if (hasPhone) {
                                launchSafe(
                                    Intent(Intent.ACTION_DIAL, Uri.parse("tel:$digitsOnlyPhone")),
                                    "Phone app not available."
                                )
                            } else {
                                Toast.makeText(context, "Use Book Callback to connect with this expert.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    VisitingCardActionTile(
                        label = "WhatsApp",
                        icon = Icons.Rounded.Chat,
                        circleColor = Color(0xFF16A34A),
                        enabled = hasPhone,
                        testTag = "visiting_card_whatsapp",
                        onClick = {
                            if (hasPhone) {
                                val waNum = if (digitsOnlyPhone.startsWith("91") && digitsOnlyPhone.length == 12) {
                                    digitsOnlyPhone
                                } else {
                                    "91${digitsOnlyPhone.takeLast(10)}"
                                }
                                launchSafe(
                                    Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$waNum")),
                                    "WhatsApp not available."
                                )
                            } else {
                                Toast.makeText(context, "Direct WhatsApp not listed. Request a callback below.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    VisitingCardActionTile(
                        label = "Email",
                        icon = Icons.Rounded.Email,
                        circleColor = Color(0xFFCA9B1D),
                        enabled = hasEmail,
                        testTag = "visiting_card_email",
                        onClick = {
                            if (hasEmail) {
                                launchSafe(
                                    Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${card.email}")),
                                    "Email app not available."
                                )
                            } else {
                                Toast.makeText(context, "Direct email not listed. Request a callback below.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    VisitingCardActionTile(
                        label = "Map",
                        icon = Icons.Rounded.LocationOn,
                        circleColor = Color(0xFF334155),
                        enabled = hasMap,
                        testTag = "visiting_card_map",
                        onClick = {
                            launchSafe(
                                Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=${Uri.encode(mapQuery)}")),
                                "Maps app not available."
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Chamber & Practice Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFF8FAFC),
                    border = BorderStroke(1.dp, LuxuryBorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Apartment,
                            contentDescription = "Chamber Address",
                            tint = Color(0xFFC59B27),
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(22.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = card.chamberAddress,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = LuxuryNavyObsidian
                            )
                            if (card.experienceLabel.isNotBlank()) {
                                Text(
                                    text = card.experienceLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LuxuryNavySecondary.copy(alpha = 0.72f)
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { shareVisitingCardImage(context, card, preferWhatsApp = false) },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, LuxuryNavyPrimary.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("visiting_card_share_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Share Card Image to Client",
                            tint = LuxuryNavyPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Share Image",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = LuxuryNavyPrimary,
                            maxLines = 1
                        )
                    }
                    Button(
                        onClick = { shareVisitingCardImage(context, card, preferWhatsApp = true) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF15803D),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("visiting_card_share_whatsapp_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Chat,
                            contentDescription = "Send Card Image on WhatsApp",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "WhatsApp Image",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }
                }

                OutlinedButton(
                    onClick = { saveVisitingCardImageToGallery(context, card) },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("visiting_card_save_image_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Download,
                        contentDescription = "Save Card Image to Gallery",
                        tint = LuxuryNavyPrimary,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Save Card Image to Gallery",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = LuxuryNavyPrimary
                    )
                }

                if (onBookCallback != null) {
                    Button(
                        onClick = {
                            onDismiss()
                            onBookCallback()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VakilGold,
                            contentColor = VakilOnGold
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("visiting_card_book_callback_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Call,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Schedule Callback (₹99 Audio / ₹499+ Video)",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }
                }

                Text(
                    text = "Direct Call / WhatsApp to Advocate is 100% FREE. Paid ₹99 / ₹499+ is only for scheduling a dedicated callback slot with a chosen High Court, Supreme Court, or Verified Advocate.",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = LuxuryNavySecondary.copy(alpha = 0.68f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun VisitingCardActionTile(
    label: String,
    icon: ImageVector,
    circleColor: Color,
    enabled: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFF8FAFC),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        if (enabled) circleColor else circleColor.copy(alpha = 0.42f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (circleColor == Color(0xFFCA9B1D)) LuxuryNavyObsidian else Color.White,
                    modifier = Modifier.size(21.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                fontWeight = FontWeight.SemiBold,
                color = if (enabled) LuxuryNavyObsidian else LuxuryNavySecondary.copy(alpha = 0.55f),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
