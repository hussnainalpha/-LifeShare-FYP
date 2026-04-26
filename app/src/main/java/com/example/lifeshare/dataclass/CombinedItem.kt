package com.example.lifeshare.dataclass

data class CombinedItem(
    val images: String,
    val name: String,
    val phone: String,
    val city: String,
    val location: String,
    val donationType: String? = null,
    val requestType: String? = null,
    val about: String,
    val formType: String,
    val userId: String?,
    var itemType: ItemType,
    val gender: String,
    val live : String


) {
    enum class ItemType {
        DONATION,
        REQUEST
    }
}
