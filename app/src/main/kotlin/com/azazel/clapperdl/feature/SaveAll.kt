package com.azazel.clapperdl.feature

import android.app.Activity
import android.app.AlertDialog
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import com.azazel.clapperdl.core.Config
import com.azazel.clapperdl.core.Downloader
import com.azazel.clapperdl.core.Hooks
import com.azazel.clapperdl.core.Logger
import com.azazel.clapperdl.core.MediaUrls
import com.azazel.clapperdl.core.Targets
import com.azazel.clapperdl.settings.Prefs
import com.azazel.clapperdl.ui.Views

/** "Save all" in chats: every image and video among the messages Clapper has loaded. */
object SaveAll : Feature {
    override val name = "save all"

    private const val TAG = "clapperdl_save_all"

    override fun install(cl: ClassLoader) {
        val chat = Hooks.findClass(Targets.CHAT, cl)
        Hooks.after(chat.getDeclaredMethod("onResume"), name) { param ->
            val activity = param.thisObject as? Activity ?: return@after
            if (Config.enabled(Prefs.SAVE_ALL)) attach(activity) else remove(activity)
        }
    }

    private fun remove(activity: Activity) {
        val root = activity.window?.decorView as? ViewGroup ?: return
        root.findViewWithTag<View>(TAG)?.let { root.removeView(it) }
    }

    private fun attach(activity: Activity) {
        val root = activity.window?.decorView as? ViewGroup ?: return
        if (root.findViewWithTag<View>(TAG) != null) return

        val button = Views.pill(activity, "Save all")
        button.tag = TAG
        button.alpha = 0.85f
        button.setOnClickListener { confirm(activity) }

        val lp = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
        )
        // Below the chat's title bar, clear of its menu button.
        lp.gravity = Gravity.TOP or Gravity.RIGHT
        lp.rightMargin = Views.dp(activity, 12)
        lp.topMargin = Views.statusBarHeight(activity) + Views.dp(activity, 64)
        root.addView(button, lp)
    }

    private fun confirm(activity: Activity) {
        val urls = mediaUrls(activity)
        if (urls.isEmpty()) {
            Views.toast(activity, "No images or videos loaded in this chat")
            return
        }
        AlertDialog.Builder(activity)
            .setTitle("Save all media")
            .setMessage(
                "Download ${urls.size} image(s) and video(s) loaded in this chat? " +
                    "Scroll up first to include older messages.",
            )
            .setPositiveButton("Download") { _, _ ->
                val queued = urls.count { Downloader.enqueue(activity, it) }
                Views.toast(activity, "Queued $queued download(s)")
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    /** Finds the chat adapter by its message list, whatever the obfuscated field is called. */
    private fun mediaUrls(activity: Activity): List<String> {
        val messages = findMessages(activity)
        if (messages == null) {
            Logger.log("$name: chat adapter not found")
            return emptyList()
        }
        val urls = LinkedHashSet<String>()
        for (message in ArrayList(messages)) {
            message?.let(MediaUrls::pick)?.let { urls.add(it) }
        }
        Logger.log("$name: ${messages.size} messages, ${urls.size} media")
        return ArrayList(urls)
    }

    private fun findMessages(activity: Activity): List<*>? {
        var cls: Class<*>? = activity.javaClass
        while (cls != null) {
            for (field in cls.declaredFields) {
                if (field.type.isPrimitive) continue
                val value = try {
                    field.isAccessible = true
                    field.get(activity)
                } catch (t: Throwable) {
                    null
                } ?: continue
                (Hooks.field(value, Targets.CHAT_MESSAGES_FIELD) as? List<*>)?.let { return it }
            }
            cls = cls.superclass
        }
        return null
    }
}
