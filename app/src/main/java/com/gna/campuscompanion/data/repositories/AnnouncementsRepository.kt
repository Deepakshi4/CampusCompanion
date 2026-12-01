package com.gna.campuscompanion.data.repositories

import com.gna.campuscompanion.data.models.Announcement
import com.gna.campuscompanion.data.sample.GnaSampleData
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

class AnnouncementsRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    companion object {
        private val localFallback = GnaSampleData.getSampleAnnouncements().toMutableList()
        private var hasBeenModified = false
    }

    suspend fun getAnnouncements(): Result<List<Announcement>> {
        return try {
            val snapshot = firestore.collection("announcements")
                .orderBy("publishedAt", Query.Direction.DESCENDING)
                .get()
                .await()

            if (!snapshot.isEmpty) {
                val list = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(Announcement::class.java)?.let {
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

    suspend fun createAnnouncement(announcement: Announcement): Result<Unit> {
        return try {
            val docRef = if (announcement.id.isNotEmpty()) {
                firestore.collection("announcements").document(announcement.id)
            } else {
                firestore.collection("announcements").document()
            }
            val finalAnnc = announcement.copy(id = docRef.id)
            docRef.set(finalAnnc).await()
            hasBeenModified = true
            localFallback.removeAll { it.id == finalAnnc.id }
            localFallback.add(0, finalAnnc)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteAnnouncement(id: String): Result<Unit> {
        if (id.isBlank()) return Result.failure(IllegalArgumentException("Invalid announcement ID"))
        return try {
            firestore.collection("announcements").document(id).delete().await()
            // Mark seed marker so deleted sample notices do not resurrect if the last item was removed
            try {
                firestore.collection("app_meta").document("seed_v1")
                    .set(mapOf("seededAt" to System.currentTimeMillis()))
                    .await()
            } catch (_: Exception) {
                // Ignore if marker write isn't permitted; local flag still prevents resurrection in-session
            }
            hasBeenModified = true
            localFallback.removeAll { it.id == id }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
