package com.example.data.repository

import android.util.Log
import com.example.data.model.ChapterItem
import com.example.data.model.QuestionTypeOption
import com.example.data.model.SolutionProvider
import com.example.data.model.SubjectItem
import com.example.firebase.ensureValidAppCheckToken
import com.example.firebase.formatAppCheckUserMessage
import com.example.firebase.isAppCheckTokenError
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.UnknownException
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import java.io.IOException
import java.util.concurrent.TimeoutException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "GeminiStudyRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
    "timed out",
    "timeout",
    "connection reset",
    "broken pipe",
    "unexpected end of stream",
    "eof",
    "socket",
)

class GeminiStudyRepository {

    private val academicSystemInstruction = content {
        text(
            """
            You are an expert CBSE Class 9 NCERT + Advanced educator for the Academic Session 2026–27 (NCF-SE 2023 Aligned Curriculum).
            Write crystal-clear, grammatically accurate, exam-ready educational material in clean plain text with crisp headings, numbered steps, clear formulas (using standard Unicode math symbols like ×, ÷, √, π, ², ³, θ, ≤, ≥, ≠, →), and well-spaced sections.
            Avoid raw LaTeX backslashes or messy markdown symbols so the content reads cleanly both on mobile screens and inside exported PDF sheets.
            """.trimIndent()
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = academicSystemInstruction
        )

    private val primaryModel: GenerativeModel by lazy {
        // gemini-4-hydrogen requires ThinkingLevel.LOW (MINIMAL throws HTTP 400).
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel: GenerativeModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun causeChain(throwable: Throwable): List<Throwable> =
        generateSequence(throwable) { it.cause }.toList()

    private fun hasNonTransientStatus(throwable: Throwable): Boolean =
        causeChain(throwable).any { err ->
            val msg = err.message.orEmpty().lowercase()
            NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
                "invalid argument" in msg ||
                "permission denied" in msg ||
                "api key" in msg
        }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (isAppCheckTokenError(e) || hasNonTransientStatus(e)) return false
        if (e is RequestTimeoutException || e is QuotaExceededException) return true

        val chain = causeChain(e)
        if (chain.any { it is IOException || it is TimeoutException }) {
            return true
        }

        if (e is ServerException || e is UnknownException) {
            val combinedMessage = chain.joinToString(" ") { it.message.orEmpty() }.lowercase()
            if (TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(combinedMessage) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in combinedMessage }
            ) {
                return true
            }
            // Firebase AI Logic wraps dropped SSE streams and transient transport errors as
            // UnknownException("Something unexpected happened."). Allow single failover when
            // no 400/401/403 or App Check error is present in the cause chain.
            if (e is UnknownException) {
                return true
            }
        }
        return false
    }

    private fun describeAiFailure(e: Exception): String {
        val chain = causeChain(e)
        val root = chain.lastOrNull() ?: e
        val rootClass = root::class.java.simpleName
        val rootMsg = root.localizedMessage?.takeIf {
            it.isNotBlank() && !it.equals("Something unexpected happened.", ignoreCase = true)
        }
        return when {
            chain.any { it is IOException } ->
                "Network connection was interrupted while generating content (${rootMsg ?: rootClass}). Please check your internet connection and tap retry."
            chain.any { it is TimeoutException } ->
                "The AI service took too long to respond. Please tap retry."
            e is UnknownException && rootMsg != null ->
                "AI generation encountered a temporary error ($rootMsg). Please try again."
            e is UnknownException ->
                "AI stream was interrupted unexpectedly ($rootClass). Please check your network and tap retry."
            else -> e.localizedMessage ?: "AI generation failed. Please try again."
        }
    }

