package com.huanchengfly.tieba.post.ui.miuix

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Global presentation switches for MIUIX + Liquid Glass (§2.8 & §4.7).
 * Only two manual switches exist:
 *  - [glassEnabled]: real liquid glass vs solid card fallback (§4.7)
 *  - [floatingDockEnabled]: floating glass dock vs standard Miuix NavigationBar (§4.3)
 * Power save and reduce-motion degrade automatically via [GlassDegrade].
 */
object GlassPrefs {
    private const val PREF_NAME = "miuix_glass_prefs"
    private const val KEY_GLASS_ENABLED = "glass_enabled"
    private const val KEY_FLOATING_DOCK_ENABLED = "floating_dock_enabled"

    var glassEnabled by mutableStateOf(true)
        private set

    var floatingDockEnabled by mutableStateOf(true)
        private set

    fun init(context: Context) {
        val sp = context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        glassEnabled = sp.getBoolean(KEY_GLASS_ENABLED, true)
        floatingDockEnabled = sp.getBoolean(KEY_FLOATING_DOCK_ENABLED, true)
    }

    fun setGlassEnabled(context: Context, enabled: Boolean) {
        glassEnabled = enabled
        context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_GLASS_ENABLED, enabled)
            .apply()
    }

    fun setFloatingDockEnabled(context: Context, enabled: Boolean) {
        floatingDockEnabled = enabled
        context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_FLOATING_DOCK_ENABLED, enabled)
            .apply()
    }
}
