package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val uid: String, // Can be email or phone
    val name: String,
    val email: String,
    val phone: String,
    val role: String, // "STUDENT" or "ADMIN"
    val enrollmentTier: String, // "Elite Batch (Mains+Adv)", "Super 30 Batch", "Achiever Batch", "N/A"
    val securitySurname: String = "Malhotra", // Predecided surname for recovery login / forgot password verification
    val registeredAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String, // e.g. "PHYSICS", "CHEMISTRY", "MATHEMATICS", "BIOLOGY", "COMPUTER SCIENCE"
    val code: String, // "PHY", "CHEM", "MATH", etc.
    val colorHex: String = "#38BDF8",
    val isCustom: Boolean = false
)

@Entity(tableName = "chapters")
data class ChapterEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subjectId: Int,
    val subjectName: String,
    val name: String, // e.g. "Rotational Mechanics", "Chemical Bonding", "Definite Integration"
    val orderIndex: Int = 1,
    val totalWeightage: String = "Medium"
)

@Entity(tableName = "concepts")
data class ConceptEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val chapterId: Int,
    val subjectName: String,
    val chapterName: String,
    val code: String, // e.g. "PHY-ROT-01"
    val name: String, // e.g. "Moment of Inertia & Parallel Axis Theorem"
    val lectureUrl: String = "https://www.youtube.com", // 1-tap accessible link to watch lecture
    val pyqTargetCount: Int = 10,
    val optimalSpeedSec: Int = 90, // target seconds per question
    val difficulty: String = "MEDIUM" // "EASY", "MEDIUM", "HARD"
)

@Entity(tableName = "concept_questions")
data class ConceptQuestionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val conceptId: Int,
    val chapterId: Int,
    val subjectName: String,
    val questionText: String,
    val latexFormula: String = "",
    val imageUrl: String = "", // JPG / PNG link or local diagram path
    val isNumerical: Boolean = false,
    val optionA: String = "",
    val optionB: String = "",
    val optionC: String = "",
    val optionD: String = "",
    val correctOption: String = "A", // "A", "B", "C", "D"
    val correctNumerical: Double = 0.0,
    val explanationText: String = "",
    val pyqYear: String = "2024",
    val isPyq: Boolean = true
)

@Entity(tableName = "student_concept_progress")
data class StudentConceptProgress(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentUid: String,
    val conceptId: Int,
    val lectureWatched: Boolean = false,
    val questionsAttempted: Int = 0,
    val questionsCorrect: Int = 0,
    val pyqsCompleted: Int = 0,
    val averageSpeedSec: Int = 0,
    val speedDiagnosis: String = "Pending", // "Optimal", "Needs Speed Fix", "Take Remedial"
    val testScoresSummary: String = "N/A", // e.g. "Test-1: 80%, Test-2: 85%"
    val lastScorePercent: Int = 0,
    val recommendedFixLectureUrl: String = "",
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(tableName = "questions")
data class Question(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subject: String, // "PHYSICS", "CHEMISTRY", "MATHEMATICS"
    val topic: String,
    val latexText: String, // LaTeX string containing maths or chemical equations
    val isNumerical: Boolean = false,
    val optionA: String = "",
    val optionB: String = "",
    val optionC: String = "",
    val optionD: String = "",
    val optionCorrect: String = "", // "A", "B", "C", "D"
    val answerNumerical: Double = 0.0,
    val diagramUrl: String = "" // can be shapes like: "Circle", "Lens", "Circuit" or image URL
)

@Entity(tableName = "mock_tests")
data class MockTest(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val testTitle: String,
    val durationMinutes: Int = 180,
    val totalQuestions: Int = 0
)

@Entity(tableName = "test_attempts")
data class TestAttempt(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentUid: String,
    val studentName: String,
    val testTitle: String,
    val scorePhysics: Int,
    val scoreChemistry: Int,
    val scoreMaths: Int,
    val totalScore: Int,
    val maxScore: Int,
    val responsesJson: String, // Map of questionId -> answers
    val durationSecondsUsed: Int,
    val attemptedAt: Long = System.currentTimeMillis()
)
