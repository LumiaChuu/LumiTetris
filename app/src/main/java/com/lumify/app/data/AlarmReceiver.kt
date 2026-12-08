package com.lumify.app.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val alarmId = intent.getLongExtra("alarm_id", -1L)
        // TODO: tampilkan notifikasi / aksi saat alarm aktif (Milestone 2)
    }
}
