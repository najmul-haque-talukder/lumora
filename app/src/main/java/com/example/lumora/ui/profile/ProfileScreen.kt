package com.example.lumora.ui.profile

import androidx.camera.core.CameraSelector
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lumora.data.model.AspectRatioOption
import com.example.lumora.data.model.ExportQuality
import com.example.lumora.data.model.FlashMode
import com.example.lumora.data.model.GridOverlayType
import com.example.lumora.data.model.ThemePreference
import com.example.lumora.ui.theme.LumoraBorder
import com.example.lumora.ui.theme.LumoraDarkBg
import com.example.lumora.ui.theme.LumoraGold
import com.example.lumora.ui.theme.LumoraSurface
import com.example.lumora.ui.theme.LumoraTextLight
import com.example.lumora.ui.theme.LumoraTextMuted
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    var isRatioMenuExpanded by remember { mutableStateOf(false) }
    var isGridMenuExpanded by remember { mutableStateOf(false) }
    var isFlashMenuExpanded by remember { mutableStateOf(false) }
    var isQualityMenuExpanded by remember { mutableStateOf(false) }
    var isThemeMenuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LumoraDarkBg)
    ) {
        // Top Bar
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = LumoraSurface,
                titleContentColor = LumoraTextLight
            ),
            title = {
                Text(
                    text = "Profile & Settings",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = LumoraTextLight
                )
            },
            actions = {
                IconButton(onClick = { viewModel.toggleAboutDialog(true) }) {
                    Icon(Icons.Rounded.Info, contentDescription = "About", tint = LumoraGold)
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp)
        ) {
            // LUMORA Header Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = LumoraSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, LumoraBorder, RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .background(LumoraGold.copy(alpha = 0.15f), CircleShape)
                            .border(2.dp, LumoraGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoCamera,
                            contentDescription = "LUMORA Logo",
                            tint = LumoraGold,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "LUMORA",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = LumoraGold,
                        letterSpacing = 2.sp
                    )

                    Text(
                        text = "Every Frame Tells a Story",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = LumoraTextMuted,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Stats overview row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ProfileStatItem(
                            value = "${uiState.totalPhotosCaptured}",
                            label = "Captures"
                        )
                        ProfileStatItem(
                            value = "${uiState.totalSavedProjects}",
                            label = "Projects"
                        )
                        ProfileStatItem(
                            value = formatBytes(uiState.cacheSizeBytes),
                            label = "Storage"
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Section 1: Camera & Shooting Defaults
            SectionHeader(title = "Camera & Shooting Defaults", icon = Icons.Rounded.CameraAlt)

            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = LumoraSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, LumoraBorder, RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    // Default Lens
                    SettingRow(
                        label = "Default Lens",
                        subtitle = if (uiState.defaultCameraLens == CameraSelector.LENS_FACING_BACK) "Rear Camera" else "Front Camera"
                    ) {
                        Switch(
                            checked = uiState.defaultCameraLens == CameraSelector.LENS_FACING_BACK,
                            onCheckedChange = { isRear ->
                                viewModel.setDefaultCameraLens(
                                    if (isRear) CameraSelector.LENS_FACING_BACK else CameraSelector.LENS_FACING_FRONT
                                )
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = LumoraDarkBg,
                                checkedTrackColor = LumoraGold
                            )
                        )
                    }

                    // Default Aspect Ratio
                    SettingDropdownRow(
                        label = "Default Aspect Ratio",
                        currentValue = uiState.userPreferences.aspectRatio.label,
                        isExpanded = isRatioMenuExpanded,
                        onExpandChange = { isRatioMenuExpanded = it }
                    ) {
                        AspectRatioOption.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.label, color = LumoraTextLight) },
                                onClick = {
                                    viewModel.setAspectRatio(option)
                                    isRatioMenuExpanded = false
                                }
                            )
                        }
                    }

                    // Default Grid Overlay
                    SettingDropdownRow(
                        label = "Default Grid Overlay",
                        currentValue = uiState.userPreferences.gridOverlayType.label,
                        isExpanded = isGridMenuExpanded,
                        onExpandChange = { isGridMenuExpanded = it }
                    ) {
                        GridOverlayType.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.label, color = LumoraTextLight) },
                                onClick = {
                                    viewModel.setGridOverlayType(option)
                                    isGridMenuExpanded = false
                                }
                            )
                        }
                    }

                    // Default Flash Mode
                    SettingDropdownRow(
                        label = "Default Flash Mode",
                        currentValue = uiState.userPreferences.flashMode.name,
                        isExpanded = isFlashMenuExpanded,
                        onExpandChange = { isFlashMenuExpanded = it }
                    ) {
                        FlashMode.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.name, color = LumoraTextLight) },
                                onClick = {
                                    viewModel.setFlashMode(option)
                                    isFlashMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Section 2: Filter Defaults
            SectionHeader(title = "Filter & Render Preferences", icon = Icons.Rounded.Tune)

            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = LumoraSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, LumoraBorder, RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Default Filter Intensity", color = LumoraTextLight, fontSize = 14.sp)
                        Text(
                            text = "${(uiState.userPreferences.defaultFilterIntensity * 100).toInt()}%",
                            color = LumoraGold,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Slider(
                        value = uiState.userPreferences.defaultFilterIntensity,
                        onValueChange = { viewModel.setDefaultFilterIntensity(it) },
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = LumoraGold,
                            activeTrackColor = LumoraGold,
                            inactiveTrackColor = LumoraBorder
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Section 3: Export Quality & Storage
            SectionHeader(title = "Export & Storage", icon = Icons.Rounded.HighQuality)

            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = LumoraSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, LumoraBorder, RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    SettingDropdownRow(
                        label = "Export Image Quality",
                        currentValue = uiState.userPreferences.exportQuality.label,
                        isExpanded = isQualityMenuExpanded,
                        onExpandChange = { isQualityMenuExpanded = it }
                    ) {
                        ExportQuality.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.label, color = LumoraTextLight) },
                                onClick = {
                                    viewModel.setExportQuality(option)
                                    isQualityMenuExpanded = false
                                }
                            )
                        }
                    }

                    SettingDropdownRow(
                        label = "Theme Preference",
                        currentValue = uiState.userPreferences.themePreference.label,
                        isExpanded = isThemeMenuExpanded,
                        onExpandChange = { isThemeMenuExpanded = it }
                    ) {
                        ThemePreference.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.label, color = LumoraTextLight) },
                                onClick = {
                                    viewModel.setThemePreference(option)
                                    isThemeMenuExpanded = false
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "Cache Storage", color = LumoraTextLight, fontSize = 14.sp)
                            Text(text = formatBytes(uiState.cacheSizeBytes), color = LumoraTextMuted, fontSize = 12.sp)
                        }
                        Button(
                            onClick = { viewModel.clearCache() },
                            enabled = !uiState.isClearingCache,
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.85f), contentColor = Color.White),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Rounded.CleaningServices, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Clear Cache", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Footer Version Info
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "LUMORA v1.0.0",
                    fontSize = 12.sp,
                    color = LumoraTextMuted,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "Crafted with passion for Analog Film & Photography",
                    fontSize = 11.sp,
                    color = LumoraTextMuted.copy(alpha = 0.6f)
                )
            }
        }
    }

    // About Dialog
    if (uiState.showAboutDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.toggleAboutDialog(false) },
            containerColor = LumoraSurface,
            title = {
                Text(text = "About LUMORA", color = LumoraGold, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            },
            text = {
                Column {
                    Text(
                        text = "LUMORA is an expressive analog photo studio & film engine app built with Jetpack Compose, CameraX, and high-fidelity real-time shaders.",
                        color = LumoraTextLight,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = "Version: 1.0.0", color = LumoraTextMuted, fontSize = 12.sp)
                    Text(text = "License: Open Source", color = LumoraTextMuted, fontSize = 12.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.toggleAboutDialog(false) }) {
                    Text("Close", color = LumoraGold, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun ProfileStatItem(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = LumoraGold,
            fontFamily = FontFamily.Monospace
        )
        Text(
            text = label,
            fontSize = 11.sp,
            color = LumoraTextMuted
        )
    }
}

@Composable
private fun SectionHeader(title: String, icon: ImageVector) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = LumoraGold, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = LumoraTextLight
        )
    }
}

@Composable
private fun SettingRow(
    label: String,
    subtitle: String? = null,
    content: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, fontSize = 14.sp, color = LumoraTextLight)
            if (subtitle != null) {
                Text(text = subtitle, fontSize = 11.sp, color = LumoraTextMuted)
            }
        }
        content()
    }
}

@Composable
private fun SettingDropdownRow(
    label: String,
    currentValue: String,
    isExpanded: Boolean,
    onExpandChange: (Boolean) -> Unit,
    items: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 14.sp, color = LumoraTextLight)
        Box {
            OutlinedButton(
                onClick = { onExpandChange(true) },
                border = androidx.compose.foundation.BorderStroke(1.dp, LumoraBorder),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(text = currentValue, color = LumoraGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            DropdownMenu(
                expanded = isExpanded,
                onDismissRequest = { onExpandChange(false) },
                modifier = Modifier.background(LumoraSurface)
            ) {
                items()
            }
        }
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0) return "0 KB"
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    return if (mb >= 1.0) {
        String.format(Locale.US, "%.1f MB", mb)
    } else {
        String.format(Locale.US, "%.0f KB", kb)
    }
}
