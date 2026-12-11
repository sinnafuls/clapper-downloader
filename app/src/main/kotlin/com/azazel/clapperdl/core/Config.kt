package com.azazel.clapperdl.core

import com.azazel.clapperdl.settings.Prefs
import de.robv.android.xposed.XSharedPreferences

/** Reads the settings screen's values from inside Clapper, reloading when the file changes. */
object Config {
    private var prefs: XSharedPreferences? = null

    private fun prefs(): XSharedPreferences? {
        val current = prefs ?: try {
            XSharedPreferences(Prefs.MODULE, Prefs.FILE).also { prefs = it }
        } catch (t: Throwable) {
            return null
        }
        try {
            if (current.hasFileChanged()) current.reload()
        } catch (ignored: Throwable) {
        }
        return current
    }

    val folder: String
        get() = Prefs.cleanFolder(prefs()?.getString(Prefs.FOLDER, Prefs.DEFAULT_FOLDER))

    val idleAlpha: Float
        get() = (prefs()?.getInt(Prefs.IDLE_ALPHA, Prefs.DEFAULT_IDLE_ALPHA) ?: Prefs.DEFAULT_IDLE_ALPHA)
            .coerceIn(10, 100) / 100f

    fun enabled(key: String): Boolean = prefs()?.getBoolean(key, true) ?: true
}
