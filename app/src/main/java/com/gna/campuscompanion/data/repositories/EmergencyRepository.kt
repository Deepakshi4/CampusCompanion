package com.gna.campuscompanion.data.repositories

import com.gna.campuscompanion.data.models.EmergencyContact
import com.gna.campuscompanion.data.sample.GnaSampleData
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class EmergencyRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    suspend fun getEmergencyContacts(): Result<List<EmergencyContact>> {
        return try {
            val snapshot = firestore.collection("emergencyContacts").get().await()
            if (!snapshot.isEmpty) {
                Result.success(snapshot.toObjects(EmergencyContact::class.java))
            } else {
                Result.success(GnaSampleData.getSampleEmergencyContacts())
            }
        } catch (e: Exception) {
            Result.success(GnaSampleData.getSampleEmergencyContacts())
        }
    }
}
