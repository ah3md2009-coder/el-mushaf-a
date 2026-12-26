package com.almushaf.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import org.json.JSONObject

class AdhanReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val key = intent.getStringExtra("prayer") ?: return
        if (key !in AdhanScheduler.keys) return
        val prefs = context.getSharedPreferences(AdhanScheduler.PREFS, Context.MODE_PRIVATE)
        val timings = try { JSONObject(prefs.getString("timings", "{}") ?: "{}") } catch (_: Exception) { JSONObject() }
        AdhanScheduler.scheduleNext(context, key, timings)
        if (!prefs.getBoolean("globalEnabled", false) || !prefs.getBoolean("enabled_$key", true)) return
        val url = prefs.getString("url_$key", null) ?: return
        val service = Intent(context, AdhanPlayerService::class.java).putExtra("url", url).putExtra("prayer", key)
        try { ContextCompat.startForegroundService(context, service) } catch (_: Exception) { }
    }
}
