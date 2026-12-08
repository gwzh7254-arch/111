package com.daily.planner.data

import android.content.Context
import com.daily.planner.model.*
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PlannerRepository(context: Context) {
    private val prefs = context.getSharedPreferences("daily_planner_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_INITIALIZED = "initialized_v3"
        private const val KEY_TODOS = "todos_json"
        private const val KEY_RECORDS = "records_json"
        fun todayDateKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    fun loadTodos(): List<TodoItem> {
        if (!prefs.getBoolean(KEY_INITIALIZED, false)) {
            val defaults = createPersonalizedTodos()
            saveTodos(defaults)
            val sampleRecords = createHeatmapMockRecords()
            saveRecords(sampleRecords)
            prefs.edit().putBoolean(KEY_INITIALIZED, true).apply()
            return defaults
        }
        val raw = prefs.getString(KEY_TODOS, "[]") ?: "[]"
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).map { idx ->
                val obj = array.getJSONObject(idx)
                val subsArray = obj.optJSONArray("subTasks")
                val subs = mutableListOf<SubTask>()
                if (subsArray != null) {
                    for (i in 0 until subsArray.length()) {
                        val sObj = subsArray.getJSONObject(i)
                        subs.add(SubTask(sObj.getString("id"), sObj.getString("title"), sObj.getBoolean("isCompleted")))
                    }
                }
                TodoItem(
                    id = obj.getString("id"),
                    title = obj.getString("title"),
                    note = obj.optString("note", ""),
                    category = TaskCategory.fromName(obj.optString("category", "STUDY")),
                    quadrant = TaskQuadrant.fromName(obj.optString("quadrant", "URGENT_IMPORTANT")),
                    estimatedPomodoros = obj.optInt("estimatedPomodoros", 2),
                    completedPomodoros = obj.optInt("completedPomodoros", 0),
                    durationMinutes = obj.optInt("durationMinutes", 25),
                    isCompleted = obj.optBoolean("isCompleted", false),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                    repeatMode = RepeatMode.entries.find { it.name == obj.optString("repeatMode") } ?: RepeatMode.NONE,
                    subTasks = subs
                )
            }
        } catch (e: Exception) { emptyList() }
    }

    fun saveTodos(todos: List<TodoItem>) {
        val array = JSONArray()
        todos.forEach { item ->
            val obj = JSONObject().apply {
                put("id", item.id)
                put("title", item.title)
                put("note", item.note)
                put("category", item.category.name)
                put("quadrant", item.quadrant.name)
                put("estimatedPomodoros", item.estimatedPomodoros)
                put("completedPomodoros", item.completedPomodoros)
                put("durationMinutes", item.durationMinutes)
                put("isCompleted", item.isCompleted)
                put("createdAt", item.createdAt)
                put("repeatMode", item.repeatMode.name)
                val subs = JSONArray()
                item.subTasks.forEach { s ->
                    subs.put(JSONObject().apply { put("id", s.id); put("title", s.title); put("isCompleted", s.isCompleted) })
                }
                put("subTasks", subs)
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_TODOS, array.toString()).apply()
    }

    fun loadRecords(): List<FocusRecord> {
        val raw = prefs.getString(KEY_RECORDS, "[]") ?: "[]"
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).map { idx ->
                val obj = array.getJSONObject(idx)
                FocusRecord(
                    id = obj.getString("id"),
                    taskId = if (obj.isNull("taskId")) null else obj.optString("taskId"),
                    taskTitle = obj.getString("taskTitle"),
                    category = TaskCategory.fromName(obj.optString("category", "STUDY")),
                    durationMinutes = obj.optInt("durationMinutes", 25),
                    timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                    dateKey = obj.optString("dateKey", todayDateKey())
                )
            }
        } catch (e: Exception) { emptyList() }
    }

    fun saveRecords(records: List<FocusRecord>) {
        val array = JSONArray()
        records.forEach { rec ->
            val obj = JSONObject().apply {
                put("id", rec.id)
                put("taskId", rec.taskId ?: JSONObject.NULL)
                put("taskTitle", rec.taskTitle)
                put("category", rec.category.name)
                put("durationMinutes", rec.durationMinutes)
                put("timestamp", rec.timestamp)
                put("dateKey", rec.dateKey)
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_RECORDS, array.toString()).apply()
    }

    private fun createPersonalizedTodos(): List<TodoItem> = listOf(
        TodoItem(
            title = "英语核心词汇打卡",
            note = "目标突破 2260 词汇量，每天坚持，保持语感",
            category = TaskCategory.ENGLISH,
            quadrant = TaskQuadrant.URGENT_IMPORTANT,
            estimatedPomodoros = 2,
            durationMinutes = 25,
            repeatMode = RepeatMode.DAILY,
            subTasks = listOf(SubTask(title = "复习昨日错词"), SubTask(title = "新背 50 个大纲词汇"))
        ),
        TodoItem(
            title = "对口升学：MySQL 数据更新与联查专项",
            note = "28年3月考试重点考点！严格按照考纲过滤条件进行实操",
            category = TaskCategory.CODING,
            quadrant = TaskQuadrant.URGENT_IMPORTANT,
            estimatedPomodoros = 3,
            durationMinutes = 35,
            subTasks = listOf(
                SubTask(title = "UPDATE 语句与 WHERE 条件结合"), 
                SubTask(title = "多表联查 (INNER/LEFT JOIN) 错题复盘")
            )
        ),
        TodoItem(
            title = "高二数学综合模拟卷 (目标90+)",
            note = "文化课总分 360，数学必须保 90 争 100！",
            category = TaskCategory.STUDY,
            quadrant = TaskQuadrant.NOT_URGENT_IMPORTANT,
            estimatedPomodoros = 4,
            durationMinutes = 45,
            subTasks = listOf(SubTask(title = "选择填空限时 40 分钟"), SubTask(title = "大题压轴题订正"))
        ),
        TodoItem(
            title = "语文阅读与作文素材积累 (目标80+)",
            note = "总分 650+ 的基石",
            category = TaskCategory.STUDY,
            quadrant = TaskQuadrant.URGENT_NOT_IMPORTANT,
            estimatedPomodoros = 1,
            durationMinutes = 25
        )
    )

    private fun createHeatmapMockRecords(): List<FocusRecord> {
        val records = mutableListOf<FocusRecord>()
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val now = System.currentTimeMillis()
        val dayMs = 86400000L
        // Generate random heatmap data for the past 60 days to make the charts look great
        for (i in 0..60) {
            val ts = now - (i * dayMs)
            val dateStr = format.format(Date(ts))
            val sessions = (0..3).random()
            for (j in 0 until sessions) {
                records.add(FocusRecord(
                    taskTitle = "模拟学习数据",
                    category = TaskCategory.entries.random(),
                    durationMinutes = listOf(25, 35, 45, 60).random(),
                    timestamp = ts - (j * 3600000L),
                    dateKey = dateStr
                ))
            }
        }
        return records
    }
}
