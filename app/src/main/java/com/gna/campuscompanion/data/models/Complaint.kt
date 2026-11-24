package com.gna.campuscompanion.data.models

import com.google.firebase.firestore.IgnoreExtraProperties

@IgnoreExtraProperties
data class Complaint(
    val id: String = "",
    val trackingId: String = "",
    val userId: String = "",
    val studentName: String = "",
    val studentDepartment: String = "",
    val category: String = "Laboratory", // Infrastructure, Academic, Laboratory, Hostel, Canteen, Cleanliness
    val description: String = "",
    val location: String = "",
    val imageBase64: String = "",
    val status: String = "submitted", // submitted, under_review, in_progress, resolved, rejected
    val adminRemarks: String = "",
    val submittedAt: Long = System.currentTimeMillis(),
    val resolvedAt: Long = 0L
)
