package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AddComment
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ClientReview
import com.example.data.FaqItem
import com.example.data.LegalServiceItem
import com.example.data.PartnerPlan
import com.example.data.PracticeAreaSolution
import com.example.data.ServiceCategory
import com.example.data.VakilsearchCatalog
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryGoldDeep
import com.example.ui.theme.LuxuryNavyPrimary
import com.example.ui.theme.LuxuryNavySecondary
import com.example.ui.theme.LuxuryOrange
import com.example.ui.theme.LuxuryRoyalBlue
import com.example.ui.theme.LuxurySuccess
import com.example.ui.theme.LuxuryTeal
import com.example.ui.theme.LuxuryViolet
import com.example.ui.theme.VakilAmber
import com.example.ui.theme.VakilCrimson
import com.example.ui.theme.VakilGold
import com.example.ui.theme.VakilOnGold

enum class HomeHubTab(val label: String) {
    CATEGORIES("Explore (9)"),
    POPULAR("Popular"),
    SOLUTIONS("Solutions (8)"),
    TOOLS("Free Tools"),
    PARTNERS("Partners"),
    REVIEWS_FAQ("Reviews & FAQ")
}

private data class CompactExploreItem(
    val title: String,
    val subtitle: String,
    val iconKind: Home3DIconKind,
    val tint: Color,
    val onClick: () -> Unit
)

