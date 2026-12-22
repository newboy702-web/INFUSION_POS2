package com.example.infusion_pos

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.example.infusion_pos.shared.sync.SupabaseSyncManager
import com.example.infusion_pos.ui.theme.PosAccentOption
import com.example.infusion_pos.ui.theme.PosModeOption
import org.json.JSONArray
import org.json.JSONObject

class AppPreferencesManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("infusion_pos_prefs", Context.MODE_PRIVATE)

    init {
        val url = prefs.getString("server_base_url", SupabaseSyncManager.DEFAULT_SUPABASE_URL) ?: SupabaseSyncManager.DEFAULT_SUPABASE_URL
        val key = prefs.getString("auth_secret_token", SupabaseSyncManager.DEFAULT_PUBLISHABLE_KEY) ?: SupabaseSyncManager.DEFAULT_PUBLISHABLE_KEY
        SupabaseSyncManager.configure(url, key)
    }

    companion object {
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_ROLE = "user_role"
        private const val KEY_USER_FULL_NAME = "user_full_name"
        private const val KEY_USER_THEME_ACCENT = "user_theme_accent"
        private const val KEY_USER_THEME_MODE = "user_theme_mode"

        private const val KEY_THEME_ACCENT = "theme_accent"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_UI_SCALE = "ui_scale"

        private const val KEY_ACTIVE_CART_JSON = "active_cart_json"
        private const val KEY_ACTIVE_CUSTOMER_NAME = "active_customer_name"

        // Scheduled Auto Backup Keys
        private const val KEY_AUTO_BACKUP_ENABLED = "auto_backup_enabled"
        private const val KEY_AUTO_BACKUP_FOLDER_URI = "auto_backup_folder_uri"
        private const val KEY_AUTO_BACKUP_FOLDER_NAME = "auto_backup_folder_name"
        private const val KEY_BACKUP_FREQUENCY = "backup_frequency"
        private const val KEY_BACKUP_DAY_OF_WEEK = "backup_day_of_week"
        private const val KEY_BACKUP_DAY_OF_MONTH = "backup_day_of_month"
        private const val KEY_BACKUP_TIME_HOUR = "backup_time_hour"
        private const val KEY_BACKUP_TIME_MINUTE = "backup_time_minute"
        private const val KEY_LAST_BACKUP_TIMESTAMP = "last_backup_timestamp"
        private const val KEY_LAST_BACKUP_STATUS = "last_backup_status"
        private const val KEY_SOUND_EFFECTS_ENABLED = "sound_effects_enabled"
    }

    // --- User Session Persistence ---
    fun saveUserSession(user: User) {
        prefs.edit {
            putBoolean(KEY_IS_LOGGED_IN, true)
            putInt(KEY_USER_ID, user.id)
            putString(KEY_USER_NAME, user.username)
            putString(KEY_USER_ROLE, user.role)
            putString(KEY_USER_FULL_NAME, user.fullName)
            putString(KEY_USER_THEME_ACCENT, user.themeAccent.name)
            putString(KEY_USER_THEME_MODE, user.themeMode.name)
        }
    }

    fun getUserSession(): User? {
        val isLoggedIn = prefs.getBoolean(KEY_IS_LOGGED_IN, false)
        if (!isLoggedIn) return null

        val id = prefs.getInt(KEY_USER_ID, -1)
        val username = prefs.getString(KEY_USER_NAME, null) ?: return null
        val role = prefs.getString(KEY_USER_ROLE, "Cashier") ?: "Cashier"
        val fullName = prefs.getString(KEY_USER_FULL_NAME, "") ?: ""
        val accentStr = prefs.getString(KEY_USER_THEME_ACCENT, PosAccentOption.CLASSIC_DARK.name)
        val modeStr = prefs.getString(KEY_USER_THEME_MODE, PosModeOption.LIGHT.name)

        val accent = com.example.infusion_pos.ui.theme.parsePosAccentOption(accentStr)
        val mode = com.example.infusion_pos.ui.theme.parsePosModeOption(modeStr)

        return User(
            id = id,
            username = username,
            role = role,
            fullName = fullName,
            themeAccent = accent,
            themeMode = mode,
        )
    }

    fun clearUserSession() {
        prefs.edit {
            putBoolean(KEY_IS_LOGGED_IN, false)
            remove(KEY_USER_ID)
            remove(KEY_USER_NAME)
            remove(KEY_USER_ROLE)
            remove(KEY_USER_FULL_NAME)
            remove(KEY_USER_THEME_ACCENT)
            remove(KEY_USER_THEME_MODE)
        }
    }

    // --- Theme Preference Persistence ---
    fun getCustomAccentColorHex(): String = prefs.getString("custom_accent_color_hex", "2F855A") ?: "2F855A"
    fun setCustomAccentColorHex(hex: String) = prefs.edit { putString("custom_accent_color_hex", hex) }

    fun saveThemePreferences(accent: PosAccentOption, mode: PosModeOption, uiScale: Float, customAccentHex: String? = null) {
        prefs.edit {
            putString(KEY_THEME_ACCENT, accent.name)
            putString(KEY_THEME_MODE, mode.name)
            putFloat(KEY_UI_SCALE, uiScale)
            if (customAccentHex != null) {
                putString("custom_accent_color_hex", customAccentHex)
            }
        }
    }

    fun getThemeAccent(): PosAccentOption {
        val name = prefs.getString(KEY_THEME_ACCENT, PosAccentOption.CLASSIC_DARK.name)
        return com.example.infusion_pos.ui.theme.parsePosAccentOption(name)
    }

    fun getThemeMode(): PosModeOption {
        val name = prefs.getString(KEY_THEME_MODE, PosModeOption.LIGHT.name)
        return com.example.infusion_pos.ui.theme.parsePosModeOption(name)
    }

    fun getUiScale(): Float {
        return prefs.getFloat(KEY_UI_SCALE, 1.0f)
    }

    fun getSoundEffectsEnabled(): Boolean = prefs.getBoolean(KEY_SOUND_EFFECTS_ENABLED, true)
    fun setSoundEffectsEnabled(enabled: Boolean) = prefs.edit { putBoolean(KEY_SOUND_EFFECTS_ENABLED, enabled) }

    // --- Active Cart / Ongoing Order Persistence ---
    fun saveActiveCart(cartItems: List<CartItem>, customerName: String) {
        val jsonArray = JSONArray()
        for ((id, name, variant, qty, price) in cartItems) {
            val jsonObject = JSONObject().apply {
                put("id", id)
                put("name", name)
                put("variant", variant)
                put("qty", qty)
                put("price", price)
            }
            jsonArray.put(jsonObject)
        }
        prefs.edit {
            putString(KEY_ACTIVE_CART_JSON, jsonArray.toString())
            putString(KEY_ACTIVE_CUSTOMER_NAME, customerName)
        }
    }

    fun getActiveCart(): List<CartItem> {
        val jsonString = prefs.getString(KEY_ACTIVE_CART_JSON, null) ?: return emptyList()
        if (jsonString.isBlank()) return emptyList()

        val list = mutableListOf<CartItem>()
        try {
            val jsonArray = JSONArray(jsonString)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    CartItem(
                        id = obj.getInt("id"),
                        name = obj.getString("name"),
                        variant = obj.getString("variant"),
                        qty = obj.getInt("qty"),
                        price = obj.getDouble("price"),
                    ),
                )
            }
        } catch (_: Exception) {
            // Return empty list on parse error
        }
        return list
    }

    fun getActiveCustomerName(): String {
        return prefs.getString(KEY_ACTIVE_CUSTOMER_NAME, "") ?: ""
    }

    fun clearActiveCart() {
        prefs.edit {
            remove(KEY_ACTIVE_CART_JSON)
            remove(KEY_ACTIVE_CUSTOMER_NAME)
        }
    }

    // --- Scheduled Automatic Backup Persistence ---
    fun isAutoBackupEnabled(): Boolean = prefs.getBoolean(KEY_AUTO_BACKUP_ENABLED, true)
    fun setAutoBackupEnabled(enabled: Boolean) = prefs.edit { putBoolean(KEY_AUTO_BACKUP_ENABLED, enabled) }

    fun getAutoBackupFolderUri(): String? = prefs.getString(KEY_AUTO_BACKUP_FOLDER_URI, null)
    fun setAutoBackupFolderUri(uri: String?) = prefs.edit { putString(KEY_AUTO_BACKUP_FOLDER_URI, uri) }

    fun getAutoBackupFolderName(): String = prefs.getString(KEY_AUTO_BACKUP_FOLDER_NAME, "Tap to select target backup folder") ?: "Tap to select target backup folder"
    fun setAutoBackupFolderName(name: String) = prefs.edit { putString(KEY_AUTO_BACKUP_FOLDER_NAME, name) }

    fun getBackupFrequency(): String = prefs.getString(KEY_BACKUP_FREQUENCY, "Daily") ?: "Daily"
    fun setBackupFrequency(freq: String) = prefs.edit { putString(KEY_BACKUP_FREQUENCY, freq) }

    fun getBackupDayOfWeek(): String = prefs.getString(KEY_BACKUP_DAY_OF_WEEK, "Monday") ?: "Monday"
    fun setBackupDayOfWeek(day: String) = prefs.edit { putString(KEY_BACKUP_DAY_OF_WEEK, day) }

    fun getBackupDayOfMonth(): String = prefs.getString(KEY_BACKUP_DAY_OF_MONTH, "1st") ?: "1st"
    fun setBackupDayOfMonth(day: String) = prefs.edit { putString(KEY_BACKUP_DAY_OF_MONTH, day) }

    fun getBackupTimeHour(): String = prefs.getString(KEY_BACKUP_TIME_HOUR, "22") ?: "22"
    fun setBackupTimeHour(hour: String) = prefs.edit { putString(KEY_BACKUP_TIME_HOUR, hour) }

    fun getBackupTimeMinute(): String = prefs.getString(KEY_BACKUP_TIME_MINUTE, "00") ?: "00"
    fun setBackupTimeMinute(minute: String) = prefs.edit { putString(KEY_BACKUP_TIME_MINUTE, minute) }

    fun getLastBackupTimestamp(): Long = prefs.getLong(KEY_LAST_BACKUP_TIMESTAMP, 0L)
    fun setLastBackupTimestamp(ts: Long) = prefs.edit { putLong(KEY_LAST_BACKUP_TIMESTAMP, ts) }

    fun getLastBackupStatus(): String = prefs.getString(KEY_LAST_BACKUP_STATUS, "Never Executed") ?: "Never Executed"
    fun setLastBackupStatus(status: String) = prefs.edit { putString(KEY_LAST_BACKUP_STATUS, status) }

    fun saveAutoBackupSettings(
        enabled: Boolean,
        folderUri: String?,
        folderName: String,
        frequency: String,
        dayOfWeek: String,
        dayOfMonth: String,
        timeHour: String,
        timeMinute: String
    ) {
        prefs.edit {
            putBoolean(KEY_AUTO_BACKUP_ENABLED, enabled)
            putString(KEY_AUTO_BACKUP_FOLDER_URI, folderUri)
            putString(KEY_AUTO_BACKUP_FOLDER_NAME, folderName)
            putString(KEY_BACKUP_FREQUENCY, frequency)
            putString(KEY_BACKUP_DAY_OF_WEEK, dayOfWeek)
            putString(KEY_BACKUP_DAY_OF_MONTH, dayOfMonth)
            putString(KEY_BACKUP_TIME_HOUR, timeHour)
            putString(KEY_BACKUP_TIME_MINUTE, timeMinute)
        }
    }

    // --- Cloud Sync Server Configuration Persistence ---
    fun isCloudSyncEnabled(): Boolean = prefs.getBoolean("cloud_sync_enabled", true)
    fun setCloudSyncEnabled(enabled: Boolean) = prefs.edit { putBoolean("cloud_sync_enabled", enabled) }

    fun getServerBaseUrl(): String = prefs.getString("server_base_url", SupabaseSyncManager.DEFAULT_SUPABASE_URL) ?: SupabaseSyncManager.DEFAULT_SUPABASE_URL
    fun setServerBaseUrl(url: String) {
        prefs.edit { putString("server_base_url", url) }
        SupabaseSyncManager.configure(url, getAuthSecretToken())
    }

    fun getUpdateUrl(): String = prefs.getString("update_check_url", "https://raw.githubusercontent.com/newboy702-web/INFUSION_POS2/main/public/version.json") ?: "https://raw.githubusercontent.com/newboy702-web/INFUSION_POS2/main/public/version.json"
    fun setUpdateUrl(url: String) = prefs.edit { putString("update_check_url", url) }

    fun getTerminalId(): String = prefs.getString("terminal_id", "TERMINAL_01") ?: "TERMINAL_01"
    fun setTerminalId(id: String) = prefs.edit { putString("terminal_id", id) }

    fun getStoreId(): String = prefs.getString("store_id", "STORE_MAIN_01") ?: "STORE_MAIN_01"
    fun setStoreId(id: String) = prefs.edit { putString("store_id", id) }

    fun getAuthSecretToken(): String = prefs.getString("auth_secret_token", SupabaseSyncManager.DEFAULT_PUBLISHABLE_KEY) ?: SupabaseSyncManager.DEFAULT_PUBLISHABLE_KEY
    fun setAuthSecretToken(token: String) {
        prefs.edit { putString("auth_secret_token", token) }
        SupabaseSyncManager.configure(getServerBaseUrl(), token)
    }

    fun getSyncFrequency(): String = prefs.getString("sync_frequency", "15 Minutes") ?: "15 Minutes"
    fun setSyncFrequency(freq: String) = prefs.edit { putString("sync_frequency", freq) }

    // --- Cloud Sync Cooldown (TTL) & Last Sync Timestamp ---
    fun getLastCloudSyncTimestamp(): Long = prefs.getLong("last_cloud_sync_timestamp", 0L)
    fun setLastCloudSyncTimestamp(ts: Long) = prefs.edit { putLong("last_cloud_sync_timestamp", ts) }

    fun getSyncCooldownMs(): Long {
        return when (getSyncFrequency()) {
            "Realtime", "Instant" -> 0L
            "5 Minutes" -> 5 * 60 * 1000L
            "15 Minutes" -> 15 * 60 * 1000L
            "30 Minutes" -> 30 * 60 * 1000L
            "1 Hour" -> 60 * 60 * 1000L
            "Manual Only" -> Long.MAX_VALUE
            else -> 15 * 60 * 1000L // Default 15 mins TTL
        }
    }

    fun isSyncCooldownExpired(): Boolean {
        val lastSync = getLastCloudSyncTimestamp()
        if (lastSync <= 0L) return true
        val cooldownMs = getSyncCooldownMs()
        if (cooldownMs == Long.MAX_VALUE) return false
        return (System.currentTimeMillis() - lastSync) >= cooldownMs
    }

    fun saveCloudSyncConfig(
        enabled: Boolean,
        baseUrl: String,
        terminalId: String,
        storeId: String,
        authToken: String,
        syncFrequency: String
    ) {
        prefs.edit {
            putBoolean("cloud_sync_enabled", enabled)
            putString("server_base_url", baseUrl)
            putString("terminal_id", terminalId)
            putString("store_id", storeId)
            putString("auth_secret_token", authToken)
            putString("sync_frequency", syncFrequency)
        }
        SupabaseSyncManager.configure(baseUrl, authToken)
    }

    // --- Category Pastel Tile Accents Preference ---
    fun isPastelTileAccentsEnabled(): Boolean = prefs.getBoolean("enable_pastel_tile_accents", true)
    fun setPastelTileAccentsEnabled(enabled: Boolean) = prefs.edit { putBoolean("enable_pastel_tile_accents", enabled) }

    // --- Dual Thermal Receipt Printer Persistence ---
    fun getPrinterConnectionType(): String = prefs.getString("printer_connection_type", "WIFI") ?: "WIFI"
    fun setPrinterConnectionType(type: String) = prefs.edit { putString("printer_connection_type", type) }

    fun getPrinterIpAddress(): String = prefs.getString("printer_ip_address", "192.168.1.100") ?: "192.168.1.100"
    fun setPrinterIpAddress(ip: String) = prefs.edit { putString("printer_ip_address", ip) }

    fun getPrinterPort(): Int = prefs.getInt("printer_port", 9100)
    fun setPrinterPort(port: Int) = prefs.edit { putInt("printer_port", port) }

    fun getPrinterBluetoothMac(): String = prefs.getString("printer_bluetooth_mac", "") ?: ""
    fun setPrinterBluetoothMac(mac: String) = prefs.edit { putString("printer_bluetooth_mac", mac) }

    fun getPrinterBluetoothName(): String = prefs.getString("printer_bluetooth_name", "No Bluetooth Printer Selected") ?: "No Bluetooth Printer Selected"
    fun setPrinterBluetoothName(name: String) = prefs.edit { putString("printer_bluetooth_name", name) }

    fun getPrinterPaperWidth(): String = prefs.getString("printer_paper_width", "58mm") ?: "58mm"
    fun setPrinterPaperWidth(width: String) = prefs.edit { putString("printer_paper_width", width) }

    fun getPrinterFeedLines(): Int = prefs.getInt("printer_feed_lines", 4)
    fun setPrinterFeedLines(lines: Int) = prefs.edit { putInt("printer_feed_lines", lines.coerceIn(2, 10)) }

    fun isPrinterAutoFallbackEnabled(): Boolean = prefs.getBoolean("printer_auto_fallback_enabled", false)
    fun setPrinterAutoFallbackEnabled(enabled: Boolean) = prefs.edit { putBoolean("printer_auto_fallback_enabled", enabled) }

    fun savePrinterConfig(
        connectionType: String,
        ipAddress: String,
        port: Int,
        bluetoothMac: String,
        bluetoothName: String,
        paperWidth: String,
        autoFallbackEnabled: Boolean,
        feedLines: Int = 4
    ) {
        prefs.edit {
            putString("printer_connection_type", connectionType)
            putString("printer_ip_address", ipAddress)
            putInt("printer_port", port)
            putString("printer_bluetooth_mac", bluetoothMac)
            putString("printer_bluetooth_name", bluetoothName)
            putString("printer_paper_width", paperWidth)
            putBoolean("printer_auto_fallback_enabled", autoFallbackEnabled)
            putInt("printer_feed_lines", feedLines.coerceIn(2, 10))
        }
    }

    // --- Receipt Customization Preferences ---
    fun getReceiptStoreName(): String = prefs.getString("receipt_store_name", "Infusion Café") ?: "Infusion Café"
    fun setReceiptStoreName(name: String) = prefs.edit { putString("receipt_store_name", name) }

    fun getReceiptStoreAddress(): String = prefs.getString("receipt_store_address", "") ?: ""
    fun setReceiptStoreAddress(address: String) = prefs.edit { putString("receipt_store_address", address) }

    fun getReceiptFooterNote(): String = prefs.getString("receipt_footer_note", "Thank you for your visit!\nPlease come again.") ?: "Thank you for your visit!\nPlease come again."
    fun setReceiptFooterNote(note: String) = prefs.edit { putString("receipt_footer_note", note) }

    fun isReceiptQrEnabled(): Boolean = prefs.getBoolean("receipt_qr_enabled", true)
    fun setReceiptQrEnabled(enabled: Boolean) = prefs.edit { putBoolean("receipt_qr_enabled", enabled) }

    fun getReceiptQrData(): String = prefs.getString("receipt_qr_data", "https://www.facebook.com/share/1Cb89qP1vg/?mibextid=wwXIfr") ?: "https://www.facebook.com/share/1Cb89qP1vg/?mibextid=wwXIfr"
    fun setReceiptQrData(data: String) = prefs.edit { putString("receipt_qr_data", data) }

    fun saveReceiptCustomizationConfig(
        storeName: String,
        storeAddress: String,
        footerNote: String,
        qrEnabled: Boolean,
        qrData: String
    ) {
        prefs.edit {
            putString("receipt_store_name", storeName)
            putString("receipt_store_address", storeAddress)
            putString("receipt_footer_note", footerNote)
            putBoolean("receipt_qr_enabled", qrEnabled)
            putString("receipt_qr_data", qrData)
        }
    }

    // --- Home Screen Widget Theme & Transparency Preferences ---
    fun getWidgetThemeMode(): String = prefs.getString("widget_theme_mode", "SYSTEM") ?: "SYSTEM"
    fun setWidgetThemeMode(mode: String) = prefs.edit { putString("widget_theme_mode", mode) }

    fun getWidgetOpacity(): Float = prefs.getFloat("widget_opacity", 1.0f)
    fun setWidgetOpacity(opacity: Float) = prefs.edit { putFloat("widget_opacity", opacity) }

    // --- Sound Notification Preferences ---
    fun getSelectedSoundChoice(): String = prefs.getString("selected_sound_choice", "cash_register") ?: "cash_register"
    fun setSelectedSoundChoice(choice: String) = prefs.edit { putString("selected_sound_choice", choice) }

    fun getCustomSoundUri(): String? = prefs.getString("custom_sound_uri", null)
    fun setCustomSoundUri(uri: String?) = prefs.edit { putString("custom_sound_uri", uri) }

    fun getSoundVolume(): Float = prefs.getFloat("sound_volume", 1.0f)
    fun setSoundVolume(volume: Float) = prefs.edit { putFloat("sound_volume", volume) }

    fun isSoundOnSaveEnabled(): Boolean = prefs.getBoolean("sound_on_save_enabled", true)
    fun setSoundOnSaveEnabled(enabled: Boolean) = prefs.edit { putBoolean("sound_on_save_enabled", enabled) }

    fun isSoundOnChargeEnabled(): Boolean = prefs.getBoolean("sound_on_charge_enabled", true)
    fun setSoundOnChargeEnabled(enabled: Boolean) = prefs.edit { putBoolean("sound_on_charge_enabled", enabled) }

    // --- Vibration & Haptics Preferences ---
    fun isVibrationEnabled(): Boolean = prefs.getBoolean("vibration_enabled", true)
    fun setVibrationEnabled(enabled: Boolean) = prefs.edit { putBoolean("vibration_enabled", enabled) }

    fun getVibrationIntensity(): String = prefs.getString("vibration_intensity", "LIGHT") ?: "LIGHT"
    fun setVibrationIntensity(intensity: String) = prefs.edit { putString("vibration_intensity", intensity) }

    fun getSystemVibrationIntensity(): Float = prefs.getFloat("system_vibration_intensity", 0.7f)
    fun setSystemVibrationIntensity(intensity: Float) = prefs.edit { putFloat("system_vibration_intensity", intensity) }

    fun isVibrateOnTouchEnabled(): Boolean = prefs.getBoolean("vibrate_on_touch_enabled", true)
    fun setVibrateOnTouchEnabled(enabled: Boolean) = prefs.edit { putBoolean("vibrate_on_touch_enabled", enabled) }

    fun isVibrateOnKeypadEnabled(): Boolean = prefs.getBoolean("vibrate_on_keypad_enabled", true)
    fun setVibrateOnKeypadEnabled(enabled: Boolean) = prefs.edit { putBoolean("vibrate_on_keypad_enabled", enabled) }

    fun isVibrateOnSaveEnabled(): Boolean = prefs.getBoolean("vibrate_on_save_enabled", true)
    fun setVibrateOnSaveEnabled(enabled: Boolean) = prefs.edit { putBoolean("vibrate_on_save_enabled", enabled) }

    fun isVibrateOnChargeEnabled(): Boolean = prefs.getBoolean("vibrate_on_charge_enabled", true)
    fun setVibrateOnChargeEnabled(enabled: Boolean) = prefs.edit { putBoolean("vibrate_on_charge_enabled", enabled) }

    fun isVibrateOnDeleteEnabled(): Boolean = prefs.getBoolean("vibrate_on_delete_enabled", true)
    fun setVibrateOnDeleteEnabled(enabled: Boolean) = prefs.edit { putBoolean("vibrate_on_delete_enabled", enabled) }

    // --- Multi-Device Order Sync & Alert Preferences ---
    fun getDeviceId(): String {
        var id = prefs.getString("device_id", null)
        if (id.isNullOrBlank()) {
            id = "DEV-" + java.util.UUID.randomUUID().toString().take(8).uppercase(java.util.Locale.US)
            prefs.edit { putString("device_id", id) }
        }
        return id
    }

    fun getStationName(): String = prefs.getString("station_name", "Cashier 1") ?: "Cashier 1"
    fun setStationName(name: String) = prefs.edit { putString("station_name", name) }

    fun isMultiDeviceOrderAlertsEnabled(): Boolean = prefs.getBoolean("multi_device_alerts_enabled", true)
    fun setMultiDeviceOrderAlertsEnabled(enabled: Boolean) = prefs.edit { putBoolean("multi_device_alerts_enabled", enabled) }

    fun isUdpBroadcastEnabled(): Boolean = prefs.getBoolean("udp_broadcast_enabled", true)
    fun setUdpBroadcastEnabled(enabled: Boolean) = prefs.edit { putBoolean("udp_broadcast_enabled", enabled) }

    fun isBackgroundSyncEnabled(): Boolean = prefs.getBoolean("background_sync_enabled", true)
    fun setBackgroundSyncEnabled(enabled: Boolean) = prefs.edit { putBoolean("background_sync_enabled", enabled) }

    // --- Low Stock System Notification Preferences ---
    fun isLowStockAlertsEnabled(): Boolean = prefs.getBoolean("low_stock_alerts_enabled", true)
    fun setLowStockAlertsEnabled(enabled: Boolean) = prefs.edit { putBoolean("low_stock_alerts_enabled", enabled) }

    fun getLastLowStockFingerprint(): String = prefs.getString("last_low_stock_fingerprint", "") ?: ""
    fun setLastLowStockFingerprint(fingerprint: String) = prefs.edit { putString("last_low_stock_fingerprint", fingerprint) }

    fun getLastLowStockNotifiedTime(): Long = prefs.getLong("last_low_stock_notified_time", 0L)
    fun setLastLowStockNotifiedTime(time: Long) = prefs.edit { putLong("last_low_stock_notified_time", time) }
}
