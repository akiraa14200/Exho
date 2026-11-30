package com.exho.music.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.exho.music.data.MusicTrack
import com.exho.music.data.local.PlaylistEntity
import com.exho.music.playback.PlaybackUiState
import com.exho.music.playback.PlaybackViewModel
import kotlinx.coroutines.delay

private enum class ExhoTab(val label: String) {
    Home("Home"), Explore("Explore"), Search("Search"), Library("Library"), Settings("Settings")
}

@Composable
fun ExhoRoot(
    musicViewModel: MusicViewModel = viewModel(),
    playbackViewModel: PlaybackViewModel = viewModel()
) {
    val library by musicViewModel.library.collectAsState()
    val favorites by musicViewModel.favorites.collectAsState()
    val recent by musicViewModel.recent.collectAsState()
    val playlists by musicViewModel.playlists.collectAsState()
    val results by musicViewModel.results.collectAsState()
    val searchQuery by musicViewModel.query.collectAsState()
    val searching by musicViewModel.searching.collectAsState()
    val searchError by musicViewModel.error.collectAsState()
    val playback by playbackViewModel.state.collectAsState()
    var tab by rememberSaveable { mutableStateOf(ExhoTab.Home) }
    var showPlayer by rememberSaveable { mutableStateOf(false) }
    var playlistDialog by remember { mutableStateOf(false) }

    val importAudio = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) musicViewModel.importLocal(uri)
    }

    LaunchedEffect(playback.track?.id) {
        while (playback.track != null) {
            playbackViewModel.refreshPosition()
            delay(500)
        }
    }

    Scaffold(
        containerColor = Color(0xFF080D09),
        bottomBar = {
            Column {
                playback.track?.let { track ->
                    MiniPlayer(track, playback.isPlaying, { showPlayer = true }, playbackViewModel::toggle)
                }
                NavigationBar(containerColor = Color(0xFF101711), contentColor = Color(0xFFD5F77B)) {
                    ExhoTab.entries.forEach { item ->
                        val icon = when (item) {
                            ExhoTab.Home -> Icons.Rounded.Home
                            ExhoTab.Explore -> Icons.Rounded.Explore
                            ExhoTab.Search -> Icons.Rounded.Search
                            ExhoTab.Library -> Icons.Rounded.LibraryMusic
                            ExhoTab.Settings -> Icons.Rounded.Settings
                        }
                        NavigationBarItem(
                            selected = tab == item,
                            onClick = { tab = item },
                            icon = { Icon(icon, contentDescription = item.label) },
                            label = { Text(item.label, fontSize = 10.sp) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).background(Color(0xFF080D09))) {
            ExhoHeader(
                onImport = { importAudio.launch(arrayOf("audio/*")) },
                onSearch = { tab = ExhoTab.Search }
            )
            when (tab) {
                ExhoTab.Home -> HomeScreen(
                    recent = recent,
                    libraryCount = library.size,
                    onSearch = { tab = ExhoTab.Search },
                    onPlay = { track ->
                        playbackViewModel.play(track, recent.ifEmpty { listOf(track) })
                        musicViewModel.recordPlayed(track)
                    }
                )
                ExhoTab.Explore -> ExploreScreen { query ->
                    tab = ExhoTab.Search
                    musicViewModel.search(query)
                }
                ExhoTab.Search -> SearchScreen(
                    searchQuery, results, searching, searchError,
                    library.map { it.id }.toSet(),
                    favorites.map { it.id }.toSet(),
                    musicViewModel::search,
                    { track ->
                        playbackViewModel.play(track, results.ifEmpty { listOf(track) })
                        musicViewModel.recordPlayed(track)
                    },
                    musicViewModel::save,
                    musicViewModel::toggleFavorite
                )
                ExhoTab.Library -> LibraryScreen(
                    library, favorites, recent, playlists,
                    { track ->
                        playbackViewModel.play(track, library.ifEmpty { listOf(track) })
                        musicViewModel.recordPlayed(track)
                    },
                    musicViewModel::remove,
                    musicViewModel::toggleFavorite,
                    { playlistDialog = true },
                    { importAudio.launch(arrayOf("audio/*")) }
                )
                ExhoTab.Settings -> SettingsScreen()
            }
        }
    }

    if (playlistDialog) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { playlistDialog = false },
            title = { Text("New playlist") },
            text = { OutlinedTextField(name, { name = it }, label = { Text("Playlist name") }, singleLine = true) },
            confirmButton = {
                TextButton(onClick = {
                    musicViewModel.createPlaylist(name)
                    playlistDialog = false
                }) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { playlistDialog = false }) { Text("Cancel") } }
        )
    }

    if (showPlayer && playback.track != null) {
        NowPlayingDialog(
            playback,
            { showPlayer = false },
            playbackViewModel::toggle,
            playbackViewModel::next,
            playbackViewModel::previous,
            playbackViewModel::seekTo,
            playbackViewModel::toggleShuffle,
            playbackViewModel::toggleRepeat
        )
    }
}

