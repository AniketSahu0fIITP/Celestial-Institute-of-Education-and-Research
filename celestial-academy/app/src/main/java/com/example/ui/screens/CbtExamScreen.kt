package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Question
import com.example.ui.components.LatexWebView
import com.example.viewmodel.AcademyViewModel
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CbtExamScreen(viewModel: AcademyViewModel) {
    val activeTest = viewModel.activeTest.collectAsState().value
    val questions = viewModel.activeQuestions.collectAsState().value
    val currentIndex = viewModel.currentQuestionIndex.collectAsState().value
    val remainingSeconds = viewModel.timerSecondsLeft.collectAsState().value

    val responses = viewModel.localResponses
    val statuses = viewModel.questionStatuses

    var showSyncDialog by remember { mutableStateOf(false) }
    var syncDialogText by remember { mutableStateOf("") }

    val formattedTime = remember(remainingSeconds) {
        val hrs = remainingSeconds / 3600
        val mins = (remainingSeconds % 3600) / 60
        val secs = remainingSeconds % 60
        String.format("%02d:%02d:%02d", hrs, mins, secs)
    }

    LaunchedEffect(key1 = true) {
        viewModel.syncMessage.collectLatest { msg ->
            syncDialogText = msg
            showSyncDialog = true
        }
    }

    if (activeTest == null || questions.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DeepNavy),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = StellarBlue)
        }
        return
    }

    val currentQuestion = questions[currentIndex]
    val userAns = responses[currentQuestion.id.toString()] ?: ""

    if (showSyncDialog) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Celestial Sync Progress", color = StellarBlue, fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = { Text(syncDialogText, color = CleanWhite) },
            confirmButton = {
                if (syncDialogText.contains("successfully") || syncDialogText.contains("Complete")) {
                    TextButton(onClick = { showSyncDialog = false }) {
                        Text("PROCEED", color = StellarBlue, fontWeight = FontWeight.Bold)
                    }
                }
            },
            containerColor = SpaceDark
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepNavy)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SpaceDark)
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(activeTest.testTitle.uppercase(), color = StellarBlue, fontWeight = FontWeight.Black, fontSize = 11.sp, letterSpacing = 1.sp)
                Text("Subject: ${currentQuestion.subject}", color = CleanWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }

            Box(
                modifier = Modifier
                    .background(Color(0xFFEF4444).copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                    .border(1.dp, Color(0xFFEF4444), RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Timer, contentDescription = "Timer icon", tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(formattedTime, color = Color(0xFFEF4444), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF1E293B))
                .padding(horizontal = 8.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("PHYSICS", "CHEMISTRY", "MATHEMATICS").forEach { sub ->
                val isCurrent = currentQuestion.subject.uppercase() == sub
                Box(
                    modifier = Modifier
                        .clickable {
                            val targetIndex = questions.indexOfFirst { it.subject.uppercase() == sub }
                            if (targetIndex != -1) {
                                viewModel.selectQuestion(targetIndex)
                            }
                        }
                        .padding(vertical = 10.dp, horizontal = 12.dp)
                ) {
                    Text(
                        text = sub,
                        color = if (isCurrent) StellarBlue else Color.Gray,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }
        }

        Row(modifier = Modifier.weight(1f)) {
            Column(
                modifier = Modifier
                    .weight(1.7f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Section: Single Option Correct (+4 / -1)",
                        color = Color.LightGray,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp
                    )
                    Text(
                        "Topic: ${currentQuestion.topic}",
                        color = StellarBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    colors = CardDefaults.cardColors(containerColor = SpaceDark),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Question #${currentIndex + 1}", color = Color.Gray, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(8.dp))

                        LatexWebView(
                            latex = currentQuestion.latexText,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SpaceDark),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        if (!currentQuestion.isNumerical) {
                            Text("Select Correct Option choice:", color = Color.LightGray, fontSize = 11.sp)
                            Spacer(modifier = Modifier.height(8.dp))

                            val options = listOf(
                                "A" to currentQuestion.optionA,
                                "B" to currentQuestion.optionB,
                                "C" to currentQuestion.optionC,
                                "D" to currentQuestion.optionD
                            )

                            options.forEach { (code, mathText) ->
                                val selected = userAns.uppercase() == code
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .clickable { viewModel.saveAnswer(currentQuestion.id.toString(), code) },
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (selected) StellarBlue.copy(alpha = 0.15f) else Color(0x05FFFFFF)
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    border = if (selected) androidx.compose.foundation.BorderStroke(1.dp, StellarBlue) else null
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .background(
                                                    if (selected) StellarBlue else Color.DarkGray,
                                                    CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(code, color = if (selected) DeepNavy else CleanWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))

                                        LatexWebView(latex = mathText, modifier = Modifier.fillMaxWidth(), minHeightDp = 30)
                                    }
                                }
                            }
                        } else {
                            Text("Enter calculated numerical value (e.g. 19.0, -2.5):", color = Color.LightGray, fontSize = 11.sp)
                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedTextField(
                                value = userAns,
                                onValueChange = { viewModel.saveAnswer(currentQuestion.id.toString(), it) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = StellarBlue,
                                    focusedTextColor = CleanWhite,
                                    unfocusedTextColor = CleanWhite
                                ),
                                placeholder = { Text("type numerical result...", color = Color.DarkGray) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            TextButton(onClick = { viewModel.clearAnswer(currentQuestion.id.toString()) }) {
                                Text("CLEAR CHOICE", color = Color.Red, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { viewModel.markForReview(currentQuestion.id.toString()) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFA855F7), contentColor = CleanWhite),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text("MARK FOR REVIEW", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(
                        onClick = { if (currentIndex > 0) viewModel.selectQuestion(currentIndex - 1) },
                        enabled = currentIndex > 0,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray, contentColor = CleanWhite),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("PREVIOUS")
                    }

                    if (currentIndex < questions.size - 1) {
                        Button(
                            onClick = { viewModel.selectQuestion(currentIndex + 1) },
                            colors = ButtonDefaults.buttonColors(containerColor = StellarBlue, contentColor = DeepNavy),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("SAVE & NEXT", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = { viewModel.submitTest() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981), contentColor = CleanWhite),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("FINAL SUBMIT TEST", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }

            Card(
                modifier = Modifier
                    .weight(1.5f)
                    .fillMaxHeight(),
                colors = CardDefaults.cardColors(containerColor = SpaceDark),
                shape = RoundedCornerShape(0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("EXAM MATRIX INDEX", color = StellarBlue, fontWeight = FontWeight.ExtraBold, fontSize = 10.sp)
                    Spacer(modifier = Modifier.height(14.dp))

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        itemsIndexed(questions) { i, q ->
                            val s = statuses[q.id.toString()] ?: "UNVISITED"
                            val isSel = currentIndex == i

                            val btnBg = when (s) {
                                "ANSWERED" -> Color(0xFF10B981)
                                "MARKED" -> Color(0xFFA855F7)
                                "VISITED" -> Color(0xFFEF4444)
                                else -> Color(0xFF334155)
                            }

                            Box(
                                modifier = Modifier
                                    .aspectRatio(1f)
                                    .border(
                                        width = if (isSel) 2.dp else 1.dp,
                                        color = if (isSel) StellarBlue else Color.Transparent,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .background(btnBg, RoundedCornerShape(8.dp))
                                    .clickable { viewModel.selectQuestion(i) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "${i + 1}",
                                    color = CleanWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Card(
                        colors = CardDefaults.cardColors(containerColor = DeepNavy),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            IndicatorLabel(color = Color(0xFF10B981), label = "Answered")
                            IndicatorLabel(color = Color(0xFFEF4444), label = "Visited")
                            IndicatorLabel(color = Color(0xFFA855F7), label = "Marked")
                            IndicatorLabel(color = Color(0xFF334155), label = "Unvisited")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun IndicatorLabel(color: Color, label: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(color, RoundedCornerShape(2.dp))
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = label, color = Color.LightGray, fontSize = 11.sp)
    }
}
