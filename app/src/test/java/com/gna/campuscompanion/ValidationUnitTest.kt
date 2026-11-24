package com.gna.campuscompanion

import com.gna.campuscompanion.data.models.Complaint
import com.gna.campuscompanion.data.models.Event
import com.gna.campuscompanion.data.models.User
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidationUnitTest {

    @Test
    fun userModel_defaultRoleIsStudent() {
        val user = User(uid = "test_123", email = "test@gna.edu.in", fullName = "Test Student")
        assertEquals("student", user.role)
        assertEquals("Faculty of Computational Science", user.department)
        assertEquals("MCA 3rd Sem", user.semester)
    }

    @Test
    fun eventCapacity_checkAvailability() {
        val event = Event(id = "evnt_01", title = "Hackathon", capacity = 100, registeredCount = 80)
        assertTrue(event.registeredCount < event.capacity)

        val fullEvent = event.copy(registeredCount = 100)
        assertFalse(fullEvent.registeredCount < fullEvent.capacity)
    }

    @Test
    fun complaintValidation_descriptionLength() {
        val validComplaint = Complaint(
            trackingId = "GRV-2026-1042",
            description = "Computer 14 network port loose in CS Lab 3"
        )
        assertTrue(validComplaint.description.length >= 10)

        val invalidComplaint = Complaint(
            trackingId = "GRV-2026-1043",
            description = "broken"
        )
        assertFalse(invalidComplaint.description.length >= 10)
    }
}
