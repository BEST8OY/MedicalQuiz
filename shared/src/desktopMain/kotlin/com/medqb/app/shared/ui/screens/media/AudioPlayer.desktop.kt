package com.medqb.app.shared.ui.screens.media

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.medqb.app.shared.platform.Logger
import com.medqb.app.shared.platform.VlcDiscovery
import com.medqb.app.shared.ui.LocalIoDispatcher
import com.medqb.app.shared.ui.components.ContentMaxWidth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import uk.co.caprica.vlcj.player.base.MediaPlayer
import uk.co.caprica.vlcj.player.base.MediaPlayerEventAdapter
import uk.co.caprica.vlcj.player.component.AudioPlayerComponent
import java.io.File
import kotlin.time.Duration.Companion.milliseconds

@Composable
actual fun AudioPlayer(
    filePath: String,
    modifier: Modifier,
    isActivePage: Boolean
) {
    var isPlaying by remember { mutableStateOf(false) }
    var currentTime by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }
    var volume by remember { mutableIntStateOf(100) }
    var audioPlayer by remember { mutableStateOf<AudioPlayerComponent?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var vlcDiscovered by remember { mutableStateOf(false) }
    val ioContext = LocalIoDispatcher.current
    val uiScope = rememberCoroutineScope()

    // Initialize VLC using cached discovery
    LaunchedEffect(ioContext) {
        val available = withContext(ioContext) { VlcDiscovery.isAvailable() }
        vlcDiscovered = available
        if (!available) {
            errorMessage = "VLC not found. Please install VLC media player."
            Logger.w("AudioPlayer", "VLC discovery failed: ${VlcDiscovery.getLastError()}")
        }
    }

    // Initialize audio player after VLC is discovered
    LaunchedEffect(filePath, vlcDiscovered) {
        if (!vlcDiscovered || errorMessage != null) return@LaunchedEffect

        try {
            audioPlayer?.mediaPlayer()?.controls()?.stop()
            audioPlayer?.release()
            audioPlayer = null

            val component = AudioPlayerComponent()
            audioPlayer = component

            component.mediaPlayer().events().addMediaPlayerEventListener(object : MediaPlayerEventAdapter() {
                override fun playing(mediaPlayer: MediaPlayer) {
                    val mediaLength = mediaPlayer.status().length().coerceAtLeast(0L)
                    uiScope.launch {
                        isPlaying = true
                        duration = mediaLength
                    }
                }

                override fun paused(mediaPlayer: MediaPlayer) {
                    uiScope.launch {
                        isPlaying = false
                    }
                }

                override fun stopped(mediaPlayer: MediaPlayer) {
                    uiScope.launch {
                        isPlaying = false
                    }
                }

                override fun finished(mediaPlayer: MediaPlayer) {
                    uiScope.launch {
                        isPlaying = false
                        currentTime = 0L
                    }
                }
            })

            // Prepare media but don't autoplay
            component.mediaPlayer().media().prepare(File(filePath).absolutePath)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            errorMessage = "Failed to load audio: ${e.message}"
            Logger.e("AudioPlayer", "Audio player error: ${e.message}", e)
        }
    }

    // Update time periodically
    LaunchedEffect(isPlaying) {
        while (isPlaying && isActive) {
            delay(100.milliseconds)
            audioPlayer?.mediaPlayer()?.status()?.time()?.let {
                currentTime = it
            }
        }
    }

    // Pause when not on active page
    LaunchedEffect(isActivePage) {
        if (!isActivePage && isPlaying) {
            audioPlayer?.mediaPlayer()?.controls()?.pause()
        }
    }

    // Cleanup
    DisposableEffect(Unit) {
        onDispose {
            try {
                audioPlayer?.mediaPlayer()?.controls()?.stop()
                audioPlayer?.release()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.e("AudioPlayer", "Error cleaning up audio player: ${e.message}", e)
            } finally {
                audioPlayer = null
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        if (errorMessage != null) {
            VlcErrorState(
                message = errorMessage!!,
                onRetry = {
                    uiScope.launch {
                        val available = withContext(ioContext) { VlcDiscovery.retry() }
                        if (available) {
                            errorMessage = null
                            vlcDiscovered = true
                        } else {
                            errorMessage = "VLC not found. Please install VLC media player."
                            Logger.w("AudioPlayer", "VLC retry failed: ${VlcDiscovery.getLastError()}")
                        }
                    }
                },
            )
        } else {
            // Audio player UI
            Card(
                modifier = Modifier
                    .widthIn(max = ContentMaxWidth.MediaControls)
                    .fillMaxWidth()
                    .padding(40.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // File name
                    Text(
                        text = File(filePath).name,
                        style = MaterialTheme.typography.titleMedium
                    )

                    // Progress bar
                    if (duration > 0) {
                        LinearProgressIndicator(
                            progress = { (currentTime.toFloat() / duration.toFloat()).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    // Time display
                    if (duration > 0) {
                        Text(
                            text = "${formatMediaDuration(currentTime)} / ${formatMediaDuration(duration)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Play/Pause button
                        IconButton(
                            onClick = {
                                audioPlayer?.mediaPlayer()?.let { player ->
                                    if (isPlaying) player.controls().pause() else player.controls().play()
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.PauseCircle else Icons.Default.PlayCircle,
                                contentDescription = if (isPlaying) "Pause audio" else "Play audio",
                                modifier = Modifier.size(48.dp)
                            )
                        }

                        // Volume control
                        DesktopVolumeControl(
                            volume = volume,
                            onVolumeChange = { newVolume ->
                                volume = newVolume
                                audioPlayer?.mediaPlayer()?.audio()?.setVolume(volume)
                            },
                            modifier = Modifier.weight(1f).padding(start = 16.dp),
                        )
                    }
                }
            }
        }
    }
}
