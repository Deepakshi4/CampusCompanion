package com.gna.campuscompanion.data.repositories

import com.gna.campuscompanion.data.models.Event
import com.gna.campuscompanion.data.models.EventRegistration
import com.gna.campuscompanion.data.models.User
import com.gna.campuscompanion.data.sample.GnaSampleData
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class EventsRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    companion object {
        private val localFallback = GnaSampleData.getSampleEvents().toMutableList()
        private var hasBeenModified = false
    }

    suspend fun getEvents(): Result<List<Event>> {
        return try {
            val snapshot = firestore.collection("events").get().await()
            if (!snapshot.isEmpty) {
                val list = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(Event::class.java)?.let {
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

    suspend fun isUserRegistered(eventId: String, userId: String): Boolean {
        if (eventId.isBlank() || userId.isBlank()) return false
        return try {
            val regId = "${eventId}_${userId}"
            val doc = firestore.collection("eventRegistrations").document(regId).get().await()
            doc.exists()
        } catch (e: Exception) {
            false
        }
    }

    suspend fun registerForEvent(event: Event, user: User): Result<Unit> {
        val regId = "${event.id}_${user.uid}"
        val eventRef = firestore.collection("events").document(event.id)
        val regRef = firestore.collection("eventRegistrations").document(regId)

        return try {
            firestore.runTransaction { transaction ->
                val eventSnapshot = transaction.get(eventRef)
                val regSnapshot = transaction.get(regRef)
                if (regSnapshot.exists()) {
                    throw IllegalStateException("You are already registered for this event.")
                }

                if (eventSnapshot.exists()) {
                    val currentCount = eventSnapshot.getLong("registeredCount") ?: 0L
                    val capacity = eventSnapshot.getLong("capacity") ?: 100L
                    if (currentCount >= capacity) {
                        throw IllegalStateException("Event is already full.")
                    }
                    transaction.update(eventRef, "registeredCount", FieldValue.increment(1))
                } else {
                    // Persist sample event to Firestore so capacity/cancellation stay consistent
                    transaction.set(eventRef, event.copy(registeredCount = event.registeredCount + 1))
                }

                val registration = EventRegistration(
                    id = regId,
                    eventId = event.id,
                    eventTitle = event.title,
                    eventDate = event.eventDate,
                    eventVenue = event.venue,
                    userId = user.uid,
                    studentName = user.fullName,
                    studentRollNo = user.rollNumber,
                    studentEmail = user.email,
                    registeredAt = System.currentTimeMillis(),
                    status = "Confirmed"
                )
                transaction.set(regRef, registration)
            }.await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun cancelRegistration(eventId: String, userId: String): Result<Unit> {
        val regId = "${eventId}_${userId}"
        val eventRef = firestore.collection("events").document(eventId)
        val regRef = firestore.collection("eventRegistrations").document(regId)

        return try {
            firestore.runTransaction { transaction ->
                val regSnapshot = transaction.get(regRef)
                val eventSnapshot = transaction.get(eventRef)
                if (regSnapshot.exists()) {
                    transaction.delete(regRef)
                    if (eventSnapshot.exists()) {
                        val currentCount = eventSnapshot.getLong("registeredCount") ?: 0L
                        if (currentCount > 0) {
                            transaction.update(eventRef, "registeredCount", FieldValue.increment(-1))
                        }
                    }
                }
            }.await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getMyRegistrations(userId: String): Result<List<EventRegistration>> {
        if (userId.isBlank()) return Result.success(emptyList())
        return try {
            val snapshot = firestore.collection("eventRegistrations")
                .whereEqualTo("userId", userId)
                .get()
                .await()
            Result.success(snapshot.toObjects(EventRegistration::class.java))
        } catch (e: Exception) {
            Result.success(emptyList())
        }
    }

    suspend fun createEvent(event: Event): Result<Unit> {
        return try {
            val docRef = if (event.id.isNotEmpty()) {
                firestore.collection("events").document(event.id)
            } else {
                firestore.collection("events").document()
            }
            val finalEvent = event.copy(id = docRef.id)
            docRef.set(finalEvent).await()
            hasBeenModified = true
            localFallback.removeAll { it.id == finalEvent.id }
            localFallback.add(0, finalEvent)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteEvent(id: String): Result<Unit> {
        if (id.isBlank()) return Result.failure(IllegalArgumentException("Invalid event ID"))
        return try {
            firestore.collection("events").document(id).delete().await()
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
