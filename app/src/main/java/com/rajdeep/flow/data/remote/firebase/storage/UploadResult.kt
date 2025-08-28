package com.rajdeep.flow.data.remote.firebase.storage

/**
 * Represents the different states of a file upload operation.
 */
sealed class UploadResult {
    data class Success(val downloadUrl: String) : UploadResult()
    data class Failure(val exception: Exception) : UploadResult()
    data class Progress(val percentage: Int) : UploadResult()
    object Loading : UploadResult() // Optional: for an initial loading state before progress starts
}
