package com.example.reproductoractualizado

import java.text.Normalizer

fun formatTime(ms: Long): String {
    val totalSeconds = ms / 1000
    return "%02d:%02d".format(totalSeconds / 60, totalSeconds % 60)
}

private fun String.normalized(): String =
    Normalizer.normalize(this, Normalizer.Form.NFD)
        .replace("\\p{Mn}+".toRegex(), "")
        .lowercase()

fun matchesSearch(query: String, title: String, artist: String): Boolean {
    val q = query.trim().normalized()
    return q.isEmpty() || title.normalized().contains(q) || artist.normalized().contains(q)
}

fun PlayMode.next(): PlayMode = when (this) {
    PlayMode.NORMAL -> PlayMode.LOOP
    PlayMode.LOOP -> PlayMode.SHUFFLE
    PlayMode.SHUFFLE -> PlayMode.NORMAL
}

fun nextIndex(current: Int, count: Int): Int = (current + 1) % count

fun previousIndex(current: Int, count: Int): Int = if (current > 0) current - 1 else count - 1
