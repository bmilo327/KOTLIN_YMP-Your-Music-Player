package com.example.ymp_yourmusicplayer.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import androidx.lifecycle.viewModelScope
import androidx.media3.common.util.UnstableApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import com.example.ymp_yourmusicplayer.model.Song
import com.example.ymp_yourmusicplayer.model.MusicRepository
import com.example.ymp_yourmusicplayer.model.PlayerConnection
import kotlinx.coroutines.withContext

@UnstableApi
class PlaybackViewModel(
    private val musicRepository: MusicRepository,
    private val playerConnection: PlayerConnection
): ViewModel() {

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _songs = MutableStateFlow<List<Song>>(emptyList())
    val songs: StateFlow<List<Song>> = _songs.asStateFlow()

    private val _currentSong = MutableStateFlow<Song?>(null)
    val currentSong: StateFlow<Song?> = _currentSong.asStateFlow()

    private val _currentPosition = MutableStateFlow(0L)
    val currentPosition: StateFlow<Long> = _currentPosition.asStateFlow()

    private val _duration = MutableStateFlow(0L)
    val duration: StateFlow<Long> = _duration.asStateFlow()

    init {
        playerConnection.connect { controller ->
            syncStateFromController(controller)

            controller.addListener(object : Player.Listener {
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    _isPlaying.value = isPlaying
                }

                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_READY) {
                        val durationMs = controller.duration
                        _duration.value = if (durationMs > 0) durationMs else 0L
                    }
                }

                override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                    val currentIndex = controller.currentMediaItemIndex
                    _currentSong.value = _songs.value.getOrNull(currentIndex)
                }
            })

            viewModelScope.launch {
                while (true) {
                    if (controller.isPlaying) {
                        _currentPosition.value = controller.currentPosition
                    }
                    delay(250)
                }
            }
        }

        loadSongs()
    }

    private fun syncStateFromController(controller: Player) {
        _isPlaying.value = controller.isPlaying
        _currentPosition.value = controller.currentPosition
        _duration.value = if (controller.duration > 0) controller.duration else 0L

        val currentUri = controller.currentMediaItem?.localConfiguration?.uri
        if (currentUri != null) {
            _songs.value.find { it.uri == currentUri }?.let { _currentSong.value = it }
        }
    }

    fun loadSongs() {
        viewModelScope.launch(Dispatchers.IO) {
            val songList = musicRepository.getSongs()
            _songs.value = songList

            withContext(Dispatchers.Main) {
                playerConnection.controller?.let { syncStateFromController(it) }
            }
        }
    }

    fun play(song: Song) {
        val list = _songs.value
        val index = list.indexOfFirst { it.id == song.id }
        if (index == -1) return

        _currentSong.value = song

        val mediaItems = list.map { MediaItem.fromUri(it.uri) }
        playerConnection.controller?.apply {
            setMediaItems(mediaItems, index, 0L)
            prepare()
            play()
        }
    }
    fun togglePlayPause() {
        playerConnection.controller?.apply {
            if (isPlaying) pause() else play()
        }
    }

    fun seekTo(position: Long) {
        playerConnection.controller?.apply {
            seekTo(position)
            _currentPosition.value = position
        }
    }

    override fun onCleared() {
        super.onCleared()
        playerConnection.release()
    }
}