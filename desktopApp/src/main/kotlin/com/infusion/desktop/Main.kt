package com.infusion.desktop

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.example.infusion_pos.shared.screens.SharedPosScreen
import java.awt.Dimension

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
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color(0xFFECEFF1)
            ) {
                SharedPosScreen()
            }
        }
    }
}
