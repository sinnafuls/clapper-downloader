package com.azazel.clapperdl.feature

import android.app.Activity
import android.os.Bundle
import com.azazel.clapperdl.core.Hooks
import com.azazel.clapperdl.core.Logger
import com.azazel.clapperdl.core.MediaUrls
import com.azazel.clapperdl.core.Targets
import com.azazel.clapperdl.ui.DownloadButton

/**
 * Download button in the fullscreen image viewers. Chat images open in the OpenImage
 * library's viewer, which pages between images, so the link is looked up at tap time.
 */
object ImageViewer : Feature {
    override val name = "image viewer"

    override fun install(cl: ClassLoader) {
        val openImage = Hooks.findClass(Targets.OPEN_IMAGE, cl)
        Hooks.after(openImage.getDeclaredMethod("onCreate", Bundle::class.java), name) { param ->
            val activity = param.thisObject as? Activity ?: return@after
            DownloadButton.attach(activity, null, resolve = { currentImage(activity) })
        }

        // Older single-image viewer; optional, so a miss is only logged.
        try {
            val fullscreen = Hooks.findClass(Targets.IMAGE_FULLSCREEN, cl)
            val bind = Hooks.method(fullscreen, Targets.IMAGE_FULLSCREEN_BIND, 1) {
                Bundle::class.java.isAssignableFrom(it.parameterTypes[0])
            }
            Hooks.after(bind, name) { param ->
                val activity = param.thisObject as? Activity ?: return@after
                val extras = param.args.getOrNull(0) as? Bundle
                DownloadButton.attach(activity, extras?.getString(Targets.IMAGE_FULLSCREEN_URL))
            }
        } catch (t: Throwable) {
            Logger.log("$name: fullscreen viewer not hooked: $t")
        }
    }

    private fun currentImage(activity: Activity): String? {
        val beans = Hooks.field(activity, Targets.OPEN_IMAGE_BEANS) as? List<*> ?: return null
        if (beans.isEmpty()) return null
        val index = Hooks.field(activity, Targets.OPEN_IMAGE_PAGER)
            ?.let { Hooks.call(it, "getCurrentItem") as? Int } ?: 0
        val bean = beans.getOrNull(index) ?: beans[0] ?: return null
        return MediaUrls.pickDeep(bean)
    }
}
