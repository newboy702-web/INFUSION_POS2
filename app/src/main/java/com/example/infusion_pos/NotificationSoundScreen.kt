package com.example.infusion_pos

import android.app.Activity
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun NotificationSoundScreen(
    prefsManager: AppPreferencesManager,
    uiScale: Float,
    subScreen: String = "NOTIFICATION_SOUND",
    onNavigateSubScreen: (String) -> Unit = {},
    onBack: () -> Unit,
    onShowNotification: (String) -> Unit
) {
    when (subScreen) {
        "SOUND_SELECTION" -> NotificationSoundSelectionSubpage(
            prefsManager = prefsManager,
            uiScale = uiScale,
            onBack = onBack,
            onShowNotification = onShowNotification
        )
        "HAPTIC_TRIGGERS" -> HapticAndEventTriggersSubpage(
            prefsManager = prefsManager,
            uiScale = uiScale,
            onBack = onBack,
            onShowNotification = onShowNotification
        )
        "MULTI_DEVICE_ALERTS" -> MultiDeviceOrderAlertsSubpage(
            prefsManager = prefsManager,
            uiScale = uiScale,
            onBack = onBack,
            onShowNotification = onShowNotification
        )
        else -> SoundAndVibrationMainScreen(
            prefsManager = prefsManager,
            uiScale = uiScale,
            onNavigateSubScreen = onNavigateSubScreen,
            onBack = onBack,
            onShowNotification = onShowNotification
        )
    }
}

