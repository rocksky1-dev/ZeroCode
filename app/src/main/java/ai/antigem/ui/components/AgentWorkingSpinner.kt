package ai.antigem.ui.components

import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.net.Uri
import android.view.Surface
import android.view.TextureView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import ai.antigem.R
import ai.antigem.i18n.L
import ai.antigem.i18n.LocalLanguageVersion
import kotlinx.coroutines.delay

private val VERBS get() = listOf(
    L.components.agentWorkingSpinner.accomplishing, L.components.agentWorkingSpinner.actioning, L.components.agentWorkingSpinner.actualizing, L.components.agentWorkingSpinner.baking, L.components.agentWorkingSpinner.booping, L.components.agentWorkingSpinner.brewing, L.components.agentWorkingSpinner.calculating, L.components.agentWorkingSpinner.cerebrating,
    L.components.agentWorkingSpinner.channeling, L.components.agentWorkingSpinner.churning, L.components.agentWorkingSpinner.clauding, L.components.agentWorkingSpinner.coalescing, L.components.agentWorkingSpinner.cogitating, L.components.agentWorkingSpinner.computing, L.components.agentWorkingSpinner.combobulating, L.components.agentWorkingSpinner.concocting,
    L.components.agentWorkingSpinner.considering, L.components.agentWorkingSpinner.contemplating, L.components.agentWorkingSpinner.cooking, L.components.agentWorkingSpinner.crafting, L.components.agentWorkingSpinner.creating, L.components.agentWorkingSpinner.crunching, L.components.agentWorkingSpinner.deciphering, L.components.agentWorkingSpinner.deliberating,
    L.components.agentWorkingSpinner.determining, L.components.agentWorkingSpinner.discombobulating, L.components.agentWorkingSpinner.doing, L.components.agentWorkingSpinner.effecting, L.components.agentWorkingSpinner.elucidating, L.components.agentWorkingSpinner.enchanting, L.components.agentWorkingSpinner.envisioning, L.components.agentWorkingSpinner.finagling,
    L.components.agentWorkingSpinner.flibbertigibbeting, L.components.agentWorkingSpinner.forging, L.components.agentWorkingSpinner.forming, L.components.agentWorkingSpinner.frolicking, L.components.agentWorkingSpinner.generating, L.components.agentWorkingSpinner.germinating, L.components.agentWorkingSpinner.hatching, L.components.agentWorkingSpinner.herding,
    L.components.agentWorkingSpinner.honking, L.components.agentWorkingSpinner.ideating, L.components.agentWorkingSpinner.imagining, L.components.agentWorkingSpinner.incubating, L.components.agentWorkingSpinner.inferring, L.components.agentWorkingSpinner.manifesting, L.components.agentWorkingSpinner.marinating, L.components.agentWorkingSpinner.meandering,
    L.components.agentWorkingSpinner.moseying, L.components.agentWorkingSpinner.mulling, L.components.agentWorkingSpinner.mustering, L.components.agentWorkingSpinner.musing, L.components.agentWorkingSpinner.noodling, L.components.agentWorkingSpinner.percolating, L.components.agentWorkingSpinner.perusing, L.components.agentWorkingSpinner.philosophizing,
    L.components.agentWorkingSpinner.pontificating, L.components.agentWorkingSpinner.pondering, L.components.agentWorkingSpinner.processing, L.components.agentWorkingSpinner.puttering, L.components.agentWorkingSpinner.puzzling, L.components.agentWorkingSpinner.reticulating, L.components.agentWorkingSpinner.ruminating, L.components.agentWorkingSpinner.schlepping,
    L.components.agentWorkingSpinner.shimmying, L.components.agentWorkingSpinner.simmering, L.components.agentWorkingSpinner.smooshing, L.components.agentWorkingSpinner.spelunking, L.components.agentWorkingSpinner.spinning, L.components.agentWorkingSpinner.stewing, L.components.agentWorkingSpinner.sussing, L.components.agentWorkingSpinner.synthesizing, L.common.thinking,
    L.components.agentWorkingSpinner.tinkering, L.components.agentWorkingSpinner.transmuting, L.components.agentWorkingSpinner.unfurling, L.components.agentWorkingSpinner.unraveling, L.components.agentWorkingSpinner.vibing, L.components.agentWorkingSpinner.wandering, L.components.agentWorkingSpinner.whirring, L.components.agentWorkingSpinner.wibbling, L.components.agentWorkingSpinner.working,
    L.components.agentWorkingSpinner.wrangling
)

private fun verbsFor(claude: Boolean): List<String> =
    if (claude) VERBS else VERBS.filter { it != L.components.agentWorkingSpinner.clauding }

private const val DECODE_FRAME_MS = 32L
private val WORD_DELAYS_MS = longArrayOf(2_200, 3_200)
private const val WORD_DELAY_MS = 5_000L

/**
 * Zero Code working status row: loops the user's rotating glowing cloud `>_` MP4 animation
 * inside a crisp 26dp circular badge next to the smooth Skyz Blue shimmering decode text.
 */
