package com.rajdeep.flow.presentation.ui.auth.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * A reusable Button component for authentication screens.
 *
 * @param text The text to be displayed on the button.
 * @param onClick The lambda to be executed when the button is clicked.
 * @param enabled A boolean to control if the button is enabled or disabled.
 * @param modifier A Modifier for this button.
 */
@Composable
fun AuthButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp),
        enabled = enabled
    ) {
        Text(text = text)
    }
}
