package ru.yandex.practicum.playlistmaker.ui.view_model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.yandex.practicum.playlistmaker.data.DatabaseMock
import ru.yandex.practicum.playlistmaker.data.LibraryRepositoryImpl
import ru.yandex.practicum.playlistmaker.data.PlaylistsRepositoryImpl
import ru.yandex.practicum.playlistmaker.domain.model.Playlist
import ru.yandex.practicum.playlistmaker.domain.model.Track

class PlaylistsViewModel : ViewModel() {
    private val database = DatabaseMock()
    private val playlistsRepository = PlaylistsRepositoryImpl(database)
    private val libraryRepository = LibraryRepositoryImpl(database)

    private val _playlists = MutableStateFlow<List<Playlist>>(emptyList())
    val playlists = _playlists.asStateFlow()
    private val _favorites = MutableStateFlow<List<Track>>(emptyList())
    val favorites = _favorites.asStateFlow()

    init { refreshPlaylists(); refreshFavorites() }

    private fun refreshPlaylists() { _playlists.value = database.allPlaylists() }
    private fun refreshFavorites() { _favorites.value = database.favorites() }

    fun createPlaylist(name: String, description: String, onSaved: () -> Unit) {
        viewModelScope.launch {
            playlistsRepository.addPlaylist(name, description)
            refreshPlaylists()
            onSaved()
        }
    }
    fun toggleFavorite(track: Track, onChanged: (Track) -> Unit) {
        viewModelScope.launch {
            val updated = libraryRepository.toggleFavorite(track)
            refreshFavorites()
            onChanged(updated)
        }
    }
    fun addTrack(track: Track, playlistId: Long, onAdded: (Boolean) -> Unit) {
        viewModelScope.launch {
            val added = playlistsRepository.addTrack(track, playlistId)
            refreshPlaylists()
            onAdded(added)
        }
    }
}