@Composable
private fun ExhoHeader(onImport: () -> Unit, onSearch: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, top = 18.dp, bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text("EXHO", color = Color(0xFFD5F77B), fontSize = 27.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
            Text("YOUR SOUND. YOUR SPACE.", color = Color(0xFF819083), fontSize = 9.sp, letterSpacing = 1.7.sp)
        }
        Row {
            IconButton(onClick = onSearch) { Icon(Icons.Rounded.Search, "Search", tint = Color.White) }
            IconButton(onClick = onImport) { Icon(Icons.Rounded.FolderOpen, "Import audio", tint = Color(0xFFD5F77B)) }
        }
    }
}

@Composable
private fun HomeScreen(recent: List<MusicTrack>, libraryCount: Int, onSearch: () -> Unit, onPlay: (MusicTrack) -> Unit) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Good music, good mood.", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text("A place for the sounds you love.", color = Color(0xFF8E9A90), fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp))
        }
        item {
            Card(
                onClick = onSearch,
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF172219)),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF253A25), Color(0xFF111B14)))).padding(20.dp)) {
                    Text("FIND YOUR NEXT FAVOURITE", color = Color(0xFFD5F77B), fontSize = 10.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold)
                    Text("Search the catalogue", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                    Text("Discover tracks and playable previews.", color = Color(0xFFB5C1B6), fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                SectionLabel("MADE FOR YOUR MOMENT")
                Text(libraryCount.toString() + " saved", color = Color(0xFF89958B), fontSize = 11.sp)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MoodCard("Late night", "Soft sounds", Color(0xFF354A35), Modifier.weight(1f), onSearch)
                MoodCard("Focus", "Stay in flow", Color(0xFF34464A), Modifier.weight(1f), onSearch)
            }
        }
        item { SectionLabel("RECENTLY PLAYED") }
        if (recent.isEmpty()) {
            item { EmptyState("Your listening starts here", "Search for music previews or import audio stored on your device.") }
        } else {
            items(recent, key = { it.id }) { track ->
                TrackRow(track, onPlay = { onPlay(track) }, onSave = {}, onFavorite = {}, showActions = false)
            }
        }
    }
}

@Composable
private fun MoodCard(title: String, subtitle: String, tint: Color, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier.height(112.dp).clip(RoundedCornerShape(18.dp))
            .background(Brush.linearGradient(listOf(tint, Color(0xFF172019))))
            .clickable(onClick = onClick)
            .padding(15.dp),
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Color(0xFFB8C2B8), fontSize = 11.sp)
    }
}

