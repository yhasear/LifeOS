package com.yasirango.lifeos.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yasirango.lifeos.data.LifeOSState
import com.yasirango.lifeos.ui.LifeOSCard
import com.yasirango.lifeos.ui.LocalPalette
import java.time.LocalDate
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun AnalyticsScreen(
    state: LifeOSState,
    level: Int,
    scoreForDate: (String) -> Float,
    weekKey: String,
    onUpdateWeeklyReview: (String) -> Unit
) {
    val p = LocalPalette.current
    val today = LocalDate.now()
    val d30 = (29 downTo 0).map { today.minusDays(it.toLong()) }
    val totalFocus = state.focus.values.sum()
    val doneTasks = state.tasks.count { it.done }

    val byWeekday = IntArray(7)
    state.focus.forEach { (dateStr, mins) ->
        try {
            val dow = LocalDate.parse(dateStr).dayOfWeek.value % 7 // Sun = 0 .. Sat = 6
            byWeekday[dow] += mins
        } catch (_: Exception) { }
    }
    val maxWd = max(1, byWeekday.maxOrNull() ?: 1)

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column {
            Text("Analytics", color = p.text, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(2.dp))
            Text("See what is working. Change what is not.", color = p.muted, fontSize = 14.sp)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            LifeOSCard(modifier = Modifier.weight(1f)) {
                Text("${state.xp}", color = p.text, fontSize = 40.sp, fontWeight = FontWeight.ExtraBold)
                Text("lifetime XP · level $level", color = p.muted, fontSize = 13.sp)
            }
            LifeOSCard(modifier = Modifier.weight(1f)) {
                Text("${"%.1f".format(totalFocus / 60f)}h", color = p.text, fontSize = 40.sp, fontWeight = FontWeight.ExtraBold)
                Text("total deep work", color = p.muted, fontSize = 13.sp)
            }
            LifeOSCard(modifier = Modifier.weight(1f)) {
                Text("$doneTasks", color = p.text, fontSize = 40.sp, fontWeight = FontWeight.ExtraBold)
                Text("tasks completed · ${state.jr.size} journal days", color = p.muted, fontSize = 13.sp)
            }
        }

        // 30-day score chart
        LifeOSCard(modifier = Modifier.fillMaxWidth()) {
            Text("Daily score, last 30 days", color = p.muted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
                val path = Path()
                d30.forEachIndexed { i, d ->
                    val x = i * size.width / 29f
                    val y = size.height - scoreForDate(d.toString()).coerceIn(0f, 1f) * (size.height - 10.dp.toPx()) - 5.dp.toPx()
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(
                    path = path,
                    color = p.accent,
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(d30.first().toString().takeLast(5), color = p.muted, fontSize = 11.sp)
                Text(d30.last().toString().takeLast(5), color = p.muted, fontSize = 11.sp)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            LifeOSCard(modifier = Modifier.weight(1f)) {
                Text("Focus by weekday", color = p.muted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                val names = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
                names.forEachIndexed { i, name ->
                    val pct = byWeekday[i].toFloat() / maxWd
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(name, color = p.muted, fontSize = 12.sp, modifier = Modifier.width(42.dp))
                        Box(modifier = Modifier.weight(1f).height(10.dp).clip(RoundedCornerShape(6.dp)).background(p.p2)) {
                            Box(modifier = Modifier.fillMaxHeight().fillMaxWidth(pct).clip(RoundedCornerShape(6.dp)).background(p.primary))
                        }
                        Text("${(pct * 100).roundToInt()}%", color = p.muted, fontSize = 12.sp, modifier = Modifier.width(40.dp))
                    }
                }
            }

            LifeOSCard(modifier = Modifier.weight(1f)) {
                Text("Habit completion, 30 days", color = p.muted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                state.habits.forEach { h ->
                    val pct = d30.count { h.log[it.toString()] == 1 }.toFloat() / 30f
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(h.name, color = p.muted, fontSize = 12.sp, modifier = Modifier.width(120.dp))
                        Box(modifier = Modifier.weight(1f).height(10.dp).clip(RoundedCornerShape(6.dp)).background(p.p2)) {
                            Box(modifier = Modifier.fillMaxHeight().fillMaxWidth(pct).clip(RoundedCornerShape(6.dp)).background(p.primary))
                        }
                        Text("${(pct * 100).roundToInt()}%", color = p.muted, fontSize = 12.sp, modifier = Modifier.width(40.dp))
                    }
                }
            }
        }

        LifeOSCard(modifier = Modifier.fillMaxWidth()) {
            Text("Weekly review", color = p.muted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            val shape = RoundedCornerShape(12.dp)
            Box(
                modifier = Modifier.fillMaxWidth().height(100.dp).clip(shape).background(p.sidebar)
                    .border(1.dp, p.line, shape).padding(12.dp)
            ) {
                val reviewText = state.note[weekKey] ?: ""
                if (reviewText.isEmpty()) {
                    Text("What worked? What failed? One change for next week.", color = p.muted, fontSize = 14.sp)
                }
                BasicTextField(
                    value = reviewText,
                    onValueChange = onUpdateWeeklyReview,
                    textStyle = TextStyle(color = p.text, fontSize = 14.sp, lineHeight = 20.sp),
                    cursorBrush = SolidColor(p.primary),
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
