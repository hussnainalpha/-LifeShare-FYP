package com.example.lifeshare

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.lifeshare.dataclass.DonationItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import java.util.UUID


class FormForDonations : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private var donateFormId: String? = null
    private val PICK_IMAGE_REQUEST = 1
    private lateinit var selectedImageUri: Uri

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_form_for_donations)

        val nameEditText: EditText = findViewById(R.id.nameEditText)
        val phoneEditText: EditText = findViewById(R.id.phoneEditText)
        val locationEditText: EditText = findViewById(R.id.locationEditText)
        val citySpinnerDon: Spinner = findViewById(R.id.cityspinnerDon)
        val donationSpinner: Spinner = findViewById(R.id.donationSpinner)
        val aboutEditText: EditText = findViewById(R.id.aboutEditText)
        val imagesToUpload: ImageView = findViewById(R.id.imagesToUpload)
        val selectImageBtn: ImageButton = findViewById(R.id.select_image)
        val submitButton: Button = findViewById(R.id.DonationsSubmitButton)
        val genderSpinner: Spinner = findViewById(R.id.GenderspinnerDon)
      //  val MedicalEquipmentSpinner: Spinner = findViewById(R.id.medical_equipment)





        val btnBack = findViewById<ImageView>(R.id.back_btn)

        btnBack.setOnClickListener {
            val builder = AlertDialog.Builder(this)
            builder.setTitle("Confirmation")
            builder.setMessage("Are you sure you want to quit?")

            builder.setPositiveButton("Yes") { _, _ ->
                // User clicked Yes, handle the action here
                intent = Intent(this, Dashboard::class.java)
                startActivity(intent)
            }

            builder.setNegativeButton("No") { _, _ ->
                // User clicked No, do nothing or handle as needed
            }

            val dialog = builder.create()
            dialog.show()
        }


        val userId = FirebaseAuth.getInstance().currentUser?.uid

        if (userId != null) {
            db.collection("users")
                .document("FormDataDonationAndRequest")
                .collection("donateorrequest")
                .document("donate") // Use "request" instead of "donate"
                .collection("form")
                .addSnapshotListener { snapshot, _ ->
                    if (snapshot != null && !snapshot.isEmpty) {
                        val lastDocument = snapshot.documents.lastOrNull()
                        donateFormId = lastDocument?.id
                    }
                }
        }

        // Set an onClickListener for the select image button
        selectImageBtn.setOnClickListener {
            openGallery()
        }

        submitButton.setOnClickListener {
            val name = nameEditText.text.toString()
            val phone = phoneEditText.text.toString()
            val location = locationEditText.text.toString()
            val city = citySpinnerDon.selectedItem.toString()
            val donationType = donationSpinner.selectedItem.toString()
            val about = aboutEditText.text.toString()
            val gender = genderSpinner.selectedItem.toString()
          //  val medicalEquipment = MedicalEquipmentSpinner.selectedItem.toString()


            val validPhoneFormat = Regex("^03\\d{9}$")

            if (!phone.matches(validPhoneFormat)) {
                Toast.makeText(
                    applicationContext,
                    "Phone Format not valid",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            // Upload image to Firestore and get the download URL
            uploadImageToFirestore(imagesToUpload, name, phone, city, location, donationType, about,gender, userId)
        }
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(intent, PICK_IMAGE_REQUEST)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            selectedImageUri = data.data!!
            findViewById<ImageView>(R.id.imagesToUpload).setImageURI(selectedImageUri)
        }
    }

    private fun uploadImageToFirestore(
        imagesToUpload: ImageView,
        name: String,
        phone: String,
        city: String,
        location: String,
        donationType: String,
        about: String,
        gender: String,
        userId: String?,

    ) {
        val storageRef = FirebaseStorage.getInstance().reference.child("images")
        val imageFileName = UUID.randomUUID().toString()
        val imageRef = storageRef.child("$imageFileName.jpg")

        // Upload the image to Firebase Storage
        val uploadTask = imageRef.putFile(selectedImageUri)

        // Retrieve the download URL after the image is uploaded
        uploadTask.continueWithTask { task ->
            if (!task.isSuccessful) {
                task.exception?.let {
                    throw it
                }
            }
            // Return the download URL
            imageRef.downloadUrl
        }.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val downloadUri = task.result
                val imageUrl = downloadUri.toString()

                // Now `imageUrl` contains the actual URL of the uploaded image

                // Get an auto-generated form ID
                val formId = db.collection("users")
                    .document("FormDataDonationAndRequest")
                    .collection("donateorrequest")
                    .document("donate")
                    .collection("form")
                    .document().id

                // Update the image URL and form ID in your data model
                val liveValue = "Waiting for Approval"
                val formType = "Donation"
                val donationItem = DonationItem(
                    formId = formId, // Add the form ID
                    images = imageUrl,
                    name = name,
                    phone = phone,
                    city = city,
                    location = location,
                    donationType = donationType,
                    about = about,
                    formType = formType,
                    gender = gender,
                    userId = userId ?: "",
                    live = liveValue
                )

                // Continue with storing the donationItem in Firestore
                val newFormDocument = db.collection("users")
                    .document("FormDataDonationAndRequest")
                    .collection("donateorrequest")
                    .document("donate")
                    .collection("form")
                    .document(formId) // Use the auto-generated form ID as the document ID

                newFormDocument.set(donationItem)
                    .addOnSuccessListener {
                        // Navigate to MainActivity after storing data
                        val intent = Intent(this, UserDonationAndRequestActivity::class.java)
                        startActivity(intent)
                        finish()
                    }
                    .addOnFailureListener { e ->
                        // Handle the error case for the donation form
                        Toast.makeText(this, "Failed to store data.", Toast.LENGTH_SHORT).show()
                    }

            } else {
                // Handle the error case for obtaining the download URL
                Toast.makeText(this, "Failed to get image URL.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}