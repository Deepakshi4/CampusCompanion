package com.gna.campuscompanion.data.sample

import com.gna.campuscompanion.data.local.SessionManager
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DataSeeder(
    private val sessionManager: SessionManager,
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    suspend fun seedInitialDataIfNeeded() = withContext(Dispatchers.IO) {
        if (sessionManager.isDataSeeded()) return@withContext

        try {
            val batch = firestore.batch()

            // 1. Announcements
            GnaSampleData.getSampleAnnouncements().forEach { annc ->
                val ref = firestore.collection("announcements").document(annc.id)
                batch.set(ref, annc)
            }

            // 2. Events
            GnaSampleData.getSampleEvents().forEach { event ->
                val ref = firestore.collection("events").document(event.id)
                batch.set(ref, event)
            }

            // 3. Clubs
            GnaSampleData.getSampleClubs().forEach { club ->
                val ref = firestore.collection("clubs").document(club.id)
                batch.set(ref, club)
            }

            // 4. Locations
            GnaSampleData.getSampleLocations().forEach { loc ->
                val ref = firestore.collection("campusLocations").document(loc.id)
                batch.set(ref, loc)
            }

            // 5. Emergency Contacts
            GnaSampleData.getSampleEmergencyContacts().forEach { emrg ->
                val ref = firestore.collection("emergencyContacts").document(emrg.id)
                batch.set(ref, emrg)
            }

            // 6. Academic Resources
            GnaSampleData.getSampleAcademicResources().forEach { res ->
                val ref = firestore.collection("resources").document(res.id)
                batch.set(ref, res)
            }

            batch.commit()
            sessionManager.setDataSeeded(true)
        } catch (e: Exception) {
            // If offline or permission denied, continue gracefully with in-memory sample data
        }
    }
}
