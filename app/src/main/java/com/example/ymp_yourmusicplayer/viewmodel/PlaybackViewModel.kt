package com.example.ymp_yourmusicplayer.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.media3.common.MediaItem
import com.example.ymp_yourmusicplayer.model.PlayerHolder

class PlaybackViewModel(private val playerHolder: PlayerHolder): ViewModel() {
    fun play(uri: Uri) {
        val mediaItem = MediaItem.fromUri(uri)

        playerHolder.player.setMediaItem(mediaItem)
        playerHolder.player.prepare()
        playerHolder.player.play()
    }
}