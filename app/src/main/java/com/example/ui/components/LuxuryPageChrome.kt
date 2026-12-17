package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.LuxuryBackground
import com.example.ui.theme.LuxuryBorderSubtle
import com.example.ui.theme.LuxuryGlassSurface
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryGoldBurnished
import com.example.ui.theme.LuxuryGoldChampagne
import com.example.ui.theme.LuxuryGoldDeep
import com.example.ui.theme.LuxuryGoldLight
import com.example.ui.theme.LuxuryNavyObsidian
import com.example.ui.theme.LuxuryNavyPrimary
import com.example.ui.theme.LuxuryNavyRoyal
import com.example.ui.theme.LuxuryNavySecondary
import com.example.ui.theme.LuxuryPearlMid
import com.example.ui.theme.LuxuryPearlTop
import com.example.ui.theme.LuxuryRoyalBlue
import com.example.ui.theme.VakilOnGold

@Composable
fun SubPageSkyHeroHeader(
    title: String,
    subtitle: String,
    badgeLabel: String? = null,
    showAdvocateSticker: Boolean = true,
    trailingSlot: (@Composable () -> Unit)? = null,
    bottomSlot: (@Composable ColumnScope.() -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        LuxuryPearlTop,
                        LuxuryPearlMid,
                        LuxuryBackground
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height

            // Warm champagne studio halo behind trailing advocate couple
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        LuxuryGoldChampagne.copy(alpha = 0.38f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.86f, h * 0.34f),
                    radius = w * 0.28f
                ),
                center = Offset(w * 0.86f, h * 0.34f),
                radius = w * 0.28f
            )

            // Courthouse columns watermark
            val pediment = Path().apply {
                moveTo(w * 0.52f, h * 0.34f)
                lineTo(w * 0.74f, h * 0.16f)
                lineTo(w * 0.96f, h * 0.34f)
                close()
            }
            drawPath(pediment, color = Color(0xFFB3CEF0).copy(alpha = 0.28f))
            drawPath(
                path = pediment,
                color = LuxuryGoldDeep.copy(alpha = 0.18f),
                style = Stroke(width = 0.9.dp.toPx())
            )
            for (i in 0..4) {
                val x = w * (0.55f + i * 0.082f)
                drawRect(
                    color = Color(0xFFC0D7F4).copy(alpha = 0.34f),
                    topLeft = Offset(x, h * 0.35f),
                    size = Size(w * 0.03f, h * 0.38f)
                )
            }

            // Sweeping Gold + Royal Navy bottom rim
            val goldWave = Path().apply {
                moveTo(0f, h * 0.92f)
                cubicTo(w * 0.38f, h * 0.99f, w * 0.72f, h * 0.84f, w, h * 0.74f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                path = goldWave,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        LuxuryBackground,
                        LuxuryGoldChampagne.copy(alpha = 0.65f),
                        LuxuryGoldBurnished.copy(alpha = 0.85f)
                    )
                )
            )

            val navyWave = Path().apply {
                moveTo(0f, h * 0.95f)
                cubicTo(w * 0.40f, h * 1.01f, w * 0.74f, h * 0.87f, w, h * 0.79f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                path = navyWave,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        LuxuryBackground,
                        LuxuryNavyRoyal.copy(alpha = 0.78f),
                        LuxuryNavyObsidian
                    )
                )
            )

            val rim = Path().apply {
                moveTo(w * 0.12f, h * 0.95f)
                cubicTo(w * 0.45f, h * 0.99f, w * 0.74f, h * 0.86f, w, h * 0.77f)
            }
            drawPath(
                path = rim,
                brush = Brush.horizontalGradient(colors = listOf(LuxuryGoldChampagne, LuxuryGold, LuxuryGoldBurnished)),
                style = Stroke(width = 1.8.dp.toPx())
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFFFDF7),
                        border = BorderStroke(1.2.dp, LuxuryGold.copy(alpha = 0.88f)),
                        shadowElevation = 3.dp,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(2.dp)) {
                            Image(
                                painter = painterResource(id = R.drawable.img_vakeeldesk_crest_sticker),
                                contentDescription = "VakeelDesk royal crest logo",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(35.dp)
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = FrauncesFontFamily,
                                    fontSize = 19.5.sp
                                ),
                                fontWeight = FontWeight.Bold,
                                color = LuxuryNavyObsidian,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!badgeLabel.isNullOrBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.Transparent,
                                    border = BorderStroke(1.dp, LuxuryGoldBurnished.copy(alpha = 0.7f))
                                ) {
                                    Text(
                                        text = badgeLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                        fontWeight = FontWeight.ExtraBold,
                                        color = VakilOnGold,
                                        modifier = Modifier
                                            .background(
                                                Brush.horizontalGradient(
                                                    colors = listOf(LuxuryGoldChampagne, LuxuryGold)
                                                )
                                            )
                                            .padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = LuxuryNavySecondary.copy(alpha = 0.82f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                when {
                    trailingSlot != null -> trailingSlot()
                    showAdvocateSticker -> {
                        Image(
                            painter = painterResource(id = R.drawable.img_vakeeldesk_advocate_sticker),
                            contentDescription = "VakeelDesk Advocate Couple",
                            contentScale = ContentScale.Fit,
                            alignment = Alignment.BottomCenter,
                            modifier = Modifier
                                .width(72.dp)
                                .height(66.dp)
                        )
                    }
                }
            }

            if (bottomSlot != null) {
                bottomSlot()
            }
        }
    }
}

