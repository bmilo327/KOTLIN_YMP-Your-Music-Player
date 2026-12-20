package com.example.ymp_yourmusicplayer.model

import android.net.Uri
import android.content.ContentUris

data class Song(
    val id: Long,
    val title: String,
    val artist: String,
    val uri: Uri,
    val duration: Long,
    val albumId: Long
)

fun getAlbumArtUri(albumId: Long): Uri? {
    if (albumId <= 0) return null
    return ContentUris.withAppendedId(
        Uri.parse("content://media/external/audio/albumart"),
        albumId
    )
}