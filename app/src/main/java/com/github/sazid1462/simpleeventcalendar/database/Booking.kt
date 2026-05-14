package com.github.sazid1462.simpleeventcalendar.database

data class Booking(
    val id: String = "",
    val name: String = "",
    val contact: String = "",
    val purpose: String = "",
    val date: String = "", // Format: YYYY-MM-DD
    val status: String = "pending"
)
