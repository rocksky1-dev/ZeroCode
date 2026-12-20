package ai.antigem.ui.components

import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.util.Base64
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.antigem.data.preferences.AuthPreferences
import ai.antigem.domain.model.ChatAttachment
import ai.antigem.i18n.L
import ai.antigem.ui.files.saveUriToDownloads
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

@RequiresApi(Build.VERSION_CODES.M)
private class InMemoryMediaDataSource(private val data: ByteArray) : android.media.MediaDataSource() {
    override fun readAt(position: Long, buffer: ByteArray, offset: Int, size: Int): Int {
        if (position >= data.size) return -1
        val remaining = data.size - position
        val bytesToRead = minOf(size.toLong(), remaining).toInt()
        System.arraycopy(data, position.toInt(), buffer, offset, bytesToRead)
        return bytesToRead
    }

    override fun getSize(): Long = data.size.toLong()

    override fun close() {}
}

fun formatAudioDuration(seconds: Int): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return String.format("%d:%02d", mins, secs)
}

fun formatAudioMs(ms: Int): String {
    return formatAudioDuration((ms / 1000).coerceAtLeast(0))
}

internal fun isAudioFileAttachment(att: ChatAttachment): Boolean {
    if (att.isAudio) return true
    if (att.mimeType?.startsWith("audio/", ignoreCase = true) == true) return true
    val target = att.name.ifBlank { att.path }
    val ext = target.substringAfterLast('.', "").lowercase()
    return ext in setOf("wav", "mp3", "m4a", "ogg", "flac", "aac", "opus", "wma")
}

private fun resolveAudioStreamUrl(attachment: ChatAttachment): String? = when {
    !attachment.url.isNullOrBlank() && (attachment.url.startsWith("http://") || attachment.url.startsWith("https://")) ->
        AuthPreferences.rebaseBridgeUrl(attachment.url)
    attachment.path.isNotBlank() && (attachment.path.startsWith("http://") || attachment.path.startsWith("https://")) ->
        attachment.path
    attachment.path.isNotBlank() -> {
        val bridgeBase = AuthPreferences.currentBridgeHttpUrl.removeSuffix("/")
        "$bridgeBase/api/file/read?path=" + java.net.URLEncoder.encode(attachment.path, "UTF-8")
    }
    else -> null
}

