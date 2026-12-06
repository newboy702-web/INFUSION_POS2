package com.infusion.desktop

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.example.infusion_pos.shared.screens.SharedPosScreen
import java.awt.Dimension

fun main() = application {
    val windowState = rememberWindowState(size = DpSize(1280.dp, 800.dp))
    Window(
        onCloseRequest = ::exitApplication,
        title = "Infusion POS Desktop App",
        state = windowState,
    ) {
        window.minimumSize = Dimension(960, 600)
        SharedPosScreen()
    }
}
