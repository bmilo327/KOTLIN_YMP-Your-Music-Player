package com.example.ymp_yourmusicplayer.model

import android.content.ComponentName
import android.content.Context
import androidx.core.content.ContextCompat
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.ymp_yourmusicplayer.service.PlaybackService
import com.google.common.util.concurrent.ListenableFuture

@UnstableApi
class PlayerConnection(context: Context) {

    private val appContext = context.applicationContext
    private var controllerFuture: ListenableFuture<MediaController>? = null

    var controller: MediaController? = null
        private set

    fun connect(onConnected: (Player) -> Unit) {
        val sessionToken = SessionToken(
            appContext,
            ComponentName(appContext, PlaybackService::class.java)
        )

        val future = MediaController.Builder(appContext, sessionToken).buildAsync()
        controllerFuture = future

        future.addListener({
            val mediaController = future.get()
            controller = mediaController
            onConnected(mediaController)
        }, ContextCompat.getMainExecutor(appContext))
    }

    fun release() {
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null
        controller = null
    }
}