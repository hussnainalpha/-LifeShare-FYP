
package com.example.lifeshare

import android.content.Intent
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ProgressBar
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.example.lifeshare.databinding.ActivityProfileUserBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import java.util.jar.Attributes.Name


class ProfileUser : AppCompatActivity() {

    private lateinit var binding: ActivityProfileUserBinding
    private val db = FirebaseFirestore.getInstance()
    private lateinit var userId: String // To store the current user's ID
    private val storageRef = FirebaseStorage.getInstance().reference
    private var profileImageUrl: String? = null
    private lateinit var auth: FirebaseAuth
    private lateinit var progressBar: ProgressBar


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileUserBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        // Get the currently logged-in user's ID
        val currentUser = FirebaseAuth.getInstance().currentUser
        userId = currentUser?.uid ?: ""
        userId = auth.currentUser?.uid ?: ""

        progressBar = binding.progressBar // Initialize the progressBar

        // Fetch user details for the logged-in user
        fetchUserDetails(userId)

        // Set up click listeners
        binding.backBtn.setOnClickListener {
            navitgateToMainActivity()
        }

        binding.editProfile.setOnClickListener {
            val intent = Intent(this, EditProfileActivity::class.java)
            startActivity(intent)
        }

        binding.btnHome.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }

        binding.btnNotification.setOnClickListener {
            val intent = Intent(this, NotificationsActivity::class.java)
            startActivity(intent)
            finish()
        }

        binding.btnMessage.setOnClickListener {
            val intent = Intent(this, ChatActivity::class.java)
            startActivity(intent)
            finish()
        }

        binding.btnMyDonations.setOnClickListener {
            val intent = Intent(this, UserDonationAndRequestActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun navitgateToMainActivity() {

    val intent = Intent(this@ProfileUser, Dashboard::class.java)
        intent.putExtra("profileImageUrl", profileImageUrl)
        startActivity(intent)
    }

    private fun fetchUserDetails(userId: String) {
        progressBar.visibility = View.VISIBLE
        val userReference = db.collection("userInformation").document(userId)

        userReference.get()
            .addOnSuccessListener { document ->
                progressBar.visibility = View.GONE // Hide the progress bar

                if (document.exists()) {
                    // Retrieve data from the document
                    val name = document.getString("name")
                    val phone = document.getString("phone")
                    val donorOrSeeker = document.getString("donorOrSeeker")
                    val about = document.getString("about")
                    val location = document.getString("location")
                    val profileImageUrl = document.getString("profileImageUrl")


                    // Update UI with the retrieved data
                    binding.userName.text = name
                    binding.Userphone.text = phone
                    binding.Type.text = donorOrSeeker
                    binding.Userabout.text = about
                    binding.Useraddress.text = location

                    // Load and display the user's profile image using Glide
                    loadProfileImage(profileImageUrl)

                    this.profileImageUrl = profileImageUrl

                } else {
                    Log.d("ProfileUser", "No such document")
                }
            }
            .addOnFailureListener { e ->
                progressBar.visibility = View.GONE // Hide the progress bar in case of failure
                Log.w("ProfileUser", "Error fetching document: $e")
            }
    }

    private fun loadProfileImage(profileImageUrl: String?) {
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


