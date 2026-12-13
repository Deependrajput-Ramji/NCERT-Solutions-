package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.SavedStudyMaterial
import com.example.data.model.StudentProfile
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    fun observeStudentProfile(userId: String): Flow<StudentProfile?> = flow {
        if (userId.isBlank()) {
            emit(null)
            return@flow
        }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            StudentProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(ex, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun getStudentProfileOnce(userId: String): Result<StudentProfile?> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user profile lookup." }
            val doc = db.collection("users").document(userId).get().await()
            val profile = if (doc.exists()) {
                doc.toObject(
                    StudentProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            } else {
                null
            }
            Result.success(profile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun saveStudentProfile(profile: StudentProfile): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Google Sign-In required before saving registration."))
        val path = "users/$uid"
        return try {
            val cleanFirst = profile.firstName.trim().take(60)
            val cleanLast = profile.lastName.trim().take(60)
            val cleanPhone = profile.phoneNumber.filter { it.isDigit() || it == '+' }.take(15)
            val cleanEmail = profile.googleEmail.trim().take(120)
            val cleanPin = profile.studyPin.trim().take(40)
            val cleanClass = if (profile.studentClass == "Class 10") "Class 10" else "Class 9"
            val validSections = setOf("Earth", "Water", "Sky", "Agni", "Air")
            val cleanSection = if (profile.section in validSections) profile.section else "Earth"

            require(cleanFirst.isNotEmpty() && cleanLast.isNotEmpty()) { "First and last name are required." }
            require(cleanPhone.length in 10..15) { "Valid 10-digit phone number is required." }
            require(cleanEmail.length >= 3) { "Valid Google ID email is required." }
            require(cleanPin.isNotEmpty()) { "Registration password is required." }
            require(profile.acceptedTerms) { "Terms and Policy must be accepted." }

            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()

            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "firstName" to cleanFirst,
                        "lastName" to cleanLast,
                        "studentClass" to cleanClass,
                        "section" to cleanSection,
                        "phoneNumber" to cleanPhone,
                        "phoneVerified" to profile.phoneVerified,
                        "googleEmail" to cleanEmail,
                        "studyPin" to cleanPin,
                        "acceptedTerms" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "firstName" to cleanFirst,
                        "lastName" to cleanLast,
                        "studentClass" to cleanClass,
                        "section" to cleanSection,
                        "phoneNumber" to cleanPhone,
                        "phoneVerified" to profile.phoneVerified,
                        "googleEmail" to cleanEmail,
                        "studyPin" to cleanPin,
                        "acceptedTerms" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun fetchAllProfilesForAdmin(): Result<List<StudentProfile>> {
        val path = "users"
        return try {
            requireUserId()
            val snap = db.collection("users").get().await()
            val profiles = snap.toObjects(
                StudentProfile::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
            Result.success(profiles)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    fun observeSavedMaterials(userId: String): Flow<List<SavedStudyMaterial>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/savedMaterials"
        emitAll(
            db.collection("users").document(userId).collection("savedMaterials")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        SavedStudyMaterial::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveStudyMaterial(materialId: String, material: SavedStudyMaterial): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("User must be signed in before cloud sync."))
        val safeDocId = materialId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        val path = "users/$uid/savedMaterials/$safeDocId"
        return try {
            val docRef = db.collection("users").document(uid)
                .collection("savedMaterials").document(safeDocId)

            val validType = when (material.materialType) {
                "SOLUTION", "NOTES", "PAPER" -> material.materialType
                else -> "NOTES"
            }
            val cleanContent = material.content.trim().take(99_000)
            require(cleanContent.isNotEmpty()) { "Content cannot be empty." }

            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "subtitle" to material.subtitle.trim().take(160).ifEmpty { "Study Material" },
                        "content" to cleanContent,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "materialType" to validType,
                        "subjectCode" to material.subjectCode.trim().take(30).ifEmpty { "CBSE" },
                        "subjectName" to material.subjectName.trim().take(100).ifEmpty { "Subject" },
                        "chapterTitle" to material.chapterTitle.trim().take(160).ifEmpty { "Chapter" },
                        "subtitle" to material.subtitle.trim().take(160).ifEmpty { "Study Material" },
                        "content" to cleanContent,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteStudyMaterial(materialId: String): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("User must be signed in."))
        val safeDocId = materialId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        val path = "users/$uid/savedMaterials/$safeDocId"
        return try {
            db.collection("users").document(uid)
                .collection("savedMaterials").document(safeDocId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
