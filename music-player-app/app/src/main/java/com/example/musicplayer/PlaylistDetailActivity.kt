package com.example.musicplayer

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class PlaylistDetailActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_playlist_detail)

        val recyclerView = findViewById<RecyclerView>(R.id.playlistDetailList)
        recyclerView.layoutManager = LinearLayoutManager(this)

        val songs = listOf(
            Song("夜空中最亮的星", "逃跑计划", "QQ音乐", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3"),
            Song("晴天", "周杰伦", "网易云", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3"),
            Song("Shape of You", "Ed Sheeran", "汽水音乐", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3")
        )

        recyclerView.adapter = SongAdapter(songs.toMutableList()) { position -> }
    }
}
