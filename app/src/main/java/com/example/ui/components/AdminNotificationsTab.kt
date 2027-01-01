package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BroadcastNotificationEntity
import com.example.ui.theme.LuxuryBorderSubtle
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryGoldLight
import com.example.ui.theme.LuxuryNavyObsidian
import com.example.ui.theme.LuxuryNavyPrimary
import com.example.ui.theme.LuxuryNavySecondary
import com.example.ui.theme.LuxuryRoyalBlue
import com.example.ui.theme.VakilCrimson
import com.example.ui.theme.VakilGold
import com.example.ui.theme.VakilOnGold

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminNotificationsTab(
    notifications: List<BroadcastNotificationEntity>,
    isBusy: Boolean,
    onSendNotification: (
        title: String,
        message: String,
        audience: String,
        category: String,
        actionUrl: String,
        onDone: () -> Unit
    ) -> Unit,
    onDeleteNotification: (String) -> Unit
) {
    val context = LocalContext.current
    var audience by remember { mutableStateOf("ALL") }
    var category by remember { mutableStateOf("JUDGEMENT") }
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var actionUrl by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val audiences = listOf(
        "ALL" to "All App Users",
        "PARTNERS" to "Legal Partners Only",
        "USERS" to "Clients / Users Only"
    )
    val categories = listOf(
        "JUDGEMENT" to "Latest Judgement",
        "NEW_SERVICE" to "New Service",
        "OFFER" to "Offer / Discount",
        "ALERT" to "General Alert"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_notifications_tab"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = LuxuryNavyObsidian,
                border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.55f)),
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
                            text = "Bulk Notification Broadcast",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "Send live alerts for Latest Judgements to Legal Partners or New Service / Offer alerts to Clients — zero Play Store updates.",
                            style = MaterialTheme.typography.bodySmall,
                            color = LuxuryGoldLight.copy(alpha = 0.88f)
                        )
                    }
                }
            }
        }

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
                    Text(
                        text = "Target Audience",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = LuxuryNavyPrimary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        audiences.forEach { (key, label) ->
                            FilterChip(
                                selected = audience == key,
                                onClick = { audience = key },
                                label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                modifier = Modifier.testTag("notify_audience_${key.lowercase()}")
                            )
                        }
                    }

                    Text(
                        text = "Notification Category",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = LuxuryNavyPrimary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        categories.forEach { (key, label) ->
                            FilterChip(
                                selected = category == key,
                                onClick = { category = key },
                                label = { Text(label, fontSize = 11.sp) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it.take(120); errorMsg = null },
                        label = { Text("Headline / Title *") },
                        placeholder = { Text("e.g. SC Landmark Judgment on Sec 482 BNSS / 20% Off GST") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_notify_title_input")
                    )

                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it.take(400); errorMsg = null },
                        label = { Text("Notification Message *") },
                        placeholder = { Text("Enter full update details for users or legal partners...") },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_notify_message_input")
                    )

                    OutlinedTextField(
                        value = actionUrl,
                        onValueChange = { actionUrl = it.take(260) },
                        label = { Text("Direct Official Link / Offer URL (Optional)") },
                        placeholder = { Text("https://judgments.ecourts.gov.in/") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_notify_url_input")
                    )

                    if (errorMsg != null) {
                        Text(errorMsg!!, color = VakilCrimson, style = MaterialTheme.typography.labelSmall)
                    }

                    Button(
                        onClick = {
                            when {
                                title.trim().isEmpty() -> errorMsg = "Enter notification headline."
                                message.trim().isEmpty() -> errorMsg = "Enter notification message."
                                else -> onSendNotification(
                                    title.trim(),
                                    message.trim(),
                                    audience,
                                    category,
                                    actionUrl.trim()
                                ) {
                                    title = ""
                                    message = ""
                                    actionUrl = ""
                                }
                            }
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = VakilGold, contentColor = VakilOnGold),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("admin_send_broadcast_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Broadcast Notification Live", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }

        item {
            Text(
                text = "Sent Broadcasts (${notifications.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = LuxuryNavyPrimary
            )
        }

        if (notifications.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, LuxuryBorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No bulk notifications sent yet. Compose a broadcast above to notify Legal Partners or Users instantly.",
                        style = MaterialTheme.typography.bodySmall,
                        color = LuxuryNavySecondary.copy(alpha = 0.72f),
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        } else {
            items(notifications, key = { it.id }) { item ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, LuxuryBorderSubtle),
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusPill(label = item.audience, statusKey = "GOVT_FILING")
                                StatusPill(label = item.category.replace('_', ' '), statusKey = "APPROVED")
                            }
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = LuxuryNavyPrimary
                            )
                            Text(
                                text = item.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = LuxuryNavySecondary.copy(alpha = 0.82f),
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (item.actionUrl.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFFEFF6FF),
                                    onClick = {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(item.actionUrl)))
                                        }
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = item.actionUrl,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = LuxuryRoyalBlue,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "Open link", tint = LuxuryRoyalBlue, modifier = Modifier.size(12.dp))
                                    }
                                }
                            }
                        }
                        IconButton(
                            onClick = { onDeleteNotification(item.id) },
                            modifier = Modifier.testTag("delete_broadcast_${item.id}")
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete notification", tint = VakilCrimson)
                        }
                    }
                }
            }
        }
    }
}
