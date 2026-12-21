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
import com.example.ymp_yourmusicplayer.model.PlayerStateStore
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext

@UnstableApi
class PlaybackViewModel(
    private val musicRepository: MusicRepository,
    private val playerConnection: PlayerConnection,
    private val playerStateStore: PlayerStateStore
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

    private val _isShuffleEnabled = MutableStateFlow(false)
    val isShuffleEnabled: StateFlow<Boolean> = _isShuffleEnabled.asStateFlow()

    private val _repeatMode = MutableStateFlow(Player.REPEAT_MODE_OFF)
    val repeatMode: StateFlow<Int> = _repeatMode.asStateFlow()

    private var savedState: Pair<Long, Long>? = null
    private var saveTickCounter = 0

    init {
        viewModelScope.launch {
            savedState = withContext(Dispatchers.IO) { playerStateStore.load() }
            playerConnection.controller?.let { tryRestoreSaved(it) }
        }

        playerConnection.connect { controller ->
            syncStateFromController(controller)
            tryRestoreSaved(controller)

            controller.addListener(object : Player.Listener {
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    _isPlaying.value = isPlaying

                    if (!isPlaying) {
                        viewModelScope.launch { saveCurrentState() }
                    }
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

                override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
                    _isShuffleEnabled.value = shuffleModeEnabled
                }

                override fun onRepeatModeChanged(repeatMode: Int) {
                    _repeatMode.value = repeatMode
                }
            })

            viewModelScope.launch {
                while (true) {
                    if (controller.isPlaying) {
                        _currentPosition.value = controller.currentPosition
                        saveTickCounter++
                        if (saveTickCounter >= 20) {
                            saveTickCounter = 0
                            saveCurrentState()
                        }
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
        _isShuffleEnabled.value = controller.shuffleModeEnabled
        _repeatMode.value = controller.repeatMode

        val currentUri = controller.currentMediaItem?.localConfiguration?.uri
        if (currentUri != null) {
            _songs.value.find { it.uri == currentUri }?.let { _currentSong.value = it }
        }
    }

    private fun tryRestoreSaved(controller: Player) {
        val saved = savedState ?: return

        if (controller.mediaItemCount > 0) return

        val (songId, position) = saved
        val list = _songs.value
        val index = list.indexOfFirst { it.id == songId }
        if (index == -1) return

        val song = list[index]
        _currentSong.value = song
        _currentPosition.value = position

        val mediaItems = list.map { MediaItem.fromUri(it.uri) }
        controller.setMediaItems(mediaItems, index, position)
        controller.prepare()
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

    private suspend fun saveCurrentState() {
        val song = _currentSong.value ?: return
        val position = playerConnection.controller?.currentPosition ?: 0L
        playerStateStore.save(song.id, position)
    }

    fun play(song: Song) {
        val list = _songs.value
        val index = list.indexOfFirst { it.id == song.id }
        if (index == -1) return

        _currentSong.value = song

        viewModelScope.launch {
            playerStateStore.save(song.id, 0L)
        }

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

    fun skipNext() {
        playerConnection.controller?.seekToNextMediaItem()
    }

    fun skipPrevious() {
        playerConnection.controller?.seekToPreviousMediaItem()
    }

    fun toggleShuffle() {
        playerConnection.controller?.apply {
            shuffleModeEnabled = !shuffleModeEnabled
        }
    }

    fun cycleRepeatMode() {
        playerConnection.controller?.apply {
            repeatMode = when (repeatMode) {
                Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                else -> Player.REPEAT_MODE_OFF
            }
        }
    }

    override fun onCleared() {
        super.onCleared()

        val song = _currentSong.value
        val position = playerConnection.controller?.currentPosition ?: 0L

        playerConnection.release()

        if (song != null) {
            runBlocking {
                playerStateStore.save(song.id, position)
            }
        }
    }
}