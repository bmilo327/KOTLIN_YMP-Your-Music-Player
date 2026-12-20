package com.example.ymp_yourmusicplayer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import com.example.ymp_yourmusicplayer.ui.YmpApp
import com.example.ymp_yourmusicplayer.viewmodel.PlaybackViewModel
import com.example.ymp_yourmusicplayer.viewmodel.PlaybackViewModelFactory

@UnstableApi
class MainActivity : ComponentActivity() {

    private val app: YmpApplication get() = application as YmpApplication
    private val viewModel: PlaybackViewModel by viewModels { PlaybackViewModelFactory(app.musicRepository, app.playerConnection, app.playerStateStore) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent { YmpApp(viewModel = viewModel) }
    }

    @OptIn(UnstableApi::class)
    override fun onDestroy() {
        super.onDestroy()
    }
}