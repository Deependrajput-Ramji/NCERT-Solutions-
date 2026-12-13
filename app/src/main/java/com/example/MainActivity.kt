package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.local.AppLocalDatabase
import com.example.data.local.AppPreferencesStore
import com.example.data.model.BrandPhotosState
import com.example.data.model.StudentProfile
import com.example.data.repository.FirestoreRepository
import com.example.data.repository.GeminiStudyRepository
import com.example.data.syllabus.CbseSyllabus2026
import com.example.firebase.attemptAutoSignIn
import com.example.firebase.authStateFlow
import com.example.firebase.configureAppCheck
import com.example.firebase.signOutFromApp
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AppIntroFlowScreen
import com.example.ui.screens.ChapterStudyHubScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.OfflineLibraryScreen
import com.example.ui.screens.PaperGeneratorScreen
import com.example.ui.screens.RegistrationScreen
import com.example.ui.screens.SubjectChaptersScreen
import com.example.ui.theme.NcertAdvancedTheme
import com.example.ui.viewmodel.SessionViewModel
import com.example.ui.viewmodel.StudyViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1 (MANDATORY): Configure Firebase App Check with launch intent before any UI or ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            NcertAdvancedTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NcertAdvancedAppRoot()
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        configureAppCheck(this, intent)
    }
}

