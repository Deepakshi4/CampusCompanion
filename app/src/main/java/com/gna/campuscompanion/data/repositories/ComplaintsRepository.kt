package com.gna.campuscompanion.data.repositories

import com.gna.campuscompanion.data.models.Complaint
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

class ComplaintsRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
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

    suspend fun getComplaintsForUser(userId: String): Result<List<Complaint>> {
        return try {
            val snapshot = firestore.collection("complaints")
                .whereEqualTo("userId", userId)
                .get()
                .await()
            if (!snapshot.isEmpty) {
                Result.success(snapshot.toObjects(Complaint::class.java))
            } else {
                Result.success(localFallback.filter { it.userId == userId || it.userId == "user_default" })
            }
        } catch (e: Exception) {
            Result.success(localFallback)
        }
    }

    suspend fun getAllComplaints(): Result<List<Complaint>> {
        return try {
            val snapshot = firestore.collection("complaints")
                .orderBy("submittedAt", Query.Direction.DESCENDING)
                .get()
                .await()
            if (!snapshot.isEmpty) {
                Result.success(snapshot.toObjects(Complaint::class.java))
            } else {
                Result.success(localFallback)
            }
        } catch (e: Exception) {
            Result.success(localFallback)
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
            localFallback.add(0, finalComplaint)
            Result.success(Unit)
        } catch (e: Exception) {
            localFallback.add(0, complaint)
            Result.success(Unit)
        }
    }

    suspend fun updateComplaintStatus(
        complaintId: String,
        status: String,
        adminRemarks: String
    ): Result<Unit> {
        return try {
            val updates = mapOf(
                "status" to status,
                "adminRemarks" to adminRemarks,
                "resolvedAt" to if (status == "resolved" || status == "rejected") System.currentTimeMillis() else 0L
            )
            firestore.collection("complaints").document(complaintId).update(updates).await()

            localFallback.find { it.id == complaintId }?.let {
                val index = localFallback.indexOf(it)
                localFallback[index] = it.copy(status = status, adminRemarks = adminRemarks)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
