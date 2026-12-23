package com.yasirango.lifeos.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yasirango.lifeos.data.Habit
import com.yasirango.lifeos.data.LifeOSState
import com.yasirango.lifeos.ui.LifeOSCard
import com.yasirango.lifeos.ui.LocalPalette
import com.yasirango.lifeos.ui.MiniButton
import java.time.LocalDate
import java.time.format.TextStyle as JTextStyle
import java.util.Locale

private val HABIT_CATS = listOf("Mind", "Body", "Skill", "Trading")

@Composable
fun HabitsScreen(
    state: LifeOSState,
    onToggleHabit: (Habit, String) -> Unit,
    onAddHabit: (String, String) -> Unit,
    onDeleteHabit: (Habit) -> Unit,
    onFreezeYesterday: () -> Unit,
    habitStreak: (Habit) -> Int,
    habitBest: (Habit) -> Int,
    scoreForDate: (String) -> Float
) {
    val p = LocalPalette.current
    val today = LocalDate.now()
    val yesterdayStr = today.minusDays(1).toString()
    val last7Days = (6 downTo 0).map { today.minusDays(it.toLong()) }
    val last30Strs = (0..29).map { today.minusDays(it.toLong()).toString() }

    var newName by remember { mutableStateOf("") }
    var selectedCat by remember { mutableStateOf("Mind") }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column {
            Text("Habits", color = p.text, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(2.dp))
            Text(
                "Each check earns 5 XP. All habits in a day: +15 bonus.",
                color = p.muted,
                fontSize = 14.sp
            )
        }

        LifeOSCard(modifier = Modifier.fillMaxWidth()) {
            // Freeze row
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        "Streak freezes owned: ${state.fz}",
                        color = p.text,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        "Use one to protect your streak after a missed day. Buy freezes in Rewards.",
                        color = p.muted,
                        fontSize = 12.sp
                    )
                }
                MiniButton(
                    text = "Freeze yesterday",
                    enabled = state.fz > 0 && state.fd[yesterdayStr] != 1,
                    onClick = onFreezeYesterday
                )
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(p.line))

            // Habits list
            state.habits.forEach { h ->
                val pct30 = (last30Strs.count { h.log[it] == 1 } / 30f * 100f).toInt()
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(h.name, color = p.text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(p.p2)
                                    .padding(horizontal = 9.dp, vertical = 2.dp)
                            ) {
                                Text(h.cat, color = p.accent, fontSize = 11.sp)
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            "streak ${habitStreak(h)} · best ${habitBest(h)} · 30-day $pct30%",
                            color = p.muted,
                            fontSize = 12.sp
                        )
                    }

                    // 7-day buttons
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        last7Days.forEach { d ->
                            val ds = d.toString()
                            val on = h.log[ds] == 1
                            val label = d.dayOfWeek.getDisplayName(JTextStyle.NARROW, Locale.ENGLISH)
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(if (on) p.accent else Color.Transparent)
                                    .border(1.dp, if (on) p.accent else p.line, RoundedCornerShape(9.dp))
                                    .clickable { onToggleHabit(h, ds) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (on) Color(0xFF07102A) else p.muted,
                                    fontSize = 12.sp,
                                    fontWeight = if (on) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }

                    Text(
                        text = "×",
                        color = p.muted,
                        fontSize = 17.sp,
                        modifier = Modifier.clickable { onDeleteHabit(h) }.padding(horizontal = 6.dp)
                    )
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(p.line))
            }

            // Add habit row
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                    if (newName.isEmpty()) {
                        Text("New habit, press Enter", color = p.muted, fontSize = 14.sp)
                    }
                    BasicTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        singleLine = true,
                        textStyle = TextStyle(color = p.text, fontSize = 14.sp),
                        cursorBrush = SolidColor(p.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onPreviewKeyEvent {
                                if (it.key == Key.Enter && it.type == KeyEventType.KeyDown && newName.isNotBlank()) {
                                    onAddHabit(newName.trim(), selectedCat)
                                    newName = ""
                                    true
                                } else false
                            }
                    )
                }
                HABIT_CATS.forEach { cat ->
                    val on = cat == selectedCat
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .background(if (on) p.accent else Color.Transparent)
                            .border(1.dp, if (on) p.accent else p.line, RoundedCornerShape(99.dp))
                            .clickable { selectedCat = cat }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = cat,
                            color = if (on) Color(0xFF07102A) else p.muted,
                            fontSize = 12.sp,
                            fontWeight = if (on) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }

        // 17-week heatmap
        LifeOSCard(modifier = Modifier.fillMaxWidth()) {
            Text("Last 17 weeks", color = p.muted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            val start = today.minusDays(118L - ((today.dayOfWeek.value - 1) % 7) + 6L)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (col in 0 until 17) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (row in 0 until 7) {
                            val d = start.plusDays((col * 7 + row).toLong())
                            val alpha = if (d.isAfter(today)) 0f else (0.1f + scoreForDate(d.toString()) * 0.9f)
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(p.accent.copy(alpha = alpha))
                            )
                        }
                    }
                }
            }
        }
    }
}
