package com.example.lifeshare.dataclass

data class ModelUsers(var id: String? = null) {
    // No-arg constructor needed for Firebase
    constructor() : this(null)
}