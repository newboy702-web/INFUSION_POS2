package com.infusion.desktop

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.LocalSystemTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.SystemTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.example.infusion_pos.shared.screens.SharedPosScreen
import java.awt.Dimension
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.seconds
import org.jetbrains.skiko.SystemTheme as SkikoSystemTheme
import org.jetbrains.skiko.currentSystemTheme

private fun readDesktopSystemTheme(): SystemTheme {
    return when (currentSystemTheme) {
        SkikoSystemTheme.DARK -> SystemTheme.Dark
        SkikoSystemTheme.LIGHT -> SystemTheme.Light
        SkikoSystemTheme.UNKNOWN -> SystemTheme.Unknown
    }
}

@OptIn(InternalComposeUiApi::class)
fun main() {
    System.setProperty("skiko.windows.touch.enabled", "true")
    System.setProperty("sun.java2d.uiScale.enabled", "true")
    System.setProperty("skiko.vsync", "true")
    System.setProperty("skiko.fps", "60")
    if (System.getProperty("skiko.renderApi") == null) {
        System.setProperty("skiko.renderApi", "DIRECT3D")
    }

    application {
        val windowState = rememberWindowState(size = DpSize(1280.dp, 800.dp))
        Window(
            onCloseRequest = ::exitApplication,
            title = "Infusion POS Desktop App",
            icon = painterResource("icon.png"),
            state = windowState,
        ) {
            window.minimumSize = Dimension(960, 600)

            var systemTheme by remember { mutableStateOf(readDesktopSystemTheme()) }

            DisposableEffect(window) {
                val listener = object : WindowAdapter() {
                    override fun windowActivated(e: WindowEvent?) {
                        systemTheme = readDesktopSystemTheme()
                    }

                    override fun windowGainedFocus(e: WindowEvent?) {
                        systemTheme = readDesktopSystemTheme()
                    }
                }
                window.addWindowListener(listener)
                window.addWindowFocusListener(listener)
                onDispose {
                    window.removeWindowListener(listener)
                    window.removeWindowFocusListener(listener)
                }
            }

            LaunchedEffect(Unit) {
                while (isActive) {
                    val latest = withContext(Dispatchers.IO) { readDesktopSystemTheme() }
                    if (latest != systemTheme) {
                        systemTheme = latest
                    }
                    delay(1.seconds)
                }
            }

            CompositionLocalProvider(LocalSystemTheme provides systemTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = if (systemTheme == SystemTheme.Dark) Color(0xFF12181B) else Color(0xFFECEFF1),
                ) {
                    SharedPosScreen()
                }
            }
        }
    }
}
