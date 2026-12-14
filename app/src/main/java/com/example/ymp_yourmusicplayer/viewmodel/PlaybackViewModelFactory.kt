package com.example.ymp_yourmusicplayer.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.media3.common.util.UnstableApi
import com.example.ymp_yourmusicplayer.model.MusicRepository
import com.example.ymp_yourmusicplayer.model.PlayerConnection

@UnstableApi
class PlaybackViewModelFactory(
    private val musicRepository: MusicRepository,
    private val playerConnection: PlayerConnection
): ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PlaybackViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PlaybackViewModel(musicRepository, playerConnection) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}