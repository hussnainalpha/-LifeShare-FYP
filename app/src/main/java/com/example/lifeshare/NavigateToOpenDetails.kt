package com.example.lifeshare

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContentProviderCompat.requireContext
import com.bumptech.glide.Glide
import com.google.firebase.firestore.FirebaseFirestore

class NavigateToOpenDetails : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_navigate_to_open_details)




val btnback= findViewById<ImageView>(R.id.back_btn)

        // Retrieve data passed from the previous activity
        val imageUrl = intent.getStringExtra("images")
        val name = intent.getStringExtra("name")
        val phone = intent.getStringExtra("phone")
        val location = intent.getStringExtra("location")
        val city = intent.getStringExtra("city")
        val donationType = intent.getStringExtra("donationType")
        val about = intent.getStringExtra("about")
        val gender = intent.getStringExtra("gender")
        val live = intent.getStringExtra("live")
        val userId = intent.getStringExtra("userId")

        // Display the details in TextViews or any other UI components
        val nameTextView: TextView = findViewById(R.id.nameTextView)
        val phoneTextView: TextView = findViewById(R.id.phoneTextView)
        val locationTextView: TextView = findViewById(R.id.locationTextView)
        val cityTextView: TextView = findViewById(R.id.cityTextView2)
        val donationTypeTextView: TextView = findViewById(R.id.donationTextView)
        val aboutTextView: TextView = findViewById(R.id.aboutTextView)
        val genderTextView: TextView = findViewById(R.id.genderTextView)
        val liveTextView: TextView = findViewById(R.id.txtLive)
        val imageView: ImageView = findViewById(R.id.profileImageView)


        nameTextView.text = "$name"
        phoneTextView.text = "$phone"
        locationTextView.text = "$location"
        cityTextView.text = "$city"
        donationTypeTextView.text = "$donationType"
        aboutTextView.text = "$about"
        genderTextView.text = "$gender"
        liveTextView.text = "$live"



        if (!imageUrl.isNullOrEmpty()) {
            Glide.with(this)
                .load(imageUrl)
                .placeholder(com.google.firebase.inappmessaging.display.R.drawable.image_placeholder) // Placeholder image while loading
                .error(R.drawable.addphoto) // Error image if the load fails
                .into(imageView)
        }



        btnback.setOnClickListener {
          val  intent = Intent(this,MainActivity::class.java)
            startActivity(intent)

        }

        val seeProfileButton: Button = findViewById(R.id.SeeProfile)
        seeProfileButton.setOnClickListener {

            val intent = Intent(this, OtherUserProfile::class.java)
            intent.putExtra("userId", userId)
            startActivity(intent)

        }

        // Chat with Donor Button
        val chatWithDonorButton: Button = findViewById(R.id.chatWithDonor)
        chatWithDonorButton.setOnClickListener {

            val intent = Intent(this, Message_Activity::class.java)
            intent.putExtra("visit_user_id", userId)
            intent.putExtra("visit_user_name", name)
            // Add any other necessary data
            startActivity(intent)
        }
    }
}