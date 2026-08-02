package com.fusion.provideo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.fusion.provideo.viewmodel.CameraViewModel
import com.fusion.provideo.viewmodel.CameraUiState

/**
 * Settings screen for configuring default video recording options
 */
@Composable
fun SettingsScreen(
    viewModel: CameraViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
            Text(
                text = "Settings",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Divider(color = Color.DarkGray)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Video Quality Section
            item { SettingsSectionTitle("Video Quality") }
            
            item {
                ResolutionSelector(
                    currentResolution = uiState.resolution,
                    onResolutionSelected = viewModel::setResolution
                )
            }
            
            item {
                FpsSelector(
                    currentFps = uiState.fps,
                    onFpsSelected = viewModel::setFps
                )
            }
            
            item {
                CodecSelector(
                    currentCodec = uiState.codec,
                    onCodecSelected = viewModel::setCodec
                )
            }
            
            item {
                BitrateSelector(
                    currentBitrate = uiState.bitrateMbps,
                    onBitrateSelected = viewModel::setBitrate
                )
            }

            // Stabilization Section
            item { SettingsSectionTitle("Stabilization") }
            
            item {
                EisSelector(
                    currentEisMode = uiState.eisMode,
                    onEisModeSelected = viewModel::setEisMode
                )
            }

            // UI Preferences Section
            item { SettingsSectionTitle("UI Preferences") }
            
            item {
                ToggleSetting(
                    title = "Show Grid",
                    subtitle = "Display 3x3 rule of thirds grid",
                    checked = uiState.showGrid,
                    onCheckedChange = { viewModel.toggleGrid() }
                )
            }
            
            item {
                ToggleSetting(
                    title = "Show Histogram",
                    subtitle = "Display real-time exposure histogram",
                    checked = uiState.showHistogram,
                    onCheckedChange = { viewModel.toggleHistogram() }
                )
            }
            
            item {
                ToggleSetting(
                    title = "Focus Peaking",
                    subtitle = "Highlight in-focus edges",
                    checked = uiState.showFocusPeaking,
                    onCheckedChange = { viewModel.toggleFocusPeaking() }
                )
            }
            
            item {
                ToggleSetting(
                    title = "Zebra Stripes",
                    subtitle = "Show overexposed areas",
                    checked = uiState.showZebra,
                    onCheckedChange = { viewModel.toggleZebra() }
                )
            }
            
            item {
                ToggleSetting(
                    title = "Level Indicator",
                    subtitle = "Show device tilt indicator",
                    checked = uiState.showLevelIndicator,
                    onCheckedChange = { viewModel.toggleLevelIndicator() }
                )
            }
        }
    }
}

@Composable
private fun SettingsSectionTitle(title: String) {
    Text(
        text = title,
        color = Color.Gray,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(vertical = 8.dp)
    )
}

@Composable
private fun ResolutionSelector(
    currentResolution: VideoResolution,
    onResolutionSelected: (VideoResolution) -> Unit
) {
    SettingsCard {
        Text("Resolution", color = Color.White, fontSize = 16.sp)
        Spacer(modifier = Modifier.width(16.dp))
        Row {
            VideoResolution.ALL.forEach { resolution ->
                FilterChip(
                    selected = currentResolution == resolution,
                    onClick = { onResolutionSelected(resolution) },
                    label = { Text(resolution.displayName, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color.Blue
                    ),
                    modifier = Modifier.padding(end = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun FpsSelector(
    currentFps: Int,
    onFpsSelected: (Int) -> Unit
) {
    SettingsCard {
        Text("Frame Rate", color = Color.White, fontSize = 16.sp)
        Spacer(modifier = Modifier.width(16.dp))
        Row {
            listOf(24, 25, 30, 50, 60).forEach { fps ->
                FilterChip(
                    selected = currentFps == fps,
                    onClick = { onFpsSelected(fps) },
                    label = { Text("$fps", fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color.Blue
                    ),
                    modifier = Modifier.padding(end = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun CodecSelector(
    currentCodec: VideoCodec,
    onCodecSelected: (VideoCodec) -> Unit
) {
    SettingsCard {
        Text("Codec", color = Color.White, fontSize = 16.sp)
        Spacer(modifier = Modifier.width(16.dp))
        Row {
            VideoCodec.entries.forEach { codec ->
                FilterChip(
                    selected = currentCodec == codec,
                    onClick = { onCodecSelected(codec) },
                    label = { Text(codec.displayName, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color.Blue
                    ),
                    modifier = Modifier.padding(end = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun BitrateSelector(
    currentBitrate: Int,
    onBitrateSelected: (Int) -> Unit
) {
    SettingsCard {
        Text("Bitrate (Mbps)", color = Color.White, fontSize = 16.sp)
        Spacer(modifier = Modifier.width(16.dp))
        FlowRow {
            listOf(50, 75, 100, 125, 150, 175, 200, 250).forEach { bitrate ->
                FilterChip(
                    selected = currentBitrate == bitrate,
                    onClick = { onBitrateSelected(bitrate) },
                    label = { Text("$bitrate", fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color.Blue
                    ),
                    modifier = Modifier.padding(end = 4.dp, bottom = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun EisSelector(
    currentEisMode: EISMode,
    onEisModeSelected: (EISMode) -> Unit
) {
    SettingsCard {
        Text("EIS Mode", color = Color.White, fontSize = 16.sp)
        Spacer(modifier = Modifier.width(16.dp))
        Row {
            EISMode.entries.forEach { mode ->
                FilterChip(
                    selected = currentEisMode == mode,
                    onClick = { onEisModeSelected(mode) },
                    label = { Text(mode.displayName, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color.Blue
                    ),
                    modifier = Modifier.padding(end = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun ToggleSetting(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.DarkGray)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = Color.White, fontSize = 16.sp)
                Text(subtitle, color = Color.Gray, fontSize = 12.sp)
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.Blue,
                    checkedTrackColor = Color.Blue.copy(alpha = 0.5f)
                )
            )
        }
    }
}

@Composable
private fun SettingsCard(content: @Composable RowScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.DarkGray)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            content()
        }
    }
}
