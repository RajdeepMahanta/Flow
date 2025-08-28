package com.rajdeep.flow.utils

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * A utility for common file-related operations.
 *
 * @param context The application context, injected by Hilt.
 */
@Singleton
class FileUtils @Inject constructor(
    @ApplicationContext private val context: Context
) {

    /**
     * Retrieves the display name of a file from its content URI.
     *
     * @param uri The content URI of the file.
     * @return The display name of the file, or null if it cannot be resolved.
     */
    fun getFileName(uri: Uri): String? {
        var fileName: String? = null
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameIndex != -1) {
                    fileName = cursor.getString(nameIndex)
                }
            }
        }
        return fileName
    }

    /**
     * Creates a temporary cache file.
     * This is useful for temporarily storing a file before uploading it.
     *
     * @param fileName The desired name for the file.
     * @return A File object representing the created cache file.
     */
    fun createCacheFile(fileName: String): File {
        return File(context.cacheDir, fileName)
    }
}
