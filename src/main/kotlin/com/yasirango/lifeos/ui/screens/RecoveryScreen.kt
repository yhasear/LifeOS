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
import com.yasirango.lifeos.data.LifeOSState
import com.yasirango.lifeos.ui.LifeOSCard
import com.yasirango.lifeos.ui.LocalPalette
import com.yasirango.lifeos.ui.PrimaryButton
import java.time.LocalDate
import kotlin.math.roundToInt

@Composable
fun RecoveryScreen(
    state: LifeOSState,
    onSaveRecovery: (hours: Double, energy: Int?) -> Unit
) {
    val p = LocalPalette.current
    val today = LocalDate.now()
    val todayStr = today.toString()
    val existing = state.sl[todayStr]
    var hoursText by remember(existing?.h) { mutableStateOf(existing?.h?.toString() ?: "") }
    var energy by remember(existing?.e) { mutableStateOf(existing?.e) }

    val allWithHours = state.sl.keys.filter { state.sl[it]?.h != null }
    val hi = allWithHours.filter { (state.sl[it]?.h ?: 0.0) >= 7.0 }
    val lo = allWithHours.filter { (state.sl[it]?.h ?: 0.0) < 7.0 }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column {
            Text("Recovery", color = p.text, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(2.dp))
            Text(
                "Sleep and energy drive focus. Log both and check the pattern.",
                color = p.muted,
                fontSize = 14.sp
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            LifeOSCard(modifier = Modifier.weight(1f)) {
                Text("Today", color = p.muted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Text("Hours slept last night", color = p.muted, fontSize = 12.sp)
                Spacer(Modifier.height(6.dp))
                val shape = RoundedCornerShape(12.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(p.sidebar)
                        .border(1.dp, p.line, shape)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    if (hoursText.isEmpty()) {
                        Text("e.g. 7.5", color = p.muted, fontSize = 14.sp)
                    }
                    BasicTextField(
                        value = hoursText,
                        onValueChange = { hoursText = it },
                        singleLine = true,
                        textStyle = TextStyle(color = p.text, fontSize = 14.sp),
                        cursorBrush = SolidColor(p.primary),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(Modifier.height(14.dp))
                Text("Energy (1 low, 5 high)", color = p.muted, fontSize = 12.sp)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1..5).forEach { n ->
                        val on = energy == n
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (on) p.p2 else Color.Transparent)
                                .border(2.dp, if (on) p.primary else p.line, RoundedCornerShape(12.dp))
                                .clickable { energy = n }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text("$n", color = p.text, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                PrimaryButton("Save") {
                    val h = hoursText.toDoubleOrNull()
                    if (h != null && h in 0.0..14.0) {
                        onSaveRecovery(h, energy)
                    }
                }
            }

            LifeOSCard(modifier = Modifier.weight(1f)) {
                Text("Last 7 days", color = p.muted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                (6 downTo 0).forEach { offset ->
                    val ds = today.minusDays(offset.toLong()).toString()
                    val rec = state.sl[ds]
                    val h = rec?.h ?: 0.0
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(ds.takeLast(5), color = p.muted, fontSize = 12.sp, modifier = Modifier.width(48.dp))
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(10.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(p.p2)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth((h / 10.0).toFloat().coerceIn(0f, 1f))
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(p.primary)
                            )
                        }
                        val label = buildString {
                            append(if (rec?.h != null) "${rec.h}h" else "-")
                            if (rec?.e != null) append(" · E${rec.e}")
                        }
                        Text(label, color = p.muted, fontSize = 12.sp, modifier = Modifier.width(74.dp))
                    }
                }
            }
        }

        LifeOSCard(modifier = Modifier.fillMaxWidth()) {
            Text("Sleep vs focus", color = p.muted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            val insight = if (hi.size >= 3 && lo.size >= 3) {
                val avgHi = hi.map { state.focus[it] ?: 0 }.average().roundToInt()
                val avgLo = lo.map { state.focus[it] ?: 0 }.average().roundToInt()
                "On days with 7h+ sleep you averaged $avgHi min of deep work (${hi.size} days). Under 7h: $avgLo min (${lo.size} days)."
            } else {
                "Log at least 3 days with 7h+ and 3 days under 7h to see how sleep affects your focus."
            }
            Text(insight, color = p.text, fontSize = 14.sp)
        }
    }
}
