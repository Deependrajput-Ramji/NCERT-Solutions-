package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppPreferencesStore
import com.example.data.local.LocalRegisteredStudentEntity
import com.example.data.local.LocalStudentDao
import com.example.data.model.BrandPhotosState
import com.example.data.model.StudentProfile
import com.example.data.repository.FirestoreRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "SessionViewModel"

sealed interface RegistrationSubmitState {
    data object Idle : RegistrationSubmitState
    data object Saving : RegistrationSubmitState
    data object Saved : RegistrationSubmitState
    data class Error(val message: String) : RegistrationSubmitState
}

class SessionViewModel(
    private val firestoreRepository: FirestoreRepository,
    private val localStudentDao: LocalStudentDao,
    private val prefsStore: AppPreferencesStore
) : ViewModel() {

    val brandPhotos: StateFlow<BrandPhotosState> = prefsStore.brandPhotosFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), BrandPhotosState())

    val explicitlyLoggedOut: StateFlow<Boolean> = prefsStore.explicitlyLoggedOutFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), false)

    private val _activeProfile = MutableStateFlow<StudentProfile?>(null)
    val activeProfile: StateFlow<StudentProfile?> = _activeProfile.asStateFlow()

    private val _isCheckingProfile = MutableStateFlow(false)
    val isCheckingProfile: StateFlow<Boolean> = _isCheckingProfile.asStateFlow()

    private val _submitState = MutableStateFlow<RegistrationSubmitState>(RegistrationSubmitState.Idle)
    val submitState: StateFlow<RegistrationSubmitState> = _submitState.asStateFlow()

    private val _cloudAdminStudents = MutableStateFlow<List<StudentProfile>>(emptyList())
    private val _adminCloudStatus = MutableStateFlow<String?>(null)
    val adminCloudStatus: StateFlow<String?> = _adminCloudStatus.asStateFlow()

    // Merge local device registrations + Firestore admin directory deduplicated by userId
    val adminStudents: StateFlow<List<StudentProfile>> = combine(
        localStudentDao.observeAllStudents(),
        _cloudAdminStudents
    ) { localList, cloudList ->
        val merged = linkedMapOf<String, StudentProfile>()
        cloudList.forEach { profile ->
            val key = profile.userId.ifBlank { profile.id }
            if (key.isNotBlank()) merged[key] = profile
        }
        localList.forEach { entity ->
            if (!merged.containsKey(entity.userId)) {
                merged[entity.userId] = entity.toStudentProfile()
            }
        }
        merged.values.toList()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    fun loadProfileForUser(uid: String) {
        if (uid.isBlank()) {
            _activeProfile.value = null
            _isCheckingProfile.value = false
            return
        }
        viewModelScope.launch {
            _isCheckingProfile.value = true
            try {
                // 1. Check local cache first so reopening app works even in offline mode
                val local = localStudentDao.getStudentOnce(uid)
                if (local != null) {
                    _activeProfile.value = local.toStudentProfile()
                }
                // 2. Sync from Firestore cloud if online
                val cloudResult = firestoreRepository.getStudentProfileOnce(uid)
                cloudResult.onSuccess { cloudProfile ->
                    if (cloudProfile != null) {
                        _activeProfile.value = cloudProfile
                        localStudentDao.upsertStudent(LocalRegisteredStudentEntity.fromProfile(cloudProfile))
                    }
                }.onFailure { err ->
                    Log.w(TAG, "Cloud profile lookup fallback to local cache: ${err.message}")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed loading student profile", e)
            } finally {
                _isCheckingProfile.value = false
            }
        }
    }

    fun submitRegistration(profile: StudentProfile, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _submitState.value = RegistrationSubmitState.Saving
            try {
                // Always save locally immediately so registration never loses data offline
                localStudentDao.upsertStudent(LocalRegisteredStudentEntity.fromProfile(profile))
                prefsStore.setExplicitlyLoggedOut(false)

                val cloudRes = firestoreRepository.saveStudentProfile(profile)
                cloudRes.onFailure { err ->
                    Log.w(TAG, "Cloud registration sync issue (saved locally): ${err.message}")
                }
                _activeProfile.value = profile
                _submitState.value = RegistrationSubmitState.Saved
                onSuccess()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Registration failed", e)
                _submitState.value = RegistrationSubmitState.Error(
                    e.localizedMessage ?: "Registration failed. Please check all fields."
                )
            }
        }
    }

    fun resetSubmitState() {
        _submitState.value = RegistrationSubmitState.Idle
    }

    suspend fun markLoggedOut() {
        prefsStore.setExplicitlyLoggedOut(true)
        _activeProfile.value = null
        _submitState.value = RegistrationSubmitState.Idle
    }

    fun refreshAdminDirectory() {
        viewModelScope.launch {
            _adminCloudStatus.value = "Syncing cloud directory..."
            val result = firestoreRepository.fetchAllProfilesForAdmin()
            result.onSuccess { list ->
                _cloudAdminStudents.value = list
                _adminCloudStatus.value = "Synced ${list.size} cloud record(s) + device records"
            }.onFailure {
                _adminCloudStatus.value = "Showing device registrations (sign in with admin Google account for all-device cloud records)"
            }
        }
    }

    fun updateFounderPhoto(stateValue: String) {
        viewModelScope.launch {
            prefsStore.setFounderPhotoState(stateValue)
        }
    }

    fun updateCoFounderPhoto(stateValue: String) {
        viewModelScope.launch {
            prefsStore.setCoFounderPhotoState(stateValue)
        }
    }
}
