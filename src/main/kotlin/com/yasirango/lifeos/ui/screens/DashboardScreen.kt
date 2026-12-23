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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yasirango.lifeos.data.Habit
import com.yasirango.lifeos.data.LifeOSState
import com.yasirango.lifeos.data.TaskItem
import com.yasirango.lifeos.ui.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val QUOTES = listOf(
    "Discipline is a decision you repeat daily.",
    "Small days, compounded, become a different life.",
    "Protect the deep-work block first.",
    "Review honestly, then adjust.",
    "Consistency beats intensity.",
    "Do the boring work properly.",
    "Your future income is built by today's reps.",
    "Process first. Results follow.",
    "Stay patient. Skill compounds quietly.",
    "Win the morning, win the day.",
    "Fewer inputs, more output.",
    "Rules protect you when emotions don't.",
    "Progress you can measure is progress you can repeat.",
    "Be the person your goals require."
)

@Composable
fun DashboardScreen(
    state: LifeOSState,
    timerLeftSec: Int,
    timerRunning: Boolean,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onLog25Min: () -> Unit,
    onToggleHabit: (Habit, String) -> Unit,
    onToggleTask: (TaskItem) -> Unit,
    onAddTask: (String) -> Unit,
    onDeleteTask: (TaskItem) -> Unit,
    scoreForDate: (String) -> Float,
    prodScore: Float,
    focusScore: Float,
    consistencyScore: Float,
    habitStreak: (Habit) -> Int
) {
    val p = LocalPalette.current
    val today = LocalDate.now()
    val todayStr = today.toString()
    val dateHeader = today.format(DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.ENGLISH))
    val dailyXp = state.dx[todayStr] ?: 0
    val focusToday = state.focus[todayStr] ?: 0
    val todayTasks = state.tasks.filter { it.date == todayStr }
    val quote = QUOTES[today.dayOfYear % QUOTES.size]
    var taskInput by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column {
            Text(
                text = dateHeader,
                color = p.text,
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "XP today: $dailyXp/150 (daily cap). Quests bonus XP is extra.",
                color = p.muted,
                fontSize = 14.sp
            )
        }

        // Hero Card
        LifeOSCard(
            modifier = Modifier.fillMaxWidth(),
            gradientBackground = Brush.linearGradient(
                listOf(Color(0xFF1C1560), p.p1)
            )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 24.dp)) {
                    Text(
                        text = quote,
                        color = p.text,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 27.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    val doneTasks = todayTasks.count { it.done }
                    Text(
                        text = "Next quest: Complete 3 tasks ($doneTasks/3)",
                        color = p.muted,
                        fontSize = 13.sp
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    LifeOSRing(scoreForDate(todayStr), "Today")
                    LifeOSRing(prodScore, "Productivity")
                    LifeOSRing(focusScore, "Focus")
                    LifeOSRing(consistencyScore, "Consistency")
                }
            }
        }

        // 3-Column Core Row
        Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Focus Timer
            LifeOSCard(modifier = Modifier.weight(1f).fillMaxHeight()) {
                Text("Focus timer", color = p.muted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                val mm = (timerLeftSec / 60).toString().padStart(2, '0')
                val ss = (timerLeftSec % 60).toString().padStart(2, '0')
                Text(
                    text = "$mm:$ss",
                    color = p.text,
                    fontSize = 52.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "${focusToday / 60}h ${focusToday % 60}m deep work today · target 3h",
                    color = p.muted,
                    fontSize = 13.sp
                )
                Spacer(Modifier.height(8.dp))
                LifeOSProgressBar(focusToday / 180f)
                Spacer(Modifier.weight(1f))
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrimaryButton(
                        text = if (timerRunning) "Pause" else "Start 50 min",
                        onClick = onToggleTimer
                    )
                    MiniButton(text = "Reset", onClick = onResetTimer)
                    MiniButton(text = "Log 25 min", onClick = onLog25Min)
                }
            }

            // Habits
            LifeOSCard(modifier = Modifier.weight(1f).fillMaxHeight()) {
                Text("Habits", color = p.muted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                if (state.habits.isEmpty()) {
                    Text("Add habits in Habits.", color = p.muted, fontSize = 13.sp)
                } else {
                    state.habits.forEachIndexed { idx, h ->
                        val done = h.log[todayStr] == 1
                        val st = habitStreak(h)
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            LifeOSCheck(checked = done, onToggle = { onToggleHabit(h, todayStr) })
                            Text(
                                text = h.name,
                                color = if (done) p.muted else p.text,
                                textDecoration = if (done) TextDecoration.LineThrough else null,
                                fontSize = 14.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = if (st > 0) "🔥 $st" else "–",
                                color = p.muted,
                                fontSize = 13.sp
                            )
                        }
                        if (idx < state.habits.lastIndex) {
                            Box(Modifier.fillMaxWidth().height(1.dp).background(p.line))
                        }
                    }
                }
            }

            // Today's Tasks
            LifeOSCard(modifier = Modifier.weight(1f).fillMaxHeight()) {
                Text("Today's tasks", color = p.muted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                if (todayTasks.isEmpty()) {
                    Text(
                        "Nothing planned. Add the 1 to 3 tasks that matter most.",
                        color = p.muted,
                        fontSize = 13.sp
                    )
                } else {
                    todayTasks.forEachIndexed { idx, t ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            LifeOSCheck(checked = t.done, onToggle = { onToggleTask(t) })
                            Text(
                                text = t.t,
                                color = if (t.done) p.muted else p.text,
                                textDecoration = if (t.done) TextDecoration.LineThrough else null,
                                fontSize = 14.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "×",
                                color = p.muted,
                                fontSize = 17.sp,
                                modifier = Modifier.clickable { onDeleteTask(t) }.padding(horizontal = 4.dp)
                            )
                        }
                        if (idx < todayTasks.lastIndex) {
                            Box(Modifier.fillMaxWidth().height(1.dp).background(p.line))
                        }
                    }
                }
                Spacer(Modifier.weight(1f))
                Spacer(Modifier.height(14.dp))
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
                        Text("Add a task, press Enter", color = p.muted, fontSize = 14.sp)
                    }
                    BasicTextField(
                        value = taskInput,
                        onValueChange = { taskInput = it },
                        singleLine = true,
                        textStyle = TextStyle(color = p.text, fontSize = 14.sp),
                        cursorBrush = SolidColor(p.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onPreviewKeyEvent {
                                if (it.key == Key.Enter && it.type == KeyEventType.KeyDown && taskInput.isNotBlank()) {
                                    onAddTask(taskInput.trim())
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
