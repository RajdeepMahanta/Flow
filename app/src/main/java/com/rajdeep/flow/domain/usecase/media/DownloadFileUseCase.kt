package com.rajdeep.flow.domain.usecase.media

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/**
 * A use case for handling the download of a file to the device's storage.
 *
 * This class encapsulates the logic for creating a download request and enqueuing it
 * with Android's system DownloadManager.
 */
class DownloadFileUseCase @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager

    /**
     * Executes the business logic for downloading a file.
     *
     * @param url The public URL of the file to download.
     * @param fileName The desired name for the saved file (e.g., "flow_image.png").
     * @param description A description for the download notification.
     * @return The ID of the download request, which can be used to monitor its status.
     * Returns -1L if the URL is invalid.
     */
    operator fun invoke(url: String, fileName: String, description: String): Long {
        if (url.isBlank()) {
            return -1L
        }

        val downloadUri = Uri.parse(url)

        val request = DownloadManager.Request(downloadUri).apply {
            setAllowedNetworkTypes(DownloadManager.Request.NETWORK_WIFI or DownloadManager.Request.NETWORK_MOBILE)
            setTitle(fileName)
            setDescription(description)
            setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
        }

        return downloadManager.enqueue(request)
    }
}
