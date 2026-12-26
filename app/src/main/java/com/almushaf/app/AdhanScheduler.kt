package com.almushaf.app

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object AdhanScheduler {
    const val PREFS = "almushaf_native_adhan"
    val keys = listOf("Fajr", "Dhuhr", "Asr", "Maghrib", "Isha")
    fun scheduleAll(context: Context) {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!p.getBoolean("globalEnabled", false)) { cancelAll(context); return }
        val raw = p.getString("timings", null) ?: return
        val timings = try { JSONObject(raw) } catch (_: Exception) { return }
        keys.forEach { scheduleNext(context, it, timings) }
    }
    fun scheduleNext(context: Context, key: String, timings: JSONObject? = null) {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!p.getBoolean("globalEnabled", false) || !p.getBoolean("enabled_$key", true)) {
            cancel(context, key); return
        }
        val data = timings ?: try { JSONObject(p.getString("timings", "{}") ?: "{}") } catch (_: Exception) { return }
        val time = data.optString(key, "")
        val parts = time.substringBefore(" ").split(":")
        if (parts.size < 2) return
        val hour = parts[0].toIntOrNull() ?: return
        val minute = parts[1].toIntOrNull() ?: return
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour); set(Calendar.MINUTE, minute); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }
        val intent = Intent(context, AdhanReceiver::class.java).putExtra("prayer", key)
        val pi = PendingIntent.getBroadcast(context, requestCode(key), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        try {
            if (Build.VERSION.SDK_INT >= 23) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
            else am.setExact(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
        } catch (_: SecurityException) { }
    }
    fun cancelAll(context: Context) = keys.forEach { cancel(context, it) }
    private fun cancel(context: Context, key: String) {
        val pi = PendingIntent.getBroadcast(context, requestCode(key), Intent(context, AdhanReceiver::class.java), PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE)
        if (pi != null) (context.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pi)
    }
    private fun requestCode(key: String) = keys.indexOf(key) + 100
}
