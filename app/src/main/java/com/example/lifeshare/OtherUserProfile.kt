package com.example.lifeshare

import android.content.Intent
import android.graphics.drawable.Drawable
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ProgressBar
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.example.lifeshare.databinding.ActivityOtherUserProfileBinding
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage


class OtherUserProfile : AppCompatActivity() {

    private lateinit var binding: ActivityOtherUserProfileBinding
    private val db = FirebaseFirestore.getInstance()
    private lateinit var progressBar: ProgressBar
    private val storageRef = FirebaseStorage.getInstance().reference
    private lateinit var userId: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOtherUserProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        progressBar = binding.progressBar

        userId = intent.getStringExtra("userId") ?: run {
            Log.e("OtherUserProfile", "No userId provided.")
            finish()
            return
        }

        retrieveUserProfile(userId)

        binding.backBtn.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
        }



        binding.btnHome.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
        }

        binding.btnNotification.setOnClickListener {
            val intent = Intent(this, NotificationsActivity::class.java)
            startActivity(intent)
        }

        binding.btnMessage.setOnClickListener {
            val intent = Intent(this, ChatActivity::class.java)
            startActivity(intent)
        }

        binding.btnMyDonations.setOnClickListener {
            val intent = Intent(this, UserDonationAndRequestActivity::class.java)
            startActivity(intent)
        }

    }

    private fun retrieveUserProfile(userId: String) {
        progressBar.visibility = View.VISIBLE
        val userReference = db.collection("userInformation").document(userId)

        userReference.get()
            .addOnSuccessListener { document ->
                progressBar.visibility = View.GONE

                if (document.exists()) {
                    val name = document.getString("name")
                    val phone = document.getString("phone")
                    val donorOrSeeker = document.getString("donorOrSeeker")
                    val about = document.getString("about")
                    val location = document.getString("location")
                    val profileImageUrl = document.getString("profileImageUrl")

                    binding.userName.text = name
                    binding.Userphone.text = phone
                    binding.Type.text = donorOrSeeker
                    binding.Userabout.text = about
                    binding.Useraddress.text = location

                    loadOtherUserProfileImage(profileImageUrl)
                } else {
                    Log.d("OtherUserProfile", "No such document")
                }
            }
            .addOnFailureListener { e ->
                progressBar.visibility = View.GONE
                Log.w("OtherUserProfile", "Error fetching document: $e")
            }
    }

    private fun loadOtherUserProfileImage(profileImageUrl: String?) {
        if (!profileImageUrl.isNullOrBlank()) {
            // Constructing the correct image reference in Firebase Storage
            val imageRef = storageRef.child("$profileImageUrl/$userId.jpg")

            // Log statements for debugging
            Log.d("ProfileUser", "Profile Image URL: $profileImageUrl")
            Log.d("ProfileUser", "Image Reference: $imageRef")

            // Load the image using Glide with error handling
            if (!profileImageUrl.isNullOrBlank()) {
                // Load the image using Glide
                Glide.with(this)
                    .load(profileImageUrl)
                    .placeholder(R.drawable.addphoto)
                    .listener(object : RequestListener<Drawable> {
                        override fun onLoadFailed(
                            e: GlideException?,
                            model: Any?,
                            target: Target<Drawable>?,
                            isFirstResource: Boolean
                        ): Boolean {
                            Log.e("ProfileUser", "Error loading profile image: $e")
                            return false
                        }

                        override fun onResourceReady(
                            resource: Drawable?,
                            model: Any?,
                            target: Target<Drawable>?,
                            dataSource: com.bumptech.glide.load.DataSource?,
                            isFirstResource: Boolean
                        ): Boolean {
                            // Image loaded successfully
                            Log.d("ProfileUser", "Profile image loaded successfully")
                            return false
                        }
                    })
                    .into(binding.imageView3)
            }
        }
    }
}
