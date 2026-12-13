package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Notes
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.local.OfflineMaterialEntity
import com.example.ui.components.ChapterConceptVisualDiagram
import com.example.ui.components.FormattedStudyTextCard
import com.example.ui.components.PrismAccentBar
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.PrismGreen
import com.example.ui.theme.PrismOrange
import com.example.ui.theme.PrismRed
import com.example.util.PdfWatermarkGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfflineLibraryScreen(
    materials: List<OfflineMaterialEntity>,
    onDeleteMaterial: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedFilter by rememberSaveable { mutableStateOf("ALL") }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var readingMaterialId by rememberSaveable { mutableStateOf<String?>(null) }

    val readingItem = remember(materials, readingMaterialId) {
        materials.firstOrNull { it.id == readingMaterialId }
    }

    BackHandler(enabled = readingItem != null) {
        readingMaterialId = null
    }

    val filtered = remember(materials, selectedFilter, searchQuery) {
        materials.filter { item ->
            val matchesFilter = selectedFilter == "ALL" || item.materialType == selectedFilter
            val matchesQuery = searchQuery.isBlank() ||
                item.chapterTitle.contains(searchQuery, ignoreCase = true) ||
                item.subjectName.contains(searchQuery, ignoreCase = true) ||
                item.subtitle.contains(searchQuery, ignoreCase = true)
            matchesFilter && matchesQuery
        }
    }

    fun exportItemPdf(item: OfflineMaterialEntity, shareOnly: Boolean) {
        scope.launch {
            val res = withContext(Dispatchers.IO) {
                PdfWatermarkGenerator.generateWatermarkedPdf(
                    context = context,
                    title = "${item.subjectName} • ${item.chapterTitle}",
                    subtitle = item.subtitle,
                    badgeLabel = item.materialType,
                    bodyText = item.content,
                    includeConceptDiagram = item.materialType == "NOTES"
                )
            }
            if (shareOnly) {
                PdfWatermarkGenerator.sharePdf(context, res.internalFile)
            } else {
                PdfWatermarkGenerator.openPdf(context, res.internalFile)
                snackbarHostState.showSnackbar("Watermarked PDF opened (Powered by Ramji)")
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
                                text = if (readingItem != null) readingItem.chapterTitle else "Offline Study Library",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (readingItem != null) "${readingItem.subjectName} • Available 100% Offline"
                                else "All generated Notes, Solutions & Papers auto-saved offline",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFDBEAFE)
                            )
                        }
                    },
                    navigationIcon = {
                        if (readingItem != null) {
                            IconButton(
                                onClick = { readingMaterialId = null },
                                modifier = Modifier.testTag("offline_reader_back_button")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to list")
                            }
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
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (readingItem != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)
                        .align(Alignment.TopCenter)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (readingItem.materialType == "NOTES") {
                        ChapterConceptVisualDiagram(
                            subjectName = readingItem.subjectName,
                            chapterNumber = readingItem.subjectCode,
                            chapterTitle = readingItem.chapterTitle,
                            keyTopics = readingItem.subtitle,
                            accentColor = PrismGreen
                        )
                    }
                    FormattedStudyTextCard(
                        title = "${readingItem.subjectName} • ${readingItem.chapterTitle}",
                        subtitle = readingItem.subtitle,
                        content = readingItem.content,
                        isStreaming = false,
                        isSavedOffline = true,
                        onExportPdf = { exportItemPdf(readingItem, shareOnly = false) },
                        onSharePdf = { exportItemPdf(readingItem, shareOnly = true) },
                        onCopied = {
                            scope.launch { snackbarHostState.showSnackbar("Copied to clipboard") }
                        }
                    )
                    Spacer(Modifier.height(24.dp))
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp)
                        .align(Alignment.TopCenter)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search saved notes, solutions, papers...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .testTag("offline_search_input")
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val filters = listOf(
                            "ALL" to "All (${materials.size})",
                            "NOTES" to "Notes",
                            "SOLUTION" to "Solutions",
                            "PAPER" to "Papers"
                        )
                        filters.forEach { (key, label) ->
                            FilterChip(
                                selected = selectedFilter == key,
                                onClick = { selectedFilter = key },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DeepNavy,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    if (filtered.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.OfflinePin,
                                    contentDescription = null,
                                    tint = PrismGreen.copy(alpha = 0.7f),
                                    modifier = Modifier.size(54.dp)
                                )
                                Text(
                                    text = "Your Offline Library is Ready",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Every Solution, Chapter Note, and Question Paper you generate is automatically saved here for 100% offline reading anytime.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        val dateFormatter = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(filtered, key = { it.id }) { item ->
                                val (badgeColor, badgeIcon) = when (item.materialType) {
                                    "SOLUTION" -> PrismOrange to Icons.Rounded.MenuBook
                                    "PAPER" -> ElectricBlue to Icons.Rounded.Description
                                    else -> PrismGreen to Icons.Rounded.Notes
                                }
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(18.dp))
                                        .clickable { readingMaterialId = item.id }
                                        .testTag("offline_item_${item.id}"),
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.35f))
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
                                            color = badgeColor.copy(alpha = 0.14f)
                                        ) {
                                            Icon(
                                                imageVector = badgeIcon,
                                                contentDescription = item.materialType,
                                                tint = badgeColor,
                                                modifier = Modifier.padding(10.dp).size(24.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = item.materialType,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = badgeColor,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "• ${item.subjectName}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Text(
                                                text = item.chapterTitle,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${item.subtitle} • ${dateFormatter.format(Date(item.savedAtMillis))}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        IconButton(
                                            onClick = { onDeleteMaterial(item.id) },
                                            modifier = Modifier.testTag("delete_offline_${item.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "Delete saved item",
                                                tint = PrismRed.copy(alpha = 0.75f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
