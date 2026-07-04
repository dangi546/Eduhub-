package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // --- Quiz Questions ---
    @Query("SELECT * FROM quiz_questions ORDER BY id DESC")
    fun getAllQuestions(): Flow<List<QuizQuestion>>

    @Query("SELECT * FROM quiz_questions WHERE subject = :subject ORDER BY id DESC")
    fun getQuestionsBySubject(subject: String): Flow<List<QuizQuestion>>

    @Query("SELECT * FROM quiz_questions WHERE examType = :examType ORDER BY id DESC")
    fun getQuestionsByExamType(examType: String): Flow<List<QuizQuestion>>

    @Query("SELECT * FROM quiz_questions WHERE isDailyChallenge = 1 AND dateString = :dateString LIMIT 10")
    fun getDailyChallengeQuestions(dateString: String): Flow<List<QuizQuestion>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestion(question: QuizQuestion): Long

    @Delete
    suspend fun deleteQuestion(question: QuizQuestion)

    @Query("DELETE FROM quiz_questions WHERE id = :id")
    suspend fun deleteQuestionById(id: Long)

    @Query("SELECT COUNT(*) FROM quiz_questions")
    suspend fun getQuestionsCount(): Int

    // --- Study Documents ---
    @Query("SELECT * FROM study_documents ORDER BY timestamp DESC")
    fun getAllDocuments(): Flow<List<StudyDocument>>

    @Query("SELECT * FROM study_documents WHERE docType = :docType ORDER BY timestamp DESC")
    fun getDocumentsByType(docType: String): Flow<List<StudyDocument>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(document: StudyDocument): Long

    @Delete
    suspend fun deleteDocument(document: StudyDocument)

    @Query("DELETE FROM study_documents WHERE id = :id")
    suspend fun deleteDocumentById(id: Long)

    // --- Leaderboard ---
    @Query("SELECT * FROM leaderboard_entries WHERE isDailyChallenge = :isDaily ORDER BY score DESC, timeTakenSeconds ASC LIMIT 50")
    fun getLeaderboard(isDaily: Boolean): Flow<List<LeaderboardEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLeaderboardEntry(entry: LeaderboardEntry): Long

    // --- Admin Settings ---
    @Query("SELECT * FROM admin_settings WHERE id = 1 LIMIT 1")
    fun getAdminSettingsFlow(): Flow<AdminSettings?>

    @Query("SELECT * FROM admin_settings WHERE id = 1 LIMIT 1")
    suspend fun getAdminSettings(): AdminSettings?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdminSettings(settings: AdminSettings)
}
