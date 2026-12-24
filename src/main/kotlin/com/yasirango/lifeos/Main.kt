package com.yasirango.lifeos

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.window.WindowDraggableArea
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.yasirango.lifeos.data.*
import com.yasirango.lifeos.ui.*
import com.yasirango.lifeos.ui.screens.*
import kotlinx.coroutines.delay
import java.awt.FileDialog
import java.awt.Frame
import java.io.File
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
    val windowState = rememberWindowState(width = 1320.dp, height = 840.dp)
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

    fun award(base: LifeOSState, amount: Int, reason: String, free: Boolean = false): Pair<LifeOSState, Int> {
        val t = LocalDate.now().toString()
        var n = amount
        val dx = base.dx.toMutableMap()
        if (!free) {
            if (n > 0) {
                n = min(n, max(0, DAILY_CAP - (dx[t] ?: 0)))
                if (n == 0) {
                    showToast("Daily XP cap reached ($DAILY_CAP)")
                    return base to 0
                }
                dx[t] = (dx[t] ?: 0) + n
            } else {
                dx[t] = max(0, (dx[t] ?: 0) + n)
            }
        }
        val beforeLvl = levelFor(base.xp)
        val newXp = max(0, base.xp + n)
        val newCoins = max(0, base.coins + n)
        if (n > 0) showToast("+$n XP · $reason")
        if (levelFor(newXp) > beforeLvl) showToast("LEVEL UP → ${levelFor(newXp)}")
        return base.copy(xp = newXp, coins = newCoins, dx = dx) to n
    }

    fun exportBackup() {
        val fd = FileDialog(null as Frame?, "Export LifeOS Backup", FileDialog.SAVE)
        fd.file = "lifeos-backup-${LocalDate.now()}.json"
        fd.isVisible = true
        if (fd.directory != null && fd.file != null) {
            val updated = state.copy(lastExport = LocalDate.now().toString())
            Storage.exportToFile(updated, File(fd.directory, fd.file))
            updateState(updated)
            showToast("Backup file saved")
        }
    }

    fun importBackup() {
        val fd = FileDialog(null as Frame?, "Import LifeOS Backup", FileDialog.LOAD)
        fd.file = "*.json"
        fd.isVisible = true
        if (fd.directory != null && fd.file != null) {
            try {
                val loaded = Storage.importFromFile(File(fd.directory, fd.file))
                updateState(loaded)
                showToast("Backup imported")
            } catch (_: Exception) {
                showToast("Invalid backup file")
            }
        }
    }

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
                val (s2, _) = award(state.copy(focus = fm), 40, "Focus session")
                updateState(s2)
            }
        }
    }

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

    fun habitBest(h: Habit): Int {
        var best = 0
        var run = 0
        val today = LocalDate.now()
        for (i in 364 downTo 0) {
            val ds = today.minusDays(i.toLong()).toString()
            if (h.log[ds] == 1) run++
            else if (state.fd[ds] != 1) run = 0
            best = max(best, run)
        }
        return best
    }

    val today = LocalDate.now()
    val todayStr = today.toString()
    val weekStart = today.minusDays((today.dayOfWeek.value - 1).toLong())
    val weekKey = weekStart.toString()
    val weekDays = (0..6).map { weekStart.plusDays(it.toLong()) }.filter { !it.isAfter(today) }.map { it.toString() }

    val last7 = (0..6).map { today.minusDays(it.toLong()).toString() }
    val last14 = (0..13).map { today.minusDays(it.toLong()).toString() }
    val prodScore = run {
        val wt = state.tasks.filter { it.date in last7 }
        if (wt.isEmpty()) 0f else wt.count { it.done }.toFloat() / wt.size
    }
    val focusScore = min(1f, last7.sumOf { state.focus[it] ?: 0 } / 1260f)
    val consistencyScore = last14.map { habitRate(it) }.average().toFloat()

    fun toggleHabit(habit: Habit, d: String) {
        val k = "h${habit.id}$d"
        val log = habit.log.toMutableMap()
        val gx = state.gx.toMutableMap()
        val isDone = log[d] == 1
        var nextState = state
        if (isDone) {
            log.remove(d)
            val (s2, _) = award(nextState, -(gx[k] ?: 0), habit.name)
            gx.remove(k)
            nextState = s2.copy(gx = gx)
        } else {
            log[d] = 1
            val (s2, got) = award(nextState, 5, habit.name)
            gx[k] = got
            nextState = s2.copy(gx = gx)
        }
        val updatedHabits = nextState.habits.map { if (it.id == habit.id) it.copy(log = log) else it }
        nextState = nextState.copy(habits = updatedHabits)
        if (!isDone && updatedHabits.isNotEmpty() && updatedHabits.all { it.log[d] == 1 } && nextState.pb[d] != 1) {
            val pb = nextState.pb.toMutableMap()
            pb[d] = 1
            val (s3, _) = award(nextState.copy(pb = pb), 15, "Perfect day")
            nextState = s3
        }
        updateState(nextState)
    }

    fun toggleTask(task: TaskItem) {
        val k = "t${task.id}"
        val gx = state.gx.toMutableMap()
        var nextState = state
        if (!task.done) {
            val (s2, got) = award(nextState, 8, "Task done")
            gx[k] = got
            nextState = s2.copy(gx = gx)
        } else {
            val (s2, _) = award(nextState, -(gx[k] ?: 0), "Task undone")
            gx.remove(k)
            nextState = s2.copy(gx = gx)
        }
        updateState(nextState.copy(tasks = nextState.tasks.map { if (it.id == task.id) it.copy(done = !it.done) else it }))
    }

    val dailyQuests = listOf(
        QuestDef("Complete 3 tasks", state.tasks.count { it.date == todayStr && it.done }, 3, 20, "d${todayStr}0"),
        QuestDef("2 hours deep work", state.focus[todayStr] ?: 0, 120, 25, "d${todayStr}1"),
        QuestDef("Finish 80% of habits", (habitRate(todayStr) * 100).toInt(), 80, 20, "d${todayStr}2"),
        QuestDef("Write a journal entry", if ((state.jr[todayStr]?.x ?: 0) == 1) 1 else 0, 1, 15, "d${todayStr}3")
    )
    val weeklyQuests = listOf(
        QuestDef("5 days scoring 60+", weekDays.count { scoreForDate(it) >= 0.6f }, 5, 80, "w${weekKey}0"),
        QuestDef("10 hours deep work", weekDays.sumOf { state.focus[it] ?: 0 }, 600, 100, "w${weekKey}1"),
        QuestDef("3 perfect habit days", weekDays.count { state.pb[it] == 1 }, 3, 80, "w${weekKey}2"),
        QuestDef("4 journal days", weekDays.count { (state.jr[it]?.x ?: 0) == 1 }, 4, 60, "w${weekKey}3")
    )

    Window(
        onCloseRequest = ::exitApplication,
        title = "LifeOS",
        icon = painterResource("icon.png"),
        undecorated = true,
        state = windowState
    ) {
        LifeOSTheme(state.theme) {
            val p = LocalPalette.current
            val level = levelFor(state.xp)
            val floorXp = xpFloor(level)
            val nextXp = xpFloor(level + 1)
            val title = TITLES[min(6, (level - 1) / 4)]
            val maxStreak = state.habits.maxOfOrNull { habitStreak(it) } ?: 0

            Column(modifier = Modifier.fillMaxSize().background(p.bg).border(1.dp, p.line)) {
                // Custom Draggable Title Bar (matches app theme)
                WindowDraggableArea {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp)
                            .background(p.sidebar)
                            .border(1.dp, p.line)
                            .padding(start = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource("icon.png"),
                            contentDescription = "LifeOS",
                            modifier = Modifier.size(16.dp).clip(RoundedCornerShape(4.dp))
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("LifeOS", color = p.muted, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.weight(1f))

                        // Minimize
                        Box(
                            modifier = Modifier.size(width = 44.dp, height = 34.dp)
                                .clickable { windowState.isMinimized = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("—", color = p.muted, fontSize = 12.sp)
                        }
                        // Maximize / Restore
                        Box(
                            modifier = Modifier.size(width = 44.dp, height = 34.dp)
                                .clickable {
                                    windowState.placement = if (windowState.placement == WindowPlacement.Maximized) {
                                        WindowPlacement.Floating
                                    } else {
                                        WindowPlacement.Maximized
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("□", color = p.muted, fontSize = 13.sp)
                        }
                        // Close
                        Box(
                            modifier = Modifier.size(width = 44.dp, height = 34.dp)
                                .clickable { exitApplication() },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("×", color = p.muted, fontSize = 16.sp)
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        // Sidebar
                        Column(
                            modifier = Modifier
                                .width(224.dp)
                                .fillMaxHeight()
                                .background(p.sidebar)
                                .border(1.dp, p.line)
                                .padding(horizontal = 14.dp, vertical = 22.dp)
                        ) {
                            // Gradient LIFEOS Logo
                            Text(
                                text = "LIFEOS",
                                style = TextStyle(
                                    brush = Brush.horizontalGradient(listOf(p.primary, p.accent)),
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 4.sp
                                ),
                                modifier = Modifier.padding(start = 12.dp)
                            )
                            Text(
                                "PERSONAL COMMAND CENTER",
                                color = p.muted,
                                fontSize = 10.sp,
                                letterSpacing = 0.8.sp,
                                modifier = Modifier.padding(start = 12.dp, top = 4.dp, bottom = 16.dp)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(p.p1)
                                    .border(1.dp, p.line, RoundedCornerShape(16.dp)).padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp))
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

                            Spacer(Modifier.height(18.dp))

                            val groups = listOf(
                                "CORE" to listOf(NavView.Dashboard, NavView.Habits, NavView.Goals, NavView.Calendar),
                                "GROWTH" to listOf(NavView.Study, NavView.Journal, NavView.Analytics, NavView.Trading),
                                "GAME" to listOf(NavView.Quests, NavView.Recovery, NavView.Achievements, NavView.Rewards),
                                "SYSTEM" to listOf(NavView.Backups, NavView.Settings)
                            )

                            Column(
                                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                groups.forEach { (heading, views) ->
                                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(
                                            text = heading,
                                            color = p.muted.copy(alpha = 0.6f),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.2.sp,
                                            modifier = Modifier.padding(start = 12.dp, bottom = 2.dp)
                                        )
                                        views.forEach { view ->
                                            val selected = view == currentView
                                            Row(
                                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                                                    .background(
                                                        if (selected) Brush.horizontalGradient(listOf(Color(0xFF2A2070), p.p2))
                                                        else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                                                    )
                                                    .clickable { currentView = view }
                                                    .padding(horizontal = 12.dp, vertical = 7.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                Text(view.icon, color = if (selected) Color.White else p.muted, fontSize = 14.sp)
                                                Text(view.label, color = if (selected) Color.White else p.muted, fontSize = 14.sp)
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(10.dp))
                            Text(
                                "LifeOS v1.0 · Offline",
                                color = p.muted.copy(alpha = 0.5f),
                                fontSize = 11.sp,
                                modifier = Modifier.padding(start = 12.dp)
                            )
                        }

                        // Main Content
                        Column(
                            modifier = Modifier.weight(1f).fillMaxHeight()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 38.dp, vertical = 22.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(p.p1)
                                    .border(1.dp, p.line, RoundedCornerShape(18.dp)).padding(horizontal = 18.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Box(
                                    modifier = Modifier.size(46.dp).clip(RoundedCornerShape(14.dp))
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
                                        val fm = state.focus.toMutableMap()
                                        fm[todayStr] = (fm[todayStr] ?: 0) + 25
                                        updateState(state.copy(focus = fm))
                                        showToast("Logged. Manual logs earn no XP.")
                                    },
                                    onToggleHabit = ::toggleHabit,
                                    onToggleTask = ::toggleTask,
                                    onAddTask = { text ->
                                        updateState(state.copy(tasks = state.tasks + TaskItem(state.id, text, todayStr, false), id = state.id + 1))
                                    },
                                    onDeleteTask = { t -> updateState(state.copy(tasks = state.tasks.filter { it.id != t.id })) },
                                    scoreForDate = ::scoreForDate,
                                    prodScore = prodScore,
                                    focusScore = focusScore,
                                    consistencyScore = consistencyScore,
                                    habitStreak = ::habitStreak
                                )
                                NavView.Habits -> HabitsScreen(
                                    state = state,
                                    onToggleHabit = ::toggleHabit,
                                    onAddHabit = { name, cat ->
                                        updateState(state.copy(habits = state.habits + Habit(state.id, name, cat), id = state.id + 1))
                                    },
                                    onDeleteHabit = { h -> updateState(state.copy(habits = state.habits.filter { it.id != h.id })) },
                                    onFreezeYesterday = {
                                        val y = today.minusDays(1).toString()
                                        if (state.fz > 0 && state.fd[y] != 1) {
                                            val fd = state.fd.toMutableMap()
                                            fd[y] = 1
                                            updateState(state.copy(fz = state.fz - 1, fd = fd))
                                            showToast("Yesterday frozen")
                                        }
                                    },
                                    habitStreak = ::habitStreak,
                                    habitBest = ::habitBest,
                                    scoreForDate = ::scoreForDate
                                )
                                NavView.Goals -> GoalsScreen(
                                    state = state,
                                    onAddGoal = { t, due ->
                                        updateState(state.copy(goals = state.goals + Goal(state.id, t, due), id = state.id + 1))
                                    },
                                    onDeleteGoal = { g -> updateState(state.copy(goals = state.goals.filter { it.id != g.id })) },
                                    onAddMilestone = { g, t ->
                                        val updated = state.goals.map { if (it.id == g.id) it.copy(ms = it.ms + Milestone(t, false)) else it }
                                        updateState(state.copy(goals = updated))
                                    },
                                    onToggleMilestone = { g, i ->
                                        val k = "m${g.id}$i"
                                        val gx = state.gx.toMutableMap()
                                        val ms = g.ms.toMutableList()
                                        val m = ms[i]
                                        var nextState = state
                                        ms[i] = m.copy(d = !m.d)
                                        if (!m.d) {
                                            val (s2, got) = award(nextState, 20, "Milestone")
                                            gx[k] = got
                                            nextState = s2.copy(gx = gx)
                                        } else {
                                            val (s2, _) = award(nextState, -(gx[k] ?: 0), "Milestone undone")
                                            gx.remove(k)
                                            nextState = s2.copy(gx = gx)
                                        }
                                        val allDone = ms.isNotEmpty() && ms.all { it.d }
                                        var bFlag = g.b
                                        if (allDone && g.b == 0) {
                                            bFlag = 1
                                            val (s3, _) = award(nextState, 75, "Goal complete")
                                            nextState = s3
                                        }
                                        updateState(nextState.copy(goals = nextState.goals.map { if (it.id == g.id) it.copy(ms = ms, b = bFlag) else it }))
                                    },
                                    onDeleteMilestone = { g, i ->
                                        val ms = g.ms.toMutableList().apply { removeAt(i) }
                                        updateState(state.copy(goals = state.goals.map { if (it.id == g.id) it.copy(ms = ms) else it }))
                                    }
                                )
                                NavView.Calendar -> CalendarScreen(
                                    state = state,
                                    onAddTaskForDate = { ds, text ->
                                        updateState(state.copy(tasks = state.tasks + TaskItem(state.id, text, ds, false), id = state.id + 1))
                                    },
                                    onToggleTask = ::toggleTask,
                                    onDeleteTask = { t -> updateState(state.copy(tasks = state.tasks.filter { it.id != t.id })) },
                                    scoreForDate = ::scoreForDate
                                )
                                NavView.Study -> StudyScreen(
                                    state = state,
                                    onAddCourse = { c -> updateState(state.copy(courses = state.courses + c)) },
                                    onSaveNote = { noteId, course, titleText, bodyText ->
                                        if (noteId != null) {
                                            val updated = state.notes.map { if (it.id == noteId) it.copy(title = titleText, body = bodyText) else it }
                                            updateState(state.copy(notes = updated))
                                            showToast("Note saved")
                                            noteId
                                        } else {
                                            val newId = state.id
                                            val newNote = StudyNote(newId, course, titleText, bodyText, todayStr)
                                            var nextState = state.copy(notes = state.notes + newNote, id = newId + 1)
                                            if (bodyText.length >= 80) {
                                                val (s2, _) = award(nextState, 10, "Study note")
                                                nextState = s2
                                            }
                                            updateState(nextState)
                                            showToast("Note saved")
                                            newId
                                        }
                                    },
                                    onDeleteNote = { n -> updateState(state.copy(notes = state.notes.filter { it.id != n.id })) }
                                )
                                NavView.Journal -> JournalScreen(
                                    state = state,
                                    onUpdateEntry = { ds, entry ->
                                        val jr = state.jr.toMutableMap()
                                        var updatedEntry = entry
                                        var nextState = state
                                        if (entry.x == 0 && (entry.w + entry.l + entry.t).length >= 60) {
                                            updatedEntry = entry.copy(x = 1)
                                            val (s2, _) = award(nextState, 10, "Journal entry")
                                            nextState = s2
                                        }
                                        jr[ds] = updatedEntry
                                        updateState(nextState.copy(jr = jr))
                                    }
                                )
                                NavView.Analytics -> AnalyticsScreen(
                                    state = state,
                                    level = level,
                                    scoreForDate = ::scoreForDate,
                                    weekKey = weekKey,
                                    onUpdateWeeklyReview = { text ->
                                        val notes = state.note.toMutableMap()
                                        notes[weekKey] = text
                                        updateState(state.copy(note = notes))
                                    }
                                )
                                NavView.Trading -> TradingScreen(
                                    state = state,
                                    onToggleRule = { idx ->
                                        val rc = state.rc.toMutableMap()
                                        val list = (rc[todayStr] ?: List(state.rules.size) { false }).toMutableList()
                                        while (list.size <= idx) list.add(false)
                                        list[idx] = !list[idx]
                                        rc[todayStr] = list
                                        updateState(state.copy(rc = rc))
                                    },
                                    onAddTrade = { inst, rVal, note, followed ->
                                        val newTrade = Trade(todayStr, inst, rVal, note, followed)
                                        val (s2, _) = award(state.copy(trades = state.trades + newTrade), if (followed) 10 else 5, "Trade logged")
                                        updateState(s2)
                                    }
                                )
                                NavView.Backups -> BackupsScreen(
                                    state = state,
                                    onExport = ::exportBackup,
                                    onImport = ::importBackup,
                                    onRestoreSnapshot = { snap ->
                                        updateState(snap)
                                        showToast("Snapshot restored")
                                    }
                                )
                                NavView.Quests -> QuestsScreen(
                                    state = state,
                                    dailyQuests = dailyQuests,
                                    weeklyQuests = weeklyQuests,
                                    onClaimQuest = { q ->
                                        if (state.qc[q.key] != 1 && q.current >= q.goal) {
                                            val qc = state.qc.toMutableMap()
                                            qc[q.key] = 1
                                            val (s2, _) = award(state.copy(qc = qc), q.xp, "Quest complete", free = true)
                                            updateState(s2)
                                        }
                                    }
                                )
                                NavView.Recovery -> RecoveryScreen(
                                    state = state,
                                    onSaveRecovery = { hours, energy ->
                                        val sl = state.sl.toMutableMap()
                                        val existing = sl[todayStr] ?: RecoveryLog()
                                        var updated = existing.copy(h = hours, e = energy)
                                        var nextState = state
                                        if (existing.x == 0) {
                                            updated = updated.copy(x = 1)
                                            val (s2, _) = award(nextState, 5, "Recovery logged")
                                            nextState = s2
                                        }
                                        sl[todayStr] = updated
                                        updateState(nextState.copy(sl = sl))
                                    }
                                )
                                NavView.Achievements -> AchievementsScreen(
                                    state = state,
                                    level = level,
                                    habitStreak = ::habitStreak,
                                    habitBest = ::habitBest,
                                    onSelectTheme = { theme -> updateState(state.copy(theme = theme)) }
                                )
                                NavView.Rewards -> RewardsScreen(
                                    state = state,
                                    onBuyFreeze = {
                                        if (state.coins >= 300) {
                                            updateState(state.copy(coins = state.coins - 300, fz = state.fz + 1))
                                            showToast("Streak freeze added")
                                        }
                                    },
                                    onClaimReward = { r ->
                                        if (state.coins >= r.c) {
                                            updateState(state.copy(coins = state.coins - r.c))
                                            showToast("Enjoy: ${r.t}")
                                        }
                                    },
                                    onDeleteReward = { r -> updateState(state.copy(rewards = state.rewards.filter { it.id != r.id })) },
                                    onAddReward = { t, c ->
                                        updateState(state.copy(rewards = state.rewards + Reward(state.id, t, c), id = state.id + 1))
                                    }
                                )
                                NavView.Settings -> SettingsScreen(
                                    state = state,
                                    onUpdateName = { newName ->
                                        updateState(state.copy(name = newName))
                                        showToast("Profile updated")
                                    },
                                    onResetAll = {
                                        updateState(LifeOSState())
                                        timerRunning = false
                                        timerLeft = 3000
                                        showToast("All data reset")
                                    }
                                )
                            }
                        }
                    }

                    toastMsg?.let { msg ->
                        Box(
                            modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp)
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
}
