package com.daily.planner.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daily.planner.ui.theme.DesignTokens
import com.daily.planner.viewmodel.PlannerViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class TimeTab(val label: String) { DAY("日"), WEEK("周"), MONTH("月"), YEAR("年") }

@Composable
fun StatsScreen(viewModel: PlannerViewModel, bottomPadding: PaddingValues) {
    var selectedTab by remember { mutableStateOf(TimeTab.WEEK) }
    val records = viewModel.focusRecords

    // Filter logic
    val nowMs = System.currentTimeMillis()
    val cal = Calendar.getInstance()
    val filteredRecords = remember(selectedTab, records.size) {
        records.filter { rec ->
            val diffDays = (nowMs - rec.timestamp) / 86400000L
            when (selectedTab) {
                TimeTab.DAY -> diffDays == 0L
                TimeTab.WEEK -> diffDays < 7L
                TimeTab.MONTH -> diffDays < 30L
                TimeTab.YEAR -> diffDays < 365L
            }
        }
    }
    
    val totalMins = filteredRecords.sumOf { it.durationMinutes }
    val totalSessions = filteredRecords.size

    // Chart Data Generation
    val chartData = remember(selectedTab, records.size) {
        val data = mutableListOf<Pair<String, Int>>()
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val displayFormat = SimpleDateFormat("M/d", Locale.getDefault())
        
        val daysCount = when(selectedTab) { TimeTab.DAY -> 1; TimeTab.WEEK -> 7; TimeTab.MONTH -> 30; TimeTab.YEAR -> 12 }
        
        if (selectedTab == TimeTab.YEAR) {
            // Group by month
            for (i in 11 downTo 0) {
                cal.timeInMillis = nowMs
                cal.add(Calendar.MONTH, -i)
                val mFormat = SimpleDateFormat("yyyy-MM", Locale.getDefault())
                val mStr = mFormat.format(cal.time)
                val mStrDisp = SimpleDateFormat("M月", Locale.getDefault()).format(cal.time)
                val mins = records.filter { format.format(Date(it.timestamp)).startsWith(mStr) }.sumOf { it.durationMinutes }
                data.add(mStrDisp to mins)
            }
        } else {
            // Group by days
            val step = if(selectedTab == TimeTab.MONTH) 3 else 1
            for (i in (daysCount-1) downTo 0 step step) {
                cal.timeInMillis = nowMs
                cal.add(Calendar.DAY_OF_YEAR, -i)
                val key = format.format(cal.time)
                val label = displayFormat.format(cal.time)
                val mins = records.filter { it.dateKey == key }.sumOf { it.durationMinutes }
                data.add(label to mins)
            }
        }
        data
    }

    Column(
        modifier = Modifier.fillMaxSize().background(DesignTokens.ColorBackground)
            .statusBarsPadding().verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = bottomPadding.calculateBottomPadding() + 24.dp)
    ) {
        Text("全维度数据统计", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = DesignTokens.ColorTextPrimary)
        Spacer(modifier = Modifier.height(16.dp))

        // Time Tabs Selector
        Row(
            modifier = Modifier.fillMaxWidth().clip(CircleShape).background(DesignTokens.ColorSurface).border(1.dp, DesignTokens.ColorBorder, CircleShape).padding(4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TimeTab.entries.forEach { tab ->
                val isSelected = selectedTab == tab
                Box(
                    modifier = Modifier.weight(1f).clip(CircleShape).background(if (isSelected) DesignTokens.ColorPrimary else Color.Transparent)
                        .clickable { selectedTab = tab }.padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(tab.label, fontSize = 13.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium, color = if (isSelected) Color.White else DesignTokens.ColorTextSecondary)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Total Overview Card
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("累计专注时长", String.format(Locale.US, "%.1fh", totalMins / 60f), DesignTokens.ColorPrimary, Modifier.weight(1f))
            StatCard("专注次数", "$totalSessions 次", DesignTokens.ColorSecondary, Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Line Chart (Trends)
        Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(DesignTokens.RadiusCard)).background(DesignTokens.ColorSurface).border(1.dp, DesignTokens.ColorBorder, RoundedCornerShape(DesignTokens.RadiusCard)).padding(16.dp)) {
            Text("专注趋势", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = DesignTokens.ColorTextPrimary)
            Spacer(modifier = Modifier.height(16.dp))
            Canvas(modifier = Modifier.fillMaxWidth().height(150.dp)) {
                val maxMins = (chartData.maxOfOrNull { it.second } ?: 60).coerceAtLeast(10)
                val stepX = size.width / (chartData.size.coerceAtLeast(2) - 1)
                
                val path = Path()
                chartData.forEachIndexed { i, data ->
                    val x = i * stepX
                    val y = size.height - (data.second.toFloat() / maxMins * size.height)
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                
                // Draw Line
                drawPath(path, color = DesignTokens.ColorPrimary, style = Stroke(width = 3.dp.toPx()))
                
                // Draw Points
                chartData.forEachIndexed { i, data ->
                    val x = i * stepX
                    val y = size.height - (data.second.toFloat() / maxMins * size.height)
                    drawCircle(color = DesignTokens.ColorSurface, radius = 6.dp.toPx(), center = Offset(x, y))
                    drawCircle(color = DesignTokens.ColorPrimary, radius = 4.dp.toPx(), center = Offset(x, y))
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                chartData.take(5).forEach { Text(it.first, fontSize = 10.sp, color = DesignTokens.ColorTextMuted) }
                if(chartData.size > 5) Text(chartData.last().first, fontSize = 10.sp, color = DesignTokens.ColorTextMuted)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // GitHub Style Heatmap (365 days / Year view)
        Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(DesignTokens.RadiusCard)).background(DesignTokens.ColorSurface).border(1.dp, DesignTokens.ColorBorder, RoundedCornerShape(DesignTokens.RadiusCard)).padding(16.dp)) {
            Text("学习热力图 (近 60 天)", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = DesignTokens.ColorTextPrimary)
            Spacer(modifier = Modifier.height(12.dp))
            
            val heatmapData = remember(records.size) {
                val map = mutableMapOf<String, Int>()
                val f = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                for (i in 0..60) {
                    cal.timeInMillis = nowMs
                    cal.add(Calendar.DAY_OF_YEAR, -i)
                    val k = f.format(cal.time)
                    map[k] = records.filter { it.dateKey == k }.sumOf { it.durationMinutes }
                }
                map
            }

            Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
                val columns = 12
                val rows = 5
                val cellSize = size.height / rows
                val padding = 3.dp.toPx()

                for (c in 0 until columns) {
                    for (r in 0 until rows) {
                        val dayOffset = (columns - 1 - c) * rows + (rows - 1 - r)
                        if (dayOffset > 60) continue
                        cal.timeInMillis = nowMs
                        cal.add(Calendar.DAY_OF_YEAR, -dayOffset)
                        val k = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.time)
                        val mins = heatmapData[k] ?: 0
                        
                        val color = when {
                            mins >= 120 -> DesignTokens.ColorPrimary
                            mins >= 60 -> DesignTokens.ColorPrimary.copy(alpha = 0.6f)
                            mins > 0 -> DesignTokens.ColorPrimary.copy(alpha = 0.3f)
                            else -> DesignTokens.ColorSurfaceSubtle
                        }
                        
                        drawRoundRect(
                            color = color,
                            topLeft = Offset(c * cellSize + padding, r * cellSize + padding),
                            size = Size(cellSize - padding*2, cellSize - padding*2),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(title: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier.clip(RoundedCornerShape(DesignTokens.RadiusCard)).background(DesignTokens.ColorSurface).border(1.dp, DesignTokens.ColorBorder, RoundedCornerShape(DesignTokens.RadiusCard)).padding(16.dp)) {
        Text(title, fontSize = 12.sp, color = DesignTokens.ColorTextSecondary)
        Spacer(modifier = Modifier.height(6.dp))
        Text(value, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = accent)
    }
}
