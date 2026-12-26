package com.almushaf.app

import android.content.Context
import android.webkit.JavascriptInterface
import org.json.JSONObject

class AndroidAdhanBridge(private val context: Context) {
    @JavascriptInterface fun syncSettings(json: String) {
        try {
            val root = JSONObject(json)
            val prefs = context.getSharedPreferences(AdhanScheduler.PREFS, Context.MODE_PRIVATE)
            val edit = prefs.edit().putBoolean("globalEnabled", root.optBoolean("globalEnabled", false))
            val prayers = root.optJSONObject("prayers") ?: JSONObject()
            AdhanScheduler.keys.forEach { key ->
                val item = prayers.optJSONObject(key) ?: JSONObject()
                edit.putString("url_$key", item.optString("url", ""))
                    .putBoolean("enabled_$key", item.optBoolean("enabled", true))
            }
            edit.apply()
            AdhanScheduler.scheduleAll(context)
        } catch (_: Exception) { }
    }
    @JavascriptInterface fun syncPrayerTimes(json: String) {
        try {
            context.getSharedPreferences(AdhanScheduler.PREFS, Context.MODE_PRIVATE)
                .edit().putString("timings", json).apply()
            AdhanScheduler.scheduleAll(context)
        } catch (_: Exception) { }
    }
}
