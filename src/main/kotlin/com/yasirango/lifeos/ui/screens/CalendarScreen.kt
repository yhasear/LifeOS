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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yasirango.lifeos.data.LifeOSState
import com.yasirango.lifeos.data.TaskItem
import com.yasirango.lifeos.ui.*
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle as JTextStyle
import java.util.Locale

@Composable
fun CalendarScreen(
    state: LifeOSState,
    onAddTaskForDate: (String, String) -> Unit,
    onToggleTask: (TaskItem) -> Unit,
    onDeleteTask: (TaskItem) -> Unit,
    scoreForDate: (String) -> Float
) {
    val p = LocalPalette.current
    val today = LocalDate.now()
    var currentMonth by remember { mutableStateOf(YearMonth.from(today)) }
    var selectedDate by remember { mutableStateOf(today) }
    var taskInput by remember { mutableStateOf("") }

    val selectedStr = selectedDate.toString()
    val monthTitle = "${currentMonth.month.getDisplayName(JTextStyle.FULL, Locale.ENGLISH)} ${currentMonth.year}"
    val firstDayOffset = (currentMonth.atDay(1).dayOfWeek.value - 1) // 0 = Monday
    val daysInMonth = currentMonth.lengthOfMonth()

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column {
            Text("Calendar", color = p.text, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(2.dp))
            Text(
                "Your month at a glance. Bar strength shows the day's score.",
                color = p.muted,
                fontSize = 14.sp
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Calendar Grid
            LifeOSCard(modifier = Modifier.weight(2f)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MiniButton("‹") { currentMonth = currentMonth.minusMonths(1) }
                    Text(monthTitle, color = p.text, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    MiniButton("›") { currentMonth = currentMonth.plusMonths(1) }
                }

                // Weekday headers
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("M", "T", "W", "T", "F", "S", "S").forEach { d ->
                        Text(
                            text = d,
                            color = p.muted,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))

                val totalCells = firstDayOffset + daysInMonth
                val weeks = (totalCells + 6) / 7
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (w in 0 until weeks) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            for (dow in 0 until 7) {
                                val cellIdx = w * 7 + dow
                                val dayNum = cellIdx - firstDayOffset + 1
                                if (dayNum in 1..daysInMonth) {
                                    val date = currentMonth.atDay(dayNum)
                                    val ds = date.toString()
                                    val isToday = date == today
                                    val isSel = date == selectedDate
                                    val tc = state.tasks.count { it.date == ds }
                                    val barAlpha = if (date.isAfter(today)) 0f else (0.15f + scoreForDate(ds) * 0.85f)
                                    val shape = RoundedCornerShape(12.dp)
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(68.dp)
                                            .clip(shape)
                                            .background(p.p2)
                                            .border(
                                                width = if (isSel) 2.dp else 1.dp,
                                                color = when {
                                                    isSel -> p.primary
                                                    isToday -> p.amber
                                                    else -> p.line
                                                },
                                                shape = shape
                                            )
                                            .clickable { selectedDate = date }
                                            .padding(6.dp)
                                    ) {
                                        Text("$dayNum", color = p.text, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp)
                                                .height(4.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(p.accent.copy(alpha = barAlpha))
                                        )
                                        if (tc > 0) {
                                            Text("$tc tasks", color = p.muted, fontSize = 10.sp)
                                        }
                                    }
                                } else {
                                    Spacer(Modifier.weight(1f).height(68.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Selected Day Panel
            LifeOSCard(modifier = Modifier.weight(1f)) {
                Text(selectedStr, color = p.muted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                val sScore = (scoreForDate(selectedStr) * 100).toInt()
                val focusMin = state.focus[selectedStr] ?: 0
                val jrMood = state.jr[selectedStr]?.m ?: 0
                val moodText = if (jrMood in 1..5) " · mood " + listOf("😞", "😕", "😐", "🙂", "😄")[jrMood - 1] else ""
                Text("Score $sScore · focus $focusMin min$moodText", color = p.muted, fontSize = 12.sp)
                Spacer(Modifier.height(4.dp))
                val doneHabs = state.habits.filter { it.log[selectedStr] == 1 }.joinToString(", ") { it.name }.ifEmpty { "none" }
                Text("Habits done: $doneHabs", color = p.muted, fontSize = 12.sp)
                Spacer(Modifier.height(12.dp))

                val dayTasks = state.tasks.filter { it.date == selectedStr }
                dayTasks.forEach { t ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LifeOSCheck(checked = t.done, onToggle = { onToggleTask(t) })
                        Text(
                            t.t,
                            color = if (t.done) p.muted else p.text,
                            textDecoration = if (t.done) TextDecoration.LineThrough else null,
                            fontSize = 14.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            "×",
                            color = p.muted,
                            fontSize = 16.sp,
                            modifier = Modifier.clickable { onDeleteTask(t) }.padding(horizontal = 4.dp)
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                val shape = RoundedCornerShape(12.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(p.sidebar)
                        .border(1.dp, p.line, shape)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    if (taskInput.isEmpty()) {
                        Text("Plan a task for this day", color = p.muted, fontSize = 13.sp)
                    }
                    BasicTextField(
                        value = taskInput,
                        onValueChange = { taskInput = it },
                        singleLine = true,
                        textStyle = TextStyle(color = p.text, fontSize = 13.sp),
                        cursorBrush = SolidColor(p.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onPreviewKeyEvent {
                                if (it.key == Key.Enter && it.type == KeyEventType.KeyDown && taskInput.isNotBlank()) {
                                    onAddTaskForDate(selectedStr, taskInput.trim())
                                    taskInput = ""
                                    true
                                } else false
                            }
                    )
                }
            }
        }
    }
}
