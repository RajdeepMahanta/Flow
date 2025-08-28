package com.rajdeep.flow.data.remote.firebase.storage

import android.net.Uri
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for handling file storage operations.
 * This class provides a clean API for use cases to interact with file storage,
 * abstracting the underlying implementation (Firebase Cloud Storage).
 *
 * @Inject constructor tells Hilt how to create an instance of this class.
 * @Singleton ensures a single instance throughout the app's lifecycle.
 */
@Singleton
class StorageRepository @Inject constructor(
    private val storageManager: FirebaseStorageManager
) {

    /**
     * A map to define storage paths for different types of files.
     * This makes it easy to organize files in Cloud Storage.
     */
    private val storagePaths = mapOf(
        "avatars" to "user_avatars/",
        "attachments" to "message_attachments/"
    )

    /**
     * Uploads a file to a predefined path in Firebase Cloud Storage.
     *
     * @param fileUri The local URI of the file to upload.
     * @param fileType The type of file being uploaded (e.g., "avatars", "attachments").
     * This determines the destination folder in Cloud Storage.
     * @return A Flow that emits UploadResult states (Loading, Progress, Success, Failure).
     * Returns a flow with a Failure result if the fileType is invalid.
     */
    fun uploadFile(fileUri: Uri, fileType: String): Flow<UploadResult> {
        val storagePath = storagePaths[fileType]
            ?: return kotlinx.coroutines.flow.flowOf(UploadResult.Failure(Exception("Invalid file type specified.")))

        return storageManager.uploadFile(fileUri, storagePath)
    }

    /**
     * Deletes a file from Firebase Cloud Storage.
     *
     * @param fileUrl The full download URL of the file to delete.
     * @return A boolean indicating if the deletion was successful.
     */
    suspend fun deleteFile(fileUrl: String): Boolean {
        return storageManager.deleteFileByUrl(fileUrl)
    }
}
