package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ChapterItem
import com.example.data.model.QuestionTypeOption
import com.example.data.model.SubjectItem
import com.example.data.syllabus.CbseSyllabus2026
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PaperGeneratorScreen(
    initialSubjectId: String?,
    initialChapterId: String?,
    paperState: AiGenUiState,
    onGeneratePaper: (
        subject: SubjectItem,
        chapters: List<ChapterItem>,
        timeAllowed: String,
        totalMarks: Int,
        questionTypes: Set<QuestionTypeOption>,
        language: String,
        onGeneratedReady: (String, String, String) -> Unit
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val defaultSubject = remember(initialSubjectId) {
        if (initialSubjectId != null) CbseSyllabus2026.findSubjectById(initialSubjectId)
        else CbseSyllabus2026.class9Subjects.first()
    }

    var selectedSubjectId by rememberSaveable(initialSubjectId) { mutableStateOf(defaultSubject.id) }
    val selectedSubject = remember(selectedSubjectId) { CbseSyllabus2026.findSubjectById(selectedSubjectId) }

    var selectedChapterIds by rememberSaveable(selectedSubjectId, initialChapterId) {
        val initId = if (initialChapterId != null && selectedSubject.chapters.any { it.id == initialChapterId }) {
            initialChapterId
        } else {
            selectedSubject.chapters.first().id
        }
        mutableStateOf(listOf(initId))
    }

    var subjectDropdownExpanded by remember { mutableStateOf(false) }
    var selectedTime by rememberSaveable { mutableStateOf("1.5 Hours") }
    var selectedMarks by rememberSaveable { mutableIntStateOf(40) }
    var selectedTypes by rememberSaveable {
        mutableStateOf(
            listOf(
                QuestionTypeOption.MCQ.name,
                QuestionTypeOption.SHORT.name,
                QuestionTypeOption.LONG.name,
                QuestionTypeOption.COMPETENCY.name
            )
        )
    }
    var selectedLanguage by rememberSaveable { mutableStateOf("English") }
    var autoOpenPdf by rememberSaveable { mutableStateOf(false) }

    val timeOptions = listOf("30 Mins", "1 Hour", "1.5 Hours", "2 Hours", "3 Hours")
    val markOptions = listOf(20, 40, 50, 80)
    val languageOptions = listOf("English", "Hindi", "Bilingual (Eng + Hin)")

    fun exportPaperPdf(title: String, subtitle: String, body: String, shareOnly: Boolean) {
        scope.launch {
            val res = withContext(Dispatchers.IO) {
                PdfWatermarkGenerator.generateWatermarkedPdf(
                    context = context,
                    title = title,
                    subtitle = subtitle,
                    badgeLabel = "CBSE QUESTION PAPER",
                    bodyText = body,
                    includeConceptDiagram = false
                )
            }
            if (shareOnly) {
                PdfWatermarkGenerator.sharePdf(context, res.internalFile)
            } else {
                PdfWatermarkGenerator.openPdf(context, res.internalFile)
                snackbarHostState.showSnackbar(
                    if (res.savedToDownloads) "Watermarked PDF saved to Downloads (Powered by Ramji)"
                    else "Watermarked PDF ready: ${res.displayFileName}"
                )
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
                                text = "Gemini Paper Generator",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "CBSE Class 9 (2026–27) • Powered by Ramji",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFDBEAFE)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = DeepNavy,
                        titleContentColor = Color.White
                    )
                )
                PrismAccentBar(height = 3.dp)
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .align(Alignment.TopCenter)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Step 1: Select Subject
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Step 1 • Select Subject",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        ExposedDropdownMenuBox(
                            expanded = subjectDropdownExpanded,
                            onExpandedChange = { subjectDropdownExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = "${selectedSubject.name} (${selectedSubject.code})",
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = subjectDropdownExpanded) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .testTag("paper_subject_dropdown")
                            )
                            ExposedDropdownMenu(
                                expanded = subjectDropdownExpanded,
                                onDismissRequest = { subjectDropdownExpanded = false }
                            ) {
                                CbseSyllabus2026.class9Subjects.forEach { subj ->
                                    DropdownMenuItem(
                                        text = { Text("${subj.name} (${subj.code})") },
                                        onClick = {
                                            selectedSubjectId = subj.id
                                            selectedChapterIds = listOf(subj.chapters.first().id)
                                            subjectDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        // Step 2: Select Chapters
                        Text(
                            text = "Step 2 • Select Chapter(s) (${selectedChapterIds.size} selected)",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            selectedSubject.chapters.forEach { ch ->
                                val isChecked = ch.id in selectedChapterIds
                                FilterChip(
                                    selected = isChecked,
                                    onClick = {
                                        selectedChapterIds = if (isChecked) {
                                            if (selectedChapterIds.size > 1) selectedChapterIds - ch.id
                                            else selectedChapterIds
                                        } else {
                                            selectedChapterIds + ch.id
                                        }
                                    },
                                    label = {
                                        Text("${ch.numberLabel}: ${ch.title}", maxLines = 1)
                                    },
                                    leadingIcon = if (isChecked) {
                                        { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                    } else null,
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = selectedSubject.accentColor,
                                        selectedLabelColor = Color.White,
                                        selectedLeadingIconColor = Color.White
                                    )
                                )
                            }
                        }
                    }
                }

                // Step 3: Time, Marks & Question Types
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Step 3 • Time & Maximum Marks",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            timeOptions.forEach { time ->
                                FilterChip(
                                    selected = selectedTime == time,
                                    onClick = { selectedTime = time },
                                    label = { Text(time) },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(16.dp))
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = DeepNavy,
                                        selectedLabelColor = Color.White,
                                        selectedLeadingIconColor = Color.White
                                    )
                                )
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            markOptions.forEach { m ->
                                FilterChip(
                                    selected = selectedMarks == m,
                                    onClick = { selectedMarks = m },
                                    label = { Text("$m Marks", fontWeight = FontWeight.Bold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = PrismOrange,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }

                        Text(
                            text = "Step 4 • Question Types & Language",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            QuestionTypeOption.entries.forEach { qType ->
                                val isChecked = qType.name in selectedTypes
                                FilterChip(
                                    selected = isChecked,
                                    onClick = {
                                        selectedTypes = if (isChecked) {
                                            if (selectedTypes.size > 1) selectedTypes - qType.name
                                            else selectedTypes
                                        } else {
                                            selectedTypes + qType.name
                                        }
                                    },
                                    label = { Text(qType.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = PrismGreen,
                                        selectedLabelColor = Color.White
                                    ),
                                    modifier = Modifier.testTag("paper_type_${qType.name.lowercase()}")
                                )
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            languageOptions.forEach { lang ->
                                FilterChip(
                                    selected = selectedLanguage == lang,
                                    onClick = { selectedLanguage = lang },
                                    label = { Text(lang) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ElectricBlue,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PictureAsPdf,
                                    contentDescription = null,
                                    tint = PrismOrange,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = "Auto-open Watermarked PDF",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Full text always appears below & saves offline",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = autoOpenPdf,
                                onCheckedChange = { autoOpenPdf = it },
                                modifier = Modifier.testTag("paper_auto_pdf_switch")
                            )
                        }
                    }
                }

                // Generate Button
                val isBusy = paperState is AiGenUiState.Loading || paperState is AiGenUiState.Streaming
                Button(
                    onClick = {
                        val chosenChapters = selectedSubject.chapters.filter { it.id in selectedChapterIds }
                            .ifEmpty { listOf(selectedSubject.chapters.first()) }
                        val chosenTypes = selectedTypes.mapNotNull { name ->
                            QuestionTypeOption.entries.firstOrNull { it.name == name }
                        }.toSet().ifEmpty { setOf(QuestionTypeOption.MCQ, QuestionTypeOption.SHORT) }

                        onGeneratePaper(
                            selectedSubject,
                            chosenChapters,
                            selectedTime,
                            selectedMarks,
                            chosenTypes,
                            selectedLanguage
                        ) { generatedTitle, generatedSub, generatedContent ->
                            if (autoOpenPdf) {
                                exportPaperPdf(generatedTitle, generatedSub, generatedContent, shareOnly = false)
                            }
                        }
                    },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = DeepNavy),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("generate_question_paper_button")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(10.dp))
                        Text("Generating CBSE Paper...", fontWeight = FontWeight.Bold)
                    } else {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Generate Question Paper ($selectedMarks Marks)", fontWeight = FontWeight.Bold)
                    }
                }

                // Live Inline Full Text Output + Watermarked PDF Export
                when (paperState) {
                    is AiGenUiState.Idle -> Unit
                    is AiGenUiState.Loading -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                                Text(paperState.label, style = MaterialTheme.typography.titleSmall)
                            }
                        }
                    }

                    is AiGenUiState.Streaming -> {
                        FormattedStudyTextCard(
                            title = paperState.label,
                            subtitle = "$selectedMarks Marks • $selectedTime • $selectedLanguage",
                            content = paperState.text,
                            isStreaming = true,
                            isSavedOffline = false,
                            onExportPdf = {},
                            onSharePdf = {},
                            onCopied = {}
                        )
                    }

                    is AiGenUiState.Success -> {
                        FormattedStudyTextCard(
                            title = paperState.label,
                            subtitle = "$selectedMarks Marks • $selectedTime • $selectedLanguage",
                            content = paperState.text,
                            isStreaming = false,
                            isSavedOffline = paperState.autoSavedOffline,
                            onExportPdf = {
                                exportPaperPdf(
                                    title = "${selectedSubject.shortName} Question Paper ($selectedMarks Marks)",
                                    subtitle = "Time: $selectedTime | $selectedLanguage | CBSE 2026–27",
                                    body = paperState.text,
                                    shareOnly = false
                                )
                            },
                            onSharePdf = {
                                exportPaperPdf(
                                    title = "${selectedSubject.shortName} Question Paper ($selectedMarks Marks)",
                                    subtitle = "Time: $selectedTime | $selectedLanguage | CBSE 2026–27",
                                    body = paperState.text,
                                    shareOnly = true
                                )
                            },
                            onCopied = {
                                scope.launch { snackbarHostState.showSnackbar("Question Paper copied to clipboard") }
                            }
                        )
                    }

                    is AiGenUiState.Error -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = PrismRed.copy(alpha = 0.1f)),
                            border = BorderStroke(1.dp, PrismRed.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("Could not generate paper", color = PrismRed, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(4.dp))
                                Text(paperState.message, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
