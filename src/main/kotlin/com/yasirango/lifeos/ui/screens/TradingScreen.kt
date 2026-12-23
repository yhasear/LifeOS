package com.yasirango.lifeos.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yasirango.lifeos.data.LifeOSState
import com.yasirango.lifeos.ui.*
import java.time.LocalDate
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun TradingScreen(
    state: LifeOSState,
    onToggleRule: (Int) -> Unit,
    onAddTrade: (instrument: String, rResult: Double, note: String, followedRules: Boolean) -> Unit
) {
    val p = LocalPalette.current
    val todayStr = LocalDate.now().toString()
    val todayRules = state.rc[todayStr] ?: emptyList()

    val trades = state.trades
    val totalR = trades.sumOf { it.r }
    val winRate = if (trades.isNotEmpty()) (trades.count { it.r > 0 }.toFloat() / trades.size * 100f).roundToInt() else 0
    val adherence = if (trades.isNotEmpty()) (trades.count { it.f }.toFloat() / trades.size * 100f).roundToInt() else 0

    var inst by remember { mutableStateOf("") }
    var rStr by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var followed by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column {
            Text("Trading", color = p.text, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(2.dp))
            Text(
                "Process first. Logging a trade earns 5 XP, 10 if you followed your rules.",
                color = p.muted,
                fontSize = 14.sp
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            LifeOSCard(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${if (totalR > 0) "+" else ""}${"%.1f".format(totalR)}R",
                    color = if (totalR >= 0) p.green else p.red,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "${trades.size} trades · $winRate% win rate · $adherence% rule adherence",
                    color = p.muted,
                    fontSize = 13.sp
                )
                if (trades.size > 1) {
                    Spacer(Modifier.height(12.dp))
                    var cum = 0.0
                    val pts = trades.map { cum += it.r; cum }
                    val mx = max(1.0, pts.maxOfOrNull { abs(it) } ?: 1.0)
                    Canvas(modifier = Modifier.fillMaxWidth().height(80.dp)) {
                        val path = Path()
                        pts.forEachIndexed { i, v ->
                            val x = i * size.width / (pts.size - 1)
                            val y = size.height / 2f - (v / mx * (size.height * 0.42f)).toFloat()
                            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        }
                        drawPath(path, color = p.primary, style = Stroke(width = 2.5.dp.toPx()))
                    }
                }
            }

            LifeOSCard(modifier = Modifier.weight(1f)) {
                Text("Pre-session rules", color = p.muted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                state.rules.forEachIndexed { idx, rule ->
                    val checked = todayRules.getOrElse(idx) { false }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LifeOSCheck(checked = checked, onToggle = { onToggleRule(idx) })
                        Text(rule, color = p.text, fontSize = 14.sp, modifier = Modifier.weight(1f))
                    }
                    if (idx < state.rules.lastIndex) {
                        Box(Modifier.fillMaxWidth().height(1.dp).background(p.line))
                    }
                }
            }
        }

        LifeOSCard(modifier = Modifier.fillMaxWidth()) {
            Text("Log a trade", color = p.muted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            val shape = RoundedCornerShape(12.dp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier.weight(1f).clip(shape).background(p.sidebar)
                        .border(1.dp, p.line, shape).padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    if (inst.isEmpty()) Text("Instrument (e.g. XAUUSD)", color = p.muted, fontSize = 14.sp)
                    BasicTextField(
                        value = inst, onValueChange = { inst = it }, singleLine = true,
                        textStyle = TextStyle(color = p.text, fontSize = 14.sp),
                        cursorBrush = SolidColor(p.primary), modifier = Modifier.fillMaxWidth()
                    )
                }
                Box(
                    modifier = Modifier.width(180.dp).clip(shape).background(p.sidebar)
                        .border(1.dp, p.line, shape).padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    if (rStr.isEmpty()) Text("Result in R (2 or -1)", color = p.muted, fontSize = 14.sp)
                    BasicTextField(
                        value = rStr, onValueChange = { rStr = it }, singleLine = true,
                        textStyle = TextStyle(color = p.text, fontSize = 14.sp),
                        cursorBrush = SolidColor(p.primary), modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier.weight(1f).clip(shape).background(p.sidebar)
                        .border(1.dp, p.line, shape).padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    if (note.isEmpty()) Text("Lesson or note", color = p.muted, fontSize = 14.sp)
                    BasicTextField(
                        value = note, onValueChange = { note = it }, singleLine = true,
                        textStyle = TextStyle(color = p.text, fontSize = 14.sp),
                        cursorBrush = SolidColor(p.primary), modifier = Modifier.fillMaxWidth()
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.clickable { followed = !followed }
                ) {
                    LifeOSCheck(checked = followed, onToggle = { followed = !followed })
                    Text("followed rules", color = p.text, fontSize = 13.sp)
                }
                PrimaryButton("Save") {
                    val rVal = rStr.toDoubleOrNull()
                    if (rVal != null) {
                        onAddTrade(inst.trim().ifEmpty { "Trade" }, rVal, note.trim(), followed)
                        inst = ""; rStr = ""; note = ""; followed = false
                    }
                }
            }

            if (trades.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                trades.reversed().take(10).forEachIndexed { idx, x ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(x.date.takeLast(5), color = p.muted, fontSize = 12.sp)
                        Text(x.p, color = p.text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(x.n, color = p.muted, fontSize = 13.sp, modifier = Modifier.weight(1f))
                        Text(
                            "${if (x.r > 0) "+" else ""}${x.r}R",
                            color = if (x.r >= 0) p.green else p.red,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(if (x.f) "✓" else "✗", color = if (x.f) p.green else p.red, fontSize = 14.sp)
                    }
                    if (idx < trades.take(10).lastIndex) {
                        Box(Modifier.fillMaxWidth().height(1.dp).background(p.line))
                    }
                }
            }
        }
    }
}
