package com.gna.campuscompanion.data.models

import com.google.firebase.firestore.IgnoreExtraProperties

@IgnoreExtraProperties
data class Event(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "Technical", // Technical, Cultural, Sports, Workshop
    val venue: String = "GNA Main Auditorium",
    val eventDate: String = "2026-12-05",
    val startTime: String = "10:00 AM",
    val endTime: String = "04:30 PM",
    val capacity: Int = 100,
    val registeredCount: Int = 0,
    val bannerImageUrl: String = "",
    val organizerName: String = "Faculty of Computational Science",
    val status: String = "Open" // Open, Closed, Completed
)
