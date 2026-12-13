package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LockClock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.StudentProfile
import com.example.data.model.StudySection
import com.example.data.model.SubjectItem
import com.example.data.syllabus.CbseSyllabus2026
import com.example.ui.components.PrismAccentBar
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.PrismGold
import com.example.ui.theme.PrismGreen
import com.example.ui.theme.PrismOrange
import com.example.ui.theme.PrismRed
import java.util.Calendar
import java.util.concurrent.TimeUnit

@Composable
fun DashboardScreen(
    profile: StudentProfile,
    offlineCount: Int,
    onSelectSubject: (SubjectItem) -> Unit,
    onOpenPaperGenerator: () -> Unit,
    onOpenOfflineLibrary: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onConfirmLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedClass by rememberSaveable(profile.studentClass) {
        mutableStateOf(profile.studentClass.ifBlank { "Class 9" })
    }
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }

    val section = StudySection.fromLabel(profile.section)
    val sectionIcon = when (section) {
        StudySection.EARTH -> Icons.Rounded.Public
        StudySection.WATER -> Icons.Rounded.WaterDrop
        StudySection.SKY -> Icons.Rounded.Cloud
        StudySection.AGNI -> Icons.Rounded.LocalFireDepartment
        StudySection.AIR -> Icons.Rounded.Air
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Personalized Top Header with Name, Section, Google ID, Admin & Logout
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(listOf(DeepNavy, MidnightNavy))
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(section.accentColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = sectionIcon,
                                contentDescription = section.label,
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = profile.fullName.ifBlank { "Student" },
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = section.accentColor
                                ) {
                                    Text(
                                        text = section.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Text(
                                text = profile.googleEmail.ifBlank { "Signed in" },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF93C5FD),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        IconButton(
                            onClick = onOpenAdminPanel,
                            modifier = Modifier.testTag("dashboard_admin_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AdminPanelSettings,
                                contentDescription = "Admin Panel",
                                tint = PrismGold
                            )
                        }
                        IconButton(
                            onClick = { showLogoutDialog = true },
                            modifier = Modifier.testTag("dashboard_logout_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = "Log Out",
                                tint = Color(0xFFFCA5A5)
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Class 9 / Class 10 Switcher
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ClassSelectorPill(
                            title = "Class 9",
                            subtitle = "New 2026–27 Syllabus",
                            selected = selectedClass == "Class 9",
                            activeColor = PrismGreen,
                            onClick = { selectedClass = "Class 9" },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dashboard_class_9_button")
                        )
                        ClassSelectorPill(
                            title = "Class 10",
                            subtitle = "Unlocks 05/03/2027",
                            selected = selectedClass == "Class 10",
                            activeColor = PrismOrange,
                            onClick = { selectedClass = "Class 10" },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dashboard_class_10_button")
                        )
                    }
                }
                PrismAccentBar(height = 4.dp)
            }

            if (selectedClass == "Class 10") {
                // Dedicated Class 10 Locked Interface: "This site unlock on 05/03/2027"
                item {
                    Class10LockedShowcase(
                        onSwitchToClass9 = { selectedClass = "Class 9" },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
            } else {
                // Study Hero Banner
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(22.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_study_hero_1796830456750),
                                contentDescription = "CBSE Class 9 2026-27 Study Hub",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                DeepNavy.copy(alpha = 0.92f),
                                                DeepNavy.copy(alpha = 0.55f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = PrismOrange
                                ) {
                                    Text(
                                        text = "CBSE CLASS 9 • 2026–27 MASTER SYLLABUS",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "NCERT Solution + Advanced",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "NCF-SE 2023 • Gemini AI Notes, Solutions & Papers • Powered by Ramji",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFDBEAFE)
                                    )
                                }
                            }
                        }
                    }
                }

                // Quick Feature Launchers (Paper Generator, Offline Library, Team Info)
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickActionTile(
                            title = "Paper AI",
                            subtitle = "Gemini Generator",
                            icon = Icons.Rounded.Description,
                            color = ElectricBlue,
                            onClick = onOpenPaperGenerator,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_paper_generator")
                        )
                        QuickActionTile(
                            title = "Offline ($offlineCount)",
                            subtitle = "Auto-Saved Notes",
                            icon = Icons.Rounded.OfflinePin,
                            color = PrismGreen,
                            onClick = onOpenOfflineLibrary,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_offline_library")
                        )
                        QuickActionTile(
                            title = "Team",
                            subtitle = "Ramji & Team",
                            icon = Icons.Rounded.Groups,
                            color = PrismOrange,
                            onClick = onOpenAppInfo,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_team_info")
                        )
                    }
                }

                // Section Header for Subjects
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Select Subject (Class 9)",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = CbseSyllabus2026.SESSION_LABEL,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ElectricBlue.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = "${CbseSyllabus2026.class9Subjects.size} Subjects",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricBlue,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                // Subject List Cards
                items(CbseSyllabus2026.class9Subjects, key = { it.id }) { subject ->
                    SubjectCard(
                        subject = subject,
                        onClick = { onSelectSubject(subject) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Log Out?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Your account stays signed in automatically unless you log out. Are you sure you want to log out of ${profile.googleEmail}?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onConfirmLogout()
                    },
                    modifier = Modifier.testTag("confirm_logout_button")
                ) {
                    Text("Log Out", color = PrismRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Stay Signed In")
                }
            }
        )
    }
}

