package com.example.lifeshare.fragments

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.lifeshare.Adapters.DonationAdapter
import com.example.lifeshare.Message_Activity
import com.example.lifeshare.NavigateToOpenDetails
import com.example.lifeshare.OtherUserProfile
import com.example.lifeshare.R
import com.example.lifeshare.SearchListener
import com.example.lifeshare.dataclass.DonationItem
import com.google.firebase.firestore.FirebaseFirestore

class DonationsFragment : Fragment(), SearchListener, DonationAdapter.ProfileClickListener {

    private val db = FirebaseFirestore.getInstance()
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: DonationAdapter
    private var originalDonationList: List<DonationItem> = emptyList()
    private lateinit var progressBar: ProgressBar
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_donations_fragments, container, false)




        recyclerView = view.findViewById(R.id.recyclerViewDonation)
        adapter = DonationAdapter(this)
        recyclerView.layoutManager = LinearLayoutManager(context)
        recyclerView.adapter = adapter

        progressBar = view.findViewById(R.id.progressBar)

        swipeRefreshLayout = view.findViewById(R.id.swipeRefreshLayout)

        swipeRefreshLayout.setOnRefreshListener {
            // Trigger data refresh when swiped
            retrieveDataFromFirestore()
        }
        retrieveDataFromFirestore()

        return view
    }

    private fun retrieveDataFromFirestore() {
        progressBar.visibility = View.VISIBLE
        db.collectionGroup("form")
            .whereEqualTo("formType", "Donation")
            .whereNotIn("live", listOf("Waiting for Approval", "Rejected"))
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("DonationsFragment", "Error fetching donation data: ${error.message}")
                    return@addSnapshotListener
                }
                progressBar.visibility = View.GONE

                if (snapshot != null && !snapshot.isEmpty) {
                    val donationList = mutableListOf<DonationItem>()

                    for (document in snapshot.documents) {
                        val donationItem = document.toObject(DonationItem::class.java)
                        if (donationItem != null) {
                            donationList.add(donationItem)
                        }
                    }
                    originalDonationList = donationList
                    adapter.submitList(donationList)
                } else {
                    Log.d("DonationsFragment", "No donation data found.")
                }

                swipeRefreshLayout.isRefreshing = false
            }
    }




    override fun onSearch(query: String) {
        filterDonationList(query)
    }

    override fun onProfileClick(userId: String) {
        val intent = Intent(requireContext(), OtherUserProfile::class.java)
        intent.putExtra("userId", userId)
        startActivity(intent)
    }



    override fun onOpenDetails(donationItem: DonationItem) {
        val intent = Intent(requireContext(), NavigateToOpenDetails::class.java)
        intent.putExtra("images", donationItem.images)
        intent.putExtra("userId", donationItem.userId)
        intent.putExtra("name", donationItem.name)
        intent.putExtra("phone", donationItem.phone)
        intent.putExtra("location", donationItem.location)
        intent.putExtra("city", donationItem.city)
        intent.putExtra("donationType", donationItem.donationType)
        intent.putExtra("about", donationItem.about)
        intent.putExtra("gender", donationItem.gender)
        intent.putExtra("live", donationItem.live)
        // Add any other necessary data
        startActivity(intent)
    }
    override fun onStartChatWithDonor(donorId: String, donorName: String) {
        val intent = Intent(requireContext(), Message_Activity::class.java)
        intent.putExtra("visit_user_id", donorId)
        intent.putExtra("visit_user_name", donorName)
        // Add any other necessary data
        startActivity(intent)
    }



    fun filterDonationList(query: String) {
        val filteredList = originalDonationList.filter { donationItem ->
            donationItem.run {
                name.contains(query, ignoreCase = true) ||
                        phone.contains(query, ignoreCase = true) ||
                        location.contains(query, ignoreCase = true) ||
                        city.contains(query, ignoreCase = true) ||
                        donationType.contains(query, ignoreCase = true) ||
                        about.contains(query, ignoreCase = true) // Add about field
                // Add more fields to search if needed
            }
        }
        adapter.submitList(filteredList)
    }

}
