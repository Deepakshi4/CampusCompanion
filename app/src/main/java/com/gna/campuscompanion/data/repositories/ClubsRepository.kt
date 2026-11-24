

package com.gna.campuscompanion.data.repositories

import com.gna.campuscompanion.data.models.Club
import com.gna.campuscompanion.data.sample.GnaSampleData
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class ClubsRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    suspend fun getClubs(): Result<List<Club>> {
        return try {
            val snapshot = firestore.collection("clubs").get().await()
            if (!snapshot.isEmpty) {
                Result.success(snapshot.toObjects(Club::class.java))
            } else {
                Result.success(GnaSampleData.getSampleClubs())
            }
        } catch (e: Exception) {
            Result.success(GnaSampleData.getSampleClubs())
        }
    }
}
