package com.azazel.clapperdl.feature

import android.app.Activity
import com.azazel.clapperdl.core.Hooks
import com.azazel.clapperdl.core.MediaUrls
import com.azazel.clapperdl.core.Targets
import com.azazel.clapperdl.ui.DownloadButton

/** Download button on videos opened from a DM or group chat. */
object ChatMedia : Feature {
    override val name = "chat media"

    override fun install(cl: ClassLoader) {
        val viewer = Hooks.findClass(Targets.CHAT_VIEWER, cl)
        val bind = Hooks.method(viewer, Targets.CHAT_VIEWER_BIND, 2)
        Hooks.after(bind, name) { param ->
            val activity = param.thisObject as? Activity ?: return@after
            val message = param.args.getOrNull(0)
            DownloadButton.attach(activity, message?.let(MediaUrls::pick))
        }
    }
}
