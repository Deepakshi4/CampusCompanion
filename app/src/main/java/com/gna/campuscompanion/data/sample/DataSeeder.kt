package com.gna.campuscompanion.data.sample

import com.gna.campuscompanion.data.local.SessionManager
import com.gna.campuscompanion.data.models.Complaint
import com.gna.campuscompanion.data.models.LostFoundItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class DataSeeder(
    private val sessionManager: SessionManager,
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    suspend fun seedInitialDataIfNeeded() = withContext(Dispatchers.IO) {
        if (sessionManager.isDataSeeded()) return@withContext
        // Firestore rules require an authenticated user; wait until signed in.
        if (auth.currentUser == null) return@withContext

        try {
            val seedMarker = firestore.collection("app_meta").document("seed_v1")
            if (seedMarker.get().await().exists()) {
                sessionManager.setDataSeeded(true)
                return@withContext
            }

            val batch = firestore.batch()

            // 1. Announcements (only if collection is currently empty)
            if (firestore.collection("announcements").limit(1).get().await().isEmpty) {
                GnaSampleData.getSampleAnnouncements().forEach { annc ->
                    batch.set(firestore.collection("announcements").document(annc.id), annc)
                }
            }

            // 2. Events
            if (firestore.collection("events").limit(1).get().await().isEmpty) {
                GnaSampleData.getSampleEvents().forEach { event ->
                    batch.set(firestore.collection("events").document(event.id), event)
                }
            }

            // 3. Clubs
            if (firestore.collection("clubs").limit(1).get().await().isEmpty) {
                GnaSampleData.getSampleClubs().forEach { club ->
                    batch.set(firestore.collection("clubs").document(club.id), club)
                }
            }

            // 4. Locations
            if (firestore.collection("campusLocations").limit(1).get().await().isEmpty) {
                GnaSampleData.getSampleLocations().forEach { loc ->
                    batch.set(firestore.collection("campusLocations").document(loc.id), loc)
                }
            }

            // 5. Emergency Contacts
            if (firestore.collection("emergencyContacts").limit(1).get().await().isEmpty) {
                GnaSampleData.getSampleEmergencyContacts().forEach { emrg ->
                    batch.set(firestore.collection("emergencyContacts").document(emrg.id), emrg)
                }
            }

            // 6. Academic Resources
            if (firestore.collection("resources").limit(1).get().await().isEmpty) {
                GnaSampleData.getSampleAcademicResources().forEach { res ->
                    batch.set(firestore.collection("resources").document(res.id), res)
                }
            }

            // 7. Sample Grievance Ticket
            if (firestore.collection("complaints").limit(1).get().await().isEmpty) {
                val sampleComplaint = Complaint(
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
                batch.set(firestore.collection("complaints").document(sampleComplaint.id), sampleComplaint)
            }

            // 8. Sample Lost & Found
            if (firestore.collection("lostAndFound").limit(1).get().await().isEmpty) {
                val sampleItems = listOf(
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
                sampleItems.forEach { item ->
                    batch.set(firestore.collection("lostAndFound").document(item.id), item)
                }
            }

            batch.set(seedMarker, mapOf("seededAt" to System.currentTimeMillis()))
            batch.commit().await()
            sessionManager.setDataSeeded(true)
        } catch (e: Exception) {
            // Do not mark seeded if Firestore rejected the batch; retry on next launch.
        }
    }
}
