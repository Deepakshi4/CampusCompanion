package com.gna.campuscompanion.data.models

import com.google.firebase.firestore.IgnoreExtraProperties

@IgnoreExtraProperties
data class Announcement(
    val id: String = "",
    val title: String = "",
    val content: String = "",
    val category: String = "General", // Academic, Examination, Placement, Events, Urgent
    val isUrgent: Boolean = false,
    val authorName: String = "GNA Administration",
    val publishedAt: Long = System.currentTimeMillis(),
    val attachmentUrl: String = ""
)
