package com.example.lifeshare.fragments


import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.lifeshare.Adapters.DonationAndRequestAdapter
import com.example.lifeshare.OtherUserProfile
import com.example.lifeshare.R
import com.example.lifeshare.SearchListener
import com.example.lifeshare.dataclass.CombinedItem
import com.example.lifeshare.dataclass.DonationItem
import com.example.lifeshare.dataclass.RequestItem
import com.google.firebase.firestore.FirebaseFirestore



import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.lifeshare.NavigateToOpenDetails
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DonationAndRequestFragment : Fragment(), SearchListener {

    private val db = FirebaseFirestore.getInstance()
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: DonationAndRequestAdapter
    private var originalCombinedList: List<CombinedItem> = emptyList()
    private lateinit var progressBar: ProgressBar
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_all__requests__donation_, container, false)

        recyclerView = view.findViewById(R.id.CombinedRecyclerVIew)
        adapter =
            DonationAndRequestAdapter(object : DonationAndRequestAdapter.ProfileClickListener {

                override fun onProfileClick(userId: String?) {
                    val intent = Intent(requireContext(), OtherUserProfile::class.java)
                    intent.putExtra("userId", userId)
                    startActivity(intent)
                }

                override fun onOpenDetails(combinedItem: CombinedItem) {
                    val intent = Intent(requireContext(), NavigateToOpenDetails::class.java)
                    intent.putExtra("images", combinedItem.images)
                    intent.putExtra("userId", combinedItem.userId)
                    intent.putExtra("name", combinedItem.name)
                    intent.putExtra("phone", combinedItem.phone)
                    intent.putExtra("location", combinedItem.location)
                    intent.putExtra("city", combinedItem.city)
                    intent.putExtra("donationType", combinedItem.donationType)
                    intent.putExtra("about", combinedItem.about)
                    intent.putExtra("gender", combinedItem.gender)
                    intent.putExtra("live", combinedItem.live)
                    // Add any other necessary data
                    startActivity(intent)
                }


            })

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
            .whereIn("live", listOf("Live", "Completed"))
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    // Handle the error case
                    Log.e("DonationAndRequestFragment", "Error fetching data: ${error.message}")
                    return@addSnapshotListener
                }
                progressBar.visibility = View.GONE

                if (snapshot != null && !snapshot.isEmpty) {
                    val combinedList = mutableListOf<CombinedItem>()

                    for (document in snapshot.documents) {
                        val donationItem = document.toObject(DonationItem::class.java)
                        val requestItem = document.toObject(RequestItem::class.java)

                        if (donationItem != null) {
                            combinedList.add(
                                CombinedItem(
                                    donationItem.images,
                                    donationItem.name,
                                    donationItem.phone,
                                    donationItem.city,
                                    donationItem.location,
                                    donationType = donationItem.donationType,
                                    about = donationItem.about,
                                    formType = donationItem.formType,
                                    userId = donationItem.userId,
                                    itemType = CombinedItem.ItemType.DONATION,
                                    gender = donationItem.gender,
                                    live = donationItem.live

                                )
                            )
                        } else if (requestItem != null) {
                            combinedList.add(
                                CombinedItem(
                                    requestItem.images,
                                    requestItem.name,
                                    requestItem.phone,
                                    requestItem.city,
                                    requestItem.location,
                                    requestType = requestItem.donationType,
                                    about = requestItem.about,
                                    formType = requestItem.formType,
                                    userId = requestItem.userId,
                                    itemType = CombinedItem.ItemType.REQUEST,
                                    gender = requestItem.gender,
                                    live = requestItem.live


                                )
                            )
                        }
                    }
                    originalCombinedList = combinedList

                    // Update the adapter with the list of combined items
                    adapter.submitList(combinedList)
                } else {
                    // Handle the case where there is no data
                    Log.d("DonationAndRequestFragment", "No data found.")
                }

                // Stop the refresh animation
                swipeRefreshLayout.isRefreshing = false
            }
    }

    override fun onSearch(query: String) {
        // Handle the search query and filter the list
        filterCombinedList(query)
    }


    private fun filterCombinedList(query: String) {
        // Split the query into individual words
        val queryWords = query.trim().split("\\s+".toRegex())

        // Run the filtering operation on a background thread
        lifecycleScope.launch {
            val filteredList = withContext(Dispatchers.Default) {
                originalCombinedList.filter { combinedItem ->
                    combinedItem.run {
                        // Check if any field contains any word related to the query
                        queryWords.any { word ->
                            name.contains(word, ignoreCase = true) ||
                                    phone.contains(word, ignoreCase = true) ||
                                    location.contains(word, ignoreCase = true) ||
                                    city.contains(word, ignoreCase = true) ||
                                    donationType.orEmpty().contains(word, ignoreCase = true) ||
                                    requestType.orEmpty().contains(word, ignoreCase = true) ||
                                    about.contains(word, ignoreCase = true) // Add about field
                            // Add more fields to search if needed
                        }
                    }
                }
            }

            // Update your UI with the filteredList on the main thread
            withContext(Dispatchers.Main) {
                updateUI(filteredList)
            }
        }
    }

    private fun updateUI(filteredList: List<CombinedItem>) {
        // Update your UI with the filtered list, e.g., notify RecyclerView adapter
        adapter.submitList(filteredList)
    }
}
