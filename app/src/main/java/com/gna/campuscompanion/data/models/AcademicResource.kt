package com.gna.campuscompanion.data.models

import com.google.firebase.firestore.IgnoreExtraProperties

@IgnoreExtraProperties
data class AcademicResource(
    val id: String = "",
    val title: String = "",
    val course: String = "MCA",
    val semester: Int = 3,
    val subject: String = "Distributed Systems",
    val fileUrl: String = "",
    val fileType: String = "PDF",
    val fileSize: String = "2.4 MB",
    val uploadedByName: String = "Faculty of Computational Science",
    val uploadedAt: Long = System.currentTimeMillis()
)
