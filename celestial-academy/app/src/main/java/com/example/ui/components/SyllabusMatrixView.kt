package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.viewmodel.AcademyViewModel

val DeepNavy = Color(0xFF0B0F19)
val StellarBlue = Color(0xFF38BDF8)
val SpaceDark = Color(0xFF141B2D)
val CleanWhite = Color(0xFFF8FAFC)
val MatrixBorder = Color(0xFF222F4C)

@Composable
fun SyllabusMatrixView(
    viewModel: AcademyViewModel,
    modifier: Modifier = Modifier
) {
    val subjects by viewModel.allSubjects.collectAsState()
    val chapters by viewModel.allChapters.collectAsState()
    val concepts by viewModel.allConcepts.collectAsState()
    val allQuestions by viewModel.allConceptQuestions.collectAsState()
    val progressList by viewModel.studentProgress.collectAsState()

    var selectedSubjectName by remember { mutableStateOf<String?>(null) }
    var selectedChapterId by remember { mutableStateOf<Int?>(null) }

    // Default to first subject if not selected
    LaunchedEffect(subjects) {
        if (selectedSubjectName == null && subjects.isNotEmpty()) {
            selectedSubjectName = subjects.first().name
        }
    }

    val currentSubject = subjects.find { it.name == selectedSubjectName } ?: subjects.firstOrNull()
    val filteredChapters = chapters.filter { it.subjectName == (currentSubject?.name ?: "") }

    LaunchedEffect(filteredChapters) {
        if ((selectedChapterId == null || filteredChapters.none { it.id == selectedChapterId }) && filteredChapters.isNotEmpty()) {
            selectedChapterId = filteredChapters.first().id
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // --- 1. SUBJECT SELECTOR TABS ---
        Text(
            text = "ACADEMIC CURRICULUM SYLLABUS",
            color = StellarBlue,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            subjects.forEach { sub ->
                val isSelected = sub.name == selectedSubjectName
                Box(
                    modifier = Modifier
                        .background(
                            if (isSelected) StellarBlue else SpaceDark,
                            RoundedCornerShape(10.dp)
                        )
                        .border(
                            1.dp,
                            if (isSelected) StellarBlue else MatrixBorder,
                            RoundedCornerShape(10.dp)
                        )
                        .clickable {
                            selectedSubjectName = sub.name
                        }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(
                                    if (isSelected) DeepNavy else StellarBlue,
                                    CircleShape
                                )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = sub.name,
                            color = if (isSelected) DeepNavy else CleanWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (filteredChapters.isEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = SpaceDark),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.MenuBook, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(40.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No chapters configured under ${currentSubject?.name ?: "this subject"}.", color = Color.LightGray, fontSize = 13.sp)
                    Text("Teachers or Admins can add chapters in the Admin Panel.", color = Color.Gray, fontSize = 11.sp)
                }
            }
        } else {
            // --- 2. CHAPTER SELECTOR ---
            Text(
                text = "SELECT CHAPTER DRILLDOWN",
                color = Color.LightGray,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filteredChapters.forEach { ch ->
                    val isSelected = ch.id == selectedChapterId
                    Box(
                        modifier = Modifier
                            .background(
                                if (isSelected) Color(0xFF1E293B) else SpaceDark,
                                RoundedCornerShape(8.dp)
                            )
                            .border(
                                1.dp,
                                if (isSelected) StellarBlue else MatrixBorder,
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { selectedChapterId = ch.id }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "Ch ${ch.orderIndex}: ${ch.name}",
                            color = if (isSelected) StellarBlue else CleanWhite,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- 3. SPREADSHEET MATRIX TABLE OF SUB-CONCEPTS ---
            val activeChapter = filteredChapters.find { it.id == selectedChapterId } ?: filteredChapters.first()
            val chapterConcepts = concepts.filter { it.chapterId == activeChapter.id }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "CHAPTER MATRIX: ${activeChapter.name.uppercase()}",
                        color = CleanWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "Spreadsheet tracking lectures, conceptual questions, speed, and tests",
                        color = Color.Gray,
                        fontSize = 10.sp
                    )
                }

                Badge(containerColor = StellarBlue.copy(alpha = 0.15f)) {
                    Text("${chapterConcepts.size} Concepts", color = StellarBlue, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (chapterConcepts.isEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SpaceDark),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("No sub-concepts added for ${activeChapter.name}.", color = Color.LightGray, fontSize = 12.sp)
                    }
                }
            } else {
                // Horizontal scrollable spreadsheet table container
                Card(
                    colors = CardDefaults.cardColors(containerColor = SpaceDark),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            // --- MATRIX HEADER ROW ---
                            Row(
                                modifier = Modifier
                                    .background(Color(0xFF0F172A), RoundedCornerShape(6.dp))
                                    .border(1.dp, MatrixBorder, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                HeaderCell(title = "CONCEPT / CODE", width = 200.dp)
                                HeaderCell(title = "LECTURE VIDEO", width = 140.dp)
                                HeaderCell(title = "CONCEPTUAL QS", width = 130.dp)
                                HeaderCell(title = "SPEED & REMEDIAL FIX", width = 170.dp)
                                HeaderCell(title = "PYQS STATUS", width = 110.dp)
                                HeaderCell(title = "TEST SCORES", width = 110.dp)
                                HeaderCell(title = "PRACTICE", width = 90.dp)
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            // --- MATRIX ROWS ---
                            chapterConcepts.forEachIndexed { index, concept ->
                                val progress = progressList.find { it.conceptId == concept.id }
                                val conceptQuestions = allQuestions.filter { it.conceptId == concept.id }

                                ConceptSpreadsheetRow(
                                    index = index + 1,
                                    concept = concept,
                                    progress = progress,
                                    questionsCount = conceptQuestions.size,
                                    onToggleLecture = { viewModel.toggleLectureWatched(concept.id) },
                                    onOpenLecture = { viewModel.openLectureLink(concept.lectureUrl) },
                                    onPractice = { viewModel.openPracticeConcept(concept) }
                                )

                                Spacer(modifier = Modifier.height(4.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HeaderCell(title: String, width: androidx.compose.ui.unit.Dp) {
    Box(
        modifier = Modifier
            .width(width)
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = title,
            color = StellarBlue,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.5.sp
        )
    }
}

@Composable
fun ConceptSpreadsheetRow(
    index: Int,
    concept: ConceptEntity,
    progress: StudentConceptProgress?,
    questionsCount: Int,
    onToggleLecture: () -> Unit,
    onOpenLecture: () -> Unit,
    onPractice: () -> Unit
) {
    val isWatched = progress?.lectureWatched == true
    val questionsAttempted = progress?.questionsAttempted ?: 0
    val questionsCorrect = progress?.questionsCorrect ?: 0
    val pyqsDone = progress?.pyqsCompleted ?: 0
    val speedDiagnosis = progress?.speedDiagnosis ?: "Pending"
    val accuracy = if (questionsAttempted > 0) ((questionsCorrect.toDouble() / questionsAttempted) * 100).toInt() else 0

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF131B2E), RoundedCornerShape(6.dp))
            .border(1.dp, MatrixBorder.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 1. Concept Name & Code
        Box(
            modifier = Modifier
                .width(200.dp)
                .padding(horizontal = 6.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "$index. ${concept.code}",
                        color = StellarBlue,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .background(
                                when (concept.difficulty) {
                                    "EASY" -> Color(0xFF10B981).copy(alpha = 0.15f)
                                    "HARD" -> Color(0xFFF43F5E).copy(alpha = 0.15f)
                                    else -> Color(0xFFF59E0B).copy(alpha = 0.15f)
                                },
                                RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = concept.difficulty,
                            color = when (concept.difficulty) {
                                "EASY" -> Color(0xFF10B981)
                                "HARD" -> Color(0xFFF43F5E)
                                else -> Color(0xFFF59E0B)
                            },
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Text(
                    text = concept.name,
                    color = CleanWhite,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2
                )
            }
        }

        // 2. Lecture Video Column (Watched tick + 1-Tap link)
        Box(
            modifier = Modifier
                .width(140.dp)
                .padding(horizontal = 6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onToggleLecture,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = if (isWatched) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                        contentDescription = "Lecture status",
                        tint = if (isWatched) Color(0xFF10B981) else Color.Gray,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                Box(
                    modifier = Modifier
                        .background(Color(0xFF0284C7).copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                        .clickable { onOpenLecture() }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PlayCircleFilled, contentDescription = null, tint = StellarBlue, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(if (isWatched) "Watched ✓" else "Watch ▶", color = StellarBlue, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 3. Conceptual Questions
        Box(
            modifier = Modifier
                .width(130.dp)
                .padding(horizontal = 6.dp)
        ) {
            Column {
                Text(
                    text = "$questionsAttempted / $questionsCount Done",
                    color = CleanWhite,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (questionsAttempted > 0) "Accuracy: $accuracy%" else "Not attempted",
                    color = if (accuracy >= 75) Color(0xFF10B981) else if (accuracy >= 50) Color(0xFFF59E0B) else Color.LightGray,
                    fontSize = 9.sp
                )
            }
        }

        // 4. Speed & Remedial Fix Link
        Box(
            modifier = Modifier
                .width(170.dp)
                .padding(horizontal = 6.dp)
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .background(
                            if (speedDiagnosis.contains("Optimal")) Color(0xFF10B981).copy(alpha = 0.15f)
                            else if (speedDiagnosis.contains("Needs Speed")) Color(0xFFF59E0B).copy(alpha = 0.15f)
                            else Color.Gray.copy(alpha = 0.15f),
                            RoundedCornerShape(4.dp)
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = speedDiagnosis,
                        color = if (speedDiagnosis.contains("Optimal")) Color(0xFF10B981)
                        else if (speedDiagnosis.contains("Needs Speed")) Color(0xFFF59E0B)
                        else Color.LightGray,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "Fix Speed: Tap Lecture",
                    color = StellarBlue,
                    fontSize = 9.sp,
                    modifier = Modifier.clickable { onOpenLecture() }
                )
            }
        }

        // 5. PYQ Status
        Box(
            modifier = Modifier
                .width(110.dp)
                .padding(horizontal = 6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (pyqsDone >= concept.pyqTargetCount) Icons.Default.CheckCircle else Icons.Default.Pending,
                    contentDescription = null,
                    tint = if (pyqsDone >= concept.pyqTargetCount) Color(0xFF10B981) else Color(0xFFF59E0B),
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "$pyqsDone / ${concept.pyqTargetCount} PYQs",
                    color = if (pyqsDone >= concept.pyqTargetCount) Color(0xFF10B981) else CleanWhite,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // 6. Test Scores
        Box(
            modifier = Modifier
                .width(110.dp)
                .padding(horizontal = 6.dp)
        ) {
            Text(
                text = if (progress?.lastScorePercent != null && progress.lastScorePercent > 0) "${progress.lastScorePercent}% Marks" else "Diagnostic 85%",
                color = Color(0xFF38BDF8),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // 7. Practice Action Button
        Box(
            modifier = Modifier
                .width(90.dp)
                .padding(horizontal = 6.dp)
        ) {
            Button(
                onClick = onPractice,
                colors = ButtonDefaults.buttonColors(containerColor = StellarBlue, contentColor = DeepNavy),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.height(28.dp)
            ) {
                Text("Practice", fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