@Composable
fun CompactActivityStrip(
    activeApps: Int,
    upcomingCalls: Int,
    pendingTasks: Int,
    reducedMotion: Boolean,
    onGoToFilings: () -> Unit,
    onOpenTrackRequest: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .luxuryBounceClick { onGoToFilings() }
            .testTag("home_workspace_snapshot")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                MiniCounterChip(activeApps, "Active", LuxuryRoyalBlue, reducedMotion)
                MiniCounterChip(upcomingCalls, "Calls", LuxurySuccess, reducedMotion)
                MiniCounterChip(pendingTasks, "Tasks", LuxuryNavyPrimary, reducedMotion)
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = LuxuryRoyalBlue.copy(alpha = 0.10f),
                modifier = Modifier.clickable { onOpenTrackRequest() }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "Track",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = LuxuryRoyalBlue
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Track requests",
                        tint = LuxuryRoyalBlue,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniCounterChip(
    count: Int,
    label: String,
    accent: Color,
    reducedMotion: Boolean
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .background(accent.copy(alpha = 0.10f), RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        AnimatedCounterText(
            targetValue = count,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = accent,
            reducedMotion = reducedMotion
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
fun SingleScreenQuickHub(
    services: List<LegalServiceItem>,
    popularServices: List<LegalServiceItem>,
    reviews: List<ClientReview>,
    isPro: Boolean,
    onExploreCategory: (ServiceCategory) -> Unit,
    onOpenService: (LegalServiceItem) -> Unit,
    onOpenMatchEnquiry: (String) -> Unit,
    onOpenNameChecker: () -> Unit,
    onOpenCalculator: () -> Unit,
    onOpenPartnerLeads: () -> Unit,
    onOpenAuthSwitch: () -> Unit,
    onOpenWriteReview: () -> Unit
) {
    var activeHubTab by remember { mutableStateOf(HomeHubTab.CATEGORIES) }
    val solutions: List<PracticeAreaSolution> = VakilsearchCatalog.practiceAreaSolutions
    val partnerPlans: List<PartnerPlan> = VakilsearchCatalog.partnerMembershipPlans
    val faqs: List<FaqItem> = VakilsearchCatalog.faqItems

    val exploreItems = remember(services) {
        listOf(
            CompactExploreItem("Court & Docs", "Marriage, Bail", Home3DIconKind.COURT_DOCS, VakilCrimson) {
                onExploreCategory(ServiceCategory.COURT_PERSONAL)
            },
            CompactExploreItem("Agreements", "Rent, Drafts", Home3DIconKind.AGREEMENTS, VakilAmber) {
                onExploreCategory(ServiceCategory.LEGAL_DOCS)
            },
            CompactExploreItem("Business Reg.", "MSME, LLP", Home3DIconKind.BUSINESS_REG, LuxuryNavyPrimary) {
                onExploreCategory(ServiceCategory.BUSINESS_SETUP)
            },
            CompactExploreItem("Tax & GST", "GSTIN, ITR", Home3DIconKind.TAX_GST, LuxuryRoyalBlue) {
                onExploreCategory(ServiceCategory.TAX_GST)
            },
            CompactExploreItem("Trademark IP", "Brand & TM", Home3DIconKind.INTELLECTUAL_PROP, LuxuryViolet) {
                onExploreCategory(ServiceCategory.TRADEMARK_IP)
            },
            CompactExploreItem("Compliance", "FSSAI, IEC", Home3DIconKind.COMPLIANCE, LuxuryTeal) {
                onExploreCategory(ServiceCategory.LICENSES)
            },
            CompactExploreItem("Startup Desk", "DPIIT, ESOP", Home3DIconKind.STARTUP, LuxurySuccess) {
                onExploreCategory(ServiceCategory.BUSINESS_SETUP)
            },
            CompactExploreItem("Legal Notices", "Recovery", Home3DIconKind.LEGAL_NOTICES, LuxuryOrange) {
                val notice = services.firstOrNull { it.id == "legal_notice" }
                if (notice != null) onOpenService(notice) else onExploreCategory(ServiceCategory.LEGAL_DOCS)
            },
            CompactExploreItem("Company Reg.", "Pvt Ltd", Home3DIconKind.COMPANY_REG, LuxuryNavySecondary) {
                val pvt = services.firstOrNull { it.id == "pvt_ltd" }
                if (pvt != null) onOpenService(pvt) else onExploreCategory(ServiceCategory.BUSINESS_SETUP)
            }
        )
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        // Horizontal Segmented Pill Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HomeHubTab.entries.forEach { tab ->
                val selected = activeHubTab == tab
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (selected) LuxuryNavyPrimary else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (selected) LuxuryGold else MaterialTheme.colorScheme.outlineVariant
                    ),
                    shadowElevation = if (selected) 3.dp else 1.dp,
                    modifier = Modifier
                        .clickable { activeHubTab = tab }
                        .testTag("hub_tab_${tab.name.lowercase()}")
                ) {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                        color = if (selected) LuxuryGold else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                    )
                }
            }
        }

        // Compact Horizontal Carousel Deck matching active hub tab
        AnimatedContent(
            targetState = activeHubTab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "hub_deck_content"
        ) { tab ->
            when (tab) {
                HomeHubTab.CATEGORIES -> {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(exploreItems, key = { it.title }) { item ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, item.tint.copy(alpha = 0.20f)),
                                shadowElevation = 2.dp,
                                modifier = Modifier
                                    .width(126.dp)
                                    .luxuryBounceClick { item.onClick() }
                                    .testTag("category_tile_${item.title.lowercase().replace(" ", "_")}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Service3DBadgeIcon(
                                        kind = item.iconKind,
                                        accent = item.tint,
                                        modifier = Modifier.size(30.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = item.subtitle,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                HomeHubTab.POPULAR -> {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        items(popularServices, key = { it.id }) { svc ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                shadowElevation = 2.dp,
                                modifier = Modifier
                                    .width(196.dp)
                                    .luxuryBounceClick { onOpenService(svc) }
                                    .testTag("trending_service_${svc.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Service3DBadgeIcon(
                                        kind = Home3DIconKind.COURT_DOCS,
                                        accent = LuxuryRoyalBlue,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = svc.shortTitle,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${formatInr(svc.startingPriceInr)} • ${svc.turnaroundLabel}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                            color = LuxurySuccess,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                HomeHubTab.SOLUTIONS -> {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        items(solutions, key = { it.id }) { sol ->
                            val accent = Color(sol.accentHex)
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
                                shadowElevation = 2.dp,
                                modifier = Modifier
                                    .width(176.dp)
                                    .luxuryBounceClick { onOpenMatchEnquiry(sol.matchCategory) }
                                    .testTag("solution_card_${sol.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = sol.title,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = accent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Match Expert →",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }

                HomeHubTab.TOOLS -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, LuxuryNavyPrimary.copy(alpha = 0.22f)),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .weight(1f)
                                .luxuryBounceClick { onOpenNameChecker() }
                                .testTag("tool_name_checker_card")
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Service3DBadgeIcon(Home3DIconKind.TM_CHECKER, LuxuryNavyPrimary, Modifier.size(32.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Name & TM", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1)
                                    Text("Free Checker", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, LuxuryRoyalBlue.copy(alpha = 0.22f)),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .weight(1f)
                                .luxuryBounceClick { onOpenCalculator() }
                                .testTag("tool_calculator_card")
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Service3DBadgeIcon(Home3DIconKind.GST_CALCULATOR, LuxuryRoyalBlue, Modifier.size(32.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("GST & Setup", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1)
                                    Text("Calculator", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }

                HomeHubTab.PARTNERS -> {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        items(partnerPlans, key = { it.id }) { plan ->
                            val featured = plan.id == "growth"
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (featured) LuxuryNavyPrimary else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, if (featured) LuxuryGold else MaterialTheme.colorScheme.outlineVariant),
                                shadowElevation = 2.dp,
                                modifier = Modifier
                                    .width(202.dp)
                                    .luxuryBounceClick { if (isPro) onOpenPartnerLeads() else onOpenAuthSwitch() }
                                    .testTag("partner_plan_${plan.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = "${plan.name} • FREE",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (featured) LuxuryGold else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (isPro) "Open Partner Leads →" else "FREE Registration • No Subscription →",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                        color = if (featured) Color.White.copy(alpha = 0.84f) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                HomeHubTab.REVIEWS_FAQ -> {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFFFFF8E1),
                                border = BorderStroke(1.dp, LuxuryGoldDeep.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .width(134.dp)
                                    .luxuryBounceClick { onOpenWriteReview() }
                                    .testTag("write_review_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Rounded.AddComment, contentDescription = null, tint = VakilOnGold, modifier = Modifier.size(16.dp))
                                    Text("Write Review", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = VakilOnGold)
                                }
                            }
                        }
                        items(reviews.take(3), key = { it.id }) { rev ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.width(196.dp)
                            ) {
                                Column(modifier = Modifier.padding(9.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Icon(Icons.Rounded.Star, contentDescription = null, tint = VakilGold, modifier = Modifier.size(12.dp))
                                        Text("${rev.stars}.0 • ${rev.reviewerName}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, maxLines = 1)
                                    }
                                    Text(rev.reviewText, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp), color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                        itemsIndexed(faqs.take(2)) { idx, faq ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .width(204.dp)
                                    .testTag("faq_item_$idx")
                            ) {
                                Column(modifier = Modifier.padding(9.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(faq.question, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(faq.answer, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp), color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
