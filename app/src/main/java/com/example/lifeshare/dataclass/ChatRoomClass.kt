package com.example.lifeshare.dataclass

data class ChatRoomClass(
    var id: String? = null,
    var name: String? = null,
    var email: String? = null,
    var status: String? = null,
    var image: String? = null,
    var phone: String? = null,
    val senderID: String? = null,
    val senderName: String? = null,
    val senderImage: String? = null,
    val MessageText: String? = null,
    val receiverID: String? = null,
    val Recieverid: String? = null,
    val Recievername: String? = null,
    val receiverMessage: String? = null,
    val Recieverimage: String? = null,
    val Date: String? = null,
    val Time: String? = null
) {
    // No-argument constructor for Firebase
    constructor() : this("", "", "","", "", "", "", "", "", "", "", "", "", "", "", "", "" )
}
