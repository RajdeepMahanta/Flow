package com.rajdeep.flow.data.remote.firebase.firestore

import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * A generic manager for handling common Firestore operations.
 * This class abstracts away the direct calls to the Firestore SDK, providing a cleaner
 * and more testable API for the repositories.
 *
 * @Inject constructor tells Hilt how to create an instance of this class.
 * @Singleton ensures that there is only one instance for the entire application lifecycle.
 */
@Singleton
class FirestoreManager @Inject constructor(
    val firestore: FirebaseFirestore
) {

    /**
     * Retrieves a single document from a specified collection.
     *
     * @param T The DTO type to which the document will be converted.
     * @param collectionPath The path to the Firestore collection.
     * @param docId The ID of the document to retrieve.
     * @return The deserialized DTO object, or null if the document doesn't exist.
     * `reified` allows us to access the class of T at runtime (`T::class.java`).
     */
    suspend inline fun <reified T> getDocument(collectionPath: String, docId: String): T? {
        return try {
            firestore.collection(collectionPath).document(docId).get().await()
                .toObject(T::class.java)
        } catch (e: Exception) {
            // Log the exception or handle it as needed
            null
        }
    }

    /**
     * Creates or completely overwrites a document in a specified collection.
     *
     * @param T The type of the DTO object being saved.
     * @param collectionPath The path to the Firestore collection.
     * @param docId The ID of the document to set.
     * @param data The DTO object to save.
     * @return A boolean indicating whether the operation was successful.
     */
    suspend fun <T : Any> setDocument(collectionPath: String, docId: String, data: T): Boolean {
        return try {
            firestore.collection(collectionPath).document(docId).set(data).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Deletes a document from a specified collection.
     *
     * @param collectionPath The path to the Firestore collection.
     * @param docId The ID of the document to delete.
     * @return A boolean indicating whether the operation was successful.
     */
    suspend fun deleteDocument(collectionPath: String, docId: String): Boolean {
        return try {
            firestore.collection(collectionPath).document(docId).delete().await()
            true
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Provides a direct reference to a collection.
     * This is useful for more complex queries or for setting up snapshot listeners.
     *
     * @param collectionPath The path to the Firestore collection.
     * @return A CollectionReference instance.
     */
    fun getCollectionReference(collectionPath: String): CollectionReference {
        return firestore.collection(collectionPath)
    }
}