@Composable
fun SoundAndVibrationMainScreen(
    prefsManager: AppPreferencesManager,
    uiScale: Float,
    onNavigateSubScreen: (String) -> Unit,
    onBack: () -> Unit,
    onShowNotification: (String) -> Unit
) {
    val context = LocalContext.current
    val soundManager = remember { SoundManager(context) }

    var soundEffectsEnabled by rememberSaveable { mutableStateOf(prefsManager.getSoundEffectsEnabled()) }
    var vibrationEnabled by rememberSaveable { mutableStateOf(prefsManager.isVibrationEnabled()) }
    var soundVolume by rememberSaveable { mutableFloatStateOf(prefsManager.getSoundVolume()) }

    val selectedSoundChoice = prefsManager.getSelectedSoundChoice()
    val customSoundUri = prefsManager.getCustomSoundUri()

    val soundDisplayName = when (selectedSoundChoice) {
        "cash_register" -> "Cash Register"
        "soft_chime" -> "Soft Chime"
        "pop" -> "Pop"
        "silent" -> "Silent"
        "system_default" -> "System Default"
        "custom", "system_picked" -> "Custom / System Picked"
        else -> "Café Bell (Default)"
    }

    val vibIntensity = prefsManager.getVibrationIntensity()
    val vibIntensityName = when (vibIntensity) {
        "LIGHT" -> "Subtle Pulse"
        "STRONG" -> "Strong Pulse"
        "DOUBLE_PULSE" -> "Double Pulse"
        else -> "Standard"
    }

    val stationName = prefsManager.getStationName()
    val isMultiAlerts = prefsManager.isMultiDeviceOrderAlertsEnabled()
    val isUdp = prefsManager.isUdpBroadcastEnabled()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = (16 * uiScale).dp, end = (16 * uiScale).dp, top = (4 * uiScale).dp, bottom = (16 * uiScale).dp),
        verticalArrangement = Arrangement.spacedBy((14 * uiScale).dp)
    ) {
        // Card 1: Master Switches
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier.padding((16 * uiScale).dp),
                verticalArrangement = Arrangement.spacedBy((12 * uiScale).dp)
            ) {
                Text(
                    text = "General Controls",
                    fontSize = (15 * uiScale).sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = "Sound Effects",
                            fontSize = (13.5 * uiScale).sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Play audio chime when orders are received, saved, or charged",
                            fontSize = (11.5 * uiScale).sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = soundEffectsEnabled,
                        onCheckedChange = { isChecked ->
                            soundEffectsEnabled = isChecked
                            prefsManager.setSoundEffectsEnabled(isChecked)
                            if (isChecked) {
                                soundManager.playSound(selectedSoundChoice, customSoundUri, soundVolume, true)
                            }
                            onShowNotification(if (isChecked) "Sound effects enabled!" else "Sound effects disabled.")
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = MaterialTheme.colorScheme.primary)
                    )
                }

                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = "Tactile Vibrations",
                            fontSize = (13.5 * uiScale).sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Enable haptic feedback on button taps, items, & alerts",
                            fontSize = (11.5 * uiScale).sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = vibrationEnabled,
                        onCheckedChange = { isChecked ->
                            vibrationEnabled = isChecked
                            prefsManager.setVibrationEnabled(isChecked)
                            if (isChecked) {
                                soundManager.vibrateDevice(durationMs = 120, prefsManager = prefsManager)
                            }
                            onShowNotification(if (isChecked) "Vibrations enabled!" else "Vibrations disabled.")
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = MaterialTheme.colorScheme.primary)
                    )
                }
            }
        }

        // Card 2: Volume Settings
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier.padding((16 * uiScale).dp),
                verticalArrangement = Arrangement.spacedBy((12 * uiScale).dp)
            ) {
                Text(
                    text = "Volume Settings",
                    fontSize = (15 * uiScale).sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Alert & Chime Volume",
                            fontSize = (13.5 * uiScale).sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${(soundVolume * 100).toInt()}%",
                            fontSize = (13.5 * uiScale).sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height((4 * uiScale).dp))
                    Slider(
                        value = soundVolume,
                        onValueChange = { newVol ->
                            soundVolume = newVol
                            prefsManager.setSoundVolume(newVol)
                        },
                        onValueChangeFinished = {
                            soundManager.playSound(selectedSoundChoice, customSoundUri, soundVolume, soundEffectsEnabled)
                        },
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = soundVolume == 0f,
                            onClick = {
                                soundVolume = 0f
                                prefsManager.setSoundVolume(0f)
                            },
                            label = { Text("Mute", fontSize = (11 * uiScale).sp) }
                        )
                        FilterChip(
                            selected = soundVolume > 0.4f && soundVolume < 0.6f,
                            onClick = {
                                soundVolume = 0.5f
                                prefsManager.setSoundVolume(0.5f)
                                soundManager.playSound(selectedSoundChoice, customSoundUri, 0.5f, soundEffectsEnabled)
                            },
                            label = { Text("50%", fontSize = (11 * uiScale).sp) }
                        )
                        FilterChip(
                            selected = soundVolume == 1.0f,
                            onClick = {
                                soundVolume = 1.0f
                                prefsManager.setSoundVolume(1.0f)
                                soundManager.playSound(selectedSoundChoice, customSoundUri, 1.0f, soundEffectsEnabled)
                            },
                            label = { Text("100%", fontSize = (11 * uiScale).sp) }
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            soundManager.playSound(selectedSoundChoice, customSoundUri, soundVolume, soundEffectsEnabled)
                        },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("Test Sound", fontSize = (12 * uiScale).sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Subpages Navigation Menu Card
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
        ) {
            Column(modifier = Modifier.padding((16 * uiScale).dp)) {
                Text(
                    text = "Detailed Sound, Haptics & Sync Subpages",
                    fontSize = (15 * uiScale).sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height((12 * uiScale).dp))

                // Subpage 1: Notification Sound Selection
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onNavigateSubScreen("SOUND_SELECTION") }
                        .padding(vertical = (10 * uiScale).dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy((12 * uiScale).dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size((40 * uiScale).dp)
                                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.payments_24),
                                contentDescription = "Sound Selection",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size((22 * uiScale).dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Notification Sound Selection",
                                fontSize = (14 * uiScale).sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height((2 * uiScale).dp))
                            Text(
                                text = "Tone: $soundDisplayName • Custom audio & ringtones",
                                fontSize = (12 * uiScale).sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text("›", fontSize = (22 * uiScale).sp, fontWeight = FontWeight.Light, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                // Subpage 2: Haptics & Event Triggers
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onNavigateSubScreen("HAPTIC_TRIGGERS") }
                        .padding(vertical = (10 * uiScale).dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy((12 * uiScale).dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size((40 * uiScale).dp)
                                .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.bolt),
                                contentDescription = "Haptics & Triggers",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size((22 * uiScale).dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Haptic & Event Triggers",
                                fontSize = (14 * uiScale).sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height((2 * uiScale).dp))
                            Text(
                                text = "Intensity: $vibIntensityName • Save & Charge haptics",
                                fontSize = (12 * uiScale).sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text("›", fontSize = (22 * uiScale).sp, fontWeight = FontWeight.Light, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                // Subpage 3: Multi-Device Order Alerts & Station Identity
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onNavigateSubScreen("MULTI_DEVICE_ALERTS") }
                        .padding(vertical = (10 * uiScale).dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy((12 * uiScale).dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size((40 * uiScale).dp)
                                .background(MaterialTheme.colorScheme.tertiaryContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.cloud_sync),
                                contentDescription = "Multi-Device Alerts",
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size((22 * uiScale).dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Multi-Device Order Alerts & Station Identity",
                                fontSize = (14 * uiScale).sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height((2 * uiScale).dp))
                            val alertStatusText = if (isMultiAlerts) "Alerts ON" else "Alerts Muted"
                            val udpStatusText = if (isUdp) "LAN UDP Active" else "UDP Muted"
                            Text(
                                text = "$stationName • $alertStatusText • $udpStatusText",
                                fontSize = (12 * uiScale).sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text("›", fontSize = (22 * uiScale).sp, fontWeight = FontWeight.Light, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun NotificationSoundSelectionSubpage(
    prefsManager: AppPreferencesManager,
    uiScale: Float,
    onBack: () -> Unit,
    onShowNotification: (String) -> Unit
) {
    val context = LocalContext.current
    val soundManager = remember { SoundManager(context) }

    var selectedSoundChoice by rememberSaveable { mutableStateOf(prefsManager.getSelectedSoundChoice()) }
    var customSoundUri by rememberSaveable { mutableStateOf(prefsManager.getCustomSoundUri()) }
    val soundVolume = prefsManager.getSoundVolume()
    val soundEffectsEnabled = prefsManager.getSoundEffectsEnabled()

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
            prefsManager.setCustomSoundUri(uri.toString())
            prefsManager.setSelectedSoundChoice("custom")
            selectedSoundChoice = "custom"
            customSoundUri = uri.toString()
            soundManager.playSound("custom", uri.toString(), soundVolume, soundEffectsEnabled)
            onShowNotification("Custom audio file selected & previewed!")
        }
    }

    val systemSoundPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri = result.data?.getParcelableExtra<Uri>(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            if (uri != null) {
                try {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                val uriStr = uri.toString()
                prefsManager.setCustomSoundUri(uriStr)
                prefsManager.setSelectedSoundChoice("system_picked")
                selectedSoundChoice = "system_picked"
                customSoundUri = uriStr
                soundManager.playSound("system_picked", uriStr, soundVolume, soundEffectsEnabled)
                onShowNotification("System sound selected & previewed!")
            } else {
                prefsManager.setSelectedSoundChoice("silent")
                selectedSoundChoice = "silent"
                onShowNotification("Silent selected.")
            }
        }
    }

    val chimeOptions = listOf(
        Triple("order_chime", "Café Bell (Default)", "Standard POS receipt notification"),
        Triple("system_default", "System Default", "Default notification sound of your device"),
        Triple("cash_register", "Cash Register", "Classic mechanical register ring"),
        Triple("soft_chime", "Soft Chime", "Subtle melodic tone"),
        Triple("pop", "Pop", "Quick sharp chime"),
        Triple("silent", "Silent", "Mute all alert sounds")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = (16 * uiScale).dp, end = (16 * uiScale).dp, top = (4 * uiScale).dp, bottom = (16 * uiScale).dp),
        verticalArrangement = Arrangement.spacedBy((14 * uiScale).dp)
    ) {
        // Back Button Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(
                onClick = onBack,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text("← Back to Sound and Vibrations", fontSize = (12 * uiScale).sp, fontWeight = FontWeight.SemiBold)
            }
            OutlinedButton(
                onClick = {
                    soundManager.playSound(selectedSoundChoice, customSoundUri, soundVolume, soundEffectsEnabled)
                },
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text("Test Sound", fontSize = (12 * uiScale).sp, fontWeight = FontWeight.Bold)
            }
        }

        // Notification Sound Selection Card
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
        ) {
            Column(modifier = Modifier.padding((16 * uiScale).dp)) {
                Text(
                    text = "Notification Sound Selection",
                    fontSize = (15 * uiScale).sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height((8 * uiScale).dp))

                chimeOptions.forEachIndexed { index, (id, title, subtitle) ->
                    val isSelected = selectedSoundChoice == id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedSoundChoice = id
                                prefsManager.setSelectedSoundChoice(id)
                                soundManager.playSound(id, customSoundUri, soundVolume, soundEffectsEnabled)
                            }
                            .padding(vertical = (10 * uiScale).dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                fontSize = (14 * uiScale).sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height((2 * uiScale).dp))
                            Text(
                                text = subtitle,
                                fontSize = (12 * uiScale).sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        RadioButton(
                            selected = isSelected,
                            onClick = {
                                selectedSoundChoice = id
                                prefsManager.setSelectedSoundChoice(id)
                                soundManager.playSound(id, customSoundUri, soundVolume, soundEffectsEnabled)
                            }
                        )
                    }
                    if (index < chimeOptions.lastIndex) {
                        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    }
                }

                Spacer(modifier = Modifier.height((12 * uiScale).dp))
                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                Spacer(modifier = Modifier.height((12 * uiScale).dp))

                // System sound picker
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(com.example.infusion_pos.shared.theme.OneUiTokens.PillShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable {
                            val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                                putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_NOTIFICATION or RingtoneManager.TYPE_RINGTONE)
                                putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Select System Sound")
                                putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                                putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true)
                                if (selectedSoundChoice == "system_picked" && !customSoundUri.isNullOrBlank()) {
                                    try {
                                        putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, Uri.parse(customSoundUri))
                                    } catch (_: Exception) {}
                                }
                            }
                            systemSoundPickerLauncher.launch(intent)
                        }
                        .padding((12 * uiScale).dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.payments_24),
                            contentDescription = "System Sounds",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size((20 * uiScale).dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Browse system sounds",
                                fontSize = (13.5 * uiScale).sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (selectedSoundChoice == "system_picked") "System sound picked" else "Choose from Android ringtones & notifications",
                                fontSize = (11 * uiScale).sp,
                                color = if (selectedSoundChoice == "system_picked") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Text(
                        text = "Browse",
                        fontSize = (13 * uiScale).sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height((8 * uiScale).dp))

                // File storage picker
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(com.example.infusion_pos.shared.theme.OneUiTokens.PillShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { filePickerLauncher.launch("audio/*") }
                        .padding((12 * uiScale).dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.folder_open),
                            contentDescription = "Folder",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size((20 * uiScale).dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Choose audio file",
                                fontSize = (13.5 * uiScale).sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (selectedSoundChoice == "custom" && !customSoundUri.isNullOrBlank()) customSoundUri!!.takeLast(35) else "Pick .mp3 or .wav from device storage",
                                fontSize = (11 * uiScale).sp,
                                color = if (selectedSoundChoice == "custom") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Text(
                        text = "Browse",
                        fontSize = (13 * uiScale).sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
fun HapticAndEventTriggersSubpage(
    prefsManager: AppPreferencesManager,
    uiScale: Float,
    onBack: () -> Unit,
    onShowNotification: (String) -> Unit
) {
    val context = LocalContext.current
    val soundManager = remember { SoundManager(context) }

    var vibrationEnabled by rememberSaveable { mutableStateOf(prefsManager.isVibrationEnabled()) }
    var vibrationIntensity by rememberSaveable { mutableStateOf(prefsManager.getVibrationIntensity()) }
    var vibrateOnTouch by rememberSaveable { mutableStateOf(prefsManager.isVibrateOnTouchEnabled()) }
    var vibrateOnSave by rememberSaveable { mutableStateOf(prefsManager.isVibrateOnSaveEnabled()) }
    var soundOnSave by rememberSaveable { mutableStateOf(prefsManager.isSoundOnSaveEnabled()) }
    var soundOnCharge by rememberSaveable { mutableStateOf(prefsManager.isSoundOnChargeEnabled()) }

    val vibrationIntensityOptions = listOf(
        Triple("LIGHT", "Subtle Pulse", "Short gentle feedback (50ms)"),
        Triple("MEDIUM", "Standard (Default)", "Normal tactile vibration (120ms)"),
        Triple("STRONG", "Strong Pulse", "Pronounced firm vibration (250ms)"),
        Triple("DOUBLE_PULSE", "Double Pulse", "Distinct double pulse pattern")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = (16 * uiScale).dp, end = (16 * uiScale).dp, top = (4 * uiScale).dp, bottom = (16 * uiScale).dp),
        verticalArrangement = Arrangement.spacedBy((14 * uiScale).dp)
    ) {
        // Back Button Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(
                onClick = onBack,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text("← Back to Sound and Vibrations", fontSize = (12 * uiScale).sp, fontWeight = FontWeight.SemiBold)
            }
            OutlinedButton(
                onClick = {
                    soundManager.vibrateDevice(
                        intensityOverride = vibrationIntensity,
                        prefsManager = prefsManager
                    )
                },
                enabled = vibrationEnabled,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text("Test Vibration", fontSize = (12 * uiScale).sp, fontWeight = FontWeight.Bold)
            }
        }

        // Haptics & Triggers Card
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier.padding((16 * uiScale).dp),
                verticalArrangement = Arrangement.spacedBy((12 * uiScale).dp)
            ) {
                Text(
                    text = "Vibration Intensity & Pattern",
                    fontSize = (15 * uiScale).sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                vibrationIntensityOptions.forEachIndexed { index, (id, title, subtitle) ->
                    val isSelected = vibrationIntensity == id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = vibrationEnabled) {
                                vibrationIntensity = id
                                prefsManager.setVibrationIntensity(id)
                                soundManager.vibrateDevice(intensityOverride = id, prefsManager = prefsManager)
                            }
                            .padding(vertical = (8 * uiScale).dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                fontSize = (13.5 * uiScale).sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (vibrationEnabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                            )
                            Spacer(modifier = Modifier.height((2 * uiScale).dp))
                            Text(
                                text = subtitle,
                                fontSize = (11.5 * uiScale).sp,
                                color = if (vibrationEnabled) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                            )
                        }
                        RadioButton(
                            selected = isSelected,
                            enabled = vibrationEnabled,
                            onClick = {
                                vibrationIntensity = id
                                prefsManager.setVibrationIntensity(id)
                                soundManager.vibrateDevice(intensityOverride = id, prefsManager = prefsManager)
                            }
                        )
                    }
                    if (index < vibrationIntensityOptions.lastIndex) {
                        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    }
                }

                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                // Vibrate on Touch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = "Vibrate on Screen Touch",
                            fontSize = (13.5 * uiScale).sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Haptic pulse when tapping buttons, cards, and tables",
                            fontSize = (11.5 * uiScale).sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = vibrateOnTouch && vibrationEnabled,
                        enabled = vibrationEnabled,
                        onCheckedChange = { isChecked ->
                            vibrateOnTouch = isChecked
                            prefsManager.setVibrateOnTouchEnabled(isChecked)
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = MaterialTheme.colorScheme.primary)
                    )
                }

                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                // Vibrate on POS Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = "Vibrate on POS Actions",
                            fontSize = (13.5 * uiScale).sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Vibrate on key POS actions such as save, charge, or delete",
                            fontSize = (11.5 * uiScale).sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = vibrateOnSave && vibrationEnabled,
                        enabled = vibrationEnabled,
                        onCheckedChange = { isChecked ->
                            vibrateOnSave = isChecked
                            prefsManager.setVibrateOnSaveEnabled(isChecked)
                            prefsManager.setVibrateOnChargeEnabled(isChecked)
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = MaterialTheme.colorScheme.primary)
                    )
                }

                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                // Save Order Event
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = "Sound & Vibrate on Save Order",
                            fontSize = (13.5 * uiScale).sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Trigger chime & vibration when a pending order or tab is saved",
                            fontSize = (11.5 * uiScale).sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = soundOnSave,
                        onCheckedChange = { isChecked ->
                            soundOnSave = isChecked
                            prefsManager.setSoundOnSaveEnabled(isChecked)
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = MaterialTheme.colorScheme.primary)
                    )
                }

                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                // Charge Order Event
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = "Sound & Vibrate on Charge",
                            fontSize = (13.5 * uiScale).sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Trigger chime & vibration when checkout is completed",
                            fontSize = (11.5 * uiScale).sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = soundOnCharge,
                        onCheckedChange = { isChecked ->
                            soundOnCharge = isChecked
                            prefsManager.setSoundOnChargeEnabled(isChecked)
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = MaterialTheme.colorScheme.primary)
                    )
                }
            }
        }
    }
}