@Composable
private fun ExploreScreen(onGenre: (String) -> Unit) {
    val genres = listOf("Indie", "Pop", "Rock", "Electronic", "Hip-Hop", "Jazz", "Classical", "Ambient", "Soundtracks", "Acoustic", "R&B", "Lo-fi")
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("Explore sounds", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text("Choose a mood or genre to search the catalogue.", color = Color(0xFF8E9A90), fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp))
        }
        items(genres.chunked(2)) { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEachIndexed { index, genre ->
                    Card(
                        onClick = { onGenre(genre) },
                        modifier = Modifier.weight(1f).height(100.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = if (index == 0) Color(0xFF1C2B1E) else Color(0xFF1A242A))
                    ) {
                        Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.BottomStart) {
                            Text(genre, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        }
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun SearchScreen(
    query: String,
    results: List<MusicTrack>,
    searching: Boolean,
    error: String?,
    libraryIds: Set<String>,
    favoriteIds: Set<String>,
    onSearch: (String) -> Unit,
    onPlay: (MusicTrack) -> Unit,
    onSave: (MusicTrack) -> Unit,
    onFavorite: (MusicTrack) -> Unit
) {
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Text("Search", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = query,
            onValueChange = onSearch,
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            placeholder = { Text("Songs, artists, albums…", color = Color(0xFF78847A)) },
            leadingIcon = { Icon(Icons.Rounded.Search, null, tint = Color(0xFFD5F77B)) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSearch(query) })
        )
        Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            SectionLabel("CATALOGUE + YOUR LIBRARY")
            Spacer(Modifier.weight(1f))
            if (searching) CircularProgressIndicator(Modifier.size(18.dp), color = Color(0xFFD5F77B), strokeWidth = 2.dp)
        }
        if (error != null) Text(error, color = Color(0xFFFFA69B), fontSize = 12.sp, modifier = Modifier.padding(vertical = 8.dp))
        if (query.isBlank()) {
            EmptyState("Search anything", "Results combine your saved tracks with the remote music catalogue.")
        } else if (!searching && results.isEmpty() && error == null) {
            EmptyState("No matches yet", "Try another song, artist or genre.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                items(results, key = { it.id }) { track ->
                    TrackRow(
                        track,
                        track.id in libraryIds,
                        track.id in favoriteIds,
                        { onPlay(track) },
                        { onSave(track) },
                        { onFavorite(track) }
                    )
                }
            }
        }
    }
}

@Composable
private fun LibraryScreen(
    tracks: List<MusicTrack>,
    favorites: List<MusicTrack>,
    recent: List<MusicTrack>,
    playlists: List<PlaylistEntity>,
    onPlay: (MusicTrack) -> Unit,
    onRemove: (MusicTrack) -> Unit,
    onFavorite: (MusicTrack) -> Unit,
    onCreatePlaylist: () -> Unit,
    onImport: () -> Unit
) {
    var filter by rememberSaveable { mutableStateOf("All") }
    val shown = when (filter) { "Liked" -> favorites; "Recent" -> recent; else -> tracks }
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("Your library", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text(tracks.size.toString() + " saved tracks", color = Color(0xFF8E9A90), fontSize = 12.sp)
            }
            IconButton(onClick = onCreatePlaylist) { Icon(Icons.Rounded.Add, "Create playlist", tint = Color(0xFFD5F77B)) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 12.dp)) {
            listOf("All", "Liked", "Recent").forEach { value ->
                Surface(
                    color = if (filter == value) Color(0xFFD5F77B) else Color(0xFF19221B),
                    shape = CircleShape,
                    modifier = Modifier.clickable { filter = value }
                ) {
                    Text(value, color = if (filter == value) Color(0xFF101610) else Color.White, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 15.dp, vertical = 8.dp))
                }
            }
            Surface(color = Color(0xFF19221B), shape = CircleShape, modifier = Modifier.clickable(onClick = onImport)) {
                Icon(Icons.Rounded.FolderOpen, "Import", tint = Color(0xFFD5F77B), modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp).size(17.dp))
            }
        }
        if (playlists.isNotEmpty()) {
            SectionLabel("PLAYLISTS")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 8.dp)) {
                playlists.take(3).forEach { playlist ->
                    Surface(color = Color(0xFF172219), shape = RoundedCornerShape(12.dp)) {
                        Text(playlist.name, color = Color.White, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp))
                    }
                }
            }
        }
        if (shown.isEmpty()) {
            EmptyState("Nothing here yet", "Save tracks from search or import audio from your device.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                items(shown, key = { it.id }) { track ->
                    TrackRow(
                        track, true, track.id in favorites.map { it.id }.toSet(),
                        { onPlay(track) }, { onRemove(track) }, { onFavorite(track) }, "Remove"
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen() {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Text("Settings", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text("Make EXHO feel right for you.", color = Color(0xFF8E9A90), fontSize = 13.sp, modifier = Modifier.padding(top = 5.dp))
        }
        item { SettingCard("Playback", "Background playback and media controls are handled by Android Media3.") }
        item { SettingCard("Library & storage", "Your saved tracks, playlists and listening history are stored locally with Room. Imported audio stays in its original device location.") }
        item { SettingCard("Catalogue access", "The current remote catalogue provides track metadata and short previews where available. It does not grant full-song streaming rights.") }
        item { SettingCard("Privacy", "EXHO does not require an account or upload your local library.") }
        item { SettingCard("About EXHO", "Native Android • Kotlin • Jetpack Compose • Media3 • Room") }
    }
}

@Composable
private fun SettingCard(title: String, description: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF151E17)), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(description, color = Color(0xFF9AA69C), fontSize = 12.sp, lineHeight = 18.sp, modifier = Modifier.padding(top = 6.dp))
        }
    }
}

