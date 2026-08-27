package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MockTest
import com.example.ui.components.ConceptPracticeDialog
import com.example.ui.components.SyllabusMatrixView
import com.example.viewmodel.AcademyViewModel
import com.example.viewmodel.Screen

val DeepNavy = Color(0xFF0B0F19)
val StellarBlue = Color(0xFF38BDF8)
val SpaceDark = Color(0xFF141B2D)
val CleanWhite = Color(0xFFF8FAFC)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentDashboardScreen(viewModel: AcademyViewModel) {
    val student = viewModel.currentUser.collectAsState().value
    val tests = viewModel.allMockTests.collectAsState().value
    val attempts = viewModel.studentAttempts.collectAsState().value
    val activePracticeConcept = viewModel.activePracticeConcept.collectAsState().value

    var activeTab by remember { mutableStateOf("SYLLABUS") }

    val physicsTotal = attempts.sumOf { it.scorePhysics }
    val chemistryTotal = attempts.sumOf { it.scoreChemistry }
    val mathsTotal = attempts.sumOf { it.scoreMaths }

    Scaffold(
        containerColor = DeepNavy,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("CELESTIAL INSTITUTE OF EDUCATION & RESEARCH", color = StellarBlue, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 0.5.sp)
                        Text(student?.name ?: "Student Portal", color = CleanWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp)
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
            // Student Batch Banner
            Card(
                colors = CardDefaults.cardColors(containerColor = SpaceDark),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("ENROLLED BATCH", color = StellarBlue, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(student?.enrollmentTier ?: "Super 30 Batch", color = CleanWhite, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        Text("Student ID: ${student?.uid ?: ""}", color = Color.Gray, fontSize = 11.sp)
                    }

                    Box(
                        modifier = Modifier
                            .background(StellarBlue.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("JEE 2025-26", color = StellarBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Navigation Tab Bar (Syllabus vs CBT Tests)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SpaceDark, RoundedCornerShape(12.dp))
                    .padding(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (activeTab == "SYLLABUS") StellarBlue else Color.Transparent,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { activeTab = "SYLLABUS" }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = null,
                            tint = if (activeTab == "SYLLABUS") DeepNavy else Color.LightGray,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "SYLLABUS MATRIX",
                            color = if (activeTab == "SYLLABUS") DeepNavy else Color.LightGray,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (activeTab == "TESTS") StellarBlue else Color.Transparent,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { activeTab = "TESTS" }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = null,
                            tint = if (activeTab == "TESTS") DeepNavy else Color.LightGray,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "CBT EXAMS (${tests.size})",
                            color = if (activeTab == "TESTS") DeepNavy else Color.LightGray,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Tab Content
            if (activeTab == "SYLLABUS") {
                SyllabusMatrixView(
                    viewModel = viewModel,
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Text("Subject-wise Performance Accumulations", color = CleanWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SubjectStatCard(
                                subject = "PHYSICS",
                                cumulativeScore = physicsTotal,
                                accentColor = Color(0xFFF43F5E),
                                modifier = Modifier.weight(1f)
                            )
                            SubjectStatCard(
                                subject = "CHEMISTRY",
                                cumulativeScore = chemistryTotal,
                                accentColor = Color(0xFF10B981),
                                modifier = Modifier.weight(1f)
                            )
                            SubjectStatCard(
                                subject = "MATHEMATICS",
                                cumulativeScore = mathsTotal,
                                accentColor = StellarBlue,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    item {
                        Text("CBT Practice Live Simulation Exams", color = CleanWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    if (tests.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("No mock diagnostic tests configured.", color = Color.Gray)
                            }
                        }
                    } else {
                        items(tests) { test ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = SpaceDark),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.startCbtTest(test) }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(test.testTitle, color = CleanWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(imageVector = Icons.Default.Timer, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(13.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("${test.durationMinutes} Min", color = Color.LightGray, fontSize = 11.sp)
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(imageVector = Icons.Default.HelpOutline, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(13.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("${test.totalQuestions} Qs", color = Color.LightGray, fontSize = 11.sp)
                                            }
                                        }
                                    }
                                    Icon(imageVector = Icons.Default.ChevronRight, contentDescription = "Start test", tint = StellarBlue)
                                }
                            }
                        }
                    }

                    item {
                        Text("Historical Exam Scorecards", color = CleanWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    if (attempts.isEmpty()) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = SpaceDark),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("No past JEE Mock exams submitted yet.", color = Color.Gray, fontSize = 12.sp)
                                }
                            }
                        }
                    } else {
                        items(attempts) { att ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.navigateTo(Screen.Scorecard(att.id)) }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(att.testTitle, color = CleanWhite, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            "Score: ${att.totalScore}/${att.maxScore} (P: ${att.scorePhysics} C: ${att.scoreChemistry} M: ${att.scoreMaths})",
                                            color = Color.LightGray,
                                            fontSize = 11.sp
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .background(StellarBlue, RoundedCornerShape(6.dp))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text("REVIEW", color = DeepNavy, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Active Concept Practice Dialog
    activePracticeConcept?.let { concept ->
        ConceptPracticeDialog(
            concept = concept,
            viewModel = viewModel,
            onDismiss = { viewModel.closePracticeConcept() }
        )
    }
}

@Composable
fun SubjectStatCard(subject: String, cumulativeScore: Int, accentColor: Color, modifier: Modifier = Modifier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SpaceDark),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.border(1.dp, Color(0x10FFFFFF), RoundedCornerShape(12.dp))
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .background(accentColor.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(subject, color = accentColor, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (cumulativeScore >= 0) "+$cumulativeScore" else "$cumulativeScore",
                color = if (cumulativeScore > 0) Color.Green else if (cumulativeScore == 0) Color.LightGray else Color.Red,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text("Cum. Marks", color = Color.Gray, fontSize = 10.sp)
        }
    }
}
