package com.rajdeep.flow.domain.usecase.media

import com.rajdeep.flow.domain.repository.MediaRepository
import javax.inject.Inject

/**
 * A use case for handling the deletion of a file from cloud storage.
 *
 * This class encapsulates the specific business logic required to delete a file,
 * such as validating the input URL before making the repository call.
 */
class DeleteFileUseCase @Inject constructor(
    private val mediaRepository: MediaRepository
) {

    /**
     * Executes the business logic for deleting a file.
     *
     * @param fileUrl The public download URL of the file to be deleted.
     * @return A boolean indicating if the deletion was successful. Returns false
     * if the URL is invalid.
     */
    suspend operator fun invoke(fileUrl: String): Boolean {
        // Business logic: Ensure the URL is a valid http/https URL.
        if (!fileUrl.startsWith("http://") && !fileUrl.startsWith("https://")) {
            return false
        }

        // Delegate the actual deletion to the repository.
        return mediaRepository.deleteFile(fileUrl)
    }
}
