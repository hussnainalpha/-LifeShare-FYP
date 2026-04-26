package com.example.lifeshare


import android.content.Intent
import android.os.Bundle
import android.os.Handler
import androidx.appcompat.app.AppCompatActivity

class SplashScreenActivity : AppCompatActivity() {

    private val SPLASH_DURATION : Long = 2000 // 2 seconds

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash_screen)



        // Create a Handler to delay the navigation to the main activity
        Handler().postDelayed({
            // Start the main activity after the splash duration
            val intent = Intent (this,SliderActivity::class.java)
            startActivity(intent)
            finish()// Close the splash screen activity so the user can't go back to it
        },SPLASH_DURATION)
    }
}

