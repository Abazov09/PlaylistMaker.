package ru.yandex.practicum.playlistmaker.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import ru.yandex.practicum.playlistmaker.domain.api.LibraryRepository
import ru.yandex.practicum.playlistmaker.domain.api.PlaylistsRepository
import ru.yandex.practicum.playlistmaker.domain.model.Playlist
import ru.yandex.practicum.playlistmaker.domain.model.Track

class PlaylistsRepositoryImpl(private val database: DatabaseMock) : PlaylistsRepository {
    override fun getAllPlaylists(): Flow<List<Playlist>> = database.observePlaylists()
    override suspend fun addPlaylist(name: String, description: String) = database.createPlaylist(name, description)
    override suspend fun addTrack(track: Track, playlistId: Long): Boolean = database.setPlaylistMembership(track, playlistId)
}
class LibraryRepositoryImpl(private val database: DatabaseMock) : LibraryRepository {
    override fun getFavorites(): Flow<List<Track>> = flow { emit(database.favorites()) }
    override suspend fun toggleFavorite(track: Track): Track = database.toggleFavorite(track)
}
