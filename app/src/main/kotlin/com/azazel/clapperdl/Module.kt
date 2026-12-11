package com.azazel.clapperdl

import com.azazel.clapperdl.core.Logger
import com.azazel.clapperdl.core.Targets
import com.azazel.clapperdl.feature.ChatMedia
import com.azazel.clapperdl.feature.FeedVideos
import com.azazel.clapperdl.feature.ImageViewer
import com.azazel.clapperdl.feature.ProfilePicture
import com.azazel.clapperdl.feature.SaveAll
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.callbacks.XC_LoadPackage

/** Xposed entry point: installs each feature into Clapper, independently of the others. */
class Module : IXposedHookLoadPackage {

    private val features = listOf(FeedVideos, ChatMedia, ImageViewer, ProfilePicture, SaveAll)

    override fun handleLoadPackage(lp: XC_LoadPackage.LoadPackageParam) {
        if (lp.packageName != Targets.PKG) return
        Logger.log("injected")
        for (feature in features) {
            try {
                feature.install(lp.classLoader)
                Logger.log("${feature.name}: ready")
            } catch (t: Throwable) {
                Logger.log("${feature.name}: not installed: $t")
            }
        }
    }
}
