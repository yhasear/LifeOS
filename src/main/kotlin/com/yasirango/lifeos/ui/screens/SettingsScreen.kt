package com.yasirango.lifeos.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yasirango.lifeos.data.LifeOSState
import com.yasirango.lifeos.ui.LifeOSCard
import com.yasirango.lifeos.ui.LocalPalette
import com.yasirango.lifeos.ui.MiniButton
import com.yasirango.lifeos.ui.PrimaryButton

@Composable
fun SettingsScreen(
    state: LifeOSState,
    onUpdateName: (String) -> Unit,
    onResetAll: () -> Unit
) {
    val p = LocalPalette.current
    var nameInput by remember(state.name) { mutableStateOf(state.name) }
    var confirmReset by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column {
            Text("Settings", color = p.text, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(2.dp))
            Text("Customize your profile or reset LifeOS to a fresh start.", color = p.muted, fontSize = 14.sp)
        }

        // Profile Name Card
        LifeOSCard(modifier = Modifier.fillMaxWidth()) {
            Text("Profile", color = p.muted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            Text("Display name", color = p.muted, fontSize = 12.sp)
            Spacer(Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val shape = RoundedCornerShape(12.dp)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(shape)
                        .background(p.sidebar)
                        .border(1.dp, p.line, shape)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    if (nameInput.isEmpty()) {
                        Text("Enter your name", color = p.muted, fontSize = 14.sp)
                    }
                    BasicTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        singleLine = true,
                        textStyle = TextStyle(color = p.text, fontSize = 14.sp),
                        cursorBrush = SolidColor(p.primary),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                PrimaryButton(
                    text = "Save name",
                    enabled = nameInput.isNotBlank() && nameInput.trim() != state.name,
                    onClick = { onUpdateName(nameInput.trim()) }
                )
            }
        }

        // Reset Everything Card
        LifeOSCard(modifier = Modifier.fillMaxWidth()) {
            Text("Reset data", color = p.red, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                "Clears all tasks, habits, goals, XP, coins, notes, journal entries, trades, and resets the profile to defaults. Export a backup first if you want to keep your data.",
                color = p.muted,
                fontSize = 13.sp,
                lineHeight = 19.sp
            )
            Spacer(Modifier.height(14.dp))
            if (!confirmReset) {
                MiniButton(
                    text = "Reset everything",
                    onClick = { confirmReset = true }
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Are you sure?", color = p.red, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    PrimaryButton(
                        text = "Yes, reset all data",
                        onClick = {
                            onResetAll()
                            confirmReset = false
                        }
                    )
                    MiniButton(
                        text = "Cancel",
                        onClick = { confirmReset = false }
                    )
                }
            }
        }
    }
}
