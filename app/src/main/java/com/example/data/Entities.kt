package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quiz_questions")
data class QuizQuestion(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subject: String,
    val questionText: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctOption: Int, // 1, 2, 3, or 4
    val examType: String = "Academic", // "Academic" or "Competitive"
    val isDailyChallenge: Boolean = false,
    val dateString: String = "" // "YYYY-MM-DD" for daily tracking
)

@Entity(tableName = "study_documents")
data class StudyDocument(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val docType: String, // "Exam Specific A", "Exam Specific B", "Formula Sheets", "Other"
    val contentText: String, // Study notes, list of formulas, syllabus, or link
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "leaderboard_entries")
data class LeaderboardEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentName: String,
    val score: Int,
    val timeTakenSeconds: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val isDailyChallenge: Boolean = true
)

@Entity(tableName = "admin_settings")
data class AdminSettings(
    @PrimaryKey val id: Int = 1,
    val adminPasswordPlain: String = "admin123",
    val adsenseCodeTop: String = "",
    val adsenseCodeBottom: String = "",
    val lastSyncTime: Long = System.currentTimeMillis()
)