    private suspend fun streamPromptWithFallback(
        prompt: String,
        onChunk: (accumulatedText: String) -> Unit
    ): String {
        suspend fun runAttempt(model: GenerativeModel): String {
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunk(buffer.toString())
                }
            }
            return buffer.toString()
        }

        var appCheckTokenRefreshed = false

        // Pre-validate App Check token BEFORE hitting Firebase AI Logic so the SDK never
        // sends a dummy/unverified placeholder token under Basic Enforcement.
        val preflightToken = ensureValidAppCheckToken(forceRefresh = false)
        if (preflightToken.isFailure) {
            appCheckTokenRefreshed = true
            Log.w(
                TAG,
                "Initial App Check token preflight failed; retrying once with forceRefresh=true",
                preflightToken.exceptionOrNull()
            )
            val forcedToken = ensureValidAppCheckToken(forceRefresh = true)
            if (forcedToken.isFailure) {
                val tokenErr = forcedToken.exceptionOrNull()
                    ?: IllegalStateException("Firebase App Check token is invalid.")
                Log.e(TAG, "Blocking AI call because valid App Check token could not be obtained", tokenErr)
                throw IllegalStateException(formatAppCheckUserMessage(tokenErr), tokenErr)
            }
        }

        while (true) {
            try {
                return withTimeout(PRIMARY_TIMEOUT_MS) { runAttempt(primaryModel) }
            } catch (e: TimeoutCancellationException) {
                currentCoroutineContext().ensureActive()
                Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
                break
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (isAppCheckTokenError(e)) {
                    if (!appCheckTokenRefreshed) {
                        appCheckTokenRefreshed = true
                        Log.w(TAG, "App Check token invalid on primary model; attempting one forced refresh", e)
                        val refreshResult = ensureValidAppCheckToken(forceRefresh = true)
                        if (refreshResult.isSuccess) {
                            continue
                        }
                        val refreshError = refreshResult.exceptionOrNull() ?: e
                        Log.e(TAG, "Forced App Check token refresh failed", refreshError)
                        throw IllegalStateException(formatAppCheckUserMessage(refreshError), refreshError)
                    }
                    Log.e(TAG, "App Check verification still failed after forced token refresh", e)
                    throw IllegalStateException(formatAppCheckUserMessage(e), e)
                }
                if (!isTransientAiFailure(e)) {
                    Log.e(TAG, "Primary model hit non-transient failure (cause=${e.cause?.javaClass?.simpleName})", e)
                    throw e
                }
                Log.w(
                    TAG,
                    "Primary model hit transient failure (${e::class.java.simpleName}, cause=${e.cause?.javaClass?.simpleName}: ${e.cause?.message}); falling back",
                    e
                )
                break
            }
        }

        while (true) {
            try {
                return withTimeout(FALLBACK_TIMEOUT_MS) { runAttempt(fallbackModel) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (isAppCheckTokenError(e)) {
                    if (!appCheckTokenRefreshed) {
                        appCheckTokenRefreshed = true
                        Log.w(TAG, "App Check token invalid on fallback model; attempting one forced refresh", e)
                        val refreshResult = ensureValidAppCheckToken(forceRefresh = true)
                        if (refreshResult.isSuccess) {
                            continue
                        }
                        val refreshError = refreshResult.exceptionOrNull() ?: e
                        Log.e(TAG, "Forced App Check token refresh failed on fallback", refreshError)
                        throw IllegalStateException(formatAppCheckUserMessage(refreshError), refreshError)
                    }
                    Log.e(TAG, "App Check verification still failed on fallback after refresh", e)
                    throw IllegalStateException(formatAppCheckUserMessage(e), e)
                }
                Log.e(TAG, "Fallback model failed (${e::class.java.simpleName}, cause=${e.cause?.javaClass?.simpleName})", e)
                if (e is UnknownException) {
                    throw IllegalStateException(describeAiFailure(e), e)
                }
                throw e
            }
        }
    }

    suspend fun generateChapterSolution(
        subject: SubjectItem,
        chapter: ChapterItem,
        provider: SolutionProvider,
        onChunk: (String) -> Unit
    ): String {
        val styleDirective = when (provider) {
            SolutionProvider.OSWAAL ->
                "Format strictly like an Oswaal CBSE 2026-27 Question Bank & Solution Book: include Stepwise Marking Scheme [1 Mark / 2 Marks / 3 Marks], 'Commonly Made Error' alerts, and 'Answering Tip' callouts."
            SolutionProvider.CHATGPT ->
                "Format like an intuitive ChatGPT tutor: explain every concept and NCERT question in friendly, easy-to-grasp step-by-step reasoning with intuitive analogies and verification checks."
            SolutionProvider.GEMINI ->
                "Format like a structured Gemini Academic Deep-Dive: give analytical step-by-step NCERT textbook solutions, clear derivations, key theorem justifications, and high-yield exam takeaways."
            SolutionProvider.ALL_IN_ONE ->
                "Format like an All in One CBSE Reference Guide: provide a concise Chapter Gist, Complete NCERT In-Text & Exercise Solutions, plus 3 Advanced HOTS (Higher Order Thinking Skills) solved questions."
            SolutionProvider.PW ->
                "Format like Physics Wallah (PW) Class 9 Foundation notes & solutions: include memorable formula tricks, 'PW Concept Booster' tips, step-by-step NCERT solutions, and 2 Advanced competitive-level solved examples."
            SolutionProvider.EDUCART ->
                "Format like Educart CBSE Competency-Focused 2026-27 Solutions: include NCERT core solutions, Assertion-Reason questions with justification, and a real-world Case-Based solved question."
        }

        val prompt = """
            CBSE Class 9 (Session 2026–27 • NCF-SE 2023 Syllabus)
            Subject: ${subject.name} (${subject.code})
            Chapter: ${chapter.numberLabel} — ${chapter.title}
            Unit & Scope: ${chapter.unitName} | Key Syllabus Topics: ${chapter.keyTopics}
            Solution Edition: ${provider.title} (${provider.badge})

            $styleDirective

            Provide complete, accurate, well-structured NCERT + Advanced solutions covering the key textbook exercises and core syllabus topics listed above.
        """.trimIndent()

        return streamPromptWithFallback(prompt, onChunk)
    }

    suspend fun generateChapterNotes(
        subject: SubjectItem,
        chapter: ChapterItem,
        onChunk: (String) -> Unit
    ): String {
        val prompt = """
            Generate COMPLETE, exam-topper Class 9 revision notes for the latest CBSE 2026–27 Syllabus.
            Subject: ${subject.name} (${subject.code})
            Chapter: ${chapter.numberLabel} — ${chapter.title}
            Unit: ${chapter.unitName} (${chapter.marksHint})
            Prescribed Topics: ${chapter.keyTopics}

            Structure the notes cleanly with these sections:
            1. CHAPTER OVERVIEW & LEARNING OBJECTIVES
            2. COMPLETE CORE CONCEPTS (Explain every single topic in the syllabus clearly with bullet points and definitions)
            3. KEY FORMULAS / LAWS / DEFINITIONS BOX (Quick-glance revision sheet)
            4. VISUAL DIAGRAM EXPLANATION (Describe a clear labelled schematic / flowchart / figure that explains the main mechanism or theorem in this chapter)
            5. STEP-BY-STEP WORKED EXAMPLES (At least 4 solved examples from Easy to Advanced level showing Given, Formula/Rule, Step-by-step Solution, and Final Answer)
            6. QUICK MEMORY TRICKS & BOARD EXAM TIPS
            7. PRACTICE CHECKLIST (5 self-test questions with brief answer hints)

            Keep formatting clean, crisp, and easy to read on screen and in PDF.
        """.trimIndent()

        return streamPromptWithFallback(prompt, onChunk)
    }

    suspend fun generateQuestionPaper(
        subject: SubjectItem,
        chapters: List<ChapterItem>,
        timeAllowed: String,
        totalMarks: Int,
        questionTypes: Set<QuestionTypeOption>,
        language: String,
        onChunk: (String) -> Unit
    ): String {
        val chapterList = chapters.joinToString("\n") { "- ${it.numberLabel}: ${it.title} (${it.keyTopics})" }
        val typesList = questionTypes.joinToString(", ") { it.label }

        val prompt = """
            Create an official, publication-ready CBSE Class 9 (Session 2026–27 • NCF-SE 2023) Question Paper.
            Language / Medium: $language (ensure 100% grammatically correct, formal exam language).
            Subject: ${subject.name} (${subject.code})
            Time Allowed: $timeAllowed
            Maximum Marks: $totalMarks
            Selected Question Types: $typesList
            Included Chapters:
            $chapterList

            STRICT REQUIREMENTS:
            1. Start with a clean Exam Header:
               CBSE CLASS 9 EXAMINATION (2026–27)
               Subject, Code, Time Allowed, Maximum Marks, and General Instructions.
            2. Organize into clearly labelled Sections (e.g., Section A: Multiple Choice Questions, Section B: Short Answer Questions, Section C: Long Answer Questions, Section D: Competency / Case-Based Questions) matching ONLY the selected question types above.
            3. Ensure the marks shown beside each question (e.g., [1 Mark], [2 Marks], [3 Marks], [4 Marks], [5 Marks]) sum up accurately to EXACTLY $totalMarks Marks!
            4. Include internal choices ("OR") where appropriate per CBSE board style.
            5. At the very end, add a clearly separated section titled "ANSWER KEY & MARKING SCHEME" with concise correct answers and key steps for self-evaluation.
        """.trimIndent()

        return streamPromptWithFallback(prompt, onChunk)
    }

    suspend fun generateVideoStudyRoadmap(
        subject: SubjectItem,
        chapter: ChapterItem,
        onChunk: (String) -> Unit
    ): String {
        val prompt = """
            Create a structured Video Lecture Study Roadmap for CBSE Class 9 (2026–27 Syllabus):
            Subject: ${subject.name} (${subject.code})
            Chapter: ${chapter.numberLabel} — ${chapter.title}
            Key Syllabus Topics: ${chapter.keyTopics}

            Provide:
            1. 5 Recommended Lecture Modules (with suggested study duration, exact concepts covered in each part, and what to note down while watching).
            2. Key Formulas / Visuals to Pause & Practice.
            3. Top 5 High-Scoring Exam Questions usually highlighted in revision lectures.
        """.trimIndent()

        return streamPromptWithFallback(prompt, onChunk)
    }
}
