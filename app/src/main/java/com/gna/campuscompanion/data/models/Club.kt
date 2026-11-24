package com.gna.campuscompanion.data.models

import com.google.firebase.firestore.IgnoreExtraProperties

@IgnoreExtraProperties
data class Club(
    val id: String = "",
    val name: String = "",
    val category: String = "Technical",
    val description: String = "",
    val logoUrl: String = "",
    val facultyAdvisor: String = "",
    val studentLeadName: String = "",
    val contactEmail: String = "",
    val meetingSchedule: String = "",
    val tags: List<String> = emptyList()
)
