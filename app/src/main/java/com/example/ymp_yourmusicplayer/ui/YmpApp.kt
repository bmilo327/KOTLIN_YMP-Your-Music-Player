package com.example.ymp_yourmusicplayer.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.media3.common.util.UnstableApi
import com.example.ymp_yourmusicplayer.viewmodel.PlaybackViewModel
import androidx.compose.runtime.saveable.rememberSaveable

enum class YmpDestination(val label: String, val icon: ImageVector) {
    Songs("Songs", Icons.Default.QueueMusic),
    Playlists("Playlists", Icons.Default.LibraryMusic),
    Albums("Albums", Icons.Default.Album),
    Artists("Artists", Icons.Default.Person)
}

@UnstableApi
@Composable
fun YmpApp(viewModel: PlaybackViewModel) {
    var selected by remember { mutableStateOf(YmpDestination.Songs) }
    var searchQuery by remember { mutableStateOf("") }
    var showFullPlayer by rememberSaveable { mutableStateOf(false) }
    val isPlaying by viewModel.isPlaying.collectAsState()
    val currentPosition by viewModel.currentPosition.collectAsState()
    val duration by viewModel.duration.collectAsState()
    val currentSong by viewModel.currentSong.collectAsState()
    val isShuffleEnabled by viewModel.isShuffleEnabled.collectAsState()
    val repeatMode by viewModel.repeatMode.collectAsState()

    Scaffold(
        topBar = {
            YmpTopBar(
                searchQuery = searchQuery,
                onSearchQueryChange = { searchQuery = it },
                onSettingsClick = { },
                onCustomizationClick = { }
            )
        },
        bottomBar = {
            Column {
                val song = currentSong
                if (song != null) {
                    HorizontalDivider()
                    MiniPlayer(
                        currentSong = song,
                        isPlaying = isPlaying,
                        currentPosition = currentPosition,
                        duration = duration,
                        onPlayPauseClick = { viewModel.togglePlayPause() },
                        onClick = { showFullPlayer = true }
                    )
                }
                NavigationBar {
                    YmpDestination.values().forEach { destination ->
                        NavigationBarItem(
                            selected = selected == destination,
                            onClick = { selected = destination },
                            icon = {
                                Icon(destination.icon, contentDescription = destination.label)
                            },
                            label = {Text(destination.label)}
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selected) {
                YmpDestination.Songs -> PlayerScreen(viewModel = viewModel, searchQuery = searchQuery)
                YmpDestination.Playlists -> PlaceholderScreen("Playlists")
                YmpDestination.Albums -> PlaceholderScreen("Albums")
                YmpDestination.Artists -> PlaceholderScreen("Artists")
            }
        }
    }

    val fullSong = currentSong
    if ( showFullPlayer && fullSong != null) {
        FullPlayerScreen(
            currentSong = fullSong,
            isPlaying = isPlaying,
            currentPosition = currentPosition,
            duration = duration,
            isShuffleEnabled = isShuffleEnabled,
            repeatMode = repeatMode,
            onPlayPauseClick = { viewModel.togglePlayPause() },
            onSeek = { viewModel.seekTo(it) },
            onNext = { viewModel.skipNext() },
            onPrevious = { viewModel.skipPrevious() },
            onToggleShuffle = { viewModel.toggleShuffle() },
            onCycleRepeat = { viewModel.cycleRepeatMode() },
            onClose = { showFullPlayer = false }
        )
    }

}

@Composable
private fun PlaceholderScreen(title: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = title)
    }
}

@Composable
private fun YmpTopBar(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSettingsClick: () -> Unit,
    onCustomizationClick: () -> Unit
){
    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box {
            IconButton(onClick = { menuExpanded = true }) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Menu"
                )
            }
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Settings") },
                    onClick = {
                        menuExpanded = false
                        onSettingsClick()
                    }
                )

                DropdownMenuItem(
                    text = { Text("Customization") },
                    onClick = {
                        menuExpanded = false
                        onCustomizationClick()
                    }
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier.weight(1f),
            placeholder = { Text("Search songs") },
            singleLine = true
        )
    }
}