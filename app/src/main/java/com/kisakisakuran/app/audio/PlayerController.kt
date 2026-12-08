package com.kisakisakuran.app.audio

import android.content.ComponentName
import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.guava.await
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

data class PlaybackUiState(
    val isConnected: Boolean = false,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val durationMs: Long = 0L,
    val playbackSpeed: Float = 1.0f,
    val currentAudioUrl: String? = null,
    val errorMessage: String? = null
)

@Singleton
class PlayerController @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var controller: MediaController? = null
    private var pendingPrepare: PendingMedia? = null
    private val _uiState = MutableStateFlow(PlaybackUiState())
    val uiState: StateFlow<PlaybackUiState> = _uiState.asStateFlow()

    private data class PendingMedia(val url: String, val title: String, val artist: String, val startMs: Long, val autoPlay: Boolean)

    init { connect() }

    private fun connect() {
        scope.launch {
            runCatching {
                val token = SessionToken(context, ComponentName(context, QuranPlaybackService::class.java))
                MediaController.Builder(context, token).buildAsync().await()
            }.onSuccess { mc ->
                controller = mc
                mc.addListener(playerListener)
                _uiState.update {
                    it.copy(isConnected = true, isPlaying = mc.isPlaying, durationMs = mc.duration.coerceAtLeast(0L), playbackSpeed = mc.playbackParameters.speed)
                }
                pendingPrepare?.let { p -> pendingPrepare = null; prepareMedia(p.url, p.title, p.artist, p.startMs, p.autoPlay) }
            }.onFailure { err ->
                _uiState.update { it.copy(errorMessage = err.localizedMessage ?: "Ses servisine bağlanılamadı") }
            }
        }
    }

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) { _uiState.update { it.copy(isPlaying = isPlaying) } }
        override fun onPlaybackStateChanged(playbackState: Int) {
            val active = controller ?: return
            _uiState.update {
                it.copy(
                    isBuffering = playbackState == Player.STATE_BUFFERING,
                    durationMs = active.duration.coerceAtLeast(0L),
                    errorMessage = if (playbackState == Player.STATE_READY) null else it.errorMessage
                )
            }
        }
        override fun onPlayerError(error: PlaybackException) {
            _uiState.update { it.copy(isPlaying = false, isBuffering = false, errorMessage = "Ses yüklenemedi: ${error.errorCodeName}") }
        }
    }

    fun prepareMedia(audioUrl: String, title: String, artist: String, startMs: Long = 0L, autoPlay: Boolean = false) {
        val active = controller ?: run { pendingPrepare = PendingMedia(audioUrl, title, artist, startMs, autoPlay); return }
        if (_uiState.value.currentAudioUrl == audioUrl && active.mediaItemCount > 0) return
        val mediaItem = MediaItem.Builder().setUri(audioUrl)
            .setMediaMetadata(MediaMetadata.Builder().setTitle(title).setArtist(artist).build()).build()
        active.setMediaItem(mediaItem, startMs.coerceAtLeast(0L))
        active.prepare()
        active.playWhenReady = autoPlay
        _uiState.update { it.copy(currentAudioUrl = audioUrl, errorMessage = null) }
    }

    fun currentPositionMs(): Long = controller?.currentPosition?.coerceAtLeast(0L) ?: 0L
    fun togglePlayPause() {
        val active = controller ?: return
        if (active.isPlaying) active.pause()
        else { if (active.playbackState == Player.STATE_ENDED) active.seekTo(0L); active.play() }
    }
    fun seekTo(positionMs: Long, playAfterSeek: Boolean? = null) {
        val active = controller ?: return
        active.seekTo(positionMs.coerceAtLeast(0L))
        if (playAfterSeek == true && !active.isPlaying) active.play()
    }
    fun setSpeed(speed: Float) { controller?.setPlaybackSpeed(speed); _uiState.update { it.copy(playbackSpeed = speed) } }
    fun clearError() { _uiState.update { it.copy(errorMessage = null) } }
}
