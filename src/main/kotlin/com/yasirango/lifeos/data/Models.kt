package com.yasirango.lifeos.data

import kotlinx.serialization.Serializable

@Serializable
data class Habit(
    val id: Int,
    val name: String,
    val cat: String = "Mind",
    val log: Map<String, Int> = emptyMap()
)

@Serializable
data class TaskItem(
    val id: Int,
    val t: String,
    val date: String,
    val done: Boolean = false
)

@Serializable
data class Milestone(
    val t: String,
    val d: Boolean = false
)

@Serializable
data class Goal(
    val id: Int,
    val t: String,
    val due: String = "",
    val ms: List<Milestone> = emptyList(),
    val b: Int = 0
)

@Serializable
data class Trade(
    val date: String,
    val p: String,
    val r: Double,
    val n: String = "",
    val f: Boolean = false
)

@Serializable
data class JournalEntry(
    val m: Int = 0,
    val w: String = "",
    val l: String = "",
    val t: String = "",
    val x: Int = 0
)

@Serializable
data class StudyNote(
    val id: Int,
    val course: String,
    val title: String = "",
    val body: String = "",
    val date: String
)

@Serializable
data class Reward(
    val id: Int,
    val t: String,
    val c: Int
)

@Serializable
data class RecoveryLog(
    val h: Double? = null,
    val e: Int? = null,
    val x: Int = 0
)

@Serializable
data class LifeOSState(
    val habits: List<Habit> = listOf(
        Habit(1, "3h deep work", "Skill"),
        Habit(2, "Train or walk", "Body"),
        Habit(3, "Sleep before 11pm", "Body"),
        Habit(4, "No feed scrolling", "Mind")
    ),
    val tasks: List<TaskItem> = emptyList(),
    val goals: List<Goal> = emptyList(),
    val focus: Map<String, Int> = emptyMap(),
    val trades: List<Trade> = emptyList(),
    val rules: List<String> = listOf(
        "Risk 1% or less per trade",
        "Only A+ setups",
        "Stop after 2 losses"
    ),
    val rc: Map<String, List<Boolean>> = emptyMap(),
    val note: Map<String, String> = emptyMap(),
    val jr: Map<String, JournalEntry> = emptyMap(),
    val courses: List<String> = listOf("General"),
    val notes: List<StudyNote> = emptyList(),
    val rewards: List<Reward> = listOf(
        Reward(5, "Watch one episode", 150),
        Reward(6, "Favourite meal", 400)
    ),
    val xp: Int = 0,
    val coins: Int = 0,
    val pb: Map<String, Int> = emptyMap(),
    val name: String = "Yasir",
    val theme: String = "Violet",
    val gx: Map<String, Int> = emptyMap(),
    val dx: Map<String, Int> = emptyMap(),
    val fd: Map<String, Int> = emptyMap(),
    val fz: Int = 0,
    val qc: Map<String, Int> = emptyMap(),
    val sl: Map<String, RecoveryLog> = emptyMap(),
    val lastExport: String? = null,
    val id: Int = 10
)

enum class NavView(val label: String, val icon: String) {
    Dashboard("Dashboard", "◈"),
    Habits("Habits", "↻"),
    Goals("Goals", "◎"),
    Calendar("Calendar", "▦"),
    Study("Study", "✎"),
    Journal("Journal", "☰"),
    Analytics("Analytics", "△"),
    Trading("Trading", "↗"),
    Backups("Backups", "⛁"),
    Quests("Quests", "⚑"),
    Recovery("Recovery", "☾"),
    Achievements("Achievements", "♛"),
    Rewards("Rewards", "★"),
    Settings("Settings", "⚙")
}
