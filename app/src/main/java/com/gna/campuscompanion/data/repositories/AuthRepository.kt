package com.gna.campuscompanion.data.repositories

import com.gna.campuscompanion.data.local.SessionManager
import com.gna.campuscompanion.data.models.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val sessionManager: SessionManager,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    suspend fun registerUser(
        fullName: String,
        email: String,
        rollNumber: String,
        department: String,
        semester: String,
        password: String
    ): Result<User> {
        return try {
            val authResult = auth.createUserWithEmailAndPassword(email, password).await()
            val uid = authResult.user?.uid ?: throw IllegalStateException("Firebase UID generation failed")

            val user = User(
                uid = uid,
                email = email,
                fullName = fullName,
                role = "student",
                department = department,
                semester = semester,
                rollNumber = rollNumber,
                createdAt = System.currentTimeMillis()
            )

            // Save to Firestore
            firestore.collection("users").document(uid).set(user).await()

            // Save locally
            sessionManager.saveUserSession(user)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginUser(email: String, password: String): Result<User> {
        return try {
            val authResult = auth.signInWithEmailAndPassword(email, password).await()
            val uid = authResult.user?.uid ?: throw IllegalStateException("User not found")

            // Retrieve role & details from Firestore
            val doc = firestore.collection("users").document(uid).get().await()
            val user = if (doc.exists()) {
                doc.toObject(User::class.java) ?: User(uid = uid, email = email, role = "student")
            } else {
                // If user document doesn't exist, create student fallback
                val fallback = User(uid = uid, email = email, fullName = email.substringBefore("@"), role = "student")
                firestore.collection("users").document(uid).set(fallback).await()
                fallback
            }

            sessionManager.saveUserSession(user)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> {
        return try {
            auth.sendPasswordResetEmail(email).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getCurrentUser(): User {
        return sessionManager.getUser()
    }

    fun isUserLoggedIn(): Boolean {
        return sessionManager.isLoggedIn() && auth.currentUser != null
    }

    fun logout() {
        auth.signOut()
        sessionManager.clearSession()
    }
}
