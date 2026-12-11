package com.azazel.clapperdl.settings

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.TypedValue
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView

/**
 * Module settings, opened from the Vector/LSPosed manager. The file is world-readable
 * through the framework (`xposedsharedprefs`) so the hooks inside Clapper can read it.
 */
class SettingsActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        var shared = true
        val prefs: SharedPreferences = try {
            @Suppress("DEPRECATION")
            getSharedPreferences(Prefs.FILE, Context.MODE_WORLD_READABLE)
        } catch (e: SecurityException) {
            // The framework only allows this while the module is enabled.
            shared = false
            getSharedPreferences(Prefs.FILE, Context.MODE_PRIVATE)
        }

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        val pad = dp(20)
        root.setPadding(pad, pad, pad, pad)

        val title = text("Clapper Downloader", 22f)
        root.addView(title)

        if (!shared) {
            val warning = text(
                "The module is not enabled in Vector/LSPosed, so Clapper cannot read these " +
                    "settings. Enable it, then reopen this screen.",
                14f,
            )
            warning.setTextColor(Color.rgb(0xD3, 0x2F, 0x2F))
            root.addView(warning)
        }

        root.addView(heading("Save folder"))
        val folder = EditText(this)
        folder.setSingleLine()
        folder.hint = Prefs.DEFAULT_FOLDER
        folder.setText(prefs.getString(Prefs.FOLDER, Prefs.DEFAULT_FOLDER))
        folder.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                prefs.edit().putString(Prefs.FOLDER, s?.toString() ?: "").apply()
            }
        })
        root.addView(folder)
        root.addView(text("Created inside Movies/ for videos and Pictures/ for images.", 13f))

        val alphaLabel = heading("")
        root.addView(alphaLabel)
        val seek = SeekBar(this)
        seek.min = 10
        seek.max = 100
        seek.progress = prefs.getInt(Prefs.IDLE_ALPHA, Prefs.DEFAULT_IDLE_ALPHA)
        alphaLabel.text = "Button opacity when idle: ${seek.progress}%"
        seek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(bar: SeekBar?, value: Int, fromUser: Boolean) {
                alphaLabel.text = "Button opacity when idle: $value%"
                prefs.edit().putInt(Prefs.IDLE_ALPHA, value).apply()
            }

            override fun onStartTrackingTouch(bar: SeekBar?) {}
            override fun onStopTrackingTouch(bar: SeekBar?) {}
        })
        root.addView(seek)

        root.addView(toggle(prefs, Prefs.SMART_NAMES, "Name files by sender and date"))
        root.addView(toggle(prefs, Prefs.SAVE_ALL, "Show \"Save all\" in chats"))

        root.addView(text("Changes apply the next time a Clapper screen opens.", 13f))

        val scroll = ScrollView(this)
        scroll.addView(root)
        setContentView(scroll)
    }

    private fun toggle(prefs: SharedPreferences, key: String, label: String): Switch {
        val view = Switch(this)
        view.text = label
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
        view.setPadding(0, dp(18), 0, dp(6))
        view.isChecked = prefs.getBoolean(key, true)
        view.setOnCheckedChangeListener { _, checked -> prefs.edit().putBoolean(key, checked).apply() }
        return view
    }

    private fun heading(value: String): TextView {
        val view = text(value, 16f)
        view.setPadding(0, dp(18), 0, 0)
        return view
    }

    private fun text(value: String, sizeSp: Float): TextView {
        val view = TextView(this)
        view.text = value
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp)
        view.setPadding(0, dp(6), 0, 0)
        return view
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
