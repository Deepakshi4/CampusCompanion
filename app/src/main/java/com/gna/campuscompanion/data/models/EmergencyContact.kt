package com.gna.campuscompanion.data.models

import com.google.firebase.firestore.IgnoreExtraProperties

@IgnoreExtraProperties
data class EmergencyContact(
    val id: String = "",
    val title: String = "",
    val category: String = "Security", // Security, Medical, Anti-Ragging, Admin, Hostel
    val phoneNumber: String = "",
    val alternateNumber: String = "",
    val location: String = "Main Gate Security Cabin",
    val availability: String = "24x7 Hours",
    val priorityOrder: Int = 1
)
