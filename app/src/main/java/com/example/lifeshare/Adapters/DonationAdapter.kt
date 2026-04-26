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


class DonationAdapter(private val profileClickListener: ProfileClickListener) :
    ListAdapter<DonationItem, DonationAdapter.DonationViewHolder>(DiffCallback()) {

    interface ProfileClickListener {
        fun onProfileClick(userId: String)
        fun onStartChatWithDonor(donorId: String, donorName: String)
        fun onOpenDetails(donationItem: DonationItem)


    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DonationViewHolder {
        val view =
            LayoutInflater.from(parent.context).inflate(R.layout.donations_items, parent, false)
        return DonationViewHolder(view)
    }

    override fun onBindViewHolder(holder: DonationViewHolder, position: Int) {
        val donationItem = getItem(position)
        holder.bind(donationItem)



    }

    inner class DonationViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val profileImageView: ImageView = itemView.findViewById(R.id.profileImageView)
        private val nameTextView: TextView = itemView.findViewById(R.id.nameTextView)
        private val phoneTextView: TextView = itemView.findViewById(R.id.phoneTextView)
        private val locationTextView: TextView = itemView.findViewById(R.id.locationTextView)
        private val cityTextView: TextView = itemView.findViewById(R.id.cityTextView2)
        private val donationTypeTextView: TextView = itemView.findViewById(R.id.donationTextView)
        private val aboutTextView: TextView = itemView.findViewById(R.id.aboutTextView)
        private val expandButton: Button = itemView.findViewById(R.id.expandButton)
        private val genderTextView: TextView= itemView.findViewById(R.id.genderTextView)
        private val seeProfileButton: Button = itemView.findViewById(R.id.SeeProfile)
        private val chatWithDonor : Button = itemView.findViewById(R.id.chatWithDonor)
        private val textViewlive: TextView= itemView.findViewById(R.id.txtLive)




        fun bind(donationItem: DonationItem) {
            if (donationItem.images.isNotEmpty()) {
                Glide.with(itemView.context)
                    .load(donationItem.images)
                    .into(profileImageView)
            } else {
                Glide.with(itemView.context)
                    .load(R.drawable.addpictures) // Replace with your default image resource
                    .into(profileImageView)
            }

            nameTextView.text = donationItem.name
            phoneTextView.text = donationItem.phone
            locationTextView.text = donationItem.location
            cityTextView.text = donationItem.city
            donationTypeTextView.text = "${donationItem.donationType}"
            aboutTextView.text = donationItem.about
            genderTextView.text = donationItem.gender
            textViewlive.text = donationItem.live

            profileImageView.setOnClickListener {
                profileClickListener.onOpenDetails(donationItem)
            }
            expandButton.setOnClickListener {
                toggleAdditionalInfo()
            }

            chatWithDonor.setOnClickListener {
                donationItem.userId?.let { nonNullUserId ->
                    val intent = Intent(itemView.context, Message_Activity::class.java)
                    intent.putExtra("visit_user_id", nonNullUserId)
                    intent.putExtra("visit_user_name", donationItem.name)
                    // Add any other necessary data
                    itemView.context.startActivity(intent)
                }
            }

            seeProfileButton.setOnClickListener {
                donationItem.userId?.let { nonNullUserId ->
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


    private class DiffCallback : DiffUtil.ItemCallback<DonationItem>() {
        override fun areItemsTheSame(oldItem: DonationItem, newItem: DonationItem): Boolean {
            return oldItem.donationType == newItem.donationType // Replace with the unique identifier of your DonationItem
        }

        override fun areContentsTheSame(oldItem: DonationItem, newItem: DonationItem): Boolean {
            return oldItem == newItem
        }


    }
}
