package com.example.lifeshare

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class RequestDonate : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_request_donate)

        val backtohome = findViewById<ImageView>(R.id.cancel_button)
        val GotoDonate = findViewById<TextView>(R.id.txtdonate)
        val GotoRequest = findViewById<TextView>(R.id.txtRequest)

        val userId = FirebaseAuth.getInstance().currentUser?.uid

        backtohome.setOnClickListener {
            val intent = Intent(this, Dashboard::class.java)
            startActivity(intent)
        }

        GotoDonate.setOnClickListener {
            userId?.let { addDonationForm(it) }
            val intent = Intent(this, FormForDonations::class.java)
            startActivity(intent)
        }

        GotoRequest.setOnClickListener {
            userId?.let { addRequestForm(it) }
            val intent = Intent(this, FormsforRequest::class.java)
            startActivity(intent)
        }
    }

    private fun addDonationForm(userId: String) {
        val db = FirebaseFirestore.getInstance()
        val donationData = hashMapOf(
            "timestamp" to FieldValue.serverTimestamp(),
            // Add other fields for donation form data
        )

        db.collection("users")
            .document(userId)
            .collection("donateorrequest")
            .document("donate")
            .collection("form")
            .document("donate_form") // Use a fixed document ID for the form
            .set(donationData)
            .addOnSuccessListener {
                // Do something with the success, if needed
            }
            .addOnFailureListener { e ->
                // Handle the error case for donation form
            }
    }

    private fun addRequestForm(userId: String) {
        val db = FirebaseFirestore.getInstance()
        val requestData = hashMapOf(
            "timestamp" to FieldValue.serverTimestamp(),
            // Add other fields for request form data
        )

        db.collection("users")
            .document(userId)
            .collection("donateorrequest")
            .document("request")
            .collection("form")
            .document("request_form") // Use a fixed document ID for the form
            .set(requestData)
            .addOnSuccessListener {
                // Do something with the success, if needed
            }
            .addOnFailureListener { e ->
                // Handle the error case for request form
            }
    }
}
