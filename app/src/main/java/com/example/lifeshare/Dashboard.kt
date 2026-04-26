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
import com.bumptech.glide.Glide
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.navigation.NavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class Dashboard : AppCompatActivity() {


    private lateinit var navigationView: NavigationView
    private val mAuth: FirebaseAuth = FirebaseAuth.getInstance()
    private lateinit var profileImageView: ImageView
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        fetchTotalDonations()
        fetchTotalRequests()
        fetchCompletedDonations()


        navigationView = findViewById(R.id.navigation_view)
        profileImageView = findViewById(R.id.profilePic)


        val mainactivity = findViewById<Button>(R.id.main_activity)
        val mydonation = findViewById<Button>(R.id.btn_My_donation_dash)
        val navButton = findViewById<ImageView>(R.id.expanded_menu)
        val drawerLayout = findViewById<DrawerLayout>(R.id.drawer_layout)
        val btnNotification = findViewById<ImageView>(R.id.btn_notification)
        val btnMessage = findViewById<ImageView>(R.id.btn_message)
        val btnprofile = findViewById<ImageView>(R.id.btn_profile)
        val btndashboard = findViewById<ImageView>(R.id.btn_dashboard)
        val btnFaq= findViewById<Button>(R.id.Faq_dash)
        val btnLearn= findViewById<Button>(R.id.educational)

        val donateorreq= findViewById<FloatingActionButton>(R.id.DonateOrRequest)



        val profileImageUrl = intent.getStringExtra("profileImageUrl")
        loadProfileImage(profileImageUrl)



        btnLearn.setOnClickListener {
            val intent = Intent(this, LearnActivity::class.java)
            startActivity(intent)
        }


        donateorreq.setOnClickListener {
            val intent = Intent(this, RequestDonate::class.java)
            startActivity(intent)
        }

        btnFaq.setOnClickListener {
            val intent = Intent(this, FAQActivity::class.java)
            startActivity(intent)

        }

        btndashboard.setOnClickListener{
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

        btnprofile.setOnClickListener {
            val intent = Intent(this, ProfileUser::class.java)
            startActivity(intent)
        }






        navButton.setOnClickListener {
            if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                drawerLayout.closeDrawer(GravityCompat.START)
           } else {
                drawerLayout.openDrawer(GravityCompat.START)
            }

            if (drawerLayout.visibility == View.VISIBLE) {
                drawerLayout.visibility = View.GONE
            } else {
                drawerLayout.visibility = View.VISIBLE
            }
        }

        navigationView.setNavigationItemSelectedListener { menuItem ->
            // Handle navigation view item clicks here
            when (menuItem.itemId) {
                R.id.nav_home -> {
                    // Load HomeFragment
                    navigateToMainActivity()
                }

                R.id.nav_profile -> {
                    // Load ShareFragment
                    navigateToProfile()
                }

                R.id.nav_share -> {
                    // Load ShareFragment
                    navigateToFAQ()
                }

                R.id.nav_about -> {
                    // Load AboutFragment
                    navigateToAboutUs()
                }

                R.id.nav_term -> {
                    // Load RulesFragment
                    navigateToRules()
                }

                R.id.nav_logout -> {
                    // Load LogoutFragment
                    logout()

                }
            }

            // Close the drawer after handling the item click
            drawerLayout.closeDrawers()

            true
        }

        mainactivity.setOnClickListener {

            intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
        }

        mydonation.setOnClickListener {

            intent = Intent(this, UserDonationAndRequestActivity::class.java)
            startActivity(intent)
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
        val userId = FirebaseAuth.getInstance().currentUser?.uid

        if (userId != null) {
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
    }

    private fun fetchTotalDonations() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid

        if (userId != null) {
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
    }

    private fun updateTotalDonations(totalDonations: Int) {
        val totalDonationsTextView = findViewById<TextView>(R.id.total_donations)
        totalDonationsTextView.text = getString(R.string.total_donations_text, totalDonations)
    }
    private fun updateTotalRequests(totalRequests: Int) {
        val totalRequestsTextView = findViewById<TextView>(R.id.total_requests)
        totalRequestsTextView.text = getString(R.string.total_requests_text, totalRequests)
    }
    private fun loadProfileImage(profileImageUrl: String?) {

        val currentUser = FirebaseAuth.getInstance().currentUser

        // Check if the user is logged in
        if (currentUser != null) {
            // Get the user's profile information
            val userId = currentUser.uid
            val userReference = FirebaseFirestore.getInstance().collection("userInformation").document(userId)

            userReference.get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        // Retrieve the profile image URL from the document
                        val profileImageUrl = document.getString("profileImageUrl")
                        val username = document.getString("name")


                        // Load the image using Glide
                        Glide.with(this)
                            .load(profileImageUrl)
                            .placeholder(R.drawable.addphoto) // Placeholder image resource
                            .error(R.drawable.addphoto) // Error image resource
                            .into(profileImageView)

                        val txtNameUser = findViewById<TextView>(R.id.txt_name_user)
                        txtNameUser.text = username
                    } else {
                        Log.d("MainActivity", "No such document")
                    }
                }
                .addOnFailureListener { e ->
                    Log.w("MainActivity", "Error fetching document: $e")
                }
        }
    }




        private fun navigateToRules() {
            val intent = Intent(this, TermsAndCondition::class.java)
            startActivity(intent)
        }

        private fun navigateToAboutUs() {
            val intent = Intent(this, AboutUsActivity::class.java)
            startActivity(intent)
        }

        private fun navigateToFAQ() {
            val intent = Intent(this, FAQActivity::class.java)
            startActivity(intent)
        }

        private fun navigateToProfile() {
            val intent = Intent(this, ProfileUser::class.java)
            startActivity(intent)
        }

        private fun navigateToMainActivity() {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
        }


    private fun logout() {
        mAuth.signOut()

        val builder = AlertDialog.Builder(this)

        builder.setTitle("Logout")
        builder.setMessage("Are you sure you want to logout?")

        // Positive button (Yes action)
        builder.setPositiveButton("Yes") { dialogInterface: DialogInterface, _: Int ->
            // Perform logout action here
            mAuth.signOut()
            val intent = Intent(this, PreLogin::class.java)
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
