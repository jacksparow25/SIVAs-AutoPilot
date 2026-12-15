package com.siva.autopilot

import android.content.Context
import org.json.JSONArray

object TaskStore {
    private const val PREFS = "autopilot_store"
    private const val TASKS = "tasks"
    private const val LOG = "history"

    fun all(context: Context): MutableList<AutomationTask> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(TASKS, "[]") ?: "[]"
        val arr = JSONArray(raw)
        return MutableList(arr.length()) { i -> AutomationTask.fromJson(arr.getJSONObject(i)) }
    }

    fun save(context: Context, tasks: List<AutomationTask>) {
        val arr = JSONArray()
        tasks.forEach { arr.put(it.toJson()) }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(TASKS, arr.toString()).apply()
    }

    fun log(context: Context, message: String) {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val old = p.getString(LOG, "") ?: ""
        val line = "${System.currentTimeMillis()}|$message"
        p.edit().putString(LOG, (line + "\n" + old).take(8000)).apply()
    }

    fun history(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(LOG, "") ?: ""
}
