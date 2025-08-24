package com.ultimate.screenlock

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.view.View
import android.view.WindowManager
import androidx.core.app.NotificationCompat

class LockService : Service() {

    private lateinit var windowManager: WindowManager
    private var isServiceRunning = false

    companion object {
        private const val NOTIFICATION_ID = 1001
        private const val CHANNEL_ID = "LOCK_SERVICE_CHANNEL"
        private const val CHANNEL_NAME = "Screen Lock Service"
    }

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!isServiceRunning) {
            startForegroundService()
            startLockMonitoring()
            isServiceRunning = true
        }
        
        // Service ni qayta ishga tushirish
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Screen Lock xizmati ishlayapti"
                setShowBadge(false)
            }

            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun startForegroundService() {
        val notificationIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, notificationIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("🔒 Screen Lock Faol")
            .setContentText("Telefon himoyalangan. Parol: 0000")
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()

        startForeground(NOTIFICATION_ID, notification)
    }

    private fun startLockMonitoring() {
        // Background thread da monitoring
        Thread {
            while (isServiceRunning) {
                try {
                    // System UI ni doimiy yashirish
                    hideSystemUIConstantly()
                    
                    // Lock screen ni tekshirish
                    checkLockScreen()
                    
                    // 1 soniya kutish
                    Thread.sleep(1000)
                    
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }.start()
    }

    private fun hideSystemUIConstantly() {
        try {
            // MainActivity ni topish va system UI ni yashirish
            val activityManager = getSystemService(Context.ACTIVITY_SERVICE) as android.app.ActivityManager
            val runningTasks = activityManager.getRunningTasks(1)
            
            if (runningTasks.isNotEmpty()) {
                val topActivity = runningTasks[0].topActivity
                if (topActivity?.packageName != packageName) {
                    // Agar boshqa ilova ochiq bo'lsa, MainActivity ni qayta ochish
                    reopenMainActivity()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun checkLockScreen() {
        try {
            // Lock screen holatini tekshirish
            val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as android.app.KeyguardManager
            
            if (keyguardManager.isKeyguardLocked) {
                // Agar telefon qulflangan bo'lsa, MainActivity ni ochish
                reopenMainActivity()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun reopenMainActivity() {
        try {
            val intent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or 
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP or
                        Intent.FLAG_ACTIVITY_BROUGHT_TO_FRONT
            }
            startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        isServiceRunning = false
        
        // Service o'chirilganda qayta ishga tushirish
        val restartIntent = Intent(this, LockService::class.java)
        startForegroundService(restartIntent)
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        
        // Task o'chirilganda qayta ishga tushirish
        val restartIntent = Intent(this, LockService::class.java)
        startForegroundService(restartIntent)
        
        // MainActivity ni qayta ochish
        reopenMainActivity()
    }
}
