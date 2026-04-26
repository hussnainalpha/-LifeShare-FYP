package com.example.lifeshare.dataclass


data class UserDonationRequestItem(

    val userId: String?,
    val images : String,
    val name: String,
    val phone: String,
    val city : String,
    val location: String,
    val donationType: String,
    val about: String,
    val formType: String,
    val formId: String = "",
    var live: String = ""


    // Add this field to indicate the form type
)
{
    // Add a no-argument constructor
    constructor() : this(null, "", "", "", "", "", "","","","")
}