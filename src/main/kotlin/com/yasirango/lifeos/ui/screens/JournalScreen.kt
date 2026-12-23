package com.yasirango.lifeos.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yasirango.lifeos.data.JournalEntry
import com.yasirango.lifeos.data.LifeOSState
import com.yasirango.lifeos.ui.LifeOSCard
import com.yasirango.lifeos.ui.LocalPalette
import java.time.LocalDate

private val MOODS = listOf("😞", "😕", "😐", "🙂", "😄")

@Composable
fun JournalScreen(
    state: LifeOSState,
    onUpdateEntry: (date: String, entry: JournalEntry) -> Unit
) {
    val p = LocalPalette.current
    var selectedDate by remember { mutableStateOf(LocalDate.now().toString()) }
    val entry = state.jr[selectedDate] ?: JournalEntry()
    val past = state.jr.keys.filter { it != selectedDate }.sortedDescending().take(10)

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column {
            Text("Journal", color = p.text, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(2.dp))
            Text(
                "Reflect on the day. A real entry (60+ characters) earns 10 XP once a day.",
                color = p.muted,
                fontSize = 14.sp
            )
        }

        LifeOSCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                val shape = RoundedCornerShape(12.dp)
                Box(
                    modifier = Modifier
                        .width(150.dp)
                        .clip(shape)
                        .background(p.sidebar)
                        .border(1.dp, p.line, shape)
                        .padding(horizontal = 12.dp, vertical = 9.dp)
                ) {
                    BasicTextField(
                        value = selectedDate,
                        onValueChange = { if (it.length <= 10) selectedDate = it },
                        singleLine = true,
                        textStyle = TextStyle(color = p.text, fontSize = 14.sp),
                        cursorBrush = SolidColor(p.primary),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MOODS.forEachIndexed { idx, emoji ->
                        val mVal = idx + 1
                        val on = entry.m == mVal
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (on) p.p2 else Color.Transparent)
                                .border(2.dp, if (on) p.primary else Color.Transparent, RoundedCornerShape(12.dp))
                                .clickable { onUpdateEntry(selectedDate, entry.copy(m = mVal)) }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(emoji, fontSize = 22.sp)
                        }
                    }
                }
            }

            val prompts = listOf(
                Triple("What did I do well today?", entry.w) { v: String -> entry.copy(w = v) },
                Triple("What did I learn or get wrong?", entry.l) { v: String -> entry.copy(l = v) },
                Triple("What is my main focus tomorrow?", entry.t) { v: String -> entry.copy(t = v) }
            )
            prompts.forEach { (label, value, updater) ->
                Spacer(Modifier.height(16.dp))
                Text(label, color = p.muted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                val shape = RoundedCornerShape(12.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(82.dp)
                        .clip(shape)
                        .background(p.sidebar)
                        .border(1.dp, p.line, shape)
                        .padding(12.dp)
                ) {
                    BasicTextField(
                        value = value,
                        onValueChange = { onUpdateEntry(selectedDate, updater(it)) },
                        textStyle = TextStyle(color = p.text, fontSize = 14.sp, lineHeight = 20.sp),
                        cursorBrush = SolidColor(p.primary),
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        LifeOSCard(modifier = Modifier.fillMaxWidth()) {
            Text("Past entries", color = p.muted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            if (past.isEmpty()) {
                Text("Your entries will appear here.", color = p.muted, fontSize = 13.sp)
            } else {
                past.forEach { d ->
                    val e = state.jr[d]
                    val preview = (e?.w?.ifBlank { e.l } ?: "").take(90)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .border(1.dp, p.line, RoundedCornerShape(99.dp))
                                .clickable { selectedDate = d }
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(d, color = p.text, fontSize = 12.sp)
                        }
                        Text(preview, color = p.muted, fontSize = 13.sp, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
