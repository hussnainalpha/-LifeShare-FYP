package com.example.lifeshare.Adapters

// Assuming you have the necessary imports


import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.lifeshare.R
import com.example.lifeshare.dataclass.UserDonationRequestItem
import com.bumptech.glide.Glide

class UserDonationRequestAdapter(
    private val onItemClick: (UserDonationRequestItem) -> Unit,
    private val onDeleteClick: (UserDonationRequestItem) -> Unit,
    private val onMarkAsCompletedClick: (UserDonationRequestItem) -> Unit

) : ListAdapter<UserDonationRequestItem, UserDonationRequestAdapter.UserItemViewHolder>(DiffCallback()) {



    class UserItemViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {


        val profileImageView: ImageView = itemView.findViewById(R.id.profileImageView)
        val userNameTextView: TextView = itemView.findViewById(R.id.UserNameTextView)
        val userPhoneTextView: TextView = itemView.findViewById(R.id.UserphoneTextView)
        val userLocationTextView: TextView = itemView.findViewById(R.id.UserlocationTextView)
        val donationRequestTextView: TextView = itemView.findViewById(R.id.DonationRequestTextView)
        val aboutTextView: TextView = itemView.findViewById(R.id.aboutTextView)
        val expandButton: Button = itemView.findViewById(R.id.expandButton)
        val txtLive : TextView = itemView.findViewById(R.id.txtLive)



    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserItemViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.user_donations_and_request_item, parent, false)
        return UserItemViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: UserItemViewHolder, position: Int) {

        val currentItem = getItem(position)




        holder.itemView.findViewById<TextView>(R.id.btn_completed).setOnClickListener {
            onMarkAsCompletedClick(currentItem)
        }

        // Load image using Glide
        Glide.with(holder.itemView.context)
            .load(currentItem.images)
            .placeholder(com.google.firebase.inappmessaging.display.R.drawable.image_placeholder)
            .error(R.drawable.addpic)
            .into(holder.profileImageView)

        holder.userNameTextView.text = currentItem.name
        holder.userPhoneTextView.text = currentItem.phone
        holder.userLocationTextView.text = currentItem.location
        holder.donationRequestTextView.text = currentItem.donationType
        holder.aboutTextView.text = currentItem.about
        holder.txtLive.text= currentItem.live

        // Set click listeners or any other interaction logic as needed
        holder.itemView.findViewById<ImageView>(R.id.btndelete).setOnClickListener {
            onDeleteClick(currentItem)
        }
        // Example: Expand/collapse details when the expand button is clicked
        holder.expandButton.setOnClickListener {
            if (holder.aboutTextView.visibility == View.VISIBLE) {
                holder.aboutTextView.visibility = View.GONE
                holder.expandButton.text = "Details"
            } else {
                holder.aboutTextView.visibility = View.VISIBLE
                holder.expandButton.text = "Hide Details"
            }
        }

        // Example: Handle item click
        holder.itemView.setOnClickListener {
            onItemClick(currentItem)
        }
    }

    private class DiffCallback : DiffUtil.ItemCallback<UserDonationRequestItem>() {
        override fun areItemsTheSame(
            oldItem: UserDonationRequestItem,
            newItem: UserDonationRequestItem
        ): Boolean {
            return oldItem.formType == newItem.formType
        }

        override fun areContentsTheSame(
            oldItem: UserDonationRequestItem,
            newItem: UserDonationRequestItem
        ): Boolean {
            return oldItem == newItem
        }
    }
}