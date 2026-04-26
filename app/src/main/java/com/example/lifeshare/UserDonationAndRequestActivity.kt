package com.example.lifeshare

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.lifeshare.Adapters.UserDonationRequestAdapter
import com.example.lifeshare.dataclass.UserDonationRequestItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore




class UserDonationAndRequestActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private lateinit var recyclerView: RecyclerView
    private lateinit var auth: FirebaseAuth
    private lateinit var userId: String // To store the current user's ID
    private lateinit var adapter: UserDonationRequestAdapter
    private var originalDonationList: MutableList<UserDonationRequestItem> = mutableListOf()
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_donations_requests)

        val btnHome = findViewById<ImageView>(R.id.btn_home)
        val btnNotification = findViewById<ImageView>(R.id.btn_notification)
        val btnMessage = findViewById<ImageView>(R.id.btn_message)
        val btnMyDonations = findViewById<ImageView>(R.id.btn_My_donations)
        val btnBack = findViewById<ImageView>(R.id.back_btn)
        val btnprofile = findViewById<ImageView>(R.id.btn_My_profile)

        progressBar = findViewById(R.id.progressBar)

        // Check if the user is signed in
        auth = FirebaseAuth.getInstance()
        // Get the currently logged-in user's ID

        userId = auth.currentUser?.uid ?: ""


        val currentUser = auth.currentUser
        if (currentUser != null) {
            // User is signed in, proceed with retrieveCurrentUserDonations
            Log.d("UserDonationAndRequest", "Before retrieveCurrentUserDonations")
            retrieveCurrentUserDonations()
            Log.d("UserDonationAndRequest", "After retrieveCurrentUserDonations")

        } else {
            // User is not signed in, handle accordingly (e.g., show login screen)
            // You might want to redirect the user to the login screen or handle the situation appropriately.
            val intent = Intent(this, LoginActivity1::class.java)
            startActivity(intent)
            finish() // Optional: finish the current activity if the user is not signed in
        }




        btnprofile.setOnClickListener {
            val intent = Intent(this, ProfileUser::class.java)
            startActivity(intent)
        }
        btnHome.setOnClickListener {
            val intent = Intent(this, Dashboard::class.java)
            startActivity(intent)
        }

        btnNotification.setOnClickListener {
            val intent = Intent(this, NotificationsActivity::class.java)
            startActivity(intent)
        }

        btnMessage.setOnClickListener {
            val intent = Intent(this, ChatActivity::class.java)
            startActivity(intent)
        }

        btnMyDonations.setOnClickListener {
            val intent = Intent(this, UserDonationAndRequestActivity::class.java)
            startActivity(intent)
        }
        btnBack.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
        }

        recyclerView = findViewById(R.id.userDonationsRequestsRecyclerView)
        adapter = UserDonationRequestAdapter(
            onItemClick = { /* No action on item click for now */ },
            onDeleteClick = { deleteDonationItem(it) },
            onMarkAsCompletedClick = { markAsCompleted(it) } // Handle mark as completed click
        )
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // Progress Bar
        progressBar = findViewById(R.id.progressBar)

    }

    private fun markAsCompleted(item: UserDonationRequestItem) {
        // Update the "Live" field to "Completed" in Firestore for the selected item
        db.collection("users")
            .document("FormDataDonationAndRequest")
            .collection("donateorrequest")
            .document("donate")
            .collection("form")
            .document(item.formId)
            .update("live", "Completed")
            .addOnSuccessListener {
                // Handle success, if needed
                Toast.makeText(this, "Marked as Completed", Toast.LENGTH_SHORT).show()
                // You may want to refresh the data or update the UI as needed
            }
            .addOnFailureListener { e ->
                // Handle the error case for updating the "Live" field
                Log.e("UserDonationAndRequest", "Error updating live field: ${e.message}")
                Toast.makeText(this, "Failed to mark as Completed", Toast.LENGTH_SHORT).show()
            }
    }

    private fun deleteDonationItem(item: UserDonationRequestItem) {
        // Show a confirmation dialog or directly delete the item
        AlertDialog.Builder(this)
            .setTitle("Confirm Delete")
            .setMessage("Are you sure you want to delete this donation?")
            .setPositiveButton("Yes") { dialog, which ->
                // Proceed with the delete operation
                deleteDonationFromFirestore(item)
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun deleteDonationFromFirestore(item: UserDonationRequestItem) {
        // Perform the delete operation in Firestore
        db.collection("users")
            .document("FormDataDonationAndRequest")
            .collection("donateorrequest")
            .document("donate")
            .collection("form")
            .document(item.formId)
            .delete()
            .addOnSuccessListener {
                // Handle success, if needed
                Toast.makeText(this, "Donation deleted successfully", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                // Handle the error case for the delete operation
                Log.e("UserDonationAndRequest", "Error deleting donation: ${e.message}")
                Toast.makeText(this, "Failed to delete donation", Toast.LENGTH_SHORT).show()
            }
    }
    private fun retrieveCurrentUserDonations() {
        progressBar.visibility = View.VISIBLE

        db.collection("users")
            .document("FormDataDonationAndRequest")
            .collection("donateorrequest")
            .document("donate")
            .collection("form")
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("User Donations AndRequests", "Error fetching donation data: ${error.message}")
                    return@addSnapshotListener
                }
                progressBar.visibility = View.GONE

                if (snapshot != null && !snapshot.isEmpty) {
                    val donationList = mutableListOf<UserDonationRequestItem>()

                    for (document in snapshot.documents) {
                        val donationItem = document.toObject(UserDonationRequestItem::class.java)
                        if (donationItem != null) {
                            donationList.add(donationItem)
                        }
                    }

                    originalDonationList = donationList
                    adapter.submitList(donationList)

                    // Iterate through the donationList and fetch the "Live" field for each item
                    for (item in donationList) {
                        fetchLiveFieldAndUpdateUI(item)
                    }
                } else {
                    Log.d("DonationsFragment", "No donation data found.")
                }
            }
    }

    private fun fetchLiveFieldAndUpdateUI(item: UserDonationRequestItem) {
        // Fetch the "Live" field for the current item from Firestore
        db.collection("users")
            .document("FormDataDonationAndRequest")
            .collection("donateorrequest")
            .document("donate")
            .collection("form")
            .document(item.formId)
            .get()
            .addOnSuccessListener { documentSnapshot ->
                val liveFieldValue = documentSnapshot.getString("live")
                // Update the UI with the fetched "Live" field value for the current item
                updateLiveFieldInUI(item, liveFieldValue)
            }
            .addOnFailureListener { e ->
                Log.e("UserDonationAndRequest", "Error fetching live field: ${e.message}")
            }
    }

    private fun updateLiveFieldInUI(item: UserDonationRequestItem, liveFieldValue: String?) {
        // Find the position of the item in the originalDonationList using indexOfFirst
        val position = originalDonationList.indexOfFirst { it.formId == item.formId }

        // Update the "Live" field in the item
        originalDonationList.getOrNull(position)?.live = liveFieldValue.toString()

        // Update the UI, assuming txtLive is a TextView in your layout
        val txtLiveTextView = findViewById<TextView>(R.id.txtLive)
        txtLiveTextView.text = liveFieldValue
    }

}
