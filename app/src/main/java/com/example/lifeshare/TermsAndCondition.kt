package com.example.lifeshare

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class TermsAndCondition : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_terms_and_condition)

        val rulestxt = findViewById<TextView>(R.id.rulesTextView)
        val backbtn= findViewById<ImageView>(R.id.back_btn)

        backbtn.setOnClickListener{

            val intent = Intent (this ,Dashboard ::class.java )
            startActivity(intent)
        }


        val rulesContent = """
            1. Eligibility and Verification:
               - Users must be of legal age to use the application.
               - Identity verification may be required for certain activities (e.g., organ donation).
            2. Accuracy of Information:

            Users are responsible for providing accurate and truthful information about themselves and their donations.
            False information may result in the suspension or termination of the user's account.
            3. Privacy and Confidentiality:

            Respect the privacy of other users.
            Do not disclose personal information without explicit consent.
            Medical information should be handled with the utmost confidentiality.
            4. Prohibited Content:

            Do not post content that is illegal, offensive, or violates any laws.
            Content promoting discrimination, violence, or harm is strictly prohibited.
            5. Medical Compliance:

            All medical donations must comply with local laws and regulations.
            Organ donation must follow legal and ethical standards, including appropriate medical evaluations.
            6. Consent for Organ Donation:

            Organ donation requires the informed consent of both the donor and the recipient (if applicable).
            Legal processes for organ donation, including required documentation, must be followed.
            7. Medication Donations:

            Only unexpired and unopened medications should be offered for donation.
            Medications must be legal, properly labeled, and stored in accordance with guidelines.
            8. Communication Guidelines:

            Use respectful and considerate language in all communications.
            Do not engage in harassing, abusive, or threatening behavior.
            9. Donation Logistics:

            Clearly communicate the logistics of donations, including pick-up or drop-off arrangements.
            Both parties should agree on terms and conditions before finalizing any transaction.
            10. Reporting System Abuse:

            Users are encouraged to report any suspicious or abusive behavior.
            The application will investigate and take appropriate action based on reported incidents.
            11. Legal Compliance:

            Users must comply with all applicable laws and regulations related to donation activities.
            12. Account Security:

            Users are responsible for maintaining the security of their accounts.
            Do not share account credentials or engage in unauthorized access.
            13. Disclaimer:

            The application is not responsible for the outcome of donations, transactions, or any related activities.
            Users engage in activities at their own risk.
            14. Termination of Account:

            The application reserves the right to suspend or terminate accounts for violation of rules and regulations.
            15. Updates to Rules:

            The application may update rules and regulations, and users are responsible for staying informed.
        """.trimIndent()

        // Display content in the TextView
        rulestxt.text = rulesContent
    }
}