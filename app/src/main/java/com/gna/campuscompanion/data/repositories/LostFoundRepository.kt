package com.gna.campuscompanion.data.repositories

import com.gna.campuscompanion.data.models.LostFoundItem
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

class LostFoundRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    companion object {
        private val localFallback = mutableListOf(
            LostFoundItem(
                id = "lf_01",
                title = "Blue Scientific Calculator (Casio fx-991EX)",
                description = "Left on bench near CS Lab 2 during 4th period practicals.",
                type = "lost",
                category = "Electronics",
                location = "FCS Block 2nd Floor, Room 204",
                dateReported = "Nov 24, 2026",
                reporterName = "Rohan Sharma",
                status = "open"
            ),
            LostFoundItem(
                id = "lf_02",
                title = "GNA University Student ID Card",
                description = "Found near Central Library entrance revolving door.",
                type = "found",
                category = "Documents",
                location = "Central Library Entrance",
                dateReported = "Nov 23, 2026",
                reporterName = "Amanpreet Singh",
                status = "open"
            )
        )
    }

    suspend fun getItems(): Result<List<LostFoundItem>> {
        return try {
            val snapshot = firestore.collection("lostAndFound")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
            if (!snapshot.isEmpty) {
                val list = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(LostFoundItem::class.java)?.let {
                        if (it.id.isEmpty()) it.copy(id = doc.id) else it
                    }
                }
                Result.success(list)
            } else {
                Result.success(localFallback.toList())
            }
        } catch (e: Exception) {
            Result.success(localFallback.toList())
        }
    }

    suspend fun reportItem(item: LostFoundItem): Result<Unit> {
        return try {
            val docRef = if (item.id.isNotEmpty()) {
                firestore.collection("lostAndFound").document(item.id)
            } else {
                firestore.collection("lostAndFound").document()
            }
            val finalItem = item.copy(id = docRef.id)
            docRef.set(finalItem).await()
            localFallback.removeAll { it.id == finalItem.id }
            localFallback.add(0, finalItem)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun markResolved(itemId: String): Result<Unit> {
        if (itemId.isBlank()) return Result.failure(IllegalArgumentException("Invalid item ID"))
        return try {
            val docRef = firestore.collection("lostAndFound").document(itemId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update("status", "resolved").await()
            } else {
                val base = localFallback.find { it.id == itemId } ?: LostFoundItem(id = itemId)
                docRef.set(base.copy(id = itemId, status = "resolved")).await()
            }

            localFallback.find { it.id == itemId }?.let {
                val index = localFallback.indexOf(it)
                localFallback[index] = it.copy(status = "resolved")
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
