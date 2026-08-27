package com.example.viewmodel

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiAcademicAnalyzer
import com.example.data.ai.AiQuestionBreakdown
import com.example.data.ai.ReTeachRecommendation
import com.example.data.database.AppDatabase
import com.example.data.model.*
import com.example.data.repository.AcademyRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONObject

sealed class Screen {
    object Auth : Screen()
    object AdminDashboard : Screen()
    object StudentDashboard : Screen()
    data class CbtExam(val testId: Int) : Screen()
    data class Scorecard(val attemptId: Int) : Screen()
}

class AcademyViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = AcademyRepository(
        userDao = database.userDao(),
        subjectDao = database.subjectDao(),
        chapterDao = database.chapterDao(),
        conceptDao = database.conceptDao(),
        conceptQuestionDao = database.conceptQuestionDao(),
        studentConceptProgressDao = database.studentConceptProgressDao(),
        questionDao = database.questionDao(),
        mockTestDao = database.mockTestDao(),
        testAttemptDao = database.testAttemptDao()
    )

    // Navigation State
    private val _currentScreen = MutableStateFlow<Screen>(Screen.Auth)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    // Auth States
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    // Database Observations
    val allStudents: StateFlow<List<User>> = repository.allStudents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSubjects: StateFlow<List<SubjectEntity>> = repository.allSubjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allChapters: StateFlow<List<ChapterEntity>> = repository.allChapters
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allConcepts: StateFlow<List<ConceptEntity>> = repository.allConcepts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allConceptQuestions: StateFlow<List<ConceptQuestionEntity>> = repository.allConceptQuestions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allProgress: StateFlow<List<StudentConceptProgress>> = repository.allProgress
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allQuestions: StateFlow<List<Question>> = repository.allQuestions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMockTests: StateFlow<List<MockTest>> = repository.allMockTests
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAttempts: StateFlow<List<TestAttempt>> = repository.allAttempts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Student specific data
    val studentAttempts: StateFlow<List<TestAttempt>> = _currentUser
        .flatMapLatest { user ->
            if (user != null) repository.getAttemptsByStudent(user.uid) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val studentProgress: StateFlow<List<StudentConceptProgress>> = _currentUser
        .flatMapLatest { user ->
            if (user != null) repository.getProgressByStudent(user.uid) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // AI States
    private val _reTeachRecommendations = MutableStateFlow<List<ReTeachRecommendation>>(emptyList())
    val reTeachRecommendations: StateFlow<List<ReTeachRecommendation>> = _reTeachRecommendations.asStateFlow()

    private val _aiQuestionBreakdown = MutableStateFlow<AiQuestionBreakdown?>(null)
    val aiQuestionBreakdown: StateFlow<AiQuestionBreakdown?> = _aiQuestionBreakdown.asStateFlow()

    private val _isAiAnalyzing = MutableStateFlow(false)
    val isAiAnalyzing: StateFlow<Boolean> = _isAiAnalyzing.asStateFlow()

    // Practice Concept Mode
    private val _activePracticeConcept = MutableStateFlow<ConceptEntity?>(null)
    val activePracticeConcept: StateFlow<ConceptEntity?> = _activePracticeConcept.asStateFlow()

    // CBT Active States
    private val _activeTest = MutableStateFlow<MockTest?>(null)
    val activeTest: StateFlow<MockTest?> = _activeTest.asStateFlow()

    private val _activeQuestions = MutableStateFlow<List<Question>>(emptyList())
    val activeQuestions: StateFlow<List<Question>> = _activeQuestions.asStateFlow()

    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex: StateFlow<Int> = _currentQuestionIndex.asStateFlow()

    // Local in-memory answer buffer (no database write until final submission)
    val localResponses = mutableStateMapOf<String, String>()
    val questionStatuses = mutableStateMapOf<String, String>()

    // Timed test status
    private val _timerSecondsLeft = MutableStateFlow(0)
    val timerSecondsLeft: StateFlow<Int> = _timerSecondsLeft.asStateFlow()
    private var timerJob: Job? = null

    // Logging/Sync indicators
    private val _syncMessage = MutableSharedFlow<String>()
    val syncMessage: SharedFlow<String> = _syncMessage.asSharedFlow()

    private val _toastEvent = MutableSharedFlow<String>()
    val toastEvent: SharedFlow<String> = _toastEvent.asSharedFlow()

    init {
        bootstrapDemoData()
    }

    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
    }

    private fun bootstrapDemoData() {
        viewModelScope.launch {
            val existingAdmin = repository.getUserByUid("admin@celestial.com")
            if (existingAdmin == null) {
                // Seed Admin and Student
                repository.insertUser(
                    User(
                        uid = "admin@celestial.com",
                        name = "Director Malhotra",
                        email = "admin@celestial.com",
                        phone = "+919876543210",
                        role = "ADMIN",
                        enrollmentTier = "N/A",
                        securitySurname = "Malhotra"
                    )
                )
                repository.insertUser(
                    User(
                        uid = "student@celestial.com",
                        name = "Aditya Vardhan",
                        email = "student@celestial.com",
                        phone = "+919988776655",
                        role = "STUDENT",
                        enrollmentTier = "Super 30 Batch",
                        securitySurname = "Vardhan"
                    )
                )
                repository.insertUser(
                    User(
                        uid = "student2@celestial.com",
                        name = "Priya Sharma",
                        email = "student2@celestial.com",
                        phone = "+919811223344",
                        role = "STUDENT",
                        enrollmentTier = "Elite Batch (Mains+Adv)",
                        securitySurname = "Sharma"
                    )
                )

                // Seed Core Subjects
                val phyId = repository.insertSubject(SubjectEntity(name = "PHYSICS", code = "PHY", colorHex = "#F43F5E")).toInt()
                val chemId = repository.insertSubject(SubjectEntity(name = "CHEMISTRY", code = "CHEM", colorHex = "#10B981")).toInt()
                val mathId = repository.insertSubject(SubjectEntity(name = "MATHEMATICS", code = "MATH", colorHex = "#38BDF8")).toInt()

                // Seed Chapters
                val chRot = repository.insertChapter(ChapterEntity(subjectId = phyId, subjectName = "PHYSICS", name = "Rotational Mechanics", orderIndex = 1, totalWeightage = "High")).toInt()
                val chGrav = repository.insertChapter(ChapterEntity(subjectId = phyId, subjectName = "PHYSICS", name = "Gravitation & Satellite Motion", orderIndex = 2, totalWeightage = "Medium")).toInt()

                val chBond = repository.insertChapter(ChapterEntity(subjectId = chemId, subjectName = "CHEMISTRY", name = "Chemical Bonding & VSEPR", orderIndex = 1, totalWeightage = "High")).toInt()
                val chThermo = repository.insertChapter(ChapterEntity(subjectId = chemId, subjectName = "CHEMISTRY", name = "Chemical Thermodynamics", orderIndex = 2, totalWeightage = "High")).toInt()

                val chInteg = repository.insertChapter(ChapterEntity(subjectId = mathId, subjectName = "MATHEMATICS", name = "Definite Integrals & Properties", orderIndex = 1, totalWeightage = "High")).toInt()
                val chMatrices = repository.insertChapter(ChapterEntity(subjectId = mathId, subjectName = "MATHEMATICS", name = "Matrices & Determinants", orderIndex = 2, totalWeightage = "Medium")).toInt()

                // Seed Sub-Concepts with 1-Tap Lecture URLs
                val cRot1 = repository.insertConcept(
                    ConceptEntity(
                        chapterId = chRot,
                        subjectName = "PHYSICS",
                        chapterName = "Rotational Mechanics",
                        code = "PHY-ROT-01",
                        name = "Moment of Inertia & Parallel/Perpendicular Axis Theorems",
                        lectureUrl = "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
                        pyqTargetCount = 12,
                        optimalSpeedSec = 75,
                        difficulty = "MEDIUM"
                    )
                ).toInt()

                val cRot2 = repository.insertConcept(
                    ConceptEntity(
                        chapterId = chRot,
                        subjectName = "PHYSICS",
                        chapterName = "Rotational Mechanics",
                        code = "PHY-ROT-02",
                        name = "Pure Rolling on Incline & Frictional Torque Analysis",
                        lectureUrl = "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
                        pyqTargetCount = 15,
                        optimalSpeedSec = 110,
                        difficulty = "HARD"
                    )
                ).toInt()

                val cGrav1 = repository.insertConcept(
                    ConceptEntity(
                        chapterId = chGrav,
                        subjectName = "PHYSICS",
                        chapterName = "Gravitation & Satellite Motion",
                        code = "PHY-GRAV-01",
                        name = "Kepler's Laws & Planetary Orbital Energy",
                        lectureUrl = "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
                        pyqTargetCount = 10,
                        optimalSpeedSec = 70,
                        difficulty = "EASY"
                    )
                ).toInt()

                val cBond1 = repository.insertConcept(
                    ConceptEntity(
                        chapterId = chBond,
                        subjectName = "CHEMISTRY",
                        chapterName = "Chemical Bonding & VSEPR",
                        code = "CHEM-BOND-01",
                        name = "VSEPR Theory, Lone Pair Repulsions & Geometry",
                        lectureUrl = "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
                        pyqTargetCount = 14,
                        optimalSpeedSec = 50,
                        difficulty = "MEDIUM"
                    )
                ).toInt()

                val cInteg1 = repository.insertConcept(
                    ConceptEntity(
                        chapterId = chInteg,
                        subjectName = "MATHEMATICS",
                        chapterName = "Definite Integrals & Properties",
                        code = "MATH-INT-01",
                        name = "King's Property & Periodic Definite Integrals",
                        lectureUrl = "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
                        pyqTargetCount = 18,
                        optimalSpeedSec = 85,
                        difficulty = "HARD"
                    )
                ).toInt()

                // Seed Concept Questions with explanations & optional JPGs
                repository.insertConceptQuestion(
                    ConceptQuestionEntity(
                        conceptId = cRot1,
                        chapterId = chRot,
                        subjectName = "PHYSICS",
                        questionText = "Find the moment of inertia of a uniform solid sphere of mass M and radius R about an axis tangent to its surface.",
                        latexFormula = "I_{tangent} = I_{cm} + M R^2 = \\frac{2}{5} M R^2 + M R^2",
                        imageUrl = "",
                        isNumerical = false,
                        optionA = "\$\\frac{7}{5} M R^2\$",
                        optionB = "\$\\frac{2}{5} M R^2\$",
                        optionC = "\$\\frac{5}{3} M R^2\$",
                        optionD = "\$\\frac{3}{2} M R^2\$",
                        correctOption = "A",
                        explanationText = "By Parallel Axis Theorem: \$I = I_{cm} + M d^2 = \\frac{2}{5} M R^2 + M R^2 = \\frac{7}{5} M R^2\$.",
                        pyqYear = "JEE Adv 2023"
                    )
                )

                repository.insertConceptQuestion(
                    ConceptQuestionEntity(
                        conceptId = cRot2,
                        chapterId = chRot,
                        subjectName = "PHYSICS",
                        questionText = "A uniform solid cylinder of mass M and radius R rolls down an incline of angle \$\\theta\$ without slipping. Calculate its linear acceleration.",
                        latexFormula = "a = \\frac{g \\sin\\theta}{1 + \\frac{I}{MR^2}} = \\frac{g \\sin\\theta}{1 + 1/2}",
                        imageUrl = "",
                        isNumerical = false,
                        optionA = "\$\\frac{2}{3} g \\sin\\theta\$",
                        optionB = "\$\\frac{1}{2} g \\sin\\theta\$",
                        optionC = "\$\\frac{3}{5} g \\sin\\theta\$",
                        optionD = "\$g \\sin\\theta\$",
                        correctOption = "A",
                        explanationText = "Using \$a = \\frac{g \\sin\\theta}{1 + k^2/R^2}\$ where for solid cylinder \$k^2/R^2 = 1/2\$, \$a = \\frac{2}{3} g \\sin\\theta\$.",
                        pyqYear = "JEE Main 2024"
                    )
                )

                repository.insertConceptQuestion(
                    ConceptQuestionEntity(
                        conceptId = cBond1,
                        chapterId = chBond,
                        subjectName = "CHEMISTRY",
                        questionText = "According to VSEPR theory, what is the shape of XeF4 molecule?",
                        latexFormula = "\\text{Steric Number} = 4\\text{ (bond pairs)} + 2\\text{ (lone pairs)} = 6",
                        imageUrl = "",
                        isNumerical = false,
                        optionA = "Square Planar",
                        optionB = "Tetrahedral",
                        optionC = "Octahedral",
                        optionD = "See-saw",
                        correctOption = "A",
                        explanationText = "Steric number is 6 with \$sp^3d^2\$ hybridization. Two lone pairs occupy axial positions to minimize repulsions, producing a Square Planar geometry.",
                        pyqYear = "JEE Main 2023"
                    )
                )

                repository.insertConceptQuestion(
                    ConceptQuestionEntity(
                        conceptId = cInteg1,
                        chapterId = chInteg,
                        subjectName = "MATHEMATICS",
                        questionText = "Evaluate the definite integral \$\\int_{0}^{\\pi/2} \\frac{\\sin^{2024} x}{\\sin^{2024} x + \\cos^{2024} x} dx\$.",
                        latexFormula = "I = \\int_{0}^{a} f(x)dx = \\int_{0}^{a} f(a-x)dx \\implies 2I = \\frac{\\pi}{2}",
                        imageUrl = "",
                        isNumerical = false,
                        optionA = "\$\\pi / 4\$",
                        optionB = "\$\\pi / 2\$",
                        optionC = "\$\\pi\$",
                        optionD = "1",
                        correctOption = "A",
                        explanationText = "Applying King's Property: \$I = \\int_{0}^{\\pi/2} \\frac{\\cos^{2024} x}{\\cos^{2024} x + \\sin^{2024} x} dx\$. Adding both: \$2I = \\int_{0}^{\\pi/2} 1 dx = \\pi/2 \\implies I = \\pi/4\$.",
                        pyqYear = "JEE Main 2024"
                    )
                )

                // Seed Default Student Progress for spreadsheet demo
                repository.insertOrUpdateProgress(
                    StudentConceptProgress(
                        studentUid = "student@celestial.com",
                        conceptId = cRot1,
                        lectureWatched = true,
                        questionsAttempted = 8,
                        questionsCorrect = 7,
                        pyqsCompleted = 10,
                        averageSpeedSec = 72,
                        speedDiagnosis = "Optimal (72s)",
                        testScoresSummary = "Test-1: 88%, Test-2: 92%",
                        lastScorePercent = 90,
                        recommendedFixLectureUrl = "https://www.youtube.com/watch?v=dQw4w9WgXcQ"
                    )
                )

                repository.insertOrUpdateProgress(
                    StudentConceptProgress(
                        studentUid = "student@celestial.com",
                        conceptId = cRot2,
                        lectureWatched = false,
                        questionsAttempted = 5,
                        questionsCorrect = 2,
                        pyqsCompleted = 4,
                        averageSpeedSec = 145,
                        speedDiagnosis = "Needs Speed Fix (145s)",
                        testScoresSummary = "Test-1: 40%",
                        lastScorePercent = 40,
                        recommendedFixLectureUrl = "https://www.youtube.com/watch?v=dQw4w9WgXcQ"
                    )
                )

                repository.insertOrUpdateProgress(
                    StudentConceptProgress(
                        studentUid = "student@celestial.com",
                        conceptId = cBond1,
                        lectureWatched = true,
                        questionsAttempted = 12,
                        questionsCorrect = 11,
                        pyqsCompleted = 14,
                        averageSpeedSec = 45,
                        speedDiagnosis = "Optimal (45s)",
                        testScoresSummary = "Test-1: 95%, Test-2: 90%",
                        lastScorePercent = 92,
                        recommendedFixLectureUrl = "https://www.youtube.com/watch?v=dQw4w9WgXcQ"
                    )
                )

                // Mock Tests & Standard Questions
                repository.insertQuestion(
                    Question(
                        subject = "PHYSICS",
                        topic = "Rotational Mechanics",
                        latexText = "A uniform solid cylinder of mass \$\$M\$\$ and radius \$\$R\$\$ rolls without slipping down an inclined plane of inclination angle \$\$\\theta\$\$. The linear acceleration \$\$a\$\$ of the center of mass is given by:\\n\\n\$\$\\text{Hint: Use Moment of Inertia } I = \\\\frac{1}{2}MR^2\$\$",
                        isNumerical = false,
                        optionA = "\$\$\\\\frac{2}{3} g \\\\sin \\\\theta\$\$",
                        optionB = "\$\$\\\\frac{1}{2} g \\\\sin \\\\theta\$\$",
                        optionC = "\$\$\\\\frac{3}{5} g \\\\sin \\\\theta\$\$",
                        optionD = "\$\$g \\\\sin \\\\theta\$\$",
                        optionCorrect = "A"
                    )
                )
                repository.insertQuestion(
                    Question(
                        subject = "CHEMISTRY",
                        topic = "Chemical Bonding",
                        latexText = "According to VSEPR Theory, identify the correct geometry and hybridization for \$\$\\text{SF}_4\$\$ molecule:",
                        isNumerical = false,
                        optionA = "See-Saw, \$\$sp^3d\$\$",
                        optionB = "Square Planar, \$\$sp^3d^2\$\$",
                        optionC = "Tetrahedral, \$\$sp^3\$\$",
                        optionD = "Trigonal Bipyramidal, \$\$sp^3d\$\$",
                        optionCorrect = "A"
                    )
                )
                repository.insertQuestion(
                    Question(
                        subject = "MATHEMATICS",
                        topic = "Definite Integrals",
                        latexText = "Evaluate the definite integral \$\$I = \\\\int_{0}^{\\\\frac{\\\\pi}{2}} \\\\frac{\\\\sqrt{\\\\sin x}}{\\\\sqrt{\\\\sin x} + \\\\sqrt{\\\\cos x}} \\, dx\$\$:",
                        isNumerical = false,
                        optionA = "\$\$\\\\frac{\\\\pi}{4}\$\$",
                        optionB = "\$\$\\\\frac{\\\\pi}{2}\$\$",
                        optionC = "\$\$\\\\pi\$\$",
                        optionD = "1",
                        optionCorrect = "A"
                    )
                )

                repository.insertMockTest(MockTest(testTitle = "JEE Mains Full Syllabus Diagnostic-1", durationMinutes = 15, totalQuestions = 3))
                repository.insertMockTest(MockTest(testTitle = "National Level Challenger Practice Adv", durationMinutes = 180, totalQuestions = 3))

                val defaultResponsesMap = mapOf("1" to "A", "2" to "A", "3" to "A")
                val responsesString = JSONObject(defaultResponsesMap).toString()

                repository.insertAttempt(
                    TestAttempt(
                        studentUid = "student@celestial.com",
                        studentName = "Aditya Vardhan",
                        testTitle = "JEE Mains Full Syllabus Diagnostic-1",
                        scorePhysics = 4,
                        scoreChemistry = 4,
                        scoreMaths = 4,
                        totalScore = 12,
                        maxScore = 12,
                        responsesJson = responsesString,
                        durationSecondsUsed = 420
                    )
                )
            }

            refreshBatchReTeachAnalysis()
        }
    }

    // --- AUTH ACTIONS & SURNAME RECOVERY ---
    fun login(emailOrPhone: String, role: String) {
        viewModelScope.launch {
            val user = repository.getUserByUid(emailOrPhone)
            if (user != null) {
                if (user.role == role) {
                    _currentUser.value = user
                    _toastEvent.emit("Welcome back, ${user.name}!")
                    _currentScreen.value = if (role == "ADMIN") Screen.AdminDashboard else Screen.StudentDashboard
                } else {
                    _toastEvent.emit("Access denied! Account registered under ${user.role} role.")
                }
            } else {
                _toastEvent.emit("Account not found. Use predecided surname recovery or register.")
            }
        }
    }

    fun loginWithSurname(emailOrPhone: String, surname: String, role: String) {
        viewModelScope.launch {
            if (emailOrPhone.isBlank() || surname.isBlank()) {
                _toastEvent.emit("Please enter your registered Email/ID and predecided Surname!")
                return@launch
            }
            val user = repository.getUserByUid(emailOrPhone)
            if (user != null) {
                if (user.securitySurname.equals(surname.trim(), ignoreCase = true)) {
                    if (user.role == role) {
                        _currentUser.value = user
                        _toastEvent.emit("Surname verified! Authenticated as ${user.name}.")
                        _currentScreen.value = if (role == "ADMIN") Screen.AdminDashboard else Screen.StudentDashboard
                    } else {
                        _toastEvent.emit("Role mismatch! Account is registered as ${user.role}.")
                    }
                } else {
                    _toastEvent.emit("Security Surname does not match our records!")
                }
            } else {
                _toastEvent.emit("No account associated with $emailOrPhone.")
            }
        }
    }

    fun signUp(name: String, email: String, phone: String, role: String, tier: String, surname: String) {
        viewModelScope.launch {
            if (name.isBlank() || email.isBlank() || phone.isBlank()) {
                _toastEvent.emit("Please fill in all requested registration fields!")
                return@launch
            }
            val existing = repository.getUserByUid(email)
            if (existing != null) {
                _toastEvent.emit("This identifier/email is already registered!")
                return@launch
            }

            val newUser = User(
                uid = email,
                name = name,
                email = email,
                phone = phone,
                role = role,
                enrollmentTier = if (role == "ADMIN") "N/A" else tier,
                securitySurname = if (surname.isNotBlank()) surname.trim() else name.split(" ").lastOrNull() ?: "Scholar"
            )
            repository.insertUser(newUser)
            _currentUser.value = newUser
            _toastEvent.emit("Registered successfully as ${newUser.name}!")
            _currentScreen.value = if (role == "ADMIN") Screen.AdminDashboard else Screen.StudentDashboard
        }
    }

    fun logout() {
        _currentUser.value = null
        stopExamTimer()
        _currentScreen.value = Screen.Auth
    }

    // --- STUDENT SYLLABUS ACTIONS ---
    fun toggleLectureWatched(conceptId: Int) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val existing = repository.getStudentConceptProgress(user.uid, conceptId)
            val updated = if (existing != null) {
                existing.copy(lectureWatched = !existing.lectureWatched, lastUpdated = System.currentTimeMillis())
            } else {
                StudentConceptProgress(
                    studentUid = user.uid,
                    conceptId = conceptId,
                    lectureWatched = true
                )
            }
            repository.insertOrUpdateProgress(updated)
            _toastEvent.emit(if (updated.lectureWatched) "Lecture marked as watched! ✓" else "Lecture unticked.")
        }
    }

    fun openLectureLink(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            getApplication<Application>().startActivity(intent)
        } catch (e: Exception) {
            viewModelScope.launch { _toastEvent.emit("Could not open video URL: ${e.message}") }
        }
    }

    fun openPracticeConcept(concept: ConceptEntity) {
        _activePracticeConcept.value = concept
    }

    fun closePracticeConcept() {
        _activePracticeConcept.value = null
    }

    fun recordConceptQuestionAttempt(conceptId: Int, isCorrect: Boolean, timeSpentSec: Int, isPyq: Boolean) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val existing = repository.getStudentConceptProgress(user.uid, conceptId)
            val currentAttempted = (existing?.questionsAttempted ?: 0) + 1
            val currentCorrect = (existing?.questionsCorrect ?: 0) + (if (isCorrect) 1 else 0)
            val pyqsDone = (existing?.pyqsCompleted ?: 0) + (if (isPyq) 1 else 0)
            val avgSpeed = if (existing != null && existing.questionsAttempted > 0) {
                (existing.averageSpeedSec + timeSpentSec) / 2
            } else timeSpentSec

            val accuracyPercent = ((currentCorrect.toDouble() / currentAttempted) * 100).toInt()
            val speedDiag = when {
                avgSpeed > 120 -> "Needs Speed Fix (${avgSpeed}s)"
                accuracyPercent < 50 -> "Take Remedial (${avgSpeed}s)"
                else -> "Optimal (${avgSpeed}s)"
            }

            val updated = (existing ?: StudentConceptProgress(studentUid = user.uid, conceptId = conceptId)).copy(
                questionsAttempted = currentAttempted,
                questionsCorrect = currentCorrect,
                pyqsCompleted = pyqsDone,
                averageSpeedSec = avgSpeed,
                speedDiagnosis = speedDiag,
                lastScorePercent = accuracyPercent,
                lastUpdated = System.currentTimeMillis()
            )
            repository.insertOrUpdateProgress(updated)
            refreshBatchReTeachAnalysis()
        }
    }

    // --- ADMIN SYLLABUS & CURRICULUM TOOLS ---
    fun addSubject(name: String, code: String, colorHex: String) {
        viewModelScope.launch {
            if (name.isBlank() || code.isBlank()) {
                _toastEvent.emit("Please enter valid subject name and code!")
                return@launch
            }
            repository.insertSubject(
                SubjectEntity(
                    name = name.uppercase().trim(),
                    code = code.uppercase().trim(),
                    colorHex = if (colorHex.isNotBlank()) colorHex else "#38BDF8",
                    isCustom = true
                )
            )
            _toastEvent.emit("Subject '${name.uppercase()}' added to curriculum!")
        }
    }

    fun deleteSubject(id: Int) {
        viewModelScope.launch {
            repository.deleteSubjectById(id)
            _toastEvent.emit("Subject removed from curriculum.")
        }
    }

    fun addChapter(subjectId: Int, subjectName: String, chapterName: String, orderIndex: Int, weightage: String) {
        viewModelScope.launch {
            if (chapterName.isBlank()) {
                _toastEvent.emit("Please enter a chapter name!")
                return@launch
            }
            repository.insertChapter(
                ChapterEntity(
                    subjectId = subjectId,
                    subjectName = subjectName,
                    name = chapterName.trim(),
                    orderIndex = orderIndex,
                    totalWeightage = weightage
                )
            )
            _toastEvent.emit("Chapter '$chapterName' added under $subjectName!")
        }
    }

    fun deleteChapter(id: Int) {
        viewModelScope.launch {
            repository.deleteChapterById(id)
            _toastEvent.emit("Chapter removed.")
        }
    }

    fun addConcept(
        chapterId: Int,
        subjectName: String,
        chapterName: String,
        code: String,
        name: String,
        lectureUrl: String,
        pyqTargetCount: Int,
        optimalSpeedSec: Int,
        difficulty: String
    ) {
        viewModelScope.launch {
            if (name.isBlank() || code.isBlank()) {
                _toastEvent.emit("Please provide a concept name and code!")
                return@launch
            }
            repository.insertConcept(
                ConceptEntity(
                    chapterId = chapterId,
                    subjectName = subjectName,
                    chapterName = chapterName,
                    code = code.trim().uppercase(),
                    name = name.trim(),
                    lectureUrl = if (lectureUrl.isNotBlank()) lectureUrl.trim() else "https://www.youtube.com",
                    pyqTargetCount = pyqTargetCount.coerceAtLeast(1),
                    optimalSpeedSec = optimalSpeedSec.coerceAtLeast(30),
                    difficulty = difficulty
                )
            )
            _toastEvent.emit("Sub-concept '$name' added with 1-tap lecture link!")
            refreshBatchReTeachAnalysis()
        }
    }

    fun deleteConcept(id: Int) {
        viewModelScope.launch {
            repository.deleteConceptById(id)
            _toastEvent.emit("Concept deleted.")
            refreshBatchReTeachAnalysis()
        }
    }

    fun addConceptQuestion(
        conceptId: Int,
        chapterId: Int,
        subjectName: String,
        questionText: String,
        latexFormula: String,
        imageUrl: String,
        isNumerical: Boolean,
        optionA: String,
        optionB: String,
        optionC: String,
        optionD: String,
        correctOption: String,
        correctNumerical: Double,
        explanationText: String,
        pyqYear: String,
        isPyq: Boolean
    ) {
        viewModelScope.launch {
            if (questionText.isBlank() && latexFormula.isBlank() && imageUrl.isBlank()) {
                _toastEvent.emit("Please enter question text, formula, or diagram image URL!")
                return@launch
            }
            repository.insertConceptQuestion(
                ConceptQuestionEntity(
                    conceptId = conceptId,
                    chapterId = chapterId,
                    subjectName = subjectName,
                    questionText = questionText.trim(),
                    latexFormula = latexFormula.trim(),
                    imageUrl = imageUrl.trim(),
                    isNumerical = isNumerical,
                    optionA = optionA.trim(),
                    optionB = optionB.trim(),
                    optionC = optionC.trim(),
                    optionD = optionD.trim(),
                    correctOption = correctOption,
                    correctNumerical = correctNumerical,
                    explanationText = explanationText.trim(),
                    pyqYear = pyqYear.trim(),
                    isPyq = isPyq
                )
            )
            _toastEvent.emit("Question successfully attached to concept!")
        }
    }

    fun deleteConceptQuestion(id: Int) {
        viewModelScope.launch {
            repository.deleteConceptQuestionById(id)
            _toastEvent.emit("Question removed.")
        }
    }

    // --- AI ACADEMIC ACTIONS ---
    fun analyzeQuestionWithAi(questionText: String, latexFormula: String, subject: String) {
        viewModelScope.launch {
            _isAiAnalyzing.value = true
            try {
                val result = AiAcademicAnalyzer.analyzeQuestion(questionText, latexFormula, subject)
                _aiQuestionBreakdown.value = result
                _toastEvent.emit("AI breakdown completed for question!")
            } catch (e: Exception) {
                _toastEvent.emit("AI analysis encountered error: ${e.message}")
            } finally {
                _isAiAnalyzing.value = false
            }
        }
    }

    fun clearAiBreakdown() {
        _aiQuestionBreakdown.value = null
    }

    fun refreshBatchReTeachAnalysis() {
        viewModelScope.launch {
            val concepts = allConcepts.value
            val progresses = allProgress.value
            val attempts = allAttempts.value
            val students = allStudents.value

            val recommendations = AiAcademicAnalyzer.generateBatchReTeachRecommendations(
                concepts = concepts,
                allProgress = progresses,
                allAttempts = attempts,
                studentsCount = students.size
            )
            _reTeachRecommendations.value = recommendations
        }
    }

    // --- CBT EXAM CONTROLS (PRESERVED) ---
    fun startCbtTest(test: MockTest) {
        _activeTest.value = test
        localResponses.clear()
        questionStatuses.clear()
        _currentQuestionIndex.value = 0

        val qList = allQuestions.value
        _activeQuestions.value = qList

        qList.forEachIndexed { i, q ->
            questionStatuses[q.id.toString()] = if (i == 0) "VISITED" else "UNVISITED"
        }

        _timerSecondsLeft.value = test.durationMinutes * 60
        _currentScreen.value = Screen.CbtExam(test.id)

        startExamTimer()
    }

    private fun startExamTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_timerSecondsLeft.value > 0) {
                delay(1000)
                _timerSecondsLeft.value -= 1
            }
            submitTest()
        }
    }

    fun stopExamTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    fun selectQuestionIndex(index: Int) {
        val qList = _activeQuestions.value
        if (index in qList.indices) {
            _currentQuestionIndex.value = index
            val q = qList[index]
            val currentStatus = questionStatuses[q.id.toString()]
            if (currentStatus == "UNVISITED" || currentStatus == null) {
                questionStatuses[q.id.toString()] = "VISITED"
            }
        }
    }

    fun selectQuestion(index: Int) {
        selectQuestionIndex(index)
    }

    fun selectOption(questionId: Int, option: String) {
        localResponses[questionId.toString()] = option
        questionStatuses[questionId.toString()] = "ANSWERED"
    }

    fun saveAnswer(questionIdStr: String, answer: String) {
        localResponses[questionIdStr] = answer
        questionStatuses[questionIdStr] = "ANSWERED"
    }

    fun markForReview(questionId: Int) {
        questionStatuses[questionId.toString()] = "MARKED"
    }

    fun markForReview(questionIdStr: String) {
        questionStatuses[questionIdStr] = "MARKED"
    }

    fun clearResponse(questionId: Int) {
        localResponses.remove(questionId.toString())
        questionStatuses[questionId.toString()] = "VISITED"
    }

    fun clearAnswer(questionIdStr: String) {
        localResponses.remove(questionIdStr)
        questionStatuses[questionIdStr] = "VISITED"
    }

    fun submitTest() {
        stopExamTimer()
        viewModelScope.launch {
            _syncMessage.emit("Structuring solution buffers...")
            delay(400)
            _syncMessage.emit("Evaluating scores & marking answers...")
            delay(400)

            val student = _currentUser.value
            val test = _activeTest.value
            val questions = _activeQuestions.value

            var pScore = 0
            var cScore = 0
            var mScore = 0

            questions.forEach { q ->
                val response = localResponses[q.id.toString()]
                var isCorrect = false
                if (q.isNumerical) {
                    val num = response?.toDoubleOrNull()
                    if (num != null && Math.abs(num - q.answerNumerical) < 0.01) {
                        isCorrect = true
                    }
                } else {
                    if (response == q.optionCorrect && !response.isNullOrBlank()) {
                        isCorrect = true
                    }
                }

                val marks = if (isCorrect) 4 else if (response.isNullOrBlank()) 0 else -1
                when (q.subject.uppercase()) {
                    "PHYSICS" -> pScore += marks
                    "CHEMISTRY" -> cScore += marks
                    "MATHEMATICS" -> mScore += marks
                }
            }

            val totalScore = pScore + cScore + mScore
            val maxScore = questions.size * 4

            val attempt = TestAttempt(
                studentUid = student?.uid ?: "anonymous",
                studentName = student?.name ?: "Student",
                testTitle = test?.testTitle ?: "Mock Test",
                scorePhysics = pScore,
                scoreChemistry = cScore,
                scoreMaths = mScore,
                totalScore = totalScore,
                maxScore = maxScore,
                responsesJson = JSONObject(localResponses.toMap()).toString(),
                durationSecondsUsed = (test?.durationMinutes?.times(60) ?: 1800) - _timerSecondsLeft.value
            )

            repository.insertAttempt(attempt)
            _syncMessage.emit("Test submitted successfully!")
            delay(300)
            _currentScreen.value = Screen.Scorecard(attempt.id)
            refreshBatchReTeachAnalysis()
        }
    }

    fun addNewQuestion(
        subject: String,
        topic: String,
        latexText: String,
        isNumerical: Boolean,
        optionA: String,
        optionB: String,
        optionC: String,
        optionD: String,
        optionCorrect: String,
        answerNumerical: Double
    ) {
        viewModelScope.launch {
            if (latexText.isBlank() || topic.isBlank()) {
                _toastEvent.emit("Please enter valid LaTeX text and topic!")
                return@launch
            }
            val newQ = Question(
                subject = subject.uppercase(),
                topic = topic,
                latexText = latexText,
                isNumerical = isNumerical,
                optionA = optionA,
                optionB = optionB,
                optionC = optionC,
                optionD = optionD,
                optionCorrect = optionCorrect,
                answerNumerical = answerNumerical
            )
            repository.insertQuestion(newQ)
            _toastEvent.emit("JEE question successfully added to library!")
        }
    }

    fun deleteQuestion(questionId: Int) {
        viewModelScope.launch {
            repository.deleteQuestionById(questionId)
            _toastEvent.emit("Question deleted from library.")
        }
    }
}
