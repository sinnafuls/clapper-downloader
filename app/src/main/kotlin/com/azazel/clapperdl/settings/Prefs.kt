package com.azazel.clapperdl.settings

/** Settings shared between the settings screen (module process) and the hooks (Clapper). */
object Prefs {
    const val MODULE = "com.azazel.clapperdl"
    const val FILE = "settings"

    const val FOLDER = "folder"
    const val IDLE_ALPHA = "idle_alpha"
    const val SMART_NAMES = "smart_names"
    const val SAVE_ALL = "save_all"

    const val DEFAULT_FOLDER = "Clapper"
    const val DEFAULT_IDLE_ALPHA = 35

    /** Keeps the folder a relative path of safe names; empty or unsafe input falls back. */
    fun cleanFolder(raw: String?): String {
        val parts = (raw ?: "").split('/', '\\')
            .map { it.trim().replace(Regex("[^A-Za-z0-9 _.-]"), "_") }
            .filter { it.isNotEmpty() && it != "." && it != ".." }
        return if (parts.isEmpty()) DEFAULT_FOLDER else parts.joinToString("/")
    }
}