@Composable
private fun TrackRow(
    track: MusicTrack,
    isSaved: Boolean = false,
    isFavorite: Boolean = false,
    onPlay: () -> Unit,
    onSave: () -> Unit,
    onFavorite: () -> Unit,
    saveLabel: String = "Save",
    showActions: Boolean = true
) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFF121A14))
            .clickable(onClick = onPlay).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(54.dp).clip(RoundedCornerShape(11.dp)).background(Color(0xFF263429)), contentAlignment = Alignment.Center) {
            if (track.artworkUrl.isNotBlank()) AsyncImage(model = track.artworkUrl, contentDescription = track.album, modifier = Modifier.fillMaxSize())
            else Icon(Icons.Rounded.LibraryMusic, null, tint = Color(0xFFD5F77B))
        }
        Column(Modifier.weight(1f).padding(horizontal = 11.dp)) {
            Text(track.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            Text(track.artist, color = Color(0xFF9AA69C), fontSize = 11.sp, maxLines = 1)
            Text(
                if (track.isLocal) "ON DEVICE" else if (track.previewOnly) "30-SECOND PREVIEW" else track.provider.uppercase(),
                color = Color(0xFFD5F77B), fontSize = 8.sp, letterSpacing = 1.sp, modifier = Modifier.padding(top = 3.dp)
            )
        }
        if (showActions) {
            IconButton(onClick = onFavorite) {
                Icon(Icons.Rounded.Favorite, "Favourite", tint = if (isFavorite) Color(0xFFD5F77B) else Color(0xFF68766B), modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = onSave) {
                val actionIcon = if (saveLabel == "Remove") Icons.Rounded.Delete else if (isSaved) Icons.Rounded.Check else Icons.Rounded.Add
                Icon(actionIcon, saveLabel, tint = Color(0xFFB8C6B8), modifier = Modifier.size(19.dp))
            }
        }
    }
}

@Composable
private fun MiniPlayer(track: MusicTrack, isPlaying: Boolean, onOpen: () -> Unit, onToggle: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(16.dp)).background(Color(0xFF1D2A20))
            .clickable(onClick = onOpen).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(38.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFF354637)), contentAlignment = Alignment.Center) {
            if (track.artworkUrl.isNotBlank()) AsyncImage(track.artworkUrl, null, modifier = Modifier.fillMaxSize())
            else Icon(Icons.Rounded.LibraryMusic, null, tint = Color(0xFFD5F77B))
        }
        Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
            Text(track.title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            Text(track.artist, color = Color(0xFF9EAA9F), fontSize = 10.sp, maxLines = 1)
        }
        IconButton(onClick = onToggle) {
            Icon(if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, "Play or pause", tint = Color(0xFFD5F77B))
        }
    }
}

