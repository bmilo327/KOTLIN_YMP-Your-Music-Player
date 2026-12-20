package com.example.ymp_yourmusicplayer

import android.app.Application
import androidx.media3.common.util.UnstableApi
import com.example.ymp_yourmusicplayer.model.MusicRepository
import com.example.ymp_yourmusicplayer.model.PlayerConnection
import com.example.ymp_yourmusicplayer.model.PlayerStateStore

@UnstableApi
class YmpApplication: Application() {
    val musicRepository by lazy { MusicRepository(contentResolver) }
    val playerConnection by lazy { PlayerConnection(this) }
    val playerStateStore by lazy { PlayerStateStore(this) }
}