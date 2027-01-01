package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Article
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DynamicResourceEntity
import com.example.data.VakeelDeskAcademyData
import com.example.ui.theme.LuxuryBorderSubtle
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryGoldLight
import com.example.ui.theme.LuxuryNavyObsidian
import com.example.ui.theme.LuxuryNavyPrimary
import com.example.ui.theme.LuxuryNavySecondary
import com.example.ui.theme.LuxuryRoyalBlue
import com.example.ui.theme.LuxurySuccess
import com.example.ui.theme.VakilAmber
import com.example.ui.theme.VakilGold
import com.example.ui.theme.VakilOnGold

private val GridDeepNavy = Color(0xFF0F2547)
private val GridGold = Color(0xFFEAB308)
private val GridBorder = Color(0xFFE2E8F0)

private data class CompactGridButtonItem(
    val id: String,
    val label: String,
    val subTag: String,
    val icon: ImageVector,
    val highlighted: Boolean = false,
    val testTag: String,
    val onClick: () -> Unit
)

@Composable
private fun CompactAcademyIconGrid(
    items: List<CompactGridButtonItem>,
    columns: Int = 3
) {
    val rows = remember(items, columns) { items.chunked(columns) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { item ->
                    AcademyCompactTile(
                        item = item,
                        modifier = Modifier.weight(1f)
                    )
                }
                repeat(columns - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun AcademyCompactTile(
    item: CompactGridButtonItem,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (item.highlighted) Color(0xFFFFFBEB) else Color.White,
        border = BorderStroke(
            width = if (item.highlighted) 1.3.dp else 1.dp,
            color = if (item.highlighted) GridGold else GridBorder
        ),
        shadowElevation = 2.dp,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = item.onClick)
            .testTag(item.testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (item.highlighted) GridGold.copy(alpha = 0.22f)
                        else GridDeepNavy.copy(alpha = 0.08f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.label,
                    tint = if (item.highlighted) Color(0xFFB45309) else GridDeepNavy,
                    modifier = Modifier.size(19.dp)
                )
            }
            Text(
                text = item.label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, lineHeight = 13.sp),
                fontWeight = FontWeight.Bold,
                color = GridDeepNavy,
                textAlign = TextAlign.Center,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = if (item.highlighted) GridGold else GridDeepNavy.copy(alpha = 0.08f)
            ) {
                Text(
                    text = item.subTag,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                    fontWeight = FontWeight.Bold,
                    color = if (item.highlighted) VakilOnGold else LuxuryRoyalBlue,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

private fun iconForTopic(text: String): ImageVector {
    val t = text.lowercase()
    return when {
        t.contains("arbitration") || t.contains("mediation") || t.contains("court") -> Icons.Rounded.Gavel
        t.contains("quiz") || t.contains("mcq") -> Icons.Rounded.Quiz
        t.contains("video") || t.contains("lecture") || t.contains("pw") || t.contains("cec") -> Icons.Rounded.PlayCircle
        t.contains("pdf") || t.contains("act") || t.contains("syllabus") || t.contains("rules") -> Icons.Rounded.PictureAsPdf
        t.contains("cyber") || t.contains("ai") || t.contains("dpdp") || t.contains("commerce") || t.contains("e-filing") -> Icons.Rounded.Computer
        t.contains("human") || t.contains("prison") || t.contains("mandela") -> Icons.Rounded.Groups
        t.contains("corruption") || t.contains("crime") -> Icons.Rounded.Security
        t.contains("scr") || t.contains("judgment") || t.contains("kanoon") || t.contains("supreme") -> Icons.Rounded.AccountBalance
        t.contains("contract") || t.contains("draft") || t.contains("msme") -> Icons.Rounded.Description
        t.contains("uncitral") || t.contains("cisg") -> Icons.Rounded.Language
        else -> Icons.Rounded.MenuBook
    }
}

@Composable
fun FreeCoursesAcademyTab(
    customCourses: List<DynamicResourceEntity> = emptyList(),
    onOpenUrl: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var filterMode by remember { mutableStateOf("ALL") }

    val filtered = remember(query, filterMode) {
        VakeelDeskAcademyData.freeCourses.filter { c ->
            val matchFilter = when (filterMode) {
                "FREE" -> !c.isConditional
                "CONDITIONAL" -> c.isConditional
                else -> true
            }
            val q = query.trim().lowercase()
            val matchQ = q.isEmpty() ||
                c.title.lowercase().contains(q) ||
                c.provider.lowercase().contains(q) ||
                c.category.lowercase().contains(q)
            matchFilter && matchQ
        }
    }

    val filteredCustom = remember(customCourses, query, filterMode) {
        if (filterMode == "CONDITIONAL") emptyList()
        else {
            val q = query.trim().lowercase()
            customCourses.filter { c ->
                q.isEmpty() ||
                    c.title.lowercase().contains(q) ||
                    c.subtitle.lowercase().contains(q) ||
                    c.badge.lowercase().contains(q)
            }
        }
    }

    val courseGridItems = remember(filtered, filteredCustom) {
        val uploaded = filteredCustom.map { dyn ->
            CompactGridButtonItem(
                id = dyn.id,
                label = dyn.title,
                subTag = dyn.badge.ifBlank { "Admin" },
                icon = iconForTopic(dyn.title + " " + dyn.subtitle),
                highlighted = dyn.highlighted,
                testTag = "custom_course_${dyn.id}",
                onClick = {
                    val url = dyn.targetUrl.trim().ifBlank { "https://swayam.gov.in" }
                    onOpenUrl(url)
                }
            )
        }
        val builtIn = filtered.map { course ->
            val shortTag = if (course.isConditional) "Verify Free" else "₹0 Cert"
            CompactGridButtonItem(
                id = course.id,
                label = course.title,
                subTag = shortTag,
                icon = iconForTopic(course.category + " " + course.title),
                highlighted = !course.isConditional && course.provider.contains("UNCITRAL"),
                testTag = "free_course_${course.id}",
                onClick = { onOpenUrl(course.directUrl) }
            )
        }
        uploaded + builtIn
    }

    val researchItems = remember {
        VakeelDeskAcademyData.researchEssentials.mapIndexed { idx, link ->
            CompactGridButtonItem(
                id = "res_$idx",
                label = link.title,
                subTag = link.badge,
                icon = iconForTopic(link.title),
                highlighted = false,
                testTag = "research_link_$idx",
                onClick = { onOpenUrl(link.url) }
            )
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
            placeholder = { Text("Search ${17 + customCourses.size} free courses...", fontSize = 13.sp) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("academy_courses_search")
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            LuxuryFilterChip(selected = filterMode == "ALL", onClick = { filterMode = "ALL" }, label = "All (${17 + customCourses.size})")
            LuxuryFilterChip(selected = filterMode == "FREE", onClick = { filterMode = "FREE" }, label = "₹0 Cert (${14 + customCourses.size})")
            LuxuryFilterChip(selected = filterMode == "CONDITIONAL", onClick = { filterMode = "CONDITIONAL" }, label = "Verify (3)")
        }

        CompactAcademyIconGrid(items = courseGridItems, columns = 3)

        Text(
            text = "Official Legal Research Portals",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold,
            color = GridDeepNavy
        )
        CompactAcademyIconGrid(items = researchItems, columns = 3)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AibeAcademyTab(
    customAibePyqs: List<DynamicResourceEntity> = emptyList(),
    customAibeSyllabus: List<DynamicResourceEntity> = emptyList(),
    onOpenUrl: (String) -> Unit
) {
    var showQuizCard by remember { mutableStateOf(false) }
    var isHindi by remember { mutableStateOf(false) }
    var examMode by remember { mutableStateOf(false) }
    var currentQ by remember { mutableIntStateOf(0) }
    val selectedAnswers = remember { mutableStateMapOf<Int, Int>() }
    var submitted by remember { mutableStateOf(false) }
    var attempts by remember { mutableIntStateOf(0) }
    var bestScore by remember { mutableIntStateOf(0) }

    val questions = VakeelDeskAcademyData.aibeQuizQuestions
    val q = questions[currentQ]

    val portalGridItems = remember(customAibePyqs, customAibeSyllabus) {
        val uploaded = (customAibePyqs + customAibeSyllabus).map { dyn ->
            CompactGridButtonItem(
                id = dyn.id,
                label = dyn.title,
                subTag = dyn.badge.ifBlank {
                    if (dyn.resourceType == "AIBE_PYQ") "PYQ" else "Syllabus"
                },
                icon = iconForTopic(dyn.resourceType + " " + dyn.title + " " + dyn.subtitle),
                highlighted = dyn.highlighted,
                testTag = "custom_aibe_${dyn.id}",
                onClick = {
                    val url = dyn.targetUrl.trim().ifBlank { "https://www.allindiabarexamination.com/" }
                    onOpenUrl(url)
                }
            )
        }
        val builtIn = VakeelDeskAcademyData.aibeResources.mapIndexed { idx, link ->
            CompactGridButtonItem(
                id = "aibe_$idx",
                label = link.title,
                subTag = link.badge,
                icon = iconForTopic(link.badge + " " + link.title),
                highlighted = link.isOfficial && idx < 3,
                testTag = "aibe_portal_$idx",
                onClick = { onOpenUrl(link.url) }
            )
        }
        uploaded + builtIn
    }

    val trackItems = remember {
        VakeelDeskAcademyData.juniorAdvocateTracks.mapIndexed { idx, track ->
            CompactGridButtonItem(
                id = "jr_$idx",
                label = track.title,
                subTag = track.tag,
                icon = Icons.Rounded.WorkOutline,
                highlighted = false,
                testTag = "junior_track_$idx",
                onClick = { onOpenUrl("https://www.barcouncilofindia.org/info") }
            )
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Quick Action Row: MCQ Mock Test + Language
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { showQuizCard = !showQuizCard },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (showQuizCard) GridDeepNavy else GridGold,
                    contentColor = if (showQuizCard) Color.White else VakilOnGold
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("aibe_toggle_quiz_btn")
            ) {
                Icon(Icons.Rounded.Quiz, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (showQuizCard) "Hide MCQ Quiz" else "AIBE 5-Q Mock Test",
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }
            OutlinedButton(
                onClick = { isHindi = !isHindi },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, GridDeepNavy),
                modifier = Modifier.height(48.dp)
            ) {
                Icon(Icons.Rounded.Translate, contentDescription = null, tint = GridDeepNavy, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (isHindi) "EN" else "हिंदी", color = GridDeepNavy, fontWeight = FontWeight.Bold)
            }
        }

        if (showQuizCard) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFF8FAFF),
                border = BorderStroke(1.2.dp, LuxuryRoyalBlue.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("aibe_mcq_card")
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
                        Text(
                            text = "Q${currentQ + 1}/${questions.size} • Best: ${if (attempts == 0) "-" else "$bestScore/${questions.size}"}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = GridDeepNavy
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            LuxuryFilterChip(selected = !examMode, onClick = { examMode = false }, label = "Practice")
                            LuxuryFilterChip(selected = examMode, onClick = { examMode = true }, label = "Exam")
                        }
                    }

                    if (!submitted) {
                        Text(
                            text = if (isHindi) q.questionHi else q.questionEn,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = LuxuryNavyObsidian
                        )
                        q.options.forEachIndexed { idx, opt ->
                            val picked = selectedAnswers[currentQ] == idx
                            val showInstant = !examMode && selectedAnswers.containsKey(currentQ)
                            val isCorrect = idx == q.correctIndex
                            val bg = when {
                                showInstant && isCorrect -> Color(0xFFECFDF5)
                                showInstant && picked && !isCorrect -> Color(0xFFFEF2F2)
                                picked -> Color(0xFFE8F0FE)
                                else -> Color.White
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = bg,
                                border = BorderStroke(
                                    1.dp,
                                    if (picked) LuxuryRoyalBlue else LuxuryBorderSubtle
                                ),
                                onClick = { selectedAnswers[currentQ] = idx },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${('A' + idx)}. $opt",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = if (picked) FontWeight.ExtraBold else FontWeight.Medium,
                                        color = GridDeepNavy,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (showInstant && isCorrect) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = LuxurySuccess, modifier = Modifier.size(16.dp))
                                    } else if (showInstant && picked) {
                                        Icon(Icons.Rounded.Cancel, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                        if (!examMode && selectedAnswers.containsKey(currentQ)) {
                            Text(
                                text = q.explanation,
                                style = MaterialTheme.typography.labelSmall,
                                color = LuxuryRoyalBlue
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { if (currentQ > 0) currentQ-- },
                                enabled = currentQ > 0,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) { Text("Prev") }
                            if (currentQ < questions.lastIndex) {
                                Button(
                                    onClick = { currentQ++ },
                                    colors = ButtonDefaults.buttonColors(containerColor = GridDeepNavy, contentColor = Color.White),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) { Text("Next") }
                            } else {
                                Button(
                                    onClick = {
                                        val score = questions.indices.count { selectedAnswers[it] == questions[it].correctIndex }
                                        attempts++
                                        if (score > bestScore) bestScore = score
                                        submitted = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = GridGold, contentColor = VakilOnGold),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("aibe_submit_quiz_button")
                                ) { Text("Submit", fontWeight = FontWeight.ExtraBold) }
                            }
                        }
                    } else {
                        val score = questions.indices.count { selectedAnswers[it] == questions[it].correctIndex }
                        Text(
                            text = "Score: $score / ${questions.size} (${score * 100 / questions.size}%)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxurySuccess
                        )
                        Button(
                            onClick = {
                                selectedAnswers.clear()
                                currentQ = 0
                                submitted = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GridDeepNavy, contentColor = Color.White),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Retake Quiz")
                        }
                    }
                }
            }
        }

        // Syllabus Weights Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            VakeelDeskAcademyData.aibeSyllabusBreakdown.forEach { (subj, cnt) ->
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFF3F6FC),
                    border = BorderStroke(1.dp, GridBorder)
                ) {
                    Text(
                        text = "$subj • $cnt",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        fontWeight = FontWeight.Bold,
                        color = GridDeepNavy,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                    )
                }
            }
        }

        Text(
            text = "AIBE Portals, Bare Acts & Lectures (10)",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold,
            color = GridDeepNavy
        )
        CompactAcademyIconGrid(items = portalGridItems, columns = 3)

        Text(
            text = "Junior Advocate Practice Tracks",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold,
            color = GridDeepNavy
        )
        CompactAcademyIconGrid(items = trackItems, columns = 3)
    }
}

