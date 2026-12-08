package com.daily.planner.ui.components

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daily.planner.model.*
import com.daily.planner.ui.theme.DesignTokens

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TaskEditorSheet(
    initialTask: TodoItem? = null,
    defaultQuadrant: TaskQuadrant = TaskQuadrant.URGENT_IMPORTANT,
    onDismiss: () -> Unit,
    onSave: (TodoItem) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by remember { mutableStateOf(initialTask?.title ?: "") }
    var note by remember { mutableStateOf(initialTask?.note ?: "") }
    var category by remember { mutableStateOf(initialTask?.category ?: TaskCategory.STUDY) }
    var quadrant by remember { mutableStateOf(initialTask?.quadrant ?: defaultQuadrant) }
    var estimatedPomodoros by remember { mutableIntStateOf(initialTask?.estimatedPomodoros ?: 2) }
    var durationMinutes by remember { mutableIntStateOf(initialTask?.durationMinutes ?: 25) }
    var repeatMode by remember { mutableStateOf(initialTask?.repeatMode ?: RepeatMode.NONE) }
    
    val subTasks = remember { mutableStateListOf<SubTask>().apply { initialTask?.subTasks?.let { addAll(it) } } }
    var newSubTaskTitle by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = DesignTokens.ColorSurface) {
        Column(modifier = Modifier.fillMaxWidth().imePadding().verticalScroll(rememberScrollState()).padding(20.dp)) {
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("任务名称") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("备注细节") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            
            // Repeat Logic
            Text("习惯养成 (重复模式)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RepeatMode.entries.forEach { mode ->
                    val isSel = mode == repeatMode
                    Box(modifier = Modifier.clip(CircleShape).background(if (isSel) DesignTokens.ColorSecondary else DesignTokens.ColorSurfaceSubtle).clickable { repeatMode = mode }.padding(horizontal = 12.dp, vertical = 6.dp)) {
                        Text(mode.label, color = if(isSel) Color.White else DesignTokens.ColorTextSecondary, fontSize = 12.sp)
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            // SubTasks Editor
            Text("子任务拆解 ( Checklist )", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            subTasks.forEachIndexed { i, sub ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                    Icon(Icons.Rounded.Remove, null, modifier = Modifier.clickable { subTasks.removeAt(i) }.padding(4.dp), tint = DesignTokens.ColorWarning)
                    Text(sub.title, fontSize = 14.sp, modifier = Modifier.padding(start = 8.dp))
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = newSubTaskTitle, onValueChange = { newSubTaskTitle = it }, placeholder = { Text("添加子步骤...") }, modifier = Modifier.weight(1f).height(50.dp))
                IconButton(onClick = { if (newSubTaskTitle.isNotBlank()) { subTasks.add(SubTask(title = newSubTaskTitle)); newSubTaskTitle = "" } }) {
                    Icon(Icons.Rounded.Add, "添加", tint = DesignTokens.ColorPrimary)
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val t = initialTask?.copy(title=title, note=note, category=category, quadrant=quadrant, estimatedPomodoros=estimatedPomodoros, durationMinutes=durationMinutes, repeatMode=repeatMode, subTasks=subTasks.toList())
                            ?: TodoItem(title=title, note=note, category=category, quadrant=quadrant, estimatedPomodoros=estimatedPomodoros, durationMinutes=durationMinutes, repeatMode=repeatMode, subTasks=subTasks.toList())
                        onSave(t)
                        onDismiss()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DesignTokens.ColorPrimary)
            ) { Text("保存任务", fontSize = 16.sp, fontWeight = FontWeight.Bold) }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
