package com.example.ymp_yourmusicplayer.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.ymp_yourmusicplayer.viewmodel.PlaybackViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.Slider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.ymp_yourmusicplayer.model.DefaultIconSet
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.ui.unit.dp
import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import com.example.ymp_yourmusicplayer.model.Song
import androidx.compose.foundation.clickable
import androidx.media3.common.util.UnstableApi

@Composable
@UnstableApi
fun PlayerScreen(viewModel: PlaybackViewModel) {

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val audioPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

        if (permissions[audioPermission] == true) {
            viewModel.loadSongs()
        }
    }

    LaunchedEffect(Unit) {
        val permissionsToRequest = mutableListOf<String>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionsToRequest.add(Manifest.permission.READ_MEDIA_AUDIO)
        } else {
            permissionsToRequest.add(Manifest.permission.READ_EXTERNAL_STORAGE)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        permissionLauncher.launch(permissionsToRequest.toTypedArray())
    }

    val isPlaying by viewModel.isPlaying.collectAsState()
    val currentPosition by viewModel.currentPosition.collectAsState()
    val duration by viewModel.duration.collectAsState()

    val songs by viewModel.songs.collectAsState()
    val currentSong by viewModel.currentSong.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        if (songs.isEmpty()) {
            Text(
                text = "Nincs zene a telefonon!",
                modifier = Modifier.padding(16.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {
                items(songs, key = {it.id}) {
                        song -> Column(
                    modifier = Modifier.fillMaxWidth().clickable{
                        viewModel.play(song)
                    }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(text = song.title)
                    Text(text = song.artist)
                }
                    HorizontalDivider()
                }
            }
        }

        HorizontalDivider()

        PlayerControls(
            currentSong = currentSong,
            isPlaying = isPlaying,
            currentPosition = currentPosition,
            duration = duration,
            onPlayPauseClick = { viewModel.togglePlayPause() },
            onSeek = { viewModel.seekTo(it) }
        )
    }
}

fun formatTime(millis: Long): String {
    val totalSeconds = millis / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(java.util.Locale.getDefault(), "%02d:%02d", minutes, seconds)
}

@Composable
fun PlayerControls(
    currentSong: Song?,
    isPlaying: Boolean,
    currentPosition: Long,
    duration: Long,
    onPlayPauseClick: () -> Unit,
    onSeek: (Long) -> Unit
) {
    var sliderPosition by remember { mutableStateOf<Float?>(null) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth().padding(16.dp)
    ) {
        Text(
            text = currentSong?.title ?: "No song playing",
            style = androidx.compose.material3.MaterialTheme.typography.titleMedium
        )

        Text(
            text = currentSong?.artist ?: "",
            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium
        )

        Text(text = "${formatTime(currentPosition)} / ${formatTime(duration)}")

        Slider(
            value = sliderPosition ?: currentPosition.toFloat(),
            onValueChange = { sliderPosition = it },
            onValueChangeFinished = {
                sliderPosition?.let { onSeek(it.toLong()) }
                sliderPosition = null
            },
            valueRange = 0f..(if (duration > 0) duration.toFloat() else 1f)
        )

        Button(onClick = onPlayPauseClick) {
            val icon = if (isPlaying) DefaultIconSet.pause else DefaultIconSet.play
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}