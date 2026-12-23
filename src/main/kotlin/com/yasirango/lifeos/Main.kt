package com.yasirango.lifeos

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.yasirango.lifeos.data.*
import com.yasirango.lifeos.ui.*
import com.yasirango.lifeos.ui.screens.DashboardScreen
import kotlinx.coroutines.delay
import java.time.LocalDate
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

private const val DAILY_CAP = 150
private val TITLES = listOf("Rookie", "Apprentice", "Operator", "Strategist", "Elite", "Master", "Legend")

private fun levelFor(xp: Int): Int = floor(sqrt(xp / 150.0)).toInt() + 1
private fun xpFloor(level: Int): Int = 150 * (level - 1) * (level - 1)

fun main() = application {
    var state by remember { mutableStateOf(Storage.load().also { Storage.snapshotDaily(it) }) }
    var currentView by remember { mutableStateOf(NavView.Dashboard) }
    var timerLeft by remember { mutableStateOf(3000) }
    var timerRunning by remember { mutableStateOf(false) }
    var toastMsg by remember { mutableStateOf<String?>(null) }

    fun updateState(newState: LifeOSState) {
        state = newState
        Storage.save(newState)
    }

    fun showToast(msg: String) {
        toastMsg = msg
    }

    fun award(amount: Int, reason: String, free: Boolean = false): Pair<LifeOSState, Int> {
        val t = LocalDate.now().toString()
        var n = amount
        val dx = state.dx.toMutableMap()
        if (!free) {
            if (n > 0) {
                n = min(n, max(0, DAILY_CAP - (dx[t] ?: 0)))
                if (n == 0) {
                    showToast("Daily XP cap reached ($DAILY_CAP)")
                    return state to 0
                }
                dx[t] = (dx[t] ?: 0) + n
            } else {
                dx[t] = max(0, (dx[t] ?: 0) + n)
            }
        }
        val beforeLvl = levelFor(state.xp)
        val newXp = max(0, state.xp + n)
        val newCoins = max(0, state.coins + n)
        if (n > 0) showToast("+$n XP · $reason")
        if (levelFor(newXp) > beforeLvl) showToast("LEVEL UP → ${levelFor(newXp)}")
        return state.copy(xp = newXp, coins = newCoins, dx = dx) to n
    }

    // Live timer coroutine
    LaunchedEffect(timerRunning) {
        while (timerRunning) {
            delay(1000)
            if (timerLeft > 1) {
                timerLeft--
            } else {
                timerRunning = false
                timerLeft = 3000
                val t = LocalDate.now().toString()
                val fm = state.focus.toMutableMap()
                fm[t] = (fm[t] ?: 0) + 50
                val (s2, _) = award(40, "Focus session")
                updateState(s2.copy(focus = fm))
            }
        }
    }

    // Auto-hide toast
    LaunchedEffect(toastMsg) {
        if (toastMsg != null) {
            delay(2400)
            toastMsg = null
        }
    }

    fun habitRate(date: String): Float {
        if (state.habits.isEmpty()) return 0f
        return state.habits.count { it.log[date] == 1 }.toFloat() / state.habits.size
    }

    fun scoreForDate(date: String): Float {
        val parts = mutableListOf<Float>()
        if (state.habits.isNotEmpty()) parts.add(habitRate(date))
        val dayTasks = state.tasks.filter { it.date == date }
        if (dayTasks.isNotEmpty()) parts.add(dayTasks.count { it.done }.toFloat() / dayTasks.size)
        parts.add(min(1f, (state.focus[date] ?: 0) / 180f))
        return if (parts.isEmpty()) 0f else parts.sum() / parts.size
    }

    fun habitStreak(h: Habit): Int {
        var d = LocalDate.now()
        var n = 0
        if (h.log[d.toString()] != 1) d = d.minusDays(1)
        while (h.log[d.toString()] == 1 || state.fd[d.toString()] == 1) {
            if (h.log[d.toString()] == 1) n++
            d = d.minusDays(1)
        }
        return n
    }

    val last7 = (0..6).map { LocalDate.now().minusDays(it.toLong()).toString() }
    val last14 = (0..13).map { LocalDate.now().minusDays(it.toLong()).toString() }
    val prodScore = run {
        val wt = state.tasks.filter { it.date in last7 }
        if (wt.isEmpty()) 0f else wt.count { it.done }.toFloat() / wt.size
    }
    val focusScore = min(1f, last7.sumOf { state.focus[it] ?: 0 } / 1260f)
    val consistencyScore = last14.map { habitRate(it) }.average().toFloat()

    Window(
        onCloseRequest = ::exitApplication,
        title = "LifeOS",
        state = rememberWindowState(width = 1320.dp, height = 840.dp)
    ) {
        LifeOSTheme(state.theme) {
            val p = LocalPalette.current
            val level = levelFor(state.xp)
            val floorXp = xpFloor(level)
            val nextXp = xpFloor(level + 1)
            val title = TITLES[min(6, (level - 1) / 4)]
            val maxStreak = state.habits.maxOfOrNull { habitStreak(it) } ?: 0

            Box(modifier = Modifier.fillMaxSize().background(p.bg)) {
                Row(modifier = Modifier.fillMaxSize()) {
                    // Sidebar
                    Column(
                        modifier = Modifier
                            .width(224.dp)
                            .fillMaxHeight()
                            .background(p.sidebar)
                            .border(1.dp, p.line)
                            .padding(horizontal = 14.dp, vertical = 26.dp)
                    ) {
                        Text(
                            text = "LIFEOS",
                            color = p.accent,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 4.sp,
                            modifier = Modifier.padding(start = 12.dp)
                        )
                        Text(
                            text = "PERSONAL COMMAND CENTER",
                            color = p.muted,
                            fontSize = 10.sp,
                            letterSpacing = 0.8.sp,
                            modifier = Modifier.padding(start = 12.dp, top = 4.dp, bottom = 18.dp)
                        )

                        // Profile Pill
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(p.p1)
                                .border(1.dp, p.line, RoundedCornerShape(16.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Brush.linearGradient(listOf(p.primary, p.accent))),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("$level", color = Color(0xFF07102A), fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                            }
                            Column {
                                Text(state.name, color = p.text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("$title · 🔥 $maxStreak day streak", color = p.muted, fontSize = 11.sp)
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        // Nav Items
                        Column(
                            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            NavView.entries.forEach { view ->
                                val selected = view == currentView
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (selected) Brush.horizontalGradient(listOf(Color(0xFF2A2070), p.p2))
                                            else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                                        )
                                        .clickable { currentView = view }
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(view.icon, color = if (selected) Color.White else p.muted, fontSize = 14.sp)
                                    Text(view.label, color = if (selected) Color.White else p.muted, fontSize = 14.sp)
                                }
                            }
                        }
                    }

                    // Main Content
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 38.dp, vertical = 22.dp)
                    ) {
                        // Top HUD
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(p.p1)
                                .border(1.dp, p.line, RoundedCornerShape(18.dp))
                                .padding(horizontal = 18.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Brush.linearGradient(listOf(p.primary, p.accent))),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("$level", color = Color(0xFF07102A), fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(title, color = p.text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("${state.xp - floorXp}/${nextXp - floorXp} XP to level ${level + 1}", color = p.muted, fontSize = 13.sp)
                                }
                                Spacer(Modifier.height(6.dp))
                                LifeOSProgressBar((state.xp - floorXp).toFloat() / max(1, nextXp - floorXp))
                            }
                            Text("🪙 ${state.coins}", color = p.amber, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }

                        Spacer(Modifier.height(26.dp))

                        when (currentView) {
                            NavView.Dashboard -> DashboardScreen(
                                state = state,
                                timerLeftSec = timerLeft,
                                timerRunning = timerRunning,
                                onToggleTimer = { timerRunning = !timerRunning },
                                onResetTimer = { timerRunning = false; timerLeft = 3000 },
                                onLog25Min = {
                                    val t = LocalDate.now().toString()
                                    val fm = state.focus.toMutableMap()
                                    fm[t] = (fm[t] ?: 0) + 25
                                    updateState(state.copy(focus = fm))
                                    showToast("Logged. Manual logs earn no XP.")
                                },
                                onToggleHabit = { habit, d ->
                                    val k = "h${habit.id}$d"
                                    val log = habit.log.toMutableMap()
                                    val gx = state.gx.toMutableMap()
                                    val isDone = log[d] == 1
                                    var nextState = state
                                    if (isDone) {
                                        log.remove(d)
                                        val (s2, _) = award(-(gx[k] ?: 0), habit.name)
                                        gx.remove(k)
                                        nextState = s2.copy(gx = gx)
                                    } else {
                                        log[d] = 1
                                        val (s2, got) = award(5, habit.name)
                                        gx[k] = got
                                        nextState = s2.copy(gx = gx)
                                    }
                                    val updatedHabits = nextState.habits.map { if (it.id == habit.id) it.copy(log = log) else it }
                                    updateState(nextState.copy(habits = updatedHabits))
                                },
                                onToggleTask = { task ->
                                    val k = "t${task.id}"
                                    val gx = state.gx.toMutableMap()
                                    var nextState = state
                                    if (!task.done) {
                                        val (s2, got) = award(8, "Task done")
                                        gx[k] = got
                                        nextState = s2.copy(gx = gx)
                                    } else {
                                        val (s2, _) = award(-(gx[k] ?: 0), "Task undone")
                                        gx.remove(k)
                                        nextState = s2.copy(gx = gx)
                                    }
                                    val updated = nextState.tasks.map { if (it.id == task.id) it.copy(done = !it.done) else it }
                                    updateState(nextState.copy(tasks = updated))
                                },
                                onAddTask = { text ->
                                    val t = LocalDate.now().toString()
                                    val newTask = TaskItem(state.id, text, t, false)
                                    updateState(state.copy(tasks = state.tasks + newTask, id = state.id + 1))
                                },
                                onDeleteTask = { task ->
                                    updateState(state.copy(tasks = state.tasks.filter { it.id != task.id }))
                                },
                                scoreForDate = ::scoreForDate,
                                prodScore = prodScore,
                                focusScore = focusScore,
                                consistencyScore = consistencyScore,
                                habitStreak = ::habitStreak
                            )
                            else -> {
                                LifeOSCard(modifier = Modifier.fillMaxWidth()) {
                                    Text(currentView.label, color = p.text, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(6.dp))
                                    Text("Next up in our build queue.", color = p.muted, fontSize = 14.sp)
                                }
                            }
                        }
                    }
                }

                // Toast
                toastMsg?.let { msg ->
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(24.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.horizontalGradient(listOf(p.primary, p.accent)))
                            .padding(horizontal = 18.dp, vertical = 11.dp)
                    ) {
                        Text(msg, color = Color(0xFF07102A), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}
