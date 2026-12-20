package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Translate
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AcademyCourseEntry
import com.example.data.AcademyResourceLink
import com.example.data.JudiciaryResourceEntry
import com.example.data.VakeelDeskAcademyData
import com.example.ui.theme.LuxuryBorderSubtle
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.LuxuryGoldChampagne
import com.example.ui.theme.LuxuryGoldDeep
import com.example.ui.theme.LuxuryGoldLight
import com.example.ui.theme.LuxuryNavyObsidian
import com.example.ui.theme.LuxuryNavyPrimary
import com.example.ui.theme.LuxuryNavySecondary
import com.example.ui.theme.LuxuryRoyalBlue
import com.example.ui.theme.LuxurySuccess
import com.example.ui.theme.VakilAmber
import com.example.ui.theme.VakilGold
import com.example.ui.theme.VakilOnGold

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FreeCoursesAcademyTab(onOpenUrl: (String) -> Unit) {
    var query by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("ALL") } // ALL, PUBLISH, CONDITIONAL

    val filtered = remember(query, statusFilter) {
        VakeelDeskAcademyData.freeCourses.filter { c ->
            val matchStatus = when (statusFilter) {
                "PUBLISH" -> !c.isConditional
                "CONDITIONAL" -> c.isConditional
                else -> true
            }
            val q = query.trim().lowercase()
            val matchQuery = q.isEmpty() ||
                c.title.lowercase().contains(q) ||
                c.category.lowercase().contains(q) ||
                c.provider.lowercase().contains(q)
            matchStatus && matchQuery
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Intro Summary Card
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
                        text = "17 Free Legal Certificate Courses",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = LuxuryNavyPrimary
                    )
                    Text(
                        text = "UNCITRAL, Oxford/UNESCO, Amnesty, UNODC & India portals. Both course & certificate marked ₹0 by provider.",
                        style = MaterialTheme.typography.labelSmall,
                        color = LuxuryNavySecondary.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // Search & Filter
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            placeholder = { Text("Search course, provider or law topic...") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("academy_courses_search")
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LuxuryFilterChip(
                selected = statusFilter == "ALL",
                onClick = { statusFilter = "ALL" },
                label = "All (${VakeelDeskAcademyData.freeCourses.size})"
            )
            LuxuryFilterChip(
                selected = statusFilter == "PUBLISH",
                onClick = { statusFilter = "PUBLISH" },
                label = "Verified Free (14)"
            )
            LuxuryFilterChip(
                selected = statusFilter == "CONDITIONAL",
                onClick = { statusFilter = "CONDITIONAL" },
                label = "Conditional - Verify (3)"
            )
        }

        if (filtered.isEmpty()) {
            Text(
                text = "No courses match \"$query\". Try clearing your search.",
                style = MaterialTheme.typography.bodySmall,
                color = LuxuryNavySecondary.copy(alpha = 0.7f),
                modifier = Modifier.padding(vertical = 8.dp)
            )
        } else {
            filtered.forEach { course ->
                AcademyCourseCard(course = course, onOpenUrl = onOpenUrl)
            }
        }

        // Legal Research Essentials (Sheet 2)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Legal Research Essentials (Official Portals)",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            color = LuxuryNavyPrimary
        )
        VakeelDeskAcademyData.researchEssentials.forEach { link ->
            AcademyPortalRow(link = link, onOpenUrl = onOpenUrl)
        }

        // Transparency Note (Sheet 3)
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFFFFFBEB),
            border = BorderStroke(1.dp, VakilAmber.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = Color(0xFF92400E), modifier = Modifier.size(16.dp))
                    Text(
                        text = "Transparency: Paid-Certificate Platforms",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF92400E)
                    )
                }
                Text(
                    text = "These platforms offer free learning, but certificates may require fees or conditions:",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF92400E)
                )
                VakeelDeskAcademyData.excludedOrConditionalPlatforms.forEach { ex ->
                    Text(
                        text = "• ${ex.platform}: ${ex.condition}",
                        style = MaterialTheme.typography.labelSmall,
                        color = LuxuryNavyPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun AcademyCourseCard(
    course: AcademyCourseEntry,
    onOpenUrl: (String) -> Unit
) {
    val badgeColor = if (course.isConditional) Color(0xFFB45309) else LuxurySuccess
    val badgeBg = if (course.isConditional) Color(0xFFFEF3C7) else LuxurySuccess.copy(alpha = 0.14f)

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
            modifier = Modifier.padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(shape = RoundedCornerShape(50), color = badgeBg) {
                    Text(
                        text = if (course.isConditional) "CONDITIONAL • VERIFY" else "FREE • ${course.country.uppercase()}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        fontWeight = FontWeight.ExtraBold,
                        color = badgeColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = course.duration,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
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
                text = "${course.provider} • ${course.category}",
                style = MaterialTheme.typography.labelSmall,
                color = LuxuryRoyalBlue,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = course.relevance,
                style = MaterialTheme.typography.bodySmall,
                color = LuxuryNavySecondary.copy(alpha = 0.85f)
            )
            Text(
                text = "Learning: ${course.learningFee} | Certificate: ${course.certificateFee}",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = badgeColor,
                fontWeight = FontWeight.SemiBold
            )
            OutlinedButton(
                onClick = { onOpenUrl(course.directUrl) },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, LuxuryRoyalBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Open Official Course Portal", fontWeight = FontWeight.ExtraBold, color = LuxuryRoyalBlue)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AibeAcademyTab(onOpenUrl: (String) -> Unit) {
    var isHindi by remember { mutableStateOf(false) }
    var examMode by remember { mutableStateOf(false) }
    var currentQ by remember { mutableIntStateOf(0) }
    val selectedAnswers = remember { mutableStateMapOf<Int, Int>() }
    var submitted by remember { mutableStateOf(false) }
    var attempts by remember { mutableIntStateOf(0) }
    var bestScore by remember { mutableIntStateOf(0) }

    val questions = VakeelDeskAcademyData.aibeQuizQuestions
    val q = questions[currentQ]

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Bilingual Hero Header
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.Transparent,
            border = BorderStroke(1.dp, LuxuryGold.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .background(Brush.horizontalGradient(listOf(LuxuryNavyObsidian, LuxuryNavyPrimary)))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isHindi) "मुफ्त AIBE तैयारी" else "FREE AIBE PREPARATION",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        fontWeight = FontWeight.ExtraBold,
                        color = LuxuryGold
                    )
                    OutlinedButton(
                        onClick = { isHindi = !isHindi },
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, LuxuryGoldLight),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Translate, contentDescription = "Toggle Language", tint = LuxuryGoldLight, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isHindi) "English" else "हिंदी", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                Text(
                    text = if (isHindi) "AIBE की तैयारी करें। अपना कानूनी करियर बनाएं।" else "Prepare for AIBE. Build your legal career.",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Text(
                    text = if (isHindi)
                        "स्टडी मटेरियल, बेयर एक्ट्स, पुराने प्रश्नपत्र, वीडियो लेक्चर और प्रैक्टिस टेस्ट — एक ही मुफ्त प्लेटफॉर्म पर।"
                    else
                        "Study material, Bare Acts, previous papers, video lectures and practice tests in one free learning space.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AibeStatPill("Attempts", "$attempts", Modifier.weight(1f))
                    AibeStatPill("Answered", "${selectedAnswers.size}/${questions.size}", Modifier.weight(1f))
                    AibeStatPill("Best", if (attempts == 0) "-" else "$bestScore/${questions.size}", Modifier.weight(1f))
                }
            }
        }

        // Syllabus Sequence
        Text(
            text = "High-Weightage Syllabus Sequence",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            color = LuxuryNavyPrimary
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            VakeelDeskAcademyData.aibeSyllabusBreakdown.forEach { (subject, count) ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFF3F6FC),
                    border = BorderStroke(1.dp, Color(0xFFD6E2F5))
                ) {
                    Text(
                        text = "$subject • $count",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        fontWeight = FontWeight.Bold,
                        color = LuxuryNavyPrimary,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Interactive MCQ Practice Engine
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFFF8FAFF),
            border = BorderStroke(1.2.dp, LuxuryRoyalBlue.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("aibe_mcq_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Quiz, contentDescription = null, tint = LuxuryRoyalBlue, modifier = Modifier.size(18.dp))
                        Text(
                            text = "AIBE Mock MCQ (${currentQ + 1}/${questions.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryNavyPrimary
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        LuxuryFilterChip(
                            selected = !examMode,
                            onClick = { examMode = false },
                            label = "Practice"
                        )
                        LuxuryFilterChip(
                            selected = examMode,
                            onClick = { examMode = true },
                            label = "Exam"
                        )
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
                        val borderCol = when {
                            showInstant && isCorrect -> LuxurySuccess
                            showInstant && picked && !isCorrect -> MaterialTheme.colorScheme.error
                            picked -> LuxuryRoyalBlue
                            else -> LuxuryBorderSubtle
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = bg,
                            border = BorderStroke(1.2.dp, borderCol),
                            onClick = { selectedAnswers[currentQ] = idx },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${('A' + idx)}. $opt",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = if (picked) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    color = LuxuryNavyPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                if (showInstant && isCorrect) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Correct", tint = LuxurySuccess, modifier = Modifier.size(18.dp))
                                } else if (showInstant && picked) {
                                    Icon(Icons.Rounded.Cancel, contentDescription = "Incorrect", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }

                    if (!examMode && selectedAnswers.containsKey(currentQ)) {
                        val correct = selectedAnswers[currentQ] == q.correctIndex
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (correct) Color(0xFFECFDF5) else Color(0xFFFFFBEB),
                            border = BorderStroke(1.dp, if (correct) LuxurySuccess.copy(alpha = 0.5f) else VakilAmber.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = (if (correct) "Correct! " else "Explanation: ") + q.explanation,
                                style = MaterialTheme.typography.labelSmall,
                                color = LuxuryNavyPrimary,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { if (currentQ > 0) currentQ-- },
                            enabled = currentQ > 0,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text("Previous", fontWeight = FontWeight.Bold)
                        }
                        if (currentQ < questions.lastIndex) {
                            Button(
                                onClick = { currentQ++ },
                                colors = ButtonDefaults.buttonColors(containerColor = LuxuryNavyPrimary, contentColor = Color.White),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text("Next Question", fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Button(
                                onClick = {
                                    val score = questions.indices.count { selectedAnswers[it] == questions[it].correctIndex }
                                    attempts++
                                    if (score > bestScore) bestScore = score
                                    submitted = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = VakilGold, contentColor = VakilOnGold),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("aibe_submit_quiz_button")
                            ) {
                                Text("Submit Test", fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                } else {
                    val score = questions.indices.count { selectedAnswers[it] == questions[it].correctIndex }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFECFDF5),
                        border = BorderStroke(1.dp, LuxurySuccess.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Score: $score / ${questions.size} (${score * 100 / questions.size}%)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = LuxurySuccess
                            )
                            Text(
                                text = "Demo score only. Review every explanation below:",
                                style = MaterialTheme.typography.labelSmall,
                                color = LuxuryNavySecondary
                            )
                        }
                    }
                    questions.forEachIndexed { i, item ->
                        val ok = selectedAnswers[i] == item.correctIndex
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White, RoundedCornerShape(10.dp))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "${i + 1}. ${item.questionEn}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = LuxuryNavyPrimary
                            )
                            Text(
                                text = "Answer: ${item.options[item.correctIndex]} • ${if (ok) "Correct" else "Review"}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (ok) LuxurySuccess else Color(0xFFB45309)
                            )
                            Text(
                                text = item.explanation,
                                style = MaterialTheme.typography.labelSmall,
                                color = LuxuryNavySecondary.copy(alpha = 0.8f)
                            )
                        }
                    }
                    Button(
                        onClick = {
                            selectedAnswers.clear()
                            currentQ = 0
                            submitted = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = LuxuryNavyPrimary, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Retake Practice Test", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Official & Practice AIBE Resources (10 links)
        Text(
            text = "AIBE Official & Practice Resources (10)",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            color = LuxuryNavyPrimary
        )
        VakeelDeskAcademyData.aibeResources.forEach { link ->
            AcademyPortalRow(link = link, onOpenUrl = onOpenUrl)
        }

        // Junior Advocate Learning Centre (6 tracks)
        Text(
            text = "Junior Advocate Learning Centre",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            color = LuxuryNavyPrimary
        )
        VakeelDeskAcademyData.juniorAdvocateTracks.forEach { track ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFFFFBF0),
                border = BorderStroke(1.dp, LuxuryGoldDeep.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.WorkOutline, contentDescription = null, tint = LuxuryNavyPrimary, modifier = Modifier.size(20.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "${track.tag} • ${track.title}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = LuxuryNavyPrimary
                        )
                        Text(
                            text = track.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = LuxuryNavySecondary.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }
        Text(
            text = "Independent educational initiative. Not affiliated with the Bar Council of India. Always verify syllabus and rules from official BCI/AIBE portals.",
            style = MaterialTheme.typography.labelSmall,
            color = LuxuryNavySecondary.copy(alpha = 0.7f)
        )
    }
}

@Composable
fun JudiciaryResourcesTab(onOpenUrl: (String) -> Unit) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = remember {
        listOf("All") + VakeelDeskAcademyData.judiciaryResources.map { it.category }.distinct()
    }

    val filtered = remember(query, selectedCategory) {
        VakeelDeskAcademyData.judiciaryResources.filter { item ->
            val matchCat = selectedCategory == "All" || item.category == selectedCategory
            val q = query.trim().lowercase()
            val matchQ = q.isEmpty() ||
                item.name.lowercase().contains(q) ||
                item.description.lowercase().contains(q) ||
                item.category.lowercase().contains(q) ||
                item.stateCoverage.lowercase().contains(q)
            matchCat && matchQ
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFFF2F7FF),
            border = BorderStroke(1.dp, LuxuryRoyalBlue.copy(alpha = 0.35f)),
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
                        .background(LuxuryRoyalBlue.copy(alpha = 0.14f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Balance, contentDescription = null, tint = LuxuryRoyalBlue, modifier = Modifier.size(20.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Pan-India Free Judiciary Resources (24)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = LuxuryNavyPrimary
                    )
                    Text(
                        text = "Bare Acts, Supreme Court/eCourts judgments, Sansad, e-PG Pathshala, SWAYAM, video lectures & PYQs.",
                        style = MaterialTheme.typography.labelSmall,
                        color = LuxuryNavySecondary.copy(alpha = 0.8f)
                    )
                }
            }
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            placeholder = { Text("Search Bare Acts, judgments, PYQs...") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("academy_judiciary_search")
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { cat ->
                LuxuryFilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = cat
                )
            }
        }

        filtered.forEach { res ->
            JudiciaryResourceCard(res = res, onOpenUrl = onOpenUrl)
        }
    }
}

@Composable
private fun JudiciaryResourceCard(
    res: JudiciaryResourceEntry,
    onOpenUrl: (String) -> Unit
) {
    val active = res.status == "Active"
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFDCE6F5)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("judiciary_res_${res.id}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${res.sourceType.uppercase()} • ${res.stateCoverage}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                    fontWeight = FontWeight.ExtraBold,
                    color = LuxuryRoyalBlue
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (active) LuxurySuccess.copy(alpha = 0.14f) else Color(0xFFFEF3C7)
                ) {
                    Text(
                        text = res.status,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        fontWeight = FontWeight.Bold,
                        color = if (active) LuxurySuccess else Color(0xFFB45309),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
            Text(
                text = res.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = LuxuryNavyPrimary
            )
            Text(
                text = res.description,
                style = MaterialTheme.typography.bodySmall,
                color = LuxuryNavySecondary.copy(alpha = 0.85f)
            )
            Text(
                text = "Language: ${res.language} • Login: ${res.loginRequired} • ${res.freeNote}",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = LuxuryNavySecondary.copy(alpha = 0.72f)
            )
            OutlinedButton(
                onClick = { onOpenUrl(res.url) },
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, LuxuryNavyPrimary.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Open Resource", fontWeight = FontWeight.Bold, color = LuxuryNavyPrimary)
            }
        }
    }
}

@Composable
private fun AcademyPortalRow(
    link: AcademyResourceLink,
    onOpenUrl: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFDCE6F5)),
        onClick = { onOpenUrl(link.url) },
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = link.badge,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                    fontWeight = FontWeight.ExtraBold,
                    color = if (link.isOfficial) LuxurySuccess else LuxuryRoyalBlue
                )
                Text(
                    text = link.title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = LuxuryNavyPrimary
                )
                Text(
                    text = link.description,
                    style = MaterialTheme.typography.labelSmall,
                    color = LuxuryNavySecondary.copy(alpha = 0.8f)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "Open ${link.title}", tint = LuxuryRoyalBlue, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun AibeStatPill(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color.White.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, LuxuryGoldChampagne.copy(alpha = 0.3f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = LuxuryGold)
            Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp), color = Color.White.copy(alpha = 0.8f))
        }
    }
}
