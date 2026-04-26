package com.example.lifeshare

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore

class PreLogin : AppCompatActivity() {
    private val RC_SIGN_IN = 100
    private lateinit var mAuth: FirebaseAuth
    private lateinit var mGoogleSignInClient: GoogleSignInClient
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pre_login)

        mAuth = FirebaseAuth.getInstance()
        progressBar = findViewById(R.id.progressBar)

        val txtemail = findViewById<Button>(R.id.txtpreemail)

        txtemail.setOnClickListener {
            val intent = Intent(this, LoginActivity1::class.java)
            startActivity(intent)
            finish()
        }

        val btnadminlogin = findViewById<TextView>(R.id.btnadminlogin)

        btnadminlogin.setOnClickListener{

           val  intent = Intent(this, AdminLogin::class.java)
            startActivity(intent)
            finish()
        }

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        mGoogleSignInClient = GoogleSignIn.getClient(this, gso)

        val actionGoogleLogin = findViewById<Button>(R.id.txtpregoogle)
        actionGoogleLogin.setOnClickListener {
            val signInIntent = mGoogleSignInClient.signInIntent
            startActivityForResult(signInIntent, RC_SIGN_IN)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == RC_SIGN_IN) {
            try {
                progressBar.visibility = View.VISIBLE
                val account = GoogleSignIn.getSignedInAccountFromIntent(data)
                    .getResult(ApiException::class.java)!!
                firebaseAuthWithGoogle(account.idToken!!, "actual_password_here")

            } catch (e: ApiException) {
                progressBar.visibility = View.GONE
                Log.w(TAG, "Google sign in failed", e)
            }
        }
    }


    private fun firebaseAuthWithGoogle(idToken: String, password: String?) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        mAuth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                progressBar.visibility = View.GONE
                if (task.isSuccessful) {
                    Log.d(TAG, "signInWithCredential:success")

                    // Add user email info
                    val user = hashMapOf(
                        "email" to mAuth.currentUser?.email,
                        // Add other user-related fields if needed
                    )

                    val db = FirebaseFirestore.getInstance()
                    val userId = mAuth.currentUser?.uid ?: ""

                    // Create "users" collection if it doesn't exist
                    db.collection("users").document(userId).set(hashMapOf<String, Any>())
                        .addOnSuccessListener {
                            // Add subcollections "textemail" and "googleverification" inside user document
                            addUserSubcollections(userId)

                            // Move this part inside the success listener of addUserSubcollections
                            val mainActivityIntent = Intent(this, Dashboard::class.java)
                            startActivity(mainActivityIntent)
                            finish()

                            Log.d(TAG, "DocumentSnapshot added with ID: $userId")
                        }
                        .addOnFailureListener { e ->
                            Log.e(TAG, "Error adding document to $userId collection", e)
                        }

                    // Store email and password in the "googleverification" subcollection
                    // Define and use googleVerificationData
                    val googleVerificationData = hashMapOf(
                        "email" to mAuth.currentUser?.email,
                        "password" to password // Replace with the actual password
                        // Add other fields as needed
                    )
                    db.collection("users")
                        .document(userId)
                        .collection("googleverification")
                        .document("verificationInfo")
                        .set(googleVerificationData)
                        .addOnSuccessListener {
                            Log.d(TAG, "Email and password added to GoogleVerification subcollection")
                        }
                        .addOnFailureListener { e ->
                            Log.e(TAG, "Error adding email and password to GoogleVerification subcollection", e)
                        }
                } else {
                    Log.w(TAG, "signInWithCredential:failure", task.exception)
                }
            }
    }



    private fun addUserSubcollections(userId: String) {
        val db = FirebaseFirestore.getInstance()

        // Create "textemail" subcollection inside user document
        db.collection("users")
            .document(userId)
            .collection("textemail")
            .document("userInfo")
            .set(hashMapOf("exampleField" to "exampleValue"))
            .addOnSuccessListener {
                Log.d(TAG, "TextEmail subcollection added to $userId")
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Error adding TextEmail subcollection to $userId", e)
            }

    }

    companion object {
        private const val TAG = "PreLogin"
    }
}