@Composable
fun ChatAudioPlayer(
    attachment: ChatAttachment,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    var isPlaying by remember(attachment.id) { mutableStateOf(false) }
    var isBuffering by remember(attachment.id) { mutableStateOf(false) }
    var currentPositionMs by remember(attachment.id) { mutableStateOf(0) }
    var durationMs by remember(attachment.id) { mutableStateOf((attachment.durationSeconds * 1000).coerceAtLeast(0)) }
    var isPrepared by remember(attachment.id) { mutableStateOf(false) }
    var hasError by remember(attachment.id) { mutableStateOf(false) }

    var isDownloading by remember(attachment.id) { mutableStateOf(false) }
    var isSaved by remember(attachment.id) { mutableStateOf(false) }

    val rawName = remember(attachment.name, attachment.path) {
        val base = attachment.name.ifBlank { attachment.path.substringAfterLast('/') }
        base.ifBlank { L.components.chatAudioPlayer.voiceNote }
    }
    val ext = remember(rawName, attachment.mimeType) {
        val fromName = rawName.substringAfterLast('.', "").takeIf { it.length in 2..5 && it != rawName }
        (fromName ?: when {
            attachment.mimeType?.contains("wav", true) == true -> "wav"
            attachment.mimeType?.contains("ogg", true) == true -> "ogg"
            attachment.mimeType?.contains("mp4", true) == true || attachment.mimeType?.contains("m4a", true) == true -> "m4a"
            attachment.mimeType?.contains("flac", true) == true -> "flac"
            else -> "mp3"
        }).uppercase()
    }
    val displayTitle = remember(rawName) {
        rawName.substringBeforeLast('.').replace('_', ' ').replace('-', ' ').trim().ifBlank { rawName }
    }
    val downloadFileName = remember(rawName, ext) {
        if (rawName.contains('.')) rawName else "$rawName.${ext.lowercase()}"
    }

    val mediaPlayer = remember(attachment.id) {
        MediaPlayer().apply {
            setOnCompletionListener {
                isPlaying = false
                currentPositionMs = 0
            }
            setOnErrorListener { _, what, extra ->
                Log.e("ChatAudioPlayer", "MediaPlayer error: what=$what, extra=$extra")
                hasError = true
                isPlaying = false
                isBuffering = false
                true
            }
        }
    }

    DisposableEffect(attachment.id) {
        onDispose {
            try {
                if (mediaPlayer.isPlaying) {
                    mediaPlayer.stop()
                }
                mediaPlayer.release()
            } catch (e: Exception) {
                Log.w("ChatAudioPlayer", "Error releasing MediaPlayer: ${e.message}")
            }
        }
    }

    fun playOrPauseAudio() {
        if (hasError) hasError = false
        if (isPlaying) {
            try {
                mediaPlayer.pause()
                isPlaying = false
            } catch (e: Exception) {
                Log.w("ChatAudioPlayer", "Pause failed: ${e.message}")
            }
            return
        }

        if (isPrepared) {
            try {
                mediaPlayer.start()
                isPlaying = true
            } catch (e: Exception) {
                Log.w("ChatAudioPlayer", "Start failed: ${e.message}")
            }
            return
        }

        coroutineScope.launch {
            isBuffering = true
            hasError = false
            try {
                withContext(Dispatchers.IO) {
                    mediaPlayer.reset()

                    val directLocalFile = when {
                        attachment.path.isNotBlank() && File(attachment.path).exists() -> File(attachment.path)
                        !attachment.localUri.isNullOrBlank() && File(Uri.parse(attachment.localUri).path ?: "").exists() -> {
                            File(Uri.parse(attachment.localUri).path ?: "")
                        }
                        else -> null
                    }

                    if (directLocalFile != null && directLocalFile.exists()) {
                        mediaPlayer.setDataSource(directLocalFile.absolutePath)
                        mediaPlayer.prepare()
                    } else if (!attachment.localUri.isNullOrBlank() && attachment.localUri.startsWith("content://")) {
                        mediaPlayer.setDataSource(context, Uri.parse(attachment.localUri))
                        mediaPlayer.prepare()
                    } else if (!attachment.base64.isNullOrBlank() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        val bytes = Base64.decode(attachment.base64, Base64.DEFAULT)
                        if (bytes.isNotEmpty()) {
                            mediaPlayer.setDataSource(InMemoryMediaDataSource(bytes))
                            mediaPlayer.prepare()
                        } else {
                            throw IllegalStateException("Empty base64 audio data")
                        }
                    } else {
                        val streamUrl = resolveAudioStreamUrl(attachment)
                        if (!streamUrl.isNullOrBlank()) {
                            val onBridge = AuthPreferences.currentBridgeHttpUrl.trimEnd('/').let { streamUrl.startsWith(it) }
                            if (onBridge) {
                                mediaPlayer.setDataSource(
                                    context, Uri.parse(streamUrl),
                                    buildMap {
                                        put(AuthPreferences.currentFramedHeader, "true")
                                        AuthPreferences.edgeHeader()?.let { (n, v) -> put(n, v) }
                                    }
                                )
                            } else {
                                mediaPlayer.setDataSource(streamUrl)
                            }
                            mediaPlayer.prepare()
                        } else {
                            throw IllegalStateException("No audio source available for ${attachment.name}")
                        }
                    }
                }

                isPrepared = true
                isBuffering = false
                val d = mediaPlayer.duration
                if (d > 0) durationMs = d
                mediaPlayer.start()
                isPlaying = true
            } catch (e: Exception) {
                Log.e("ChatAudioPlayer", "Failed to prepare/play audio player: ${e.message}", e)
                isBuffering = false
                hasError = true
                isPlaying = false
                AppToastHelper.showToast("Could not play $downloadFileName", ChatToastType.ERROR)
            }
        }
    }

    fun downloadAudio() {
        if (isDownloading) return
        coroutineScope.launch {
            isDownloading = true
            var tempFile: File? = null
            try {
                val srcUri: Uri = withContext(Dispatchers.IO) {
                    val directLocalFile = when {
                        attachment.path.isNotBlank() && File(attachment.path).exists() -> File(attachment.path)
                        !attachment.localUri.isNullOrBlank() && File(Uri.parse(attachment.localUri).path ?: "").exists() -> {
                            File(Uri.parse(attachment.localUri).path ?: "")
                        }
                        else -> null
                    }
                    when {
                        directLocalFile != null && directLocalFile.exists() -> Uri.fromFile(directLocalFile)
                        !attachment.localUri.isNullOrBlank() && attachment.localUri.startsWith("content://") -> Uri.parse(attachment.localUri)
                        !attachment.base64.isNullOrBlank() -> {
                            val tmp = File(context.cacheDir, "dl_${System.currentTimeMillis()}_$downloadFileName")
                            tmp.writeBytes(Base64.decode(attachment.base64, Base64.DEFAULT))
                            tempFile = tmp
                            Uri.fromFile(tmp)
                        }
                        else -> {
                            val streamUrl = resolveAudioStreamUrl(attachment)
                                ?: throw IllegalStateException("No source URL for $downloadFileName")
                            val tmp = File(context.cacheDir, "dl_${System.currentTimeMillis()}_$downloadFileName")
                            val conn = (URL(streamUrl).openConnection() as HttpURLConnection).apply {
                                connectTimeout = 15000
                                readTimeout = 30000
                                val onBridge = AuthPreferences.currentBridgeHttpUrl.trimEnd('/').let { streamUrl.startsWith(it) }
                                if (onBridge) {
                                    setRequestProperty(AuthPreferences.currentFramedHeader, "true")
                                    AuthPreferences.edgeHeader()?.let { (n, v) -> setRequestProperty(n, v) }
                                }
                            }
                            conn.inputStream.use { inp -> tmp.outputStream().use { out -> inp.copyTo(out) } }
                            tempFile = tmp
                            Uri.fromFile(tmp)
                        }
                    }
                }
                val res = saveUriToDownloads(context, srcUri, downloadFileName, attachment.mimeType)
                if (res.isSuccess) {
                    isSaved = true
                    AppToastHelper.showToast("Saved to Downloads/Zero Code/${res.getOrNull()}", ChatToastType.SUCCESS)
                } else {
                    AppToastHelper.showToast(res.exceptionOrNull()?.message ?: "Could not save $downloadFileName", ChatToastType.ERROR)
                }
            } catch (e: Exception) {
                Log.e("ChatAudioPlayer", "Download failed: ${e.message}", e)
                AppToastHelper.showToast(e.message ?: "Could not save $downloadFileName", ChatToastType.ERROR)
            } finally {
                tempFile?.delete()
                isDownloading = false
            }
        }
    }

    LaunchedEffect(isPlaying) {
        while (isPlaying && isActive) {
            try {
                if (mediaPlayer.isPlaying) {
                    currentPositionMs = mediaPlayer.currentPosition
                }
            } catch (_: Exception) {
                break
            }
            delay(80)
        }
    }

    val accentBlue = Color(0xFF0EA5E9)
    val accentCyan = Color(0xFF38BDF8)
    val tealTint = if (isDark) Color(0xFF0B2F3A) else Color(0xFFDDF5F2)
    val tealIcon = if (isDark) Color(0xFF38BDF8) else Color(0xFF0F766E)
    val cardShape = RoundedCornerShape(22.dp)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .shadow(
                elevation = if (isDark) 8.dp else 4.dp,
                shape = cardShape,
                ambientColor = accentBlue.copy(alpha = if (isDark) 0.22f else 0.10f),
                spotColor = accentCyan.copy(alpha = if (isDark) 0.28f else 0.14f)
            ),
        shape = cardShape,
        color = if (isDark) Color(0xEE0A1727) else Color(0xFFF3F6F9),
        border = BorderStroke(
            1.dp,
            Brush.verticalGradient(
                if (isDark) listOf(Color.White.copy(alpha = 0.20f), accentCyan.copy(alpha = 0.24f))
                else listOf(Color.White.copy(alpha = 0.95f), Color(0xFFD4E4F2))
            )
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Play/Pause rounded square icon badge (Claude card style)
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(tealTint)
                    .border(
                        width = 0.8.dp,
                        color = if (isDark) accentCyan.copy(alpha = 0.30f) else tealIcon.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(13.dp)
                    )
                    .clickable(onClick = { playOrPauseAudio() }),
                contentAlignment = Alignment.Center
            ) {
                if (isBuffering) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = tealIcon,
                        strokeWidth = 2.dp
                    )
                } else {
                    AnimatedContent(
                        targetState = isPlaying,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "playPauseIcon"
                    ) { playing ->
                        Icon(
                            imageVector = if (playing) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (playing) L.common.pause else L.components.chatAudioPlayer.play,
                            tint = tealIcon,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(13.dp))

            // Center Title + Format / Live Progress
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = displayTitle,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                val metaText = if (isPlaying || currentPositionMs > 0) {
                    if (durationMs > 0) "$ext · ${formatAudioMs(currentPositionMs)} / ${formatAudioMs(durationMs)}"
                    else "$ext · ${formatAudioMs(currentPositionMs)}"
                } else if (durationMs > 0) {
                    "$ext · ${formatAudioMs(durationMs)}"
                } else {
                    ext
                }
                Text(
                    text = metaText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                    maxLines = 1
                )
                if (isPlaying || currentPositionMs > 0) {
                    Spacer(modifier = Modifier.height(5.dp))
                    val progress = if (durationMs > 0) (currentPositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = accentBlue,
                        trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Right Real Download button (saves to Downloads/Zero Code/<filename>)
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSaved) Color(0xFF10B981).copy(alpha = if (isDark) 0.24f else 0.14f)
                        else Color.Transparent
                    )
                    .clickable(enabled = !isDownloading, onClick = { downloadAudio() }),
                contentAlignment = Alignment.Center
            ) {
                if (isDownloading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = accentBlue,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = if (isSaved) Icons.Outlined.Check else Icons.Outlined.FileDownload,
                        contentDescription = if (isSaved) "Saved" else "Download $downloadFileName",
                        tint = if (isSaved) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.80f),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}
