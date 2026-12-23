package com.yasirango.lifeos.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yasirango.lifeos.data.LifeOSState
import com.yasirango.lifeos.data.StudyNote
import com.yasirango.lifeos.ui.LifeOSCard
import com.yasirango.lifeos.ui.LocalPalette
import com.yasirango.lifeos.ui.MiniButton
import com.yasirango.lifeos.ui.PrimaryButton

@Composable
fun StudyScreen(
    state: LifeOSState,
    onAddCourse: (String) -> Unit,
    onSaveNote: (noteId: Int?, course: String, title: String, body: String) -> Int,
    onDeleteNote: (StudyNote) -> Unit
) {
    val p = LocalPalette.current
    var selectedCourseIdx by remember { mutableStateOf(0) }
    var activeNoteId by remember { mutableStateOf<Int?>(null) }
    var courseInput by remember { mutableStateOf("") }

    val safeCourseIdx = selectedCourseIdx.coerceIn(0, (state.courses.size - 1).coerceAtLeast(0))
    val currentCourse = state.courses.getOrElse(safeCourseIdx) { "General" }
    val courseNotes = state.notes.filter { it.course == currentCourse }
    val activeNote = courseNotes.find { it.id == activeNoteId }

    var titleText by remember(activeNoteId, currentCourse) { mutableStateOf(activeNote?.title ?: "") }
    var bodyText by remember(activeNoteId, currentCourse) { mutableStateOf(activeNote?.body ?: "") }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column {
            Text("Study center", color = p.text, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(2.dp))
            Text(
                "One place for every course. Notes of 80+ characters earn 10 XP.",
                color = p.muted,
                fontSize = 14.sp
            )
        }

        // Course chips + add course
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            state.courses.forEachIndexed { i, c ->
                val on = i == safeCourseIdx
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(if (on) p.accent else Color.Transparent)
                        .border(1.dp, if (on) p.accent else p.line, RoundedCornerShape(99.dp))
                        .clickable {
                            selectedCourseIdx = i
                            activeNoteId = null
                        }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = c,
                        color = if (on) Color(0xFF07102A) else p.muted,
                        fontSize = 13.sp,
                        fontWeight = if (on) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
            val shape = RoundedCornerShape(99.dp)
            Box(
                modifier = Modifier
                    .width(140.dp)
                    .clip(shape)
                    .background(p.sidebar)
                    .border(1.dp, p.line, shape)
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                if (courseInput.isEmpty()) {
                    Text("+ Course", color = p.muted, fontSize = 13.sp)
                }
                BasicTextField(
                    value = courseInput,
                    onValueChange = { courseInput = it },
                    singleLine = true,
                    textStyle = TextStyle(color = p.text, fontSize = 13.sp),
                    cursorBrush = SolidColor(p.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onPreviewKeyEvent {
                            if (it.key == Key.Enter && it.type == KeyEventType.KeyDown && courseInput.isNotBlank()) {
                                onAddCourse(courseInput.trim())
                                selectedCourseIdx = state.courses.size
                                activeNoteId = null
                                courseInput = ""
                                true
                            } else false
                        }
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Notes list
            LifeOSCard(modifier = Modifier.weight(1f)) {
                Text("$currentCourse notes", color = p.muted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                if (courseNotes.isEmpty()) {
                    Text("No notes yet. Write your first one.", color = p.muted, fontSize = 13.sp)
                } else {
                    courseNotes.forEach { n ->
                        val on = n.id == activeNoteId
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(if (on) p.accent else Color.Transparent)
                                    .border(1.dp, if (on) p.accent else p.line, RoundedCornerShape(99.dp))
                                    .clickable { activeNoteId = n.id }
                                    .padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = n.title.ifBlank { "Untitled" },
                                    color = if (on) Color(0xFF07102A) else p.text,
                                    fontSize = 12.sp,
                                    fontWeight = if (on) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                            Text(n.date, color = p.muted, fontSize = 11.sp, modifier = Modifier.weight(1f))
                            Text(
                                "×",
                                color = p.muted,
                                fontSize = 16.sp,
                                modifier = Modifier.clickable {
                                    onDeleteNote(n)
                                    if (activeNoteId == n.id) activeNoteId = null
                                }.padding(horizontal = 4.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                MiniButton("New note") {
                    activeNoteId = null
                    titleText = ""
                    bodyText = ""
                }
            }

            // Editor
            LifeOSCard(modifier = Modifier.weight(2f)) {
                Text(
                    if (activeNote != null) "Edit note" else "New note",
                    color = p.muted,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))
                val shape = RoundedCornerShape(12.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(p.sidebar)
                        .border(1.dp, p.line, shape)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    if (titleText.isEmpty()) {
                        Text("Topic or title", color = p.muted, fontSize = 14.sp)
                    }
                    BasicTextField(
                        value = titleText,
                        onValueChange = { titleText = it },
                        singleLine = true,
                        textStyle = TextStyle(color = p.text, fontSize = 14.sp),
                        cursorBrush = SolidColor(p.primary),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .clip(shape)
                        .background(p.sidebar)
                        .border(1.dp, p.line, shape)
                        .padding(12.dp)
                ) {
                    if (bodyText.isEmpty()) {
                        Text("Key ideas, definitions, formulas, questions to revise...", color = p.muted, fontSize = 14.sp)
                    }
                    BasicTextField(
                        value = bodyText,
                        onValueChange = { bodyText = it },
                        textStyle = TextStyle(color = p.text, fontSize = 14.sp, lineHeight = 21.sp),
                        cursorBrush = SolidColor(p.primary),
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(Modifier.height(12.dp))
                PrimaryButton(
                    text = "Save note",
                    enabled = titleText.isNotBlank() || bodyText.isNotBlank(),
                    onClick = {
                        val savedId = onSaveNote(activeNoteId, currentCourse, titleText.trim(), bodyText)
                        activeNoteId = savedId
                    }
                )
            }
        }
    }
}
