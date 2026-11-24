package com.gna.campuscompanion.data.repositories

import com.gna.campuscompanion.data.models.CampusLocation
import com.gna.campuscompanion.data.sample.GnaSampleData
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class CampusLocationsRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    suspend fun getLocations(): Result<List<CampusLocation>> {
        return try {
            val snapshot = firestore.collection("campusLocations").get().await()
            if (!snapshot.isEmpty) {
                Result.success(snapshot.toObjects(CampusLocation::class.java))
            } else {
                Result.success(GnaSampleData.getSampleLocations())
            }
        } catch (e: Exception) {
            Result.success(GnaSampleData.getSampleLocations())
        }
    }
}
