package ru.yandex.practicum.playlistmaker.domain.model

data class Track(
    val id: Int,
    val trackName: String,
    val artistName: String,
    val trackTime: String,
    val artworkUrl: String = "",
    val favorite: Boolean = false,
    val playlistIds: Set<Long> = emptySet()
)
