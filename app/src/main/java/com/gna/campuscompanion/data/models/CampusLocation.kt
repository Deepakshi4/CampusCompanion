package com.gna.campuscompanion.data.models

import com.google.firebase.firestore.IgnoreExtraProperties

@IgnoreExtraProperties
data class CampusLocation(
    val id: String = "",
    val name: String = "",
    val category: String = "Academic", // Academic, Lab, Library, Canteen, Admin, Sports, Medical
    val block: String = "",
    val floorInfo: String = "",
    val latitude: Double = 31.2232,
    val longitude: Double = 75.7672,
    val description: String = "",
    val operatingHours: String = "09:00 AM - 05:00 PM"
)
