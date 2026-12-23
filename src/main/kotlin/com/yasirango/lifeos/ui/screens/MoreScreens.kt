package com.yasirango.lifeos.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yasirango.lifeos.data.Habit
import com.yasirango.lifeos.data.LifeOSState
import com.yasirango.lifeos.data.Reward
import com.yasirango.lifeos.data.Storage
import com.yasirango.lifeos.ui.*
import java.io.File
import java.time.LocalDate
import kotlin.math.min

data class QuestDef(val title: String, val current: Int, val goal: Int, val xp: Int, val key: String)

@Composable
fun QuestsScreen(
    state: LifeOSState,
    dailyQuests: List<QuestDef>,
    weeklyQuests: List<QuestDef>,
    onClaimQuest: (QuestDef) -> Unit
) {
    val p = LocalPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column {
            Text("Quests", color = p.text, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(2.dp))
            Text("Quest rewards bypass the daily XP cap. Daily quests reset at midnight, weekly on Monday.", color = p.muted, fontSize = 14.sp)
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            LifeOSCard(modifier = Modifier.weight(1f)) {
                Text("Daily quests", color = p.muted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                dailyQuests.forEach { q ->
                    val claimed = state.qc[q.key] == 1
                    val ok = q.current >= q.goal
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(q.title, color = p.text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Box(Modifier.clip(RoundedCornerShape(99.dp)).background(p.p2).padding(horizontal = 8.dp, vertical = 2.dp)) {
                                    Text("+${q.xp} XP", color = p.accent, fontSize = 11.sp)
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            LifeOSProgressBar(q.current.toFloat() / q.goal)
                            Spacer(Modifier.height(4.dp))
                            Text("${min(q.current, q.goal)}/${q.goal}", color = p.muted, fontSize = 11.sp)
                        }
                        PrimaryButton(if (claimed) "Claimed" else "Claim", enabled = ok && !claimed) { onClaimQuest(q) }
                    }
                }
            }
            LifeOSCard(modifier = Modifier.weight(1f)) {
                Text("Weekly quests", color = p.muted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                weeklyQuests.forEach { q ->
                    val claimed = state.qc[q.key] == 1
                    val ok = q.current >= q.goal
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(q.title, color = p.text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Box(Modifier.clip(RoundedCornerShape(99.dp)).background(p.p2).padding(horizontal = 8.dp, vertical = 2.dp)) {
                                    Text("+${q.xp} XP", color = p.accent, fontSize = 11.sp)
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            LifeOSProgressBar(q.current.toFloat() / q.goal)
                            Spacer(Modifier.height(4.dp))
                            Text("${min(q.current, q.goal)}/${q.goal}", color = p.muted, fontSize = 11.sp)
                        }
                        PrimaryButton(if (claimed) "Claimed" else "Claim", enabled = ok && !claimed) { onClaimQuest(q) }
                    }
                }
            }
        }
    }
}

@Composable
fun AchievementsScreen(
    state: LifeOSState,
    level: Int,
    habitStreak: (Habit) -> Int,
    habitBest: (Habit) -> Int,
    onSelectTheme: (String) -> Unit
) {
    val p = LocalPalette.current
    val totalFocus = state.focus.values.sum()
    val badges = listOf(
        "First task done" to state.tasks.any { it.done },
        "7-day habit streak" to state.habits.any { habitStreak(it) >= 7 },
        "10 hours deep work" to (totalFocus >= 600),
        "Reach level 5" to (level >= 5),
        "7 journal days" to (state.jr.size >= 7),
        "10 study notes" to (state.notes.size >= 10),
        "10 trades logged" to (state.trades.size >= 10),
        "Reach level 10" to (level >= 10),
        "30-day habit streak" to state.habits.any { habitBest(it) >= 30 },
        "50 tasks completed" to (state.tasks.count { it.done } >= 50)
    )
    val unlocks = listOf(
        Triple(1, "Violet theme", "Violet"),
        Triple(3, "Emerald theme", "Emerald"),
        Triple(5, "Gold theme", "Gold"),
        Triple(8, "Crimson theme", "Crimson")
    )
    val earnedCount = badges.count { it.second }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column {
            Text("Achievements", color = p.text, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(2.dp))
            Text("$earnedCount/${badges.size} badges earned · level $level · ${state.xp} XP. Level up to unlock more.", color = p.muted, fontSize = 14.sp)
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            LifeOSCard(modifier = Modifier.weight(1f)) {
                Text("Theme Unlocks", color = p.muted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                unlocks.forEach { (reqLv, label, themeKey) ->
                    val ok = level >= reqLv
                    val (c1, c2) = ThemeAccents[themeKey]!!
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(Modifier.size(22.dp).clip(CircleShape).background(Brush.linearGradient(listOf(c1, c2))))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(label, color = if (ok) p.text else p.muted, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Level $reqLv · ${150 * (reqLv - 1) * (reqLv - 1)} XP", color = p.muted, fontSize = 12.sp)
                        }
                        if (ok) {
                            MiniButton(if (state.theme == themeKey) "Active" else "Use") { onSelectTheme(themeKey) }
                        } else {
                            Text("Locked", color = p.muted, fontSize = 12.sp)
                        }
                    }
                    Box(Modifier.fillMaxWidth().height(1.dp).background(p.line))
                }
            }
            LifeOSCard(modifier = Modifier.weight(1f)) {
                Text("Badges", color = p.muted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    badges.chunked(2).forEach { pair ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            pair.forEach { (label, earned) ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (earned) Color(0xFF2A2110) else Color.Transparent)
                                        .border(1.dp, if (earned) p.amber else p.line, RoundedCornerShape(14.dp))
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = if (earned) "★ $label" else label,
                                        color = if (earned) p.amber else p.muted,
                                        fontSize = 13.sp,
                                        fontWeight = if (earned) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RewardsScreen(
    state: LifeOSState,
    onBuyFreeze: () -> Unit,
    onClaimReward: (Reward) -> Unit,
    onDeleteReward: (Reward) -> Unit,
    onAddReward: (String, Int) -> Unit
) {
    val p = LocalPalette.current
    var rewTitle by remember { mutableStateOf("") }
    var rewCost by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column {
            Text("Rewards", color = p.text, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(2.dp))
            Text("You have ${state.coins} coins. Earn them with XP, spend them on rewards you set yourself.", color = p.muted, fontSize = 14.sp)
        }
        LifeOSCard(modifier = Modifier.fillMaxWidth()) {
            Text("Reward shop", color = p.muted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Streak freeze", color = p.text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Protects one missed day · 🪙 300 · you own ${state.fz}", color = p.muted, fontSize = 12.sp)
                }
                PrimaryButton("Buy", enabled = state.coins >= 300, onClick = onBuyFreeze)
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(p.line))

            state.rewards.forEach { r ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(r.t, color = p.text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("🪙 ${r.c}", color = p.muted, fontSize = 12.sp)
                    }
                    PrimaryButton("Claim", enabled = state.coins >= r.c) { onClaimReward(r) }
                    Text(
                        "×", color = p.muted, fontSize = 17.sp,
                        modifier = Modifier.clickable { onDeleteReward(r) }.padding(horizontal = 4.dp)
                    )
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(p.line))
            }

            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                val shape = RoundedCornerShape(12.dp)
                Box(
                    modifier = Modifier.weight(1f).clip(shape).background(p.sidebar)
                        .border(1.dp, p.line, shape).padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    if (rewTitle.isEmpty()) Text("Reward", color = p.muted, fontSize = 14.sp)
                    BasicTextField(
                        value = rewTitle, onValueChange = { rewTitle = it }, singleLine = true,
                        textStyle = TextStyle(color = p.text, fontSize = 14.sp),
                        cursorBrush = SolidColor(p.primary), modifier = Modifier.fillMaxWidth()
                    )
                }
                Box(
                    modifier = Modifier.width(100.dp).clip(shape).background(p.sidebar)
                        .border(1.dp, p.line, shape).padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    if (rewCost.isEmpty()) Text("Cost", color = p.muted, fontSize = 14.sp)
                    BasicTextField(
                        value = rewCost, onValueChange = { rewCost = it }, singleLine = true,
                        textStyle = TextStyle(color = p.text, fontSize = 14.sp),
                        cursorBrush = SolidColor(p.primary), modifier = Modifier.fillMaxWidth()
                    )
                }
                PrimaryButton("Add") {
                    val c = rewCost.toIntOrNull()
                    if (rewTitle.isNotBlank() && c != null && c > 0) {
                        onAddReward(rewTitle.trim(), c)
                        rewTitle = ""; rewCost = ""
                    }
                }
            }
        }
    }
}

@Composable
fun BackupsScreen(
    state: LifeOSState,
    onExport: () -> Unit,
    onImport: () -> Unit,
    onRestoreSnapshot: (LifeOSState) -> Unit
) {
    val p = LocalPalette.current
    val snaps = remember(state.xp, state.tasks.size, state.habits.size) { Storage.listSnapshots() }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column {
            Text("Backups", color = p.text, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(2.dp))
            Text("LifeOS keeps a daily snapshot (last 7). Export a JSON backup file weekly — fully compatible with your web app.", color = p.muted, fontSize = 14.sp)
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            LifeOSCard(modifier = Modifier.weight(1f)) {
                Text("Backup file", color = p.muted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("Last exported: ${state.lastExport ?: "never"}", color = p.muted, fontSize = 13.sp)
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PrimaryButton("Export backup file", onClick = onExport)
                    MiniButton("Import JSON backup", onClick = onImport)
                }
            }
            LifeOSCard(modifier = Modifier.weight(1f)) {
                Text("Daily snapshots", color = p.muted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                if (snaps.isEmpty()) {
                    Text("Snapshots appear after your first day of use.", color = p.muted, fontSize = 13.sp)
                } else {
                    snaps.forEach { (dateKey, snapState) ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(dateKey, color = p.text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("${snapState.xp} XP · ${snapState.habits.size} habits · ${snapState.tasks.size} tasks", color = p.muted, fontSize = 12.sp)
                            }
                            MiniButton("Restore") { onRestoreSnapshot(snapState) }
                        }
                        Box(Modifier.fillMaxWidth().height(1.dp).background(p.line))
                    }
                }
            }
        }
    }
}
