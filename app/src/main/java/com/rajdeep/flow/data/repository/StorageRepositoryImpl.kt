package com.rajdeep.flow.data.repository

import android.net.Uri
import android.util.Log
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.UploadTask // Ensure this is imported for TaskSnapshot
import com.rajdeep.flow.data.remote.firebase.storage.UploadResult
import com.rajdeep.flow.domain.repository.StorageRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StorageRepositoryImpl @Inject constructor(
    private val firebaseStorage: FirebaseStorage
) : StorageRepository {

    private companion object {
        const val TAG = "StorageRepositoryImpl"
    }

    override suspend fun uploadFileAndGetUrl(fileUri: Uri, storagePath: String): String? {
        return try {
            // storagePath is expected to be the FOLDER path e.g., "avatars/USER_ID"
            val folderRef = firebaseStorage.reference.child(storagePath)
            Log.d(TAG, "Uploading file into folder: ${folderRef.path}")

            // When calling putFile on a folder reference, the actual file name is often derived from the URI
            // The UploadTask.TaskSnapshot will give a reference to the specific file.
            val taskSnapshot = folderRef.putFile(fileUri).await() // This suspends until upload is complete
            val fileSpecificRef = taskSnapshot.storage // Get reference to the actual uploaded file

            Log.d(TAG, "File uploaded successfully to: ${fileSpecificRef.path}")

            // Get download URL from the file-specific reference
            val downloadUrl = fileSpecificRef.downloadUrl.await().toString()
            Log.d(TAG, "Download URL: $downloadUrl")
            downloadUrl
        } catch (e: Exception) {
            Log.e(TAG, "Error uploading file (and get URL) to $storagePath", e)
            null
        }
    }

    override fun uploadFileAndObserveProgress(fileUri: Uri, storagePath: String): Flow<UploadResult> = callbackFlow {
        // storagePath is expected to be the FOLDER path e.g., "avatars/USER_ID"
        val folderRef = firebaseStorage.reference.child(storagePath)
        Log.d(TAG, "Starting upload (observe progress) into folder: ${folderRef.path}")

        trySend(UploadResult.Loading) // Emit initial loading state

        val uploadTask = folderRef.putFile(fileUri)

        uploadTask.addOnProgressListener { taskSnapshot: UploadTask.TaskSnapshot -> // Explicit type for clarity
            val progress = (100.0 * taskSnapshot.bytesTransferred / taskSnapshot.totalByteCount)
            Log.d(TAG, "Upload progress: ${progress.toInt()}% for file ${taskSnapshot.storage.path}")
            trySend(UploadResult.Progress(progress.toInt()))
        }.addOnSuccessListener { taskSnapshot: UploadTask.TaskSnapshot -> // Explicit type for clarity
            val fileSpecificRef = taskSnapshot.storage // Get reference to the actual uploaded file
            Log.d(TAG, "Upload success (observe progress): ${fileSpecificRef.path}")

            // Get download URL from the file-specific reference
            fileSpecificRef.downloadUrl.addOnSuccessListener { downloadUri ->
                Log.d(TAG, "Download URL retrieved: $downloadUri for ${fileSpecificRef.path}")
                trySend(UploadResult.Success(downloadUri.toString()))
                close() // Close the flow successfully
            }.addOnFailureListener { exception ->
                Log.e(TAG, "Failed to get download URL for ${fileSpecificRef.path} after upload", exception)
                trySend(UploadResult.Failure(exception))
                close(exception) // Close the flow with an error
            }
        }.addOnFailureListener { exception ->
            // The taskSnapshot might not be available here directly, or its 'storage' might be null if upload didn't even start to create a ref
            Log.e(TAG, "Upload failed (observe progress) for folder ${folderRef.path}", exception)
            trySend(UploadResult.Failure(exception))
            close(exception) // Close the flow with an error
        }

        // Handle cancellation of the flow by the collector
        awaitClose {
            Log.d(TAG, "Flow cancelled, attempting to cancel upload task to folder: ${folderRef.path}")
            if (uploadTask.isInProgress) {
                uploadTask.cancel()
            }
        }
    }

    override suspend fun deleteFile(fileUrl: String): Boolean {
        return try {
            Log.d(TAG, "Attempting to delete file from Firebase Storage: $fileUrl")
            val storageRef = firebaseStorage.getReferenceFromUrl(fileUrl)
            storageRef.delete().await()
            Log.d(TAG, "Successfully deleted file from Firebase Storage: $fileUrl")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting file from Firebase Storage: $fileUrl", e)
            false
        }
    }
}
