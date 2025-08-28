package com.rajdeep.flow.domain.repository

import android.net.Uri
import com.rajdeep.flow.data.remote.firebase.storage.UploadResult
import kotlinx.coroutines.flow.Flow

/**
 * Interface for file storage operations, e.g., uploading files to cloud storage.
 */
interface StorageRepository {

    /**
     * Uploads a file to the specified path in Firebase Storage and directly returns the download URL.
     *
     * @param fileUri The local URI of the file to upload.
     * @param storagePath The full path in Firebase Storage where the file should be saved.
     * @return The download URL of the uploaded file on success, or null on failure.
     */
    suspend fun uploadFileAndGetUrl(fileUri: Uri, storagePath: String): String?

    /**
     * Uploads a file to the specified path in Firebase Storage and provides a flow of upload states.
     *
     * @param fileUri The local URI of the file to upload.
     * @param storagePath The full path in Firebase Storage where the file should be saved.
     * @return A Flow that emits [UploadResult] states (Loading, Progress, Success, Failure).
     */
    fun uploadFileAndObserveProgress(fileUri: Uri, storagePath: String): Flow<UploadResult>

    /**
     * Deletes a file from Firebase Storage using its download URL.
     *
     * @param fileUrl The download URL of the file to be deleted.
     * @return True if the file was successfully deleted, false otherwise.
     */
    suspend fun deleteFile(fileUrl: String): Boolean
}
