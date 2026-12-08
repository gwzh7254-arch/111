package com.daily.planner.model

import androidx.compose.ui.graphics.Color
import java.util.UUID

enum class TaskCategory(val label: String, val colorHex: Long) {
    STUDY("文化课", 0xFF6366F1),
    CODING("专业课", 0xFF0EA5E9),
    ENGLISH("英语", 0xFF10B981),
    EXAM("高考真题", 0xFFF97316),
    LIFE("日常", 0xFFEC4899);

    val color: Color get() = Color(colorHex)

    companion object {
        fun fromName(name: String): TaskCategory =
            entries.firstOrNull { it.name == name } ?: STUDY
    }
}

enum class TaskQuadrant(val title: String, val shortTitle: String, val subtitle: String, val colorHex: Long) {
    URGENT_IMPORTANT("重要且紧急", "I · 紧急重要", "立即执行 · 优先攻克", 0xFFFF5C4D),
    NOT_URGENT_IMPORTANT("重要不紧急", "II · 重要不急", "长期规划 · 稳步推进", 0xFF3B82F6),
    URGENT_NOT_IMPORTANT("紧急不重要", "III · 紧急不重", "快速处理 · 减少消耗", 0xFFF59E0B),
    NOT_URGENT_NOT_IMPORTANT("不重要不紧急", "IV · 暂缓琐事", "闲暇整理 · 适度放松", 0xFF64748B);
    val color: Color get() = Color(colorHex)
    companion object {
        fun fromName(name: String): TaskQuadrant = entries.firstOrNull { it.name == name } ?: URGENT_IMPORTANT
    }
}

enum class RepeatMode(val label: String) {
    NONE("不重复"),
    DAILY("每天"),
    WEEKDAYS("工作日"),
    WEEKLY("每周")
}

data class SubTask(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val isCompleted: Boolean = false
)

data class TodoItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val note: String = "",
    val category: TaskCategory = TaskCategory.STUDY,
    val quadrant: TaskQuadrant = TaskQuadrant.URGENT_IMPORTANT,
    val estimatedPomodoros: Int = 2,
    val completedPomodoros: Int = 0,
    val durationMinutes: Int = 25,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val repeatMode: RepeatMode = RepeatMode.NONE,
    val subTasks: List<SubTask> = emptyList()
)

data class FocusRecord(
    val id: String = UUID.randomUUID().toString(),
    val taskId: String? = null,
    val taskTitle: String,
    val category: TaskCategory = TaskCategory.STUDY,
    val durationMinutes: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val dateKey: String
)

enum class FocusMode(val label: String, val defaultMinutes: Int) {
    POMODORO("番茄倒计时", 25),
    COUNT_UP("正向计时", 0),
    SHORT_BREAK("短时休息", 5),
    LONG_BREAK("长时休息", 15)
}

enum class WhiteNoiseType(val label: String) {
    NONE("静音专注"), RAIN("夜雨滴答"), COTTAGE_FIRE("木屋炉火"), COSMOS("深空星际"), LIBRARY("自习室翻书")
}
