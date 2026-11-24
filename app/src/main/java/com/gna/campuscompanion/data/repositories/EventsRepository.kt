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

    suspend fun getEvents(): Result<List<Event>> {
        return try {
            val snapshot = firestore.collection("events").get().await()
            if (!snapshot.isEmpty) {
                Result.success(snapshot.toObjects(Event::class.java))
            } else {
                Result.success(GnaSampleData.getSampleEvents())
            }
        } catch (e: Exception) {
            Result.success(GnaSampleData.getSampleEvents())
        }
    }

    suspend fun isUserRegistered(eventId: String, userId: String): Boolean {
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
                if (eventSnapshot.exists()) {
                    val currentCount = eventSnapshot.getLong("registeredCount") ?: 0L
                    val capacity = eventSnapshot.getLong("capacity") ?: 100L

                    if (currentCount >= capacity) {
                        throw IllegalStateException("Event is already full.")
                    }

                    val regSnapshot = transaction.get(regRef)
                    if (regSnapshot.exists()) {
                        throw IllegalStateException("You are already registered for this event.")
                    }

                    // Increment registered count
                    transaction.update(eventRef, "registeredCount", FieldValue.increment(1))
                }

                // Create registration ticket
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
                if (regSnapshot.exists()) {
                    transaction.delete(regRef)
                    transaction.update(eventRef, "registeredCount", FieldValue.increment(-1))
                }
            }.await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getMyRegistrations(userId: String): Result<List<EventRegistration>> {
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
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
