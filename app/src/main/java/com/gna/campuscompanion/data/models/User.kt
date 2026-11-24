package com.gna.campuscompanion.data.models

import com.google.firebase.firestore.IgnoreExtraProperties

@IgnoreExtraProperties
data class User(
    val uid: String = "",
    val email: String = "",
    val fullName: String = "",
    val role: String = "student", // "student" or "admin"
    val department: String = "Faculty of Computational Science",
    val semester: String = "MCA 3rd Sem",
    val rollNumber: String = "",
    val phone: String = "",
    val profileImageBase64: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
