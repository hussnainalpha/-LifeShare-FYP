package com.example.lifeshare

import android.content.DialogInterface
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.navigation.NavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AdminDashBoard : AppCompatActivity() {

    private val mAuth: FirebaseAuth = FirebaseAuth.getInstance()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_dash_board)


        val navButton = findViewById<ImageView>(R.id.nav_logout)
        val btnApprovals = findViewById<Button>(R.id.main_activity)
        val btnAdminDonReq = findViewById<Button>(R.id.AdminDonReq)



        fetchTotalDonations()
        fetchTotalRequests()
        fetchCompletedDonations()


        btnAdminDonReq.setOnClickListener {

            val intent = Intent(this, AdminDonationsAndRequests::class.java)
            startActivity(intent)
        }

        btnApprovals.setOnClickListener {

            val intent = Intent(this, AdminApprovalsActivity::class.java)
            startActivity(intent)
        }

        navButton.setOnClickListener { logout()
        }

    }


    private var completedDonationsCount: Int = 0

    private fun fetchCompletedDonations() {
        val donationsCollection = FirebaseFirestore.getInstance()
            .collection("users")
            .document("FormDataDonationAndRequest")
            .collection("donateorrequest")
            .document("donate")
            .collection("form")

        donationsCollection.addSnapshotListener { querySnapshot, e ->
            if (e != null) {
                Log.w("Dashboard", "Error getting completed donations", e)
                return@addSnapshotListener
            }

            if (querySnapshot != null) {
                // Handle added or modified documents
                for (document in querySnapshot.documents) {
                    if (document["live"] == "Completed") {
                        completedDonationsCount++
                    }
                }

                // Update the count
                updateCompletedDonations(completedDonationsCount)
            }
        }
    }

    private fun updateCompletedDonations(count: Int) {
        // Assuming txt_Complete_donations is the ID of your TextView
        val txtCompleteDonations = findViewById<TextView>(R.id.txt_Complete_donations)
        txtCompleteDonations.text = count.toString()
    }


    private fun fetchTotalRequests() {
        val requestsCollection = FirebaseFirestore.getInstance()
            .collection("users")
            .document("FormDataDonationAndRequest")
            .collection("donateorrequest")
            .document("donate")
            .collection("form")

        // Add a query to filter documents where formType is "Request"
        requestsCollection.whereEqualTo("formType", "Request")
            .get()
            .addOnSuccessListener { querySnapshot ->
                val totalRequests = querySnapshot.size()
                updateTotalRequests(totalRequests)
            }
            .addOnFailureListener { e ->
                Log.w("Dashboard", "Error getting total requests count", e)
            }
    }

    private fun fetchTotalDonations() {
        val donationsCollection = FirebaseFirestore.getInstance()
            .collection("users")
            .document("FormDataDonationAndRequest")
            .collection("donateorrequest")
            .document("donate")
            .collection("form")

        donationsCollection.whereEqualTo("formType", "Donation")
            .get()
            .addOnSuccessListener { querySnapshot ->
                val totalDonations = querySnapshot.size()
                updateTotalDonations(totalDonations)
            }
            .addOnFailureListener { e ->
                Log.w("Dashboard", "Error getting total donations count", e)
            }
    }

    private fun updateTotalDonations(totalDonations: Int) {
        val totalDonationsTextView = findViewById<TextView>(R.id.total_donations)
        totalDonationsTextView.text = getString(R.string.total_donations_text, totalDonations)
    }

    private fun updateTotalRequests(totalRequests: Int) {
        val totalRequestsTextView = findViewById<TextView>(R.id.total_requests)
        totalRequestsTextView.text = getString(R.string.total_requests_text, totalRequests)
    }


        private fun logout() {

            val builder = AlertDialog.Builder(this)

            builder.setTitle("Logout")
            builder.setMessage("Are you sure you want to logout?")

            // Positive button (Yes action)
            builder.setPositiveButton("Yes") { dialogInterface: DialogInterface, _: Int ->
                // Perform logout action here
                val intent = Intent(this, AdminLogin::class.java)
                startActivity(intent)
                finish()
                dialogInterface.dismiss()
            }
            // Negative button (No action)
            builder.setNegativeButton("No") { dialogInterface: DialogInterface, _: Int ->
                // Cancel the dialog if the user chooses not to logout
                dialogInterface.dismiss()
            }

            val dialog: AlertDialog = builder.create()
            dialog.show()
        }
    }




