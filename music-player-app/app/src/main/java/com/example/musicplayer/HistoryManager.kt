package com.example.musicplayer

class HistoryManager {
    private val history = mutableListOf<Song>()

    fun add(song: Song) {
        history.removeAll { it.url == song.url }
        history.add(0, song)
        if (history.size > 8) {
            history.removeAt(history.size - 1)
        }
    }

    fun getHistory(): List<Song> = history.toList()
}
