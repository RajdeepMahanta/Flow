package com.rajdeep.flow.presentation.ui.chat

import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.rajdeep.flow.data.remote.firebase.storage.UploadResult
import com.rajdeep.flow.presentation.ui.chat.components.MessageInput

@Composable
fun MessageInputScreen(
    onSendMessage: (content: String, attachmentUri: Uri?, attachmentName: String?, attachmentType: String?) -> Unit,
    uploadState: UploadResult?,
    onClearUploadState: () -> Unit
) {
    var text by remember { mutableStateOf("") }
    var selectedFileUri by remember { mutableStateOf<Uri?>(null) }
    var selectedFileName by remember { mutableStateOf<String?>(null) }
    var selectedFileType by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val contentResolver = context.contentResolver

    val isLoading = uploadState is UploadResult.Loading
    val isProgressing = uploadState is UploadResult.Progress
    val progressPercentage = (uploadState as? UploadResult.Progress)?.percentage ?: 0
    val uploadError = (uploadState as? UploadResult.Failure)?.exception?.message

    LaunchedEffect(uploadState) {
        if (uploadState is UploadResult.Success || uploadState is UploadResult.Failure) {
            Log.d("MessageInputScreen", "Upload finished or failed. uploadState: $uploadState. Clearing state.")
            if (uploadState is UploadResult.Success) { // Only clear text on full success
                text = ""
            }
            selectedFileUri = null
            selectedFileName = null
            selectedFileType = null
            onClearUploadState()
        }
    }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri: Uri? ->
            if (uri != null) {
                onClearUploadState() // Clear previous upload state/errors
                selectedFileUri = null
                selectedFileName = null
                selectedFileType = null

                var fileName: String? = null
                var fileType: String? = null
                try {
                    contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                        if (cursor.moveToFirst()) {
                            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                            if (nameIndex != -1) {
                                fileName = cursor.getString(nameIndex)
                            }
                        }
                    }
                    fileType = contentResolver.getType(uri)

                    if (fileName != null) {
                        selectedFileUri = uri
                        selectedFileName = fileName
                        selectedFileType = fileType
                        Log.d("MessageInputScreen", "File selected: URI: $uri, Name: $fileName, Type: $fileType")
                    } else {
                        Log.w("MessageInputScreen", "Could not retrieve file name for URI: $uri")
                        Toast.makeText(context, "Could not get file details. Please try another file.", Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    Log.e("MessageInputScreen", "Error getting file details: ${e.message}", e)
                    Toast.makeText(context, "Error accessing file. Please try another file.", Toast.LENGTH_LONG).show()
                }
            } else {
                Log.d("MessageInputScreen", "No file selected")
            }
        }
    )

    Column(modifier = Modifier.padding(bottom = 8.dp)) {
        // Display selected file name and remove button
        if (selectedFileName != null && !isProgressing && !isLoading && uploadError == null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Selected: $selectedFileName",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.weight(1f, fill = false) // Prevent text from taking all space
                )
                IconButton(
                    onClick = {
                        selectedFileUri = null
                        selectedFileName = null
                        selectedFileType = null
                        onClearUploadState() // Also clear any lingering upload state from VM
                        Log.d("MessageInputScreen", "Selected file removed by user.")
                    },
                    modifier = Modifier.size(24.dp) // Adjust size as needed
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Remove selected file"
                    )
                }
            }
        }

        // Display Upload Progress or Error
        when {
            isLoading -> {
                Text(
                    "Preparing to upload...",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.bodySmall
                )
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp))
            }
            isProgressing -> {
                LinearProgressIndicator(
                    progress = { progressPercentage / 100f },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                )
                Text(
                    "Uploading: $progressPercentage%",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            uploadError != null -> {
                Text(
                    text = "Error: $uploadError",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        if (isLoading || isProgressing || uploadError != null) {
            Spacer(modifier = Modifier.height(8.dp))
        }

        MessageInput(
            text = text,
            onTextChanged = { text = it },
            onSendMessage = {
                if (selectedFileUri != null && selectedFileName != null) {
                    Log.d("MessageInputScreen", "Sending message with attachment: $selectedFileName")
                    onSendMessage(text, selectedFileUri, selectedFileName, selectedFileType)
                } else if (text.isNotBlank()) {
                    Log.d("MessageInputScreen", "Sending text-only message")
                    onSendMessage(text, null, null, null)
                    text = "" // Text-only messages can clear text immediately
                }
            },
            onAttachFileClicked = {
                if (!isLoading && !isProgressing) {
                    Log.d("MessageInputScreen", "Attach file button clicked, launching file picker.")
                    filePickerLauncher.launch("*/*")
                }
            },
            enabled = !isLoading && !isProgressing
        )
    }
}
