package com.example.ymp_yourmusicplayer.model

import android.content.Context
import androidx.media3.exoplayer.ExoPlayer

class PlayerHolder(context: Context) {
    val player: ExoPlayer = ExoPlayer.Builder(context).build()

    fun release() {
        player.release()
    }
}