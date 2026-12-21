package com.tomevault.app.data

import android.content.Context
import android.content.SharedPreferences

class SettingsStore(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("tomevault_settings", Context.MODE_PRIVATE)

    fun getRootPath(): String? = prefs.getString(KEY_ROOT, null)

    fun setRootPath(path: String) {
        prefs.edit().putString(KEY_ROOT, path).apply()
    }

    companion object {
        private const val KEY_ROOT = "root_path"
    }
}
