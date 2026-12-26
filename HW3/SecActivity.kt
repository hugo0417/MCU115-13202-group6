package com.example.activitypages

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class SecActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_sec)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val tvReceived = findViewById<TextView>(R.id.tvReceived)
        val etReply = findViewById<EditText>(R.id.etReply)
        val btnReturn = findViewById<Button>(R.id.btnReturn)

        val receivedText = intent.getStringExtra(MainActivity.EXTRA_INPUT_KEY)
        tvReceived.text = if (!receivedText.isNullOrBlank()) {
            receivedText
        } else {
            "（未收到第一頁文字）"
        }

        btnReturn.setOnClickListener {
            val replyText = etReply.text.toString().trim()
            val resultIntent = Intent().apply {
                putExtra(MainActivity.EXTRA_REPLY_KEY, replyText)
            }
            setResult(RESULT_OK, resultIntent)
            finish()
        }
    }
}