@Composable
fun MultiDeviceOrderAlertsSubpage(
    prefsManager: AppPreferencesManager,
    uiScale: Float,
    onBack: () -> Unit,
    onShowNotification: (String) -> Unit
) {
    var multiDeviceAlertsEnabled by rememberSaveable { mutableStateOf(prefsManager.isMultiDeviceOrderAlertsEnabled()) }
    var stationNameInput by rememberSaveable { mutableStateOf(prefsManager.getStationName()) }
    var udpBroadcastEnabled by rememberSaveable { mutableStateOf(prefsManager.isUdpBroadcastEnabled()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = (16 * uiScale).dp, end = (16 * uiScale).dp, top = (4 * uiScale).dp, bottom = (16 * uiScale).dp),
        verticalArrangement = Arrangement.spacedBy((14 * uiScale).dp)
    ) {
        // Back Button Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onBack,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text("← Back to Sound and Vibrations", fontSize = (12 * uiScale).sp, fontWeight = FontWeight.SemiBold)
            }
        }

        // Multi-Device Order Alerts & Station Identity Card
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier.padding((16 * uiScale).dp),
                verticalArrangement = Arrangement.spacedBy((12 * uiScale).dp)
            ) {
                Text(
                    text = "Multi-Device Order Alerts & Station Identity",
                    fontSize = (15 * uiScale).sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = "Incoming Multi-Device Order Alerts",
                            fontSize = (13.5 * uiScale).sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Play audio chime, vibrate, & show notification banners when other cashiers or stations save pending orders",
                            fontSize = (11.5 * uiScale).sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = multiDeviceAlertsEnabled,
                        onCheckedChange = { isChecked ->
                            multiDeviceAlertsEnabled = isChecked
                            prefsManager.setMultiDeviceOrderAlertsEnabled(isChecked)
                            onShowNotification(if (isChecked) "Multi-device order alerts enabled!" else "Multi-device order alerts disabled.")
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = MaterialTheme.colorScheme.primary)
                    )
                }

                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy((4 * uiScale).dp)
                ) {
                    Text(
                        text = "Station / Terminal Name",
                        fontSize = (13.5 * uiScale).sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Identifies which station created the order in notifications (e.g. Cashier 1, Barista Station)",
                        fontSize = (11.5 * uiScale).sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height((2 * uiScale).dp))
                    OutlinedTextField(
                        value = stationNameInput,
                        onValueChange = { newName ->
                            stationNameInput = newName
                            prefsManager.setStationName(newName)
                        },
                        placeholder = { Text("e.g. Cashier 1", fontSize = (13 * uiScale).sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = "Offline Wi-Fi UDP Broadcast",
                            fontSize = (13.5 * uiScale).sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Broadcast & receive order alerts over local Wi-Fi subnet (for offline-first counter setups)",
                            fontSize = (11.5 * uiScale).sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = udpBroadcastEnabled,
                        onCheckedChange = { isChecked ->
                            udpBroadcastEnabled = isChecked
                            prefsManager.setUdpBroadcastEnabled(isChecked)
                            onShowNotification(if (isChecked) "Offline Wi-Fi broadcast enabled!" else "Offline Wi-Fi broadcast disabled.")
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = MaterialTheme.colorScheme.primary)
                    )
                }

                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Device Hardware ID",
                        fontSize = (12 * uiScale).sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = prefsManager.getDeviceId(),
                        fontSize = (12 * uiScale).sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
