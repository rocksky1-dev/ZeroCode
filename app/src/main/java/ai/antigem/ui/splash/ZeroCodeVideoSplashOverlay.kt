package ai.antigem.ui.splash

import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.net.Uri
import android.view.Surface
import android.view.TextureView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import ai.antigem.R
import kotlinx.coroutines.delay

/**
 * Full-screen native video splash overlay for Zero Code.
 * Plays `res/raw/zero_code_splash.mp4` once on cold launch and smoothly fades into the app
 * when the 3-second video finishes (with a safety timeout so launch can never stall).
 */
@Composable
fun ZeroCodeVideoSplashOverlay() {
    var visible by rememberSaveable { mutableStateOf(true) }
    var mediaPlayerRef by remember { mutableStateOf<MediaPlayer?>(null) }

    // Safety cap: dismiss cleanly after 3.1s even if a device codec delays completion callback.
    LaunchedEffect(visible) {
        if (visible) {
            delay(3100L)
            visible = false
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching {
                mediaPlayerRef?.stop()
                mediaPlayerRef?.release()
            }
            mediaPlayerRef = null
        }
    }

    AnimatedVisibility(
        visible = visible,
        exit = fadeOut(animationSpec = tween(durationMillis = 320))
    ) {
        val context = LocalContext.current
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF019FFE))
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    TextureView(ctx).apply {
                        isOpaque = true
                        surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                            override fun onSurfaceTextureAvailable(
                                surfaceTexture: SurfaceTexture,
                                width: Int,
                                height: Int
                            ) {
                                runCatching {
                                    val textureView = this@apply
                                    val surface = Surface(surfaceTexture)
                                    val uri = Uri.parse("android.resource://${context.packageName}/${R.raw.zero_code_splash}")
                                    val mp = MediaPlayer().apply {
                                        setSurface(surface)
                                        setDataSource(ctx, uri)
                                        isLooping = false
                                        setVolume(0f, 0f)
                                        setOnVideoSizeChangedListener { _, videoW, videoH ->
                                            if (videoW > 0 && videoH > 0 && width > 0 && height > 0) {
                                                applyCenterCrop(textureView, width, height, videoW, videoH)
                                            }
                                        }
                                        setOnPreparedListener { player ->
                                            if (player.videoWidth > 0 && player.videoHeight > 0 && width > 0 && height > 0) {
                                                applyCenterCrop(textureView, width, height, player.videoWidth, player.videoHeight)
                                            }
                                            player.start()
                                        }
                                        setOnCompletionListener {
                                            visible = false
                                        }
                                        setOnErrorListener { _, _, _ ->
                                            visible = false
                                            true
                                        }
                                        prepareAsync()
                                    }
                                    mediaPlayerRef = mp
                                }.onFailure {
                                    visible = false
                                }
                            }

                            override fun onSurfaceTextureSizeChanged(
                                surfaceTexture: SurfaceTexture,
                                width: Int,
                                height: Int
                            ) {
                                val mp = mediaPlayerRef ?: return
                                if (mp.videoWidth > 0 && mp.videoHeight > 0 && width > 0 && height > 0) {
                                    applyCenterCrop(this@apply, width, height, mp.videoWidth, mp.videoHeight)
                                }
                            }

                            override fun onSurfaceTextureDestroyed(surfaceTexture: SurfaceTexture): Boolean {
                                runCatching {
                                    mediaPlayerRef?.stop()
                                    mediaPlayerRef?.release()
                                }
                                mediaPlayerRef = null
                                return true
                            }

                            override fun onSurfaceTextureUpdated(surfaceTexture: SurfaceTexture) = Unit
                        }
                    }
                }
            )
        }
    }
}

private fun applyCenterCrop(view: TextureView, viewW: Int, viewH: Int, videoW: Int, videoH: Int) {
    val viewRatio = viewW.toFloat() / viewH.toFloat()
    val videoRatio = videoW.toFloat() / videoH.toFloat()
    val scaleX: Float
    val scaleY: Float
    if (videoRatio > viewRatio) {
        scaleX = videoRatio / viewRatio
        scaleY = 1f
    } else {
        scaleX = 1f
        scaleY = viewRatio / videoRatio
    }
    val matrix = Matrix()
    matrix.setScale(scaleX, scaleY, viewW / 2f, viewH / 2f)
    view.setTransform(matrix)
}
