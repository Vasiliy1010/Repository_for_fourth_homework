package com.example.myapplication

import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.TextView
import androidx.work.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit
import android.Manifest

class MainActivity : AppCompatActivity() {
    companion object{
        const val WORK_TAG = "periodic"
        const val NOTIFICATION_PERMISSION_CODE = 1
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), NOTIFICATION_PERMISSION_CODE)
            }
        }

        val checkBoxCharger = findViewById<CheckBox>(R.id.checkBoxCharger)
        val checkBoxFullBattery = findViewById<CheckBox>(R.id.checkBoxFullBattery)
        val buttonStart = findViewById<Button>(R.id.buttonStart)
        val buttonStop = findViewById<Button>(R.id.buttonStop)
        val textViewStatus = findViewById<TextView>(R.id.textViewStatus)

        buttonStart.setOnClickListener {
            startPeriodicWork(checkBoxCharger.isChecked,
                checkBoxFullBattery.isChecked)
            textViewStatus.text = "Status running"
            updateStatus()
        }

        buttonStop.setOnClickListener {
            WorkManager.getInstance(this).cancelAllWorkByTag(WORK_TAG)
            textViewStatus.text = "Status cancel"
        }
    }

    private fun startPeriodicWork(requiresCharging: Boolean, requiresBatteryNotLow: Boolean) {
        val constraints = Constraints.Builder()
            .setRequiresDeviceIdle(false)
            .setRequiresCharging(requiresCharging)
            .setRequiresBatteryNotLow(requiresBatteryNotLow)
            .build()

        val periodicWork = PeriodicWorkRequestBuilder<PeriodicWorkNot>(15,
            TimeUnit.MINUTES).setConstraints(constraints).addTag(WORK_TAG).build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(WORK_TAG,
            ExistingPeriodicWorkPolicy.REPLACE, periodicWork)
    }

    private fun updateStatus(){
        WorkManager.getInstance(this).getWorkInfosByTagLiveData(WORK_TAG).observe(this)
        { workInfos ->
            val textViewStatus = findViewById<TextView>(R.id.textViewStatus)
            if (workInfos.isNotEmpty()) {
                val state = workInfos[0].state
                textViewStatus.text = "Status: ${state.name}"
            }
        }
    }
}