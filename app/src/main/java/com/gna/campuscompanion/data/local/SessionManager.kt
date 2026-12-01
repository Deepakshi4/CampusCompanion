package com.gna.campuscompanion.data.local

import android.content.Context
import android.content.SharedPreferences
import com.gna.campuscompanion.data.models.User

class SessionManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("gna_campus_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_UID = "uid"
        private const val KEY_EMAIL = "email"
        private const val KEY_NAME = "full_name"
        private const val KEY_ROLE = "role"
        private const val KEY_DEPT = "department"
        private const val KEY_SEM = "semester"
        private const val KEY_ROLL = "roll_number"
        private const val KEY_PHONE = "phone"
        private const val KEY_DATA_SEEDED = "data_seeded_v2"
    }

    fun saveUserSession(user: User) {
        prefs.edit().apply {
            putBoolean(KEY_IS_LOGGED_IN, true)
            putString(KEY_UID, user.uid)
            putString(KEY_EMAIL, user.email)
            putString(KEY_NAME, user.fullName)
            putString(KEY_ROLE, user.role)
            putString(KEY_DEPT, user.department)
            putString(KEY_SEM, user.semester)
            putString(KEY_ROLL, user.rollNumber)
            putString(KEY_PHONE, user.phone)
            apply()
        }
    }

    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_IS_LOGGED_IN, false)

    fun getUser(): User {
        return User(
            uid = prefs.getString(KEY_UID, "") ?: "",
            email = prefs.getString(KEY_EMAIL, "") ?: "",
            fullName = prefs.getString(KEY_NAME, "GNA Student") ?: "GNA Student",
            role = prefs.getString(KEY_ROLE, "student") ?: "student",
            department = prefs.getString(KEY_DEPT, "Faculty of Computational Science") ?: "Faculty of Computational Science",
            semester = prefs.getString(KEY_SEM, "MCA 3rd Sem") ?: "MCA 3rd Sem",
            rollNumber = prefs.getString(KEY_ROLL, "") ?: "",
            phone = prefs.getString(KEY_PHONE, "") ?: ""
        )
    }

    fun getUserRole(): String = prefs.getString(KEY_ROLE, "student") ?: "student"

    fun clearSession() {
        val wasSeeded = isDataSeeded()
        prefs.edit().clear().apply()
        setDataSeeded(wasSeeded)
    }

    fun isDataSeeded(): Boolean = prefs.getBoolean(KEY_DATA_SEEDED, false)

    fun setDataSeeded(seeded: Boolean) {
        prefs.edit().putBoolean(KEY_DATA_SEEDED, seeded).apply()
    }
}
