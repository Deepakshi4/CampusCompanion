package com.gna.campuscompanion.data.repositories

import com.gna.campuscompanion.data.models.AcademicResource
import com.gna.campuscompanion.data.sample.GnaSampleData
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AcademicRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    companion object {
        private val localFallback = GnaSampleData.getSampleAcademicResources().toMutableList()
        private var hasBeenModified = false
    }

    suspend fun getResources(): Result<List<AcademicResource>> {
        return try {
            val snapshot = firestore.collection("resources").get().await()
            if (!snapshot.isEmpty) {
                val list = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(AcademicResource::class.java)?.let {
                        if (it.id.isEmpty()) it.copy(id = doc.id) else it
                    }
                }
                Result.success(list)
            } else {
                val alreadySeeded = try {
                    firestore.collection("app_meta").document("seed_v1").get().await().exists()
                } catch (_: Exception) {
                    false
                }
                if (hasBeenModified || alreadySeeded) {
                    Result.success(emptyList())
                } else {
                    Result.success(localFallback.toList())
                }
            }
        } catch (e: Exception) {
            Result.success(localFallback.toList())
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
            hasBeenModified = true
            localFallback.removeAll { it.id == finalRes.id }
            localFallback.add(0, finalRes)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteResource(id: String): Result<Unit> {
        if (id.isBlank()) return Result.failure(IllegalArgumentException("Invalid resource ID"))
        return try {
            firestore.collection("resources").document(id).delete().await()
            try {
                firestore.collection("app_meta").document("seed_v1")
                    .set(mapOf("seededAt" to System.currentTimeMillis()))
                    .await()
            } catch (_: Exception) {
            }
            hasBeenModified = true
            localFallback.removeAll { it.id == id }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
