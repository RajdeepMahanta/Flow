package com.rajdeep.flow.data.remote.firebase.storage

import android.net.Uri
import com.google.firebase.storage.FirebaseStorage
import com.rajdeep.flow.data.remote.firebase.storage.UploadResult
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * A manager class that encapsulates all interactions with Firebase Cloud Storage.
 *
 * @Inject constructor tells Hilt how to create an instance of this class.
 * @Singleton ensures that there is only one instance for the entire application lifecycle.
 */
@Singleton
class FirebaseStorageManager @Inject constructor(
    private val storage: FirebaseStorage
) {

    /**
     * Uploads a file to a specified path in Firebase Cloud Storage and provides progress updates.
     *
     * @param fileUri The local URI of the file to upload.
     * @param storagePath The destination path in Cloud Storage (e.g., "avatars/" or "attachments/").
     * @return A Flow that emits UploadResult states: Progress, then Success or Failure.
     */
    fun uploadFile(fileUri: Uri, storagePath: String): Flow<UploadResult> = callbackFlow {
        trySend(UploadResult.Loading)

        val fileName = UUID.randomUUID().toString()
        val fileRef = storage.reference.child("$storagePath/$fileName")

        val uploadTask = fileRef.putFile(fileUri)

        uploadTask.addOnProgressListener { taskSnapshot ->
            val progress = (100.0 * taskSnapshot.bytesTransferred / taskSnapshot.totalByteCount)
            trySend(UploadResult.Progress(progress.toInt()))
        }.addOnSuccessListener {
            fileRef.downloadUrl.addOnSuccessListener { uri ->
                trySend(UploadResult.Success(uri.toString()))
                close() // Close the flow on final success
            }.addOnFailureListener { exception ->
                trySend(UploadResult.Failure(exception)) // Changed to Failure and pass exception
                close(exception)
            }
        }.addOnFailureListener { exception ->
            trySend(UploadResult.Failure(exception)) // Changed to Failure and pass exception
            close(exception)
        }

        awaitClose {
            // Cancel the upload task if the coroutine scope is cancelled
            uploadTask.cancel()
        }
    }

    /**
     * Deletes a file from Firebase Cloud Storage using its full download URL.
     *
     * @param fileUrl The public download URL of the file to delete.
     * @return A boolean indicating if the deletion was successful.
     */
    suspend fun deleteFileByUrl(fileUrl: String): Boolean {
        return try {
            val fileRef = storage.getReferenceFromUrl(fileUrl)
            fileRef.delete().await()
            true
        } catch (e: Exception) {
            // Log error
            false
        }
    }
}
