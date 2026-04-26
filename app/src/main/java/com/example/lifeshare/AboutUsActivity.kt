package com.example.lifeshare

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class AboutUsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about_us)

        val rulestxt = findViewById<TextView>(R.id.rulesTextView)
        val backbtn= findViewById<ImageView>(R.id.back_btn)

            backbtn.setOnClickListener{

                val intent = Intent (this , Dashboard::class.java )
                startActivity(intent)
            }

        val rulesContent = """
            About Us
            
            Project Name: LifeShare

            Group Members:

            SYED Hussnain ALI
            MUHAMMAD MOHSIN
            Project Supervisor:

            fatima aslam (Lecturer)
            Welcome to Healing Hands, a project created with passion and dedication by our team members, Hamza Sarwar and Ibrar Ch, under the guidance of our esteemed project supervisor, Anila Barkat.

            About the Project:
            LifeShare is our final year project that focuses on fostering a community dedicated to the noble cause of blood, organ, medical equipment, and medicine donations. With a vision to make a positive impact on healthcare initiatives, we aim to connect donors with those in need, creating a supportive and compassionate environment.

            Our Team:

            syed hussnain ali: [Back-end Developer]
            muhammad mohsin: [Front-end Developer]
            
            Project Supervisor:
            Our project supervisor, Fatima Aslam, has been a guiding force throughout this journey. Her expertise and support have played a crucial role in shaping LifeShare.

            Thank you for being a part of LifeShare! Together, let's make a difference in the lives of those who need it most.


        """.trimIndent()

        // Display content in the TextView
        rulestxt.text = rulesContent
    }
}