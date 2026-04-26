package com.example.lifeshare

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class DonationItems : AppCompatActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.donations_items)


        val aboutTextView: TextView = findViewById(R.id.aboutTextView)
        val expandButton: Button = findViewById(R.id.expandButton)

        expandButton.setOnClickListener {
            if (aboutTextView.visibility == View.GONE) {
                aboutTextView.visibility = View.VISIBLE
                expandButton.text = "Collapse"
            } else {
                aboutTextView.visibility = View.GONE
                expandButton.text = "Expand"
            }
        }
    }
}