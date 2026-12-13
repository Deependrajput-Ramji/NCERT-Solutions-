package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.BrandPhotosState
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.PrismBlack
import com.example.ui.theme.PrismGreen
import com.example.ui.theme.PrismOrange
import com.example.ui.theme.PrismRed
import java.io.File

@Composable
fun PrismAccentBar(modifier: Modifier = Modifier, height: Dp = 4.dp) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50))
    ) {
        val colors = listOf(PrismRed, PrismGreen, PrismBlack, PrismOrange, ElectricBlue, DeepNavy)
        colors.forEach { c ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .background(c)
            )
        }
    }
}

@Composable
fun BrandAvatar(
    photoState: String,
    defaultDrawableRes: Int,
    initials: String,
    contentDescription: String,
    ringColors: List<Color>,
    size: Dp = 176.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.linearGradient(ringColors))
            .padding(5.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(DeepNavy),
            contentAlignment = Alignment.Center
        ) {
            when {
                photoState == BrandPhotosState.REMOVED_PHOTO -> {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.displayLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                photoState == BrandPhotosState.DEFAULT_PHOTO -> {
                    Image(
                        painter = painterResource(id = defaultDrawableRes),
                        contentDescription = contentDescription,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                File(photoState).exists() -> {
                    AsyncImage(
                        model = File(photoState),
                        contentDescription = contentDescription,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                else -> {
                    Image(
                        painter = painterResource(id = defaultDrawableRes),
                        contentDescription = contentDescription,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

/**
 * Interactive visual concept map diagram rendered inside Chapter Notes so students
 * see the chapter's architecture visually alongside worked examples and full text notes.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChapterConceptVisualDiagram(
    subjectName: String,
    chapterNumber: String,
    chapterTitle: String,
    keyTopics: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val parsedPillars = keyTopics
        .split(",", "•", ";", "—")
        .map { it.trim().trimEnd('.') }
        .filter { it.length >= 3 }
        .take(6)
        .ifEmpty { listOf("Core Concept", "Key Formula", "Worked Example", "Exam Application") }

    val nodeColors = listOf(PrismRed, PrismGreen, PrismOrange, ElectricBlue, DeepNavy, Color(0xFF7C3AED))

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accentColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "VISUAL CONCEPT MAP",
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Spacer(Modifier.weight(1f))
                Text(
                    text = "Powered by Ramji",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(12.dp))

            // Central Node
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(DeepNavy, accentColor)
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$subjectName • $chapterNumber",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Text(
                        text = chapterTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Connecting visual diagram branches via Canvas
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
            ) {
                val centerX = size.width / 2f
                val leftX = size.width * 0.18f
                val rightX = size.width * 0.82f
                val lineColor = accentColor.copy(alpha = 0.55f)
                drawLine(lineColor, Offset(centerX, 0f), Offset(centerX, size.height), strokeWidth = 4f, cap = StrokeCap.Round)
                drawLine(lineColor, Offset(centerX, size.height * 0.45f), Offset(leftX, size.height), strokeWidth = 3.5f, cap = StrokeCap.Round)
                drawLine(lineColor, Offset(centerX, size.height * 0.45f), Offset(rightX, size.height), strokeWidth = 3.5f, cap = StrokeCap.Round)
                drawCircle(accentColor, radius = 6f, center = Offset(centerX, size.height * 0.45f))
            }

            // Concept pillar nodes
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                parsedPillars.forEachIndexed { idx, topic ->
                    val pillColor = nodeColors[idx % nodeColors.size]
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = pillColor.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, pillColor.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(pillColor)
                            )
                            Text(
                                text = topic,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FormattedStudyTextCard(
    title: String,
    subtitle: String,
    content: String,
    isStreaming: Boolean,
    isSavedOffline: Boolean,
    onExportPdf: () -> Unit,
    onSharePdf: () -> Unit,
    onCopied: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(content))
                        onCopied()
                    },
                    modifier = Modifier.testTag("copy_study_text_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "Copy text"
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isSavedOffline && !isStreaming) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = PrismGreen.copy(alpha = 0.14f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.OfflinePin,
                                contentDescription = "Saved offline",
                                tint = PrismGreen,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Auto-Saved Offline",
                                style = MaterialTheme.typography.labelSmall,
                                color = PrismGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                if (isStreaming) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ElectricBlue.copy(alpha = 0.14f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "Generating",
                                tint = ElectricBlue,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Generating live...",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricBlue,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            Spacer(Modifier.height(12.dp))

            // Full readable text right below ("koi bhi chizz generate ho bo sb niche text me pura aajaye")
            SelectionContainer {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    val cleanedLines = content
                        .replace("**", "")
                        .replace("### ", "")
                        .replace("## ", "")
                        .replace("# ", "")
                        .split("\n")

                    cleanedLines.forEach { rawLine ->
                        val trimmed = rawLine.trimEnd()
                        if (trimmed.isBlank()) {
                            Spacer(Modifier.height(4.dp))
                        } else {
                            val isHeaderLine =
                                trimmed.startsWith("SECTION ", ignoreCase = true) ||
                                    trimmed.matches(Regex("^\\d+\\.\\s+[A-Z0-9 /&,()-]{4,}$")) ||
                                    trimmed.startsWith("ANSWER KEY", ignoreCase = true) ||
                                    trimmed.startsWith("GENERAL INSTRUCTIONS", ignoreCase = true) ||
                                    (trimmed.endsWith(":") && trimmed.length <= 58)
                            Text(
                                text = trimmed,
                                style = if (isHeaderLine) {
                                    MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                } else {
                                    MaterialTheme.typography.bodyMedium.copy(
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            )
                        }
                    }
                }
            }

            if (!isStreaming && content.isNotBlank()) {
                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onExportPdf,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("export_watermarked_pdf_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepNavy),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PictureAsPdf,
                            contentDescription = "Open PDF",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Open PDF (Powered by Ramji)", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = onSharePdf,
                        modifier = Modifier.testTag("share_watermarked_pdf_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Share PDF",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = PrismOrange,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Watermark included: NCERT Solution + Advanced • Powered by Ramji",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