@Composable
fun AorPreparationTab(onOpenUrl: (String) -> Unit) {
    val gridItems = remember {
        VakeelDeskAcademyData.aorResources.mapIndexed { idx, link ->
            CompactGridButtonItem(
                id = "aor_$idx",
                label = link.title,
                subTag = link.badge,
                icon = iconForTopic(link.badge + " " + link.title),
                highlighted = idx < 3,
                testTag = "aor_res_$idx",
                onClick = { onOpenUrl(link.url) }
            )
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFFF8FAFF),
            border = BorderStroke(1.dp, GridBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Verified, contentDescription = null, tint = GridDeepNavy, modifier = Modifier.size(18.dp))
                Text(
                    text = "Supreme Court AOR Exam Portals, Rules, e-Filing & SCR",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = GridDeepNavy
                )
            }
        }

        CompactAcademyIconGrid(items = gridItems, columns = 3)
    }
}

@Composable
fun JudiciaryResourcesTab(
    customLatestJudgements: List<DynamicResourceEntity> = emptyList(),
    onOpenUrl: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = remember(customLatestJudgements) {
        val baseCats = listOf("All") + VakeelDeskAcademyData.judiciaryResources.map { it.category }.distinct()
        if (customLatestJudgements.isNotEmpty() && "Latest Judgements" !in baseCats) {
            baseCats + "Latest Judgements"
        } else {
            baseCats
        }
    }

    val filteredBuiltIn = remember(query, selectedCategory) {
        if (selectedCategory == "Latest Judgements") emptyList()
        else VakeelDeskAcademyData.judiciaryResources.filter { item ->
            val matchCat = selectedCategory == "All" || item.category == selectedCategory
            val q = query.trim().lowercase()
            val matchQ = q.isEmpty() ||
                item.name.lowercase().contains(q) ||
                item.category.lowercase().contains(q) ||
                item.stateCoverage.lowercase().contains(q)
            matchCat && matchQ
        }
    }

    val filteredJudgements = remember(customLatestJudgements, query, selectedCategory) {
        if (selectedCategory != "All" && selectedCategory != "Latest Judgements" && selectedCategory != "Judgments & Case Law") {
            emptyList()
        } else {
            val q = query.trim().lowercase()
            customLatestJudgements.filter { dyn ->
                q.isEmpty() ||
                    dyn.title.lowercase().contains(q) ||
                    dyn.subtitle.lowercase().contains(q) ||
                    dyn.badge.lowercase().contains(q)
            }
        }
    }

    val gridItems = remember(filteredBuiltIn, filteredJudgements) {
        val customItems = filteredJudgements.map { dyn ->
            CompactGridButtonItem(
                id = dyn.id,
                label = dyn.title,
                subTag = dyn.badge.ifBlank { "JUDGEMENT" },
                icon = iconForTopic("judgment " + dyn.title),
                highlighted = dyn.highlighted,
                testTag = "custom_judgement_${dyn.id}",
                onClick = {
                    val url = dyn.targetUrl.trim().ifBlank { "https://judgments.ecourts.gov.in/" }
                    onOpenUrl(url)
                }
            )
        }
        val builtInItems = filteredBuiltIn.map { res ->
            CompactGridButtonItem(
                id = res.id,
                label = res.name,
                subTag = res.sourceType,
                icon = iconForTopic(res.category + " " + res.name),
                highlighted = res.category == "Judgments & Case Law" && res.status == "Active",
                testTag = "judiciary_res_${res.id}",
                onClick = { onOpenUrl(res.url) }
            )
        }
        customItems + builtInItems
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
            placeholder = { Text("Search 24 Judiciary portals...", fontSize = 13.sp) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("academy_judiciary_search")
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            categories.forEach { cat ->
                LuxuryFilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = cat
                )
            }
        }

        CompactAcademyIconGrid(items = gridItems, columns = 3)
    }
}
