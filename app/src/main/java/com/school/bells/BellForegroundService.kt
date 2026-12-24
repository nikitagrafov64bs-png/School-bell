package com.school.bells

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import java.time.LocalDateTime

class BellForegroundService : Service() {

    private val CHANNEL_ID = "bell_channel"
    private val NOTIF_ID = 1001

    override fun onCreate() {
        super.onCreate()
        createChannel()
        startForeground(NOTIF_ID, buildNotification())
        scheduleNext()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        updateNotification()
        scheduleNext()
        return START_STICKY
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(CHANNEL_ID, "Звонки и перемены", NotificationManager.IMPORTANCE_LOW)
            ch.lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
        }
    }

    private fun buildNotification(): Notification {
        val now = LocalDateTime.now()
        val state = BellCalculator.compute(now, VacationStore.load(this))
        val b = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(state.label)
            .setContentText(state.info)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOnlyAlertOnce(true)
            .setOngoing(true)

        if (state.remainingSeconds > 0) {
            b.setUsesChronometer(true)
            b.setChronometerCountDown(true)
            b.setWhen(System.currentTimeMillis() + state.remainingSeconds * 1000)
        }
        return b.build()
    }

    private fun updateNotification() {
        getSystemService(NotificationManager::class.java).notify(NOTIF_ID, buildNotification())
    }

    private fun scheduleNext() {
        val now = LocalDateTime.now()
        val state = BellCalculator.compute(now, VacationStore.load(this))
        val target = state.targetTime
        val alarm = getSystemService(AlarmManager::class.java)
        val pi = PendingIntent.getBroadcast(
            this, 0, Intent(this, StateAlarmReceiver::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        if (target != null) {
            val millis = target.toSecondOfDay().toLong() * 1000
            val trigger = System.currentTimeMillis() + (millis - now.toLocalTime().toSecondOfDay().toLong() * 1000).coerceAtLeast(1000)
            try {
                alarm.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pi)
            } catch (e: SecurityException) {
                alarm.set(AlarmManager.RTC_WAKEUP, trigger, pi)
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
