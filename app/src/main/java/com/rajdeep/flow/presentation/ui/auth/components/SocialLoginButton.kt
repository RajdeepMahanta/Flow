package com.rajdeep.flow.presentation.ui.auth.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.rajdeep.flow.R // Assuming you will add a google_logo.xml drawable

/**
 * A reusable OutlinedButton for social media login options.
 *
 * @param text The text to be displayed on the button (e.g., "Sign in with Google").
 * @param icon The painter resource for the social media logo.
 * @param onClick The lambda to be executed when the button is clicked.
 */
@Composable
fun SocialLoginButton(
    text: String,
    icon: Painter,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.height(50.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Icon(
            painter = icon,
            contentDescription = "$text button",
            modifier = Modifier.size(24.dp),
            tint = MaterialTheme.colorScheme.onSurface // Use onSurface to avoid tinting the logo
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = text)
    }
}
