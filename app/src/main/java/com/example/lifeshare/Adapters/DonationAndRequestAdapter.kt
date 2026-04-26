package com.example.lifeshare.Adapters

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.lifeshare.Message_Activity
import com.example.lifeshare.R
import com.example.lifeshare.dataclass.CombinedItem
import com.example.lifeshare.dataclass.DonationItem

class DonationAndRequestAdapter(private val profileClickListener: ProfileClickListener) :
    ListAdapter<CombinedItem, DonationAndRequestAdapter.ItemViewHolder>(DiffCallback()) {

    interface ProfileClickListener {
        fun onProfileClick(userId: String?)
        fun onOpenDetails(combinedItem: CombinedItem)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.all_request_donation_item, parent, false)
        return ItemViewHolder(view)
    }

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        val item = getItem(position)
        holder.bind(item)
    }

    inner class ItemViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nameTextView: TextView = itemView.findViewById(R.id.nameTextView)
        private val phoneTextView: TextView = itemView.findViewById(R.id.phoneTextView)
        private val cityTextView: TextView = itemView.findViewById(R.id.cityTextView)
        private val locationTextView: TextView = itemView.findViewById(R.id.locationTextView)
        private val donationTypeTextView: TextView = itemView.findViewById(R.id.donationTypeTextView)
        private val requestTypeTextView: TextView = itemView.findViewById(R.id.requestTypeTextView)
        private val aboutTextView: TextView = itemView.findViewById(R.id.aboutTextView)
        private val expandButton: Button = itemView.findViewById(R.id.expandButton)
        private val profileImageView: ImageView = itemView.findViewById(R.id.profileImageView)
        private val genderTextView: TextView= itemView.findViewById(R.id.genderTextView)
        private val chatWithDonor : Button = itemView.findViewById(R.id.chatWithDonor)
        private val seeProfileButton: Button = itemView.findViewById(R.id.SeeProfile)
        private val textViewlive: TextView= itemView.findViewById(R.id.txtLive)


        fun bind(item: CombinedItem) {
            nameTextView.text = item.name
            phoneTextView.text = item.phone
            cityTextView.text = item.city
            locationTextView.text = item.location
            genderTextView.text = item.gender
            textViewlive.text = item.live



            chatWithDonor.setOnClickListener {
                item.userId?.let { nonNullUserId ->
                    val intent = Intent(itemView.context, Message_Activity::class.java)
                    intent.putExtra("visit_user_id", nonNullUserId)
                    intent.putExtra("visit_user_name", item.name)
                    // Add any other necessary data
                    itemView.context.startActivity(intent)
                }
            }


            when (item.itemType) {
                CombinedItem.ItemType.DONATION -> {
                    requestTypeTextView.visibility = View.GONE
                    donationTypeTextView.text = item.donationType
                }
                CombinedItem.ItemType.REQUEST -> {
                    donationTypeTextView.visibility = View.GONE
                      requestTypeTextView.visibility = View.VISIBLE
                    requestTypeTextView.text = item.requestType
                }
            }


            profileImageView.setOnClickListener {
                profileClickListener.onOpenDetails(item) // Pass the current CombinedItem
            }



            aboutTextView.text = item.about



            expandButton.setOnClickListener {
                if (aboutTextView.visibility == View.GONE) {
                    aboutTextView.visibility = View.VISIBLE
                    expandButton.text = "Collapse"
                } else {
                    aboutTextView.visibility = View.GONE
                    expandButton.text = "Details"
                }
            }

            Glide.with(itemView.context)
                .load(item.images)
                .placeholder(com.google.firebase.inappmessaging.display.R.drawable.image_placeholder)
                .error(R.drawable.addpictures)
                .into(profileImageView)




            seeProfileButton.setOnClickListener {
                profileClickListener.onProfileClick(item.userId)
            }
        }
    }

    private class DiffCallback : DiffUtil.ItemCallback<CombinedItem>() {
        override fun areItemsTheSame(oldItem: CombinedItem, newItem: CombinedItem): Boolean {
            return oldItem.userId == newItem.userId
        }

        override fun areContentsTheSame(oldItem: CombinedItem, newItem: CombinedItem): Boolean {
            return oldItem == newItem
        }
    }
}
