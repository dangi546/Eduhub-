package com.example.ui.screens

import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.LeaderboardEntry
import com.example.data.QuizQuestion
import com.example.data.StudyDocument
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.EduPrepViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

// State-Based Type-Safe Screen Navigation
sealed class Screen {
    object Home : Screen()
    object DailyChallenge : Screen()
    object AdminAuth : Screen()
    object AdminPanel : Screen()
    data class DocumentView(val docId: Long) : Screen()
    object ActiveQuiz : Screen()
    object QuizResult : Screen()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EduPrepApp(viewModel: EduPrepViewModel) {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }
    
    // Core state observations
    val allQuestions by viewModel.allQuestions.collectAsStateWithLifecycle()
    val allDocuments by viewModel.allDocuments.collectAsStateWithLifecycle()
    val adminSettings by viewModel.adminSettings.collectAsStateWithLifecycle()
    val dailyLeaderboard by viewModel.dailyLeaderboard.collectAsStateWithLifecycle()
    val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()
    val syncStatusText by viewModel.syncStatusText.collectAsStateWithLifecycle()
    val dailyCountdown by viewModel.dailyCountdown.collectAsStateWithLifecycle()

    val topAdCode = adminSettings?.adsenseCodeTop ?: ""
    val bottomAdCode = adminSettings?.adsenseCodeBottom ?: ""

    MyApplicationTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = "Logo",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "EduPrep Study & Quiz",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    },
                    actions = {
                        // Global cloud sync indicator / trigger
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { viewModel.manualSyncRefresh() }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            if (isSyncing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Syncing...",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.CloudSync,
                                    contentDescription = "Sync",
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Live",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            bottomBar = {
                // Navigation Bar
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.background,
                    tonalElevation = 8.dp
                ) {
                    NavigationBarItem(
                        selected = currentScreen is Screen.Home || currentScreen is Screen.DocumentView || currentScreen is Screen.ActiveQuiz || currentScreen is Screen.QuizResult,
                        onClick = { currentScreen = Screen.Home },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                        label = { Text("Study Hub") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary
                        )
                    )
                    NavigationBarItem(
                        selected = currentScreen is Screen.DailyChallenge,
                        onClick = { currentScreen = Screen.DailyChallenge },
                        icon = { Icon(Icons.Default.Timer, contentDescription = "Daily Challenge") },
                        label = { Text("Daily Challenge") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.secondary,
                            selectedTextColor = MaterialTheme.colorScheme.secondary
                        )
                    )
                    NavigationBarItem(
                        selected = currentScreen is Screen.AdminAuth || currentScreen is Screen.AdminPanel,
                        onClick = {
                            val isAuth = viewModel.isAdminAuthenticated.value
                            currentScreen = if (isAuth) Screen.AdminPanel else Screen.AdminAuth
                        },
                        icon = { Icon(Icons.Default.AdminPanelSettings, contentDescription = "Admin") },
                        label = { Text("Admin Panel") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.tertiary,
                            selectedTextColor = MaterialTheme.colorScheme.tertiary
                        )
                    )
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                // Top AdSense Banner Box
                AdBox(
                    htmlCode = topAdCode,
                    placeholderText = "AdSense Top Banner - Premium Placement",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )

                // Sync status banner if syncing in background
                AnimatedVisibility(
                    visible = isSyncing,
                    enter = slideInVertically() + fadeIn(),
                    exit = slideOutVertically() + fadeOut()
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = syncStatusText,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }

                // Main screen content with transitions
                Box(modifier = Modifier.weight(1f)) {
                    when (currentScreen) {
                        is Screen.Home -> HomeScreen(
                            viewModel = viewModel,
                            allDocuments = allDocuments,
                            allQuestions = allQuestions,
                            onNavigateToDoc = { docId -> currentScreen = Screen.DocumentView(docId) },
                            onStartQuiz = { questions ->
                                viewModel.startQuiz(questions)
                                currentScreen = Screen.ActiveQuiz
                            }
                        )
                        is Screen.DailyChallenge -> DailyChallengeScreen(
                            viewModel = viewModel,
                            dailyCountdown = dailyCountdown,
                            dailyLeaderboard = dailyLeaderboard,
                            allQuestions = allQuestions,
                            onStartDailyChallenge = { questions ->
                                viewModel.startQuiz(questions, isDaily = true)
                                currentScreen = Screen.ActiveQuiz
                            }
                        )
                        is Screen.AdminAuth -> AdminAuthScreen(
                            viewModel = viewModel,
                            onAuthenticated = { currentScreen = Screen.AdminPanel }
                        )
                        is Screen.AdminPanel -> AdminPanelScreen(
                            viewModel = viewModel,
                            allQuestions = allQuestions,
                            allDocuments = allDocuments,
                            onLogout = { currentScreen = Screen.Home }
                        )
                        is Screen.DocumentView -> {
                            val docId = (currentScreen as Screen.DocumentView).docId
                            val document = allDocuments.find { it.id == docId }
                            DocumentViewScreen(
                                document = document,
                                onBack = { currentScreen = Screen.Home }
                            )
                        }
                        is Screen.ActiveQuiz -> ActiveQuizScreen(
                            viewModel = viewModel,
                            onQuizFinished = { currentScreen = Screen.QuizResult }
                        )
                        is Screen.QuizResult -> QuizResultScreen(
                            viewModel = viewModel,
                            onClose = { currentScreen = Screen.Home }
                        )
                    }
                }

                // Bottom AdSense Banner Box
                AdBox(
                    htmlCode = bottomAdCode,
                    placeholderText = "AdSense Bottom Banner - Footer Monetization",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
        }
    }
}

