package com.gna.campuscompanion.data.models

import com.google.firebase.firestore.IgnoreExtraProperties

@IgnoreExtraProperties
data class EventRegistration(
    val id: String = "", // composite: {eventId}_{userId}
    val eventId: String = "",
    val eventTitle: String = "",
    val eventDate: String = "",
    val eventVenue: String = "",
    val userId: String = "",
    val studentName: String = "",
    val studentRollNo: String = "",
    val studentEmail: String = "",
    val registeredAt: Long = System.currentTimeMillis(),
    val status: String = "Confirmed"
)
