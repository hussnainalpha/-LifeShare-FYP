package com.example.lifeshare

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import de.hdodenhof.circleimageview.CircleImageView
import java.time.LocalDate
import java.time.LocalTime

class Message_Activity : AppCompatActivity() {

    var messageReceiverID: String?=""
    var messageReceiverName: String?=""
    var messageReceiverImage: String?=""
    var messageSenderID: String?=""
    var messageSenderName: String?=""
    var messageSenderImage: String?=""
    var RatingRef: DatabaseReference? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_message)

        val tvName = findViewById<TextView>(R.id.tvName)
        val circularImage = findViewById<CircleImageView>(R.id.circularImage)
        val sendMessageButton = findViewById<ImageButton>(R.id.send_message_btn)
        val MessageInputText = findViewById<EditText>(R.id.input_message)
        val backbtn = findViewById<ImageView>(R.id.back_btn)


        messageReceiverID = intent.extras!!["visit_user_id"].toString()
        messageReceiverName = intent.extras!!["visit_user_name"].toString()
        messageReceiverImage = intent.extras!!["visit_image"].toString()

        val user = FirebaseAuth.getInstance().currentUser
        messageSenderID = user!!.uid



       backbtn.setOnClickListener {
            val intent = Intent(this , MainActivity::class.java)
            startActivity(intent)
        }


        val databaseReference = FirebaseDatabase.getInstance().reference
        databaseReference.addValueEventListener(object : ValueEventListener {
            @SuppressLint("SuspiciousIndentation")
            override fun onDataChange(snapshot: DataSnapshot) {
                val image = snapshot.child("Users").child(messageSenderID!!).child("image").getValue(String::class.java)
                messageSenderImage = image
                val Uname = snapshot.child("Users").child(messageSenderID!!).child("name").getValue(String::class.java)
                messageSenderName = Uname
            }
            override fun onCancelled(error: DatabaseError) {}
        })

        tvName.text = messageReceiverName
        if (!messageReceiverImage!!.isEmpty())
        {
            Glide.with(applicationContext)
                .load(messageReceiverImage)
                .fitCenter()
                .placeholder(R.drawable.profilepichome)
                .into(circularImage)
        } else
        {
            circularImage.setImageResource(R.drawable.profilepichome)
        }
        sendMessageButton.setOnClickListener {
            var hashMap: HashMap<String, String> = HashMap<String, String>()
            hashMap["image"] = messageSenderImage.toString()
            hashMap["name"] = messageSenderName.toString()
            hashMap["id"] = messageSenderID.toString()
            hashMap["Recieverimage"] =  messageReceiverImage!!
            hashMap["Recievername"] = messageReceiverName!!
            hashMap["Recieverid"] = messageReceiverID!!
            hashMap["MessageText"] = MessageInputText.editableText.toString()
            hashMap["Date"] = LocalDate.now().toString()
            hashMap["Time"] = LocalTime.now().toString()
            RatingRef = FirebaseDatabase.getInstance().reference.child("Message").child("Sender")
            RatingRef!!.child(messageSenderID.toString()).child(messageReceiverID.toString())
                .updateChildren(hashMap as Map<String, Any>).addOnCompleteListener(OnCompleteListener<Void?>
                {
                    var hashMap: HashMap<String, String> = HashMap<String, String>()
                    hashMap["image"] = messageSenderImage.toString()
                    hashMap["name"] = messageSenderName.toString()
                    hashMap["id"] = messageSenderID.toString()
                    hashMap["Recieverimage"] =  messageReceiverImage!!
                    hashMap["Recievername"] = messageReceiverName!!
                    hashMap["Recieverid"] = messageReceiverID!!
                    hashMap["MessageText"] = MessageInputText.editableText.toString()
                    hashMap["Date"] = LocalDate.now().toString()
                    hashMap["Time"] = LocalTime.now().toString()
                    RatingRef = FirebaseDatabase.getInstance().reference.child("Message").child("Reciever")
                    RatingRef!!.child(messageReceiverID.toString()).child(messageSenderID.toString())
                        .updateChildren(hashMap as Map<String, Any>).addOnCompleteListener(OnCompleteListener<Void?>
                        {
                            Toast.makeText(applicationContext, "Message Send Successfully", Toast.LENGTH_SHORT).show()
                            MessageInputText.text = null
                        })
                })
        }
    }
}