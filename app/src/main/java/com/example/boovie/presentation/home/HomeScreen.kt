package com.example.boovie.presentation.home

import android.media.MediaMetadataRetriever
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.boovie.domain.model.Audiobook
import com.example.boovie.presentation.navigation.BottomNavBar
import com.example.boovie.presentation.navigation.Screen
import com.example.boovie.presentation.theme.*
import com.example.boovie.presentation.util.formatDuration
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    onNavigateToPlayer: (Long) -> Unit,
    onNavigateToEdit: (Long) -> Unit,
    onNavigateToEditNew: () -> Unit,
    navController: NavController,

    viewModel: HomeViewModel = hiltViewModel()
) {

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current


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
            val title = retriever.extractMetadata(
                MediaMetadataRetriever.METADATA_KEY_TITLE
            )

            val displayName = title
                ?: context.contentResolver.query(uri, null, null, null, null)
                    ?.use { cursor ->
                        cursor.moveToFirst()
                        val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                        if (nameIndex >= 0) cursor.getString(nameIndex) else null
                    }
                ?: "No Title"

            viewModel.onFilePicked(uri, displayName, durationMs)
        } finally {
            retriever.release()
        }
    }

    state.bookToDelete?.let { book ->
        AlertDialog(
            onDismissRequest = viewModel::dismissDeleteDialog,
            containerColor = Stone800,
            shape = RoundedCornerShape(20.dp),
            title = { Text("Delete book?", color = Stone100) },
            text = {
                Text(
                    "«${book.title}» Delete book from app library.",
                    color = Stone400
                )
            },
            confirmButton = {
                TextButton(onClick = viewModel::confirmDelete) {
                    Text("Delete", color = ErrorRed, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissDeleteDialog) {
                    Text("Cancel", color = Stone400)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Stone900)
            .statusBarsPadding()
    ) {
        if (state.isSelectionMode) {
            SelectionTopBar(
                count = state.selectedIds.size,
                onDeleteSelected = viewModel::deleteSelected,
                onCancel = viewModel::exitSelectionMode
            )
        } else {
            HomeTopBar(
                onSearchClick = { navController.navigate(Screen.Search.route) }
            )
        }

        NavTabs()

        Box(modifier = Modifier.weight(1f)) {
            when {
                state.isLoading -> {
                    CircularProgressIndicator(
                        color = Gold400,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                state.audiobooks.isEmpty() -> {
                    EmptyLibraryPlaceholder(
                        onAddClick = onNavigateToEditNew,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = state.audiobooks,
                            key = { it.id }
                        ) { book ->
                            AudiobookCard(
                                audiobook = book,
                                isSelected = book.id in state.selectedIds,
                                isSelectionMode = state.isSelectionMode,
                                onOpenPlayer = { onNavigateToPlayer(book.id) },
                                onEditClick = { onNavigateToEdit(book.id) },
                                onDeleteClick = { viewModel.showDeleteDialog(book) },
                                onLongClick = { viewModel.enterSelectionMode(book.id) },
                                onToggleSelect = { viewModel.toggleSelection(book.id) },
                                modifier = Modifier.animateItem()
                            )
                        }
                    }
                }
            }

            state.errorMessage?.let { msg ->
                Snackbar(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp),
                    action = {
                        TextButton(onClick = viewModel::clearError) {
                            Text("OK", color = Gold400)
                        }
                    },
                    containerColor = Stone800
                ) {
                    Text(msg, color = Stone100)
                }
            }
        }

        Box {
            BottomNavBar(navController = navController)
            if (!state.isSelectionMode) {
                FloatingActionButton(
                    onClick = { onNavigateToEditNew() },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-16).dp, y = (-72).dp),
                    containerColor = Gold400,
                    contentColor = Stone900,
                    shape = CircleShape
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add book")
                }
            }
        }
    }
}


@Composable
private fun HomeTopBar(onSearchClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Default.Headphones, contentDescription = null,
                tint = Gold400, modifier = Modifier.size(24.dp))
            Text("Boowie", style = MaterialTheme.typography.headlineSmall,
                color = Gold400, fontWeight = FontWeight.SemiBold)
        }
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Stone800)
                .clickable(onClick = onSearchClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Search, contentDescription = "Search",
                tint = Stone200, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun SelectionTopBar(count: Int, onDeleteSelected: () -> Unit, onCancel: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Stone800)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IconButton(onClick = onCancel) {
                Icon(Icons.Default.Close, contentDescription = "Cancel", tint = Stone100)
            }
            Text("Select: $count", color = Stone100, fontWeight = FontWeight.Medium)
        }
        IconButton(onClick = onDeleteSelected) {
            Icon(Icons.Default.Delete, contentDescription = "Delete selected", tint = ErrorRed)
        }
    }
}

@Composable
private fun NavTabs() {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Library", "Latest", "Notes")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Stone800)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        tabs.forEachIndexed { index, title ->
            val isActive = selectedTab == index
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (isActive) Stone700 else Color.Transparent)
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    ) { selectedTab = index }
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    color = if (isActive) Gold300 else Stone400,
                    fontWeight = if (isActive) FontWeight.Medium else FontWeight.Normal
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AudiobookCard(
    audiobook: Audiobook,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    onOpenPlayer: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onLongClick: () -> Unit,
    onToggleSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardBg by animateColorAsState(
        targetValue = if (isSelected) Stone700 else Stone800,
        label = "cardBg"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = {
                    if (isSelectionMode) onToggleSelect() else onOpenPlayer()
                },
                onLongClick = {
                    if (!isSelectionMode) onLongClick()
                }
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isSelectionMode) {
                Checkbox(
                    checked = isSelected,
                    onCheckedChange = { onToggleSelect() },
                    colors = CheckboxDefaults.colors(
                        checkedColor = Gold400,
                        uncheckedColor = Stone400
                    )
                )
            }

            BookCoverSmall(coverPath = audiobook.coverPath)

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = audiobook.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Stone100,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = audiobook.author,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Stone400,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { audiobook.progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = Gold400,
                    trackColor = Stone700
                )
                Text(
                    text = if (audiobook.progressMs > 0)
                        "Left ${formatDuration(audiobook.durationMs - audiobook.progressMs)}"
                    else
                        formatDuration(audiobook.durationMs),
                    fontSize = 11.sp,
                    color = Stone400
                )
            }

            if (!isSelectionMode) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Stone700)
                            .clickable(onClick = onOpenPlayer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Listen",
                            tint = Gold400, modifier = Modifier.size(14.dp))
                    }
                    IconButton(
                        onClick = onEditClick,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit",
                            tint = Stone400, modifier = Modifier.size(16.dp))
                    }
                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete",
                            tint = Stone400, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun BookCoverSmall(coverPath: String?, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(72.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Stone700),
        contentAlignment = Alignment.Center
    ) {
        if (coverPath != null) {
            AsyncImage(
                model = coverPath,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                contentDescription = null,
                tint = Gold400,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

@Composable
private fun EmptyLibraryPlaceholder(onAddClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),

        horizontalAlignment = Alignment.CenterHorizontally,

        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Headphones,
            contentDescription = null,
            tint = Gold400.copy(alpha = 0.5f),
            modifier = Modifier.size(80.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Library is empty",
            style = MaterialTheme.typography.headlineSmall,
            color = Stone400
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Press + for add new book",
            style = MaterialTheme.typography.bodyMedium,
            color = Stone400.copy(alpha = 0.6f)
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedButton(
            onClick = onAddClick,
            border = androidx.compose.foundation.BorderStroke(1.dp, Gold400),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                tint = Gold400,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text("Add Book", color = Gold400)
        }
    }
}
