package com.nabiul.namaztime.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build

class AzanAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prayerName = intent.getStringExtra("PRAYER_NAME") ?: "Namaz"
        val isProhibited = intent.getBooleanExtra("IS_PROHIBITED", false)

        val serviceIntent = Intent(context, AzanNotificationService::class.java).apply {
            putExtra("PRAYER_NAME", prayerName)
            putExtra("IS_PROHIBITED", isProhibited)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(serviceIntent)
        } else {
            context.startService(serviceIntent)
        }
    }
}
