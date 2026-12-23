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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yasirango.lifeos.data.Goal
import com.yasirango.lifeos.data.LifeOSState
import com.yasirango.lifeos.ui.*
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Composable
fun GoalsScreen(
    state: LifeOSState,
    onAddGoal: (String, String) -> Unit,
    onDeleteGoal: (Goal) -> Unit,
    onAddMilestone: (Goal, String) -> Unit,
    onToggleMilestone: (Goal, Int) -> Unit,
    onDeleteMilestone: (Goal, Int) -> Unit
) {
    val p = LocalPalette.current
    val today = LocalDate.now()
    var goalTitle by remember { mutableStateOf("") }
    var goalDue by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column {
            Text("Goals", color = p.text, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(2.dp))
            Text(
                "Milestones earn 20 XP. Finishing a goal earns 75.",
                color = p.muted,
                fontSize = 14.sp
            )
        }

        // Goal Cards Grid (2 columns)
        val rows = state.goals.chunked(2)
        rows.forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                pair.forEach { g ->
                    var msInput by remember(g.id) { mutableStateOf("") }
                    val total = g.ms.size
                    val doneCount = g.ms.count { it.d }
                    val pct = if (total > 0) doneCount.toFloat() / total else 0f
                    val dueText = if (g.due.isBlank()) {
                        "no deadline"
                    } else {
                        try {
                            val days = ChronoUnit.DAYS.between(today, LocalDate.parse(g.due))
                            if (days >= 0) "$days days left" else "overdue"
                        } catch (_: Exception) {
                            g.due
                        }
                    }

                    LifeOSCard(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(g.t, color = p.text, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text("$dueText · ${(pct * 100).toInt()}%", color = p.muted, fontSize = 12.sp)
                            }
                            Text(
                                "×",
                                color = p.muted,
                                fontSize = 18.sp,
                                modifier = Modifier.clickable { onDeleteGoal(g) }.padding(4.dp)
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        LifeOSProgressBar(pct)
                        Spacer(Modifier.height(10.dp))

                        g.ms.forEachIndexed { i, m ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                LifeOSCheck(checked = m.d, onToggle = { onToggleMilestone(g, i) })
                                Text(
                                    text = m.t,
                                    color = if (m.d) p.muted else p.text,
                                    textDecoration = if (m.d) TextDecoration.LineThrough else null,
                                    fontSize = 14.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    "×",
                                    color = p.muted,
                                    fontSize = 16.sp,
                                    modifier = Modifier.clickable { onDeleteMilestone(g, i) }.padding(horizontal = 4.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        val shape = RoundedCornerShape(12.dp)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(shape)
                                .background(p.sidebar)
                                .border(1.dp, p.line, shape)
                                .padding(horizontal = 12.dp, vertical = 9.dp)
                        ) {
                            if (msInput.isEmpty()) {
                                Text("Add milestone", color = p.muted, fontSize = 13.sp)
                            }
                            BasicTextField(
                                value = msInput,
                                onValueChange = { msInput = it },
                                singleLine = true,
                                textStyle = TextStyle(color = p.text, fontSize = 13.sp),
                                cursorBrush = SolidColor(p.primary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onPreviewKeyEvent {
                                        if (it.key == Key.Enter && it.type == KeyEventType.KeyDown && msInput.isNotBlank()) {
                                            onAddMilestone(g, msInput.trim())
                                            msInput = ""
                                            true
                                        } else false
                                    }
                            )
                        }
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        // New Goal Card
        LifeOSCard(modifier = Modifier.fillMaxWidth()) {
            Text("New goal", color = p.muted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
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
                    if (goalTitle.isEmpty()) {
                        Text("e.g. Land first paid dev project", color = p.muted, fontSize = 14.sp)
                    }
                    BasicTextField(
                        value = goalTitle,
                        onValueChange = { goalTitle = it },
                        singleLine = true,
                        textStyle = TextStyle(color = p.text, fontSize = 14.sp),
                        cursorBrush = SolidColor(p.primary),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Box(
                    modifier = Modifier
                        .width(160.dp)
                        .clip(shape)
                        .background(p.sidebar)
                        .border(1.dp, p.line, shape)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    if (goalDue.isEmpty()) {
                        Text("YYYY-MM-DD", color = p.muted, fontSize = 14.sp)
                    }
                    BasicTextField(
                        value = goalDue,
                        onValueChange = { goalDue = it },
                        singleLine = true,
                        textStyle = TextStyle(color = p.text, fontSize = 14.sp),
                        cursorBrush = SolidColor(p.primary),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                PrimaryButton(
                    text = "Add goal",
                    enabled = goalTitle.isNotBlank(),
                    onClick = {
                        onAddGoal(goalTitle.trim(), goalDue.trim())
                        goalTitle = ""
                        goalDue = ""
                    }
                )
            }
        }
    }
}
