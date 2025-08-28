package com.rajdeep.flow.presentation.ui.server.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrokenImage // For error
import androidx.compose.material.icons.filled.Image // For placeholder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.RenderVectorGroup
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.rajdeep.flow.domain.model.Server

@Composable
fun ServerIcon(
    server: Server?,
    isSelected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector? = null
) {
    val shape = if (isSelected) RoundedCornerShape(16.dp) else CircleShape
    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
    val borderWidth = if (isSelected) 2.dp else 0.dp

    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(shape)
            .clickable(onClick = onClick)
            .background(MaterialTheme.colorScheme.surface)
            .border(borderWidth, borderColor, shape),
        contentAlignment = Alignment.Center
    ) {
        if (server?.iconUrl != null && server.iconUrl.isNotBlank()) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(server.iconUrl)
                    .crossfade(true)
                    .build(),
                placeholder = rememberVectorPainterWithColor(image = Icons.Filled.Image, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)),
                error = rememberVectorPainterWithColor(image = Icons.Filled.BrokenImage, tint = MaterialTheme.colorScheme.error),
                contentDescription = server.name + " icon",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else if (icon != null) { // This is for the "Add Server" button
            Icon(
                imageVector = icon,
                contentDescription = "Action Icon",
                tint = MaterialTheme.colorScheme.primary
            )
        } else {
            // Fallback: Display first letter of server name if no iconUrl and no specific vector icon
            val serverNameInitial = server?.name?.firstOrNull()?.uppercaseChar()?.toString() ?: ""
            if (serverNameInitial.isNotEmpty()) {
                Text(
                    text = serverNameInitial,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            } else {
                // If truly nothing can be shown (e.g. server object is null or name is empty)
                Icon(
                    imageVector = Icons.Filled.Image, // Default image icon
                    contentDescription = "Server Icon",
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }
    }
}

@Composable
fun rememberVectorPainterWithColor(image: ImageVector, tint: Color): Painter {
    return rememberVectorPainter(
        defaultWidth = image.defaultWidth,
        defaultHeight = image.defaultHeight,
        viewportWidth = image.viewportWidth,
        viewportHeight = image.viewportHeight,
        name = image.name,
        tintColor = tint,
        tintBlendMode = BlendMode.SrcIn,
        autoMirror = image.autoMirror,
    ) { _, _ -> RenderVectorGroup(group = image.root) }
}