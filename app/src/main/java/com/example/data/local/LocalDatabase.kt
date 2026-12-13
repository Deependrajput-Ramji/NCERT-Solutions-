package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.BrandPhotosState
import com.example.data.model.StudentProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.appDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ncert_advanced_prefs"
)

@Entity(tableName = "offline_materials")
data class OfflineMaterialEntity(
    @PrimaryKey val id: String,
    val ownerUid: String,
    val materialType: String, // SOLUTION, NOTES, PAPER
    val subjectCode: String,
    val subjectName: String,
    val chapterTitle: String,
    val subtitle: String,
    val content: String,
    val savedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "local_registered_students")
data class LocalRegisteredStudentEntity(
    @PrimaryKey val userId: String,
    val firstName: String,
    val lastName: String,
    val studentClass: String,
    val section: String,
    val phoneNumber: String,
    val phoneVerified: Boolean,
    val googleEmail: String,
    val studyPin: String,
    val acceptedTerms: Boolean,
    val registeredAtMillis: Long = System.currentTimeMillis()
) {
    fun toStudentProfile(): StudentProfile = StudentProfile(
        id = userId,
        userId = userId,
        firstName = firstName,
        lastName = lastName,
        studentClass = studentClass,
        section = section,
        phoneNumber = phoneNumber,
        phoneVerified = phoneVerified,
        googleEmail = googleEmail,
        studyPin = studyPin,
        acceptedTerms = acceptedTerms
    )

    companion object {
        fun fromProfile(profile: StudentProfile): LocalRegisteredStudentEntity =
            LocalRegisteredStudentEntity(
                userId = profile.userId,
                firstName = profile.firstName,
                lastName = profile.lastName,
                studentClass = profile.studentClass,
                section = profile.section,
                phoneNumber = profile.phoneNumber,
                phoneVerified = profile.phoneVerified,
                googleEmail = profile.googleEmail,
                studyPin = profile.studyPin,
                acceptedTerms = profile.acceptedTerms,
                registeredAtMillis = System.currentTimeMillis()
            )
    }
}

@Dao
interface OfflineMaterialDao {
    @Query("SELECT * FROM offline_materials WHERE ownerUid = :uid ORDER BY savedAtMillis DESC")
    fun observeMaterialsForUser(uid: String): Flow<List<OfflineMaterialEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMaterial(material: OfflineMaterialEntity)

    @Query("DELETE FROM offline_materials WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface LocalStudentDao {
    @Query("SELECT * FROM local_registered_students ORDER BY registeredAtMillis DESC")
    fun observeAllStudents(): Flow<List<LocalRegisteredStudentEntity>>

    @Query("SELECT * FROM local_registered_students WHERE userId = :uid LIMIT 1")
    fun observeStudent(uid: String): Flow<LocalRegisteredStudentEntity?>

    @Query("SELECT * FROM local_registered_students WHERE userId = :uid LIMIT 1")
    suspend fun getStudentOnce(uid: String): LocalRegisteredStudentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStudent(student: LocalRegisteredStudentEntity)

    @Query("DELETE FROM local_registered_students WHERE userId = :uid")
    suspend fun deleteStudent(uid: String)
}

@Database(
    entities = [OfflineMaterialEntity::class, LocalRegisteredStudentEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppLocalDatabase : RoomDatabase() {
    abstract fun offlineMaterialDao(): OfflineMaterialDao
    abstract fun localStudentDao(): LocalStudentDao

    companion object {
        @Volatile
        private var INSTANCE: AppLocalDatabase? = null

        fun getInstance(context: Context): AppLocalDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppLocalDatabase::class.java,
                    "ncert_advanced_offline.db"
                ).build().also { INSTANCE = it }
            }
    }
}

class AppPreferencesStore(private val context: Context) {
    private val keyFounderPhoto = stringPreferencesKey("founder_photo_state")
    private val keyCoFounderPhoto = stringPreferencesKey("cofounder_photo_state")
    private val keyExplicitlyLoggedOut = booleanPreferencesKey("explicitly_logged_out")

    val brandPhotosFlow: Flow<BrandPhotosState> = context.appDataStore.data.map { prefs ->
        BrandPhotosState(
            founderPhotoState = prefs[keyFounderPhoto] ?: BrandPhotosState.DEFAULT_PHOTO,
            coFounderPhotoState = prefs[keyCoFounderPhoto] ?: BrandPhotosState.DEFAULT_PHOTO
        )
    }

    val explicitlyLoggedOutFlow: Flow<Boolean> = context.appDataStore.data.map { prefs ->
        prefs[keyExplicitlyLoggedOut] ?: false
    }

    suspend fun setFounderPhotoState(value: String) {
        context.appDataStore.edit { it[keyFounderPhoto] = value }
    }

    suspend fun setCoFounderPhotoState(value: String) {
        context.appDataStore.edit { it[keyCoFounderPhoto] = value }
    }

    suspend fun setExplicitlyLoggedOut(loggedOut: Boolean) {
        context.appDataStore.edit { it[keyExplicitlyLoggedOut] = loggedOut }
    }
}
