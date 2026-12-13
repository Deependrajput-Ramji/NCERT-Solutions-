package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BrandPhotosState
import com.example.data.syllabus.CbseSyllabus2026
import com.example.ui.components.BrandAvatar
import com.example.ui.components.PrismAccentBar
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.PrismGold
import com.example.ui.theme.PrismGreen
import com.example.ui.theme.PrismOrange
import com.example.ui.theme.PrismRed

@Composable
fun AppIntroFlowScreen(
    brandPhotos: BrandPhotosState,
    isStandaloneInfoMode: Boolean = false,
    onFinishToRegistration: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onCloseStandalone: () -> Unit = {}
) {
    var stepIndex by rememberSaveable { mutableIntStateOf(0) }

    BackHandler(enabled = stepIndex > 0 || isStandaloneInfoMode) {
        if (stepIndex > 0) {
            stepIndex--
        } else if (isStandaloneInfoMode) {
            onCloseStandalone()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DeepNavy, MidnightNavy, Color(0xFF0A1633))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.Center)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar with App Badge and Admin Panel shortcut
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isStandaloneInfoMode) {
                        IconButton(
                            onClick = onCloseStandalone,
                            modifier = Modifier.testTag("intro_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back to dashboard",
                                tint = Color.White
                            )
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White.copy(alpha = 0.12f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.School,
                                contentDescription = null,
                                tint = PrismGold,
                                modifier = Modifier.padding(8.dp).size(20.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "NCERT Solution + Advanced",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "CBSE 2026–27 Edition",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF93C5FD)
                        )
                    }
                }

                IconButton(
                    onClick = onOpenAdminPanel,
                    modifier = Modifier.testTag("intro_admin_panel_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AdminPanelSettings,
                        contentDescription = "Open Admin Panel",
                        tint = Color.White.copy(alpha = 0.85f)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            PrismAccentBar(height = 4.dp)

            // Step indicator pills
            Spacer(Modifier.height(18.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(3) { idx ->
                    val active = idx == stepIndex
                    Box(
                        modifier = Modifier
                            .height(6.dp)
                            .width(if (active) 34.dp else 10.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (active) PrismOrange else Color.White.copy(alpha = 0.25f)
                            )
                    )
                }
            }

            // Center Animated Content
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = stepIndex,
                    transitionSpec = {
                        if (targetState > initialState) {
                            (slideInHorizontally { it / 2 } + fadeIn()) togetherWith
                                (slideOutHorizontally { -it / 2 } + fadeOut())
                        } else {
                            (slideInHorizontally { -it / 2 } + fadeIn()) togetherWith
                                (slideOutHorizontally { it / 2 } + fadeOut())
                        }
                    },
                    label = "intro_step_transition"
                ) { page ->
                    when (page) {
                        0 -> FounderIntroSlide(brandPhotos.founderPhotoState)
                        1 -> CoFounderIntroSlide(brandPhotos.coFounderPhotoState)
                        else -> TeamMembersIntroSlide()
                    }
                }
            }

            // Bottom Action Bar (Next -> Next -> Start)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (stepIndex > 0) {
                    OutlinedButton(
                        onClick = { stepIndex-- },
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("intro_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Previous",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Back")
                    }
                } else {
                    Spacer(Modifier.width(1.dp))
                }

                when (stepIndex) {
                    0 -> {
                        Button(
                            onClick = { stepIndex = 1 },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrismOrange,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("founder_next_button")
                        ) {
                            Text(
                                text = "Next",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Next to Co-Founder",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    1 -> {
                        Button(
                            onClick = { stepIndex = 2 },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrismGreen,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("cofounder_next_button")
                        ) {
                            Text(
                                text = "Next",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Next to Team Members",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    else -> {
                        Button(
                            onClick = {
                                if (isStandaloneInfoMode) onCloseStandalone() else onFinishToRegistration()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricBlue,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("intro_start_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RocketLaunch,
                                contentDescription = "Start",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isStandaloneInfoMode) "Done" else "Start",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FounderIntroSlide(founderPhotoState: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = PrismOrange.copy(alpha = 0.2f),
            border = BorderStroke(1.dp, PrismOrange.copy(alpha = 0.5f))
        ) {
            Text(
                text = "APP LEADERSHIP",
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFFFED7AA),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }

        Spacer(Modifier.height(28.dp))

        BrandAvatar(
            photoState = founderPhotoState,
            defaultDrawableRes = R.drawable.img_founder_ramji_1796830451766,
            initials = "RJ",
            contentDescription = "Founder of this App Ramji",
            ringColors = listOf(PrismRed, PrismOrange, PrismGold, ElectricBlue),
            size = 204.dp
        )

        Spacer(Modifier.height(28.dp))

        Text(
            text = "Founder of this App",
            style = MaterialTheme.typography.titleMedium,
            color = Color(0xFF93C5FD),
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = "Ramji",
            style = MaterialTheme.typography.displayLarge,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(14.dp))

        Text(
            text = "Empowering CBSE Class 9 & 10 students with complete NCERT Solutions, Advanced Mathematics, Gemini AI Notes, and Offline Exam Preparation.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFFCBD5E1),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
    }
}

@Composable
private fun CoFounderIntroSlide(coFounderPhotoState: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = PrismGreen.copy(alpha = 0.2f),
            border = BorderStroke(1.dp, PrismGreen.copy(alpha = 0.5f))
        ) {
            Text(
                text = "VISION & INNOVATION",
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFFA7F3D0),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }

        Spacer(Modifier.height(28.dp))

        BrandAvatar(
            photoState = coFounderPhotoState,
            defaultDrawableRes = R.drawable.img_cofounder_rajat_1796830452244,
            initials = "RJ",
            contentDescription = "Co-Founder of this App Rajat",
            ringColors = listOf(PrismGreen, ElectricBlue, PrismOrange, DeepNavy),
            size = 204.dp
        )

        Spacer(Modifier.height(28.dp))

        Text(
            text = "Co-Founder of this App",
            style = MaterialTheme.typography.titleMedium,
            color = Color(0xFF6EE7B7),
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = "Rajat",
            style = MaterialTheme.typography.displayLarge,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(14.dp))

        Text(
            text = "Building smarter study tools, instant board-aligned Question Paper Generation, and seamless offline learning access for every student.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFFCBD5E1),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
    }
}

@Composable
private fun TeamMembersIntroSlide() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = CircleShape,
            color = ElectricBlue.copy(alpha = 0.22f),
            border = BorderStroke(1.5.dp, ElectricBlue.copy(alpha = 0.6f))
        ) {
            Icon(
                imageVector = Icons.Rounded.Groups,
                contentDescription = "Our Team Members",
                tint = Color(0xFF93C5FD),
                modifier = Modifier.padding(16.dp).size(36.dp)
            )
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Our Team Members",
            style = MaterialTheme.typography.displaySmall,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = "Dedicated builders behind NCERT Solution + Advanced",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF94A3B8),
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(22.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CbseSyllabus2026.teamMembers.forEach { member ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(alpha = 0.08f)
                    ),
                    border = BorderStroke(1.dp, member.accentColor.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(member.accentColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${member.rank}",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${member.rank}. ${member.name}",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = member.role,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFCBD5E1)
                            )
                        }
                    }
                }
            }
        }
    }
}
