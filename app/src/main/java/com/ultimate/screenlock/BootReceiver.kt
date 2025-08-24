package com.ultimate.screenlock

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_PACKAGE_REPLACED -> {
                // Telefon yoqilganda yoki ilova yangilanganda avtomatik ishga tushirish
                startLockServices(context)
                openMainActivity(context)
            }
        }
    }

    private fun startLockServices(context: Context) {
        try {
            // Lock Service ni ishga tushirish
            val lockServiceIntent = Intent(context, LockService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(lockServiceIntent)
            } else {
                context.startService(lockServiceIntent)
            }

            // Overlay Service ni ishga tushirish
            val overlayServiceIntent = Intent(context, OverlayService::class.java)
            context.startService(overlayServiceIntent)

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun openMainActivity(context: Context) {
        try {
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
