package com.azazel.clapperdl.feature

import android.app.Activity
import com.azazel.clapperdl.core.Hooks
import com.azazel.clapperdl.core.Logger
import com.azazel.clapperdl.core.MediaUrls
import com.azazel.clapperdl.core.Targets
import com.azazel.clapperdl.ui.DownloadButton
import de.robv.android.xposed.XposedHelpers

/**
 * Download button on feed videos. The feed binders are obfuscated per tab, but every item
 * shown reads its link from the media element's getters, so those are hooked and the button
 * goes on whichever feed screen is in front. The RecyclerView adapter base is a fallback.
 */
object FeedVideos : Feature {
    override val name = "feed videos"

    private val FEED_SCREENS = setOf(Targets.MAIN, Targets.PROFILE_PLAYER)

    override fun install(cl: ClassLoader) {
        val media = Hooks.findClass(Targets.FEED_MEDIA, cl)
        for (getter in arrayOf("getDownloadUrl", "getUrl")) {
            Hooks.after(media.getDeclaredMethod(getter), name) { param ->
                show(param.result as? String)
            }
        }

        try {
            val adapter = Hooks.findClass(Targets.ADAPTER, cl)
            // The 3-arg bind is concrete and delegates to the abstract 2-arg one.
            val bind = XposedHelpers.findMethodExact(
                adapter,
                "onBindViewHolder",
                Targets.VIEW_HOLDER,
                Integer.TYPE,
                java.util.List::class.java,
            )
            Hooks.after(bind, name) { param ->
                val model = param.args.getOrNull(0)?.let(::feedModel) ?: return@after
                show(MediaUrls.pick(model))
            }
        } catch (t: Throwable) {
            Logger.log("$name: adapter not hooked: $t")
        }

        // Videos opened from a profile grid; optional, so a miss is only logged.
        try {
            val player = Hooks.findClass(Targets.PROFILE_PLAYER, cl)
            Hooks.after(Hooks.method(player, Targets.PROFILE_PLAYER_BIND, 1), name) { param ->
                val activity = param.thisObject as? Activity ?: return@after
                DownloadButton.attach(activity, param.args.getOrNull(0)?.let(MediaUrls::pick))
            }
        } catch (t: Throwable) {
            Logger.log("$name: profile player not hooked: $t")
        }
    }

    private fun show(url: String?) {
        if (url == null || !MediaUrls.isPlayable(url)) return
        val activity = Hooks.currentActivity() ?: return
        if (activity.javaClass.name !in FEED_SCREENS) return
        DownloadButton.attach(activity, url)
    }

    /** The feed model (`model.b`) or media element (`axk`) held by a ViewHolder. */
    private fun feedModel(holder: Any): Any? {
        var cls: Class<*>? = holder.javaClass
        while (cls != null) {
            for (field in cls.declaredFields) {
                val type = field.type.name
                if (!type.endsWith(Targets.FEED_MODEL_SUFFIX) && type != Targets.FEED_MEDIA) continue
                try {
                    field.isAccessible = true
                    field.get(holder)?.let { return it }
                } catch (ignored: Throwable) {
                }
            }
            cls = cls.superclass
        }
        return null
    }
}
