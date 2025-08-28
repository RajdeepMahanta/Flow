package com.rajdeep.flow.presentation.ui.video

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.projection.MediaProjectionManager
import android.util.Log
import android.view.SurfaceHolder
import android.view.SurfaceView
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.navigation.NavHostController
import com.rajdeep.flow.presentation.service.ScreenCaptureService
import com.rajdeep.flow.presentation.ui.main.components.FlowTopAppBar
import com.rajdeep.flow.presentation.ui.video.components.VideoControls
import com.rajdeep.flow.presentation.ui.video.components.VideoParticipant
import com.rajdeep.flow.presentation.viewmodel.VideoScreenState
import com.rajdeep.flow.presentation.viewmodel.VideoUiEvent
import com.rajdeep.flow.presentation.viewmodel.VideoViewModel
import kotlinx.coroutines.flow.collectLatest

@Composable
fun VideoCallScreen(
    navController: NavHostController,
    serverId: String,
    channelId: String,
    channelName: String,
    onNavigateUp: () -> Unit,
    videoViewModel: VideoViewModel = hiltViewModel()
) {
    val videoState by videoViewModel.videoState.collectAsState()
    // val cameraSurfaceProvider by videoViewModel.cameraSurfaceProvider.collectAsState() // This seems unused directly here
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val TAG = "VideoCallScreen"

    LaunchedEffect(Unit) {
        if (com.rajdeep.flow.presentation.service.ScreenCaptureService.isRunning(context)) {
            videoViewModel.setLocalUserScreenSharing(true)
        }
    }

    val mediaProjectionManager = context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager

    val screenCaptureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
        onResult = { result: androidx.activity.result.ActivityResult ->
            if (result.resultCode == Activity.RESULT_OK && result.data != null) {
                videoViewModel.startScreenCaptureFlow(result.resultCode, result.data!!)
            } else {
                Log.w(TAG, "MediaProjection permission denied or cancelled by user. ResultCode: \${result.resultCode}")
            }
        }
    )

    val previewView = remember { PreviewView(context) } // Used for local camera

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                Log.d(TAG, "Camera permission granted by user.")
                val currentVideoState = videoViewModel.videoState.value
                if (currentVideoState is VideoScreenState.Connected) {
                    videoViewModel.onCameraToggle(true, lifecycleOwner, previewView)
                }
            } else {
                Log.w(TAG, "Camera permission denied by user.")
                videoViewModel.onCameraPermissionDenied() // Call ViewModel to handle snackbar
            }
        }
    )

    LaunchedEffect(channelId) {
        videoViewModel.onJoinVideoCall(channelId)
    }

    LaunchedEffect(Unit) {
        videoViewModel.uiEvents.collectLatest { event ->
            when (event) {
                is VideoUiEvent.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(message = event.message, duration = SnackbarDuration.Short)
                }
                is VideoUiEvent.RequestMediaProjectionPermission -> {
                    screenCaptureLauncher.launch(mediaProjectionManager.createScreenCaptureIntent())
                }
                is VideoUiEvent.RequestCameraPermission -> {
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                }
                is VideoUiEvent.ShowCameraPermissionDeniedSnackbar -> { // Handle new event
                    snackbarHostState.showSnackbar(
                        message = "Camera permission is required to use video.",
                        duration = SnackbarDuration.Long
                    )
                }
                is VideoUiEvent.StartScreenCaptureService -> {
                    Intent(context, ScreenCaptureService::class.java).also {
                        it.action = ScreenCaptureService.ACTION_START
                        it.putExtra(ScreenCaptureService.EXTRA_RESULT_CODE, event.resultCode)
                        it.putExtra(ScreenCaptureService.EXTRA_DATA, event.data)
                        context.startForegroundService(it)
                    }
                }
                is VideoUiEvent.StopScreenCaptureService -> {
                    Intent(context, ScreenCaptureService::class.java).also {
                        it.action = ScreenCaptureService.ACTION_STOP
                        context.startService(it)
                    }
                }
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            val isCameraCurrentlyOn = (videoState as? VideoScreenState.Connected)?.isCameraOn == true
            FlowTopAppBar(
                title = channelName,
                canNavigateBack = true,
                onNavigateUp = {
                    videoViewModel.onLeaveVideoCall()
                    Intent(context, ScreenCaptureService::class.java).also {
                        it.action = ScreenCaptureService.ACTION_STOP
                        context.startService(it)
                    }
                    onNavigateUp()
                },
                showSwitchCameraButton = isCameraCurrentlyOn, // Show only if camera is on
                onSwitchCameraClick = if (isCameraCurrentlyOn) {
                    { videoViewModel.switchCamera(lifecycleOwner, previewView) } // Call ViewModel to switch camera
                } else null
            )
        },
        bottomBar = {
            if (videoState is VideoScreenState.Connected) {
                val connectedState = videoState as VideoScreenState.Connected
                VideoControls(
                    isMicOn = connectedState.isMicOn,
                    isCameraOn = connectedState.isCameraOn,
                    isDeafened = connectedState.isDeafened,
                    isScreenSharing = connectedState.isScreenSharing,
                    onMicToggle = { videoViewModel.onMicToggle() },
                    onCameraToggle = {
                        val wantsToEnableCamera = !connectedState.isCameraOn
                        if (wantsToEnableCamera) {
                            when (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)) {
                                PackageManager.PERMISSION_GRANTED -> {
                                    videoViewModel.onCameraToggle(true, lifecycleOwner, previewView)
                                }
                                else -> {
                                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                }
                            }
                        } else {
                            videoViewModel.onCameraToggle(false, lifecycleOwner, previewView)
                        }
                    },
                    onDeafenToggle = { videoViewModel.onDeafenToggle() },
                    onScreenShareToggle = { videoViewModel.onScreenShareToggle() },
                    onDisconnect = {
                        videoViewModel.onLeaveVideoCall()
                        onNavigateUp()
                    }
                )
            }
        }
    ) { paddingValues ->
        // Prevent back button from leaving the call
        BackHandler(enabled = true) {
            videoViewModel.onLeaveVideoCall()
            // Always stop screen sharing service on back press
            Intent(context, ScreenCaptureService::class.java).also {
                it.action = ScreenCaptureService.ACTION_STOP
                context.startService(it)
            }
            onNavigateUp()
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            when (val currentState = videoState) {
                is VideoScreenState.Connected -> {
                    val localUserId = videoViewModel.getLocalUserId()
                    val isLocalUserSharing = currentState.isScreenSharing && currentState.participants.find { it.userId == localUserId }?.isSharingScreen == true
                    val remoteSharer = currentState.participants.find { it.isSharingScreen && it.userId != localUserId }

                    val getParticipantDeafenStatus = { participantUserId: String, participantDeafenedState: Boolean ->
                        if (participantUserId == localUserId) currentState.isDeafened else participantDeafenedState
                    }

                    if (isLocalUserSharing) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            AndroidView(
                                factory = { ctx ->
                                    SurfaceView(ctx).apply {
                                        holder.addCallback(object : SurfaceHolder.Callback {
                                            override fun surfaceCreated(holder: SurfaceHolder) {
                                                Log.d(TAG, "SurfaceView created for local preview. Setting service surface and notifying service.")
                                                ScreenCaptureService.previewSurface = holder.surface
                                                Intent(ctx, ScreenCaptureService::class.java).also {
                                                    it.action = ScreenCaptureService.ACTION_SET_SURFACE
                                                    ctx.startService(it)
                                                }
                                            }
                                            override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {}
                                            override fun surfaceDestroyed(holder: SurfaceHolder) {
                                                Log.d(TAG, "SurfaceView destroyed for local preview. Clearing service surface and notifying service.")
                                                ScreenCaptureService.previewSurface = null
                                                Intent(ctx, ScreenCaptureService::class.java).also {
                                                    it.action = ScreenCaptureService.ACTION_SET_SURFACE
                                                    ctx.startService(it)
                                                }
                                            }
                                        })
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f) // Screen share takes proportion of space
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            )
                            DisposableEffect(Unit) {
                                onDispose {
                                    Log.d(TAG, "DisposableEffect onDispose for local preview SurfaceView. Clearing service surface and notifying service.")
                                    ScreenCaptureService.previewSurface = null
                                    Intent(context, ScreenCaptureService::class.java).also {
                                        it.action = ScreenCaptureService.ACTION_SET_SURFACE
                                        context.startService(it)
                                    }
                                }
                            }

                            if (currentState.participants.isNotEmpty()) {
                                Text("Participants:", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(8.dp))
                                LazyVerticalGrid(
                                    columns = GridCells.Adaptive(minSize = 100.dp),
                                    modifier = Modifier
                                        .weight(0.5f) // Participant grid takes proportion of space
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    items(currentState.participants) { participant ->
                                        VideoParticipant(
                                            user = participant,
                                            isCameraOn = participant.isCameraOn,
                                            isMicOn = participant.isMicOn,
                                            isDeafened = getParticipantDeafenStatus(participant.userId, participant.isDeafened),
                                            previewView = if (participant.userId == localUserId) previewView else null
                                        )
                                    }
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .weight(0.5f) // Maintain layout balance even if no participants
                                        .fillMaxWidth()
                                        .padding(8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("No other participants to display.")
                                }
                            }
                        }
                    } else if (remoteSharer != null) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Box(
                                modifier = Modifier
                                    .weight(1f) // Screen share takes proportion of space
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("${remoteSharer.username} is sharing screen", style = MaterialTheme.typography.headlineSmall)
                            }
                            if (currentState.participants.isNotEmpty()) {
                                Text("Participants:", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(8.dp))
                                LazyVerticalGrid(
                                    columns = GridCells.Adaptive(minSize = 100.dp),
                                    modifier = Modifier
                                        .weight(0.5f) // Participant grid takes proportion of space
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    items(currentState.participants) { participant ->
                                        VideoParticipant(
                                            user = participant,
                                            isCameraOn = participant.isCameraOn,
                                            isMicOn = participant.isMicOn,
                                            isDeafened = getParticipantDeafenStatus(participant.userId, participant.isDeafened),
                                            previewView = if (participant.userId == localUserId) previewView else null
                                        )
                                    }
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .weight(0.5f) // Maintain layout balance
                                        .fillMaxWidth()
                                        .padding(8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("No participants to display.")
                                }
                            }
                        }
                    } else {
                        // Default view: Participant grid fills the whole space
                        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Top) {
                            if (currentState.participants.isNotEmpty()) {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(2),
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 4.dp), // fillMaxSize is ok here
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    items(currentState.participants) { participant ->
                                        VideoParticipant(
                                            user = participant,
                                            isCameraOn = participant.isCameraOn,
                                            isMicOn = participant.isMicOn,
                                            isDeafened = getParticipantDeafenStatus(participant.userId, participant.isDeafened),
                                            previewView = if (participant.userId == localUserId) previewView else null
                                        )
                                    }
                                }
                            } else {
                                Box(modifier = Modifier.weight(1f).fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text("No participants in the call.")
                                }
                            }
                        }
                    }
                }
                is VideoScreenState.Loading -> {
                    CircularProgressIndicator()
                    Text("Joining call...", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 8.dp))
                }
                is VideoScreenState.Error -> {
                    Text(currentState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyLarge)
                    LaunchedEffect(currentState.message) {
                        snackbarHostState.showSnackbar(message = "Error: ${currentState.message}", duration = SnackbarDuration.Long)
                    }
                }
                is VideoScreenState.Connecting -> {
                    CircularProgressIndicator()
                    Text("Connecting...", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 8.dp))
                }
                is VideoScreenState.Idle -> {
                    Text("Video call ended or not started.", style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP || event == Lifecycle.Event.ON_DESTROY) {
                val currentVideoState = videoViewModel.videoState.value
                if (currentVideoState is VideoScreenState.Connected && currentVideoState.isScreenSharing) {
                    val localUserId = videoViewModel.getLocalUserId()
                    if (currentVideoState.participants.find { it.userId == localUserId }?.isSharingScreen == true) {
                        Log.d(TAG, "Lifecycle event \${event.name}: Clearing previewSurface and notifying service as local user is sharing.")
                        ScreenCaptureService.previewSurface = null
                        Intent(context, ScreenCaptureService::class.java).also {
                            it.action = ScreenCaptureService.ACTION_SET_SURFACE
                            context.startService(it)
                        }
                    }
                }
                if (currentVideoState is VideoScreenState.Connected && currentVideoState.isCameraOn) {
                    if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                        Log.d(TAG, "Lifecycle event \${event.name}: Stopping camera preview as local user camera is on.")
                        videoViewModel.onCameraToggle(false, lifecycleOwner, previewView)
                    }
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            val currentVideoState = videoViewModel.videoState.value
            if (currentVideoState is VideoScreenState.Connected && currentVideoState.isScreenSharing) {
                val localUserId = videoViewModel.getLocalUserId()
                if (currentVideoState.participants.find { it.userId == localUserId }?.isSharingScreen == true) {
                    Log.d(TAG, "VideoCallScreen onDispose: Clearing previewSurface and notifying service as local user is sharing.")
                    ScreenCaptureService.previewSurface = null
                    Intent(context, ScreenCaptureService::class.java).also {
                        it.action = ScreenCaptureService.ACTION_SET_SURFACE
                        context.startService(it)
                    }
                }
            }
            if (currentVideoState is VideoScreenState.Connected && currentVideoState.isCameraOn) {
                Log.d(TAG, "VideoCallScreen onDispose: Ensuring camera is toggled off.")
                videoViewModel.onCameraToggle(false, lifecycleOwner, previewView)
            }
        }
    }
}
