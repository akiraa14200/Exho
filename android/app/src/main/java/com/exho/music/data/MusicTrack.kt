package com.exho.music.data

import android.net.Uri
import com.exho.music.data.local.LibraryTrackEntity

data class MusicTrack(
    val id: String,
    val title: String,
    val artist: String,
    val album: String = "",
    val artworkUrl: String = "",
    val playableUrl: String = "",
    val pageUrl: String = "",
    val durationMs: Long = 0L,
    val provider: String = "unknown",
    val previewOnly: Boolean = false,
    val isLocal: Boolean = false
) {
    val durationLabel: String
        get() {
            val seconds = durationMs / 1000
            return "%d:%02d".format(seconds / 60, seconds % 60)
        }

    fun toEntity(
        favorite: Boolean = false,
        addedAt: Long = System.currentTimeMillis()
    ) = LibraryTrackEntity(
        id = id,
        title = title,
        artist = artist,
        album = album,
        artworkUrl = artworkUrl,
        playableUrl = playableUrl,
        pageUrl = pageUrl,
        durationMs = durationMs,
        provider = provider,
        previewOnly = previewOnly,
        isLocal = isLocal,
        isFavorite = favorite,
        addedAt = addedAt
    )

    companion object {
        fun fromEntity(entity: LibraryTrackEntity) = MusicTrack(
            id = entity.id,
            title = entity.title,
            artist = entity.artist,
            album = entity.album,
            artworkUrl = entity.artworkUrl,
            playableUrl = entity.playableUrl,
            pageUrl = entity.pageUrl,
            durationMs = entity.durationMs,
            provider = entity.provider,
            previewOnly = entity.previewOnly,
            isLocal = entity.isLocal
        )
    }
}

fun String.asSafeUri(): Uri? = runCatching { Uri.parse(this) }.getOrNull()
