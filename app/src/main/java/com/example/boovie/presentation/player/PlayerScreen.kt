package com.example.boovie.presentation.player

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.boovie.domain.model.Audiobook
import com.example.boovie.presentation.navigation.BottomNavBar
import com.example.boovie.presentation.theme.*
import java.util.concurrent.TimeUnit

import androidx.compose.ui.graphics.Color

data class PlayerUiState(
    val audiobook: Audiobook = Audiobook(
        title = "The Overstory",
        author = "Richard Powers",
        filePath = "",
        coverPath = null,
        durationMs = 79200000L, // 22h
        progressMs = 5013000L    // ~1h 23m progressed
    ),
    val isPlaying: Boolean = true,
    val playbackSpeed: Float = 1.0f
)

@Composable
fun PlayerScreen(
    audiobookId: Long,
    onNavigateBack: () -> Unit,
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val uiState = remember { PlayerUiState() }
    val book = uiState.audiobook


    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(
            Stone800,
            Stone900
        )
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundGradient)
            .padding(horizontal = 24.dp)
            .systemBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PlayerTopBar(onNavigateBack = onNavigateBack)

        Spacer(modifier = Modifier.weight(0.1f))

        BookCoverWithPlaceholder(book = book)

        Spacer(modifier = Modifier.weight(0.1f))

        Text(
            text = book.title,
            color = Stone50,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = book.author,
            color = Stone400,
            fontSize = 18.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.weight(0.1f))

        PlayerSlider(
            progressMs = book.progressMs,
            durationMs = book.durationMs,
            onSeek = { /* TODO: Передать во ViewModel */ }
        )

        Spacer(modifier = Modifier.weight(0.15f))

        PlaybackControls(
            isPlaying = uiState.isPlaying,
            onPlayPauseClick = { /* TODO */ },
            onRewindClick = { /* TODO */ },
            onForwardClick = { /* TODO */ }
        )

        Spacer(modifier = Modifier.weight(0.2f))

        BottomUtilitiesRow(playbackSpeed = uiState.playbackSpeed)

        Spacer(modifier = Modifier.height(16.dp))
    }
}


@Composable
fun BookCoverWithPlaceholder(book: Audiobook) {

    @Composable
    fun BoovieCoverPlaceholder() {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Ivy700),
            contentAlignment = Alignment.Center
        ) {

            Icon(
                imageVector = Icons.Default.ImportContacts,
                contentDescription = "Generic Book Icon",
                tint = Gold400,
                modifier = Modifier.size(120.dp)
            )
        }
    }

      Box(
        modifier = Modifier
            .fillMaxWidth(0.85f)
            .aspectRatio(1f)
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, Stone700, RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (book.coverPath != null) {
            AsyncImage(
                model = book.coverPath,
                contentDescription = "Cover of ${book.title}",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            BoovieCoverPlaceholder()
        }
    }
}


@Composable
fun PlayerTopBar(onNavigateBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onNavigateBack,
            modifier = Modifier
                .background(Stone800.copy(alpha = 0.5f), CircleShape)
                .size(40.dp)
        ) {
            Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Minimize", tint = Stone100)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IconButton(onClick = { /* TODO */ }) {
                Icon(Icons.Rounded.Share, contentDescription = "Share", tint = Stone200)
            }
            IconButton(onClick = { /* TODO */ }) {
                Icon(Icons.Rounded.MoreVert, contentDescription = "Options", tint = Stone200)
            }
        }
    }
}

@Composable
fun PlayerSlider(
    progressMs: Long,
    durationMs: Long,
    onSeek: (Float) -> Unit
) {

    var currentProgressFraction by remember { mutableFloatStateOf(if (durationMs > 0) progressMs.toFloat() / durationMs.toFloat() else 0f) }

    Column {
        Slider(
            value = currentProgressFraction,
            onValueChange = { currentProgressFraction = it },
            onValueChangeFinished = { onSeek(currentProgressFraction) },
            colors = SliderDefaults.colors(
                thumbColor = Gold300,
                activeTrackColor = Gold400,
                inactiveTrackColor = Stone700
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = formatDuration(progressMs), color = Stone400, fontSize = 12.sp)
            Text(text = "-${formatDuration(durationMs - progressMs)} left", color = Stone400, fontSize = 12.sp)
        }
    }
}

@Composable
fun PlaybackControls(
    isPlaying: Boolean,
    onPlayPauseClick: () -> Unit,
    onRewindClick: () -> Unit,
    onForwardClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {

        IconButton(onClick = onRewindClick) {
            Icon(Icons.Default.Replay30, contentDescription = "Rewind 30s", tint = Stone100, modifier = Modifier.size(48.dp))
        }

        Spacer(modifier = Modifier.width(32.dp))

        FilledIconButton(
            onClick = onPlayPauseClick,
            modifier = Modifier.size(80.dp),
            colors = IconButtonDefaults.filledIconButtonColors(containerColor = Gold400),
            shape = RoundedCornerShape(24.dp)
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = "Play/Pause",
                tint = Stone900,
                modifier = Modifier.size(48.dp)
            )
        }

        Spacer(modifier = Modifier.width(32.dp))

        IconButton(onClick = onForwardClick) {
            Icon(Icons.Default.Forward30, contentDescription = "Forward 30s", tint = Stone100, modifier = Modifier.size(48.dp))
        }
    }
}

@Composable
fun BottomUtilitiesRow(playbackSpeed: Float) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        UtilityItem(text = "${playbackSpeed}x", label = "Speed", icon = Icons.Default.Speed)
        UtilityItem(text = "", label = "Car Mode", icon = Icons.Rounded.DirectionsCar)
        UtilityItem(text = "", label = "Timer", icon = Icons.Default.Timer, tint = Ivy400)
        UtilityItem(text = "", label = "+ Clip", icon = Icons.Default.BookmarkBorder)
    }
}

@Composable
fun UtilityItem(text: String, label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, tint: Color = Stone200) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(28.dp))
        Spacer(modifier = Modifier.height(4.dp))
        if (text.isNotEmpty()) {
            Text(text = text, color = Stone100, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        } else {
            Text(text = label, color = Stone400, fontSize = 12.sp)
        }
    }
}

fun formatDuration(durationMs: Long): String {
    val totalSeconds = durationMs / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        String.format("%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format("%02d:%02d", minutes, seconds)
    }
}