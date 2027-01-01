package com.example.reproductoractualizado

enum class PlayMode { NORMAL, LOOP, SHUFFLE }

data class PlayerUiState(
    val songs: List<Song> = emptyList(),
    val loaded: Boolean = false,
    val currentIndex: Int = -1,
    val isPlaying: Boolean = false,
    val mode: PlayMode = PlayMode.NORMAL,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L
)





