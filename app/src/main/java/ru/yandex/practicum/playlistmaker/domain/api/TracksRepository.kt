package ru.yandex.practicum.playlistmaker.domain.api
import ru.yandex.practicum.playlistmaker.domain.model.Track
interface TracksRepository { suspend fun searchTracks(expression: String): List<Track>; suspend fun searchTracksContains(expression: String): List<Track> = searchTracks(expression) }