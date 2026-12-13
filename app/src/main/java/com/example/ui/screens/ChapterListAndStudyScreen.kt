package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Notes
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ChapterItem
import com.example.data.model.SolutionProvider
import com.example.data.model.SubjectItem
import com.example.ui.components.ChapterConceptVisualDiagram
import com.example.ui.components.FormattedStudyTextCard
import com.example.ui.components.PrismAccentBar
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.PrismGreen
import com.example.ui.theme.PrismOrange
import com.example.ui.theme.PrismRed
import com.example.ui.viewmodel.AiGenUiState
import com.example.util.PdfWatermarkGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectChaptersScreen(
    subject: SubjectItem,
    onSelectChapter: (ChapterItem) -> Unit,
    onGeneratePaperForSubject: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var searchQuery by rememberSaveable { mutableStateOf("") }
    val filteredChapters = remember(subject, searchQuery) {
        if (searchQuery.isBlank()) subject.chapters
        else subject.chapters.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                it.unitName.contains(searchQuery, ignoreCase = true) ||
                it.keyTopics.contains(searchQuery, ignoreCase = true) ||
                it.numberLabel.contains(searchQuery, ignoreCase = true)
        }
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = subject.shortName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${subject.code} • ${subject.marksSplit}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFDBEAFE)
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("chapters_back_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = onGeneratePaperForSubject,
                            modifier = Modifier.testTag("subject_generate_paper_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Description,
                                contentDescription = "Generate Question Paper"
                            )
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
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .align(Alignment.TopCenter),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search ${subject.shortName} chapters or topics...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("chapter_search_input")
                    )
                }

                items(filteredChapters, key = { it.id }) { chapter ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onSelectChapter(chapter) }
                            .testTag("chapter_card_${chapter.id}"),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, subject.accentColor.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = subject.accentColor.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = chapter.numberLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = subject.accentColor,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = chapter.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${chapter.unitName} • ${chapter.marksHint}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = subject.accentColor,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = chapter.keyTopics,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Open chapter",
                                tint = subject.accentColor
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChapterStudyHubScreen(
    subject: SubjectItem,
    chapter: ChapterItem,
    solutionState: AiGenUiState,
    notesState: AiGenUiState,
    videoGuideState: AiGenUiState,
    onGenerateSolution: (SolutionProvider) -> Unit,
    onGenerateNotes: () -> Unit,
    onGenerateVideoRoadmap: () -> Unit,
    onLaunchPaperGenerator: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var activeProvider by rememberSaveable { mutableStateOf<SolutionProvider?>(null) }

    fun exportAndHandlePdf(
        title: String,
        subtitle: String,
        badge: String,
        body: String,
        isNotes: Boolean,
        shareOnly: Boolean
    ) {
        scope.launch {
            val topics = chapter.keyTopics.split(",", "•", ";").map { it.trim() }.filter { it.length >= 3 }.take(4)
            val result = withContext(Dispatchers.IO) {
                PdfWatermarkGenerator.generateWatermarkedPdf(
                    context = context,
                    title = title,
                    subtitle = subtitle,
                    badgeLabel = badge,
                    bodyText = body,
                    includeConceptDiagram = isNotes,
                    diagramTopics = topics
                )
            }
            if (shareOnly) {
                PdfWatermarkGenerator.sharePdf(context, result.internalFile)
            } else {
                val opened = PdfWatermarkGenerator.openPdf(context, result.internalFile)
                val msg = if (result.savedToDownloads) {
                    "Watermarked PDF saved to Downloads/NCERT_Solution_Advanced"
                } else if (opened) {
                    "Opening Watermarked PDF (Powered by Ramji)"
                } else {
                    "PDF saved offline: ${result.displayFileName}"
                }
                snackbarHostState.showSnackbar(msg)
            }
        }
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "${chapter.numberLabel}: ${chapter.title}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${subject.shortName} (${subject.code}) • ${chapter.marksHint}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFDBEAFE)
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("chapter_hub_back_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = DeepNavy,
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White
                    )
                )
                PrismAccentBar(height = 3.dp)
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                edgePadding = 12.dp
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Solutions") },
                    icon = { Icon(Icons.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("chapter_tab_solutions")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Notes + Visual") },
                    icon = { Icon(Icons.Rounded.Notes, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("chapter_tab_notes")
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Video") },
                    icon = { Icon(Icons.Rounded.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("chapter_tab_video")
                )
                Tab(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    text = { Text("Question Paper") },
                    icon = { Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("chapter_tab_paper")
                )
            }

            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)
                        .align(Alignment.TopCenter)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    when (selectedTab) {
                        0 -> {
                            // SOLUTIONS TAB: 6 Solution Providers (Oswaal, ChatGPT, Gemini, All in One, PW, Educart)
                            Text(
                                text = "Choose Solution Style",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Tap any edition below to generate complete solutions directly in text below (auto-saved offline + watermarked PDF ready).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                SolutionProvider.entries.chunked(2).forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        pair.forEach { provider ->
                                            val isSelected = activeProvider == provider
                                            Card(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(16.dp))
                                                    .clickable {
                                                        activeProvider = provider
                                                        onGenerateSolution(provider)
                                                    }
                                                    .testTag("solution_provider_${provider.name.lowercase()}"),
                                                shape = RoundedCornerShape(16.dp),
                                                colors = CardDefaults.cardColors(
                                                    containerColor = if (isSelected) provider.accentColor.copy(alpha = 0.14f)
                                                    else MaterialTheme.colorScheme.surface
                                                ),
                                                border = BorderStroke(
                                                    width = if (isSelected) 2.dp else 1.dp,
                                                    color = if (isSelected) provider.accentColor else provider.accentColor.copy(alpha = 0.35f)
                                                )
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(12.dp),
                                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Surface(
                                                        shape = RoundedCornerShape(6.dp),
                                                        color = provider.accentColor
                                                    ) {
                                                        Text(
                                                            text = provider.badge,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = Color.White,
                                                            fontWeight = FontWeight.Bold,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                    Text(
                                                        text = provider.title,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        text = provider.description,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            AiOutputSection(
                                state = solutionState,
                                title = "${activeProvider?.title ?: "NCERT Solution"} • ${chapter.numberLabel}",
                                subtitle = "${subject.shortName} — ${chapter.title}",
                                onRetry = { activeProvider?.let(onGenerateSolution) },
                                onExportPdf = { text ->
                                    exportAndHandlePdf(
                                        title = "${chapter.numberLabel}: ${chapter.title}",
                                        subtitle = "${subject.shortName} • ${activeProvider?.title ?: "Solution"}",
                                        badge = "NCERT SOLUTION",
                                        body = text,
                                        isNotes = false,
                                        shareOnly = false
                                    )
                                },
                                onSharePdf = { text ->
                                    exportAndHandlePdf(
                                        title = "${chapter.numberLabel}: ${chapter.title}",
                                        subtitle = "${subject.shortName} • ${activeProvider?.title ?: "Solution"}",
                                        badge = "NCERT SOLUTION",
                                        body = text,
                                        isNotes = false,
                                        shareOnly = true
                                    )
                                },
                                onCopied = {
                                    scope.launch { snackbarHostState.showSnackbar("Solution copied to clipboard") }
                                }
                            )
                        }

                        1 -> {
                            // NOTES TAB: Visual Concept Diagram + Full Chapter Concepts & Worked Examples
                            ChapterConceptVisualDiagram(
                                subjectName = subject.shortName,
                                chapterNumber = chapter.numberLabel,
                                chapterTitle = chapter.title,
                                keyTopics = chapter.keyTopics,
                                accentColor = subject.accentColor
                            )

                            Button(
                                onClick = onGenerateNotes,
                                colors = ButtonDefaults.buttonColors(containerColor = DeepNavy),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("generate_chapter_notes_button")
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Generate Complete Concept Notes + Examples",
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            AiOutputSection(
                                state = notesState,
                                title = "Complete Notes • ${chapter.numberLabel}",
                                subtitle = "${subject.shortName} — ${chapter.title}",
                                onRetry = onGenerateNotes,
                                onExportPdf = { text ->
                                    exportAndHandlePdf(
                                        title = "${chapter.numberLabel}: ${chapter.title}",
                                        subtitle = "${subject.shortName} • Complete Chapter Notes & Examples",
                                        badge = "REVISION NOTES",
                                        body = text,
                                        isNotes = true,
                                        shareOnly = false
                                    )
                                },
                                onSharePdf = { text ->
                                    exportAndHandlePdf(
                                        title = "${chapter.numberLabel}: ${chapter.title}",
                                        subtitle = "${subject.shortName} • Complete Chapter Notes & Examples",
                                        badge = "REVISION NOTES",
                                        body = text,
                                        isNotes = true,
                                        shareOnly = true
                                    )
                                },
                                onCopied = {
                                    scope.launch { snackbarHostState.showSnackbar("Notes copied to clipboard") }
                                }
                            )
                        }

                        2 -> {
                            // VIDEO LESSONS TAB
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, PrismRed.copy(alpha = 0.35f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "Chapter Video Lectures",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Watch full one-shot and concept video lectures for ${chapter.title} (CBSE Class 9 2026–27) directly in YouTube.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    val videoQueries = listOf(
                                        "One-Shot Full Chapter Lecture" to "CBSE Class 9 ${subject.shortName} ${chapter.title} one shot 2026",
                                        "NCERT Exercises & Solutions Video" to "Class 9 ${subject.shortName} ${chapter.title} NCERT solutions",
                                        "Important Questions & Tricks (PW / Toppers)" to "Class 9 ${subject.shortName} ${chapter.title} important questions"
                                    )

                                    videoQueries.forEachIndexed { idx, (label, query) ->
                                        Button(
                                            onClick = {
                                                val url = "https://www.youtube.com/results?search_query=${Uri.encode(query)}"
                                                runCatching {
                                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                                }.onFailure {
                                                    scope.launch {
                                                        snackbarHostState.showSnackbar("Could not open browser/YouTube app.")
                                                    }
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (idx == 0) PrismRed else DeepNavy
                                            ),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("watch_video_button_$idx")
                                        ) {
                                            Icon(Icons.Rounded.PlayCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                                            Spacer(Modifier.width(8.dp))
                                            Text(label, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }

                            Button(
                                onClick = onGenerateVideoRoadmap,
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("generate_video_roadmap_button")
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Generate AI Video Lecture Study Guide", fontWeight = FontWeight.Bold)
                            }

                            AiOutputSection(
                                state = videoGuideState,
                                title = "Video Study Roadmap • ${chapter.numberLabel}",
                                subtitle = "${subject.shortName} — ${chapter.title}",
                                onRetry = onGenerateVideoRoadmap,
                                onExportPdf = { text ->
                                    exportAndHandlePdf(
                                        title = "Video Guide: ${chapter.title}",
                                        subtitle = "${subject.shortName} • Lecture Roadmap",
                                        badge = "VIDEO STUDY GUIDE",
                                        body = text,
                                        isNotes = false,
                                        shareOnly = false
                                    )
                                },
                                onSharePdf = { text ->
                                    exportAndHandlePdf(
                                        title = "Video Guide: ${chapter.title}",
                                        subtitle = "${subject.shortName} • Lecture Roadmap",
                                        badge = "VIDEO STUDY GUIDE",
                                        body = text,
                                        isNotes = false,
                                        shareOnly = true
                                    )
                                },
                                onCopied = {
                                    scope.launch { snackbarHostState.showSnackbar("Video study guide copied") }
                                }
                            )
                        }

                        else -> {
                            // QUESTION PAPER SHORTCUT TAB
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.2.dp, ElectricBlue.copy(alpha = 0.4f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "Generate Custom Question Paper",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Build a CBSE 2026–27 test paper for ${chapter.numberLabel}: ${chapter.title} with your choice of Time, Marks, MCQ, Short, Long, and Competency-Based questions — displayed inline in clean text + Watermarked PDF (Powered by Ramji).",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Button(
                                        onClick = onLaunchPaperGenerator,
                                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(54.dp)
                                            .testTag("chapter_open_paper_generator_button")
                                    ) {
                                        Icon(Icons.Rounded.Description, contentDescription = null)
                                        Spacer(Modifier.width(8.dp))
                                        Text("Open Gemini Paper Generator", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun AiOutputSection(
    state: AiGenUiState,
    title: String,
    subtitle: String,
    onRetry: () -> Unit,
    onExportPdf: (String) -> Unit,
    onSharePdf: (String) -> Unit,
    onCopied: () -> Unit
) {
    when (state) {
        is AiGenUiState.Idle -> Unit
        is AiGenUiState.Loading -> {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(26.dp), strokeWidth = 3.dp)
                    Column {
                        Text(
                            text = state.label,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Powered by Gemini AI • Auto-saving offline when ready",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        is AiGenUiState.Streaming -> {
            FormattedStudyTextCard(
                title = title,
                subtitle = subtitle,
                content = state.text,
                isStreaming = true,
                isSavedOffline = false,
                onExportPdf = {},
                onSharePdf = {},
                onCopied = onCopied
            )
        }

        is AiGenUiState.Success -> {
            FormattedStudyTextCard(
                title = title,
                subtitle = subtitle,
                content = state.text,
                isStreaming = false,
                isSavedOffline = state.autoSavedOffline,
                onExportPdf = { onExportPdf(state.text) },
                onSharePdf = { onSharePdf(state.text) },
                onCopied = onCopied
            )
        }

        is AiGenUiState.Error -> {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = PrismRed.copy(alpha = 0.1f)),
                border = BorderStroke(1.dp, PrismRed.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Generation Error",
                        style = MaterialTheme.typography.titleSmall,
                        color = PrismRed,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Button(
                        onClick = onRetry,
                        colors = ButtonDefaults.buttonColors(containerColor = PrismRed),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Retry")
                    }
                }
            }
        }
    }
}
