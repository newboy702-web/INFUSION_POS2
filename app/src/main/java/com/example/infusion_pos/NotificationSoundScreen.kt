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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun NotificationSoundScreen(
    prefsManager: AppPreferencesManager,
    uiScale: Float,
    onBack: () -> Unit,
    onShowNotification: (String) -> Unit
) {
    val context = LocalContext.current
    val soundManager = remember { SoundManager(context) }

    var soundEffectsEnabled by rememberSaveable { mutableStateOf(prefsManager.getSoundEffectsEnabled()) }
    var selectedSoundChoice by rememberSaveable { mutableStateOf(prefsManager.getSelectedSoundChoice()) }
    var customSoundUri by rememberSaveable { mutableStateOf(prefsManager.getCustomSoundUri()) }
    var soundVolume by rememberSaveable { mutableFloatStateOf(prefsManager.getSoundVolume()) }
    var soundOnSave by rememberSaveable { mutableStateOf(prefsManager.isSoundOnSaveEnabled()) }
    var soundOnCharge by rememberSaveable { mutableStateOf(prefsManager.isSoundOnChargeEnabled()) }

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
        // Top Bar Row with Back button & Title
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    painter = painterResource(id = R.drawable.arrow_back_new),
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = "Notification Sound",
                fontSize = (18 * uiScale).sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        // Card 1: Built-in POS Chimes
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
        ) {
            Column(modifier = Modifier.padding((16 * uiScale).dp)) {
                Text(
                    text = "Built-in POS Chimes",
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
            }
        }

        // Card 2: System & Custom Audio Browsing
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
        ) {
            Column(modifier = Modifier.padding((16 * uiScale).dp), verticalArrangement = Arrangement.spacedBy((10 * uiScale).dp)) {
                Text(
                    text = "Browse Device Sounds & Files",
                    fontSize = (15 * uiScale).sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Pick from built-in device notification sounds or storage files.",
                    fontSize = (12 * uiScale).sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Browse System Sounds Row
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
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(
                            painter = painterResource(id = R.drawable.payments_24),
                            contentDescription = "System Sounds",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size((20 * uiScale).dp)
                        )
                        Column {
                            Text(
                                text = "Browse system sounds",
                                fontSize = (13.5 * uiScale).sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (selectedSoundChoice == "system_picked") "System sound picked" else "Choose from Android ringtones & notifications",
                                fontSize = (11 * uiScale).sp,
                                color = if (selectedSoundChoice == "system_picked") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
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

                // Choose from file storage Row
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
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(
                            painter = painterResource(id = R.drawable.folder_open),
                            contentDescription = "Folder",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size((20 * uiScale).dp)
                        )
                        Column {
                            Text(
                                text = "Choose audio file",
                                fontSize = (13.5 * uiScale).sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (selectedSoundChoice == "custom" && !customSoundUri.isNullOrBlank()) customSoundUri!!.takeLast(35) else "Pick .mp3 or .wav from device storage",
                                fontSize = (11 * uiScale).sp,
                                color = if (selectedSoundChoice == "custom") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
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

        // Card 3: Volume & Behavior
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
                    text = "Volume & Behavior",
                    fontSize = (15 * uiScale).sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                // Volume Slider
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Alert Volume",
                            fontSize = (13.5 * uiScale).sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${(soundVolume * 100).toInt()}%",
                            fontSize = (13 * uiScale).sp,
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

                HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                // Play on Save Order
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = "Play sound on Save Order",
                            fontSize = (13.5 * uiScale).sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Play chime when a pending tab or order is saved",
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

                // Play on Charge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = "Play sound on Charge",
                            fontSize = (13.5 * uiScale).sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Play chime when an order is completed or charged",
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
