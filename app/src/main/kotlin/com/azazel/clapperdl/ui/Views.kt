package com.azazel.clapperdl.ui

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.widget.TextView
import android.widget.Toast

/** Small view helpers shared by the overlay buttons. */
object Views {

    fun dp(context: Context, value: Int): Int =
        (value * context.resources.displayMetrics.density).toInt()

    fun statusBarHeight(context: Context): Int {
        val id = context.resources.getIdentifier("status_bar_height", "dimen", "android")
        return if (id > 0) context.resources.getDimensionPixelSize(id) else dp(context, 24)
    }

    fun toast(context: Context, message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    /** Translucent black pill with white text, readable over any video. */
    fun pill(context: Context, label: String): TextView {
        val button = TextView(context)
        button.text = label
        button.setTextColor(Color.WHITE)
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
        button.gravity = Gravity.CENTER
        val padH = dp(context, 14)
        val padV = dp(context, 7)
        button.setPadding(padH, padV, padH, padV)
        val background = GradientDrawable()
        background.cornerRadius = dp(context, 18).toFloat()
        background.setColor(0xB3000000.toInt())
        button.background = background
        return button
    }
}
