package com.example.lifeshare.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.lifeshare.Adapters.RequestAdapter
import com.example.lifeshare.NavigateToOpenDetails
import com.example.lifeshare.OtherUserProfile
import com.example.lifeshare.R
import com.example.lifeshare.SearchListener
import com.example.lifeshare.dataclass.DonationItem
import com.example.lifeshare.dataclass.RequestItem
import com.google.firebase.firestore.FirebaseFirestore

class RequestsFragment : Fragment(), SearchListener, RequestAdapter.ProfileClickListener {

    private val db = FirebaseFirestore.getInstance()
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: RequestAdapter
    private var originalRequestList: List<RequestItem> = emptyList()
    private lateinit var progressBar: ProgressBar
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_requests_fragments, container, false)

        recyclerView = view.findViewById(R.id.recyclerViewRequest)
        adapter = RequestAdapter(this)

        recyclerView.layoutManager = LinearLayoutManager(context)
        recyclerView.adapter = adapter
        progressBar = view.findViewById(R.id.progressBar)


        swipeRefreshLayout = view.findViewById(R.id.swipeRefreshLayout)

        swipeRefreshLayout.setOnRefreshListener {
            // Trigger data refresh when swiped
            retrieveDataFromFirestore()
        }
        // Call a function to retrieve data from Firestore
        retrieveDataFromFirestore()

        return view
    }

    private fun retrieveDataFromFirestore() {
        progressBar.visibility = View.VISIBLE

        db.collectionGroup("form")
            .whereEqualTo("formType", "Request")
            .whereNotIn("live", listOf("Waiting for Approval", "Rejected"))
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    // Handle the error case
                    // Log.e("RequestsFragment", "Error fetching request data: ${error.message}")
                    return@addSnapshotListener
                }
                progressBar.visibility = View.GONE

                if (snapshot != null && !snapshot.isEmpty) {
                    val requestList = mutableListOf<RequestItem>()

                    for (document in snapshot.documents) {
                        val requestItem = document.toObject(RequestItem::class.java)
                        if (requestItem != null) {
                            requestList.add(requestItem)
                        }
                    }
                    originalRequestList = requestList
                    // Update the adapter with the list of request items
                    adapter.submitList(requestList)
                } else {
                    // Handle the case where there is no request data
                    // Log.d("RequestsFragment", "No request data found.")
                }
                swipeRefreshLayout.isRefreshing = false
            }
    }


    override fun onSearch(query: String) {
        // Handle the search query and filter the list
        filterReqList(query)
    }

    override fun onOpenDetails(requestItem: RequestItem) {
        val intent = Intent(requireContext(), NavigateToOpenDetails::class.java)
        intent.putExtra("images", requestItem.images)
        intent.putExtra("userId", requestItem.userId)
        intent.putExtra("name", requestItem.name)
        intent.putExtra("phone", requestItem.phone)
        intent.putExtra("location", requestItem.location)
        intent.putExtra("city", requestItem.city)
        intent.putExtra("donationType", requestItem.donationType)
        intent.putExtra("about", requestItem.about)
        intent.putExtra("gender", requestItem.gender)
        intent.putExtra("live", requestItem.live)
        // Add any other necessary data
        startActivity(intent)
    }

    override fun onProfileClick(userId: String) {
        val intent = Intent(requireContext(), OtherUserProfile::class.java)
        intent.putExtra("userId", userId)
        startActivity(intent)
    }
    fun filterReqList(query: String) {
        val filteredList = originalRequestList.filter { requestItem ->
            requestItem.run {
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
