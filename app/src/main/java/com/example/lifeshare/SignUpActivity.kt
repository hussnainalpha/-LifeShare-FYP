package com.example.lifeshare

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.lifeshare.databinding.ActivitySignUpBinding
import com.example.lifeshare.dataclass.ProfileData
import com.google.firebase.auth.FirebaseAuth

class SignUpActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySignUpBinding
    private lateinit var auth: FirebaseAuth

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignUpBinding.inflate(layoutInflater)
        setContentView(binding.root)




        auth = FirebaseAuth.getInstance()


        binding.txtalreadyhaveaccount.setOnClickListener {

            val intent = Intent(this, LoginActivity1::class.java)
            startActivity(intent)
        }

        binding.btnRegisterSignUp.setOnClickListener {
            val email = binding.etregisteremail.text.toString()
            val password = binding.etregisterpassword.text.toString()
            val confirmPass = binding.etregisterconfirmpass.text.toString()

            if (email.isNotEmpty() && password.isNotEmpty() && confirmPass.isNotEmpty()) {
                if (password == confirmPass) {
                    auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            val userId = auth.currentUser?.uid
                            if (userId != null) {
                                val intent = Intent(this, SignUpUserDetails::class.java)
                                intent.putExtra("userId", userId)
                                startActivity(intent)
                                Toast.makeText(this, "Your account has been created Successfully", Toast.LENGTH_SHORT).show()
                                showForm()
                            } else {
                                Toast.makeText(this, "Failed to retrieve user ID", Toast.LENGTH_SHORT).show()
                            }
                        } else {
                            Toast.makeText(this, "Failed to create account: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                } else {
                    Toast.makeText(this, "Password is not matching", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Empty Fields Are not Allowed !!", Toast.LENGTH_SHORT).show()
            }
        }


    }

    private fun showForm() {
        val intent = Intent(this, ProfileData::class.java)
        startActivity(intent)
    }
}