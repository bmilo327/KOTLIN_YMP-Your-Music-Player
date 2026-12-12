package com.example.ymp_yourmusicplayer.ui

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.ymp_yourmusicplayer.R
import com.example.ymp_yourmusicplayer.viewmodel.PlaybackViewModel

@Composable
fun PlayerScreen(viewModel: PlaybackViewModel) {
    val context = LocalContext.current
    val sampleUri = Uri.parse("android.resource://${context.packageName}/${R.raw.sample}")

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(onClick = {viewModel.play(sampleUri)}) {
            Text("Lejátszás indítása")
        }
    }
}