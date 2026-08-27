package com.example.data.database

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    suspend fun getUserByUid(uid: String): User?

    @Query("SELECT * FROM users WHERE role = 'STUDENT' ORDER BY registeredAt DESC")
    fun getAllStudents(): Flow<List<User>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Query("DELETE FROM users WHERE uid = :uid")
    suspend fun deleteUserByUid(uid: String)
}

@Dao
interface SubjectDao {
    @Query("SELECT * FROM subjects ORDER BY id ASC")
    fun getAllSubjects(): Flow<List<SubjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubject(subject: SubjectEntity): Long

    @Query("DELETE FROM subjects WHERE id = :id")
    suspend fun deleteSubjectById(id: Int)
}

@Dao
interface ChapterDao {
    @Query("SELECT * FROM chapters ORDER BY orderIndex ASC")
    fun getAllChapters(): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters WHERE subjectId = :subjectId ORDER BY orderIndex ASC")
    fun getChaptersBySubject(subjectId: Int): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters WHERE subjectName = :subjectName ORDER BY orderIndex ASC")
    fun getChaptersBySubjectName(subjectName: String): Flow<List<ChapterEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChapter(chapter: ChapterEntity): Long

    @Query("DELETE FROM chapters WHERE id = :id")
    suspend fun deleteChapterById(id: Int)
}

@Dao
interface ConceptDao {
    @Query("SELECT * FROM concepts ORDER BY id ASC")
    fun getAllConcepts(): Flow<List<ConceptEntity>>

    @Query("SELECT * FROM concepts WHERE chapterId = :chapterId ORDER BY id ASC")
    fun getConceptsByChapter(chapterId: Int): Flow<List<ConceptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConcept(concept: ConceptEntity): Long

    @Query("DELETE FROM concepts WHERE id = :id")
    suspend fun deleteConceptById(id: Int)
}

@Dao
interface ConceptQuestionDao {
    @Query("SELECT * FROM concept_questions ORDER BY id DESC")
    fun getAllConceptQuestions(): Flow<List<ConceptQuestionEntity>>

    @Query("SELECT * FROM concept_questions WHERE conceptId = :conceptId")
    fun getQuestionsByConcept(conceptId: Int): Flow<List<ConceptQuestionEntity>>

    @Query("SELECT * FROM concept_questions WHERE chapterId = :chapterId")
    fun getQuestionsByChapter(chapterId: Int): Flow<List<ConceptQuestionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConceptQuestion(question: ConceptQuestionEntity): Long

    @Query("DELETE FROM concept_questions WHERE id = :id")
    suspend fun deleteConceptQuestionById(id: Int)
}

@Dao
interface StudentConceptProgressDao {
    @Query("SELECT * FROM student_concept_progress WHERE studentUid = :uid")
    fun getProgressByStudent(uid: String): Flow<List<StudentConceptProgress>>

    @Query("SELECT * FROM student_concept_progress")
    fun getAllProgress(): Flow<List<StudentConceptProgress>>

    @Query("SELECT * FROM student_concept_progress WHERE studentUid = :uid AND conceptId = :conceptId LIMIT 1")
    suspend fun getProgress(uid: String, conceptId: Int): StudentConceptProgress?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProgress(progress: StudentConceptProgress)
}

@Dao
interface QuestionDao {
    @Query("SELECT * FROM questions ORDER BY id DESC")
    fun getAllQuestions(): Flow<List<Question>>

    @Query("SELECT * FROM questions WHERE subject = :subject")
    suspend fun getQuestionsBySubject(subject: String): List<Question>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestion(question: Question)

    @Query("DELETE FROM questions WHERE id = :id")
    suspend fun deleteQuestionById(id: Int)
}

@Dao
interface MockTestDao {
    @Query("SELECT * FROM mock_tests ORDER BY id DESC")
    fun getAllMockTests(): Flow<List<MockTest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMockTest(test: MockTest)

    @Query("DELETE FROM mock_tests WHERE id = :id")
    suspend fun deleteMockTestById(id: Int)
}

@Dao
interface TestAttemptDao {
    @Query("SELECT * FROM test_attempts ORDER BY attemptedAt DESC")
    fun getAllAttempts(): Flow<List<TestAttempt>>

    @Query("SELECT * FROM test_attempts WHERE studentUid = :uid ORDER BY attemptedAt DESC")
    fun getAttemptsByStudent(uid: String): Flow<List<TestAttempt>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempt(attempt: TestAttempt)
}
