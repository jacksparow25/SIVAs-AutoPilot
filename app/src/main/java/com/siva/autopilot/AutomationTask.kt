package com.siva.autopilot

import org.json.JSONObject
import java.util.UUID

data class AutomationTask(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val hour: Int,
    val minute: Int,
    val repeatDaily: Boolean,
    val action: String,
    val payload: String,
    val enabled: Boolean = true
) {
    fun toJson() = JSONObject().apply {
        put("id", id); put("name", name); put("hour", hour); put("minute", minute)
        put("repeatDaily", repeatDaily); put("action", action); put("payload", payload)
        put("enabled", enabled)
    }

    companion object {
        fun fromJson(o: JSONObject) = AutomationTask(
            id = o.optString("id", UUID.randomUUID().toString()),
            name = o.optString("name", "Automation"),
            hour = o.optInt("hour", 8).coerceIn(0, 23),
            minute = o.optInt("minute", 0).coerceIn(0, 59),
            repeatDaily = o.optBoolean("repeatDaily", false),
            action = o.optString("action", "NOTIFY"),
            payload = o.optString("payload", ""),
            enabled = o.optBoolean("enabled", true)
        )
    }
}
