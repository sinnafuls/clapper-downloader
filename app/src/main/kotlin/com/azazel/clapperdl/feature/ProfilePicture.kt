package com.azazel.clapperdl.feature

import android.app.Activity
import com.azazel.clapperdl.core.Hooks
import com.azazel.clapperdl.core.MediaUrls
import com.azazel.clapperdl.core.Targets
import com.azazel.clapperdl.ui.DownloadButton

/**
 * "Save picture" on other people's profiles. The header is filled from the user model,
 * which carries the avatar full size (`portraitHd`) and as a thumbnail (`portrait`).
 */
object ProfilePicture : Feature {
    override val name = "profile picture"

    override fun install(cl: ClassLoader) {
        val fragment = Hooks.findClass(Targets.PROFILE_FRAGMENT, cl)
        val bind = Hooks.method(fragment, Targets.PROFILE_FRAGMENT_BIND, 1) {
            it.parameterTypes[0].name == Targets.PROFILE_USER
        }
        Hooks.after(bind, name) { param ->
            val user = param.args.getOrNull(0) ?: return@after
            val activity = Hooks.call(param.thisObject, "getActivity") as? Activity ?: return@after
            // The same fragment is the own-profile tab in MainActivity; skip that one.
            if (activity.javaClass.name != Targets.PROFILE_ACTIVITY) return@after
            val url = Hooks.string(user, "getPortraitHd")?.takeIf(MediaUrls::isPlayable)
                ?: Hooks.string(user, "getPortrait")?.takeIf(MediaUrls::isPlayable)
                ?: return@after
            val who = Hooks.string(user, "getUsername") ?: Hooks.string(user, "getNickname")
            if (who != null) MediaUrls.setName(url, "${who}_avatar")
            DownloadButton.attach(activity, url, label = "Save picture", topOffsetDp = 56)
        }
    }
}
