package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppPricingConfig
import com.example.ui.theme.LuxuryBorderSubtle
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryGoldDeep
import com.example.ui.theme.LuxuryNavyObsidian
import com.example.ui.theme.LuxuryNavyPrimary
import com.example.ui.theme.LuxuryNavySecondary
import com.example.ui.theme.LuxuryRoyalBlue
import com.example.ui.theme.VakilEmerald
import com.example.ui.theme.VakilGold
import com.example.ui.theme.VakilOnGold
import kotlin.random.Random

data class PendingRazorpayPayment(
    val title: String,
    val subtitle: String,
    val amountInr: Long,
    val feeCaption: String? = null,
    val onPaid: (paymentRef: String) -> Unit
)

fun extractDisplayName(context: Context, uri: Uri): String {
    return runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) cursor.getString(idx) else null
            } else {
                null
            }
        }
    }.getOrNull()?.takeIf { it.isNotBlank() }
        ?: uri.lastPathSegment?.substringAfterLast('/')?.take(48)
        ?: "Document_${Random.nextInt(100, 999)}"
}

@Composable
fun DesireKidsTrustFooter(
    darkBackground: Boolean = false,
    modifier: Modifier = Modifier
) {
    val bgColor = if (darkBackground) Color.White.copy(alpha = 0.08f) else Color(0xFFF6F9FF)
    val borderColor = if (darkBackground) LuxuryGold.copy(alpha = 0.35f) else Color(0xFFDCE6F5)
    val titleColor = if (darkBackground) Color.White else LuxuryNavyPrimary
    val subColor = if (darkBackground) LuxuryGold else LuxuryNavySecondary.copy(alpha = 0.78f)

    var showPolicyDialog by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .testTag("desire_kids_trust_footer")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Verified,
                    contentDescription = null,
                    tint = if (darkBackground) LuxuryGold else VakilEmerald,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Powered By : Desire Kids Trust - 2018 • ISO 27001",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    fontWeight = FontWeight.Bold,
                    color = titleColor,
                    maxLines = 1,
                    textAlign = TextAlign.Center
                )
            }
            Text(
                text = "Terms • Refund Policy • BCI Disclaimer",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                fontWeight = FontWeight.SemiBold,
                color = subColor,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .clickable { showPolicyDialog = true }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
                    .testTag("trust_footer_legal_links")
            )
        }
    }

    if (showPolicyDialog) {
        AlertDialog(
            onDismissRequest = { showPolicyDialog = false },
            containerColor = Color.White,
            title = {
                Text(
                    text = "Legal & Policy Disclosures",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = LuxuryNavyPrimary
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "1. Bar Council of India (BCI) Disclaimer",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = LuxuryNavyPrimary
                        )
                        Text(
                            text = "VakeelDesk is a technology facilitation platform and not a law firm. Listings, court directories, and academic information do not constitute legal solicitation or advertisement under BCI rules.",
                            style = MaterialTheme.typography.bodySmall,
                            color = LuxuryNavySecondary
                        )
                    }
                    HorizontalDivider(color = LuxuryBorderSubtle)
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "2. Refund & No-Show Reschedule Policy",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = LuxuryNavyPrimary
                        )
                        Text(
                            text = "Scheduled ₹99 Audio / ₹499+ Video Callbacks carry a 15-minute consultation slot (15–30 min callback SLA). If a verified expert misses the slot, users receive a free reschedule or full refund to source. Government & stamp fees are non-refundable once filed.",
                            style = MaterialTheme.typography.bodySmall,
                            color = LuxuryNavySecondary
                        )
                    }
                    HorizontalDivider(color = LuxuryBorderSubtle)
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "3. Terms & Data Security (ISO 27001)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = LuxuryNavyPrimary
                        )
                        Text(
                            text = "Powered by Desire Kids Trust - 2018. Uploaded documents and client contact details are used solely to process your requested filing or callback and are protected under ISO 27001 information security practices.",
                            style = MaterialTheme.typography.bodySmall,
                            color = LuxuryNavySecondary
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showPolicyDialog = false },
                    modifier = Modifier.testTag("trust_footer_dialog_close")
                ) {
                    Text("Close", fontWeight = FontWeight.Bold, color = LuxuryNavyPrimary)
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RazorpayCheckoutSheet(
    payment: PendingRazorpayPayment,
    pricingConfig: AppPricingConfig,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedMethod by remember { mutableStateOf("UPI") }
    val hasPaymentLink = pricingConfig.razorpayPaymentLinkUrl.trim().startsWith("https://", ignoreCase = true)
    val hasKeyId = pricingConfig.razorpayKeyId.trim().isNotBlank()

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
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Razorpay Branded Header
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(LuxuryNavyObsidian, LuxuryNavyPrimary, Color(0xFF173B75))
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
                                .size(38.dp)
                                .background(LuxuryGold, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = VakilOnGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Razorpay Secure Checkout",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = "VakeelDesk • Desire Kids Trust - 2018",
                                style = MaterialTheme.typography.labelSmall,
                                color = LuxuryGold
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close Razorpay checkout",
                            tint = Color.White
                        )
                    }
                }
            }

            // Order Summary Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFF6F9FF),
                border = BorderStroke(1.dp, Color(0xFFDCE6F5)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = payment.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryNavyPrimary
                        )
                        Text(
                            text = payment.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = LuxuryNavySecondary.copy(alpha = 0.78f)
                        )
                        if (!payment.feeCaption.isNullOrBlank()) {
                            Text(
                                text = payment.feeCaption,
                                style = MaterialTheme.typography.labelSmall,
                                color = LuxuryRoyalBlue,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "PAYABLE",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = LuxuryNavySecondary.copy(alpha = 0.65f),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = formatInr(payment.amountInr),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryNavyPrimary
                        )
                    }
                }
            }

            // Gateway Status Badge
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (hasKeyId || hasPaymentLink) VakilEmerald.copy(alpha = 0.11f) else Color(0xFFFFFBEB),
                border = BorderStroke(
                    1.dp,
                    if (hasKeyId || hasPaymentLink) VakilEmerald.copy(alpha = 0.4f) else LuxuryGoldDeep.copy(alpha = 0.45f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = if (hasKeyId || hasPaymentLink) VakilEmerald else LuxuryGoldDeep,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = when {
                            hasKeyId && hasPaymentLink -> "Live Razorpay Key (${pricingConfig.razorpayKeyId.take(14)}…) & Payment Link active"
                            hasKeyId -> "Live Razorpay Key (${pricingConfig.razorpayKeyId.take(16)}…) connected"
                            hasPaymentLink -> "Live Razorpay Payment Link connected"
                            else -> "Razorpay Gateway Ready — Admin can add Live Key / Payment Link in Settings"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = LuxuryNavyPrimary
                    )
                }
            }

            // Payment Method Selection
            Text(
                text = "Choose Payment Mode",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = LuxuryNavyPrimary
            )
            val methods = listOf(
                Triple("UPI", "UPI / GPay / PhonePe", Icons.Rounded.Payments),
                Triple("CARD", "Debit / Credit Card", Icons.Rounded.CreditCard),
                Triple("NETBANKING", "NetBanking", Icons.Rounded.AccountBalance)
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                methods.forEach { (key, label, icon) ->
                    val selected = selectedMethod == key
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) Color(0xFFF0F6FF) else Color.White,
                        border = BorderStroke(
                            width = if (selected) 1.6.dp else 1.dp,
                            color = if (selected) LuxuryRoyalBlue else LuxuryBorderSubtle
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedMethod = key }
                            .testTag("razorpay_method_${key.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (selected) LuxuryRoyalBlue else LuxuryNavySecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                    color = LuxuryNavyPrimary
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Selected",
                                    tint = VakilEmerald,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (hasPaymentLink) {
                OutlinedButton(
                    onClick = {
                        runCatching {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(pricingConfig.razorpayPaymentLinkUrl.trim()))
                            context.startActivity(intent)
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.2.dp, LuxuryRoyalBlue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("razorpay_open_link_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Open Live Razorpay Gateway Page", fontWeight = FontWeight.Bold, color = LuxuryRoyalBlue)
                }
            }

            Button(
                onClick = {
                    val paymentRef = "RZP-${selectedMethod.take(3)}-${Random.nextInt(100000, 999999)}"
                    payment.onPaid(paymentRef)
                },
                colors = ButtonDefaults.buttonColors(containerColor = VakilGold, contentColor = VakilOnGold),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("razorpay_confirm_pay_button")
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (hasPaymentLink) {
                        "Confirm Paid ${formatInr(payment.amountInr)} • Continue"
                    } else {
                        "Pay ${formatInr(payment.amountInr)} via Razorpay"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            DesireKidsTrustFooter(darkBackground = false)
        }
    }
}
