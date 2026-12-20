package com.lucabicchieri.widgetvisite

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Impostazioni e ultimo dato scaricato, salvati sul telefono. */
class Store(context: Context) {
    private val p = context.getSharedPreferences("widget_visite", Context.MODE_PRIVATE)

    var token: String
        get() = p.getString("token", "") ?: ""
        set(v) = p.edit().putString("token", v).apply()
    var account: String
        get() = p.getString("account", "") ?: ""
        set(v) = p.edit().putString("account", v).apply()
    var site1: String
        get() = p.getString("site1", "") ?: ""
        set(v) = p.edit().putString("site1", v).apply()
    var site2: String
        get() = p.getString("site2", "") ?: ""
        set(v) = p.edit().putString("site2", v).apply()

    val configured: Boolean
        get() = token.isNotBlank() && account.isNotBlank() && site1.isNotBlank() && site2.isNotBlank()

    fun saveStats(key: String, s: SiteStats) {
        val o = JSONObject().put("hours", JSONArray(s.hours.toList())).put("top", s.topPage)
        p.edit().putString(key, o.toString()).apply()
    }

    fun loadStats(key: String): SiteStats? {
        val raw = p.getString(key, null) ?: return null
        val o = JSONObject(raw)
        val arr = o.getJSONArray("hours")
        val hours = IntArray(24) { if (it < arr.length()) arr.getInt(it) else 0 }
        return SiteStats(hours, o.optString("top", ""))
    }

    var updatedAt: Long
        get() = p.getLong("updated_at", 0L)
        set(v) = p.edit().putLong("updated_at", v).apply()

    var updatedDay: String
        get() = p.getString("updated_day", "") ?: ""
        set(v) = p.edit().putString("updated_day", v).apply()

    var lastError: String
        get() = p.getString("last_error", "") ?: ""
        set(v) = p.edit().putString("last_error", v).apply()
}
