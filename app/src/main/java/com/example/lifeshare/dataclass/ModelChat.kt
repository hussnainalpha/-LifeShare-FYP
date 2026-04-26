package com.example.lifeshare.dataclass

data class ModelChat(

    var message: String? = null,
    var receiver: String? = null,
    var sender: String? = null,
    var type: String? = null,
    var timestamp: String? = null,
    var dilihat: Boolean = false
) {
    // No-arg constructor needed for Firebase
    constructor() : this(null, null, null, null, null, false)
}