package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class AppRepository(private val appDao: AppDao) {

    val allQuestions: Flow<List<QuizQuestion>> = appDao.getAllQuestions()
    val allDocuments: Flow<List<StudyDocument>> = appDao.getAllDocuments()
    val adminSettings: Flow<AdminSettings?> = appDao.getAdminSettingsFlow()

    fun getQuestionsBySubject(subject: String): Flow<List<QuizQuestion>> =
        appDao.getQuestionsBySubject(subject)

    fun getQuestionsByExamType(examType: String): Flow<List<QuizQuestion>> =
        appDao.getQuestionsByExamType(examType)

    fun getDocumentsByType(docType: String): Flow<List<StudyDocument>> =
        appDao.getDocumentsByType(docType)

    fun getDailyChallengeQuestions(dateString: String): Flow<List<QuizQuestion>> =
        appDao.getDailyChallengeQuestions(dateString)

    fun getLeaderboard(isDaily: Boolean): Flow<List<LeaderboardEntry>> =
        appDao.getLeaderboard(isDaily)

    suspend fun insertQuestion(question: QuizQuestion): Long =
        appDao.insertQuestion(question)

    suspend fun deleteQuestionById(id: Long) =
        appDao.deleteQuestionById(id)

    suspend fun insertDocument(document: StudyDocument): Long =
        appDao.insertDocument(document)

    suspend fun deleteDocumentById(id: Long) =
        appDao.deleteDocumentById(id)

    suspend fun insertLeaderboardEntry(entry: LeaderboardEntry): Long =
        appDao.insertLeaderboardEntry(entry)

    suspend fun getAdminSettings(): AdminSettings? =
        appDao.getAdminSettings()

    suspend fun updateAdminSettings(settings: AdminSettings) =
        appDao.insertAdminSettings(settings)

    suspend fun prepopulateIfEmpty() {
        val count = appDao.getQuestionsCount()
        if (count == 0) {
            // Insert default settings
            if (appDao.getAdminSettings() == null) {
                appDao.insertAdminSettings(AdminSettings(1, "admin123", "", ""))
            }

            // Insert default documents
            appDao.insertDocument(StudyDocument(
                title = "JEE / NEET Physics Key Formula Sheet",
                description = "Comprehensive list of mechanics, electromagnetism, and modern physics equations.",
                docType = "Formula Sheets",
                contentText = """# PHYSICS CORE FORMULAS

## 1. Kinematics
* v = u + at
* s = ut + ½at²
* v² = u² + 2as

## 2. Dynamics & Newton's Laws
* Force: F = ma
* Friction: f_k = μ_k * N
* Centripetal Force: F_c = mv²/r

## 3. Work, Energy & Power
* Work Done: W = F * d * cos(θ)
* Kinetic Energy: KE = ½mv²
* Potential Energy: PE = mgh
* Power: P = W/t = F * v

## 4. Electrostatics
* Coulomb's Law: F = k * |q₁q₂|/r²
* Electric Field: E = F/q = k * Q/r²
* Electric Potential: V = k * Q/r
* Ohm's Law: V = IR
* Power in Circuit: P = VI = I²R = V²/R

## 5. Thermodynamics
* First Law: ΔU = Q - W
* Ideal Gas Law: PV = nRT
"""
            ))

            appDao.insertDocument(StudyDocument(
                title = "Mathematics Trigonometry & Calculus Chart",
                description = "Standard trigonometric identities, derivatives, and integral tables.",
                docType = "Formula Sheets",
                contentText = """# MATHEMATICS FORMULA SHEET

## 1. Trigonometric Identities
* sin²(θ) + cos²(θ) = 1
* sec²(θ) - tan²(θ) = 1
* cosec²(θ) - cot²(θ) = 1
* sin(2θ) = 2sin(θ)cos(θ)
* cos(2θ) = cos²(θ) - sin²(θ) = 2cos²(θ) - 1 = 1 - 2sin²(θ)

## 2. Limits & Derivatives
* d/dx(x^n) = n * x^(n-1)
* d/dx(sin x) = cos x
* d/dx(cos x) = -sin x
* d/dx(e^x) = e^x
* d/dx(ln x) = 1/x

## 3. Core Integrals
* ∫ x^n dx = [x^(n+1)] / (n+1) + C  (for n ≠ -1)
* ∫ (1/x) dx = ln|x| + C
* ∫ e^x dx = e^x + C
* ∫ sin x dx = -cos x + C
* ∫ cos x dx = sin x + C
"""
            ))

            appDao.insertDocument(StudyDocument(
                title = "UPSC Civil Services Syllabus & Strategy Guide",
                description = "Exam Specific A Guide: Complete breakdown of General Studies I to IV and Prelims preparation.",
                docType = "Exam Specific A",
                contentText = """# UPSC CIVIL SERVICES EXAM STRATEGY

## Stage 1: Preliminary Exam (Objective)
1. **General Studies (Paper I):** Covers History, Geography, Polity, Economy, Environment, Science & Tech, and Current Affairs. (200 marks)
2. **CSAT (Paper II):** Aptitude, reasoning, and comprehension. Qualifying with minimum 33%. (200 marks)

## Stage 2: Main Examination (Written & Descriptive)
* **Paper A & B:** Indian Language & English (Qualifying)
* **Paper I:** Essay (250 marks)
* **Paper II:** GS I (Indian Heritage & Culture, History & Geography of World and Society)
* **Paper III:** GS II (Governance, Constitution, Polity, Social Justice & International Relations)
* **Paper IV:** GS III (Technology, Economic Development, Bio-diversity, Environment, Security & Disaster Management)
* **Paper V:** GS IV (Ethics, Integrity & Aptitude)
* **Paper VI & VII:** Optional Subject (Papers 1 & 2 - 250 marks each)

## Core Recommendation Books
* Polity: M. Laxmikanth
* Ancient & Medieval History: Poonam Dalal Dahiya
* Modern History: Spectrum (Rajiv Ahir)
* Indian Economy: Ramesh Singh or Sanjiv Verma
"""
            ))

            appDao.insertDocument(StudyDocument(
                title = "GATE / CSIR-NET Computer Science Guide",
                description = "Exam Specific B Guide: Core focus topics in Algorithms, Operating Systems and Databases.",
                docType = "Exam Specific B",
                contentText = """# GATE COMPUTER SCIENCE GUIDE

## 1. Core Subjects Weightage Analysis
* Mathematics (Discrete & Linear Algebra) & General Aptitude: 15% + 13% = 28%
* Data Structures & Algorithms: 10% - 12%
* Theory of Computation & Compiler Design: 8% - 10%
* Computer Organization & Architecture: 6% - 8%
* Operating Systems: 8% - 10%
* Database Management Systems: 6% - 8%
* Computer Networks: 6% - 8%

## 2. High-Yield Topics
* **Algorithms:** Divide & Conquer, Dynamic Programming, Greedy, Graph Searches (BFS/DFS, Dijkstra).
* **Operating Systems:** CPU Scheduling, Semaphores & Deadlocks, Virtual Memory page replacements.
* **DBMS:** Normalization (1NF, 2NF, 3NF, BCNF), SQL queries, Transaction schedules (Serializability).
* **Theory of Computation:** Regular languages, DFA/NFA design, Context-free grammar, Decidability.
"""
            ))

            // Insert typical questions
            val defaultQuestions = listOf(
                QuizQuestion(
                    subject = "UPSC History",
                    questionText = "Who among the following was the founder of the Brahmo Samaj in 1828?",
                    optionA = "Swami Vivekananda",
                    optionB = "Raja Ram Mohan Roy",
                    optionC = "Ishwar Chandra Vidyasagar",
                    optionD = "Dayanand Saraswati",
                    correctOption = 2,
                    examType = "Competitive"
                ),
                QuizQuestion(
                    subject = "UPSC Geography",
                    questionText = "Which Indian river crosses the Tropic of Cancer twice?",
                    optionA = "Mahi River",
                    optionB = "Narmada River",
                    optionC = "Tapi River",
                    optionD = "Sabarmati River",
                    correctOption = 1,
                    examType = "Competitive"
                ),
                QuizQuestion(
                    subject = "General Science",
                    questionText = "What is the chemical name of common salt?",
                    optionA = "Sodium Bicarbonate",
                    optionB = "Sodium Chloride",
                    optionC = "Calcium Carbonate",
                    optionD = "Potassium Chloride",
                    correctOption = 2,
                    examType = "Academic"
                ),
                QuizQuestion(
                    subject = "Mathematics",
                    questionText = "What is the derivative of e^(2x) with respect to x?",
                    optionA = "e^(2x)",
                    optionB = "2e^(2x)",
                    optionC = "½e^(2x)",
                    optionD = "2x * e^(2x-1)",
                    correctOption = 2,
                    examType = "Academic"
                ),
                QuizQuestion(
                    subject = "General Science",
                    questionText = "Which gas is most abundant in the Earth's atmosphere?",
                    optionA = "Oxygen",
                    optionB = "Carbon Dioxide",
                    optionC = "Nitrogen",
                    optionD = "Hydrogen",
                    correctOption = 3,
                    examType = "Academic"
                ),
                QuizQuestion(
                    subject = "UPSC Polity",
                    questionText = "Under which Article of the Indian Constitution can the President declare a National Emergency?",
                    optionA = "Article 352",
                    optionB = "Article 356",
                    optionC = "Article 360",
                    optionD = "Article 368",
                    correctOption = 1,
                    examType = "Competitive"
                ),
                QuizQuestion(
                    subject = "Mathematics",
                    questionText = "If sin(θ) = 4/5, what is the value of tan(θ) (where θ is in the first quadrant)?",
                    optionA = "3/4",
                    optionB = "4/3",
                    optionC = "3/5",
                    optionD = "5/3",
                    correctOption = 2,
                    examType = "Academic"
                ),
                QuizQuestion(
                    subject = "General Science",
                    questionText = "Which electromagnetic radiation has the shortest wavelength?",
                    optionA = "Infrared rays",
                    optionB = "Ultraviolet rays",
                    optionC = "Gamma rays",
                    optionD = "X-rays",
                    correctOption = 3,
                    examType = "Academic"
                )
            )

            for (q in defaultQuestions) {
                appDao.insertQuestion(q)
            }

            // Also insert 3 questions for TODAY's Daily Challenge
            val todayStr = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
            val dailyQuestions = listOf(
                QuizQuestion(
                    subject = "Daily Challenge",
                    questionText = "Which fundamental force of nature keeps the nucleus of an atom bound together?",
                    optionA = "Gravitational Force",
                    optionB = "Electromagnetic Force",
                    optionC = "Weak Nuclear Force",
                    optionD = "Strong Nuclear Force",
                    correctOption = 4,
                    examType = "Competitive",
                    isDailyChallenge = true,
                    dateString = todayStr
                ),
                QuizQuestion(
                    subject = "Daily Challenge",
                    questionText = "Which Indian state has the longest coastline?",
                    optionA = "Maharashtra",
                    optionB = "Tamil Nadu",
                    optionC = "Gujarat",
                    optionD = "Andhra Pradesh",
                    correctOption = 3,
                    examType = "Competitive",
                    isDailyChallenge = true,
                    dateString = todayStr
                ),
                QuizQuestion(
                    subject = "Daily Challenge",
                    questionText = "In computer architecture, what does RISC stand for?",
                    optionA = "Reduced Instruction Set Computer",
                    optionB = "Rapid Instruction Storage Controller",
                    optionC = "Redundant Integrated System Processor",
                    optionD = "Random Indexed Segmented Cache",
                    correctOption = 1,
                    examType = "Competitive",
                    isDailyChallenge = true,
                    dateString = todayStr
                )
            )

            for (dq in dailyQuestions) {
                appDao.insertQuestion(dq)
            }

            // Insert initial leaderboard scores
            appDao.insertLeaderboardEntry(LeaderboardEntry(studentName = "Aarav Sharma", score = 3, timeTakenSeconds = 18, isDailyChallenge = true))
            appDao.insertLeaderboardEntry(LeaderboardEntry(studentName = "Priyah Patel", score = 3, timeTakenSeconds = 24, isDailyChallenge = true))
            appDao.insertLeaderboardEntry(LeaderboardEntry(studentName = "Rohan Das", score = 2, timeTakenSeconds = 15, isDailyChallenge = true))
            appDao.insertLeaderboardEntry(LeaderboardEntry(studentName = "Sneha Reddy", score = 2, timeTakenSeconds = 20, isDailyChallenge = true))
            appDao.insertLeaderboardEntry(LeaderboardEntry(studentName = "Kabir Singh", score = 1, timeTakenSeconds = 11, isDailyChallenge = true))
        }
    }
}
