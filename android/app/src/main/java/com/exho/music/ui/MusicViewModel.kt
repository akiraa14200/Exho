package com.exho.music.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.exho.music.data.MusicRepository
import com.exho.music.data.MusicTrack
import com.exho.music.data.local.ExhoDatabase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MusicViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = MusicRepository(ExhoDatabase.get(application).dao())
    val library = repository.library.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val favorites = repository.favorites.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val recent = repository.recent.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val searchHistory = repository.searchHistory.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val playlists = repository.playlists.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _query = MutableStateFlow("")
    val query = _query.asStateFlow()
    private val _results = MutableStateFlow<List<MusicTrack>>(emptyList())
    val results = _results.asStateFlow()
    private val _searching = MutableStateFlow(false)
    val searching = _searching.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()
    private var searchJob: Job? = null

    fun search(query: String) {
        _query.value = query
        searchJob?.cancel()
        if (query.isBlank()) {
            _results.value = emptyList()
            _error.value = null
            _searching.value = false
            return
        }
        searchJob = viewModelScope.launch {
            delay(300)
            _searching.value = true
            _error.value = null
            try {
                _results.value = repository.search(query)
            } catch (error: Exception) {
                _error.value = error.message ?: "Search is temporarily unavailable."
                _results.value = emptyList()
            } finally {
                _searching.value = false
            }
        }
    }

    fun save(track: MusicTrack) = viewModelScope.launch { repository.save(track) }
    fun remove(track: MusicTrack) = viewModelScope.launch { repository.remove(track) }
    fun toggleFavorite(track: MusicTrack) = viewModelScope.launch { repository.toggleFavorite(track) }
    fun recordPlayed(track: MusicTrack) = viewModelScope.launch { repository.markPlayed(track) }
    fun createPlaylist(name: String) = viewModelScope.launch { repository.createPlaylist(name) }
    fun clearSearchHistory() = viewModelScope.launch { repository.clearSearchHistory() }

    fun importLocal(uri: Uri) {
        val context = getApplication<Application>()
        runCatching {
            context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val displayName = runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
        }.getOrNull().orEmpty()
        val title = displayName.substringBeforeLast('.', displayName).takeIf { it.isNotBlank() } ?: "Imported audio"

        val track = MusicTrack(
            id = "device:$uri",
            title = title,
            artist = "On this device",
            playableUrl = uri.toString(),
            provider = "device",
            previewOnly = false,
            isLocal = true
        )
        save(track)
    }
}
