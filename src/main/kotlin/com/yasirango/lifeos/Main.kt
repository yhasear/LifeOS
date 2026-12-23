package com.yasirango.lifeos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.yasirango.lifeos.data.Storage
import com.yasirango.lifeos.ui.LifeOSTheme
import com.yasirango.lifeos.ui.LocalPalette

fun main() = application {
    var state by remember { mutableStateOf(Storage.load().also { Storage.snapshotDaily(it) }) }

    Window(
        onCloseRequest = ::exitApplication,
        title = "LifeOS",
        state = rememberWindowState(width = 1280.dp, height = 820.dp)
    ) {
        LifeOSTheme(state.theme) {
            val p = LocalPalette.current
            Box(
                modifier = Modifier.fillMaxSize().background(p.bg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "LIFEOS · Ready for Shell & Dashboard",
                    color = p.text,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
