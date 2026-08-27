package com.example.data.repository

import com.example.data.database.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

class AcademyRepository(
    private val userDao: UserDao,
    private val subjectDao: SubjectDao,
    private val chapterDao: ChapterDao,
    private val conceptDao: ConceptDao,
    private val conceptQuestionDao: ConceptQuestionDao,
    private val studentConceptProgressDao: StudentConceptProgressDao,
    private val questionDao: QuestionDao,
    private val mockTestDao: MockTestDao,
    private val testAttemptDao: TestAttemptDao
) {
    val allStudents: Flow<List<User>> = userDao.getAllStudents()
    val allSubjects: Flow<List<SubjectEntity>> = subjectDao.getAllSubjects()
    val allChapters: Flow<List<ChapterEntity>> = chapterDao.getAllChapters()
    val allConcepts: Flow<List<ConceptEntity>> = conceptDao.getAllConcepts()
    val allConceptQuestions: Flow<List<ConceptQuestionEntity>> = conceptQuestionDao.getAllConceptQuestions()
    val allProgress: Flow<List<StudentConceptProgress>> = studentConceptProgressDao.getAllProgress()
    val allQuestions: Flow<List<Question>> = questionDao.getAllQuestions()
    val allMockTests: Flow<List<MockTest>> = mockTestDao.getAllMockTests()
    val allAttempts: Flow<List<TestAttempt>> = testAttemptDao.getAllAttempts()

    fun getChaptersBySubject(subjectId: Int): Flow<List<ChapterEntity>> = chapterDao.getChaptersBySubject(subjectId)
    fun getConceptsByChapter(chapterId: Int): Flow<List<ConceptEntity>> = conceptDao.getConceptsByChapter(chapterId)
    fun getQuestionsByConcept(conceptId: Int): Flow<List<ConceptQuestionEntity>> = conceptQuestionDao.getQuestionsByConcept(conceptId)
    fun getProgressByStudent(uid: String): Flow<List<StudentConceptProgress>> = studentConceptProgressDao.getProgressByStudent(uid)

    suspend fun getStudentConceptProgress(uid: String, conceptId: Int): StudentConceptProgress? {
        return studentConceptProgressDao.getProgress(uid, conceptId)
    }

    suspend fun insertOrUpdateProgress(progress: StudentConceptProgress) {
        studentConceptProgressDao.insertOrUpdateProgress(progress)
    }

    suspend fun insertSubject(subject: SubjectEntity): Long = subjectDao.insertSubject(subject)
    suspend fun deleteSubjectById(id: Int) = subjectDao.deleteSubjectById(id)

    suspend fun insertChapter(chapter: ChapterEntity): Long = chapterDao.insertChapter(chapter)
    suspend fun deleteChapterById(id: Int) = chapterDao.deleteChapterById(id)

    suspend fun insertConcept(concept: ConceptEntity): Long = conceptDao.insertConcept(concept)
    suspend fun deleteConceptById(id: Int) = conceptDao.deleteConceptById(id)

    suspend fun insertConceptQuestion(question: ConceptQuestionEntity): Long = conceptQuestionDao.insertConceptQuestion(question)
    suspend fun deleteConceptQuestionById(id: Int) = conceptQuestionDao.deleteConceptQuestionById(id)

    fun getAttemptsByStudent(uid: String): Flow<List<TestAttempt>> {
        return testAttemptDao.getAttemptsByStudent(uid)
    }

    suspend fun getUserByUid(uid: String): User? {
        return userDao.getUserByUid(uid)
    }

    suspend fun insertUser(user: User) {
        userDao.insertUser(user)
    }

    suspend fun deleteUserByUid(uid: String) {
        userDao.deleteUserByUid(uid)
    }

    suspend fun insertQuestion(question: Question) {
        questionDao.insertQuestion(question)
    }

    suspend fun deleteQuestionById(id: Int) {
        questionDao.deleteQuestionById(id)
    }

    suspend fun insertMockTest(test: MockTest) {
        mockTestDao.insertMockTest(test)
    }

    suspend fun deleteMockTestById(id: Int) {
        mockTestDao.deleteMockTestById(id)
    }

    suspend fun insertAttempt(attempt: TestAttempt) {
        testAttemptDao.insertAttempt(attempt)
    }
}
