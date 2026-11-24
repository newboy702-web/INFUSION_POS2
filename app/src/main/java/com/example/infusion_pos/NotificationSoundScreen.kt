package com.example.infusion_pos

import android.app.Activity
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OneUiSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    activeTrackColor: Color = MaterialTheme.colorScheme.primary,
    inactiveTrackColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
    thumbColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.primary
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (leadingIcon != null) {
            leadingIcon()
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f),
            enabled = enabled,
            valueRange = valueRange,
            steps = steps,
            onValueChangeFinished = onValueChangeFinished,
            thumb = {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .shadow(elevation = 2.dp, shape = CircleShape)
                        .clip(CircleShape)
                        .background(if (enabled) thumbColor else MaterialTheme.colorScheme.surfaceVariant)
                        .border(
                            width = 3.dp,
                            color = if (enabled) borderColor else MaterialTheme.colorScheme.outlineVariant,
                            shape = CircleShape
                        )
                )
            },
            track = { _ ->
                val rangeSpan = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.0001f)
                val fraction = ((value - valueRange.start) / rangeSpan).coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .clip(CircleShape)
                        .background(if (enabled) inactiveTrackColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fraction)
                            .clip(CircleShape)
                            .background(if (enabled) activeTrackColor else MaterialTheme.colorScheme.outlineVariant)
                    )
                }
            }
        )
    }
}

