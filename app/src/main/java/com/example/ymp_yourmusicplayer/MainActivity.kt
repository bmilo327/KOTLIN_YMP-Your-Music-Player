package com.example.ymp_yourmusicplayer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.example.ymp_yourmusicplayer.model.MusicRepository
import com.example.ymp_yourmusicplayer.model.PlayerHolder
import com.example.ymp_yourmusicplayer.ui.PlayerScreen
import com.example.ymp_yourmusicplayer.viewmodel.PlaybackViewModel
import com.example.ymp_yourmusicplayer.viewmodel.PlaybackViewModelFactory

class MainActivity : ComponentActivity() {
    private val playerHolder by lazy { PlayerHolder(applicationContext) }
    private val musicRepository by lazy { MusicRepository(applicationContext.contentResolver) }
    private val viewModel: PlaybackViewModel by viewModels { PlaybackViewModelFactory(playerHolder, musicRepository) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent { PlayerScreen(viewModel = viewModel) }
    }

    override fun onDestroy() {
        super.onDestroy()
        playerHolder.release()
    }
}