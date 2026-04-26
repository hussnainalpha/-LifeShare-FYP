package com.example.lifeshare

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.lifeshare.databinding.ActivityPhoneOtpLoginBinding
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthProvider
import java.util.concurrent.TimeUnit


class PhoneOTPLogin : AppCompatActivity() {

     private lateinit var binding: ActivityPhoneOtpLoginBinding
        private lateinit var auth: FirebaseAuth
        private var verificationId: String? = null

        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            binding = ActivityPhoneOtpLoginBinding.inflate(layoutInflater)
            setContentView(binding.root)

            auth = FirebaseAuth.getInstance()

            binding.btnSendOtp.setOnClickListener {
                val phoneNumber = binding.EnterPhoneNumber.text.toString().trim()

                if (phoneNumber.isNotEmpty()) {
                    sendOTP(phoneNumber)
                } else {
                    Toast.makeText(this@PhoneOTPLogin, "Please enter a phone number", Toast.LENGTH_SHORT).show()
                }
            }

            binding.VerifyOTP.setOnClickListener {
                val otp = binding.EnterOTP.text.toString().trim()

                if (otp.isNotEmpty()) {
                    verifyOTP(otp)
                } else {
                    Toast.makeText(this@PhoneOTPLogin, "Please enter the OTP", Toast.LENGTH_SHORT).show()
                }
            }
        }

        private fun sendOTP(phoneNumber: String) {
            PhoneAuthProvider.getInstance().verifyPhoneNumber(
                phoneNumber,
                60,
                TimeUnit.SECONDS,
                this,
                object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                    override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                        signInWithPhoneAuthCredential(credential)
                    }

                    override fun onVerificationFailed(p0: FirebaseException) {
                        Toast.makeText(this@PhoneOTPLogin, "Verification failed: ${p0.message}", Toast.LENGTH_SHORT).show()
                    }


                    override fun onCodeSent(
                        verificationId: String,
                        token: PhoneAuthProvider.ForceResendingToken
                    ) {
                        this@PhoneOTPLogin.verificationId = verificationId
                        Toast.makeText(this@PhoneOTPLogin, "OTP sent successfully", Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }

        private fun verifyOTP(otp: String) {
            val credential = PhoneAuthProvider.getCredential(verificationId!!, otp)
            signInWithPhoneAuthCredential(credential)
        }

        private fun signInWithPhoneAuthCredential(credential: PhoneAuthCredential) {
            auth.signInWithCredential(credential)
                .addOnCompleteListener(this) { task ->
                    if (task.isSuccessful) {
                        // Phone authentication successful, you can now sign in the user
                        val user = task.result?.user
                        Toast.makeText(this@PhoneOTPLogin, "Authentication successful: ${user?.phoneNumber}", Toast.LENGTH_SHORT).show()
                    } else {
                        // Phone authentication failed
                        Toast.makeText(this@PhoneOTPLogin, "Authentication failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                    }
                }
        }
    }