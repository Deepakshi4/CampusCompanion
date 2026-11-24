package com.gna.campuscompanion.data.repositories

import com.gna.campuscompanion.data.models.Announcement
import com.gna.campuscompanion.data.sample.GnaSampleData
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

class AnnouncementsRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    suspend fun getAnnouncements(): Result<List<Announcement>> {
        return try {
            val snapshot = firestore.collection("announcements")
                .orderBy("publishedAt", Query.Direction.DESCENDING)
                .get()
                .await()

            if (!snapshot.isEmpty) {
                val list = snapshot.toObjects(Announcement::class.java)
                Result.success(list)
            } else {
                // If Firestore collection is empty, return GNA sample data
                Result.success(GnaSampleData.getSampleAnnouncements())
            }
        } catch (e: Exception) {
            // Fallback gracefully on network / security rules exception
            Result.success(GnaSampleData.getSampleAnnouncements())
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
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteAnnouncement(id: String): Result<Unit> {
        return try {
            firestore.collection("announcements").document(id).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
