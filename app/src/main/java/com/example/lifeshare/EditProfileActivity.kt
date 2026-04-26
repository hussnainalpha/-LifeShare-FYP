package com.example.lifeshare


import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.drawable.BitmapDrawable
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.example.lifeshare.databinding.ActivityEditProfileBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageReference
import java.io.ByteArrayOutputStream

class EditProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditProfileBinding
    private val db = FirebaseFirestore.getInstance()
    private lateinit var userId: String // To store the current user's ID
    private val storageRef: StorageReference = FirebaseStorage.getInstance().reference
    private var existingName: String = ""
    private var existingPhone: String = ""
    private var existingType: String = ""
    private var existingAbout: String = ""
    private var existingLocation: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Get the currently logged-in user's ID
        val currentUser = FirebaseAuth.getInstance().currentUser
        userId = currentUser?.uid ?: ""

        // Fetch and populate user data for editing
        fetchAndPopulateUserData(userId)

        // Handle update button click
        binding.update.setOnClickListener {
            updateUserDetails(userId)
        }

        binding.backBtn.setOnClickListener {
            navigateToProfileUser()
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

    private fun fetchAndPopulateUserData(userId: String) {
        val userReference = db.collection("userInformation").document(userId)

        userReference.get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    // Retrieve data from the document
                    existingName = document.getString("name") ?: ""
                    existingPhone = document.getString("phone") ?: ""
                    existingType = document.getString("donorOrSeeker") ?: ""
                    existingAbout = document.getString("about") ?: ""
                    existingLocation = document.getString("location") ?: ""

                    // Populate the edit form with the retrieved data
                    binding.nameText.setText(existingName)
                    binding.phoneText.setText(existingPhone)
                    binding.GiveOrTakeText.setSelection(getIndex(binding.GiveOrTakeText, existingType))
                    binding.AboutText.setText(existingAbout)
                    binding.CitySpinnerUser.setSelection(getIndex(binding.CitySpinnerUser, existingLocation))

                    // Load and display the user's profile image
                    loadImage("$userId.jpg")
                } else {
                    Log.d("EditProfile", "No such document")

                    // Document doesn't exist, create it with default values
                    createDefaultUserInformation(userId)
                }
            }
            .addOnFailureListener { e ->
                Log.w("EditProfile", "Error fetching document: $e")
            }
    }

    private fun createDefaultUserInformation(userId: String) {
        // You can define default values for the userInformation document
        val defaultUserMap = mapOf(
            "name" to "",
            "phone" to "",
            "donorOrSeeker" to "",
            "about" to "",
            "location" to "",
            "profileImageUrl" to "",
            "userId " to userId
            // Add other fields as needed
        )

        // Create the userInformation document with default values
        db.collection("userInformation").document(userId)
            .set(defaultUserMap)
            .addOnSuccessListener {
                Log.d("EditProfile", "Default userInformation created successfully")
            }
            .addOnFailureListener { e ->
                Log.e("EditProfile", "Failed to create default userInformation: ${e.message}", e)
            }
    }

    private fun updateUserDetails(userId: String) {
        val userReference = db.collection("userInformation").document(userId)

        // Retrieve updated details from the form fields
        val updatedName = binding.nameText.text.toString()
        val updatedPhone = binding.phoneText.text.toString()
        val updatedType = binding.GiveOrTakeText.selectedItem.toString()
        val updatedAbout = binding.AboutText.text.toString()
        val updatedLocation = binding.CitySpinnerUser.selectedItem.toString()

        // Check if the phone number has a valid format
        val validPhoneFormat = Regex("^03\\d{9}$")
        if (updatedPhone.isNotEmpty() && !updatedPhone.matches(validPhoneFormat)) {
            showToast("Phone Format not valid")
            return
        }

        // Create a map to store updated user details
        val updatedUserMap = mutableMapOf<String, Any>()

        // Compare updated values with existing values and update only if they are different
        if (updatedName != existingName) {
            updatedUserMap["name"] = updatedName
        }

        if (updatedPhone.isNotEmpty() && updatedPhone != existingPhone) {
            updatedUserMap["phone"] = updatedPhone
        }

        if (updatedType != existingType) {
            updatedUserMap["donorOrSeeker"] = updatedType
        }

        if (updatedAbout != existingAbout) {
            updatedUserMap["about"] = updatedAbout
        }

        if (updatedLocation != existingLocation) {
            updatedUserMap["location"] = updatedLocation
        }

        if (updatedUserMap.isNotEmpty()) {
            // If the user has made changes, proceed to update
            // Also, check if the map is not empty before attempting an update
            // Disable the update button during processing
            binding.update.isEnabled = false
            showLoadingIndicator()

            uploadImageToFirebaseStorage(userId, updatedName, updatedPhone, updatedType, updatedAbout, updatedLocation,updatedUserMap)
        } else {
            // No changes made by the user
            Toast.makeText(applicationContext, "No changes made.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showLoadingIndicator() {
        // Implement your logic to show a loading indicator here
        // For example, you can use a ProgressBar or a custom loading dialog
    }

    private fun showToast(message: String) {
        Toast.makeText(applicationContext, message, Toast.LENGTH_SHORT).show()
    }

    private fun navigateToProfileUser() {
        val intent = Intent(this@EditProfileActivity, ProfileUser::class.java)
        startActivity(intent)
        finish()
    }

    private fun uploadImageToFirebaseStorage(
        userId: String,
        name: String,
        phone: String,
        donorOrSeeker: String,
        about: String,
        location: String,
        updatedUserMap: Map<String, Any>
    ) {
        val imageRef = storageRef.child("profile_images").child("$userId.jpg")
        // Get the bitmap from the ImageView
        val drawable = binding.imageProfile.drawable
        val bitmap = if (drawable is BitmapDrawable) {
            drawable.bitmap
        } else {
            // Handle other drawable types if necessary
            // This is a placeholder; you may need additional handling for other drawable types
            BitmapFactory.decodeResource(resources, R.drawable.addphoto)
        }

        // Log bitmap dimensions for debugging
        Log.d("EditProfile", "Bitmap dimensions: ${bitmap.width} x ${bitmap.height}")

        // Compress the bitmap to a ByteArrayOutputStream
        val baos = ByteArrayOutputStream()
        // Use JPEG format and adjust quality level as needed
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, baos)
        val data = baos.toByteArray()

        // Upload the image to Firebase Storage
        val uploadTask = imageRef.putBytes(data)

        // Wait for the upload to complete before getting the download URL
        uploadTask.continueWithTask { task ->
            if (!task.isSuccessful) {
                task.exception?.let {
                    throw it
                }
            }
            imageRef.downloadUrl
        }.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val uri = task.result

                // Create a map of user details including the download URL
                val updatedUserMap = mapOf(
                    "name" to name,
                    "phone" to phone,
                    "donorOrSeeker" to donorOrSeeker,
                    "about" to about,
                    "location" to location,
                    "profileImageUrl" to uri.toString(),
                    "userId" to userId
                    // Add other fields as needed
                )
                // Once the image upload is complete, update user details in Firestore
                db.collection("userInformation").document(userId)
                    .update(updatedUserMap)
                    .addOnSuccessListener {
                        // Data updated successfully
                        Log.d("EditProfile", "User details updated successfully")

                        // Reload the updated image
                        loadImage(userId)

                        Toast.makeText(
                            this,
                            "User details updated successfully",
                            Toast.LENGTH_SHORT
                        ).show()

                        // Enable the update button after processing is complete
                        binding.update.isEnabled = true
                    }
                    .addOnFailureListener { e ->
                        // Handle failure
                        Log.e("EditProfile", "Failed to update user details: ${e.message}", e)

                        // Enable the update button after processing is complete
                        binding.update.isEnabled = true
                    }
            }
        }
    }

    private fun loadImage(userId: String) {
        val imageRef = storageRef.child("profile_images").child("$userId.jpg")

        // Check if the image file exists
        imageRef.metadata.addOnSuccessListener { metadata ->
            if (metadata.sizeBytes > 0) {
                // Load the image using Glide
                Glide.with(this)
                    .load(imageRef)
                    .skipMemoryCache(true)
                    .diskCacheStrategy(DiskCacheStrategy.NONE)
                    .placeholder(com.google.firebase.inappmessaging.display.R.drawable.image_placeholder)
                    .into(binding.imageProfile)
            } else {
                // Handle the case where the image file doesn't exist
                // You can set a placeholder or take other actions
                binding.imageProfile.setImageResource(com.google.firebase.inappmessaging.display.R.drawable.image_placeholder)
            }
        }.addOnFailureListener {
            // Handle the case where an error occurred while checking metadata
            // You can set a placeholder or take other actions
            binding.imageProfile.setImageResource(com.google.firebase.inappmessaging.display.R.drawable.image_placeholder)
        }
    }


    // Helper method to get the index of an item in a Spinner
    private fun getIndex(spinner: Spinner, value: String?): Int {
        for (i in 0 until spinner.count) {
            if (spinner.getItemAtPosition(i).toString() == value) {
                return i
            }
        }
        return 0
    }

    companion object {
        private const val PICK_IMAGE_REQUEST = 1
    }
}

