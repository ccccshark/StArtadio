package com.example.musicplayer

import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.method.ScrollingMovementMethod
import androidx.appcompat.app.AppCompatActivity
import android.widget.Button
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextView

class PlayerActivity : AppCompatActivity() {
    private var mediaPlayer: MediaPlayer? = null
    private val handler = Handler(Looper.getMainLooper())
    private var isPlaying = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_player)

        val song = intent.getSerializableExtra("song") as? Song
        val title = song?.title ?: "未知歌曲"
        val artist = song?.artist ?: "未知歌手"
        val url = song?.url ?: ""

        val titleView = findViewById<TextView>(R.id.playerTitle)
        val artistView = findViewById<TextView>(R.id.playerArtist)
        val seekBar = findViewById<SeekBar>(R.id.playerSeekBar)
        val playButton = findViewById<Button>(R.id.playerPlay)
        val coverView = findViewById<ImageView>(R.id.playerCover)
        val lyricsView = findViewById<TextView>(R.id.lyricsPlaceholder)

        titleView.text = title
        artistView.text = artist
        coverView.setImageResource(R.drawable.ic_launcher_foreground)
        lyricsView.movementMethod = ScrollingMovementMethod()
        lyricsView.text = "[歌词占位]\n${title} - ${artist}\n这里将来接入真实歌词\n\n歌词将以滚动效果展示"

        playButton.setOnClickListener {
            if (mediaPlayer == null) {
                startPlayback(url)
            } else if (isPlaying) {
                mediaPlayer?.pause()
                isPlaying = false
                playButton.text = "播放"
            } else {
                mediaPlayer?.start()
                isPlaying = true
                playButton.text = "暂停"
            }
        }

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {}
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                mediaPlayer?.seekTo(seekBar?.progress ?: 0)
            }
        })

        if (url.isNotBlank()) {
            startPlayback(url)
        }
    }

    private fun startPlayback(url: String) {
        releasePlayer()
        try {
            mediaPlayer = MediaPlayer.create(this, Uri.parse(url))
            mediaPlayer?.setOnCompletionListener {
                isPlaying = false
                findViewById<Button>(R.id.playerPlay).text = "播放"
            }
            mediaPlayer?.start()
            isPlaying = true
            findViewById<Button>(R.id.playerPlay).text = "暂停"
            updateProgress()
        } catch (_: Exception) {
            findViewById<TextView>(R.id.playerTitle).text = "播放失败"
        }
    }

    private fun updateProgress() {
        val seekBar = findViewById<SeekBar>(R.id.playerSeekBar)
        val duration = mediaPlayer?.duration ?: 0
        if (duration > 0) {
            val current = mediaPlayer?.currentPosition ?: 0
            seekBar.max = duration
            seekBar.progress = current
        }
        if (isPlaying) {
            handler.postDelayed({ updateProgress() }, 1000)
        }
    }

    private fun releasePlayer() {
        mediaPlayer?.release()
        mediaPlayer = null
    }

    override fun onDestroy() {
        releasePlayer()
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}
