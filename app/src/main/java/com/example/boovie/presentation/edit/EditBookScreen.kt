package com.example.boovie.presentation.edit

import android.media.MediaMetadataRetriever
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.boovie.presentation.navigation.Screen
import com.example.boovie.presentation.theme.*
import com.example.boovie.presentation.util.formatDuration

@Composable
fun EditBookScreen(
    audiobookId: Long,
    onNavigateBack: () -> Unit,
    viewModel: EditBookViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) onNavigateBack()
    }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        context.contentResolver.takePersistableUriPermission(
            uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
        )
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, uri)
            val durationMs = retriever.extractMetadata(
                MediaMetadataRetriever.METADATA_KEY_DURATION
            )?.toLongOrNull() ?: 0L
            val tagTitle = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
            val fileName = context.contentResolver
                .query(uri, null, null, null, null)
                ?.use { c ->
                    c.moveToFirst()
                    val idx = c.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) c.getString(idx) else null
                } ?: "No Title"
            viewModel.onFilePicked(uri.toString(), tagTitle ?: fileName, durationMs)
        } finally {
            retriever.release()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Stone900)
            .statusBarsPadding()
    ) {
        // ── Шапка ──────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Stone100)
            }
            Text(
                text = if (state.isNewBook) "Add book" else "Edit",
                style = MaterialTheme.typography.titleMedium,
                color = Stone200
            )

            TextButton(onClick = viewModel::save) {
                Text("Save", color = Gold400, fontWeight = FontWeight.SemiBold)
            }
        }

        HorizontalDivider(color = Stone700)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            BowieTextField(
                value = state.title,
                onValueChange = viewModel::onTitleChange,
                label = "Book Title",
                placeholder = "Example: \"Harry Potter and the Prisoner of Azkaban\""
            )

            BowieTextField(
                value = state.author,
                onValueChange = viewModel::onAuthorChange,
                label = "Author",
                placeholder = "Example: \"J.K. Rowling\""
            )

            BowieTextField(
                value = state.notes,
                onValueChange = viewModel::onNotesChange,
                label = "Notes",
                placeholder = "Note...",
                minLines = 3
            )

            if (state.isNewBook) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Аудиофайл", color = Stone400,
                        style = MaterialTheme.typography.bodySmall)
                    OutlinedButton(
                        onClick = {
                            filePicker.launch(
                                arrayOf("audio/mpeg", "audio/mp4",
                                    "audio/aac", "audio/ogg", "audio/wav")
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp, if (state.filePath.isNotBlank()) Gold400 else Stone600
                        )
                    ) {
                        Icon(
                            if (state.filePath.isNotBlank()) Icons.Default.CheckCircle
                            else Icons.Default.AudioFile,
                            contentDescription = null,
                            tint = if (state.filePath.isNotBlank()) Gold400 else Stone400
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (state.filePath.isNotBlank())
                                "File selected.· ${formatDuration(state.durationMs)}"
                            else "Select file",
                            color = if (state.filePath.isNotBlank()) Gold400 else Stone400
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Stone800, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.AudioFile, contentDescription = null,
                        tint = Stone400, modifier = Modifier.size(20.dp))
                    Column {
                        Text("Audiofile", color = Stone400,
                            style = MaterialTheme.typography.bodySmall)
                        Text("Duration: ${formatDuration(state.durationMs)}",
                            color = Stone100, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            state.error?.let { err ->
                Text(err, color = ErrorRed, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun BowieTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    minLines: Int = 1
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = Stone400) },
        placeholder = { Text(placeholder, color = Stone600) },
        modifier = Modifier.fillMaxWidth(),
        minLines = minLines,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Gold400,
            unfocusedBorderColor = Stone700,
            focusedTextColor = Stone100,
            unfocusedTextColor = Stone100,
            cursorColor = Gold400,
            focusedContainerColor = Stone800,
            unfocusedContainerColor = Stone800
        )
    )
}
