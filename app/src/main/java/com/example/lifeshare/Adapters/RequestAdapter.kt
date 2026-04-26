package com.example.lifeshare.Adapters

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.lifeshare.Message_Activity
import com.example.lifeshare.R
import com.example.lifeshare.dataclass.DonationItem
import com.example.lifeshare.dataclass.RequestItem



class RequestAdapter(private val profileClickListener: ProfileClickListener) :
    ListAdapter<RequestItem, RequestAdapter.RequestViewHolder>(DiffCallback()) {

    interface ProfileClickListener {
        fun onProfileClick(userId: String)
        fun onOpenDetails(requestItem: RequestItem)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RequestViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.activity_request_items, parent, false)
        return RequestViewHolder(view)
    }

    override fun onBindViewHolder(holder: RequestAdapter.RequestViewHolder, position: Int) {
        val requestItem = getItem(position)
        holder.bind(requestItem)
    }

    inner class RequestViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val profileImageView: ImageView = itemView.findViewById(R.id.profileImageView)
        private val nameTextView: TextView = itemView.findViewById(R.id.nameTextView)
        private val phoneTextView: TextView = itemView.findViewById(R.id.phoneTextView)
        private val locationTextView: TextView = itemView.findViewById(R.id.locationTextView)
        private val requestTypeTextView: TextView = itemView.findViewById(R.id.requestTypeTextView)
        private val aboutTextView: TextView = itemView.findViewById(R.id.aboutTextView)
        private val cityTextView: TextView = itemView.findViewById(R.id.cityTextView)
        private val expandButton: Button = itemView.findViewById(R.id.expandButton)
        private val seeProfileButton: Button = itemView.findViewById(R.id.SeeProfile)
        private val genderTextview: TextView= itemView.findViewById(R.id.genderTextView)
        private val chatWithDonor : Button = itemView.findViewById(R.id.chatWithDonor)
        private val textViewlive: TextView= itemView.findViewById(R.id.txtLive)


        fun bind(requestItem: RequestItem) {
            // Check if there is an image URL
            if (requestItem.images.isNotEmpty()) {
                // Load the actual image using Glide or your preferred image loading library
                Glide.with(itemView.context)
                    .load(requestItem.images)
                    .into(profileImageView)
            } else {
                // If no image is uploaded, load a default placeholder image
                Glide.with(itemView.context)
                    .load(R.drawable.addpictures) // Replace with your default image resource
                    .into(profileImageView)
            }


            nameTextView.text = requestItem.name
            phoneTextView.text = requestItem.phone
            cityTextView.text = requestItem.city
            locationTextView.text = requestItem.location
            requestTypeTextView.text = "${requestItem.donationType}"
            aboutTextView.text = requestItem.about
            genderTextview.text = requestItem.gender
            textViewlive.text = requestItem.live

            profileImageView.setOnClickListener {
                profileClickListener.onOpenDetails(requestItem)
            }


            expandButton.setOnClickListener {
                toggleAdditionalInfo()
            }


            chatWithDonor.setOnClickListener {
                requestItem.userId?.let { nonNullUserId ->
                    val intent = Intent(itemView.context, Message_Activity::class.java)
                    intent.putExtra("visit_user_id", nonNullUserId)
                    intent.putExtra("visit_user_name", requestItem.name)
                    // Add any other necessary data
                    itemView.context.startActivity(intent)
                }
            }

            seeProfileButton.setOnClickListener {
                requestItem.userId?.let { nonNullUserId ->
                    profileClickListener.onProfileClick(nonNullUserId)
                }
            }
        }

        private fun toggleAdditionalInfo() {
            if (aboutTextView.isVisible) {
                aboutTextView.visibility = View.GONE
                expandButton.text = "Details"
            } else {
                aboutTextView.visibility = View.VISIBLE
                expandButton.text = "Collapse"
            }
        }
    }

    private class DiffCallback : DiffUtil.ItemCallback<RequestItem>() {
        override fun areItemsTheSame(oldItem: RequestItem, newItem: RequestItem): Boolean {
            return oldItem.donationType == newItem.donationType // Replace with the unique identifier of your RequestItem
        }

        override fun areContentsTheSame(oldItem: RequestItem, newItem: RequestItem): Boolean {
            // If the items have the same identifier, check if their contents are the same
            return oldItem == newItem
        }
    }
}
