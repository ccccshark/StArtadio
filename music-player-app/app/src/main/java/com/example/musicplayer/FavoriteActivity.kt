package com.example.musicplayer

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class FavoriteActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_favorites)

        val recyclerView = findViewById<RecyclerView>(R.id.favoriteList)
        recyclerView.layoutManager = LinearLayoutManager(this)

        val favorites = intent.getSerializableExtra("favorite_songs") as? ArrayList<Song>
        val songs = (favorites?.toMutableList() ?: mutableListOf()).sortedByDescending { it.title.length }.toMutableList()
        recyclerView.adapter = HistoryAdapter(songs) { song ->
            songs.remove(song)
            recyclerView.adapter?.notifyDataSetChanged()
        }
    }
}
