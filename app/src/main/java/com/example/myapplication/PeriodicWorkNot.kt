package com.example.myapplication

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.icu.util.Calendar
import androidx.core.app.NotificationCompat
import androidx.core.content.getSystemService
import androidx.work.Worker
import androidx.work.WorkerParameters
import java.text.SimpleDateFormat
import java.util.Locale

class PeriodicWorkNot(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        return try {
            showNot()
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    private fun showNot(){
        val context = applicationContext
        val notManager = context.getSystemService<NotificationManager>()

        val channelId = "periodic_work"
        val channel = NotificationChannel(channelId, "Periodic Notifications",
            NotificationManager.IMPORTANCE_DEFAULT)

        notManager?.createNotificationChannel(channel)

        val nextTime = getNextScheduleTime()
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Periodic mark")
            .setContentText("Next running: $nextTime")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        notManager?.notify(1, notification)

    }

    private fun getNextScheduleTime(): String {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.MINUTE, 15)
        val dateFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        return dateFormat.format(calendar.time)
    }

}