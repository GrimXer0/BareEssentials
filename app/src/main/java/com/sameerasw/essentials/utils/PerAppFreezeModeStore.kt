package com.sameerasw.essentials.utils

import android.content.Context
import org.json.JSONObject

/**
 * Stores optional per-app freeze mode overrides:
 * - null (absent): use global freeze_mode setting
 * - 0: Disable (pm disable-user)
 * - 1: Suspend (pm suspend / grayed out like Focus Mode)
 */
object PerAppFreezeModeStore {
    private const val PREFS = "essentials_prefs"
    private const val KEY_PER_APP_MODES = "freeze_per_app_modes"

    fun getAll(context: Context): Map<String, Int> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_PER_APP_MODES, null) ?: return emptyMap()
        return try {
            val obj = JSONObject(raw)
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val pkg = keys.next()
                    put(pkg, obj.optInt(pkg, 0))
                }
            }
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun getOverride(context: Context, packageName: String): Int? = getAll(context)[packageName]

    fun setOverride(context: Context, packageName: String, mode: Int?) {
        val current = getAll(context).toMutableMap()
        if (mode == null) {
            current.remove(packageName)
        } else {
            current[packageName] = mode
        }
        val obj = JSONObject()
        current.forEach { (k, v) -> obj.put(k, v) }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_PER_APP_MODES, obj.toString())
            .apply()
    }

    fun effectiveMode(context: Context, packageName: String): Int {
        getOverride(context, packageName)?.let { return it }
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt("freeze_mode", 0)
    }
}
