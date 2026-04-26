package com.example.lifeshare

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.example.lifeshare.Adapters.MyPagerAdapter


class SliderActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.view_pager) // Replace with your layout name

        val viewPager = findViewById<ViewPager2>(R.id.viewPager)
        val adapter = MyPagerAdapter(this)
        viewPager.adapter = adapter

        val btnskip= findViewById<Button>(R.id.btn_skip)

        btnskip.setOnClickListener{

            val intent = Intent (this,PreLogin::class.java)
            startActivity(intent)
            finish()
        }
    }
}
