package com.example.lifeshare.dataclass

data class ProfileData(
    val profileImage: String,
    val name: String,
    val donorOrSeeker: String?,
    val phone: String,
    val location: String, // Assuming you meant "requestType" instead of "donationType" for the profile
    val about: String,
    val userId: String?
)
{
    // Add a no-argument constructor
    constructor() : this("", "","", "", "", "",null)
}
