package com.rajdeep.flow.utils

import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat

/**
 * A composable utility for handling runtime permission requests.
 *
 * This function provides a clean way to request one or more permissions and handle
 * the result within a composable function.
 *
 * @param permissions A list of permissions to request (e.g., Manifest.permission.CAMERA).
 * @param onResult The callback to be executed with the result of the permission request.
 * It provides a map where the key is the permission string and the value is a boolean
 * indicating whether it was granted.
 * @return A ManagedActivityResultLauncher that can be used to launch the permission request.
 */
@Composable
fun rememberPermissionLauncher(
    permissions: Array<String>,
    onResult: (Map<String, Boolean>) -> Unit
): ManagedActivityResultLauncher<Array<String>, Map<String, Boolean>> {
    return rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = onResult
    )
}

/**
 * A helper function to check if a specific permission has already been granted.
 *
 * @param context The application or activity context.
 * @param permission The permission string to check.
 * @return True if the permission is granted, false otherwise.
 */
fun isPermissionGranted(context: Context, permission: String): Boolean {
    return ContextCompat.checkSelfPermission(
        context,
        permission
    ) == PackageManager.PERMISSION_GRANTED
}

/**
 * A sample of how to use the permission launcher in a composable.
 * This is for demonstration purposes and would typically be in a UI screen file.
 */
@Composable
fun PermissionRequestSample() {
    val context = LocalContext.current
    val permissions = arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)

    val launcher = rememberPermissionLauncher(permissions = permissions) { results ->
        if (results[Manifest.permission.CAMERA] == true && results[Manifest.permission.RECORD_AUDIO] == true) {
            // All permissions granted, proceed with feature
        } else {
            // Handle permission denial
        }
    }

    // Example of launching the request when the composable is first displayed
    LaunchedEffect(Unit) {
        val allPermissionsGranted = permissions.all { isPermissionGranted(context, it) }
        if (!allPermissionsGranted) {
            launcher.launch(permissions)
        }
    }
}
