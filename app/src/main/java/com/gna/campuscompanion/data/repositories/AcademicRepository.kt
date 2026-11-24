package com.gna.campuscompanion.data.repositories

import com.gna.campuscompanion.data.models.AcademicResource
import com.gna.campuscompanion.data.sample.GnaSampleData
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AcademicRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    suspend fun getResources(): Result<List<AcademicResource>> {
        return try {
            val snapshot = firestore.collection("resources").get().await()
            if (!snapshot.isEmpty) {
                Result.success(snapshot.toObjects(AcademicResource::class.java))
            } else {
                Result.success(GnaSampleData.getSampleAcademicResources())
            }
        } catch (e: Exception) {
            Result.success(GnaSampleData.getSampleAcademicResources())
        }
    }

    suspend fun uploadResource(resource: AcademicResource): Result<Unit> {
        return try {
            val docRef = if (resource.id.isNotEmpty()) {
                firestore.collection("resources").document(resource.id)
            } else {
                firestore.collection("resources").document()
            }
            val finalRes = resource.copy(id = docRef.id)
            docRef.set(finalRes).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
