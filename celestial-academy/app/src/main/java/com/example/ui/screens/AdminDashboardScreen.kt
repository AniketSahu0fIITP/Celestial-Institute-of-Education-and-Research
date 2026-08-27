package com.example.ui.screens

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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.ai.ReTeachRecommendation
import com.example.data.model.*
import com.example.ui.common.FormulaRenderer
import com.example.ui.components.MatrixBorder
import com.example.viewmodel.AcademyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(viewModel: AcademyViewModel) {
    val currentAdmin by viewModel.currentUser.collectAsState()
    val students by viewModel.allStudents.collectAsState()
    val subjects by viewModel.allSubjects.collectAsState()
    val chapters by viewModel.allChapters.collectAsState()
    val concepts by viewModel.allConcepts.collectAsState()
    val conceptQuestions by viewModel.allConceptQuestions.collectAsState()
    val progressList by viewModel.allProgress.collectAsState()
    val questions by viewModel.allQuestions.collectAsState()
    val testAttempts by viewModel.allAttempts.collectAsState()
    val reTeachRecs by viewModel.reTeachRecommendations.collectAsState()
    val aiBreakdown by viewModel.aiQuestionBreakdown.collectAsState()
    val isAiAnalyzing by viewModel.isAiAnalyzing.collectAsState()

    var activeTab by remember { mutableStateOf("SYLLABUS_ARCHITECT") }

    Scaffold(
        containerColor = DeepNavy,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("CELESTIAL INSTITUTE OF EDUCATION & RESEARCH", color = StellarBlue, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 0.5.sp)
                        Text(currentAdmin?.name ?: "Director & Academic Console", color = CleanWhite, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.logout() }) {
                        Icon(imageVector = Icons.Default.ExitToApp, contentDescription = "Log out", tint = Color.Red)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SpaceDark)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(DeepNavy)
                .padding(16.dp)
        ) {
            // Tab Selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .background(SpaceDark, RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                AdminTabButton(
                    title = "SYLLABUS ARCHITECT",
                    icon = Icons.Default.AccountTree,
                    isSelected = activeTab == "SYLLABUS_ARCHITECT",
                    onClick = { activeTab = "SYLLABUS_ARCHITECT" }
                )
                AdminTabButton(
                    title = "STUDENT ANALYTICS & AI",
                    icon = Icons.Default.AutoGraph,
                    isSelected = activeTab == "ANALYTICS",
                    onClick = { activeTab = "ANALYTICS" }
                )
                AdminTabButton(
                    title = "STUDENTS (${students.size})",
                    icon = Icons.Default.People,
                    isSelected = activeTab == "STUDENTS",
                    onClick = { activeTab = "STUDENTS" }
                )
                AdminTabButton(
                    title = "TEST BANK (${questions.size})",
                    icon = Icons.Default.Book,
                    isSelected = activeTab == "TEST_BANK",
                    onClick = { activeTab = "TEST_BANK" }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            when (activeTab) {
                "SYLLABUS_ARCHITECT" -> SyllabusArchitectTab(
                    viewModel = viewModel,
                    subjects = subjects,
                    chapters = chapters,
                    concepts = concepts,
                    conceptQuestions = conceptQuestions
                )
                "ANALYTICS" -> AdminAnalyticsAndAiTab(
                    viewModel = viewModel,
                    students = students,
                    subjects = subjects,
                    chapters = chapters,
                    concepts = concepts,
                    progressList = progressList,
                    reTeachRecs = reTeachRecs,
                    aiBreakdown = aiBreakdown,
                    isAiAnalyzing = isAiAnalyzing
                )
                "STUDENTS" -> AdminStudentsRosterTab(
                    students = students,
                    testAttempts = testAttempts,
                    progressList = progressList
                )
                "TEST_BANK" -> AdminTestBankTab(
                    viewModel = viewModel,
                    questions = questions
                )
            }
        }
    }
}