@Composable
fun NotificationSoundScreen(
    prefsManager: AppPreferencesManager,
    uiScale: Float,
    subScreen: String = "NOTIFICATION_SOUND",
    onNavigateSubScreen: (String) -> Unit = {},
    onBack: () -> Unit,
    onShowNotification: (String) -> Unit,
    testSoundTrigger: Int = 0,
    testVibrationTrigger: Int = 0
) {
    when (subScreen) {
        "SOUND_SELECTION" -> NotificationSoundSelectionSubpage(
            prefsManager = prefsManager,
            uiScale = uiScale,
            onBack = onBack,
            onShowNotification = onShowNotification,
            testSoundTrigger = testSoundTrigger
        )
        "NOTIFICATION_VIBRATION" -> NotificationVibrationScreen(
            prefsManager = prefsManager,
            uiScale = uiScale,
            onBack = onBack,
            onShowNotification = onShowNotification,
            testVibrationTrigger = testVibrationTrigger
        )
        "SYSTEM_VIBRATION", "HAPTIC_TRIGGERS" -> SystemVibrationScreen(
            prefsManager = prefsManager,
            uiScale = uiScale,
            onNavigateSubScreen = onNavigateSubScreen,
            onBack = onBack,
            onShowNotification = onShowNotification,
            testVibrationTrigger = testVibrationTrigger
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
        else -> "Cash Register (Default)"
    }

    val vibIntensity = prefsManager.getVibrationIntensity()
    val vibIntensityName = when (vibIntensity) {
        "LIGHT" -> "Subtle Pulse (Default)"
        "MEDIUM" -> "Medium Pulse"
        "STRONG" -> "Strong Pulse"
        "DOUBLE_PULSE" -> "Double Pulse"
        else -> "Subtle Pulse (Default)"
    }

    val stationName = prefsManager.getStationName()
    val isMultiAlerts = prefsManager.isMultiDeviceOrderAlertsEnabled()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = (16 * uiScale).dp, end = (16 * uiScale).dp, top = (4 * uiScale).dp, bottom = (16 * uiScale).dp),
        verticalArrangement = Arrangement.spacedBy((14 * uiScale).dp)
    ) {
        // Card 1: General Controls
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
                    Spacer(modifier = Modifier.height((6 * uiScale).dp))
                    val volumeIconRes = when {
                        soundVolume == 0f -> R.drawable.volume_off
                        soundVolume < 0.5f -> R.drawable.volume_down
                        else -> R.drawable.volume_up
                    }
                    OneUiSlider(
                        value = soundVolume,
                        onValueChange = { newVol ->
                            soundVolume = newVol
                            prefsManager.setSoundVolume(newVol)
                        },
                        onValueChangeFinished = {
                            soundManager.playSound(selectedSoundChoice, customSoundUri, soundVolume, soundEffectsEnabled)
                        },
                        valueRange = 0f..1f,
                        leadingIcon = {
                            Icon(
                                painter = painterResource(id = volumeIconRes),
                                contentDescription = "Alert & Chime Volume",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size((22 * uiScale).dp)
                            )
                        }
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

        // Card 3: Audio & Alerts Navigation Hub
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
        ) {
            Column(modifier = Modifier.padding((16 * uiScale).dp)) {
                Text(
                    text = "Audio & Alerts Navigation",
                    fontSize = (15 * uiScale).sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height((12 * uiScale).dp))

                // Navigation Item 1: Notification sound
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
                                painter = painterResource(id = R.drawable.notifications),
                                contentDescription = "Notification Sound",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size((22 * uiScale).dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Notification sound",
                                fontSize = (14 * uiScale).sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height((2 * uiScale).dp))
                            Text(
                                text = soundDisplayName,
                                fontSize = (12.5 * uiScale).sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Text("›", fontSize = (22 * uiScale).sp, fontWeight = FontWeight.Light, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                // Navigation Item 2: Multi-Device Order Alerts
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
                                painter = painterResource(id = R.drawable.devices),
                                contentDescription = "Multi-Device Order Alerts",
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size((22 * uiScale).dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Multi-Device Order Alerts",
                                fontSize = (14 * uiScale).sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height((2 * uiScale).dp))
                            val alertStatusText = if (isMultiAlerts) "Alerts ON" else "Alerts Muted"
                            Text(
                                text = "$stationName • $alertStatusText",
                                fontSize = (12.5 * uiScale).sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Text("›", fontSize = (22 * uiScale).sp, fontWeight = FontWeight.Light, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // Card 4: Vibration & Haptics Navigation Hub
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
        ) {
            Column(modifier = Modifier.padding((16 * uiScale).dp)) {
                Text(
                    text = "Vibration & Haptics Navigation",
                    fontSize = (15 * uiScale).sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height((12 * uiScale).dp))

                // Navigation Item 1: Notification vibration
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onNavigateSubScreen("NOTIFICATION_VIBRATION") }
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
                                painter = painterResource(id = R.drawable.mobile_vibrate),
                                contentDescription = "Notification Vibration",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size((22 * uiScale).dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Notification vibration",
                                fontSize = (14 * uiScale).sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height((2 * uiScale).dp))
                            Text(
                                text = vibIntensityName,
                                fontSize = (12.5 * uiScale).sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Text("›", fontSize = (22 * uiScale).sp, fontWeight = FontWeight.Light, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                // Navigation Item 2: System vibration
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onNavigateSubScreen("SYSTEM_VIBRATION") }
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
                                .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.notification_settings),
                                contentDescription = "System Vibration",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size((22 * uiScale).dp)
                            )
                        }
                        Column {
                            Text(
                                text = "System vibration",
                                fontSize = (14 * uiScale).sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height((2 * uiScale).dp))
                            Text(
                                text = "Touch & POS action haptics",
                                fontSize = (12.5 * uiScale).sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary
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
    onShowNotification: (String) -> Unit,
    testSoundTrigger: Int = 0
) {
    val context = LocalContext.current
    val soundManager = remember { SoundManager(context) }

    var selectedSoundChoice by rememberSaveable { mutableStateOf(prefsManager.getSelectedSoundChoice()) }
    var customSoundUri by rememberSaveable { mutableStateOf(prefsManager.getCustomSoundUri()) }
    val soundVolume = prefsManager.getSoundVolume()
    val soundEffectsEnabled = prefsManager.getSoundEffectsEnabled()

    LaunchedEffect(testSoundTrigger) {
        if (testSoundTrigger > 0) {
            soundManager.playSound(selectedSoundChoice, customSoundUri, soundVolume, soundEffectsEnabled)
        }
    }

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
        Triple("cash_register", "Cash Register (Default)", "Classic mechanical register ring"),
        Triple("order_chime", "Café Bell", "Standard POS receipt notification"),
        Triple("system_default", "System Default", "Default notification sound of your device"),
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
                            painter = painterResource(id = R.drawable.notifications),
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
fun NotificationVibrationScreen(
    prefsManager: AppPreferencesManager,
    uiScale: Float,
    onBack: () -> Unit,
    onShowNotification: (String) -> Unit,
    testVibrationTrigger: Int = 0
) {
    val context = LocalContext.current
    val soundManager = remember { SoundManager(context) }

    var vibrationEnabled by rememberSaveable { mutableStateOf(prefsManager.isVibrationEnabled()) }
    var vibrationIntensity by rememberSaveable { mutableStateOf(prefsManager.getVibrationIntensity()) }

    LaunchedEffect(testVibrationTrigger) {
        if (testVibrationTrigger > 0) {
            soundManager.vibrateDevice(intensityOverride = vibrationIntensity, prefsManager = prefsManager)
        }
    }

    val vibrationPatternOptions = listOf(
        Triple("LIGHT", "Subtle Pulse (Default)", "Short gentle feedback (50ms)"),
        Triple("MEDIUM", "Medium Pulse", "Normal tactile vibration (120ms)"),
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
        // Notification Vibration Pattern Selection Card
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
                    text = "Notification Vibration Pattern",
                    fontSize = (15 * uiScale).sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                vibrationPatternOptions.forEachIndexed { index, (id, title, subtitle) ->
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
                    if (index < vibrationPatternOptions.lastIndex) {
                        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    }
                }
            }
        }
    }
}

@Composable
fun SystemVibrationScreen(
    prefsManager: AppPreferencesManager,
    uiScale: Float,
    onNavigateSubScreen: (String) -> Unit,
    onBack: () -> Unit,
    onShowNotification: (String) -> Unit,
    testVibrationTrigger: Int = 0
) {
    val context = LocalContext.current
    val soundManager = remember { SoundManager(context) }

    var sysVibIntensity by rememberSaveable { mutableFloatStateOf(prefsManager.getSystemVibrationIntensity()) }
    var vibrateOnTouch by rememberSaveable { mutableStateOf(prefsManager.isVibrateOnTouchEnabled()) }
    var vibrateOnKeypad by rememberSaveable { mutableStateOf(prefsManager.isVibrateOnKeypadEnabled()) }
    var vibrateOnSave by rememberSaveable { mutableStateOf(prefsManager.isVibrateOnSaveEnabled()) }
    var vibrateOnCharge by rememberSaveable { mutableStateOf(prefsManager.isVibrateOnChargeEnabled()) }
    var vibrateOnDelete by rememberSaveable { mutableStateOf(prefsManager.isVibrateOnDeleteEnabled()) }

    val vibrationEnabled = prefsManager.isVibrationEnabled()

    LaunchedEffect(testVibrationTrigger) {
        if (testVibrationTrigger > 0) {
            soundManager.vibrateDeviceWithFloatIntensity(sysVibIntensity)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = (16 * uiScale).dp, end = (16 * uiScale).dp, top = (4 * uiScale).dp, bottom = (16 * uiScale).dp),
        verticalArrangement = Arrangement.spacedBy((14 * uiScale).dp)
    ) {
        // Card 1: System Vibration Intensity Slider
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier.padding((16 * uiScale).dp),
                verticalArrangement = Arrangement.spacedBy((10 * uiScale).dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "System vibration intensity",
                        fontSize = (15 * uiScale).sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${(sysVibIntensity * 100).toInt()}%",
                        fontSize = (13.5 * uiScale).sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height((2 * uiScale).dp))

                OneUiSlider(
                    value = sysVibIntensity,
                    onValueChange = { newVal ->
                        sysVibIntensity = newVal
                        prefsManager.setSystemVibrationIntensity(newVal)
                        soundManager.vibrateDeviceWithFloatIntensity(newVal)
                    },
                    valueRange = 0f..1f,
                    leadingIcon = {
                        Icon(
                            painter = painterResource(id = R.drawable.mobile_vibrate),
                            contentDescription = "System Vibration Intensity",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size((22 * uiScale).dp)
                        )
                    }
                )
            }
        }

        // Section Label: Vibration feedback
        Text(
            text = "Vibration feedback",
            fontSize = (13 * uiScale).sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = (8 * uiScale).dp, top = (4 * uiScale).dp)
        )

        // Card 2: Grouped POS Vibration Toggles
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
        ) {
            Column(modifier = Modifier.padding(vertical = (6 * uiScale).dp)) {
                // Toggle 1: Touch interactions
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = (16 * uiScale).dp, vertical = (10 * uiScale).dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = "Touch interactions",
                            fontSize = (13.5 * uiScale).sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Haptic pulse when tapping menu tiles & buttons",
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

                // Toggle 2: Numeric keypad
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = (16 * uiScale).dp, vertical = (10 * uiScale).dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = "Numeric keypad",
                            fontSize = (13.5 * uiScale).sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Vibrate when entering cash tendered or PIN",
                            fontSize = (11.5 * uiScale).sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = vibrateOnKeypad && vibrationEnabled,
                        enabled = vibrationEnabled,
                        onCheckedChange = { isChecked ->
                            vibrateOnKeypad = isChecked
                            prefsManager.setVibrateOnKeypadEnabled(isChecked)
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = MaterialTheme.colorScheme.primary)
                    )
                }

                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                // Toggle 3: Save Order
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = (16 * uiScale).dp, vertical = (10 * uiScale).dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = "Save Order",
                            fontSize = (13.5 * uiScale).sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Vibrate when a pending order or tab is saved",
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
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = MaterialTheme.colorScheme.primary)
                    )
                }

                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                // Toggle 4: Checkout & Charge
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = (16 * uiScale).dp, vertical = (10 * uiScale).dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = "Checkout & Charge",
                            fontSize = (13.5 * uiScale).sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Vibrate when payment is completed",
                            fontSize = (11.5 * uiScale).sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = vibrateOnCharge && vibrationEnabled,
                        enabled = vibrationEnabled,
                        onCheckedChange = { isChecked ->
                            vibrateOnCharge = isChecked
                            prefsManager.setVibrateOnChargeEnabled(isChecked)
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = MaterialTheme.colorScheme.primary)
                    )
                }

                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                // Toggle 5: Delete / Void actions
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = (16 * uiScale).dp, vertical = (10 * uiScale).dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = "Delete / Void actions",
                            fontSize = (13.5 * uiScale).sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Vibrate when removing items or voiding orders",
                            fontSize = (11.5 * uiScale).sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = vibrateOnDelete && vibrationEnabled,
                        enabled = vibrationEnabled,
                        onCheckedChange = { isChecked ->
                            vibrateOnDelete = isChecked
                            prefsManager.setVibrateOnDeleteEnabled(isChecked)
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = MaterialTheme.colorScheme.primary)
                    )
                }
            }
        }

        // Footer Cross-Link to NotificationSoundScreen
        val crossLinkText = buildAnnotatedString {
            append("You can also change ")
            withStyle(
                style = SpanStyle(
                    color = MaterialTheme.colorScheme.primary,
                    textDecoration = TextDecoration.Underline,
                    fontWeight = FontWeight.Bold
                )
            ) {
                append("sounds")
            }
            append(" for POS events.")
        }

        Text(
            text = crossLinkText,
            fontSize = (12.5 * uiScale).sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .clickable { onNavigateSubScreen("SOUND_SELECTION") }
                .padding(start = (8 * uiScale).dp, top = (4 * uiScale).dp, bottom = (16 * uiScale).dp)
        )
    }
}

