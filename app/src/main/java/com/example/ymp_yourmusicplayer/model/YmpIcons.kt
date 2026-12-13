package com.example.ymp_yourmusicplayer.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.ui.graphics.vector.ImageVector

data class YmpIconSet(
    val play: ImageVector,
    val pause: ImageVector
)

val DefaultIconSet = YmpIconSet(
    play = Icons.Default.PlayArrow,
    pause = Icons.Default.Pause
)