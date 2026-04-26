package com.example.lifeshare

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.lifeshare.dataclass.ChatRoomClass
import com.example.lifeshare.Adapters.ChatAdapter
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class ChatActivity : AppCompatActivity() {

    private lateinit var dbref: DatabaseReference
    private lateinit var userRecyclerView: RecyclerView
    private lateinit var ChatArrayList: ArrayList<ChatRoomClass>
    private lateinit var chatRoomClass: ChatRoomClass
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

        userRecyclerView = findViewById(R.id.recyclerView)
        userRecyclerView.layoutManager = LinearLayoutManager(this)
        userRecyclerView.setHasFixedSize(true)
        ChatArrayList = arrayListOf<ChatRoomClass>()
        getUserData()
    }


    private fun getUserData(){
        dbref = FirebaseDatabase.getInstance().getReference("Message")
            .child("Sender").child(FirebaseAuth.getInstance().uid.toString())
        dbref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if(snapshot.exists()) {
                    for(userSnapShot in snapshot.children) {
                        val user = userSnapShot.getValue(ChatRoomClass::class.java)
                        if (user != null && !user.id.toString().equals(FirebaseAuth.getInstance().uid.toString())) {
                            ChatArrayList.add(user)
                        }
                    }
                    val chatAdapter = ChatAdapter(ChatArrayList)
                    userRecyclerView.adapter = chatAdapter
                }
            }

            override fun onCancelled(error: DatabaseError) {
                // Handle the error
            }
        })
    }
}