@Composable
fun MultiDeviceOrderAlertsSubpage(
    prefsManager: AppPreferencesManager,
    uiScale: Float,
    onBack: () -> Unit,
    onShowNotification: (String) -> Unit
) {
    val context = LocalContext.current
    var multiDeviceAlertsEnabled by rememberSaveable { mutableStateOf(prefsManager.isMultiDeviceOrderAlertsEnabled()) }
    var stationNameInput by rememberSaveable { mutableStateOf(prefsManager.getStationName()) }
    var udpBroadcastEnabled by rememberSaveable { mutableStateOf(prefsManager.isUdpBroadcastEnabled()) }
    var backgroundSyncEnabled by rememberSaveable { mutableStateOf(prefsManager.isBackgroundSyncEnabled()) }
    var isBatteryExempt by remember { mutableStateOf(BatteryOptimizationHelper.isIgnoringBatteryOptimizations(context)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = (16 * uiScale).dp, end = (16 * uiScale).dp, top = (4 * uiScale).dp, bottom = (16 * uiScale).dp),
        verticalArrangement = Arrangement.spacedBy((14 * uiScale).dp)
    ) {
        // Card 1: Multi-Device Order Alerts & Station Identity Card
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

        // Card 2: Background Service & Screen-Off Notifications Card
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
                    text = "Background Execution & Screen-Off Alerts",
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
                            text = "Keep Active in Background",
                            fontSize = (13.5 * uiScale).sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Runs background sync service so notifications pop up instantly even when device screen is turned off or app is closed",
                            fontSize = (11.5 * uiScale).sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = backgroundSyncEnabled,
                        onCheckedChange = { isChecked ->
                            backgroundSyncEnabled = isChecked
                            prefsManager.setBackgroundSyncEnabled(isChecked)
                            if (isChecked) {
                                com.example.infusion_pos.sync.OrderBackgroundService.startService(context)
                                onShowNotification("Background order sync enabled!")
                            } else {
                                com.example.infusion_pos.sync.OrderBackgroundService.stopService(context)
                                onShowNotification("Background order sync disabled.")
                            }
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = MaterialTheme.colorScheme.primary)
                    )
                }

                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                // Battery Optimization Exemption status & action
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = "Battery Optimization Exemption",
                            fontSize = (13.5 * uiScale).sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isBatteryExempt)
                                "✓ Unrestricted background battery status active (Recommended)"
                            else
                                "⚠️ App is currently subject to Android Doze mode. Screen-off order alerts may be delayed.",
                            fontSize = (11.5 * uiScale).sp,
                            color = if (isBatteryExempt) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                        )
                    }

                    if (!isBatteryExempt) {
                        Button(
                            onClick = {
                                BatteryOptimizationHelper.requestIgnoreBatteryOptimizations(context)
                                isBatteryExempt = BatteryOptimizationHelper.isIgnoringBatteryOptimizations(context)
                            },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Exempt App",
                                fontSize = (12 * uiScale).sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
