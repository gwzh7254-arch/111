package com.daily.planner.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.daily.planner.BlockActivity
import kotlinx.coroutines.*

class StrictFocusService : Service() {
    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(Dispatchers.IO + serviceJob)
    private var isRunning = false

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        val notification = NotificationCompat.Builder(this, "STRICT_FOCUS")
            .setContentTitle("学霸模式运行中")
            .setContentText("正在严格监控应用使用，请保持专注！")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setOngoing(true)
            .build()
        startForeground(1, notification)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        if (action == "STOP") {
            stopSelf()
            return START_NOT_STICKY
        }
        if (!isRunning) {
            isRunning = true
            startMonitoring()
        }
        return START_STICKY
    }

    private fun startMonitoring() {
        val usageStatsManager = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        serviceScope.launch {
            while (isRunning) {
                delay(1500) // Poll every 1.5s
                val endTime = System.currentTimeMillis()
                val startTime = endTime - 3000
                val stats = usageStatsManager.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, startTime, endTime)
                
                var topPackage = ""
                var lastTimeUsed = 0L
                for (usageStats in stats) {
                    if (usageStats.lastTimeUsed > lastTimeUsed) {
                        lastTimeUsed = usageStats.lastTimeUsed
                        topPackage = usageStats.packageName
                    }
                }
                
                // Allow our app, launcher, and system UI
                val allowedPackages = listOf("com.daily.planner", "com.android.launcher", "com.miui.home", "com.huawei.android.launcher", "com.sec.android.app.launcher")
                if (topPackage.isNotEmpty() && !allowedPackages.any { topPackage.contains(it) }) {
                    // Trigger Block Activity
                    val blockIntent = Intent(this@StrictFocusService, BlockActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    }
                    startActivity(blockIntent)
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        serviceJob.cancel()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel("STRICT_FOCUS", "学霸防分心模式", NotificationManager.IMPORTANCE_LOW)
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }
}
