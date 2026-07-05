package com.example.musicplayer

class PlaylistManager {
    private val playlists = mutableMapOf<String, MutableList<Song>>()

    fun syncPlatformPlaylist(platform: String, songs: List<Song>) {
        playlists[platform] = songs.toMutableList()
    }

    fun getPlaylist(platform: String): List<Song> = playlists[platform] ?: emptyList()

    fun getPlatformNames(): List<String> = playlists.keys.toList()
}
