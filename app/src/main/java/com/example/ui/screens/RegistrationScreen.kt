package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.model.StudentProfile
import com.example.data.model.StudySection
import com.example.firebase.onGoogleSignInClicked
import com.example.ui.components.PrismAccentBar
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.PrismGreen
import com.example.ui.theme.PrismOrange
import com.example.ui.theme.PrismRed
import com.example.ui.viewmodel.RegistrationSubmitState
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RegistrationScreen(
    currentUser: FirebaseUser?,
    submitState: RegistrationSubmitState,
    onGoogleAuthenticated: (FirebaseUser) -> Unit,
    onSubmitRegistration: (StudentProfile) -> Unit,
    onOpenAdminPanel: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    var firstName by rememberSaveable { mutableStateOf("") }
    var lastName by rememberSaveable { mutableStateOf("") }
    var selectedClass by rememberSaveable { mutableStateOf("Class 9") }
    var selectedSection by rememberSaveable { mutableStateOf(StudySection.EARTH.label) }
    var phoneNumber by rememberSaveable { mutableStateOf("") }
    var generatedOtp by rememberSaveable { mutableStateOf<String?>(null) }
    var otpInput by rememberSaveable { mutableStateOf("") }
    var isOtpVerified by rememberSaveable { mutableStateOf(false) }
    var studyPassword by rememberSaveable { mutableStateOf("") }
    var showPassword by rememberSaveable { mutableStateOf(false) }
    var acceptedTerms by rememberSaveable { mutableStateOf(false) }
    var showTermsDialog by rememberSaveable { mutableStateOf(false) }
    var isGoogleSignInLoading by remember { mutableStateOf(false) }

    val googleEmail = currentUser?.email.orEmpty()

    // Pre-fill name hints from Google account if blank
    LaunchedEffect(currentUser?.uid) {
        val display = currentUser?.displayName?.trim().orEmpty()
        if (display.isNotEmpty() && firstName.isBlank() && lastName.isBlank()) {
            val parts = display.split(" ", limit = 2)
            firstName = parts.firstOrNull().orEmpty()
            lastName = parts.getOrNull(1).orEmpty()
        }
    }

    LaunchedEffect(submitState) {
        if (submitState is RegistrationSubmitState.Error) {
            snackbarHostState.showSnackbar(submitState.message)
        }
    }

    val isFormComplete = firstName.trim().isNotEmpty() &&
        lastName.trim().isNotEmpty() &&
        phoneNumber.filter { it.isDigit() }.length >= 10 &&
        isOtpVerified &&
        studyPassword.trim().length >= 4 &&
        currentUser != null &&
        googleEmail.isNotBlank() &&
        acceptedTerms

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "Student Registration",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Mandatory setup • NCERT Solution + Advanced",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = onOpenAdminPanel,
                            modifier = Modifier.testTag("reg_admin_panel_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AdminPanelSettings,
                                contentDescription = "Admin Panel"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = DeepNavy,
                        titleContentColor = Color.White,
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
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .align(Alignment.TopCenter)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Info Notice Banner
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = DeepNavy,
                            modifier = Modifier.size(26.dp)
                        )
                        Column {
                            Text(
                                text = "One-Time Permanent Registration",
                                style = MaterialTheme.typography.titleSmall,
                                color = DeepNavy,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Your account stays signed in even after closing the app until you tap Log Out.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // 1. Personal Details Card
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "1. Student Identity",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = firstName,
                                onValueChange = { firstName = it.take(60) },
                                label = { Text("First Name *") },
                                leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("reg_first_name_input"),
                                shape = RoundedCornerShape(12.dp)
                            )
                            OutlinedTextField(
                                value = lastName,
                                onValueChange = { lastName = it.take(60) },
                                label = { Text("Last Name *") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("reg_last_name_input"),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }

                        // Class Selection
                        Text(
                            text = "Select Class *",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf("Class 9", "Class 10").forEach { cls ->
                                val selected = selectedClass == cls
                                FilterChip(
                                    selected = selected,
                                    onClick = { selectedClass = cls },
                                    label = {
                                        Text(
                                            text = if (cls == "Class 9") "Class 9 (2026–27)" else "Class 10",
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.School,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = DeepNavy,
                                        selectedLabelColor = Color.White,
                                        selectedLeadingIconColor = Color.White
                                    ),
                                    modifier = Modifier.testTag("reg_class_${cls.replace(" ", "_").lowercase()}")
                                )
                            }
                        }

                        // 5 Sections: Earth, Water, Sky, Agni, Air
                        Text(
                            text = "Select Section (5 Elements) *",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StudySection.entries.forEach { section ->
                                val selected = selectedSection == section.label
                                val icon = when (section) {
                                    StudySection.EARTH -> Icons.Rounded.Public
                                    StudySection.WATER -> Icons.Rounded.WaterDrop
                                    StudySection.SKY -> Icons.Rounded.Cloud
                                    StudySection.AGNI -> Icons.Rounded.LocalFireDepartment
                                    StudySection.AIR -> Icons.Rounded.Air
                                }
                                FilterChip(
                                    selected = selected,
                                    onClick = { selectedSection = section.label },
                                    label = { Text(section.label, fontWeight = FontWeight.Bold) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = section.label,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = section.accentColor,
                                        selectedLabelColor = Color.White,
                                        selectedLeadingIconColor = Color.White
                                    ),
                                    modifier = Modifier.testTag("reg_section_${section.label.lowercase()}")
                                )
                            }
                        }
                    }
                }

                // 2. Phone & OTP + Password Card
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "2. Phone OTP & Account Password",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = phoneNumber,
                                onValueChange = { input ->
                                    val digits = input.filter { it.isDigit() }.take(10)
                                    if (digits != phoneNumber) {
                                        phoneNumber = digits
                                        isOtpVerified = false
                                    }
                                },
                                label = { Text("10-Digit Phone *") },
                                leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("reg_phone_input"),
                                shape = RoundedCornerShape(12.dp)
                            )

                            Button(
                                onClick = {
                                    if (phoneNumber.length == 10) {
                                        val code = Random.nextInt(100000, 999999).toString()
                                        generatedOtp = code
                                        otpInput = ""
                                        isOtpVerified = false
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Your Verification OTP is: $code")
                                        }
                                    } else {
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Enter a valid 10-digit phone number first.")
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PrismOrange),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(54.dp)
                                    .testTag("reg_send_otp_button")
                            ) {
                                Text(if (generatedOtp == null) "Send OTP" else "Resend")
                            }
                        }

                        AnimatedVisibility(visible = generatedOtp != null && !isOtpVerified) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = PrismOrange.copy(alpha = 0.12f)
                                ) {
                                    Text(
                                        text = "Verification Code Sent: ${generatedOtp.orEmpty()} (Enter below to verify)",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = PrismOrange,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = otpInput,
                                        onValueChange = { otpInput = it.filter { c -> c.isDigit() }.take(6) },
                                        label = { Text("Enter 6-Digit OTP") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("reg_otp_input"),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    Button(
                                        onClick = {
                                            if (otpInput == generatedOtp) {
                                                isOtpVerified = true
                                                scope.launch {
                                                    snackbarHostState.showSnackbar("Phone number verified!")
                                                }
                                            } else {
                                                scope.launch {
                                                    snackbarHostState.showSnackbar("Incorrect OTP. Please enter ${generatedOtp.orEmpty()}")
                                                }
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = PrismGreen),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .height(54.dp)
                                            .testTag("reg_verify_otp_button")
                                    ) {
                                        Text("Verify")
                                    }
                                }
                            }
                        }

                        if (isOtpVerified) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "OTP Verified",
                                    tint = PrismGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Phone number verified via OTP",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PrismGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Registration Password (saved with student record)
                        OutlinedTextField(
                            value = studyPassword,
                            onValueChange = { studyPassword = it.take(40) },
                            label = { Text("Create Password (min 4 chars) *") },
                            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = "Toggle password visibility"
                                    )
                                }
                            },
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reg_password_input"),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }

                // 3. Google ID Selector via Jetpack Credential Manager
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        1.2.dp,
                        if (googleEmail.isNotBlank()) PrismGreen.copy(alpha = 0.6f)
                        else ElectricBlue.copy(alpha = 0.45f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "3. Select Google ID from Phone *",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Tap below to open your phone's Google Accounts and link your verified Google ID.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (googleEmail.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = PrismGreen.copy(alpha = 0.12f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Google ID linked",
                                        tint = PrismGreen
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Connected Google ID",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PrismGreen,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = googleEmail,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                isGoogleSignInLoading = true
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = { user ->
                                        isGoogleSignInLoading = false
                                        onGoogleAuthenticated(user)
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Google ID linked: ${user.email.orEmpty()}")
                                        }
                                    },
                                    onAuthError = { msg ->
                                        isGoogleSignInLoading = false
                                        scope.launch { snackbarHostState.showSnackbar(msg) }
                                    },
                                    scope = scope,
                                    onAuthCancelled = {
                                        isGoogleSignInLoading = false
                                    }
                                )
                            },
                            enabled = !isGoogleSignInLoading,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.2.dp, ElectricBlue),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("google_sign_in_button")
                        ) {
                            if (isGoogleSignInLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(Modifier.width(10.dp))
                                Text("Opening Google Accounts...")
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.AccountCircle,
                                    contentDescription = "Select Google ID",
                                    tint = ElectricBlue
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (googleEmail.isBlank()) "Sign in & Select Google ID" else "Change Google ID",
                                    fontWeight = FontWeight.Bold,
                                    color = ElectricBlue
                                )
                            }
                        }
                    }
                }

                // 4. Terms & Policy Checkbox + Submit
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { acceptedTerms = !acceptedTerms }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = acceptedTerms,
                        onCheckedChange = { acceptedTerms = it },
                        modifier = Modifier.testTag("reg_terms_checkbox")
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "I accept the Terms & Privacy Policy",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Tap to read Terms & Data Usage",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricBlue,
                            modifier = Modifier
                                .clickable { showTermsDialog = true }
                                .padding(top = 2.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        val uid = currentUser?.uid
                        if (uid == null) {
                            scope.launch {
                                snackbarHostState.showSnackbar("Please select your Google ID from phone first.")
                            }
                            return@Button
                        }
                        onSubmitRegistration(
                            StudentProfile(
                                id = uid,
                                userId = uid,
                                firstName = firstName.trim(),
                                lastName = lastName.trim(),
                                studentClass = selectedClass,
                                section = selectedSection,
                                phoneNumber = phoneNumber.trim(),
                                phoneVerified = isOtpVerified,
                                googleEmail = googleEmail,
                                studyPin = studyPassword.trim(),
                                acceptedTerms = acceptedTerms
                            )
                        )
                    },
                    enabled = isFormComplete && submitState !is RegistrationSubmitState.Saving,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DeepNavy,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("reg_submit_button")
                ) {
                    if (submitState is RegistrationSubmitState.Saving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(10.dp))
                        Text("Saving Registration...")
                    } else {
                        Text(
                            text = "Submit & Enter App",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (!isFormComplete) {
                    Text(
                        text = "Complete Name, Class, Section, 10-digit Phone OTP verification, Password, Google ID & Terms to submit.",
                        style = MaterialTheme.typography.bodySmall,
                        color = PrismRed
                    )
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }

    if (showTermsDialog) {
        AlertDialog(
            onDismissRequest = { showTermsDialog = false },
            title = { Text("Terms & Privacy Policy", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "NCERT Solution + Advanced (Founded by Ramji, Co-Founded by Rajat) stores your student registration details (Name, Class, Section, Phone, Google ID) securely in your account and the app's Admin Panel to personalize your CBSE 2026–27 study dashboard and sync your offline notes and question papers.\n\nYou remain signed in across app restarts until you explicitly tap Log Out.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        acceptedTerms = true
                        showTermsDialog = false
                    }
                ) {
                    Text("Accept & Close", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTermsDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}
