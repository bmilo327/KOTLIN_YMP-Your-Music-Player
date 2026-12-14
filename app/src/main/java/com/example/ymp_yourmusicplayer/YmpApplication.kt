package com.example.ymp_yourmusicplayer

import android.app.Application
import com.example.ymp_yourmusicplayer.model.MusicRepository
import com.example.ymp_yourmusicplayer.model.PlayerConnection

class YmpApplication: Application() {
    val musicRepository by lazy { MusicRepository(contentResolver) }
    val playerConnection by lazy { PlayerConnection(this) }
}