@Composable
private fun NcertAdvancedAppRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val sessionViewModel: SessionViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = AppLocalDatabase.getInstance(app)
                SessionViewModel(
                    firestoreRepository = FirestoreRepository(app),
                    localStudentDao = db.localStudentDao(),
                    prefsStore = AppPreferencesStore(app)
                )
            }
        }
    )

    val currentUser by Firebase.auth.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)
    val activeProfile by sessionViewModel.activeProfile.collectAsStateWithLifecycle()
    val isCheckingProfile by sessionViewModel.isCheckingProfile.collectAsStateWithLifecycle()
    val submitState by sessionViewModel.submitState.collectAsStateWithLifecycle()
    val brandPhotos by sessionViewModel.brandPhotos.collectAsStateWithLifecycle()
    val explicitlyLoggedOut by sessionViewModel.explicitlyLoggedOut.collectAsStateWithLifecycle()
    val adminStudents by sessionViewModel.adminStudents.collectAsStateWithLifecycle()
    val adminCloudStatus by sessionViewModel.adminCloudStatus.collectAsStateWithLifecycle()

    var hasFinishedIntro by rememberSaveable { mutableStateOf(false) }
    var showAdminPanel by rememberSaveable { mutableStateOf(false) }

    // Silent auto-sign-in ONLY if user didn't explicitly log out
    LaunchedEffect(explicitlyLoggedOut) {
        if (!explicitlyLoggedOut && Firebase.auth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { user -> sessionViewModel.loadProfileForUser(user.uid) },
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    // Load registered student profile whenever Firebase Auth user changes
    LaunchedEffect(currentUser?.uid) {
        val uid = currentUser?.uid
        if (!uid.isNullOrBlank()) {
            sessionViewModel.loadProfileForUser(uid)
        }
    }

    when {
        showAdminPanel -> {
            AdminPanelScreen(
                students = adminStudents,
                cloudStatus = adminCloudStatus,
                brandPhotos = brandPhotos,
                onRefreshStudents = { sessionViewModel.refreshAdminDirectory() },
                onUpdateFounderPhoto = { sessionViewModel.updateFounderPhoto(it) },
                onUpdateCoFounderPhoto = { sessionViewModel.updateCoFounderPhoto(it) },
                onBack = { showAdminPanel = false }
            )
        }

        // Authenticated AND Registered -> Enter Persistent Dashboard (stays logged in across restarts until explicit Log Out)
        currentUser != null && activeProfile != null -> {
            val uid = currentUser!!.uid
            key(uid) {
                AuthenticatedStudentShell(
                    currentUserId = uid,
                    profile = activeProfile!!,
                    brandPhotos = brandPhotos,
                    onOpenAdminPanel = { showAdminPanel = true },
                    onLogout = {
                        signOutFromApp(
                            credentialManager = credentialManager,
                            scope = scope,
                            onBeforeSignOut = {
                                sessionViewModel.markLoggedOut()
                                hasFinishedIntro = false
                            }
                        )
                    }
                )
            }
        }

        // Checking cloud/local registration after sign-in
        currentUser != null && isCheckingProfile -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Restoring your registered profile...",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        // First launch / logged out: 3-page App Info Intro (Founder Ramji -> Co-Founder Rajat -> Team Members -> Start)
        !hasFinishedIntro && currentUser == null -> {
            AppIntroFlowScreen(
                brandPhotos = brandPhotos,
                isStandaloneInfoMode = false,
                onFinishToRegistration = { hasFinishedIntro = true },
                onOpenAdminPanel = { showAdminPanel = true }
            )
        }

        // Mandatory Registration Gate (no user can reach Dashboard without registering!)
        else -> {
            RegistrationScreen(
                currentUser = currentUser,
                submitState = submitState,
                onGoogleAuthenticated = { user ->
                    sessionViewModel.loadProfileForUser(user.uid)
                },
                onSubmitRegistration = { profile ->
                    sessionViewModel.submitRegistration(profile) {
                        hasFinishedIntro = true
                    }
                },
                onOpenAdminPanel = { showAdminPanel = true }
            )
        }
    }
}

@Composable
private fun AuthenticatedStudentShell(
    currentUserId: String,
    profile: StudentProfile,
    brandPhotos: BrandPhotosState,
    onOpenAdminPanel: () -> Unit,
    onLogout: () -> Unit
) {
    val studyViewModel: StudyViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val localDb = AppLocalDatabase.getInstance(app)
                StudyViewModel(
                    currentUserId = currentUserId,
                    geminiRepo = GeminiStudyRepository(),
                    firestoreRepo = FirestoreRepository(app),
                    offlineDao = localDb.offlineMaterialDao()
                )
            }
        }
    )

    val offlineMaterials by studyViewModel.offlineMaterials.collectAsStateWithLifecycle()
    val solutionState by studyViewModel.solutionState.collectAsStateWithLifecycle()
    val notesState by studyViewModel.notesState.collectAsStateWithLifecycle()
    val videoGuideState by studyViewModel.videoGuideState.collectAsStateWithLifecycle()
    val paperState by studyViewModel.paperState.collectAsStateWithLifecycle()

    // Bottom tabs: 0 = Study Dashboard, 1 = Paper AI, 2 = Offline Library, 3 = App Info & Team
    var activeBottomTab by rememberSaveable { mutableIntStateOf(0) }
    var selectedSubjectId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedChapterId by rememberSaveable { mutableStateOf<String?>(null) }
    var paperPreselectedSubjectId by rememberSaveable { mutableStateOf<String?>(null) }
    var paperPreselectedChapterId by rememberSaveable { mutableStateOf<String?>(null) }

    when {
        // Chapter Hub Screen
        selectedSubjectId != null && selectedChapterId != null -> {
            val (subject, chapter) = CbseSyllabus2026.findChapter(selectedSubjectId!!, selectedChapterId!!)
            ChapterStudyHubScreen(
                subject = subject,
                chapter = chapter,
                solutionState = solutionState,
                notesState = notesState,
                videoGuideState = videoGuideState,
                onGenerateSolution = { provider ->
                    studyViewModel.generateSolution(subject, chapter, provider)
                },
                onGenerateNotes = {
                    studyViewModel.generateNotes(subject, chapter)
                },
                onGenerateVideoRoadmap = {
                    studyViewModel.generateVideoRoadmap(subject, chapter)
                },
                onLaunchPaperGenerator = {
                    paperPreselectedSubjectId = subject.id
                    paperPreselectedChapterId = chapter.id
                    selectedChapterId = null
                    selectedSubjectId = null
                    activeBottomTab = 1
                },
                onBack = {
                    studyViewModel.resetChapterStates()
                    selectedChapterId = null
                }
            )
        }

        // Subject Chapter List Screen
        selectedSubjectId != null -> {
            val subject = CbseSyllabus2026.findSubjectById(selectedSubjectId!!)
            SubjectChaptersScreen(
                subject = subject,
                onSelectChapter = { ch ->
                    studyViewModel.resetChapterStates()
                    selectedChapterId = ch.id
                },
                onGeneratePaperForSubject = {
                    paperPreselectedSubjectId = subject.id
                    paperPreselectedChapterId = null
                    selectedSubjectId = null
                    activeBottomTab = 1
                },
                onBack = { selectedSubjectId = null }
            )
        }

        // Standalone App Info / Team view from tab 3
        activeBottomTab == 3 -> {
            AppIntroFlowScreen(
                brandPhotos = brandPhotos,
                isStandaloneInfoMode = true,
                onFinishToRegistration = { activeBottomTab = 0 },
                onOpenAdminPanel = onOpenAdminPanel,
                onCloseStandalone = { activeBottomTab = 0 }
            )
        }

        // Main 3-tab Scaffold (Dashboard, Paper Generator, Offline Library)
        else -> {
            Scaffold(
                bottomBar = {
                    NavigationBar {
                        NavigationBarItem(
                            selected = activeBottomTab == 0,
                            onClick = { activeBottomTab = 0 },
                            icon = { Icon(Icons.Rounded.Home, contentDescription = "Study") },
                            label = { Text("Study") },
                            modifier = Modifier.testTag("nav_study_tab")
                        )
                        NavigationBarItem(
                            selected = activeBottomTab == 1,
                            onClick = { activeBottomTab = 1 },
                            icon = { Icon(Icons.Rounded.Description, contentDescription = "Paper AI") },
                            label = { Text("Paper AI") },
                            modifier = Modifier.testTag("nav_paper_tab")
                        )
                        NavigationBarItem(
                            selected = activeBottomTab == 2,
                            onClick = { activeBottomTab = 2 },
                            icon = { Icon(Icons.Rounded.OfflinePin, contentDescription = "Offline") },
                            label = { Text("Offline") },
                            modifier = Modifier.testTag("nav_offline_tab")
                        )
                        NavigationBarItem(
                            selected = activeBottomTab == 3,
                            onClick = { activeBottomTab = 3 },
                            icon = { Icon(Icons.Rounded.Groups, contentDescription = "Team") },
                            label = { Text("Team") },
                            modifier = Modifier.testTag("nav_team_tab")
                        )
                    }
                }
            ) { innerPadding ->
                when (activeBottomTab) {
                    0 -> DashboardScreen(
                        profile = profile,
                        offlineCount = offlineMaterials.size,
                        onSelectSubject = { subj -> selectedSubjectId = subj.id },
                        onOpenPaperGenerator = { activeBottomTab = 1 },
                        onOpenOfflineLibrary = { activeBottomTab = 2 },
                        onOpenAppInfo = { activeBottomTab = 3 },
                        onOpenAdminPanel = onOpenAdminPanel,
                        onConfirmLogout = onLogout,
                        modifier = Modifier.padding(innerPadding)
                    )

                    1 -> PaperGeneratorScreen(
                        initialSubjectId = paperPreselectedSubjectId,
                        initialChapterId = paperPreselectedChapterId,
                        paperState = paperState,
                        onGeneratePaper = { subject, chapters, time, marks, types, lang, onReady ->
                            studyViewModel.generateQuestionPaper(
                                subject = subject,
                                chapters = chapters,
                                timeAllowed = time,
                                totalMarks = marks,
                                questionTypes = types,
                                language = lang,
                                onGeneratedReady = onReady
                            )
                        },
                        modifier = Modifier.padding(innerPadding)
                    )

                    else -> OfflineLibraryScreen(
                        materials = offlineMaterials,
                        onDeleteMaterial = { id -> studyViewModel.deleteOfflineMaterial(id) },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
