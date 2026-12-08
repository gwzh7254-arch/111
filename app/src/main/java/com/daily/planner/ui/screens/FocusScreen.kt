package com.daily.planner.ui.screens

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.os.Process
import android.provider.Settings
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daily.planner.model.FocusMode
import com.daily.planner.model.WhiteNoiseType
import com.daily.planner.ui.theme.DesignTokens
import com.daily.planner.viewmodel.PlannerViewModel
import java.util.Locale

@Composable
fun FocusScreen(viewModel: PlannerViewModel, bottomPadding: PaddingValues) {
    val context = LocalContext.current
    var showPermissionDialog by remember { mutableStateOf(false) }

    fun checkUsageStatsPermission(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
        return mode == AppOpsManager.MODE_ALLOWED
    }

    val displaySeconds = if (viewModel.focusMode == FocusMode.COUNT_UP) viewModel.elapsedSeconds else viewModel.remainingSeconds
    val mins = String.format(Locale.US, "%02d", displaySeconds / 60)
    val secs = String.format(Locale.US, "%02d", displaySeconds % 60)

    Column(modifier = Modifier.fillMaxSize().background(DesignTokens.ColorBackground).statusBarsPadding().verticalScroll(rememberScrollState()).padding(20.dp, 12.dp, 20.dp, bottomPadding.calculateBottomPadding() + 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column { Text("沉浸式番茄钟", fontSize = 13.sp, color = DesignTokens.ColorTextSecondary); Text("深度专注", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold) }
            
            Box(modifier = Modifier.clip(CircleShape).background(if (viewModel.strictMode) DesignTokens.ColorPrimary else DesignTokens.ColorSurface).border(1.dp, if (viewModel.strictMode) DesignTokens.ColorPrimary else DesignTokens.ColorBorder, CircleShape)
                .clickable {
                    if (!viewModel.strictMode) {
                        if (checkUsageStatsPermission()) viewModel.strictMode = true else showPermissionDialog = true
                    } else { viewModel.strictMode = false }
                }.padding(12.dp, 7.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (viewModel.strictMode) Icons.Rounded.Lock else Icons.Rounded.LockOpen, null, tint = if (viewModel.strictMode) Color.White else DesignTokens.ColorTextSecondary, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(if (viewModel.strictMode) "学霸模式已开" else "学霸模式", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (viewModel.strictMode) Color.White else DesignTokens.ColorTextSecondary)
                }
            }
        }

        Spacer(Modifier.height(30.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.size(86.dp, 104.dp).shadow(10.dp, RoundedCornerShape(18.dp)).clip(RoundedCornerShape(18.dp)).background(DesignTokens.ColorClockCard), contentAlignment = Alignment.Center) {
                Text(mins, fontSize = 46.sp, fontWeight = FontWeight.ExtraBold, fontFamily = FontFamily.Monospace, color = DesignTokens.ColorClockDigit)
            }
            Text(":", fontSize = 34.sp, fontWeight = FontWeight.Black, color = DesignTokens.ColorClockCard)
            Box(Modifier.size(86.dp, 104.dp).shadow(10.dp, RoundedCornerShape(18.dp)).clip(RoundedCornerShape(18.dp)).background(DesignTokens.ColorClockCard), contentAlignment = Alignment.Center) {
                Text(secs, fontSize = 46.sp, fontWeight = FontWeight.ExtraBold, fontFamily = FontFamily.Monospace, color = DesignTokens.ColorClockDigit)
            }
        }
        
        Spacer(Modifier.height(40.dp))
        Button(
            onClick = { if (viewModel.isTimerRunning) viewModel.pauseTimer() else viewModel.startTimer() },
            modifier = Modifier.height(58.dp).width(156.dp), shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = DesignTokens.ColorPrimary)
        ) {
            Icon(if (viewModel.isTimerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(6.dp))
            Text(if (viewModel.isTimerRunning) "暂停专注" else "开始专注", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }

    if (showPermissionDialog) {
        AlertDialog(
            onDismissRequest = { showPermissionDialog = false },
            title = { Text("需要系统授权") },
            text = { Text("学霸模式需要获取「使用情况访问权限」，以在您打开娱乐软件时强制拦截返回。") },
            confirmButton = { TextButton(onClick = { showPermissionDialog = false; context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) }) { Text("去授权") } },
            dismissButton = { TextButton(onClick = { showPermissionDialog = false }) { Text("取消") } }
        )
    }
}
