package com.example.lifeshare

import android.annotation.SuppressLint
import android.content.ContentValues.TAG
import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentTransaction
import com.bumptech.glide.Glide
import com.example.lifeshare.dataclass.CombinedItem
import com.example.lifeshare.fragments.DonationAndRequestFragment
import com.example.lifeshare.fragments.DonationsFragment
import com.example.lifeshare.fragments.RequestsFragment
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.navigation.NavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage

interface SearchListener {
    fun onSearch(query: String)
}
class MainActivity : AppCompatActivity(), SearchListener {

    private lateinit var navigationView: NavigationView
    private lateinit var searchEditText: EditText
    private val mAuth: FirebaseAuth = FirebaseAuth.getInstance()
    private lateinit var profileImageView: ImageView
    private var selectedButton: TextView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        navigationView = findViewById(R.id.navigation_view)
        searchEditText = findViewById(R.id.searchEditText)
        profileImageView = findViewById(R.id.profilePic)




        val donateorrequest = findViewById<FloatingActionButton>(R.id.DonateOrRequest)
        val drawerLayout = findViewById<DrawerLayout>(R.id.drawer_layout)
       // val navButton = findViewById<ImageView>(R.id.expanded_menu)
        val backbtn = findViewById<ImageView>(R.id.back_btn)
        val btnDonation = findViewById<TextView>(R.id.txtDonations)
        val btnrequest = findViewById<TextView>(R.id.txtrequests)
        val btnrequestandDonations = findViewById<TextView>(R.id.all_req_and_donations)
        val btnMesage = findViewById<ImageView>(R.id.btn_message)
        val btnNotifincation = findViewById<ImageView>(R.id.btn_notification)
        val btnprofile= findViewById<ImageView>(R.id.btn_profile)


        val profileImageUrl = intent.getStringExtra("profileImageUrl")


