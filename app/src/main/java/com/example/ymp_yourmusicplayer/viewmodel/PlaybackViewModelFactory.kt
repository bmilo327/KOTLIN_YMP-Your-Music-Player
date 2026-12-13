package com.example.ymp_yourmusicplayer.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.ymp_yourmusicplayer.model.MusicRepository
import com.example.ymp_yourmusicplayer.model.PlayerHolder

class PlaybackViewModelFactory(
    private val playerHolder: PlayerHolder,
    private val musicRepository: MusicRepository
): ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PlaybackViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PlaybackViewModel(playerHolder, musicRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}