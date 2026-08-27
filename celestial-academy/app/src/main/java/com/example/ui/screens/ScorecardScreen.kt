package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.AcademyViewModel
import com.example.viewmodel.Screen
import com.example.ui.components.LatexWebView
import org.json.JSONObject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScorecardScreen(viewModel: AcademyViewModel, attemptId: Int) {
    val attemptsList = viewModel.allAttempts.collectAsState().value
    val questions = viewModel.allQuestions.collectAsState().value

    val attempt = remember(attemptsList, attemptId) {
        attemptsList.find { it.id == attemptId }
    }

    if (attempt == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DeepNavy),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Scorecard record not found.", color = Color.Gray)
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { viewModel.navigateTo(Screen.StudentDashboard) },
                    colors = ButtonDefaults.buttonColors(containerColor = StellarBlue)
                ) {
                    Text("BACK TO DASHBOARD", color = DeepNavy)
                }
            }
        }
        return
    }

    val attemptResponsesMap = remember(attempt.responsesJson) {
        try {
            val obj = JSONObject(attempt.responsesJson)
            val map = mutableMapOf<String, String>()
            obj.keys().forEach { key ->
                map[key] = obj.getString(key)
            }
            map
        } catch (e: Exception) {
            emptyMap<String, String>()
        }
    }

    Scaffold(
        containerColor = DeepNavy,
        topBar = {
            TopAppBar(
                title = { Text("MOCK EXAM SCORECARD", color = CleanWhite, fontSize = 16.sp, fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(Screen.StudentDashboard) }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = CleanWhite)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SpaceDark)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(DeepNavy)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SpaceDark),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(attempt.testTitle, color = StellarBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "${attempt.totalScore} / ${attempt.maxScore}",
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Black,
                            color = if (attempt.totalScore >= (attempt.maxScore / 2)) Color.Green else Color.Red
                        )
                        Text("TOTAL MARKS OBTAINED", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Medium)

                        Spacer(modifier = Modifier.height(20.dp))
                        HorizontalDivider(color = Color(0x10FFFFFF))
                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            ScoreItem("PHYSICS", attempt.scorePhysics, Color(0xFFF43F5E))
                            ScoreItem("CHEMISTRY", attempt.scoreChemistry, Color(0xFF10B981))
                            ScoreItem("MATHS", attempt.scoreMaths, StellarBlue)
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Estimated Time Spent: ${attempt.durationSecondsUsed / 60}m ${attempt.durationSecondsUsed % 60}s",
                            color = Color.LightGray,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            item {
                Text("Comprehensive Question Review Key", color = CleanWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }

            if (questions.isEmpty()) {
                item {
                    Text("No question data available for live review key.", color = Color.Gray)
                }
            } else {
                items(questions) { q ->
                    val userAns = attemptResponsesMap[q.id.toString()]
                    val isCorrect = if (q.isNumerical) {
                        val inputVal = userAns?.toDoubleOrNull()
                        inputVal != null && Math.abs(inputVal - q.answerNumerical) < 0.01
                    } else {
                        userAns.equals(q.optionCorrect, ignoreCase = true)
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = SpaceDark),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, if (isCorrect) Color.Green.copy(alpha = 0.3f) else Color.Red.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${q.subject} • ${q.topic}",
                                    color = StellarBlue,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (userAns.isNullOrBlank()) {
                                        Icon(imageVector = Icons.Default.Cancel, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("UNANSWERED", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    } else {
                                        val icon = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel
                                        val c = if (isCorrect) Color.Green else Color.Red
                                        Icon(imageVector = icon, contentDescription = null, tint = c, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (isCorrect) "CORRECT (+4)" else "INCORRECT (-1)", color = c, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            LatexWebView(latex = q.latexText, modifier = Modifier.fillMaxWidth())

                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = Color(0x0aFFFFFF))
                            Spacer(modifier = Modifier.height(6.dp))

                            Column {
                                if (q.isNumerical) {
                                    Text("Your Answer: ${userAns ?: "N/A"}", color = Color.LightGray, fontSize = 11.sp)
                                    Text("Correct Value: ${q.answerNumerical}", color = Color.Green, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                } else {
                                    val originalAnswerText = when (q.optionCorrect.uppercase()) {
                                        "A" -> q.optionA
                                        "B" -> q.optionB
                                        "C" -> q.optionC
                                        else -> q.optionD
                                    }

                                    Text("Your Response Choice: ${userAns ?: "None"}", color = Color.LightGray, fontSize = 11.sp)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("Correct Option: ", color = Color.LightGray, fontSize = 11.sp)
                                        Text(q.optionCorrect.uppercase(), color = Color.Green, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        LatexWebView(latex = originalAnswerText, minHeightDp = 20)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun ScoreItem(subject: String, score: Int, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(subject, color = color, fontWeight = FontWeight.ExtraBold, fontSize = 10.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if (score >= 0) "+$score" else "$score",
            color = if (score > 0) Color.Green else if (score == 0) Color.LightGray else Color.Red,
            fontSize = 18.sp,
            fontWeight = FontWeight.Black
        )
    }
}