@Composable
private fun NowPlayingDialog(
    state: PlaybackUiState,
    onDismiss: () -> Unit,
    onToggle: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Long) -> Unit,
    onShuffle: () -> Unit,
    onRepeat: () -> Unit
) {
    val track = state.track ?: return
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = Color(0xFF080D09)) {
            Column(
                Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDismiss) { Icon(Icons.Rounded.ArrowBack, "Close player", tint = Color.White) }
                    SectionLabel("NOW PLAYING")
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                    Box(
                        Modifier.fillMaxWidth().padding(horizontal = 12.dp).height(320.dp)
                            .clip(RoundedCornerShape(28.dp)).background(Color(0xFF1D2B20)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (track.artworkUrl.isNotBlank()) AsyncImage(track.artworkUrl, track.album, modifier = Modifier.fillMaxSize())
                        else Icon(Icons.Rounded.LibraryMusic, null, tint = Color(0xFFD5F77B), modifier = Modifier.size(72.dp))
                    }
                    Text(track.title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 26.dp), maxLines = 2)
                    Text(track.artist, color = Color(0xFF9AA69C), fontSize = 14.sp, modifier = Modifier.padding(top = 6.dp))
                    if (track.previewOnly) Text("PREVIEW STREAM", color = Color(0xFFD5F77B), fontSize = 9.sp, letterSpacing = 1.5.sp, modifier = Modifier.padding(top = 8.dp))
                    state.error?.let { Text(it, color = Color(0xFFFFA69B), fontSize = 11.sp, modifier = Modifier.padding(top = 10.dp)) }
                }
                Column(Modifier.fillMaxWidth()) {
                    val duration = state.durationMs.coerceAtLeast(1L)
                    Slider(
                        value = (state.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f),
                        onValueChange = { onSeek((it * duration).toLong()) },
                        colors = SliderDefaults.colors(thumbColor = Color(0xFFD5F77B), activeTrackColor = Color(0xFFD5F77B), inactiveTrackColor = Color(0xFF334136))
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(formatTime(state.positionMs), color = Color(0xFF8E9A90), fontSize = 10.sp)
                        Text(formatTime(state.durationMs), color = Color(0xFF8E9A90), fontSize = 10.sp)
                    }
                    Row(Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onShuffle) { Icon(Icons.Rounded.Shuffle, "Shuffle", tint = Color(0xFFB5C2B6)) }
                        IconButton(onClick = onPrevious, modifier = Modifier.size(54.dp)) { Icon(Icons.Rounded.SkipPrevious, "Previous", tint = Color.White, modifier = Modifier.size(34.dp)) }
                        Surface(shape = CircleShape, color = Color(0xFFD5F77B), modifier = Modifier.size(68.dp).clickable(onClick = onToggle)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, "Play or pause", tint = Color(0xFF101610), modifier = Modifier.size(38.dp))
                            }
                        }
                        IconButton(onClick = onNext, modifier = Modifier.size(54.dp)) { Icon(Icons.Rounded.SkipNext, "Next", tint = Color.White, modifier = Modifier.size(34.dp)) }
                        IconButton(onClick = onRepeat) { Icon(Icons.Rounded.Repeat, "Repeat", tint = Color(0xFFB5C2B6)) }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(value: String) {
    Text(value, color = Color(0xFFD5F77B), fontSize = 10.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold)
}

@Composable
private fun EmptyState(title: String, message: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 30.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Text(message, color = Color(0xFF8E9A90), fontSize = 12.sp, lineHeight = 18.sp, modifier = Modifier.padding(top = 6.dp))
    }
}

private fun formatTime(ms: Long): String {
    val seconds = ms.coerceAtLeast(0L) / 1000L
    return "%d:%02d".format(seconds / 60, seconds % 60)
}
