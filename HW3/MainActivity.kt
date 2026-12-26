package com.example.activitypages

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private lateinit var tvResult: TextView
    private lateinit var etInput: EditText
    private lateinit var btnSwitch: Button

    private val startForResult = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val replyText = result.data?.getStringExtra(EXTRA_REPLY_KEY)?.trim()
            if (!replyText.isNullOrEmpty()) {
                tvResult.text = replyText
                Toast.makeText(this, "已收到第二頁的回傳文字", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "第二頁未輸入回傳文字", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        etInput = findViewById(R.id.etInput)
        tvResult = findViewById(R.id.tvResult)
        btnSwitch = findViewById(R.id.btnSwitch)

        savedInstanceState?.getString(STATE_RESULT_TEXT)?.let {
            tvResult.text = it
        }

        btnSwitch.setOnClickListener {
            val textToSend = etInput.text.toString().trim()
            if (textToSend.isEmpty()) {
                etInput.error = "請先輸入要傳送的文字"
                return@setOnClickListener
            }

            val intent = Intent(this, SecActivity::class.java).apply {
                putExtra(EXTRA_INPUT_KEY, textToSend)
            }
            startForResult.launch(intent)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(STATE_RESULT_TEXT, tvResult.text.toString())
    }

    companion object {
        const val EXTRA_INPUT_KEY = "input_key"
        const val EXTRA_REPLY_KEY = "reply_key"
        private const val STATE_RESULT_TEXT = "state_result_text"
    }
}