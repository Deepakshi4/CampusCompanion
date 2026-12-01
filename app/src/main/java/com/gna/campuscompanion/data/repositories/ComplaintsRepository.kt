package com.gna.campuscompanion.data.repositories

import com.gna.campuscompanion.data.models.Complaint
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

class ComplaintsRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    companion object {
        private val localFallback = mutableListOf(
            Complaint(
                id = "grv_01",
                trackingId = "GRV-2026-1042",
                userId = "user_default",
                studentName = "Rohan Sharma",
                studentDepartment = "Faculty of Computational Science",
                category = "Laboratory",
                description = "Computer 14 in CS Lab 3 has a faulty network cable connector and loose power plug.",
                location = "FCS Block, CS Lab 3",
                status = "in_progress",
                adminRemarks = "System Administrator assigned to inspect and replace LAN socket on Tuesday.",
                submittedAt = System.currentTimeMillis() - 86400000L
            )
        )
    }

    suspend fun getComplaintsForUser(userId: String): Result<List<Complaint>> {
        return try {
            val snapshot = firestore.collection("complaints")
                .whereEqualTo("userId", userId)
                .get()
                .await()
            if (!snapshot.isEmpty) {
                val list = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(Complaint::class.java)?.let {
                        if (it.id.isEmpty()) it.copy(id = doc.id) else it
                    }
                }.sortedByDescending { it.submittedAt }
                Result.success(list)
            } else {
                val alreadySeeded = try {
                    firestore.collection("app_meta").document("seed_v1").get().await().exists()
                } catch (_: Exception) {
                    false
                }
                if (alreadySeeded) {
                    // Check if user wants to see sample demo ticket only when no personal tickets exist
                    Result.success(localFallback.filter { it.userId == userId })
                } else {
                    Result.success(localFallback.filter { it.userId == userId || it.userId == "user_default" })
                }
            }
        } catch (e: Exception) {
            Result.success(localFallback.filter { it.userId == userId || it.userId == "user_default" })
        }
    }

    suspend fun getAllComplaints(): Result<List<Complaint>> {
        return try {
            val snapshot = firestore.collection("complaints")
                .orderBy("submittedAt", Query.Direction.DESCENDING)
                .get()
                .await()
            if (!snapshot.isEmpty) {
                val list = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(Complaint::class.java)?.let {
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

    suspend fun submitComplaint(complaint: Complaint): Result<Unit> {
        return try {
            val docRef = if (complaint.id.isNotEmpty()) {
                firestore.collection("complaints").document(complaint.id)
            } else {
                firestore.collection("complaints").document()
            }
            val finalComplaint = complaint.copy(id = docRef.id)
            docRef.set(finalComplaint).await()
            localFallback.removeAll { it.id == finalComplaint.id }
            localFallback.add(0, finalComplaint)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateComplaintStatus(
        complaintId: String,
        status: String,
        adminRemarks: String
    ): Result<Unit> {
        if (complaintId.isBlank()) {
            return Result.failure(IllegalArgumentException("Complaint ID is missing"))
        }
        return try {
            val resolvedAt = if (status == "resolved" || status == "rejected") System.currentTimeMillis() else 0L
            val docRef = firestore.collection("complaints").document(complaintId)
            val existing = docRef.get().await()

            if (existing.exists()) {
                val updates = mapOf(
                    "status" to status,
                    "adminRemarks" to adminRemarks,
                    "resolvedAt" to resolvedAt
                )
                docRef.update(updates).await()
            } else {
                // If updating the sample fallback complaint before it was written to Firestore, persist the full record
                val base = localFallback.find { it.id == complaintId }
                    ?: Complaint(id = complaintId)
                val fullDoc = base.copy(
                    id = complaintId,
                    status = status,
                    adminRemarks = adminRemarks,
                    resolvedAt = resolvedAt
                )
                docRef.set(fullDoc).await()
            }

            localFallback.find { it.id == complaintId }?.let {
                val index = localFallback.indexOf(it)
                localFallback[index] = it.copy(
                    status = status,
                    adminRemarks = adminRemarks,
                    resolvedAt = resolvedAt
                )
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
