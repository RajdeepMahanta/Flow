package com.rajdeep.flow.data.repository

import android.net.Uri
import com.rajdeep.flow.data.remote.firebase.storage.StorageRepository
import com.rajdeep.flow.data.remote.firebase.storage.UploadResult
import com.rajdeep.flow.domain.repository.MediaRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of the MediaRepository interface.
 * This class acts as the single source of truth for all media-related operations,
 * such as file uploads and deletions.
 *
 * @Inject constructor tells Hilt how to create an instance of this class.
 * @Singleton ensures a single instance throughout the app's lifecycle.
 */
@Singleton
class MediaRepositoryImpl @Inject constructor(
    private val storageRepository: StorageRepository
) : MediaRepository {

    /**
     * Uploads a file to a specific category in cloud storage.
     *
     * @param fileUri The local URI of the file to be uploaded.
     * @param fileType A string key representing the type of file (e.g., "avatars", "attachments").
     * This determines the destination folder in cloud storage.
     * @return A Flow that emits the various states of the upload (Loading, Progress, Success, Error).
     */
    override fun uploadFile(fileUri: Uri, fileType: String): Flow<UploadResult> {
        return storageRepository.uploadFile(fileUri, fileType)
    }

    /**
     * Deletes a file from cloud storage using its public URL.
     *
     * @param fileUrl The full download URL of the file to be deleted.
     * @return A boolean indicating whether the deletion was successful.
     */
    override suspend fun deleteFile(fileUrl: String): Boolean {
        return storageRepository.deleteFile(fileUrl)
    }
}
