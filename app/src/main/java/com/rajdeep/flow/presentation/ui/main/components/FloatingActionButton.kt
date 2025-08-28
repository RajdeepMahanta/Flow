package com.rajdeep.flow.presentation.ui.main.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview

/**
 * A reusable Floating Action Button (FAB) for primary actions in the app.
 *
 * @param onClick The lambda to be executed when the FAB is clicked.
 * @param icon The icon to be displayed inside the FAB.
 * @param contentDescription A description for accessibility.
 */
@Composable
fun FlowFloatingActionButton(
    onClick: () -> Unit,
    icon: ImageVector,
    contentDescription: String
) {
    FloatingActionButton(
        onClick = onClick,
        containerColor = MaterialTheme.colorScheme.secondary,
        contentColor = MaterialTheme.colorScheme.onSecondary
    ) {
        Icon(imageVector = icon, contentDescription = contentDescription)
    }
}

@Preview
@Composable
fun FabPreview() {
    FlowFloatingActionButton(
        onClick = { },
        icon = Icons.Default.Add,
        contentDescription = "Add new item"
    )
}