        // Load the profile image into the ProfileImageView
        loadProfileImage(profileImageUrl)

        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser != null) {
            // Load the DonationsFragment when the user is already logged in
            loadDonationsFragment()

        } else {
            // If the user is not logged in, you might want to handle this case accordingly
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

        btnDonation.setOnClickListener {
            Log.d("MainActivity", "Button clicked")
            val donationsFragment = DonationsFragment()

            handleButtonClick(btnDonation, "Donations")

            // Pass data to DonationsFragment using arguments
            val bundle = Bundle()
            bundle.putString("type", "donate")
            donationsFragment.arguments = bundle

            // Show the DonationsFragment
            showFragment(donationsFragment)

            // Display a toast message
            Toast.makeText(this, "Donations", Toast.LENGTH_SHORT).show()
        }



        btnrequestandDonations.setOnClickListener {
            Log.d("MainActivity", "Button clicked")

            val requestAndDonationsFragment = DonationAndRequestFragment()
            // Pass data to RequestAndDonationsFragment using arguments
            val bundle = Bundle()
            bundle.putString("type", "requestAndDonate") // You can change this value as needed
            requestAndDonationsFragment.arguments = bundle
            handleButtonClick(btnrequestandDonations, "All")
            // Show the RequestAndDonationsFragment
            showFragment(requestAndDonationsFragment)

            // Display a toast message
            Toast.makeText(this, "Requests and Donations", Toast.LENGTH_SHORT).show()
        }


        btnMesage.setOnClickListener {

            val intent = Intent(this,ChatActivity::class.java)
            startActivity(intent)
        }

        btnprofile.setOnClickListener {


            val intent = Intent(this,ProfileUser::class.java)
            startActivity(intent)
        }



        btnrequest.setOnClickListener {

            Log.d("MainActivity", "Button clicked")
            val requestsFragments = RequestsFragment()

          //  btnDonation.setBackgroundColor(ContextCompat.getColor(this, R.color.primarybg))

            handleButtonClick(btnrequest, "Request")

            showFragment(RequestsFragment())
            Toast.makeText(this, "Request", Toast.LENGTH_SHORT).show()
        }



        backbtn.setOnClickListener{

            val intent = Intent( this, Dashboard::class.java)
            startActivity(intent)
        }
        /*navButton.setOnClickListener {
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
        }*/

        donateorrequest.setOnClickListener {
            val currentUser = FirebaseAuth.getInstance().currentUser

            if (currentUser != null) {
                val userId = currentUser.uid
                addDonationOrRequest(userId, "donate")

                // Create an Intent and put the extra inside the Intent
                val intent = Intent(this, RequestDonate::class.java)
                startActivity(intent)

            }
        }



        profileImageView.setOnClickListener {


            val intent = Intent(this, ProfileUser::class.java)
            // Start the activity
            startActivity(intent)
            // Show a toast message
            Toast.makeText(this, "My Profile", Toast.LENGTH_SHORT).show()

            // Update the profile image in the current activity
            // Fetch user details and update the profile image
            val currentUser = FirebaseAuth.getInstance().currentUser
            val userId = currentUser?.uid ?: ""
            fetchProfileImage(userId)
        }


        val btndashboard = findViewById<ImageView>(R.id.btn_dashboard)

        btndashboard.setOnClickListener {
            val intent = Intent(this, Dashboard::class.java)
            startActivity(intent)
            Toast.makeText(this, "Home", Toast.LENGTH_SHORT).show()
        }


        btnNotifincation.setOnClickListener {
            val intent = Intent(this, NotificationsActivity::class.java)
            startActivity(intent)
            Toast.makeText(this, "Notification", Toast.LENGTH_SHORT).show()

        }
        searchEditText.addTextChangedListener(
            object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {
                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

                override fun afterTextChanged(s: Editable?) {
                    // Notify the current fragment about the search query change
                    val currentFragment = supportFragmentManager.findFragmentById(R.id.recyclerHome)
                    if (currentFragment is SearchListener) {
                        (currentFragment as SearchListener).onSearch(s.toString())
                    }
                }
            })
    }

    private fun fetchProfileImage(userId: String) {

        val storageRef = FirebaseStorage.getInstance().reference
        storageRef.child("profileImages/$userId.jpg")
            .downloadUrl
            .addOnSuccessListener { uri ->
                Glide.with(this)
                    .load(uri)
                    .placeholder(R.drawable.addphoto)
                    .into(profileImageView)
            }
            .addOnFailureListener { exception ->
                // Handle failure to retrieve profile image URL
                Log.e("MainActivity", "Error fetching profile image URL: $exception")
            }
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

                        // Load the image using Glide
                        Glide.with(this)
                            .load(profileImageUrl)
                            .placeholder(R.drawable.addphoto) // Placeholder image resource
                            .error(R.drawable.addphoto) // Error image resource
                            .into(profileImageView)
                    } else {
                        Log.d("MainActivity", "No such document")
                    }
                }
                .addOnFailureListener { e ->
                    Log.w("MainActivity", "Error fetching document: $e")
                }
        }
    }




    @SuppressLint("SuspiciousIndentation")
    private fun loadDonationsFragment() {


        val donationsFragment = DonationAndRequestFragment()

                // Show the DonationsFragment
                showFragment(donationsFragment)

            }




            private fun addDonationOrRequest(userId: String, type: String) {
                val db = FirebaseFirestore.getInstance()

                // Add a document for "donate"
                val donateData = hashMapOf(
                    "timestamp" to FieldValue.serverTimestamp(),
                    "type" to "donate", // Specify the type as "donate"
                    // Add other fields as needed for donation
                )
                db.collection("users")
                    .document(userId)
                    .collection("donateorrequest")
                    .document("donate") // Use a fixed document ID for "donate"
                    .set(donateData)
                    .addOnSuccessListener {
                        // Do something with the donate document ID if needed
                    }
                    .addOnFailureListener { e ->
                        // Handle the error case for "donate"
                        Log.e(TAG, "Error adding donate document: $e")
                    }

                // Add a document for "request"
                val requestData = hashMapOf(
                    "timestamp" to FieldValue.serverTimestamp(),
                    "type" to "request", // Specify the type as "request"
                    // Add other fields as needed for request
                )
                db.collection("users")
                    .document(userId)
                    .collection("donateorrequest")
                    .document("request") // Use a fixed document ID for "request"
                    .set(requestData)
                    .addOnSuccessListener {
                        // Do something with the request document ID if needed
                    }
                    .addOnFailureListener { e ->
                        // Handle the error case for "request"
                        Log.e(TAG, "Error adding request document: $e")
                    }
            }


            private fun showFragment(fragment: Fragment) {
                val fragmentManager: FragmentManager = supportFragmentManager

                // Begin a transaction
                val fragmentTransaction: FragmentTransaction = fragmentManager.beginTransaction()

                // Replace the fragment_container with the new fragment
                fragmentTransaction.replace(R.id.recyclerHome, fragment)

                // Add the transaction to the back stack (optional)
                fragmentTransaction.addToBackStack(null)

                // Complete the transaction
                fragmentTransaction.commit()
            }

            private fun navigateToFAQ() {
                val intent = Intent(this, FAQActivity::class.java)
                startActivity(intent)
            }

            private fun navigateToAboutUs() {
                val intent = Intent(this, AboutUsActivity::class.java)
                startActivity(intent)
            }

            private fun navigateToRules() {
                val intent = Intent(this, TermsAndCondition::class.java)
                startActivity(intent)
            }

            private fun logout() {

                val builder = AlertDialog.Builder(this)

                builder.setTitle("Logout")
                builder.setMessage("Are you sure you want to logout?")

                // Positive button (Yes action)
                builder.setPositiveButton("Yes") { dialogInterface: DialogInterface, _: Int ->
                    // Perform logout action here
                    // For example, you can start a login activity or clear user session
                    // Finish the current activity if needed
                    mAuth.signOut()
                    val intent = Intent(this, LoginActivity1::class.java)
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
    private fun navigateToProfile() {
        val intent = Intent(this, ProfileUser::class.java)
        startActivity(intent)
    }

            private fun navigateToMainActivity() {
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
            }

    private fun handleButtonClick(clickedButton: TextView, type: String) {
        // Reset the color of the previously selected button
        selectedButton?.setBackgroundColor(
            ContextCompat.getColor(this, R.color.red)
        )

        // Change the color of the clicked button
        clickedButton.setBackgroundColor(
            ContextCompat.getColor(this, R.color.primarybg)
        )

        // Update the currently selected button
        selectedButton = clickedButton

        // Handle actions based on the button type
        when (type) {
            "All" -> {
                // Handle All button click action
            }

            "Donations" -> {
                // Handle Donations button click action
            }

            "Request" -> {
                // Handle Request button click action
            }
        }
    }


            override fun onSearch(query: String) {
                // Handle the search query, you may need to check the current fragment
                // and update the data accordingly in the respective fragment.
                val currentFragment = supportFragmentManager.findFragmentById(R.id.recyclerHome)
                if (currentFragment is DonationsFragment) {
                    currentFragment.filterDonationList(query)
                } else if (currentFragment is RequestsFragment) {
                    currentFragment.filterReqList(query)
                }
            }


}


