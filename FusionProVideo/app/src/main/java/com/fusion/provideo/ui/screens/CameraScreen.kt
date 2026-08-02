package com.fusion.provideo.ui.screens

import androidx.camera.core.CameraSelector
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.fusion.provideo.domain.model.EISMode
import com.fusion.provideo.domain.model.VideoCodec
import com.fusion.provideo.domain.model.VideoResolution
import com.fusion.provideo.ui.components.AudioLevelMeter
import com.fusion.provideo.viewmodel.CameraViewModel
import com.fusion.provideo.viewmodel.CameraUiState

/**
 * Main camera screen with professional cinema interface
 */
@Composable
fun CameraScreen(
    viewModel: CameraViewModel = hiltViewModel(),
    onNavigateToGallery: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Camera Preview would be rendered here via AndroidView
        
        // Top Bar
        TopBar(
            uiState = uiState,
            onToggleHistogram = viewModel::toggleHistogram,
            modifier = Modifier.align(Alignment.TopCenter)
        )
        
        // Bottom Controls
        BottomControls(
            uiState = uiState,
            onStartRecording = viewModel::startRecording,
            onStopRecording = viewModel::stopRecording,
            onNavigateToGallery = onNavigateToGallery,
            onNavigateToSettings = onNavigateToSettings,
            onSetResolution = viewModel::setResolution,
            onSetFps = viewModel::setFps,
            onSetCodec = viewModel::setCodec,
            onSetBitrate = viewModel::setBitrate,
            onSetEisMode = viewModel::setEisMode,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
        
        // Manual Controls Overlay (shown when expanded)
        if (uiState.manualISO != null || uiState.manualShutterSpeed != null) {
            ManualControlsOverlay(
                uiState = uiState,
                onSetISO = viewModel::setManualISO,
                onSetShutterSpeed = viewModel::setManualShutterSpeed,
                onSetWB = viewModel::setManualWB,
                onSetFocusDistance = viewModel::setManualFocusDistance,
                onSetExposureCompensation = viewModel::setExposureCompensation,
                onToggleAELock = viewModel::toggleAELock,
                onToggleAFLock = viewModel::toggleAFLock,
                modifier = Modifier.align(Alignment.CenterStart)
            )
        }
        
        // Grid Overlay
        if (uiState.showGrid) {
            GridOverlay(modifier = Modifier.fillMaxSize())
        }
        
        // Level Indicator
        if (uiState.showLevelIndicator) {
            LevelIndicator(modifier = Modifier.align(Alignment.TopEnd))
        }
        
        // Histogram
        if (uiState.showHistogram) {
            HistogramOverlay(modifier = Modifier.align(Alignment.TopStart))
        }
    }
}

@Composable
private fun TopBar(
    uiState: CameraUiState,
    onToggleHistogram: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(12.dp)
            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Resolution & FPS
        Column {
            Text(
                text = "${uiState.resolution.displayName}",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${uiState.fps} fps",
                color = Color.Gray,
                fontSize = 12.sp
            )
        }
        
        // Audio Meter
        AudioLevelMeter(
            modifier = Modifier
                .width(100.dp)
                .height(30.dp)
        )
        
        // Battery & Storage
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "🔋 ${uiState.batteryLevel}%",
                color = Color.White,
                fontSize = 12.sp
            )
            Text(
                text = formatStorageBytes(uiState.remainingStorageBytes),
                color = Color.Gray,
                fontSize = 11.sp
            )
        }
        
        // Histogram Toggle
        IconButton(onClick = onToggleHistogram) {
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Default.BarChart,
                contentDescription = "Histogram",
                tint = if (uiState.showHistogram) Color.Yellow else Color.White
            )
        }
    }
}

