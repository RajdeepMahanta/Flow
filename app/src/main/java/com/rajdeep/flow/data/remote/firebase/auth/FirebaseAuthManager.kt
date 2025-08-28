package com.rajdeep.flow.data.remote.firebase.auth

import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * A manager class that encapsulates all interactions with Firebase Authentication.
 * This class provides a clean, coroutine-friendly API for authentication operations.
 *
 * @Inject constructor tells Hilt how to create an instance of this class.
 * @Singleton ensures that there is only one instance of FirebaseAuthManager for the
 * entire application lifecycle.
 */
@Singleton
class FirebaseAuthManager @Inject constructor(
    private val firebaseAuth: FirebaseAuth
) {

    /**
     * Provides a real-time flow of the current FirebaseUser.
     * This Flow will emit a new value whenever the user's authentication state changes
     * (e.g., login, logout). Emits the current user or null if logged out.
     */
    val authState: Flow<FirebaseUser?> = callbackFlow {
        val authStateListener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser).isSuccess
        }
        firebaseAuth.addAuthStateListener(authStateListener)
        awaitClose { firebaseAuth.removeAuthStateListener(authStateListener) }
    }

    /**
     * Registers a new user with an email and password.
     * @param email The user's email.
     * @param password The user's password.
     * @return The resulting FirebaseUser if registration is successful.
     * @throws Exception if the registration fails (e.g., email already in use).
     */
    suspend fun registerWithEmailPassword(email: String, password: String): FirebaseUser? {
        return firebaseAuth.createUserWithEmailAndPassword(email, password).await().user
    }

    /**
     * Signs in a user with an email and password.
     * @param email The user's email.
     * @param password The user's password.
     * @return The resulting FirebaseUser if login is successful.
     * @throws Exception if the login fails (e.g., wrong password).
     */
    suspend fun signInWithEmailPassword(email: String, password: String): FirebaseUser? {
        return firebaseAuth.signInWithEmailAndPassword(email, password).await().user
    }

    /**
     * Signs in a user using a third-party credential (e.g., Google, Facebook).
     * @param credential The AuthCredential from a third-party provider.
     * @return The resulting FirebaseUser if login is successful.
     * @throws Exception if the login fails.
     */
    suspend fun signInWithCredential(credential: AuthCredential): FirebaseUser? {
        return firebaseAuth.signInWithCredential(credential).await().user
    }

    /**
     * Signs out the currently authenticated user.
     */
    fun signOut() {
        firebaseAuth.signOut()
    }

    /**
     * Gets the currently authenticated user synchronously.
     * @return The current FirebaseUser, or null if no user is signed in.
     */
    fun getCurrentUser(): FirebaseUser? {
        return firebaseAuth.currentUser
    }
}
