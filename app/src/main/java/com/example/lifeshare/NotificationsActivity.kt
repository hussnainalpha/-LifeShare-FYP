package com.example.lifeshare

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.lifeshare.Adapters.NotificationAdapter
import com.example.lifeshare.dataclass.NotificationItem

class NotificationsActivity : AppCompatActivity() {

        private lateinit var recyclerView: RecyclerView
        private lateinit var notificationList: List<NotificationItem>

        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            setContentView(R.layout.activity_notifications)

            var recyclerView: RecyclerView = findViewById(R.id.NotificationRecyclerView) // Assuming you have a RecyclerView in your layout with the id "recyclerView"
            recyclerView.layoutManager = LinearLayoutManager(this)
            val btnHome = findViewById<ImageView>(R.id.btn_home)
            val btnNotification = findViewById<ImageView>(R.id.btn_notification)
            val btnMessage = findViewById<ImageView>(R.id.btn_message)
            val btnprofile = findViewById<ImageView>(R.id.btn_profile)
            val btnBack = findViewById<ImageView>(R.id.back_btn)
            btnHome.setOnClickListener {
                val intent = Intent(this, MainActivity::class.java)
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
            btnBack.setOnClickListener {
                val intent = Intent(this, Dashboard::class.java)
                startActivity(intent)
            }


            // Initialize notificationList with your data
            notificationList = mutableListOf(
                NotificationItem(R.drawable.profile, "Hamza Sarwar", "Has just made a request"),
                NotificationItem(R.drawable.profile1, "Ibrar ch", "Wants to donate"),
                NotificationItem(R.drawable.img, "Umar", "Wants to donate"),
                NotificationItem(R.drawable.img, "Shoaib zahoor", "Wants to donate"),
                NotificationItem(R.drawable.logo, "arhum", "donate a wheel chair"),
                NotificationItem(R.drawable.logo1, "hamza", "Request for blood"),
                NotificationItem(R.drawable.logo11, "hammad", "Wants to donate"),
                NotificationItem(R.drawable.profile1, "Ali", "Wants to donate"),
                NotificationItem(R.drawable.img, "Ibrar ", "sent you a message"),
                NotificationItem(R.drawable.img, "Ibrar ch", "sent request"),
                // Add more items as needed
            )

            recyclerView = findViewById(R.id.NotificationRecyclerView)
            recyclerView.layoutManager = LinearLayoutManager(this)

            val adapter = NotificationAdapter(notificationList)
            recyclerView.adapter = adapter
        }
    }

