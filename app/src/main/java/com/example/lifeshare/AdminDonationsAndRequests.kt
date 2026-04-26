package com.example.lifeshare


import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.lifeshare.Adapters.AdminDonReqAdapter
import com.example.lifeshare.dataclass.AdminDonReqDataClass
import com.google.firebase.firestore.FirebaseFirestore

class AdminDonationsAndRequests : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: AdminDonReqAdapter
    private var originalDonationList: MutableList<AdminDonReqDataClass> = mutableListOf()
    private lateinit var progressBar: ProgressBar

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_donations_and_requests)

        val btnBack = findViewById<ImageView>(R.id.back_btn)
        progressBar = findViewById(R.id.progressBar)

        btnBack.setOnClickListener {
            val intent = Intent(this, AdminDashBoard::class.java)
            startActivity(intent)
        }

        recyclerView = findViewById(R.id.AdmindonationsRecyclerView)

        adapter = AdminDonReqAdapter(
            onItemClick = { /* No action on item click for now */ },
            onDeleteClick = { deleteDonationItem(it) },
       //     onMarkAsCompletedClick = { markAsCompleted(it) } ,
          //  onRejectedButtonCLick = {markAsRejected(it)}// Handle mark as completed click
        )
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        retrieveCurrentUserDonations()
    }

  /*  private fun markAsRejected(item: AdminDonReqDataClass) {
        db.collection("users")
            .document("FormDataDonationAndRequest")
            .collection("donateorrequest")
            .document("donate")
            .collection("form")
            .document(item.formId)
            .update("live", "Rejected")
            .addOnSuccessListener {
                // Handle success, if needed
                Toast.makeText(this, "Marked as Rejected", Toast.LENGTH_SHORT).show()
                // You may want to refresh the data or update the UI as needed
            }
            .addOnFailureListener { e ->
                // Handle the error case for updating the "Live" field
                Log.e("AdminApproval", "Error updating live field: ${e.message}")
                Toast.makeText(this, "Failed to mark as Completed", Toast.LENGTH_SHORT).show()
            }
    }*/

    /*private fun markAsCompleted(item: AdminDonReqDataClass) {
        // Update the "Live" field to "Completed" in Firestore for the selected item
        db.collection("users")
            .document("FormDataDonationAndRequest")
            .collection("donateorrequest")
            .document("donate")
            .collection("form")
            .document(item.formId)
            .update("live", "Live")
            .addOnSuccessListener {
                // Handle success, if needed
                Toast.makeText(this, "Marked as Approved", Toast.LENGTH_SHORT).show()
                // You may want to refresh the data or update the UI as needed
            }
            .addOnFailureListener { e ->
                // Handle the error case for updating the "Live" field
                Log.e("AdminApproval", "Error updating live field: ${e.message}")
                Toast.makeText(this, "Failed to mark as Completed", Toast.LENGTH_SHORT).show()
            }
    }*/

    private fun deleteDonationItem(item: AdminDonReqDataClass) {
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

    private fun deleteDonationFromFirestore(item: AdminDonReqDataClass) {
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
                Log.e("Admin Donations and Requests", "Error deleting donation: ${e.message}")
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
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("Admin Approval", "Error fetching donation data: ${error.message}")
                    return@addSnapshotListener
                }
                progressBar.visibility = View.GONE

                if (snapshot != null && !snapshot.isEmpty) {
                    val donationList = mutableListOf<AdminDonReqDataClass>()

                    for (document in snapshot.documents) {
                        val donationItem = document.toObject(AdminDonReqDataClass::class.java)
                        if (donationItem != null) {
                            donationList.add(donationItem)
                        }
                    }

                    originalDonationList = donationList

                    // Filter the donationList based on the "live" field
                    val filteredDonationList = donationList.filter { it.live in listOf("Completed", "Live") }

                    adapter.submitList(filteredDonationList)

                    // Iterate through the filteredDonationList and fetch the "Live" field for each item
                    for (item in filteredDonationList) {
                        fetchLiveFieldAndUpdateUI(item)
                    }
                } else {
                    Log.d("DonationsFragment", "No donation data found.")
                }
            }
    }


    private fun fetchLiveFieldAndUpdateUI(item: AdminDonReqDataClass) {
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

    private fun updateLiveFieldInUI(item: AdminDonReqDataClass, liveFieldValue: String?) {
        // Find the position of the item in the originalDonationList
        val position = originalDonationList.indexOf(item)
        // Update the "Live" field in the item
        originalDonationList[position].live = liveFieldValue.toString()

        // Notify the adapter that the data has changed for the specific item
        adapter.notifyItemChanged(position)
    }
}
