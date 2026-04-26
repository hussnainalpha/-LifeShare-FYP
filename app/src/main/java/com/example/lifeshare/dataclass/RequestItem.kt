package com.example.lifeshare.dataclass

data class RequestItem(
    var formId: String = "",
    val images : String,
    val name: String,
    val phone: String,
    val city : String,
    val location: String,
    val donationType: String,
    val about: String,
    val formType: String,// Add this field to indicate the form type
    val gender: String,
    val userId: String?,
    val live : String


) {
    // Add a no-argument constructor
    constructor(): this("","","","","","","","","","",null,"")
}
