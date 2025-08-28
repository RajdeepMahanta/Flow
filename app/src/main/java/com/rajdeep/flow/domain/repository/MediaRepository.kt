package com.rajdeep.flow.domain.repository

import android.net.Uri
import com.rajdeep.flow.data.remote.firebase.storage.UploadResult
import kotlinx.coroutines.flow.Flow

/**
 * Interface for the media repository.
 *
 * This defines the contract for all media file operations that the domain layer
 * needs, abstracting away the underlying storage mechanism.
 */
interface MediaRepository {

    /**
     * Uploads a file to cloud storage.
     *
     * @param fileUri The local URI of the file to be uploaded.
     * @param fileType A string key representing the type of file (e.g., "avatars", "attachments").
     * This helps in organizing files in different folders in the cloud storage.
     * @return A Flow that emits the various states of the upload (Loading, Progress, Success, Error),
     * allowing the UI to react accordingly.
     */
    fun uploadFile(fileUri: Uri, fileType: String): Flow<UploadResult>

    /**
     * Deletes a file from cloud storage.
     *
     * @param fileUrl The full download URL of the file to be deleted.
     * @return A boolean indicating whether the deletion was successful.
     */
    suspend fun deleteFile(fileUrl: String): Boolean
}