// --- SUB-SCREEN: HOME ---
@Composable
fun HomeScreen(
    viewModel: EduPrepViewModel,
    allDocuments: List<StudyDocument>,
    allQuestions: List<QuizQuestion>,
    onNavigateToDoc: (Long) -> Unit,
    onStartQuiz: (List<QuizQuestion>) -> Unit
) {
    var selectedSubjectTab by remember { mutableStateOf("Academic") } // Academic or Competitive
    
    // Group documents
    val examSpecificA = allDocuments.filter { it.docType == "Exam Specific A" }
    val examSpecificB = allDocuments.filter { it.docType == "Exam Specific B" }
    val formulaSheets = allDocuments.filter { it.docType == "Formula Sheets" }

    // Group subjects from questions based on selected tab type
    val filteredQuestions = allQuestions.filter {
        it.examType.equals(selectedSubjectTab, ignoreCase = true) && !it.isDailyChallenge
    }
    val subjects = filteredQuestions.map { it.subject }.distinct()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Image Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_banner_1783154218509),
                    contentDescription = "EduPrep Banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Prepare Smart, Score High",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Access syllabus, formula sheets, & standard mock tests instantly",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // --- SECTION: TWO EXAM BUTTON PORTALS ---
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "🎯 Dedicated Exam Portals",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Exam Button A Portal
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(115.dp)
                            .testTag("exam_portal_a_card")
                            .clickable {
                                // Find any document for Exam A or launch general search
                            },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Icon(
                                imageVector = Icons.Default.Campaign,
                                contentDescription = "Exam A",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(28.dp)
                            )
                            Column {
                                Text(
                                    text = "UPSC CSE Portal",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "${examSpecificA.size} reference materials",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }

                    // Exam Button B Portal
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(115.dp)
                            .testTag("exam_portal_b_card")
                            .clickable {
                                // Find any document for Exam B
                            },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Icon(
                                imageVector = Icons.Default.Assignment,
                                contentDescription = "Exam B",
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(28.dp)
                            )
                            Column {
                                Text(
                                    text = "CS / GATE Portal",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = "${examSpecificB.size} strategy guides",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- SPECIFIC EXAM DOCUMENTS LISTS ---
        if (examSpecificA.isNotEmpty() || examSpecificB.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "📚 Exam Prep Guides",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // Exam Specific A
                        if (examSpecificA.isNotEmpty()) {
                            Text(
                                text = "UPSC Prelims & Mains Materials",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            examSpecificA.forEach { doc ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onNavigateToDoc(doc.id) }
                                        .padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Book, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = doc.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        // Exam Specific B
                        if (examSpecificB.isNotEmpty()) {
                            Text(
                                text = "GATE & Competitive Syllabus",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold
                            )
                            examSpecificB.forEach { doc ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onNavigateToDoc(doc.id) }
                                        .padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = doc.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- SECTION: FORMULA SHEETS & CHART SHIELDS ---
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "📐 Quick Formula Charts",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (formulaSheets.isEmpty()) {
                    Text(
                        text = "No formula charts uploaded yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        formulaSheets.forEach { doc ->
                            Card(
                                modifier = Modifier
                                    .width(220.dp)
                                    .clickable { onNavigateToDoc(doc.id) },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Icon(
                                        imageVector = Icons.Default.Campaign,
                                        contentDescription = "Formulas",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = doc.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = doc.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        modifier = Modifier.height(32.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Open Formula Chart →",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- SECTION: QUIZ BY SUBJECTS ---
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "📝 Subject Mock Quizzes",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    // Academic vs Competitive toggles
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        listOf("Academic", "Competitive").forEach { tab ->
                            Text(
                                text = tab,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedSubjectTab == tab) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selectedSubjectTab == tab) MaterialTheme.colorScheme.primary else Color.Transparent)
                                    .clickable { selectedSubjectTab = tab }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                if (subjects.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No quizzes found for $selectedSubjectTab. Use Admin Panel to upload some!",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        subjects.forEach { subjectName ->
                            val questionsForSubject = filteredQuestions.filter { it.subject == subjectName }
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = subjectName,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${questionsForSubject.size} High-Yield MCQs Available",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Button(
                                        onClick = { onStartQuiz(questionsForSubject) },
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("Solve")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

// --- SUB-SCREEN: DAILY CHALLENGE ---
@Composable
fun DailyChallengeScreen(
    viewModel: EduPrepViewModel,
    dailyCountdown: String,
    dailyLeaderboard: List<LeaderboardEntry>,
    allQuestions: List<QuizQuestion>,
    onStartDailyChallenge: (List<QuizQuestion>) -> Unit
) {
    val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    val todayDailyQuestions = allQuestions.filter { it.isDailyChallenge && it.dateString == todayStr }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Countdown banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "🔥 DAILY CHALLENGE",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.5.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "A fresh, highly-curated set of 3 questions resets daily. Compete globally with peers!",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Timer Countdown Box
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(30.dp))
                            .background(MaterialTheme.colorScheme.background)
                            .border(1.dp, MaterialTheme.colorScheme.secondary, RoundedCornerShape(30.dp))
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = "Timer",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = dailyCountdown,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    Text(
                        text = "Time remaining until next challenge resets",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    if (todayDailyQuestions.isEmpty()) {
                        Text(
                            text = "Admin hasn't uploaded today's challenge questions yet. Practice questions loaded instead!",
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                        Button(
                            onClick = {
                                val fallbacks = allQuestions.filter { !it.isDailyChallenge }.take(3)
                                onStartDailyChallenge(fallbacks)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                        ) {
                            Text("Launch Practice Challenge")
                        }
                    } else {
                        Button(
                            onClick = { onStartDailyChallenge(todayDailyQuestions) },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text(
                                "Start Today's Challenge (${todayDailyQuestions.size} Qs)",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Leaderboard title
        item {
            Text(
                text = "🏆 Student Leaderboard (Today)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        // Leaderboard List
        if (dailyLeaderboard.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Be the first to finish today's challenge and top the chart!",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(dailyLeaderboard.sortedByDescending { it.score }) { entry ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val idx = dailyLeaderboard.indexOf(entry)
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when (idx) {
                                            0 -> Color(0xFFFBBF24) // Gold
                                            1 -> Color(0xFF94A3B8) // Silver
                                            2 -> Color(0xFFD97706) // Bronze
                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = (idx + 1).toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (idx < 3) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = entry.studentName,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${entry.score} / 3 Correct",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Solved in ${entry.timeTakenSeconds}s",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

// --- SUB-SCREEN: ADMIN PASSWORD CHECK ---
@Composable
fun AdminAuthScreen(
    viewModel: EduPrepViewModel,
    onAuthenticated: () -> Unit
) {
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    val authError by viewModel.adminAuthError.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Lock",
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = "Admin Panel Authentication",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Authorized educators only. Default password is 'admin123'. Please enter to proceed.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Admin Password") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_password_input"),
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        val image = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(imageVector = image, contentDescription = null)
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )

                if (authError != null) {
                    Text(
                        text = authError ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = {
                        val success = viewModel.authenticateAdmin(password)
                        if (success) {
                            onAuthenticated()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_login_button")
                ) {
                    Text("Authenticate")
                }
            }
        }
    }
}

// --- SUB-SCREEN: ADMIN DASHBOARD PANEL ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    viewModel: EduPrepViewModel,
    allQuestions: List<QuizQuestion>,
    allDocuments: List<StudyDocument>,
    onLogout: () -> Unit
) {
    var activeAdminTab by remember { mutableStateOf(0) } // 0 = Questions, 1 = Documents, 2 = Settings
    val scrollState = rememberScrollState()

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = activeAdminTab) {
            Tab(selected = activeAdminTab == 0, onClick = { activeAdminTab = 0 }) {
                Box(modifier = Modifier.padding(12.dp)) { Text("MCQs", fontWeight = FontWeight.Bold) }
            }
            Tab(selected = activeAdminTab == 1, onClick = { activeAdminTab = 1 }) {
                Box(modifier = Modifier.padding(12.dp)) { Text("Documents", fontWeight = FontWeight.Bold) }
            }
            Tab(selected = activeAdminTab == 2, onClick = { activeAdminTab = 2 }) {
                Box(modifier = Modifier.padding(12.dp)) { Text("Settings", fontWeight = FontWeight.Bold) }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🔒 Secured Admin Console",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Button(
                    onClick = {
                        viewModel.logoutAdmin()
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text("Logout")
                }
            }

            when (activeAdminTab) {
                0 -> MCQManagerView(viewModel, allQuestions)
                1 -> DocumentManagerView(viewModel, allDocuments)
                2 -> SystemSettingsView(viewModel)
            }
        }
    }
}

// --- ADMIN TAB: MCQ MANAGER ---
@Composable
fun MCQManagerView(viewModel: EduPrepViewModel, allQuestions: List<QuizQuestion>) {
    var subject by remember { mutableStateOf("") }
    var questionText by remember { mutableStateOf("") }
    var optA by remember { mutableStateOf("") }
    var optB by remember { mutableStateOf("") }
    var optC by remember { mutableStateOf("") }
    var optD by remember { mutableStateOf("") }
    var correctOption by remember { mutableStateOf(1) }
    var examType by remember { mutableStateOf("Academic") } // Academic or Competitive
    var isDailyChallenge by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Add New Multiple Choice Question",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = subject,
                onValueChange = { subject = it },
                label = { Text("Subject (e.g. Physics, History)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = questionText,
                onValueChange = { questionText = it },
                label = { Text("Question Text") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            OutlinedTextField(
                value = optA,
                onValueChange = { optA = it },
                label = { Text("Option A") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = optB,
                onValueChange = { optB = it },
                label = { Text("Option B") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = optC,
                onValueChange = { optC = it },
                label = { Text("Option C") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = optD,
                onValueChange = { optD = it },
                label = { Text("Option D") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Text("Correct Option:", style = MaterialTheme.typography.labelMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(1, 2, 3, 4).forEach { num ->
                    val label = if (num == 1) "A" else if (num == 2) "B" else if (num == 3) "C" else "D"
                    FilterChip(
                        selected = correctOption == num,
                        onClick = { correctOption = num },
                        label = { Text("Option $label") }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Exam Type:", style = MaterialTheme.typography.labelMedium)
                listOf("Academic", "Competitive").forEach { type ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { examType = type }
                    ) {
                        RadioButton(selected = examType == type, onClick = { examType = type })
                        Text(type, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isDailyChallenge = !isDailyChallenge }
            ) {
                Checkbox(checked = isDailyChallenge, onCheckedChange = { isDailyChallenge = it })
                Text("Make part of Today's Daily Challenge", style = MaterialTheme.typography.bodyMedium)
            }

            Button(
                onClick = {
                    if (subject.isNotBlank() && questionText.isNotBlank() && optA.isNotBlank() && optB.isNotBlank()) {
                        viewModel.addNewQuestion(
                            subject = subject,
                            questionText = questionText,
                            optionA = optA,
                            optionB = optB,
                            optionC = optC.ifBlank { "N/A" },
                            optionD = optD.ifBlank { "N/A" },
                            correctOption = correctOption,
                            examType = examType,
                            isDaily = isDailyChallenge
                        )
                        questionText = ""
                        optA = ""
                        optB = ""
                        optC = ""
                        optD = ""
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Publish Question Globally 🚀")
            }
        }
    }

    Spacer(modifier = Modifier.height(10.dp))
    Text("Active Questions Library", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    allQuestions.forEach { q ->
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "[${q.subject}] - ${q.examType} ${if (q.isDailyChallenge) "(Daily Challenge)" else ""}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(text = q.questionText, style = MaterialTheme.typography.bodyMedium)
                }
                IconButton(onClick = { viewModel.deleteQuestion(q.id) }) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

// --- ADMIN TAB: DOCUMENT MANAGER ---
@Composable
fun DocumentManagerView(viewModel: EduPrepViewModel, allDocuments: List<StudyDocument>) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var docType by remember { mutableStateOf("Formula Sheets") }
    var contentText by remember { mutableStateOf("") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Upload Study Document / Syllabus",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Document Title") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Brief Description / Summary") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Text("Document Destination Category:", style = MaterialTheme.typography.labelMedium)
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                listOf("Exam Specific A", "Exam Specific B", "Formula Sheets").forEach { cat ->
                    FilterChip(
                        selected = docType == cat,
                        onClick = { docType = cat },
                        label = {
                            Text(
                                when (cat) {
                                    "Exam Specific A" -> "Exam Button A Portal"
                                    "Exam Specific B" -> "Exam Button B Portal"
                                    else -> "Formula Sheets Tab"
                                }
                            )
                        }
                    )
                }
            }

            OutlinedTextField(
                value = contentText,
                onValueChange = { contentText = it },
                label = { Text("Study Syllabus / Formula notes (Markdown supported)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 4
            )

            Button(
                onClick = {
                    if (title.isNotBlank() && contentText.isNotBlank()) {
                        viewModel.addNewDocument(title, description, docType, contentText)
                        title = ""
                        description = ""
                        contentText = ""
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Text("Publish Document to All Devices ☁️")
            }
        }
    }

    Spacer(modifier = Modifier.height(10.dp))
    Text("Active Document Library", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    allDocuments.forEach { doc ->
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "[${doc.docType}]",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(text = doc.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = { viewModel.deleteDocument(doc.id) }) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

// --- ADMIN TAB: SYSTEM SETTINGS & CONFIGS ---
@Composable
fun SystemSettingsView(viewModel: EduPrepViewModel) {
    val adminSettings by viewModel.adminSettings.collectAsStateWithLifecycle()
    var newPassword by remember { mutableStateOf("") }
    var topAdCode by remember { mutableStateOf(adminSettings?.adsenseCodeTop ?: "") }
    var bottomAdCode by remember { mutableStateOf(adminSettings?.adsenseCodeBottom ?: "") }

    LaunchedEffect(adminSettings) {
        adminSettings?.let {
            topAdCode = it.adsenseCodeTop
            bottomAdCode = it.adsenseCodeBottom
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Google AdSense Script Integration",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Paste standard JS script tags or HTML codes generated from your Google AdSense console. Real-time updates automatically deploy to users.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = topAdCode,
                onValueChange = { topAdCode = it },
                label = { Text("Top Banner AdSense HTML Code") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            OutlinedTextField(
                value = bottomAdCode,
                onValueChange = { bottomAdCode = it },
                label = { Text("Bottom Banner AdSense HTML Code") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Button(
                onClick = { viewModel.updateAdSenseCodes(topAdCode, bottomAdCode) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save & Deploy Script Tags 💵")
            }
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Change Administrator Password",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = newPassword,
                onValueChange = { newPassword = it },
                label = { Text("New Security Password") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Button(
                onClick = {
                    if (newPassword.isNotBlank()) {
                        viewModel.changeAdminPassword(newPassword)
                        newPassword = ""
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
            ) {
                Text("Update Password")
            }
        }
    }
}

// --- SUB-SCREEN: TEXTBOOK MARKDOWN READER ---
@Composable
fun DocumentViewScreen(
    document: StudyDocument?,
    onBack: () -> Unit
) {
    if (document == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Document not found.")
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = document.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Category: ${document.docType}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }

        HorizontalDivider()

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = document.description,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                        .padding(12.dp)
                )
            }

            val paragraphs = document.contentText.split("\n\n")
            items(paragraphs) { p ->
                val trimmed = p.trim()
                if (trimmed.startsWith("# ")) {
                    Text(
                        text = trimmed.removePrefix("# ").trim(),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                    )
                } else if (trimmed.startsWith("## ")) {
                    Text(
                        text = trimmed.removePrefix("## ").trim(),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                    )
                } else if (trimmed.startsWith("* ") || trimmed.startsWith("- ")) {
                    val items = trimmed.split("\n")
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items.forEach { listItem ->
                            val cleanItem = listItem.replaceFirst(Regex("^[*\\-]\\s*"), "")
                            Row(verticalAlignment = Alignment.Top) {
                                Text("• ", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text(cleanItem, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                } else {
                    Text(
                        text = trimmed,
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = 22.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            item { Spacer(modifier = Modifier.height(30.dp)) }
        }
    }
}

// --- SUB-SCREEN: MCQ ACTIVE QUIZ SOLVER ---
@Composable
fun ActiveQuizScreen(
    viewModel: EduPrepViewModel,
    onQuizFinished: () -> Unit
) {
    val questions by viewModel.quizQuestions.collectAsStateWithLifecycle()
    val currentIndex by viewModel.currentQuestionIndex.collectAsStateWithLifecycle()
    val selectedOption by viewModel.selectedOption.collectAsStateWithLifecycle()
    val timeTaken by viewModel.quizTimeTaken.collectAsStateWithLifecycle()

    if (questions.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No questions loaded in active quiz.")
        }
        return
    }

    val currentQuestion = questions[currentIndex]
    val totalQs = questions.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Question ${currentIndex + 1} of $totalQs",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            val mins = timeTaken / 60
            val secs = timeTaken % 60
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Timer, 
                    contentDescription = "Timer", 
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = String.format("%02d:%02d", mins, secs),
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        LinearProgressIndicator(
            progress = { (currentIndex + 1).toFloat() / totalQs.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape),
            color = MaterialTheme.colorScheme.primary
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = currentQuestion.subject,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = currentQuestion.questionText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 24.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                val options = listOf(
                    currentQuestion.optionA,
                    currentQuestion.optionB,
                    currentQuestion.optionC,
                    currentQuestion.optionD
                )

                options.forEachIndexed { idx, optText ->
                    val optionId = idx + 1
                    val isSelected = selectedOption == optionId
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.selectQuizOption(optionId) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.background
                        ),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            val bubbleLetter = when (optionId) {
                                1 -> "A"
                                2 -> "B"
                                3 -> "C"
                                else -> "D"
                            }
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = bubbleLetter,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(text = optText, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(
                onClick = { viewModel.prevQuestion() },
                enabled = currentIndex > 0,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Text("Previous")
            }

            Button(
                onClick = {
                    viewModel.nextQuestion()
                    if (currentIndex + 1 >= totalQs && selectedOption != null) {
                        onQuizFinished()
                    }
                },
                enabled = selectedOption != null,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(if (currentIndex + 1 < totalQs) "Next Question" else "Submit Quiz")
            }
        }
    }
}

// --- SUB-SCREEN: MCQ QUIZ RESULTS ---
@Composable
fun QuizResultScreen(
    viewModel: EduPrepViewModel,
    onClose: () -> Unit
) {
    val score by viewModel.quizScore.collectAsStateWithLifecycle()
    val questions by viewModel.quizQuestions.collectAsStateWithLifecycle()
    val timeTaken by viewModel.quizTimeTaken.collectAsStateWithLifecycle()
    val isDailyChallenge by viewModel.isDailyChallengeQuiz.collectAsStateWithLifecycle()

    var studentName by remember { mutableStateOf("") }
    var scoreSubmitted by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Leaderboard,
                    contentDescription = "Success",
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.tertiary
                )

                Text(
                    text = "Quiz Completed!",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "$score / ${questions.size}",
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Correct Solutions",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        HorizontalDivider()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Total Time Taken:", style = MaterialTheme.typography.bodyMedium)
                            Text("${timeTaken} seconds", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (isDailyChallenge) {
                    Text(
                        text = "🎉 Leaderboard updated! Your score has been posted with an anonymous student tag.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                } else if (!scoreSubmitted) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Want to submit your score to the active leader board?",
                            style = MaterialTheme.typography.labelMedium
                        )
                        OutlinedTextField(
                            value = studentName,
                            onValueChange = { studentName = it },
                            label = { Text("Enter Your Name") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Button(
                            onClick = {
                                if (studentName.isNotBlank()) {
                                    viewModel.submitLeaderboardScore(studentName)
                                    scoreSubmitted = true
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Submit Rank")
                        }
                    }
                } else {
                    Text(
                        text = "Your score has been successfully submitted to the global scoreboard!",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Button(
                    onClick = onClose,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Return to Hub")
                }
            }
        }
    }
}

// --- REUSABLE COMPONENT: ADSENSE AD BOX ---
@Composable
fun AdBox(
    htmlCode: String,
    modifier: Modifier = Modifier,
    placeholderText: String = "Sponsored Ad Banner"
) {
    if (htmlCode.isBlank()) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .height(65.dp),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Campaign,
                        contentDescription = "Ad",
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "SPONSOR AD PREVIEW",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = placeholderText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    } else {
        AndroidView(
            modifier = modifier
                .fillMaxWidth()
                .height(75.dp)
                .clip(RoundedCornerShape(12.dp)),
            factory = { context ->
                WebView(context).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    webViewClient = WebViewClient()
                    val styledHtml = """
                        <html>
                        <head>
                            <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
                            <style>
                                body {
                                    margin: 0;
                                    padding: 0;
                                    display: flex;
                                    justify-content: center;
                                    align-items: center;
                                    background-color: transparent;
                                    overflow: hidden;
                                }
                            </style>
                        </head>
                        <body>
                            $htmlCode
                        </body>
                        </html>
                    """.trimIndent()
                    loadDataWithBaseURL("https://google.com", styledHtml, "text/html", "UTF-8", null)
                }
            },
            update = { webView ->
                val styledHtml = """
                    <html>
                    <head>
                        <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
                        <style>
                            body {
                                margin: 0;
                                padding: 0;
                                display: flex;
                                justify-content: center;
                                align-items: center;
                                background-color: transparent;
                                overflow: hidden;
                            }
                        </style>
                    </head>
                    <body>
                        $htmlCode
                    </body>
                    </html>
                """.trimIndent()
                webView.loadDataWithBaseURL("https://google.com", styledHtml, "text/html", "UTF-8", null)
            }
        )
    }
}