@Composable
private fun ClassSelectorPill(
    title: String,
    subtitle: String,
    selected: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) activeColor else Color.White.copy(alpha = 0.1f),
        border = BorderStroke(
            1.dp,
            if (selected) Color.White.copy(alpha = 0.4f) else Color.White.copy(alpha = 0.18f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.School,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(color.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = color,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SubjectCard(
    subject: SubjectItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("subject_card_${subject.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, subject.accentColor.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(subject.accentColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.MenuBook,
                    contentDescription = subject.name,
                    tint = subject.accentColor,
                    modifier = Modifier.size(28.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = subject.accentColor.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = subject.code,
                            style = MaterialTheme.typography.labelSmall,
                            color = subject.accentColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = subject.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = subject.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${subject.chapters.size} Chapters • ${subject.marksSplit}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = "Open ${subject.shortName}",
                tint = subject.accentColor
            )
        }
    }
}

@Composable
private fun Class10LockedShowcase(
    onSwitchToClass9: () -> Unit,
    modifier: Modifier = Modifier
) {
    val daysRemaining = run {
        val unlockCal = Calendar.getInstance().apply {
            set(2027, Calendar.MARCH, 5, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val diff = unlockCal.timeInMillis - System.currentTimeMillis()
        if (diff > 0L) TimeUnit.MILLISECONDS.toDays(diff) else 0L
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("class_10_locked_card"),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = DeepNavy),
        border = BorderStroke(1.5.dp, PrismOrange.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(86.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(listOf(PrismRed, PrismOrange, PrismGold))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.LockClock,
                    contentDescription = "Class 10 Locked",
                    tint = Color.White,
                    modifier = Modifier.size(44.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = PrismOrange.copy(alpha = 0.2f),
                border = BorderStroke(1.dp, PrismOrange.copy(alpha = 0.5f))
            ) {
                Text(
                    text = "CLASS 10 PORTAL • LOCKED",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFFED7AA),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            Text(
                text = "This site unlock on 05/03/2027",
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White.copy(alpha = 0.1f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = PrismGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (daysRemaining > 0L) "$daysRemaining days left until 05 March 2027"
                        else "Unlock Date: 05/03/2027",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFDBEAFE),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Text(
                text = "Class 10 NCERT Solution + Advanced modules are scheduled to launch on 05/03/2027. Continue preparing with the full CBSE Class 9 (2026–27) syllabus meanwhile!",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFCBD5E1),
                textAlign = TextAlign.Center
            )

            Button(
                onClick = onSwitchToClass9,
                colors = ButtonDefaults.buttonColors(containerColor = PrismGreen),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("switch_back_class_9_button")
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Explore Class 9 (2026–27) Now", fontWeight = FontWeight.Bold)
            }
        }
    }
}
