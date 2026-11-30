package com.exho.music.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "library_tracks")
data class LibraryTrackEntity(
    @PrimaryKey val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val artworkUrl: String,
    val playableUrl: String,
    val pageUrl: String,
    val durationMs: Long,
    val provider: String,
    val previewOnly: Boolean,
    val isLocal: Boolean,
    val isFavorite: Boolean,
    val addedAt: Long,
    val lastPlayedAt: Long? = null,
    val playCount: Int = 0
)

@Entity(tableName = "search_history")
data class SearchHistoryEntity(
    @PrimaryKey val query: String,
    val searchedAt: Long
)

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey val id: String,
    val name: String,
    val createdAt: Long
)

@Entity(
    tableName = "playlist_tracks",
    primaryKeys = ["playlistId", "trackId"]
)
data class PlaylistTrackEntity(
    val playlistId: String,
    val trackId: String,
    val position: Int
)

@Dao
interface ExhoDao {
    @Query("SELECT * FROM library_tracks ORDER BY addedAt DESC")
    fun observeLibrary(): Flow<List<LibraryTrackEntity>>

    @Query("SELECT * FROM library_tracks WHERE isFavorite = 1 ORDER BY addedAt DESC")
    fun observeFavorites(): Flow<List<LibraryTrackEntity>>

    @Query("SELECT * FROM library_tracks WHERE lastPlayedAt IS NOT NULL ORDER BY lastPlayedAt DESC LIMIT 20")
    fun observeRecent(): Flow<List<LibraryTrackEntity>>

    @Query("SELECT * FROM library_tracks WHERE title LIKE '%' || :query || '%' OR artist LIKE '%' || :query || '%' OR album LIKE '%' || :query || '%' ORDER BY addedAt DESC LIMIT 50")
    suspend fun searchLibrary(query: String): List<LibraryTrackEntity>

    @Query("SELECT * FROM library_tracks WHERE id = :id LIMIT 1")
    suspend fun findTrack(id: String): LibraryTrackEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveTrack(track: LibraryTrackEntity)

    @Query("DELETE FROM library_tracks WHERE id = :id")
    suspend fun removeTrack(id: String)

    @Query("UPDATE library_tracks SET isFavorite = CASE WHEN isFavorite = 1 THEN 0 ELSE 1 END WHERE id = :id")
    suspend fun toggleFavorite(id: String)

    @Query("UPDATE library_tracks SET lastPlayedAt = :playedAt, playCount = playCount + 1 WHERE id = :id")
    suspend fun markPlayed(id: String, playedAt: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSearch(item: SearchHistoryEntity)

    @Query("SELECT * FROM search_history ORDER BY searchedAt DESC LIMIT 12")
    fun observeSearchHistory(): Flow<List<SearchHistoryEntity>>

    @Query("DELETE FROM search_history")
    suspend fun clearSearchHistory()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun createPlaylist(playlist: PlaylistEntity)

    @Query("SELECT * FROM playlists ORDER BY createdAt DESC")
    fun observePlaylists(): Flow<List<PlaylistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addToPlaylist(item: PlaylistTrackEntity)

    @Query("SELECT COUNT(*) FROM playlist_tracks WHERE playlistId = :playlistId")
    suspend fun playlistSize(playlistId: String): Int
}

@Database(
    entities = [LibraryTrackEntity::class, SearchHistoryEntity::class, PlaylistEntity::class, PlaylistTrackEntity::class],
    version = 1,
    exportSchema = true
)
abstract class ExhoDatabase : RoomDatabase() {
    abstract fun dao(): ExhoDao

    companion object {
        @Volatile private var INSTANCE: ExhoDatabase? = null

        fun get(context: Context): ExhoDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ExhoDatabase::class.java,
                    "exho-library.db"
                ).build().also { INSTANCE = it }
            }
    }
}
