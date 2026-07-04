package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class EduPrepViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AppRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = AppRepository(database.appDao())
        viewModelScope.launch {
            repository.prepopulateIfEmpty()
        }
    }

    // --- Core Data Flows ---
    val allQuestions: StateFlow<List<QuizQuestion>> = repository.allQuestions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allDocuments: StateFlow<List<StudyDocument>> = repository.allDocuments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminSettings: StateFlow<AdminSettings?> = repository.adminSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val dailyLeaderboard: StateFlow<List<LeaderboardEntry>> = repository.getLeaderboard(isDaily = true)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- UI States ---
    private val _selectedSubject = MutableStateFlow<String?>(null)
    val selectedSubject: StateFlow<String?> = _selectedSubject.asStateFlow()

    private val _selectedExamType = MutableStateFlow<String?>(null)
    val selectedExamType: StateFlow<String?> = _selectedExamType.asStateFlow()

    // --- Active Quiz State ---
    private val _quizQuestions = MutableStateFlow<List<QuizQuestion>>(emptyList())
    val quizQuestions: StateFlow<List<QuizQuestion>> = _quizQuestions.asStateFlow()

    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex: StateFlow<Int> = _currentQuestionIndex.asStateFlow()

    private val _selectedOption = MutableStateFlow<Int?>(null) // 1, 2, 3, 4
    val selectedOption: StateFlow<Int?> = _selectedOption.asStateFlow()

    private val _quizAnswers = MutableStateFlow<Map<Int, Int>>(emptyMap()) // index -> selectedOption
    val quizAnswers: StateFlow<Map<Int, Int>> = _quizAnswers.asStateFlow()

    private val _quizFinished = MutableStateFlow(false)
    val quizFinished: StateFlow<Boolean> = _quizFinished.asStateFlow()

    private val _quizScore = MutableStateFlow(0)
    val quizScore: StateFlow<Int> = _quizScore.asStateFlow()

    private val _quizTimeTaken = MutableStateFlow(0)
    val quizTimeTaken: StateFlow<Int> = _quizTimeTaken.asStateFlow()

    private val _isDailyChallengeQuiz = MutableStateFlow(false)
    val isDailyChallengeQuiz: StateFlow<Boolean> = _isDailyChallengeQuiz.asStateFlow()

    private var quizTimerJob: Job? = null

    // --- Admin Authentication State ---
    private val _isAdminAuthenticated = MutableStateFlow(false)
    val isAdminAuthenticated: StateFlow<Boolean> = _isAdminAuthenticated.asStateFlow()

    private val _adminAuthError = MutableStateFlow<String?>(null)
    val adminAuthError: StateFlow<String?> = _adminAuthError.asStateFlow()

    // --- Real-time Mock Cloud Sync State ---
    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _syncStatusText = MutableStateFlow("Synced with Cloud Database")
    val syncStatusText: StateFlow<String> = _syncStatusText.asStateFlow()

    private val _lastSyncTimestamp = MutableStateFlow(System.currentTimeMillis())
    val lastSyncTimestamp: StateFlow<Long> = _lastSyncTimestamp.asStateFlow()

    // --- Daily Challenge Countdown Timer ---
    private val _dailyCountdown = MutableStateFlow("24:00:00")
    val dailyCountdown: StateFlow<String> = _dailyCountdown.asStateFlow()

    init {
        startDailyCountdown()
    }

    fun selectSubject(subject: String?) {
        _selectedSubject.value = subject
        _selectedExamType.value = null
    }

    fun selectExamType(examType: String?) {
        _selectedExamType.value = examType
        _selectedSubject.value = null
    }

    // --- Start Quiz Action ---
    fun startQuiz(questions: List<QuizQuestion>, isDaily: Boolean = false) {
        _quizQuestions.value = questions
        _currentQuestionIndex.value = 0
        _selectedOption.value = null
        _quizAnswers.value = emptyMap()
        _quizFinished.value = false
        _quizScore.value = 0
        _quizTimeTaken.value = 0
        _isDailyChallengeQuiz.value = isDaily

        quizTimerJob?.cancel()
        quizTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                _quizTimeTaken.value += 1
            }
        }
    }

    fun selectQuizOption(option: Int) {
        _selectedOption.value = option
    }

    fun nextQuestion() {
        val currentIndex = _currentQuestionIndex.value
        val selected = _selectedOption.value
        val questions = _quizQuestions.value

        if (selected != null && currentIndex < questions.size) {
            val updatedAnswers = _quizAnswers.value.toMutableMap()
            updatedAnswers[currentIndex] = selected
            _quizAnswers.value = updatedAnswers

            // Calculate score if option is correct
            if (selected == questions[currentIndex].correctOption) {
                _quizScore.value += 1
            }

            if (currentIndex + 1 < questions.size) {
                _currentQuestionIndex.value = currentIndex + 1
                _selectedOption.value = updatedAnswers[currentIndex + 1]
            } else {
                finishQuiz()
            }
        }
    }

    fun prevQuestion() {
        val currentIndex = _currentQuestionIndex.value
        if (currentIndex > 0) {
            _currentQuestionIndex.value = currentIndex - 1
            _selectedOption.value = _quizAnswers.value[currentIndex - 1]
        }
    }

    private fun finishQuiz() {
        quizTimerJob?.cancel()
        _quizFinished.value = true

        // If daily challenge, automatically insert into leaderboard
        if (_isDailyChallengeQuiz.value) {
            viewModelScope.launch {
                val studentNames = listOf("Aman", "Riya", "Karan", "Simran", "Nikhil", "Divya", "Rohit")
                val randomName = studentNames.random() + " (You)"
                repository.insertLeaderboardEntry(LeaderboardEntry(
                    studentName = randomName,
                    score = _quizScore.value,
                    timeTakenSeconds = _quizTimeTaken.value,
                    isDailyChallenge = true
                ))
            }
        }
    }

    fun submitLeaderboardScore(studentName: String) {
        viewModelScope.launch {
            repository.insertLeaderboardEntry(LeaderboardEntry(
                studentName = studentName,
                score = _quizScore.value,
                timeTakenSeconds = _quizTimeTaken.value,
                isDailyChallenge = _isDailyChallengeQuiz.value
            ))
        }
    }

    // --- Admin Operations ---
    fun authenticateAdmin(password: String): Boolean {
        val currentSettings = adminSettings.value
        val systemPassword = currentSettings?.adminPasswordPlain ?: "admin123"
        return if (password == systemPassword) {
            _isAdminAuthenticated.value = true
            _adminAuthError.value = null
            true
        } else {
            _adminAuthError.value = "Incorrect password. Please try again."
            false
        }
    }

    fun logoutAdmin() {
        _isAdminAuthenticated.value = false
    }

    fun changeAdminPassword(newPassword: String) {
        viewModelScope.launch {
            val currentSettings = adminSettings.value ?: AdminSettings()
            val updatedSettings = currentSettings.copy(
                adminPasswordPlain = newPassword,
                lastSyncTime = System.currentTimeMillis()
            )
            repository.updateAdminSettings(updatedSettings)
            triggerSyncSimulation("Password updated globally")
        }
    }

    fun updateAdSenseCodes(topCode: String, bottomCode: String) {
        viewModelScope.launch {
            val currentSettings = adminSettings.value ?: AdminSettings()
            val updatedSettings = currentSettings.copy(
                adsenseCodeTop = topCode,
                adsenseCodeBottom = bottomCode,
                lastSyncTime = System.currentTimeMillis()
            )
            repository.updateAdminSettings(updatedSettings)
            triggerSyncSimulation("AdSense scripts deployed to all devices")
        }
    }

    fun addNewQuestion(
        subject: String,
        questionText: String,
        optionA: String,
        optionB: String,
        optionC: String,
        optionD: String,
        correctOption: Int,
        examType: String,
        isDaily: Boolean = false
    ) {
        viewModelScope.launch {
            val dateStr = if (isDaily) SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) else ""
            val newQ = QuizQuestion(
                subject = subject,
                questionText = questionText,
                optionA = optionA,
                optionB = optionB,
                optionC = optionC,
                optionD = optionD,
                correctOption = correctOption,
                examType = examType,
                isDailyChallenge = isDaily,
                dateString = dateStr
            )
            repository.insertQuestion(newQ)
            triggerSyncSimulation("New quiz question synchronized to all users")
        }
    }

    fun deleteQuestion(id: Long) {
        viewModelScope.launch {
            repository.deleteQuestionById(id)
            triggerSyncSimulation("Quiz content database updated")
        }
    }

    fun addNewDocument(title: String, description: String, docType: String, content: String) {
        viewModelScope.launch {
            val doc = StudyDocument(
                title = title,
                description = description,
                docType = docType,
                contentText = content,
                timestamp = System.currentTimeMillis()
            )
            repository.insertDocument(doc)
            triggerSyncSimulation("Document uploaded & published globally")
        }
    }

    fun deleteDocument(id: Long) {
        viewModelScope.launch {
            repository.deleteDocumentById(id)
            triggerSyncSimulation("Published library catalog updated")
        }
    }

    // --- Mock Cloud Synchronizer ---
    private fun triggerSyncSimulation(successMessage: String) {
        viewModelScope.launch {
            _isSyncing.value = true
            val steps = listOf(
                "Establishing encrypted cloud tunnel...",
                "Uploading update payload to global storage cluster...",
                "Paging all active client installations...",
                "Forcing real-time cache invalidation on devices...",
                "Success: $successMessage!"
            )
            for (step in steps) {
                _syncStatusText.value = step
                delay(800)
            }
            _isSyncing.value = false
            _lastSyncTimestamp.value = System.currentTimeMillis()
            _syncStatusText.value = "Synced with Cloud Database"
        }
    }

    fun manualSyncRefresh() {
        triggerSyncSimulation("Database synced perfectly")
    }

    // --- Live Daily Countdown Timer (to midnight) ---
    private fun startDailyCountdown() {
        viewModelScope.launch {
            while (true) {
                val calendar = Calendar.getInstance()
                val now = calendar.timeInMillis

                // Set to midnight (23:59:59)
                calendar.set(Calendar.HOUR_OF_DAY, 23)
                calendar.set(Calendar.MINUTE, 59)
                calendar.set(Calendar.SECOND, 59)
                calendar.set(Calendar.MILLISECOND, 999)

                val diff = calendar.timeInMillis - now
                if (diff <= 0) {
                    _dailyCountdown.value = "00:00:00"
                } else {
                    val hours = diff / (1000 * 60 * 60)
                    val minutes = (diff / (1000 * 60)) % 60
                    val seconds = (diff / 1000) % 60
                    _dailyCountdown.value = String.format("%02d:%02d:%02d", hours, minutes, seconds)
                }
                delay(1000)
            }
        }
    }
}
