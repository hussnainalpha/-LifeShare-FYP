package com.example.lifeshare

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity

class AdminLogin : AppCompatActivity() {

    private val validEmail = "syedhussnainali555@gmail.com"
    private val validPassword = "mohsin123"
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_login)

        val loginButton = findViewById<Button>(R.id.loginButton)
        val emailEditText = findViewById<EditText>(R.id.emailEditText)
        val passwordEditText = findViewById<EditText>(R.id.passwordEditText)
        val back_btn = findViewById<ImageView>(R.id.back_btn)


        back_btn.setOnClickListener {

           val  intent = Intent(this, PreLogin::class.java)
            startActivity(intent)
        }

        sharedPreferences = getPreferences(Context.MODE_PRIVATE)

        loginButton.setOnClickListener {
            val email = emailEditText.text.toString()
            val password = passwordEditText.text.toString()

            if (isValidCredentials(email, password)) {
                saveLoggedInState(true)
                startHomeActivity()
            } else {
                // Display an error message or handle invalid credentials
            }
        }
    }

    private fun isValidCredentials(email: String, password: String): Boolean {
        return email == validEmail && password == validPassword
    }

    private fun saveLoggedInState(loggedIn: Boolean) {
        val editor = sharedPreferences.edit()
        editor.putBoolean("isLoggedIn", loggedIn)
        editor.apply()
    }

    private fun startHomeActivity() {
        val intent = Intent(this, AdminDashBoard::class.java)
        startActivity(intent)
        finish()
    }
}
