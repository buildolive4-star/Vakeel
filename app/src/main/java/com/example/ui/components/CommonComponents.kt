package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ExpertRole
import com.example.data.ServiceCategory
import com.example.ui.theme.VakilAmber
import com.example.ui.theme.VakilAmberSoft
import com.example.ui.theme.VakilCrimson
import com.example.ui.theme.VakilCrimsonSoft
import com.example.ui.theme.VakilEmerald
import com.example.ui.theme.VakilEmeraldSoft
import com.example.ui.theme.VakilGold
import com.example.ui.theme.VakilNavy
import com.example.ui.theme.VakilSapphire
import com.example.ui.theme.VakilSapphireSoft
import java.text.NumberFormat
import java.util.Locale

fun formatInr(amount: Long): String {
    val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN"))
    return "₹${formatter.format(amount)}"
}

fun categoryIcon(category: ServiceCategory): ImageVector = when (category) {
    ServiceCategory.COURT_PERSONAL -> Icons.Rounded.Gavel
    ServiceCategory.BUSINESS_SETUP -> Icons.Rounded.Business
    ServiceCategory.TAX_GST -> Icons.AutoMirrored.Rounded.ReceiptLong
    ServiceCategory.TRADEMARK_IP -> Icons.Rounded.WorkspacePremium
    ServiceCategory.LEGAL_DOCS -> Icons.Rounded.Description
    ServiceCategory.LICENSES -> Icons.Rounded.VerifiedUser
}

fun expertRoleIcon(role: ExpertRole): ImageVector = when (role) {
    ExpertRole.LAWYER -> Icons.Rounded.Gavel
    ExpertRole.CA -> Icons.Rounded.AccountBalance
    ExpertRole.CS -> Icons.Rounded.Business
    ExpertRole.IP_ATTORNEY -> Icons.Rounded.WorkspacePremium
}

@Composable
fun VakilBrandLogo(
    modifier: Modifier = Modifier,
    lightOnDark: Boolean = false
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(13.dp),
            color = Color(0xFFFFFDF7),
            shadowElevation = 3.dp,
            modifier = Modifier
                .size(46.dp)
                .border(1.2.dp, VakilGold.copy(alpha = 0.85f), RoundedCornerShape(13.dp))
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(3.dp)) {
                Image(
                    painter = painterResource(id = R.drawable.img_vakeeldesk_crest_sticker),
                    contentDescription = "VakeelDesk royal crest logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(40.dp)
                )
            }
        }
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Vakeel",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (lightOnDark) Color.White else VakilNavy
                )
                Text(
                    text = " Desk",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = VakilGold
                )
            }
            Text(
                text = "Your Complete Legal & Tax Solution",
                style = MaterialTheme.typography.labelSmall,
                color = if (lightOnDark) Color.White.copy(alpha = 0.80f) else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (actionLabel != null && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun StatusPill(
    label: String,
    statusKey: String,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (statusKey) {
        "COMPLETED", "APPROVED", "LOW" -> VakilEmeraldSoft to VakilEmerald
        "CANCELLED", "REJECTED", "HIGH" -> VakilCrimsonSoft to VakilCrimson
        "DOCS_VERIFICATION", "PENDING", "MEDIUM" -> VakilAmberSoft to VakilAmber
        "GOVT_FILING", "SCHEDULED" -> VakilSapphireSoft to VakilSapphire
        else -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun VerifiedBadge(
    text: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(VakilNavy.copy(alpha = 0.08f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Verified,
            contentDescription = null,
            tint = VakilEmerald,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun AvatarMonogram(
    name: String,
    modifier: Modifier = Modifier,
    containerColor: Color = VakilNavy,
    contentColor: Color = VakilGold
) {
    val initials = name
        .replace("Adv.", "")
        .replace("CA ", "")
        .replace("CS ", "")
        .trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "VD" }

    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = contentColor
        )
    }
}
