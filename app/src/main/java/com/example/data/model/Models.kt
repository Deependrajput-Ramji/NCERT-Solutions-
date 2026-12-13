package com.example.data.model

import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.PrismGreen
import com.example.ui.theme.PrismOrange
import com.example.ui.theme.PrismRed
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SectionAgniColor
import com.example.ui.theme.SectionAirColor
import com.example.ui.theme.SectionEarthColor
import com.example.ui.theme.SectionSkyColor
import com.example.ui.theme.SectionWaterColor
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class StudentProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val studentClass: String = "Class 9",
    val section: String = "Earth",
    val phoneNumber: String = "",
    val phoneVerified: Boolean = false,
    val googleEmail: String = "",
    val studyPin: String = "",
    val acceptedTerms: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val fullName: String
        get() = listOf(firstName.trim(), lastName.trim()).filter { it.isNotEmpty() }.joinToString(" ")
}

@Keep
@IgnoreExtraProperties
data class SavedStudyMaterial(
    @DocumentId val id: String = "",
    val userId: String = "",
    val materialType: String = "NOTES",
    val subjectCode: String = "",
    val subjectName: String = "",
    val chapterTitle: String = "",
    val subtitle: String = "",
    val content: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class StudySection(val label: String, val tagline: String, val accentColor: Color) {
    EARTH("Earth", "Grounded & Steady", SectionEarthColor),
    WATER("Water", "Adaptive & Clear", SectionWaterColor),
    SKY("Sky", "Limitless Vision", SectionSkyColor),
    AGNI("Agni", "Focused Energy", SectionAgniColor),
    AIR("Air", "Swift & Sharp", SectionAirColor);

    companion object {
        fun fromLabel(label: String): StudySection =
            entries.firstOrNull { it.label.equals(label, ignoreCase = true) } ?: EARTH
    }
}

enum class SolutionProvider(
    val title: String,
    val badge: String,
    val description: String,
    val accentColor: Color
) {
    OSWAAL(
        title = "Oswaal Solution",
        badge = "Exam Marking Scheme",
        description = "Board-pattern stepwise answers, examiner tips & common mistakes to avoid.",
        accentColor = PrismOrange
    ),
    CHATGPT(
        title = "ChatGPT Solution",
        badge = "Simple & Intuitive",
        description = "Easy step-by-step conversational walkthroughs with everyday intuition.",
        accentColor = PrismGreen
    ),
    GEMINI(
        title = "Gemini Solution",
        badge = "Deep Conceptual",
        description = "Structured analytical derivations, visual reasoning & NCERT exercise mastery.",
        accentColor = ElectricBlue
    ),
    ALL_IN_ONE(
        title = "All in One",
        badge = "Complete Reference",
        description = "Full chapter gist + NCERT textbook exercises + Extra HOTS problems.",
        accentColor = RoyalBlue
    ),
    PW(
        title = "PW Solution",
        badge = "Concept & Tricks",
        description = "High-energy shortcut tricks, formula mnemonics & NCERT + Advanced drills.",
        accentColor = Color(0xFF1E293B)
    ),
    EDUCART(
        title = "Educart Solution",
        badge = "Competency 2026-27",
        description = "NCF-SE 2023 case-based, assertion-reason & real-life competency answers.",
        accentColor = PrismRed
    )
}

enum class QuestionTypeOption(val label: String, val shortCode: String) {
    MCQ("MCQ (1 Mark)", "MCQ"),
    SHORT("Short Answer (2–3 Marks)", "Short"),
    LONG("Long Answer (5 Marks)", "Long"),
    COMPETENCY("Competency / Case-Based (4 Marks)", "Competency")
}

data class ChapterItem(
    val id: String,
    val numberLabel: String,
    val title: String,
    val unitName: String,
    val marksHint: String,
    val keyTopics: String
)

data class SubjectItem(
    val id: String,
    val code: String,
    val name: String,
    val shortName: String,
    val category: String,
    val marksSplit: String,
    val accentColor: Color,
    val chapters: List<ChapterItem>
)

data class TeamMember(
    val rank: Int,
    val name: String,
    val role: String,
    val accentColor: Color
)

data class BrandPhotosState(
    val founderPhotoState: String = DEFAULT_PHOTO,
    val coFounderPhotoState: String = DEFAULT_PHOTO
) {
    companion object {
        const val DEFAULT_PHOTO = "DEFAULT"
        const val REMOVED_PHOTO = "REMOVED"
    }
}
