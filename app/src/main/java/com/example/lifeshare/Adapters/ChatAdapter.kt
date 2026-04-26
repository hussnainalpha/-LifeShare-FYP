package com.example.lifeshare.Adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.lifeshare.R
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.example.lifeshare.dataclass.ChatRoomClass



class ChatAdapter(private val chatList: List<ChatRoomClass>) :
    RecyclerView.Adapter<ChatAdapter.ChatViewHolder>() {

    inner class ChatViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val profilePicImageView: ImageView = itemView.findViewById(R.id.profilePicImageView)
        val senderNameTextView: TextView = itemView.findViewById(R.id.senderNameTextView)
        val lastMessageTextView: TextView = itemView.findViewById(R.id.lastMessageTextView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.chat_item, parent, false)
        return ChatViewHolder(view)
    }

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        val chatItem = chatList[position]

        // Load profile picture using Glide (adjust the placeholder and error drawable accordingly)
        Glide.with(holder.itemView.context)
            .load(chatItem.Recieverimage)
            .placeholder(com.google.firebase.inappmessaging.display.R.drawable.image_placeholder)
            .error(R.drawable.profilepichome)
            .into(holder.profilePicImageView)

        // Set sender name and last message
        holder.senderNameTextView.text = chatItem.Recievername
        holder.lastMessageTextView.text = chatItem.receiverMessage
    }

    override fun getItemCount(): Int {
        return chatList.size
    }
}
