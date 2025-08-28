package com.rajdeep.flow.presentation.ui.server.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.rajdeep.flow.domain.model.Server
import com.rajdeep.flow.domain.model.User
import com.rajdeep.flow.presentation.ui.profile.components.StatusIndicator
import com.rajdeep.flow.presentation.viewmodel.MemberViewModel
import com.rajdeep.flow.R

@Composable
fun MemberList(
    server: Server,
    modifier: Modifier = Modifier,
    memberViewModel: MemberViewModel = hiltViewModel()
) {
    // Collect real members from ViewModel instead of using hardcoded data
    val members by memberViewModel.members.collectAsState()
    val isLoading by memberViewModel.isLoading.collectAsState()

    // Load the server members when the component is first created
    LaunchedEffect(server.serverId) {
        memberViewModel.loadServerMembers(server.serverId)
    }

    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 8.dp, vertical = 16.dp)
    ) {
        Text(
            "MEMBERS - ${members.size}",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 8.dp)
        )
        LazyColumn(modifier = Modifier.padding(top = 8.dp)) {
            items(members) { member ->
                MemberItem(user = member)
            }
        }
    }
}

@Composable
fun MemberItem(user: User) {
    Row(
        modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(contentAlignment = Alignment.BottomEnd) {
            if (!user.avatarUrl.isNullOrBlank()) {
                // Display user's custom avatar
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(user.avatarUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = "${user.username}'s avatar",
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop,
                    fallback = painterResource(R.drawable.ic_default_user),
                    error = painterResource(R.drawable.ic_default_user)
                )
            } else {
                // Display default user icon
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_default_user),
                        contentDescription = "Default user avatar",
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            StatusIndicator(status = user.status)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = user.username,
            style = MaterialTheme.typography.bodyMedium,
            color = if (user.status == "Offline") MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
        )
    }
}
