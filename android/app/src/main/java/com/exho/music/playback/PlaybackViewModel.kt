package com.exho.music.playback

import android.app.Application
import android.content.ComponentName
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.exho.music.data.MusicTrack
import com.exho.music.data.asSafeUri
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class PlaybackUiState(
    val track: MusicTrack? = null,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val error: String? = null,
    val connected: Boolean = false
)

class PlaybackViewModel(application: Application) : AndroidViewModel(application) {
    private var controller: MediaController? = null
    private var controllerFuture: com.google.common.util.concurrent.ListenableFuture<MediaController>? = null
    private var queue: List<MusicTrack> = emptyList()
    private var pending: Pair<MusicTrack, List<MusicTrack>>? = null

    private val _state = MutableStateFlow(PlaybackUiState())
    val state = _state.asStateFlow()

    private val listener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _state.value = _state.value.copy(isPlaying = isPlaying)
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            val track = queue.firstOrNull { it.id == mediaItem?.mediaId }
            _state.value = _state.value.copy(
                track = track ?: _state.value.track,
                positionMs = 0L,
                durationMs = controller?.duration?.takeIf { it > 0L } ?: (track?.durationMs ?: 0L),
                error = null
            )
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            refreshPosition()
        }

        override fun onPlayerError(error: PlaybackException) {
            _state.value = _state.value.copy(
                isPlaying = false,
                error = error.message ?: "The audio source could not be played."
            )
        }
    }

    init {
        val token = SessionToken(application, ComponentName(application, ExhoPlaybackService::class.java))
        val future = MediaController.Builder(application, token).buildAsync()
        controllerFuture = future
        future.addListener({
            runCatching {
                controller = future.get().also { player ->
                    player.addListener(listener)
                    _state.value = _state.value.copy(connected = true)
                }
                pending?.let { (track, tracks) ->
                    pending = null
                    playNow(track, tracks)
                }
            }.onFailure {
                _state.value = _state.value.copy(error = "Playback service could not be started.")
            }
        }, ContextCompat.getMainExecutor(application))
    }

    fun play(track: MusicTrack, tracks: List<MusicTrack> = listOf(track)) {
        if (track.playableUrl.isBlank()) {
            _state.value = _state.value.copy(
                track = track,
                isPlaying = false,
                error = "This catalogue item has no playable preview. Import a local audio file or choose a playable source."
            )
            return
        }
        if (controller == null) {
            pending = track to tracks
            _state.value = _state.value.copy(track = track, error = null)
            return
        }
        playNow(track, tracks)
    }

    private fun playNow(track: MusicTrack, tracks: List<MusicTrack>) {
        val player = controller ?: return
        queue = if (tracks.isEmpty()) listOf(track) else tracks
        val index = queue.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
        val items = queue.map { item ->
            val metadataBuilder = MediaMetadata.Builder()
                .setTitle(item.title)
                .setArtist(item.artist)
            item.artworkUrl.asSafeUri()?.let(metadataBuilder::setArtworkUri)
            MediaItem.Builder()
                .setMediaId(item.id)
                .setUri(Uri.parse(item.playableUrl))
                .setMediaMetadata(metadataBuilder.build())
                .build()
        }
        _state.value = _state.value.copy(track = track, isPlaying = false, positionMs = 0L, error = null)
        player.setMediaItems(items, index, 0L)
        player.prepare()
        player.play()
    }

    fun toggle() {
        controller?.let { if (it.isPlaying) it.pause() else it.play() }
    }

    fun next() {
        controller?.let { if (it.hasNextMediaItem()) it.seekToNextMediaItem() }
    }

    fun previous() {
        controller?.let {
            if (it.currentPosition > 3_000L) it.seekTo(0L)
            else if (it.hasPreviousMediaItem()) it.seekToPreviousMediaItem()
        }
    }

    fun seekTo(positionMs: Long) {
        controller?.seekTo(positionMs.coerceAtLeast(0L))
        refreshPosition()
    }

    fun toggleShuffle() {
        controller?.let { it.shuffleModeEnabled = !it.shuffleModeEnabled }
    }

    fun toggleRepeat() {
        controller?.let {
            it.repeatMode = when (it.repeatMode) {
                Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                else -> Player.REPEAT_MODE_OFF
            }
        }
    }

    fun refreshPosition() {
        val player = controller ?: return
        val duration = player.duration.takeIf { it > 0L } ?: (_state.value.track?.durationMs ?: 0L)
        _state.value = _state.value.copy(
            isPlaying = player.isPlaying,
            positionMs = player.currentPosition.coerceAtLeast(0L),
            durationMs = duration
        )
    }

    override fun onCleared() {
        controller?.removeListener(listener)
        controller?.release()
        controller = null
        controllerFuture?.cancel(true)
        controllerFuture = null
        super.onCleared()
    }
}
