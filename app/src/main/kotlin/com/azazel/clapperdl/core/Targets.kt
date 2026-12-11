package com.azazel.clapperdl.core

/**
 * Every Clapper class, method and field name the module depends on. Most are obfuscated
 * and change between Clapper releases, so an update that breaks a feature is fixed here.
 *
 * Verified against Clapper 14.7.0 (versionCode 3618).
 */
object Targets {
    const val PKG = "com.newsclapper.video"
    const val MAIN = "$PKG.app.main.MainActivity"

    // Chats
    const val CHAT = "$PKG.app.message.MessageActivity"
    /** The chat adapter is found by this list field, not by its obfuscated name. */
    const val CHAT_MESSAGES_FIELD = "messages"
    const val CHAT_VIEWER = "$PKG.app.message.MessageImageVideoActivity"
    /** `M(MessageEntityWithUser, boolean)` shows one message's media. */
    const val CHAT_VIEWER_BIND = "M"

    // Image viewers
    const val OPEN_IMAGE = "com.flyjingfish.openimagelib.OpenImageActivity"
    const val OPEN_IMAGE_BEANS = "openImageBeans"
    /** The ViewPager2 holding the current page. */
    const val OPEN_IMAGE_PAGER = "W"
    const val IMAGE_FULLSCREEN = "$PKG.app.message.viewer.SimpleImageFullScreenActivity"
    /** `B(Bundle)` reads the intent extras. */
    const val IMAGE_FULLSCREEN_BIND = "B"
    const val IMAGE_FULLSCREEN_URL = "extra_url"

    // Feed
    /** Obfuscated RecyclerView.Adapter base and ViewHolder. */
    const val ADAPTER = "androidx.recyclerview.widget.h"
    const val VIEW_HOLDER = "androidx.recyclerview.widget.q"
    /** Feed item model (`com.newsclapper.video.model.b`) and its media element. */
    const val FEED_MODEL_SUFFIX = ".model.b"
    const val FEED_MEDIA = "axk"
    const val PROFILE_PLAYER = "$PKG.app.personal.NewPersonalPlayerActivity"
    /** `Y(model.b)` binds the video being played. */
    const val PROFILE_PLAYER_BIND = "Y"

    // Profiles
    const val PROFILE_FRAGMENT = "$PKG.app.main.me.profile.ProfileFragment"
    /** `F(eok)` fills the profile header from the user model. */
    const val PROFILE_FRAGMENT_BIND = "F"
    const val PROFILE_USER = "eok"
    /** Someone else's profile; the same fragment is also the own-profile tab. */
    const val PROFILE_ACTIVITY = "$PKG.app.personal.PersonalActivity"

    /** Views that render media, used to place the button inside the content frame. */
    val MEDIA_VIEWS = setOf(
        "com.flyjingfish.openimagefulllib.OpenImageVideoPlayer",
        "com.flyjingfish.openimagefulllib.OpenImageCoverVideoPlayer",
        "com.shuyu.gsyvideoplayer.video.StandardGSYVideoPlayer",
        "com.flyjingfish.openimagelib.photoview.PhotoView",
    )
}