@Composable
fun AgentWorkingSpinner(
    color: Color,
    modifier: Modifier = Modifier,
    compacting: Boolean = false,
    claude: Boolean = false
) {
    val context = LocalContext.current
    val language = LocalLanguageVersion.current
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    val infinite = rememberInfiniteTransition(label = "zeroCodeWorkingText")
    val shimmerX by infinite.animateFloat(
        initialValue = -160f,
        targetValue = 420f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerX"
    )

    val shown = remember { mutableStateOf("Thinking…") }
    WordDecoder(shown, compacting, language, claude)

    val shimmerBrush = if (isDark) {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFF94A3B8),
                Color(0xFF7DD3FC),
                Color(0xFFFFFFFF),
                Color(0xFF38BDF8),
                Color(0xFF94A3B8)
            ),
            start = Offset(shimmerX, 0f),
            end = Offset(shimmerX + 180f, 0f)
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFF475569),
                Color(0xFF0284C7),
                Color(0xFF0EA5E9),
                Color(0xFF475569)
            ),
            start = Offset(shimmerX, 0f),
            end = Offset(shimmerX + 180f, 0f)
        )
    }

    var playerRef by remember { mutableStateOf<MediaPlayer?>(null) }
    DisposableEffect(Unit) {
        onDispose {
            runCatching {
                playerRef?.let { mp ->
                    if (mp.isPlaying) mp.stop()
                    mp.release()
                }
            }
            playerRef = null
        }
    }

    Row(
        modifier = modifier
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .shadow(
                    elevation = 6.dp,
                    shape = CircleShape,
                    ambientColor = Color(0xFF0EA5E9).copy(alpha = 0.40f),
                    spotColor = Color(0xFF38BDF8).copy(alpha = 0.55f)
                )
                .clip(CircleShape)
                .border(
                    width = 0.8.dp,
                    color = Color(0xFF38BDF8).copy(alpha = 0.55f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    TextureView(ctx).apply {
                        val textureView = this@apply
                        isOpaque = false
                        surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                            override fun onSurfaceTextureAvailable(
                                surfaceTexture: SurfaceTexture,
                                width: Int,
                                height: Int
                            ) {
                                runCatching {
                                    val surface = Surface(surfaceTexture)
                                    val uri = Uri.parse("android.resource://${context.packageName}/${R.raw.zero_code_working_anim}")
                                    val mp = MediaPlayer().apply {
                                        setSurface(surface)
                                        setDataSource(ctx, uri)
                                        isLooping = true
                                        setVolume(0f, 0f)
                                        setOnVideoSizeChangedListener { _, videoW, videoH ->
                                            if (videoW > 0 && videoH > 0 && width > 0 && height > 0) {
                                                applySpinnerCenterCrop(textureView, width, height, videoW, videoH)
                                            }
                                        }
                                        setOnPreparedListener { player ->
                                            if (player.videoWidth > 0 && player.videoHeight > 0 && width > 0 && height > 0) {
                                                applySpinnerCenterCrop(textureView, width, height, player.videoWidth, player.videoHeight)
                                            }
                                            player.start()
                                        }
                                        prepareAsync()
                                    }
                                    playerRef = mp
                                }
                            }

                            override fun onSurfaceTextureSizeChanged(
                                surfaceTexture: SurfaceTexture,
                                width: Int,
                                height: Int
                            ) {
                                val mp = playerRef ?: return
                                if (mp.videoWidth > 0 && mp.videoHeight > 0 && width > 0 && height > 0) {
                                    applySpinnerCenterCrop(textureView, width, height, mp.videoWidth, mp.videoHeight)
                                }
                            }

                            override fun onSurfaceTextureDestroyed(surfaceTexture: SurfaceTexture): Boolean {
                                runCatching {
                                    playerRef?.let { mp ->
                                        if (mp.isPlaying) mp.stop()
                                        mp.release()
                                    }
                                }
                                playerRef = null
                                return true
                            }

                            override fun onSurfaceTextureUpdated(surfaceTexture: SurfaceTexture) = Unit
                        }
                    }
                }
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = shown.value.trimEnd(),
            style = TextStyle(
                brush = shimmerBrush,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.2.sp
            ),
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip
        )
    }
}

private fun applySpinnerCenterCrop(
    textureView: TextureView,
    viewW: Int,
    viewH: Int,
    videoW: Int,
    videoH: Int
) {
    val scaleX = viewW.toFloat() / videoW.toFloat()
    val scaleY = viewH.toFloat() / videoH.toFloat()
    val scale = maxOf(scaleX, scaleY)
    val scaledW = scale * videoW
    val scaledH = scale * videoH
    val dx = (viewW - scaledW) / 2f
    val dy = (viewH - scaledH) / 2f
    val matrix = Matrix()
    matrix.setScale(scaledW / viewW, scaledH / viewH)
    matrix.postTranslate(dx, dy)
    textureView.setTransform(matrix)
}

@Composable
private fun WordDecoder(
    shown: androidx.compose.runtime.MutableState<String>,
    compacting: Boolean,
    language: Int,
    claude: Boolean
) {
    var verb by remember { mutableStateOf(verbsFor(claude).random()) }
    val claudeNow by rememberUpdatedState(claude)
    LaunchedEffect(Unit) {
        var changes = 0
        while (true) {
            delay(WORD_DELAYS_MS.getOrElse(changes) { WORD_DELAY_MS })
            changes++
            verb = verbsFor(claudeNow).random()
        }
    }
    LaunchedEffect(language, claude) {
        if (verb !in verbsFor(claude)) verb = verbsFor(claude).random()
    }
    LaunchedEffect(verb, compacting, language) {
        val target = (if (compacting) L.components.agentWorkingSpinner.compacting2 else verb) + "…"
        var cursor = 0
        val maxLen = maxOf(shown.value.length, target.length)
        val padded = target.padEnd(maxLen)
        while (cursor - 2 < target.length) {
            val next = StringBuilder(shown.value.take(maxLen).padEnd(maxLen))
            for (behind in 0..2) {
                val k = cursor - behind
                if (k < 0 || k >= maxLen) continue
                val want = padded[k]
                next.setCharAt(
                    k,
                    when {
                        want == ' ' -> ' '
                        behind == 2 -> want
                        behind == 0 -> '▍'
                        else -> charArrayOf('·', '_', want).random()
                    }
                )
            }
            shown.value = next.toString().take(target.length)
            cursor++
            delay(DECODE_FRAME_MS)
        }
        shown.value = target
    }
}
