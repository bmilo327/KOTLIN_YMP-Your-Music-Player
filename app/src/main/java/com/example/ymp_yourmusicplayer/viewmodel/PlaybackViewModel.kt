package com.example.ymp_yourmusicplayer.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.media3.common.MediaItem
import com.example.ymp_yourmusicplayer.model.PlayerHolder
import androidx.media3.common.Player
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import com.example.ymp_yourmusicplayer.model.Song
import com.example.ymp_yourmusicplayer.model.MusicRepository

class PlaybackViewModel(
    private val playerHolder: PlayerHolder,
    private val musicRepository: MusicRepository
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
        playerHolder.player.addListener(object: Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _isPlaying.value = isPlaying
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) {
                    val durationMs = playerHolder.player.duration
                    _duration.value = if (durationMs > 0) durationMs else 0L
                }
            }
        })

        viewModelScope.launch {
            while (true) {
                if (playerHolder.player.isPlaying) {
                    _currentPosition.value = playerHolder.player.currentPosition
                }
                delay(500)
            }
        }

        viewModelScope.launch(Dispatchers.IO) {
            val songList = musicRepository.getSongs()
            _songs.value = songList
        }
    }
    fun play(song: Song) {
        _currentSong.value = song
        val mediaItem = MediaItem.fromUri(song.uri)

        playerHolder.player.setMediaItem(mediaItem)
        playerHolder.player.prepare()
        playerHolder.player.play()
    }

    fun prepare(uri: Uri) {
        if (playerHolder.player.mediaItemCount == 0) {
            val mediaItem = MediaItem.fromUri(uri)
            playerHolder.player.setMediaItem(mediaItem)
            playerHolder.player.prepare()
        }
    }

    fun seekTo(position: Long) {
        playerHolder.player.seekTo(position)
        _currentPosition.value = position
    }

    fun togglePlayPause() {
        if (playerHolder.player.isPlaying) {
            playerHolder.player.pause()
        } else {
            playerHolder.player.play()
        }
    }

    fun onPlayPauseClick(song: Song) {
        if (playerHolder.player.mediaItemCount == 0) {
            play(song)
        } else {
            togglePlayPause()
        }
    }
}