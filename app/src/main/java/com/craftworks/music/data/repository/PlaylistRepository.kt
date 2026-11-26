package com.craftworks.music.data.repository

import androidx.media3.common.MediaItem
import com.craftworks.music.data.model.MediaQuery
import com.craftworks.music.managers.MediaProviderManager
import kotlinx.coroutines.coroutineScope
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlaylistRepository @Inject constructor() {

    private data class CachedPlaylist(
        val songs: List<MediaItem>,
        val timestamp: Long
    )

    private val playlistCache = ConcurrentHashMap<String, CachedPlaylist>()
    private val cacheTtlMs = 3 * 60 * 1000L // 3 minutos

    suspend fun getPlaylists(query: MediaQuery.PlaylistListQuery): List<MediaItem> = coroutineScope {
        MediaProviderManager.currentProvider.value?.getPlaylistList(query)?.map { it.toMediaItem() } ?: listOf()
    }

    suspend fun getPlaylistSongs(playlistId: String): List<MediaItem> = coroutineScope {
        val now = System.currentTimeMillis()
        val cached = playlistCache[playlistId]
        if (cached != null && (now - cached.timestamp) < cacheTtlMs) {
            return@coroutineScope cached.songs
        }

        val songs = MediaProviderManager.currentProvider.value?.getPlaylistSongList(playlistId)?.map { it.toMediaItem() } ?: listOf()
        if (songs.isNotEmpty()) {
            playlistCache[playlistId] = CachedPlaylist(songs, now)
        }
        songs
    }

    suspend fun createPlaylist(name: String, comment: String = "", songsToAdd: List<String>, public: Boolean) {
        val playlistId = MediaProviderManager.currentProvider.value?.createPlaylist(name, comment, public = public)
        if (playlistId != null) addSongsToPlaylist(playlistId, songsToAdd)
    }

    suspend fun addSongsToPlaylist(playlistId: String, songsToAdd: List<String>) {
        MediaProviderManager.currentProvider.value?.addToPlaylist(playlistId, songsToAdd)
        playlistCache.remove(playlistId)
    }

    suspend fun removeSongsFromPlaylist(playlistId: String, songsToRemove: List<String>) {
        MediaProviderManager.currentProvider.value?.removeFromPlaylist(playlistId, songsToRemove)
        playlistCache.remove(playlistId)
    }

    suspend fun deletePlaylist(playlistId: String) {
        MediaProviderManager.currentProvider.value?.deletePlaylist(playlistId)
        playlistCache.remove(playlistId)
    }
}
