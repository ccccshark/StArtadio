package com.example.musicplayer

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.Button

class PlatformsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_platforms)

        findViewById<Button>(R.id.platformQq).setOnClickListener {
            finishWithPlatform("QQ音乐")
        }
        findViewById<Button>(R.id.platformNetease).setOnClickListener {
            finishWithPlatform("网易云")
        }
        findViewById<Button>(R.id.platformSoda).setOnClickListener {
            finishWithPlatform("汽水音乐")
        }
    }

    private fun finishWithPlatform(platform: String) {
        setResult(Activity.RESULT_OK, Intent().putExtra("platform", platform))
        finish()
    }
}