data class LuxurySegmentTab(
    val label: String,
    val testTag: String
)

@Composable
fun LuxurySegmentedBar(
    tabs: List<LuxurySegmentTab>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.94f),
        shadowElevation = 3.dp,
        border = BorderStroke(1.dp, Color(0xFFDCE6F5)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            tabs.forEachIndexed { idx, tab ->
                val selected = selectedIndex == idx
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Transparent,
                    border = if (selected) {
                        BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.65f))
                    } else null,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelect(idx) }
                        .testTag(tab.testTag)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (selected) {
                                    Modifier.background(
                                        Brush.horizontalGradient(
                                            colors = listOf(LuxuryNavyPrimary, LuxuryNavySecondary)
                                        )
                                    )
                                } else Modifier
                            )
                            .padding(vertical = 9.dp, horizontal = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                            color = if (selected) LuxuryGold else LuxuryNavySecondary.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LuxuryPillSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = Color.White.copy(alpha = 0.96f),
        shadowElevation = 3.dp,
        border = BorderStroke(1.dp, Color(0xFFDCE6F5)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFEAF2FF)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = LuxuryNavyPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodySmall,
                        color = LuxuryNavySecondary.copy(alpha = 0.56f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodySmall.copy(
                        color = LuxuryNavyPrimary,
                        fontWeight = FontWeight.Medium
                    ),
                    cursorBrush = SolidColor(LuxuryRoyalBlue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(testTag)
                )
            }
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear search",
                        tint = LuxuryNavySecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun LuxuryFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        },
        shape = RoundedCornerShape(50),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = LuxuryNavyPrimary,
            selectedLabelColor = LuxuryGold,
            containerColor = Color.White,
            labelColor = LuxuryNavySecondary
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = Color(0xFFDCE6F5),
            selectedBorderColor = LuxuryGold.copy(alpha = 0.7f),
            borderWidth = 1.dp,
            selectedBorderWidth = 1.2.dp
        ),
        modifier = modifier
    )
}

@Composable
fun LuxuryDarkSummaryBanner(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val reducedMotion = rememberReducedMotion()
    val phase = rememberLuxuryMotionPhase(reducedMotion).value
    val pulse = rememberGlowPulse(reducedMotion).value

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = LuxuryNavyObsidian,
        shadowElevation = 8.dp,
        border = BorderStroke(
            width = 1.3.dp,
            brush = Brush.linearGradient(listOf(LuxuryGoldChampagne, LuxuryGold, LuxuryGoldBurnished))
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            LuxuryNavyObsidian,
                            LuxuryNavyPrimary,
                            LuxuryNavyRoyal
                        )
                    )
                )
                .luxurySheenSweep(
                    phase = phase,
                    reducedMotion = reducedMotion,
                    sheenColor = LuxuryGoldChampagne,
                    alpha = 0.12f
                )
        ) {
            HeroAtmosphericCanvas(
                phase = phase,
                pulse = pulse,
                modifier = Modifier.matchParentSize()
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                content = content
            )
        }
    }
}
