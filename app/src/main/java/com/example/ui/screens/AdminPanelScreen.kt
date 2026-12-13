package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BrandPhotosState
import com.example.data.model.StudentProfile
import com.example.data.model.StudySection
import com.example.data.syllabus.CbseSyllabus2026
import com.example.ui.components.BrandAvatar
import com.example.ui.components.PrismAccentBar
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.PrismGold
import com.example.ui.theme.PrismGreen
import com.example.ui.theme.PrismOrange
import com.example.ui.theme.PrismRed
import com.example.util.BrandPhotoManager
import kotlinx.coroutines.launch

private const val ADMIN_ACCESS_PASSWORD = "Mom"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    students: List<StudentProfile>,
    cloudStatus: String?,
    brandPhotos: BrandPhotosState,
    onRefreshStudents: () -> Unit,
    onUpdateFounderPhoto: (String) -> Unit,
    onUpdateCoFounderPhoto: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var isUnlocked by rememberSaveable { mutableStateOf(false) }
    var passwordInput by rememberSaveable { mutableStateOf("") }
    var showPassword by rememberSaveable { mutableStateOf(false) }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    // Zero-permission Android Photo Pickers for Founder & Co-Founder photos
    val founderPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val savedPath = BrandPhotoManager.savePickedPhotoToInternalStorage(context, uri, "founder")
            if (savedPath != null) {
                onUpdateFounderPhoto(savedPath)
                scope.launch { snackbarHostState.showSnackbar("Founder (Ramji) photo updated!") }
            }
        }
    }

    val coFounderPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val savedPath = BrandPhotoManager.savePickedPhotoToInternalStorage(context, uri, "cofounder")
            if (savedPath != null) {
                onUpdateCoFounderPhoto(savedPath)
                scope.launch { snackbarHostState.showSnackbar("Co-Founder (Rajat) photo updated!") }
            }
        }
    }

    LaunchedEffect(isUnlocked) {
        if (isUnlocked) onRefreshStudents()
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "Admin Panel",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "NCERT Solution + Advanced • Powered by Ramji",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF93C5FD)
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("admin_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    },
                    actions = {
                        if (isUnlocked) {
                            IconButton(
                                onClick = onRefreshStudents,
                                modifier = Modifier.testTag("admin_refresh_button")
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh Records")
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = DeepNavy,
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White,
                        actionIconContentColor = Color.White
                    )
                )
                PrismAccentBar(height = 3.dp)
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (!isUnlocked) {
                // Admin Password Lock Gate (Password: Mom)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 460.dp)
                        .align(Alignment.Center)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = DeepNavy.copy(alpha = 0.1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AdminPanelSettings,
                            contentDescription = "Admin Lock",
                            tint = DeepNavy,
                            modifier = Modifier.padding(20.dp).size(48.dp)
                        )
                    }

                    Text(
                        text = "Admin Access Required",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Enter the Admin Panel password to inspect student registrations and manage Founder & Co-Founder photos.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = {
                            passwordInput = it
                            errorMessage = null
                        },
                        label = { Text("Admin Password") },
                        leadingIcon = { Icon(Icons.Rounded.Key, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = "Toggle password"
                                )
                            }
                        },
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        isError = errorMessage != null,
                        supportingText = {
                            if (errorMessage != null) {
                                Text(errorMessage!!, color = PrismRed)
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_password_input")
                    )

                    Button(
                        onClick = {
                            if (passwordInput == ADMIN_ACCESS_PASSWORD) {
                                isUnlocked = true
                                errorMessage = null
                            } else {
                                errorMessage = "Incorrect Admin Password. Please try again."
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepNavy),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("admin_unlock_button")
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Unlock Admin Panel", fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                // Unlocked Admin Dashboard
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp)
                        .align(Alignment.TopCenter)
                ) {
                    TabRow(selectedTabIndex = selectedTab) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            text = { Text("Students (${students.size})") },
                            icon = { Icon(Icons.Rounded.People, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            modifier = Modifier.testTag("admin_tab_students")
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            text = { Text("Photos") },
                            icon = { Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            modifier = Modifier.testTag("admin_tab_photos")
                        )
                        Tab(
                            selected = selectedTab == 2,
                            onClick = { selectedTab = 2 },
                            text = { Text("Syllabus") },
                            icon = { Icon(Icons.Rounded.Book, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            modifier = Modifier.testTag("admin_tab_syllabus")
                        )
                    }

                    when (selectedTab) {
                        0 -> {
                            val filtered = remember(students, searchQuery) {
                                if (searchQuery.isBlank()) students
                                else students.filter {
                                    it.fullName.contains(searchQuery, ignoreCase = true) ||
                                        it.section.contains(searchQuery, ignoreCase = true) ||
                                        it.googleEmail.contains(searchQuery, ignoreCase = true) ||
                                        it.phoneNumber.contains(searchQuery, ignoreCase = true)
                                }
                            }
                            Column(modifier = Modifier.fillMaxSize()) {
                                if (!cloudStatus.isNullOrBlank()) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = cloudStatus,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = DeepNavy,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    placeholder = { Text("Search name, section, phone, Google ID...") },
                                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp)
                                        .testTag("admin_student_search")
                                )

                                if (filtered.isEmpty()) {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "No registered students yet.",
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                } else {
                                    LazyColumn(
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        items(filtered, key = { it.userId.ifBlank { it.googleEmail } }) { student ->
                                            val sec = StudySection.fromLabel(student.section)
                                            Card(
                                                shape = RoundedCornerShape(18.dp),
                                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                                border = BorderStroke(1.dp, sec.accentColor.copy(alpha = 0.35f))
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(14.dp),
                                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = student.fullName.ifBlank { "Student" },
                                                            style = MaterialTheme.typography.titleMedium,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                        Surface(
                                                            shape = RoundedCornerShape(50),
                                                            color = sec.accentColor.copy(alpha = 0.14f)
                                                        ) {
                                                            Text(
                                                                text = "${student.studentClass} • ${sec.label}",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = sec.accentColor,
                                                                fontWeight = FontWeight.Bold,
                                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                            )
                                                        }
                                                    }
                                                    Text(
                                                        text = "Google ID: ${student.googleEmail}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Text(
                                                        text = "Phone: ${student.phoneNumber} (${if (student.phoneVerified) "OTP Verified" else "Pending"})",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                    Text(
                                                        text = "Saved Password: ${student.studyPin}",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = PrismOrange,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                }
                                            }
                                        }
                                        item { Spacer(Modifier.height(16.dp)) }
                                    }
                                }
                            }
                        }

                        1 -> {
                            // Photo Management Tab (Change / Remove / Reset Founder & Co-Founder photos)
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                PhotoAdminCard(
                                    roleTitle = "Founder of this App",
                                    personName = "Ramji",
                                    photoState = brandPhotos.founderPhotoState,
                                    defaultDrawable = R.drawable.img_founder_ramji_1796830451766,
                                    initials = "RJ",
                                    ringColors = listOf(PrismRed, PrismOrange, PrismGold, ElectricBlue),
                                    onPickPhoto = {
                                        founderPhotoPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    onRemovePhoto = {
                                        BrandPhotoManager.deleteCustomPhotosForRole(context, "founder")
                                        onUpdateFounderPhoto(BrandPhotosState.REMOVED_PHOTO)
                                        scope.launch { snackbarHostState.showSnackbar("Founder photo removed.") }
                                    },
                                    onResetDefault = {
                                        BrandPhotoManager.deleteCustomPhotosForRole(context, "founder")
                                        onUpdateFounderPhoto(BrandPhotosState.DEFAULT_PHOTO)
                                        scope.launch { snackbarHostState.showSnackbar("Founder photo reset to default.") }
                                    },
                                    testTagPrefix = "founder"
                                )

                                PhotoAdminCard(
                                    roleTitle = "Co-Founder of this App",
                                    personName = "Rajat",
                                    photoState = brandPhotos.coFounderPhotoState,
                                    defaultDrawable = R.drawable.img_cofounder_rajat_1796830452244,
                                    initials = "RJ",
                                    ringColors = listOf(PrismGreen, ElectricBlue, PrismOrange, DeepNavy),
                                    onPickPhoto = {
                                        coFounderPhotoPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    onRemovePhoto = {
                                        BrandPhotoManager.deleteCustomPhotosForRole(context, "cofounder")
                                        onUpdateCoFounderPhoto(BrandPhotosState.REMOVED_PHOTO)
                                        scope.launch { snackbarHostState.showSnackbar("Co-Founder photo removed.") }
                                    },
                                    onResetDefault = {
                                        BrandPhotoManager.deleteCustomPhotosForRole(context, "cofounder")
                                        onUpdateCoFounderPhoto(BrandPhotosState.DEFAULT_PHOTO)
                                        scope.launch { snackbarHostState.showSnackbar("Co-Founder photo reset to default.") }
                                    },
                                    testTagPrefix = "cofounder"
                                )
                            }
                        }

                        else -> {
                            // CBSE 2026-27 Master Syllabus Summary
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                item {
                                    Card(
                                        shape = RoundedCornerShape(18.dp),
                                        colors = CardDefaults.cardColors(containerColor = DeepNavy)
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Text(
                                                text = "Active Syllabus: CBSE 2026–27",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = "NCF-SE 2023 Aligned Master Curriculum loaded for Class 9 (${CbseSyllabus2026.class9Subjects.size} Subjects, ${CbseSyllabus2026.class9Subjects.sumOf { it.chapters.size }} Chapters/Units). Class 10 scheduled unlock: 05/03/2027.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color(0xFFDBEAFE)
                                            )
                                        }
                                    }
                                }
                                items(CbseSyllabus2026.class9Subjects) { subj ->
                                    Card(
                                        shape = RoundedCornerShape(14.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        border = BorderStroke(1.dp, subj.accentColor.copy(alpha = 0.35f))
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = subj.name,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "${subj.code} • ${subj.marksSplit}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = subj.accentColor.copy(alpha = 0.14f)
                                            ) {
                                                Text(
                                                    text = "${subj.chapters.size} Ch.",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = subj.accentColor,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PhotoAdminCard(
    roleTitle: String,
    personName: String,
    photoState: String,
    defaultDrawable: Int,
    initials: String,
    ringColors: List<Color>,
    onPickPhoto: () -> Unit,
    onRemovePhoto: () -> Unit,
    onResetDefault: () -> Unit,
    testTagPrefix: String
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BrandAvatar(
                photoState = photoState,
                defaultDrawableRes = defaultDrawable,
                initials = initials,
                contentDescription = "$roleTitle $personName",
                ringColors = ringColors,
                size = 118.dp
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = roleTitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = personName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onPickPhoto,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_change_${testTagPrefix}_photo")
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Change Photo")
                }
                OutlinedButton(
                    onClick = onRemovePhoto,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, PrismRed),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PrismRed),
                    modifier = Modifier.testTag("admin_remove_${testTagPrefix}_photo")
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove Photo", modifier = Modifier.size(18.dp))
                }
                OutlinedButton(
                    onClick = onResetDefault,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("admin_reset_${testTagPrefix}_photo")
                ) {
                    Icon(Icons.Rounded.Restore, contentDescription = "Reset Default", modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
