package com.rajdeep.flow.presentation.ui.main.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Cameraswitch // Added for camera switch icon
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * A customizable top app bar component for the Flow application.
 *
 * @param title The title to be displayed on the app bar.
 * @param canNavigateBack A boolean to indicate if the back navigation icon should be shown.
 * @param onNavigateUp The lambda to be executed when the navigation icon is clicked.
 * @param actions A composable lambda for adding action icons to the app bar.
 * @param isCompact Whether to use a smaller, compact app bar variant.
 * @param useTransparentBackground Whether to use a transparent background instead of primary color.
 * @param showSwitchCameraButton Whether to display the switch camera button.
 * @param onSwitchCameraClick Lambda to be executed when the switch camera button is clicked.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlowTopAppBar(
    title: String,
    canNavigateBack: Boolean,
    onNavigateUp: () -> Unit = {},
    actions: @Composable () -> Unit = {},
    isCompact: Boolean = false,
    useTransparentBackground: Boolean = false,
    showSwitchCameraButton: Boolean = false, // New parameter
    onSwitchCameraClick: (() -> Unit)? = null // New parameter
) {
    if (useTransparentBackground && isCompact) {
        // Custom compact transparent app bar using Row with proper status bar padding
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars) // Add status bar padding
                .height(48.dp)
                .background(Color.Transparent)
                .padding(horizontal = 4.dp, vertical = 4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (canNavigateBack) {
                    IconButton(onClick = onNavigateUp) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Navigate back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                } else {
                    Box(modifier = Modifier.weight(0.1f)) // Empty space if no back button
                }

                Text(
                    text = title,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )

                Row(verticalAlignment = Alignment.CenterVertically) { // Use Row for multiple actions
                    if (showSwitchCameraButton && onSwitchCameraClick != null) {
                        IconButton(onClick = onSwitchCameraClick) {
                            Icon(
                                imageVector = Icons.Filled.Cameraswitch,
                                contentDescription = "Switch camera",
                                tint = MaterialTheme.colorScheme.onSurface // Tint for transparent app bar
                            )
                        }
                    }
                    actions()
                }
            }
        }
    } else {
        // Standard TopAppBar for non-transparent cases
        val colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary,
            actionIconContentColor = MaterialTheme.colorScheme.onPrimary,
            navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
        )

        TopAppBar(
            title = { Text(text = title) },
            colors = colors,
            modifier = if (isCompact) Modifier.height(48.dp) else Modifier,
            navigationIcon = {
                if (canNavigateBack) {
                    IconButton(onClick = onNavigateUp) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Navigate back"
                        )
                    }
                }
            },
            actions = {
                // Composable Row to hold multiple actions
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (showSwitchCameraButton && onSwitchCameraClick != null) {
                        IconButton(onClick = onSwitchCameraClick) {
                            Icon(
                                imageVector = Icons.Filled.Cameraswitch,
                                contentDescription = "Switch camera"
                                // Tint will be derived from actionIconContentColor by default
                            )
                        }
                    }
                    actions() // Existing actions
                }
            }
        )
    }
}

