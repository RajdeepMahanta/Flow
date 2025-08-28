package com.rajdeep.flow.data.remote.firebase.firestore

/**
 * An object that holds constants for Firestore collection names.
 *
 * Centralizing collection names here prevents typos and makes it easy to manage
 * your database structure from a single location.
 */
object FirestoreCollections {
    const val USERS = "users"
    const val SERVERS = "servers"
    const val CHANNELS = "channels"
    const val MESSAGES = "messages"
    const val VOICE_SESSIONS = "voice_sessions"
}
