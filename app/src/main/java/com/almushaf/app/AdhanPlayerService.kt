package com.almushaf.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat

class AdhanPlayerService : Service() {
    private var player: MediaPlayer? = null
    override fun onCreate() {
        super.onCreate()
        createChannel()
        startForeground(77, notification())
    }
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val url = intent?.getStringExtra("url") ?: run { stopSelf(); return START_NOT_STICKY }
        val prayer = intent.getStringExtra("prayer") ?: "الصلاة"
        player?.release()
        player = MediaPlayer().apply {
            setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
            setWakeMode(applicationContext, android.os.PowerManager.PARTIAL_WAKE_LOCK)
            setOnCompletionListener { stopSelf() }
            setOnErrorListener { _, _, _ -> stopSelf(); true }
            try { setDataSource(url); prepareAsync(); setOnPreparedListener { it.start() } }
            catch (_: Exception) { stopSelf() }
        }
        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(77, notification("أذان $prayer"))
        return START_NOT_STICKY
    }
    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val ch = NotificationChannel("adhan_playback", "صوت الأذان", NotificationManager.IMPORTANCE_LOW)
            (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(ch)
        }
    }
    private fun notification(text: String = "تشغيل الأذان"): Notification =
        NotificationCompat.Builder(this, "adhan_playback")
            .setSmallIcon(android.R.drawable.ic_lock_silent_mode_off)
            .setContentTitle("المُصْحَف")
            .setContentText(text)
            .setOngoing(true)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .build()
    override fun onDestroy() { player?.release(); player = null; super.onDestroy() }
    override fun onBind(intent: Intent?): IBinder? = null
}
