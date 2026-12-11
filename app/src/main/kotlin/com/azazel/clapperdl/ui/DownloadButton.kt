package com.azazel.clapperdl.ui

import android.app.Activity
import android.graphics.Rect
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import com.azazel.clapperdl.core.Config
import com.azazel.clapperdl.core.Downloader
import com.azazel.clapperdl.core.Targets

/**
 * The overlay Download button: one per window, top-right inside the media frame, below
 * the status bar. Tap downloads, long-press copies the link. It fades after a few seconds
 * and comes back on touch.
 */
object DownloadButton {
    private const val TAG = "clapperdl_button"

    /** View tag key for the vertical offset; any id with a package byte of 2 or more works. */
    private const val KEY_OFFSET = 0x7f5a0001

    /**
     * Shows the button or updates the one already on this window.
     *
     * @param url the media link, when known now.
     * @param resolve looks the link up at tap time instead, for viewers that page between items.
     */
    fun attach(
        activity: Activity,
        url: String?,
        resolve: (() -> String?)? = null,
        label: String = "Download",
        topOffsetDp: Int = 34,
    ) {
        val root = activity.window?.decorView as? ViewGroup ?: return
        val dim = url == null && resolve == null
        val current = { resolve?.invoke() ?: url }

        val existing = root.findViewWithTag<View>(TAG)
        if (existing != null) {
            existing.setOnClickListener { Downloader.download(activity, current()) }
            existing.alpha = if (dim) 0.45f else 1f
            (existing as? TextView)?.text = label
            existing.setTag(KEY_OFFSET, topOffsetDp)
            place(root, existing)
            return
        }

        val button = Views.pill(activity, label)
        button.tag = TAG
        button.setTag(KEY_OFFSET, topOffsetDp)
        button.alpha = if (dim) 0.45f else 1f
        button.setOnClickListener { Downloader.download(activity, current()) }
        button.setOnLongClickListener {
            Downloader.copyLink(activity, current())
            true
        }

        val lp = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
        )
        lp.gravity = Gravity.TOP or Gravity.LEFT
        root.addView(button, lp)

        placeWhenLaidOut(root, button)
        root.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> place(root, button) }
        root.setOnTouchListener { _, _ ->
            reveal(button)
            false
        }
        reveal(button)
    }

    private fun reveal(button: View) {
        button.animate().cancel()
        button.animate().alpha(1f).setDuration(120).start()
        button.handler?.removeCallbacksAndMessages(button)
        val idle = Config.idleAlpha
        button.postDelayed({
            button.animate().alpha(idle).setDuration(400).start()
        }, 3200)
    }

    private fun placeWhenLaidOut(root: ViewGroup, button: View) {
        root.post(object : Runnable {
            private var attempts = 0

            override fun run() {
                if (root.width == 0 && attempts++ < 40) {
                    root.postDelayed(this, 50)
                    return
                }
                place(root, button)
            }
        })
    }

    private fun place(root: ViewGroup, button: View) {
        val lp = button.layoutParams as? FrameLayout.LayoutParams ?: return
        val context = root.context
        val inset = Views.dp(context, 12)

        if (button.width == 0) {
            button.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED)
        }
        val width = button.measuredWidth.coerceAtLeast(Views.dp(context, 80))

        // Horizontal hangs off the window edge: viewers render near full-bleed and the
        // media view's own right edge is unreliable while the player is laying out.
        lp.gravity = Gravity.TOP or Gravity.LEFT
        lp.leftMargin = (root.width - width - inset).coerceAtLeast(inset)

        // Vertical sits inside the content frame, below the close button.
        val frameTop = largestMediaView(root)?.let(::screenBounds)?.top ?: 0
        val offset = button.getTag(KEY_OFFSET) as? Int ?: 34
        lp.topMargin = frameTop + Views.statusBarHeight(context) + inset + Views.dp(context, offset)

        button.layoutParams = lp
    }

    private fun screenBounds(view: View): Rect {
        val location = IntArray(2)
        view.getLocationOnScreen(location)
        return Rect(location[0], location[1], location[0] + view.width, location[1] + view.height)
    }

    /** Several players are inflated at once and small ones mislead, so take the largest. */
    private fun largestMediaView(root: ViewGroup): View? {
        val pending = ArrayList<View>()
        pending.add(root)
        var index = 0
        var best: View? = null
        var bestArea = 0
        while (index < pending.size) {
            val view = pending[index++]
            if (view.javaClass.name in Targets.MEDIA_VIEWS) {
                val area = view.width * view.height
                if (area > bestArea) {
                    bestArea = area
                    best = view
                }
            }
            if (view is ViewGroup) {
                for (i in 0 until view.childCount) pending.add(view.getChildAt(i))
            }
        }
        return best
    }
}
