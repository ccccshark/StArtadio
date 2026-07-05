package com.example.musicplayer

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.Button
import android.widget.TextView
import android.widget.Toast

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val statusText = findViewById<TextView>(R.id.loginStatus)
        val qqButton = findViewById<Button>(R.id.loginQq)
        val neteaseButton = findViewById<Button>(R.id.loginNetease)
        val sodaButton = findViewById<Button>(R.id.loginSoda)

        qqButton.setOnClickListener {
            openAuthPage("https://y.qq.com")
            statusText.text = "QQ 音乐授权页已打开\n当前账号状态：待授权"
        }

        neteaseButton.setOnClickListener {
            openAuthPage("https://music.163.com")
            statusText.text = "网易云音乐授权页已打开\n当前账号状态：待授权"
        }

        sodaButton.setOnClickListener {
            openAuthPage("https://www.qingting.fm")
            statusText.text = "汽水音乐授权页已打开\n当前账号状态：待授权"
        }

        findViewById<Button>(R.id.loginConfirm).setOnClickListener {
            statusText.text = "授权流程已启动，请在浏览器中完成登录后返回"
            Toast.makeText(this, "授权流程已启动，请在浏览器中完成登录", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openAuthPage(url: String) {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}
