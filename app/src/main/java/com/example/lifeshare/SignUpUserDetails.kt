package com.example.lifeshare


import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.drawable.BitmapDrawable
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.lifeshare.databinding.ActivitySignUpUserDetailsBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import java.io.ByteArrayOutputStream

class SignUpUserDetails : AppCompatActivity() {

    private lateinit var binding: ActivitySignUpUserDetailsBinding
    private lateinit var userId: String
    private val db = FirebaseFirestore.getInstance()
    private lateinit var auth: FirebaseAuth
    private val storageRef = FirebaseStorage.getInstance().reference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignUpUserDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Get userID from the intent
        userId = intent.getStringExtra("userId") ?: ""

        // If userId is not passed through the intent, try to get it from Firebase Authentication
        if (userId.isEmpty()) {
            auth = FirebaseAuth.getInstance()
            userId = auth.currentUser?.uid ?: ""
        }
        // Handle form submission
        binding.update.setOnClickListener {
            saveUserDetails()
        }

        // Set an onClickListener for the select image button
        binding.selectImage.setOnClickListener {
            openGallery()
        }
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(intent, PICK_IMAGE_REQUEST)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            val selectedImageUri = data.data
            binding.imageProfile.setImageURI(selectedImageUri)
        }
    }

    private fun saveUserDetails() {
        // Retrieve user details from form fields
        val name = binding.nameText.text.toString()
        val phone = binding.phoneText.text.toString()
        val donorOrSeeker = binding.GiveOrTakeText.selectedItem.toString()
        val about = binding.AboutText.text.toString()
        val location = binding.CitySpinnerUser.selectedItem.toString()

        // Check if the phone number has a valid format
        val validPhoneFormat = Regex("^03\\d{9}$")
        if (!phone.matches(validPhoneFormat)) {
            showToast("Phone Format not valid")
            return
        }

        // Check if the required fields are not empty
        if (name.isNotEmpty() && phone.isNotEmpty() && donorOrSeeker.isNotEmpty() && about.isNotEmpty()) {
            // Upload image to Firebase Storage and get the download URL
            uploadImageToFirebaseStorage(name, phone, donorOrSeeker, about, location,userId)
        } else {
            // Show a toast if any required field is empty
            showToast("Empty Fields Are not Allowed !!")
        }
    }

    private fun uploadImageToFirebaseStorage(
        name: String,
        phone: String,
        donorOrSeeker: String,
        about: String,
        location: String,
        userId: String?
    ) {
        val imageRef = storageRef.child("profile_images").child("$userId.jpg")

        // Get the bitmap from the ImageView
        val bitmap = (binding.imageProfile.drawable as BitmapDrawable).bitmap

        // Compress the bitmap to a ByteArrayOutputStream
        val baos = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, baos)
        val data = baos.toByteArray()

        // Upload the image to Firebase Storage
        val uploadTask = imageRef.putBytes(data)

        // Register observers to listen for when the upload is successful or if it fails
        uploadTask.addOnSuccessListener {
            // Image upload successful, now get the download URL
            imageRef.downloadUrl.addOnSuccessListener { uri ->
                // Create a map of user details including the download URL and userId
                val userMap = mapOf(
                    "name" to name,
                    "phone" to phone,
                    "donorOrSeeker" to donorOrSeeker,
                    "about" to about,
                    "location" to location,
                    "profileImageUrl" to uri.toString(),
                    "userId" to userId,
                    // Add other fields as needed
                )

                // Save user details to Firestore with an auto-generated document ID
                db.collection("userInformation")
                    .add(userMap)
                    .addOnSuccessListener { documentReference ->
                        // Data saved successfully
                        Log.d("SignUpUserDetails", "User details saved successfully")

                        showToast("User details saved successfully")

                        // Example: Move to LoginActivity1 after saving user details
                        startActivity(Intent(this, LoginActivity1::class.java))
                        finish() // Optional: Close the current activity
                    }
                    .addOnFailureListener { e ->
                        // Handle failure
                        Log.e("SignUpUserDetails", "Failed to save user details: ${e.message}", e)
                        showToast("Failed to save user details: ${e.message}")
                    }
            }
        }.addOnFailureListener { e ->
            // Handle unsuccessful upload
            Log.e("SignUpUserDetails", "Image upload failed: ${e.message}", e)
            showToast("Image upload failed: ${e.message}")
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(applicationContext, message, Toast.LENGTH_SHORT).show()
    }

    companion object {
        private const val PICK_IMAGE_REQUEST = 1
    }
}