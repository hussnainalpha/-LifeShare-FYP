package com.example.lifeshare

import android.content.Intent
import android.media.Image
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageView

class LearnActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_learn)


        val btnback = findViewById<ImageView>(R.id.back_btn)


        btnback.setOnClickListener{

            intent = Intent(this, Dashboard::class.java)
            startActivity(intent)
        }
    }
}