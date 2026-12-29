package ru.yandex.practicum.playlistmaker.domain.api

import kotlinx.coroutines.flow.Flow
import ru.yandex.practicum.playlistmaker.domain.model.Playlist
import ru.yandex.practicum.playlistmaker.domain.model.Track

interface PlaylistsRepository {
    fun getAllPlaylists(): Flow<List<Playlist>>
    suspend fun addPlaylist(name: String, description: String)
    suspend fun addTrack(track: Track, playlistId: Long): Boolean
}
interface LibraryRepository {
    fun getFavorites(): Flow<List<Track>>
    suspend fun toggleFavorite(track: Track): Track
}
