package com.exho.music.data

import com.exho.music.data.local.ExhoDao
import com.exho.music.data.local.PlaylistEntity
import com.exho.music.data.local.PlaylistTrackEntity
import com.exho.music.data.local.SearchHistoryEntity
import kotlinx.coroutines.flow.map
import java.util.UUID

class MusicRepository(
    private val dao: ExhoDao,
    private val catalog: ITunesCatalog = ITunesCatalog()
) {
    val library = dao.observeLibrary().map { rows -> rows.map { MusicTrack.fromEntity(it) } }
    val favorites = dao.observeFavorites().map { rows -> rows.map { MusicTrack.fromEntity(it) } }
    val recent = dao.observeRecent().map { rows -> rows.map { MusicTrack.fromEntity(it) } }
    val searchHistory = dao.observeSearchHistory()
    val playlists = dao.observePlaylists()

    suspend fun search(query: String): List<MusicTrack> {
        val q = query.trim()
        if (q.isEmpty()) return emptyList()
        dao.saveSearch(SearchHistoryEntity(q, System.currentTimeMillis()))
        val local = dao.searchLibrary(q).map { MusicTrack.fromEntity(it) }
        val remote = catalog.search(q)
        return (local + remote).distinctBy {
            "${it.title.lowercase()}|${it.artist.lowercase()}"
        }
    }

    suspend fun save(track: MusicTrack) {
        val existing = dao.findTrack(track.id)
        dao.saveTrack(track.toEntity(
            favorite = existing?.isFavorite ?: false,
            addedAt = existing?.addedAt ?: System.currentTimeMillis()
        ).copy(
            lastPlayedAt = existing?.lastPlayedAt,
            playCount = existing?.playCount ?: 0
        ))
    }

    suspend fun toggleFavorite(track: MusicTrack) {
        if (dao.findTrack(track.id) == null) save(track)
        dao.toggleFavorite(track.id)
    }

    suspend fun remove(track: MusicTrack) = dao.removeTrack(track.id)

    suspend fun markPlayed(track: MusicTrack) {
        if (dao.findTrack(track.id) == null) save(track)
        dao.markPlayed(track.id, System.currentTimeMillis())
    }

    suspend fun createPlaylist(name: String) {
        val cleaned = name.trim()
        if (cleaned.isNotEmpty()) {
            dao.createPlaylist(PlaylistEntity(UUID.randomUUID().toString(), cleaned, System.currentTimeMillis()))
        }
    }

    suspend fun addToPlaylist(playlistId: String, track: MusicTrack) {
        save(track)
        dao.addToPlaylist(PlaylistTrackEntity(playlistId, track.id, dao.playlistSize(playlistId)))
    }

    suspend fun clearSearchHistory() = dao.clearSearchHistory()
}
