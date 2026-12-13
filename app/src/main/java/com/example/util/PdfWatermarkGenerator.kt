package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class PdfExportResult(
    val internalFile: File,
    val savedToDownloads: Boolean,
    val displayFileName: String
)

object PdfWatermarkGenerator {

    private const val PAGE_WIDTH = 595 // A4 width in points (72 dpi)
    private const val PAGE_HEIGHT = 842 // A4 height in points
    private const val MARGIN_X = 42f
    private const val CONTENT_WIDTH = PAGE_WIDTH - (MARGIN_X * 2)

    fun generateWatermarkedPdf(
        context: Context,
        title: String,
        subtitle: String,
        badgeLabel: String,
        bodyText: String,
        includeConceptDiagram: Boolean = false,
        diagramTopics: List<String> = emptyList()
    ): PdfExportResult {
        val pdfDocument = PdfDocument()

        val headerBgPaint = Paint().apply { color = Color.parseColor("#0B1B3B") }
        val accentStripPaint = Paint().apply { color = Color.parseColor("#EA580C") }
        val headerTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 15f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val headerSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DBEAFE")
            textSize = 10f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F59E0B")
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val headingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0B1B3B")
            textSize = 11.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E293B")
            textSize = 10.2f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 8.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC)
        }
        val watermarkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(26, 11, 27, 59)
            textSize = 24f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val watermarkSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(30, 234, 88, 12)
            textSize = 16f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        // Pre-wrap all lines for clean pagination
        val cleanedText = bodyText
            .replace("**", "")
            .replace("### ", "")
            .replace("## ", "")
            .replace("# ", "")
        val rawParagraphs = cleanedText.split("\n")
        val styledLines = mutableListOf<Pair<String, Boolean>>() // text to isHeading

        for (para in rawParagraphs) {
            val trimmed = para.trimEnd()
            if (trimmed.isBlank()) {
                styledLines.add("" to false)
                continue
            }
            val isHeading = trimmed.startsWith("SECTION ", ignoreCase = true) ||
                trimmed.matches(Regex("^\\d+\\.\\s+[A-Z0-9 /&,()-]{4,}$")) ||
                trimmed.startsWith("ANSWER KEY", ignoreCase = true) ||
                trimmed.startsWith("GENERAL INSTRUCTIONS", ignoreCase = true) ||
                (trimmed.endsWith(":") && trimmed.length <= 65)

            val paintToUse = if (isHeading) headingPaint else bodyPaint
            val wrapped = wrapText(trimmed, paintToUse, CONTENT_WIDTH)
            wrapped.forEach { styledLines.add(it to isHeading) }
        }

        var pageNumber = 1
        var lineIndex = 0
        val totalLines = styledLines.size

        fun drawWatermark(canvas: Canvas) {
            canvas.save()
            canvas.rotate(-35f, PAGE_WIDTH / 2f, PAGE_HEIGHT / 2f)
            canvas.drawText(
                "NCERT Solution + Advanced",
                PAGE_WIDTH / 2f,
                PAGE_HEIGHT / 2f - 14f,
                watermarkPaint
            )
            canvas.drawText(
                "Powered by Ramji",
                PAGE_WIDTH / 2f,
                PAGE_HEIGHT / 2f + 14f,
                watermarkSubPaint
            )
            canvas.restore()
        }

        fun drawFooter(canvas: Canvas, pageNum: Int) {
            val linePaint = Paint().apply {
                color = Color.parseColor("#CBD5E1")
                strokeWidth = 0.8f
            }
            canvas.drawLine(MARGIN_X, PAGE_HEIGHT - 36f, PAGE_WIDTH - MARGIN_X, PAGE_HEIGHT - 36f, linePaint)
            canvas.drawText(
                "NCERT Solution + Advanced  •  Powered by Ramji  •  CBSE 2026–27",
                MARGIN_X,
                PAGE_HEIGHT - 20f,
                footerPaint
            )
            val pageStr = "Page $pageNum"
            canvas.drawText(
                pageStr,
                PAGE_WIDTH - MARGIN_X - footerPaint.measureText(pageStr),
                PAGE_HEIGHT - 20f,
                footerPaint
            )
        }

        fun drawConceptDiagramBox(canvas: Canvas, startY: Float, chapterTitle: String, topics: List<String>): Float {
            val boxHeight = 112f
            val boxRect = RectF(MARGIN_X, startY, PAGE_WIDTH - MARGIN_X, startY + boxHeight)
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#EFF6FF") }
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#1D4ED8")
                style = Paint.Style.STROKE
                strokeWidth = 1.4f
            }
            canvas.drawRoundRect(boxRect, 10f, 10f, bgPaint)
            canvas.drawRoundRect(boxRect, 10f, 10f, borderPaint)

            val centerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0B1B3B") }
            val centerTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 9.5f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            val nodeColors = listOf("#DC2626", "#059669", "#EA580C", "#2563EB")
            val centerX = PAGE_WIDTH / 2f
            val centerRect = RectF(centerX - 110f, startY + 10f, centerX + 110f, startY + 34f)
            canvas.drawRoundRect(centerRect, 8f, 8f, centerPaint)
            canvas.drawText(
                chapterTitle.take(36),
                centerX,
                startY + 25f,
                centerTextPaint
            )

            val items = topics.ifEmpty {
                listOf("Core Concepts", "Key Formulas", "Worked Examples", "Exam Practice")
            }.take(4)

            val slotWidth = (CONTENT_WIDTH - 24f) / items.size
            val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#64748B")
                strokeWidth = 1.2f
            }

            items.forEachIndexed { idx, label ->
                val nodeLeft = MARGIN_X + 12f + idx * slotWidth + 4f
                val nodeRight = nodeLeft + slotWidth - 8f
                val nodeMidX = (nodeLeft + nodeRight) / 2f
                canvas.drawLine(centerX, startY + 34f, nodeMidX, startY + 56f, linePaint)
                val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor(nodeColors[idx % nodeColors.size])
                }
                canvas.drawRoundRect(
                    RectF(nodeLeft, startY + 56f, nodeRight, startY + 96f),
                    8f,
                    8f,
                    pillPaint
                )
                val nodeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE
                    textSize = 8.2f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    textAlign = Paint.Align.CENTER
                }
                val shortLines = wrapText(label, nodeTextPaint, (nodeRight - nodeLeft) - 8f).take(2)
                shortLines.forEachIndexed { lIdx, sLine ->
                    canvas.drawText(sLine, nodeMidX, startY + 72f + lIdx * 11f, nodeTextPaint)
                }
            }

            return startY + boxHeight + 14f
        }

        do {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas

            drawWatermark(canvas)

            var cursorY: Float
            if (pageNumber == 1) {
                canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 88f, headerBgPaint)
                canvas.drawRect(0f, 84f, PAGE_WIDTH.toFloat(), 88f, accentStripPaint)
                canvas.drawText("NCERT Solution + Advanced  •  Powered by Ramji", MARGIN_X, 26f, badgePaint)
                canvas.drawText(title.take(58), MARGIN_X, 49f, headerTitlePaint)
                canvas.drawText("$badgeLabel  |  ${subtitle.take(66)}", MARGIN_X, 69f, headerSubPaint)
                cursorY = 108f

                if (includeConceptDiagram) {
                    cursorY = drawConceptDiagramBox(canvas, cursorY, title, diagramTopics)
                }
            } else {
                canvas.drawText(
                    "${title.take(54)}  •  Powered by Ramji",
                    MARGIN_X,
                    30f,
                    footerPaint
                )
                cursorY = 52f
            }

            val bottomLimit = PAGE_HEIGHT - 54f
            while (lineIndex < totalLines) {
                val (line, isHeading) = styledLines[lineIndex]
                val lineHeight = if (line.isEmpty()) 8f else if (isHeading) 18f else 14.5f
                if (cursorY + lineHeight > bottomLimit) {
                    break
                }
                if (line.isNotEmpty()) {
                    if (isHeading) cursorY += 4f
                    canvas.drawText(line, MARGIN_X, cursorY, if (isHeading) headingPaint else bodyPaint)
                }
                cursorY += lineHeight
                lineIndex++
            }

            drawFooter(canvas, pageNumber)
            pdfDocument.finishPage(page)
            pageNumber++
        } while (lineIndex < totalLines && pageNumber <= 40)

        val pdfDir = File(context.filesDir, "pdfs").apply { mkdirs() }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val safeBase = title.replace(Regex("[^a-zA-Z0-9]+"), "_").trim('_').take(36).ifEmpty { "NCERT_Study" }
        val fileName = "${safeBase}_${stamp}.pdf"
        val outFile = File(pdfDir, fileName)

        FileOutputStream(outFile).use { fos ->
            pdfDocument.writeTo(fos)
        }
        pdfDocument.close()

        // Also mirror into Downloads via zero-permission MediaStore on Android 10+ for offline access
        var savedToDownloads = false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            runCatching {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                    put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/NCERT_Solution_Advanced")
                }
                val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    context.contentResolver.openOutputStream(uri)?.use { os ->
                        outFile.inputStream().use { input -> input.copyTo(os) }
                    }
                    savedToDownloads = true
                }
            }
        }

        return PdfExportResult(
            internalFile = outFile,
            savedToDownloads = savedToDownloads,
            displayFileName = fileName
        )
    }

    fun openPdf(context: Context, file: File): Boolean {
        return runCatching {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, "Open Watermarked PDF"))
            true
        }.getOrDefault(false)
    }

    fun sharePdf(context: Context, file: File): Boolean {
        return runCatching {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "NCERT Solution + Advanced • Powered by Ramji")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, "Share Study PDF"))
            true
        }.getOrDefault(false)
    }

    private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        val result = mutableListOf<String>()
        val words = text.split(Regex("\\s+"))
        var currentLine = StringBuilder()
        for (word in words) {
            val candidate = if (currentLine.isEmpty()) word else "$currentLine $word"
            if (paint.measureText(candidate) <= maxWidth) {
                currentLine = StringBuilder(candidate)
            } else {
                if (currentLine.isNotEmpty()) {
                    result.add(currentLine.toString())
                    currentLine = StringBuilder(word)
                } else {
                    result.add(word)
                }
            }
        }
        if (currentLine.isNotEmpty()) {
            result.add(currentLine.toString())
        }
        return result
    }
}
