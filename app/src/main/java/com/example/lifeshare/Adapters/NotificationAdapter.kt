package com.example.lifeshare.Adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.lifeshare.R
import com.example.lifeshare.dataclass.NotificationItem

class NotificationAdapter(private val notificationList: List<NotificationItem>) :
    RecyclerView.Adapter<NotificationAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val profilePicImageView: ImageView = itemView.findViewById(R.id.profilePicImageView)
        val senderNameTextView: TextView = itemView.findViewById(R.id.senderNameTextView)
        val messageTextView: TextView = itemView.findViewById(R.id.messageTextView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_notification, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val currentItem = notificationList[position]

        // Set image
        holder.profilePicImageView.setImageResource(currentItem.imageResourceId)

        // Set text data
        holder.senderNameTextView.text = currentItem.senderName
        holder.messageTextView.text = currentItem.message
    }


    override fun getItemCount(): Int {
        return notificationList.size
    }
}
