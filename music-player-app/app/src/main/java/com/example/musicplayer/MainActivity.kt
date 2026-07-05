package com.example.musicplayer

import android.Manifest
import android.content.ContentUris
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textview.MaterialTextView

class MainActivity : AppCompatActivity() {
    private val sampleSongs = listOf(
        Song("夜空中最亮的星", "逃跑计划", "QQ音乐", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3"),
        Song("晴天", "周杰伦", "网易云", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3"),
        Song("Shape of You", "Ed Sheeran", "汽水音乐", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3")
    )

    private val playlists = listOf(
        Playlist("我的喜欢", 32, "QQ音乐"),
        Playlist("夜晚专属", 18, "网易云"),
        Playlist("畅听精选", 25, "汽水音乐")
    )

    private val songs = mutableListOf<Song>()
    private var mediaPlayer: MediaPlayer? = null
    private var currentIndex = 0
    private var isPlaying = false

    private lateinit var titleText: MaterialTextView
    private lateinit var platformText: MaterialTextView
    private lateinit var statusText: MaterialTextView
    private lateinit var playButton: MaterialButton
    private lateinit var prevButton: MaterialButton
    private lateinit var nextButton: MaterialButton
    private lateinit var loginButton: MaterialButton
    private lateinit var localButton: MaterialButton
    private lateinit var detailButton: MaterialButton
    private lateinit var platformButton: MaterialButton
    private lateinit var favoriteButton: MaterialButton
    private lateinit var playlistDetailButton: MaterialButton
    private lateinit var profileInfo: MaterialTextView
    private lateinit var songAdapter: SongAdapter
    private lateinit var searchBox: TextInputEditText
    private var currentPlatform = "QQ音乐"
    private lateinit var historyAdapter: HistoryAdapter
    private val historyManager = HistoryManager()
    private val favoriteSongs = mutableListOf<Song>()

    private val permissionRequestCode = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val themeSwitch = findViewById<SwitchMaterial>(R.id.themeSwitch)
        val songRecyclerView = findViewById<RecyclerView>(R.id.songList)
        val playlistRecyclerView = findViewById<RecyclerView>(R.id.playlistList)
        val historyRecyclerView = findViewById<RecyclerView>(R.id.historyList)
        searchBox = findViewById(R.id.searchBox)

        titleText = findViewById(R.id.titleText)
        platformText = findViewById(R.id.platformText)
        statusText = findViewById(R.id.statusText)
        playButton = findViewById(R.id.playButton)
        prevButton = findViewById(R.id.prevButton)
        nextButton = findViewById(R.id.nextButton)
        loginButton = findViewById(R.id.loginButton)
        localButton = findViewById(R.id.localButton)
        detailButton = findViewById(R.id.detailButton)
        platformButton = findViewById(R.id.platformButton)
        favoriteButton = findViewById(R.id.favoriteButton)
        playlistDetailButton = findViewById(R.id.playlistDetailButton)
        profileInfo = findViewById(R.id.profileInfo)

        songs.addAll(sampleSongs)
        songAdapter = SongAdapter(songs) { position ->
            playSong(position)
        }

        songRecyclerView.layoutManager = LinearLayoutManager(this)
        songRecyclerView.adapter = songAdapter

        playlistRecyclerView.layoutManager = LinearLayoutManager(this)
        playlistRecyclerView.adapter = PlaylistAdapter(playlists)

        historyAdapter = HistoryAdapter(mutableListOf())
        historyRecyclerView.layoutManager = LinearLayoutManager(this)
        historyRecyclerView.adapter = historyAdapter

        themeSwitch.setOnCheckedChangeListener { _, isChecked ->
            val mode = if (isChecked) {
                AppCompatDelegate.MODE_NIGHT_YES
            } else {
                AppCompatDelegate.MODE_NIGHT_NO
            }
            AppCompatDelegate.setDefaultNightMode(mode)
        }

        playButton.setOnClickListener {
            togglePlayback()
        }

        prevButton.setOnClickListener {
            playPrevious()
        }

        nextButton.setOnClickListener {
            playNext()
        }

        loginButton.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }

        localButton.setOnClickListener {
            requestLocalMusicPermission()
        }

        detailButton.setOnClickListener {
            openPlayerDetail()
        }

        platformButton.setOnClickListener {
            startActivityForResult(Intent(this, PlatformsActivity::class.java), 2001)
        }

        favoriteButton.setOnClickListener {
            val currentSong = songs.getOrNull(currentIndex)
            if (currentSong != null) {
                if (favoriteSongs.none { it.url == currentSong.url }) {
                    favoriteSongs.add(currentSong)
                    Toast.makeText(this, "已收藏：${currentSong.title}", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "已经收藏过了", Toast.LENGTH_SHORT).show()
                }
                openFavorites()
            }
        }

        playlistDetailButton.setOnClickListener {
            startActivity(Intent(this, PlaylistDetailActivity::class.java))
        }

        searchBox.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterSongs(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        playSong(currentIndex)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 2001 && resultCode == RESULT_OK) {
            currentPlatform = data?.getStringExtra("platform") ?: currentPlatform
            profileInfo.text = "已切换平台：$currentPlatform\n账号状态：已同步到当前歌单"
            Toast.makeText(this, "当前平台已切换为 $currentPlatform", Toast.LENGTH_SHORT).show()
            filterSongs(searchBox.text?.toString() ?: "")
            if (songs.isNotEmpty()) {
                val matchingSong = songs.firstOrNull { it.source == currentPlatform }
                if (matchingSong != null) {
                    val index = songs.indexOf(matchingSong)
                    if (index >= 0) {
                        playSong(index)
                    }
                }
            }
        }
    }

    private fun openPlayerDetail() {
        val song = songs.getOrNull(currentIndex) ?: return
        val intent = Intent(this, PlayerActivity::class.java).apply {
            putExtra("song", song)
        }
        startActivity(intent)
    }

    private fun openFavorites() {
        val intent = Intent(this, FavoriteActivity::class.java).apply {
            putExtra("favorite_songs", ArrayList(favoriteSongs))
        }
        startActivity(intent)
    }

    private fun requestLocalMusicPermission() {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

        if (ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED) {
            loadLocalMusic()
        } else {
            ActivityCompat.requestPermissions(this, arrayOf(permission), permissionRequestCode)
        }
    }

    private fun loadLocalMusic() {
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST
        )
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
        val sortOrder = "${MediaStore.Audio.Media.TITLE} ASC"

        val localMusic = mutableListOf<Song>()
        contentResolver.query(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            projection,
            selection,
            null,
            sortOrder
        )?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idColumn)
                val title = cursor.getString(titleColumn) ?: "未知歌曲"
                val artist = cursor.getString(artistColumn) ?: "未知艺术家"
                val uri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id).toString()
                localMusic.add(Song(title, artist, "本地音乐", uri))
            }
        }

        if (localMusic.isEmpty()) {
            Toast.makeText(this, "未找到本地音乐文件", Toast.LENGTH_SHORT).show()
            return
        }

        songs.clear()
        songs.addAll(localMusic)
        songAdapter.updateSongs(songs)
        currentIndex = 0
        playSong(currentIndex)
        statusText.text = "已加载本地音乐"
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == permissionRequestCode && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            loadLocalMusic()
        } else {
            Toast.makeText(this, "未获得读取本地音乐权限", Toast.LENGTH_SHORT).show()
        }
    }

    private fun playSong(index: Int) {
        if (index !in songs.indices) {
            return
        }

        currentIndex = index
        val song = songs[currentIndex]
        historyManager.add(song)
        updateHistory()
        titleText.text = song.title
        platformText.text = "当前平台：${song.source}"
        statusText.text = "正在加载..."

        releasePlayer()

        try {
            mediaPlayer = MediaPlayer.create(this, Uri.parse(song.url))
            mediaPlayer?.setOnCompletionListener {
                playNext()
            }
            mediaPlayer?.setOnErrorListener { _, _, _ ->
                statusText.text = "播放失败"
                playButton.text = "播放"
                isPlaying = false
                true
            }
            mediaPlayer?.start()
            isPlaying = true
            playButton.text = "暂停"
            statusText.text = "正在播放：${song.title}"
        } catch (e: Exception) {
            Toast.makeText(this, "播放失败：${e.message}", Toast.LENGTH_SHORT).show()
            statusText.text = "播放失败"
            playButton.text = "播放"
            isPlaying = false
        }
    }

    private fun togglePlayback() {
        if (mediaPlayer == null) {
            playSong(currentIndex)
            return
        }

        if (isPlaying) {
            mediaPlayer?.pause()
            isPlaying = false
            playButton.text = "播放"
            statusText.text = "已暂停"
        } else {
            mediaPlayer?.start()
            isPlaying = true
            playButton.text = "暂停"
            statusText.text = "正在播放：${songs[currentIndex].title}"
        }
    }

    private fun filterSongs(query: String) {
        val baseSongs = sampleSongs.filter { it.source == currentPlatform || it.source == "本地音乐" } + songs.filter { it.source == "本地音乐" }
        val filtered = if (query.isBlank()) {
            baseSongs
        } else {
            baseSongs.filter {
                it.title.contains(query, ignoreCase = true) || it.artist.contains(query, ignoreCase = true)
            }
        }
        songAdapter.updateSongs(filtered.toMutableList())
    }

    private fun updateHistory() {
        val historySongs = historyManager.getHistory().toMutableList()
        historyAdapter = HistoryAdapter(historySongs)
        val historyRecyclerView = findViewById<RecyclerView>(R.id.historyList)
        historyRecyclerView.adapter = historyAdapter
    }

    private fun playNext() {
        val nextIndex = (currentIndex + 1) % songs.size
        playSong(nextIndex)
    }

    private fun playPrevious() {
        val previousIndex = if (currentIndex - 1 < 0) songs.size - 1 else currentIndex - 1
        playSong(previousIndex)
    }

    private fun releasePlayer() {
        mediaPlayer?.release()
        mediaPlayer = null
    }

    override fun onDestroy() {
        releasePlayer()
        super.onDestroy()
    }
}

data class Song(val title: String, val artist: String, val source: String, val url: String) : java.io.Serializable
