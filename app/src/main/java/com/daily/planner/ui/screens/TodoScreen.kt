package com.daily.planner.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daily.planner.model.TaskCategory
import com.daily.planner.model.TodoItem
import com.daily.planner.model.RepeatMode
import com.daily.planner.ui.components.TaskEditorSheet
import com.daily.planner.ui.theme.DesignTokens
import com.daily.planner.viewmodel.PlannerViewModel

@Composable
fun TodoScreen(viewModel: PlannerViewModel, bottomPadding: PaddingValues) {
    var showCreateSheet by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TodoItem?>(null) }
    val allTodos = viewModel.todos

    Scaffold(
        containerColor = DesignTokens.ColorBackground,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateSheet = true },
                containerColor = DesignTokens.ColorPrimary,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.padding(bottom = 84.dp)
            ) {
                Icon(Icons.Rounded.Add, "新建规划")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 40.dp, bottom = bottomPadding.calculateBottomPadding() + 80.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Text("今日任务流", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = DesignTokens.ColorTextPrimary) }
            item { Spacer(modifier = Modifier.height(10.dp)) }
            
            items(allTodos, key = { it.id }) { task ->
                TodoTaskCard(
                    task = task,
                    onToggleComplete = { viewModel.toggleTodoCompleted(task.id) },
                    onSubTaskToggle = { subId -> viewModel.toggleSubTask(task.id, subId) },
                    onStartFocus = { viewModel.startFocusForTask(task) },
                    onEdit = { editingTask = task },
                    onDelete = { viewModel.deleteTodo(task.id) }
                )
            }
        }
    }

    if (showCreateSheet) { TaskEditorSheet(onDismiss = { showCreateSheet = false }, onSave = { viewModel.saveTodo(it) }) }
    editingTask?.let { t -> TaskEditorSheet(initialTask = t, onDismiss = { editingTask = null }, onSave = { viewModel.saveTodo(it) }) }
}

@Composable
private fun TodoTaskCard(task: TodoItem, onToggleComplete: () -> Unit, onSubTaskToggle: (String) -> Unit, onStartFocus: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(DesignTokens.RadiusCard)).background(DesignTokens.ColorSurface).border(1.dp, if (task.isCompleted) DesignTokens.ColorBorder else task.category.color.copy(alpha = 0.25f), RoundedCornerShape(DesignTokens.RadiusCard)).padding(16.dp)) {
        Row(verticalAlignment = Alignment.Top) {
            IconButton(onClick = onToggleComplete, modifier = Modifier.size(32.dp)) {
                Icon(if (task.isCompleted) Icons.Rounded.CheckCircle else Icons.Outlined.CheckCircle, null, tint = if (task.isCompleted) DesignTokens.ColorSuccess else DesignTokens.ColorTextMuted, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(task.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = if (task.isCompleted) DesignTokens.ColorTextMuted else DesignTokens.ColorTextPrimary, textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None)
                if (task.note.isNotBlank()) Text(task.note, fontSize = 13.sp, color = DesignTokens.ColorTextSecondary)
                
                // Repeat Badge
                if (task.repeatMode != RepeatMode.NONE) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Repeat, null, modifier = Modifier.size(14.dp), tint = DesignTokens.ColorSecondary)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(task.repeatMode.label, fontSize = 11.sp, color = DesignTokens.ColorSecondary, fontWeight = FontWeight.Bold)
                    }
                }

                // SubTasks
                if (task.subTasks.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    task.subTasks.forEach { sub ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { onSubTaskToggle(sub.id) }.padding(vertical = 4.dp)) {
                            Icon(if(sub.isCompleted) Icons.Rounded.CheckCircle else Icons.Outlined.CheckCircle, null, modifier = Modifier.size(16.dp), tint = if(sub.isCompleted) DesignTokens.ColorSuccess else DesignTokens.ColorTextMuted)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(sub.title, fontSize = 13.sp, color = if(sub.isCompleted) DesignTokens.ColorTextMuted else DesignTokens.ColorTextPrimary, textDecoration = if (sub.isCompleted) TextDecoration.LineThrough else TextDecoration.None)
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row {
                IconButton(onClick = onEdit, modifier = Modifier.size(34.dp)) { Icon(Icons.Outlined.Edit, "编辑", tint = DesignTokens.ColorTextSecondary, modifier = Modifier.size(18.dp)) }
                IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) { Icon(Icons.Outlined.DeleteOutline, "删除", tint = DesignTokens.ColorTextSecondary, modifier = Modifier.size(18.dp)) }
            }
            if (!task.isCompleted) {
                Box(modifier = Modifier.clip(CircleShape).background(DesignTokens.ColorPrimary).clickable(onClick = onStartFocus).padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.PlayArrow, null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("开始专注", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}