@Composable
fun AdminTabButton(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .background(
                if (isSelected) StellarBlue else Color.Transparent,
                RoundedCornerShape(8.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) DeepNavy else Color.LightGray,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                title,
                color = if (isSelected) DeepNavy else Color.LightGray,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            )
        }
    }
}

// --- TAB 1: SYLLABUS ARCHITECT & CREATION TOOLS ---
@Composable
fun SyllabusArchitectTab(
    viewModel: AcademyViewModel,
    subjects: List<SubjectEntity>,
    chapters: List<ChapterEntity>,
    concepts: List<ConceptEntity>,
    conceptQuestions: List<ConceptQuestionEntity>
) {
    var subSection by remember { mutableStateOf("ADD_CONCEPT_QUESTION") } // "ADD_SUBJECT", "ADD_CHAPTER", "ADD_CONCEPT", "ADD_CONCEPT_QUESTION"

    // Subject creation states
    var newSubjectName by remember { mutableStateOf("") }
    var newSubjectCode by remember { mutableStateOf("") }

    // Chapter creation states
    var selectedSubjectIdForChapter by remember { mutableStateOf(subjects.firstOrNull()?.id ?: 0) }
    var newChapterName by remember { mutableStateOf("") }
    var newChapterOrder by remember { mutableStateOf("1") }
    var newChapterWeightage by remember { mutableStateOf("High") }

    // Concept creation states
    var selectedChapterIdForConcept by remember { mutableStateOf(chapters.firstOrNull()?.id ?: 0) }
    var newConceptCode by remember { mutableStateOf("") }
    var newConceptName by remember { mutableStateOf("") }
    var newConceptLectureUrl by remember { mutableStateOf("https://www.youtube.com") }
    var newConceptPyqCount by remember { mutableStateOf("10") }
    var newConceptSpeed by remember { mutableStateOf("90") }
    var newConceptDifficulty by remember { mutableStateOf("MEDIUM") }

    // Concept Question creation states
    var selectedConceptIdForQuestion by remember { mutableStateOf(concepts.firstOrNull()?.id ?: 0) }
    var newQText by remember { mutableStateOf("") }
    var newQLatex by remember { mutableStateOf("") }
    var newQImageUrl by remember { mutableStateOf("") }
    var newQOptA by remember { mutableStateOf("") }
    var newQOptB by remember { mutableStateOf("") }
    var newQOptC by remember { mutableStateOf("") }
    var newQOptD by remember { mutableStateOf("") }
    var newQCorrectOpt by remember { mutableStateOf("A") }
    var newQExplanation by remember { mutableStateOf("") }
    var newQPyqYear by remember { mutableStateOf("JEE Main 2024") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SpaceDark),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("SYLLABUS & CURRICULUM MANAGEMENT ENGINE", color = StellarBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("Design the curriculum hierarchy: Subjects ➔ Chapters ➔ Sub-Concepts ➔ Questions with JPG Diagrams & 1-Tap Lecture URLs", color = Color.LightGray, fontSize = 11.sp)

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ActionPill("+ Subject", subSection == "ADD_SUBJECT") { subSection = "ADD_SUBJECT" }
                        ActionPill("+ Chapter", subSection == "ADD_CHAPTER") { subSection = "ADD_CHAPTER" }
                        ActionPill("+ Sub-Concept", subSection == "ADD_CONCEPT") { subSection = "ADD_CONCEPT" }
                        ActionPill("+ Question (Image/LaTeX)", subSection == "ADD_CONCEPT_QUESTION") { subSection = "ADD_CONCEPT_QUESTION" }
                    }
                }
            }
        }

        // --- SUB-FORM: ADD SUBJECT ---
        if (subSection == "ADD_SUBJECT") {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SpaceDark),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, MatrixBorder, RoundedCornerShape(12.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Add Extra Subject to Curriculum", color = CleanWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = newSubjectName,
                            onValueChange = { newSubjectName = it },
                            label = { Text("Subject Name (e.g. BIOLOGY, COMPUTER SCIENCE)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = newSubjectCode,
                            onValueChange = { newSubjectCode = it },
                            label = { Text("Code (e.g. BIO, CS)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                viewModel.addSubject(newSubjectName, newSubjectCode, "#38BDF8")
                                newSubjectName = ""
                                newSubjectCode = ""
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = StellarBlue, contentColor = DeepNavy),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Save Subject", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // --- SUB-FORM: ADD CHAPTER ---
        if (subSection == "ADD_CHAPTER") {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SpaceDark),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, MatrixBorder, RoundedCornerShape(12.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Add Chapter under Subject", color = CleanWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(10.dp))

                        Text("Select Target Subject:", color = Color.Gray, fontSize = 11.sp)
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            subjects.forEach { s ->
                                FilterChip(
                                    selected = selectedSubjectIdForChapter == s.id,
                                    onClick = { selectedSubjectIdForChapter = s.id },
                                    label = { Text(s.name, fontSize = 11.sp) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = newChapterName,
                            onValueChange = { newChapterName = it },
                            label = { Text("Chapter Title (e.g. Optics, Electrostatics)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = newChapterOrder,
                                onValueChange = { newChapterOrder = it },
                                label = { Text("Order Index") },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = newChapterWeightage,
                                onValueChange = { newChapterWeightage = it },
                                label = { Text("Weightage (High/Med)") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                val s = subjects.find { it.id == selectedSubjectIdForChapter } ?: subjects.firstOrNull()
                                if (s != null) {
                                    viewModel.addChapter(s.id, s.name, newChapterName, newChapterOrder.toIntOrNull() ?: 1, newChapterWeightage)
                                    newChapterName = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = StellarBlue, contentColor = DeepNavy),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Save Chapter", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // --- SUB-FORM: ADD CONCEPT ---
        if (subSection == "ADD_CONCEPT") {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SpaceDark),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, MatrixBorder, RoundedCornerShape(12.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Add Sub-Concept with 1-Tap Lecture Link", color = CleanWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(10.dp))

                        Text("Select Target Chapter:", color = Color.Gray, fontSize = 11.sp)
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            chapters.forEach { ch ->
                                FilterChip(
                                    selected = selectedChapterIdForConcept == ch.id,
                                    onClick = { selectedChapterIdForConcept = ch.id },
                                    label = { Text("${ch.subjectName}: ${ch.name}", fontSize = 10.sp) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = newConceptCode,
                                onValueChange = { newConceptCode = it },
                                label = { Text("Code (e.g. PHY-OPT-01)") },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = newConceptDifficulty,
                                onValueChange = { newConceptDifficulty = it },
                                label = { Text("Difficulty (EASY/MED/HARD)") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = newConceptName,
                            onValueChange = { newConceptName = it },
                            label = { Text("Sub-Concept Name (e.g. Total Internal Reflection & Prisms)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = newConceptLectureUrl,
                            onValueChange = { newConceptLectureUrl = it },
                            label = { Text("Lecture Video URL (1-Tap Accessible YouTube/Drive)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = newConceptPyqCount,
                                onValueChange = { newConceptPyqCount = it },
                                label = { Text("Target PYQs") },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = newConceptSpeed,
                                onValueChange = { newConceptSpeed = it },
                                label = { Text("Target Speed (sec)") },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                val ch = chapters.find { it.id == selectedChapterIdForConcept } ?: chapters.firstOrNull()
                                if (ch != null) {
                                    viewModel.addConcept(
                                        chapterId = ch.id,
                                        subjectName = ch.subjectName,
                                        chapterName = ch.name,
                                        code = newConceptCode,
                                        name = newConceptName,
                                        lectureUrl = newConceptLectureUrl,
                                        pyqTargetCount = newConceptPyqCount.toIntOrNull() ?: 10,
                                        optimalSpeedSec = newConceptSpeed.toIntOrNull() ?: 90,
                                        difficulty = newConceptDifficulty.uppercase()
                                    )
                                    newConceptCode = ""
                                    newConceptName = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = StellarBlue, contentColor = DeepNavy),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Save Concept", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // --- SUB-FORM: ADD QUESTION UNDER CONCEPT ---
        if (subSection == "ADD_CONCEPT_QUESTION") {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SpaceDark),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, MatrixBorder, RoundedCornerShape(12.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Add Multiple Questions with JPG Images & LaTeX under Concept", color = CleanWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(10.dp))

                        Text("Select Target Concept:", color = Color.Gray, fontSize = 11.sp)
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            concepts.forEach { c ->
                                FilterChip(
                                    selected = selectedConceptIdForQuestion == c.id,
                                    onClick = { selectedConceptIdForQuestion = c.id },
                                    label = { Text("${c.code}: ${c.name}", fontSize = 10.sp, maxLines = 1) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = newQText,
                            onValueChange = { newQText = it },
                            label = { Text("Question Problem Statement") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = newQLatex,
                            onValueChange = { newQLatex = it },
                            label = { Text("LaTeX Formula (e.g. \\frac{2}{5}MR^2 or \\int_0^\\pi \\sin x dx)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = newQImageUrl,
                            onValueChange = { newQImageUrl = it },
                            label = { Text("Image / Diagram JPG URL (Optional)") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedTextField(value = newQOptA, onValueChange = { newQOptA = it }, label = { Text("Option A") }, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = newQOptB, onValueChange = { newQOptB = it }, label = { Text("Option B") }, modifier = Modifier.weight(1f))
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedTextField(value = newQOptC, onValueChange = { newQOptC = it }, label = { Text("Option C") }, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = newQOptD, onValueChange = { newQOptD = it }, label = { Text("Option D") }, modifier = Modifier.weight(1f))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = newQCorrectOpt,
                                onValueChange = { newQCorrectOpt = it.uppercase() },
                                label = { Text("Correct (A/B/C/D)") },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = newQPyqYear,
                                onValueChange = { newQPyqYear = it },
                                label = { Text("PYQ Tag (e.g. JEE Adv 2024)") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = newQExplanation,
                            onValueChange = { newQExplanation = it },
                            label = { Text("Step-by-Step Solution Explanation") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                val c = concepts.find { it.id == selectedConceptIdForQuestion } ?: concepts.firstOrNull()
                                if (c != null) {
                                    viewModel.addConceptQuestion(
                                        conceptId = c.id,
                                        chapterId = c.chapterId,
                                        subjectName = c.subjectName,
                                        questionText = newQText,
                                        latexFormula = newQLatex,
                                        imageUrl = newQImageUrl,
                                        isNumerical = false,
                                        optionA = newQOptA,
                                        optionB = newQOptB,
                                        optionC = newQOptC,
                                        optionD = newQOptD,
                                        correctOption = newQCorrectOpt,
                                        correctNumerical = 0.0,
                                        explanationText = newQExplanation,
                                        pyqYear = newQPyqYear,
                                        isPyq = true
                                    )
                                    newQText = ""
                                    newQLatex = ""
                                    newQImageUrl = ""
                                    newQOptA = ""
                                    newQOptB = ""
                                    newQOptC = ""
                                    newQOptD = ""
                                    newQExplanation = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = StellarBlue, contentColor = DeepNavy),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Save Question to Concept", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // --- EXISTING CURRICULUM TREE OVERVIEW ---
        item {
            Text("CURRENT CURRICULUM REPOSITORY", color = CleanWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }

        items(subjects) { sub ->
            val subChapters = chapters.filter { it.subjectId == sub.id || it.subjectName == sub.name }

            Card(
                colors = CardDefaults.cardColors(containerColor = SpaceDark),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, MatrixBorder, RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(sub.name, color = StellarBlue, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Badge(containerColor = Color(0xFF1E293B)) {
                                Text("${subChapters.size} Chapters", color = Color.LightGray, fontSize = 9.sp)
                            }
                        }
                        if (sub.isCustom) {
                            IconButton(onClick = { viewModel.deleteSubject(sub.id) }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    subChapters.forEach { ch ->
                        val chConcepts = concepts.filter { it.chapterId == ch.id }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .background(Color(0xFF0F172A), RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Ch ${ch.orderIndex}: ${ch.name}", color = CleanWhite, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("${chConcepts.size} Sub-concepts", color = Color.Gray, fontSize = 10.sp)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        IconButton(onClick = { viewModel.deleteChapter(ch.id) }, modifier = Modifier.size(20.dp)) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                }

                                if (chConcepts.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    chConcepts.forEach { c ->
                                        val qCount = conceptQuestions.count { it.conceptId == c.id }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 2.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("• ${c.code}: ${c.name} ($qCount Qs)", color = Color.LightGray, fontSize = 10.sp)
                                            IconButton(onClick = { viewModel.deleteConcept(c.id) }, modifier = Modifier.size(18.dp)) {
                                                Icon(Icons.Default.Close, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.7f), modifier = Modifier.size(12.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ActionPill(title: String, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .background(
                if (isSelected) StellarBlue else Color(0xFF1E293B),
                RoundedCornerShape(8.dp)
            )
            .border(1.dp, if (isSelected) StellarBlue else MatrixBorder, RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = title,
            color = if (isSelected) DeepNavy else CleanWhite,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp
        )
    }
}

// --- TAB 2: STUDENT ANALYTICS & AI QUESTION BREAKDOWN ---
@Composable
fun AdminAnalyticsAndAiTab(
    viewModel: AcademyViewModel,
    students: List<User>,
    subjects: List<SubjectEntity>,
    chapters: List<ChapterEntity>,
    concepts: List<ConceptEntity>,
    progressList: List<StudentConceptProgress>,
    reTeachRecs: List<ReTeachRecommendation>,
    aiBreakdown: com.example.data.ai.AiQuestionBreakdown?,
    isAiAnalyzing: Boolean
) {
    var selectedStudentUid by remember { mutableStateOf(students.firstOrNull()?.uid ?: "") }
    var aiInputQuestionText by remember { mutableStateOf("A solid sphere rolls down an incline with friction torque.") }
    var aiInputLatex by remember { mutableStateOf("I = \\frac{2}{5}MR^2") }
    var aiSelectedSubject by remember { mutableStateOf("PHYSICS") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // --- 1. AI AGGREGATED BATCH RE-TEACH RECOMMENDATIONS ---
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SpaceDark),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, MatrixBorder, RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("AI BATCH RE-TEACH ACTION HEATMAP", color = StellarBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("Real-time diagnostic prioritizing chapters & concepts requiring classroom re-teaching", color = Color.Gray, fontSize = 10.sp)
                        }

                        IconButton(onClick = { viewModel.refreshBatchReTeachAnalysis() }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = StellarBlue)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (reTeachRecs.isEmpty()) {
                        Text("No concepts currently require emergency re-teaching.", color = Color.LightGray, fontSize = 12.sp)
                    } else {
                        reTeachRecs.forEach { rec ->
                            val pColor = when (rec.priorityLevel) {
                                ReTeachRecommendation.PriorityLevel.CRITICAL -> Color(0xFFF43F5E)
                                ReTeachRecommendation.PriorityLevel.MEDIUM -> Color(0xFFF59E0B)
                                ReTeachRecommendation.PriorityLevel.LOW -> Color(0xFF10B981)
                            }

                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .border(1.dp, pColor.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${rec.subjectName} • ${rec.conceptCode}: ${rec.conceptName}",
                                            color = CleanWhite,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .background(pColor.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "${rec.priorityLevel.name} (${rec.classAccuracyPercent}% Accuracy)",
                                                color = pColor,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 9.sp
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Identified Misconception: ${rec.keyMisconceptionSummary}", color = Color.LightGray, fontSize = 10.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.School, contentDescription = null, tint = StellarBlue, modifier = Modifier.size(13.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(rec.recommendedClassroomAction, color = StellarBlue, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- 2. AI QUESTION CONCEPT BREAKDOWN ENGINE ---
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SpaceDark),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, MatrixBorder, RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("AI QUESTION CONCEPT BREAKDOWN TOOL", color = StellarBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("Enter any test question to automatically extract its underlying sub-concepts, core formulas, and speed fixes", color = Color.Gray, fontSize = 10.sp)

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = aiInputQuestionText,
                        onValueChange = { aiInputQuestionText = it },
                        label = { Text("Question Problem Statement") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = aiInputLatex,
                        onValueChange = { aiInputLatex = it },
                        label = { Text("LaTeX Formulas / Equations") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = { viewModel.analyzeQuestionWithAi(aiInputQuestionText, aiInputLatex, aiSelectedSubject) },
                        enabled = !isAiAnalyzing,
                        colors = ButtonDefaults.buttonColors(containerColor = StellarBlue, contentColor = DeepNavy),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isAiAnalyzing) "AI Analyzing..." else "Decompose Question with AI", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }

                    if (aiBreakdown != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF0F172A), RoundedCornerShape(8.dp))
                                .border(1.dp, StellarBlue.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                .padding(12.dp)
                        ) {
                            Column {
                                Text("AI CONCEPTUAL DIAGNOSTIC RESULT:", color = StellarBlue, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Primary Concept: ${aiBreakdown.primaryConcept}", color = CleanWhite, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text("Tested Sub-Concepts: ${aiBreakdown.subConcepts.joinToString(", ")}", color = Color.LightGray, fontSize = 11.sp)
                                Text("Difficulty Rating: ${aiBreakdown.difficultyRating} (Est. Time: ${aiBreakdown.estimatedSolveTimeSec}s)", color = Color(0xFFF59E0B), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Potential Student Traps: ${aiBreakdown.potentialPitfalls.joinToString("; ")}", color = Color(0xFFF43F5E), fontSize = 10.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Speed/Remedial Recommendation: ${aiBreakdown.recommendedRemedialFocus}", color = Color(0xFF10B981), fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }

        // --- 3. INDIVIDUAL STUDENT STATUS DEEP-DIVE ---
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SpaceDark),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, MatrixBorder, RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("INDIVIDUAL STUDENT CONDITION BREAKDOWN", color = StellarBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("Inspect any student across all subjects, chapters, concepts, and solve speed", color = Color.Gray, fontSize = 10.sp)

                    Spacer(modifier = Modifier.height(10.dp))

                    Text("Select Student Profile:", color = Color.LightGray, fontSize = 11.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        students.forEach { st ->
                            FilterChip(
                                selected = selectedStudentUid == st.uid,
                                onClick = { selectedStudentUid = st.uid },
                                label = { Text("${st.name} (${st.enrollmentTier})", fontSize = 11.sp) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val chosenStudentProgress = progressList.filter { it.studentUid == selectedStudentUid }
                    if (chosenStudentProgress.isEmpty()) {
                        Text("No progress registered for this student yet.", color = Color.Gray, fontSize = 12.sp)
                    } else {
                        chosenStudentProgress.forEach { prog ->
                            val concept = concepts.find { it.id == prog.conceptId }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                                    .background(Color(0xFF0F172A), RoundedCornerShape(6.dp))
                                    .padding(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${concept?.code ?: "CONCEPT"}: ${concept?.name ?: "Concept Details"}",
                                            color = CleanWhite,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.sp
                                        )
                                        Text(
                                            text = "Lecture: ${if (prog.lectureWatched) "Watched ✓" else "Not Watched ✗"} | Qs: ${prog.questionsCorrect}/${prog.questionsAttempted} Correct | PYQs: ${prog.pyqsCompleted}",
                                            color = Color.LightGray,
                                            fontSize = 10.sp
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .background(
                                                if (prog.speedDiagnosis.contains("Optimal")) Color(0xFF10B981).copy(alpha = 0.15f)
                                                else Color(0xFFF59E0B).copy(alpha = 0.15f),
                                                RoundedCornerShape(4.dp)
                                            )
                                            .padding(horizontal = 6.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = prog.speedDiagnosis,
                                            color = if (prog.speedDiagnosis.contains("Optimal")) Color(0xFF10B981) else Color(0xFFF59E0B),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- TAB 3: REGISTERED STUDENTS ROSTER ---
@Composable
fun AdminStudentsRosterTab(
    students: List<User>,
    testAttempts: List<TestAttempt>,
    progressList: List<StudentConceptProgress>
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Registered Student Profiles & Auth Recovery Keys", color = CleanWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }

        items(students) { student ->
            val sAttempts = testAttempts.filter { it.studentUid == student.uid }
            val sProgress = progressList.filter { it.studentUid == student.uid }

            Card(
                colors = CardDefaults.cardColors(containerColor = SpaceDark),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, MatrixBorder, RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(student.name, color = CleanWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(student.email, color = Color.Gray, fontSize = 11.sp)
                        }

                        Box(
                            modifier = Modifier
                                .background(StellarBlue.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(student.enrollmentTier, color = StellarBlue, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Recovery Surname: ${student.securitySurname}", color = Color(0xFFF59E0B), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text("•", color = Color.Gray, fontSize = 10.sp)
                        Text("Exams Taken: ${sAttempts.size}", color = Color.LightGray, fontSize = 10.sp)
                        Text("•", color = Color.Gray, fontSize = 10.sp)
                        Text("Concepts Active: ${sProgress.size}", color = Color.LightGray, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

// --- TAB 4: JEE TEST BANK & CBT QUESTIONS ---
@Composable
fun AdminTestBankTab(
    viewModel: AcademyViewModel,
    questions: List<Question>
) {
    var subject by remember { mutableStateOf("PHYSICS") }
    var topic by remember { mutableStateOf("") }
    var latexText by remember { mutableStateOf("") }
    var isNumerical by remember { mutableStateOf(false) }
    var optionA by remember { mutableStateOf("") }
    var optionB by remember { mutableStateOf("") }
    var optionC by remember { mutableStateOf("") }
    var optionD by remember { mutableStateOf("") }
    var correctOption by remember { mutableStateOf("A") }
    var answerNumerical by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SpaceDark),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Add CBT Mock Exam Question", color = CleanWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("PHYSICS", "CHEMISTRY", "MATHEMATICS").forEach { s ->
                            FilterChip(
                                selected = subject == s,
                                onClick = { subject = s },
                                label = { Text(s, fontSize = 10.sp) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = topic,
                        onValueChange = { topic = it },
                        label = { Text("Topic (e.g. Modern Physics)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = latexText,
                        onValueChange = { latexText = it },
                        label = { Text("LaTeX Problem Formulation") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = optionA, onValueChange = { optionA = it }, label = { Text("Option A") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = optionB, onValueChange = { optionB = it }, label = { Text("Option B") }, modifier = Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = optionC, onValueChange = { optionC = it }, label = { Text("Option C") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = optionD, onValueChange = { optionD = it }, label = { Text("Option D") }, modifier = Modifier.weight(1f))
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            viewModel.addNewQuestion(
                                subject = subject,
                                topic = topic,
                                latexText = latexText,
                                isNumerical = isNumerical,
                                optionA = optionA,
                                optionB = optionB,
                                optionC = optionC,
                                optionD = optionD,
                                optionCorrect = correctOption,
                                answerNumerical = answerNumerical.toDoubleOrNull() ?: 0.0
                            )
                            topic = ""
                            latexText = ""
                            optionA = ""
                            optionB = ""
                            optionC = ""
                            optionD = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = StellarBlue, contentColor = DeepNavy),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Add to Exam Bank", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        items(questions) { q ->
            Card(
                colors = CardDefaults.cardColors(containerColor = SpaceDark),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${q.subject} • ${q.topic}", color = StellarBlue, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        IconButton(onClick = { viewModel.deleteQuestion(q.id) }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(16.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(q.latexText, color = CleanWhite, fontSize = 12.sp, maxLines = 3)
                }
            }
        }
    }
}
