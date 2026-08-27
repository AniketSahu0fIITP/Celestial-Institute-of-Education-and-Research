package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.model.ConceptEntity
import com.example.data.model.ConceptQuestionEntity
import com.example.ui.common.FormulaRenderer
import com.example.viewmodel.AcademyViewModel

@Composable
fun ConceptPracticeDialog(
    concept: ConceptEntity,
    viewModel: AcademyViewModel,
    onDismiss: () -> Unit
) {
    val allQuestions by viewModel.allConceptQuestions.collectAsState()
    val conceptQuestions = allQuestions.filter { it.conceptId == concept.id }

    val userAnswers = remember { mutableStateMapOf<Int, String>() }
    val revealedSolutions = remember { mutableStateMapOf<Int, Boolean>() }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.90f),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SpaceDark)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CONCEPT PRACTICE LAB",
                            color = StellarBlue,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${concept.code}: ${concept.name}",
                            color = CleanWhite,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = CleanWhite)
                    }
                }

                Divider(color = MatrixBorder, modifier = Modifier.padding(vertical = 8.dp))

                if (conceptQuestions.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.HelpOutline, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("No questions currently assigned to this concept.", color = CleanWhite, fontSize = 13.sp)
                            Text("Teachers can add questions in the Admin Panel.", color = Color.Gray, fontSize = 11.sp)
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        itemsIndexed(conceptQuestions) { index, q ->
                            val selected = userAnswers[q.id]
                            val isRevealed = revealedSolutions[q.id] == true

                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, MatrixBorder, RoundedCornerShape(12.dp))
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Question ${index + 1} (${q.pyqYear})",
                                            color = StellarBlue,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (q.isPyq) {
                                            Badge(containerColor = Color(0xFF0284C7).copy(alpha = 0.2f)) {
                                                Text("PYQ", color = StellarBlue, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = q.questionText,
                                        color = CleanWhite,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium
                                    )

                                    if (q.latexFormula.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        FormulaRenderer(
                                            text = q.latexFormula,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 40.dp, max = 80.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(Color(0xFF141B2D))
                                        )
                                    }

                                    // Image Diagram (JPG / PNG) if available
                                    if (q.imageUrl.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        AsyncImage(
                                            model = q.imageUrl,
                                            contentDescription = "Question Diagram",
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(max = 180.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Color.Black)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Options A, B, C, D
                                    val options = listOf("A" to q.optionA, "B" to q.optionB, "C" to q.optionC, "D" to q.optionD)
                                    options.filter { it.second.isNotBlank() }.forEach { (optKey, optVal) ->
                                        val isChosen = selected == optKey
                                        val isCorrectKey = optKey == q.correctOption

                                        val optBg = when {
                                            isRevealed && isCorrectKey -> Color(0xFF10B981).copy(alpha = 0.2f)
                                            isRevealed && isChosen && !isCorrectKey -> Color(0xFFF43F5E).copy(alpha = 0.2f)
                                            isChosen -> StellarBlue.copy(alpha = 0.2f)
                                            else -> Color(0xFF1E293B)
                                        }

                                        val optBorder = when {
                                            isRevealed && isCorrectKey -> Color(0xFF10B981)
                                            isRevealed && isChosen && !isCorrectKey -> Color(0xFFF43F5E)
                                            isChosen -> StellarBlue
                                            else -> Color.Transparent
                                        }

                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 3.dp)
                                                .background(optBg, RoundedCornerShape(8.dp))
                                                .border(1.dp, optBorder, RoundedCornerShape(8.dp))
                                                .clickable(enabled = !isRevealed) {
                                                    userAnswers[q.id] = optKey
                                                }
                                                .padding(10.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = "($optKey)",
                                                    color = if (isChosen) StellarBlue else Color.LightGray,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = optVal,
                                                    color = CleanWhite,
                                                    fontSize = 12.sp
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (!isRevealed) {
                                            Button(
                                                onClick = {
                                                    revealedSolutions[q.id] = true
                                                    val isCorrect = userAnswers[q.id] == q.correctOption
                                                    viewModel.recordConceptQuestionAttempt(
                                                        conceptId = concept.id,
                                                        isCorrect = isCorrect,
                                                        timeSpentSec = 65,
                                                        isPyq = q.isPyq
                                                    )
                                                },
                                                enabled = selected != null,
                                                colors = ButtonDefaults.buttonColors(containerColor = StellarBlue, contentColor = DeepNavy),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text("Submit Answer", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        } else {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                val isCorrect = userAnswers[q.id] == q.correctOption
                                                Icon(
                                                    imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Close,
                                                    contentDescription = null,
                                                    tint = if (isCorrect) Color(0xFF10B981) else Color(0xFFF43F5E),
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = if (isCorrect) "Correct! (+4)" else "Incorrect (-1). Correct is (${q.correctOption})",
                                                    color = if (isCorrect) Color(0xFF10B981) else Color(0xFFF43F5E),
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp
                                                )
                                            }
                                        }

                                        if (isRevealed && q.explanationText.isNotBlank()) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Lightbulb, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Solution Revealed", color = Color(0xFFF59E0B), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }

                                    if (isRevealed && q.explanationText.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(Color(0xFF1E293B), RoundedCornerShape(8.dp))
                                                .padding(10.dp)
                                        ) {
                                            Column {
                                                Text("EXPLANATION & STEP DERIVATION:", color = Color(0xFFF59E0B), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(q.explanationText, color = CleanWhite, fontSize = 11.sp)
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
