package com.gna.campuscompanion.data.models

import com.google.firebase.firestore.IgnoreExtraProperties

@IgnoreExtraProperties
data class LostFoundItem(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val type: String = "lost", // "lost" or "found"
    val category: String = "Electronics",
    val location: String = "Central Library 2nd Floor",
    val dateReported: String = "",
    val imageBase64: String = "",
    val reportedByUserId: String = "",
    val reporterName: String = "",
    val status: String = "open", // "open" or "resolved"
    val createdAt: Long = System.currentTimeMillis()
)
