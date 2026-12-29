package ru.yandex.practicum.playlistmaker.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import ru.yandex.practicum.playlistmaker.domain.model.Playlist
import ru.yandex.practicum.playlistmaker.domain.model.Track
import java.util.concurrent.atomic.AtomicLong

/** Временное in-memory хранилище для функциональности спринта 8. */
class DatabaseMock {
    private val playlistIds = AtomicLong(2)
    private val tracks = mutableListOf(
        Track(1, "Yesterday (Remastered 2009)", "The Beatles", "02:05"),
        Track(2, "Here Comes The Sun (Remastered 2009)", "The Beatles", "03:07"),
        Track(3, "No Reply", "The Beatles", "02:32"),
        Track(4, "Let It Be", "The Beatles", "04:03"),
        Track(5, "Girl", "The Beatles", "02:18"),
        Track(6, "Michelle", "The Beatles", "02:47"),
        Track(7, "Eleanor Rigby", "The Beatles", "03:18"),
        Track(8, "Come Together", "The Beatles", "04:19")
    )
    private val playlists = mutableListOf(
        Playlist(1, "Избранные мелодии", "Композиции для хорошего настроения"),
        Playlist(2, "Вечерний плейлист", "Музыка для отдыха")
    )

    @Synchronized fun allPlaylists(): List<Playlist> = playlists.map { p ->
        p.copy(tracks = tracks.filter { p.id in it.playlistIds })
    }
    fun observePlaylists(): Flow<List<Playlist>> = flow { emit(allPlaylists()) }
    @Synchronized fun createPlaylist(name: String, description: String) {
        playlists.add(Playlist(playlistIds.incrementAndGet(), name.trim(), description.trim()))
    }
    @Synchronized fun toggleFavorite(track: Track): Track {
        val index = tracks.indexOfFirst { it.id == track.id }
        val current = if (index >= 0) tracks[index] else track
        val changed = current.copy(favorite = !current.favorite)
        if (index >= 0) tracks[index] = changed else tracks.add(changed)
        return changed
    }
    @Synchronized fun setPlaylistMembership(track: Track, playlistId: Long): Boolean {
        val index = tracks.indexOfFirst { it.id == track.id }
        val current = if (index >= 0) tracks[index] else track
        val alreadyAdded = playlistId in current.playlistIds
        val changed = current.copy(playlistIds = if (alreadyAdded) current.playlistIds else current.playlistIds + playlistId)
        if (index >= 0) tracks[index] = changed else tracks.add(changed)
        return !alreadyAdded
    }
    @Synchronized fun favorites(): List<Track> = tracks.filter { it.favorite }
}