@Composable
private fun BottomControls(
    uiState: CameraUiState,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onNavigateToGallery: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onSetResolution: (VideoResolution) -> Unit,
    onSetFps: (Int) -> Unit,
    onSetCodec: (VideoCodec) -> Unit,
    onSetBitrate: (Int) -> Unit,
    onSetEisMode: (EISMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.Black.copy(alpha = 0.8f))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Quick Settings Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            QuickSettingChip("RES", uiState.resolution.displayName) {
                // Show resolution picker dialog
            }
            QuickSettingChip("FPS", "${uiState.fps}") {
                // Show FPS picker dialog
            }
            QuickSettingChip("CODEC", uiState.codec.displayName) {
                // Show codec picker dialog
            }
            QuickSettingChip("BITRATE", "${uiState.bitrateMbps}M") {
                // Show bitrate picker dialog
            }
            QuickSettingChip("EIS", uiState.eisMode.displayName) {
                // Show EIS picker dialog
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Main Controls Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Gallery Button
            IconButton(
                onClick = onNavigateToGallery,
                modifier = Modifier.size(48.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color.DarkGray, RoundedCornerShape(4.dp))
                )
            }
            
            // Record Button
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .then(
                        if (uiState.isRecording) {
                            Modifier.border(4.dp, Color.Red, CircleShape)
                        } else {
                            Modifier
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Button(
                    onClick = {
                        if (uiState.isRecording) onStopRecording() else onStartRecording()
                    },
                    modifier = Modifier.size(72.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (uiState.isRecording) Color.DarkGray else Color.Transparent
                    ),
                    border = BorderStroke(3.dp, Color.White)
                ) {
                    if (uiState.isRecording) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(Color.Red)
                        )
                    }
                }
            }
            
            // Settings Button
            IconButton(
                onClick = onNavigateToSettings,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
        
        // Recording Timer
        if (uiState.isRecording) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = formatRecordingTime(uiState.recordingTimeMs),
                color = Color.Red,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun QuickSettingChip(label: String, value: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(70.dp)
            .height(50.dp),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.DarkGray),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                color = Color.Gray,
                fontSize = 9.sp
            )
            Text(
                text = value,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ManualControlsOverlay(
    uiState: CameraUiState,
    onSetISO: (Int?) -> Unit,
    onSetShutterSpeed: (Long?) -> Unit,
    onSetWB: (Int?) -> Unit,
    onSetFocusDistance: (Float?) -> Unit,
    onSetExposureCompensation: (Float) -> Unit,
    onToggleAELock: () -> Unit,
    onToggleAFLock: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
            .padding(12.dp)
            .width(200.dp)
    ) {
        Text("MANUAL", color = Color.Yellow, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        
        // ISO Control
        Text("ISO: ${uiState.manualISO ?: "AUTO"}", color = Color.White, fontSize = 11.sp)
        
        // Shutter Speed
        Text(
            "Shutter: ${uiState.manualShutterSpeed?.let { "1/${it}s" } ?: "AUTO"}",
            color = Color.White,
            fontSize = 11.sp
        )
        
        // White Balance
        Text("WB: ${uiState.manualWB ?: "AUTO"}K", color = Color.White, fontSize = 11.sp)
        
        // Focus
        Text(
            "Focus: ${uiState.manualFocusDistance?.let { "%.2fm".format(it) } ?: "AF"}",
            color = Color.White,
            fontSize = 11.sp
        )
        
        // EV Compensation
        Text("EV: ${uiState.exposureCompensation}", color = Color.White, fontSize = 11.sp)
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Lock Buttons
        Row {
            FilterChip(
                selected = uiState.isAELocked,
                onClick = onToggleAELock,
                label = { Text("AE", fontSize = 10.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color.Yellow
                )
            )
            Spacer(modifier = Modifier.width(4.dp))
            FilterChip(
                selected = uiState.isAFLocked,
                onClick = onToggleAFLock,
                label = { Text("AF", fontSize = 10.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color.Yellow
                )
            )
        }
    }
}

@Composable
private fun GridOverlay(modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        // Draw 3x3 grid lines
        // This is a simplified representation - actual implementation would use Canvas
    }
}

@Composable
private fun LevelIndicator(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(60.dp)
            .background(Color.Black.copy(alpha = 0.5f), CircleShape)
    ) {
        // Level indicator bubble visualization
    }
}

@Composable
private fun HistogramOverlay(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(120.dp)
            .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
            .padding(8.dp)
    ) {
        // Histogram visualization would go here
        Text("Histogram", color = Color.White, fontSize = 10.sp)
    }
}

private fun formatStorageBytes(bytes: Long): String {
    return when {
        bytes > 1_000_000_000L -> "%.1f GB".format(bytes / 1_000_000_000.0)
        bytes > 1_000_000L -> "%.1f MB".format(bytes / 1_000_000.0)
        bytes > 1_000L -> "%.1f KB".format(bytes / 1_000.0)
        else -> "$bytes B"
    }
}

private fun formatRecordingTime(timeMs: Long): String {
    val seconds = timeMs / 1000
    val minutes = seconds / 60
    val hours = minutes / 60
    
    return when {
        hours > 0 -> "%02d:%02d:%02d".format(hours, minutes % 60, seconds % 60)
        else -> "%02d:%02d".format(minutes % 60, seconds % 60)
    }
}
