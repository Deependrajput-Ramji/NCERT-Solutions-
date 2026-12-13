package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.OfflineMaterialDao
import com.example.data.local.OfflineMaterialEntity
import com.example.data.model.ChapterItem
import com.example.data.model.QuestionTypeOption
import com.example.data.model.SavedStudyMaterial
import com.example.data.model.SolutionProvider
import com.example.data.model.SubjectItem
import com.example.data.repository.FirestoreRepository
import com.example.data.repository.GeminiStudyRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "StudyViewModel"

sealed interface AiGenUiState {
    data object Idle : AiGenUiState
    data class Loading(val label: String) : AiGenUiState
    data class Streaming(val label: String, val text: String) : AiGenUiState
    data class Success(
        val label: String,
        val text: String,
        val savedMaterialId: String,
        val autoSavedOffline: Boolean = true
    ) : AiGenUiState
    data class Error(val message: String) : AiGenUiState
}

class StudyViewModel(
    private val currentUserId: String,
    private val geminiRepo: GeminiStudyRepository,
    private val firestoreRepo: FirestoreRepository,
    private val offlineDao: OfflineMaterialDao
) : ViewModel() {

    val offlineMaterials: StateFlow<List<OfflineMaterialEntity>> =
        offlineDao.observeMaterialsForUser(currentUserId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _solutionState = MutableStateFlow<AiGenUiState>(AiGenUiState.Idle)
    val solutionState: StateFlow<AiGenUiState> = _solutionState.asStateFlow()

    private val _notesState = MutableStateFlow<AiGenUiState>(AiGenUiState.Idle)
    val notesState: StateFlow<AiGenUiState> = _notesState.asStateFlow()

    private val _videoGuideState = MutableStateFlow<AiGenUiState>(AiGenUiState.Idle)
    val videoGuideState: StateFlow<AiGenUiState> = _videoGuideState.asStateFlow()

    private val _paperState = MutableStateFlow<AiGenUiState>(AiGenUiState.Idle)
    val paperState: StateFlow<AiGenUiState> = _paperState.asStateFlow()

    private var activeSolutionJob: Job? = null
    private var activeNotesJob: Job? = null
    private var activeVideoJob: Job? = null
    private var activePaperJob: Job? = null

    init {
        syncCloudMaterialsToOfflineCache()
    }

    private fun syncCloudMaterialsToOfflineCache() {
        if (currentUserId.isBlank()) return
        viewModelScope.launch {
            firestoreRepo.observeSavedMaterials(currentUserId)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.w(TAG, "Cloud material sync paused (offline mode active)", firestoreError ?: error)
                }
                .collect { cloudItems ->
                    cloudItems.forEach { item ->
                        if (item.id.isNotBlank() && item.content.isNotBlank()) {
                            offlineDao.upsertMaterial(
                                OfflineMaterialEntity(
                                    id = item.id,
                                    ownerUid = currentUserId,
                                    materialType = item.materialType,
                                    subjectCode = item.subjectCode,
                                    subjectName = item.subjectName,
                                    chapterTitle = item.chapterTitle,
                                    subtitle = item.subtitle,
                                    content = item.content,
                                    savedAtMillis = item.updatedAt?.toDate()?.time ?: System.currentTimeMillis()
                                )
                            )
                        }
                    }
                }
        }
    }

    fun resetChapterStates() {
        activeSolutionJob?.cancel()
        activeNotesJob?.cancel()
        activeVideoJob?.cancel()
        _solutionState.value = AiGenUiState.Idle
        _notesState.value = AiGenUiState.Idle
        _videoGuideState.value = AiGenUiState.Idle
    }

    fun generateSolution(
        subject: SubjectItem,
        chapter: ChapterItem,
        provider: SolutionProvider
    ) {
        activeSolutionJob?.cancel()
        val label = "${provider.title} • ${chapter.numberLabel}"
        activeSolutionJob = viewModelScope.launch {
            _solutionState.value = AiGenUiState.Loading("Preparing ${provider.title}...")
            try {
                val fullText = geminiRepo.generateChapterSolution(subject, chapter, provider) { streamed ->
                    _solutionState.value = AiGenUiState.Streaming(label, streamed)
                }
                if (fullText.isBlank()) {
                    _solutionState.value = AiGenUiState.Error("Gemini returned an empty solution. Please try again.")
                    return@launch
                }
                val matId = "sol_${subject.id}_${chapter.id}_${provider.name.lowercase()}"
                persistGeneratedMaterial(
                    materialId = matId,
                    type = "SOLUTION",
                    subject = subject,
                    chapterTitle = "${chapter.numberLabel}: ${chapter.title}",
                    subtitle = "${provider.title} (${provider.badge})",
                    content = fullText
                )
                _solutionState.value = AiGenUiState.Success(label, fullText, matId, autoSavedOffline = true)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Solution generation timed out", e)
                _solutionState.value = AiGenUiState.Error("Solution generation timed out. Check your connection and tap retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Solution generation failed", e)
                _solutionState.value = AiGenUiState.Error(e.localizedMessage ?: "Failed to generate solution.")
            }
        }
    }

    fun generateNotes(subject: SubjectItem, chapter: ChapterItem) {
        activeNotesJob?.cancel()
        val label = "Complete Notes • ${chapter.numberLabel}: ${chapter.title}"
        activeNotesJob = viewModelScope.launch {
            _notesState.value = AiGenUiState.Loading("Generating Full Concepts, Examples & Diagram Notes...")
            try {
                val fullText = geminiRepo.generateChapterNotes(subject, chapter) { streamed ->
                    _notesState.value = AiGenUiState.Streaming(label, streamed)
                }
                if (fullText.isBlank()) {
                    _notesState.value = AiGenUiState.Error("Gemini returned empty notes. Please retry.")
                    return@launch
                }
                val matId = "notes_${subject.id}_${chapter.id}"
                persistGeneratedMaterial(
                    materialId = matId,
                    type = "NOTES",
                    subject = subject,
                    chapterTitle = "${chapter.numberLabel}: ${chapter.title}",
                    subtitle = "Full Chapter Concepts, Examples & Visual Map",
                    content = fullText
                )
                _notesState.value = AiGenUiState.Success(label, fullText, matId, autoSavedOffline = true)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Notes generation timed out", e)
                _notesState.value = AiGenUiState.Error("Notes generation timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Notes generation failed", e)
                _notesState.value = AiGenUiState.Error(e.localizedMessage ?: "Failed to generate chapter notes.")
            }
        }
    }

    fun generateVideoRoadmap(subject: SubjectItem, chapter: ChapterItem) {
        activeVideoJob?.cancel()
        val label = "Video Lecture Guide • ${chapter.numberLabel}"
        activeVideoJob = viewModelScope.launch {
            _videoGuideState.value = AiGenUiState.Loading("Building lecture roadmap...")
            try {
                val fullText = geminiRepo.generateVideoStudyRoadmap(subject, chapter) { streamed ->
                    _videoGuideState.value = AiGenUiState.Streaming(label, streamed)
                }
                if (fullText.isBlank()) {
                    _videoGuideState.value = AiGenUiState.Error("Could not build video roadmap.")
                    return@launch
                }
                val matId = "vid_${subject.id}_${chapter.id}"
                persistGeneratedMaterial(
                    materialId = matId,
                    type = "NOTES",
                    subject = subject,
                    chapterTitle = "${chapter.numberLabel}: ${chapter.title}",
                    subtitle = "Video Lecture Roadmap & Key Takeaways",
                    content = fullText
                )
                _videoGuideState.value = AiGenUiState.Success(label, fullText, matId, autoSavedOffline = true)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Video roadmap timed out", e)
                _videoGuideState.value = AiGenUiState.Error("Request timed out. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Video roadmap failed", e)
                _videoGuideState.value = AiGenUiState.Error(e.localizedMessage ?: "Failed to generate video guide.")
            }
        }
    }

    fun generateQuestionPaper(
        subject: SubjectItem,
        chapters: List<ChapterItem>,
        timeAllowed: String,
        totalMarks: Int,
        questionTypes: Set<QuestionTypeOption>,
        language: String,
        onGeneratedReady: (title: String, subtitle: String, content: String) -> Unit = { _, _, _ -> }
    ) {
        activePaperJob?.cancel()
        val chaptersLabel = if (chapters.size == 1) {
            "${chapters.first().numberLabel}: ${chapters.first().title}"
        } else {
            "${chapters.size} Chapters (${chapters.take(2).joinToString(", ") { it.numberLabel }})"
        }
        val typesSummary = questionTypes.joinToString(" • ") { it.shortCode }
        val subtitle = "$totalMarks Marks | $timeAllowed | $typesSummary ($language)"
        val label = "${subject.shortName} Question Paper ($totalMarks Marks)"

        activePaperJob = viewModelScope.launch {
            _paperState.value = AiGenUiState.Loading("Drafting CBSE 2026–27 Question Paper with Gemini...")
            try {
                val fullText = geminiRepo.generateQuestionPaper(
                    subject = subject,
                    chapters = chapters,
                    timeAllowed = timeAllowed,
                    totalMarks = totalMarks,
                    questionTypes = questionTypes,
                    language = language
                ) { streamed ->
                    _paperState.value = AiGenUiState.Streaming(label, streamed)
                }
                if (fullText.isBlank()) {
                    _paperState.value = AiGenUiState.Error("Gemini returned an empty paper. Please retry.")
                    return@launch
                }
                val matId = "paper_${subject.id}_${System.currentTimeMillis()}"
                persistGeneratedMaterial(
                    materialId = matId,
                    type = "PAPER",
                    subject = subject,
                    chapterTitle = chaptersLabel,
                    subtitle = subtitle,
                    content = fullText
                )
                _paperState.value = AiGenUiState.Success(label, fullText, matId, autoSavedOffline = true)
                onGeneratedReady("${subject.shortName} • $chaptersLabel", subtitle, fullText)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Question paper generation timed out", e)
                _paperState.value = AiGenUiState.Error("Paper generation timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Question paper generation failed", e)
                _paperState.value = AiGenUiState.Error(e.localizedMessage ?: "Failed to generate question paper.")
            }
        }
    }

    private suspend fun persistGeneratedMaterial(
        materialId: String,
        type: String,
        subject: SubjectItem,
        chapterTitle: String,
        subtitle: String,
        content: String
    ) {
        val entity = OfflineMaterialEntity(
            id = materialId,
            ownerUid = currentUserId,
            materialType = type,
            subjectCode = subject.code,
            subjectName = subject.shortName,
            chapterTitle = chapterTitle,
            subtitle = subtitle,
            content = content,
            savedAtMillis = System.currentTimeMillis()
        )
        // 1. Always auto-save offline in Room first
        offlineDao.upsertMaterial(entity)

        // 2. Best-effort sync to Firestore cloud library
        firestoreRepo.saveStudyMaterial(
            materialId = materialId,
            material = SavedStudyMaterial(
                userId = currentUserId,
                materialType = type,
                subjectCode = subject.code,
                subjectName = subject.shortName,
                chapterTitle = chapterTitle,
                subtitle = subtitle,
                content = content
            )
        )
    }

    fun deleteOfflineMaterial(materialId: String) {
        viewModelScope.launch {
            offlineDao.deleteById(materialId)
            firestoreRepo.deleteStudyMaterial(materialId)
        }
    }
}
