# Clapper Downloader

An LSPosed/Vector module that adds a **Download** button to [Clapper](https://play.google.com/store/apps/details?id=com.newsclapper.video) (`com.newsclapper.video`).

- Feed videos (For You and Following)
- Videos in DMs and group chats
- Images in DMs and group chats (fullscreen viewer)
- Profile pictures (**Save picture** on someone's profile page)
- **Save all** in a chat: every image and video among the loaded messages
- Files named by sender and date, for example `andrew_20261211_040234_8412.jpg`
- Long-press the button to copy the media link instead

Videos are saved to `Movies/Clapper/`, images to `Pictures/Clapper/`, through Android's DownloadManager, so a notification shows when each one finishes. The button sits at the top-right of the media and fades after a few seconds; touch the screen to bring it back.

## Settings

Open **Clapper Downloader** from the app drawer, or the settings icon next to the module in the Vector/LSPosed manager:

- Save folder (created inside `Movies/` and `Pictures/`)
- Button opacity when idle
- Name files by sender and date, or by timestamp
- Show or hide **Save all** in chats

Changes apply the next time a Clapper screen opens. The module must be enabled in the manager for Clapper to read them.

The module does not modify or re-sign Clapper. It runs inside the official Play Store build.

## Requirements

- Android 8.0 or later (tested on Android 14, arm64)
- Root with [Magisk](https://github.com/topjohnwu/Magisk) and Zygisk enabled
- [Vector](https://github.com/JingMatrix/Vector) or [LSPosed](https://github.com/LSPosed/LSPosed) (API 93 or later)
- Clapper installed from the Play Store

## Install

1. Download `clapper-downloader.apk` from [Releases](../../releases) and install it.
2. Open the Vector/LSPosed manager, enable **Clapper Downloader** and make sure **Clapper** is ticked in its scope.
3. In Magisk, open **Settings → Configure DenyList** and add **Clapper**. Clapper's anti-tamper check stalls on the splash screen when it sees root; Vector still loads modules into apps on the DenyList.
4. Force-stop Clapper and open it again.

From a shell, steps 2 and 3 are:

```sh
su -c '/data/adb/lspd/cli scope add com.azazel.clapperdl com.newsclapper.video'
su -c 'magisk --denylist add com.newsclapper.video'
```

If you sideload Clapper split APKs with adb, use `adb install-multiple --no-incremental`. Incremental installs crash the app.

## Known limitations

- Clapper is obfuscated and hooks target class names from the current version. A Clapper update can stop the button from appearing until the module is updated.
- **Save all** only covers messages Clapper has loaded. Scroll up first to include older ones.
- Your own profile tab has no **Save picture** button; it appears on other people's profiles.
- In the main screen the button belongs to the feed and can stay visible after switching to another tab.
- Streams served only as HLS (`.m3u8`) are skipped.

## Build

Needs JDK 17+ and the Android SDK (platform 36). The Gradle wrapper downloads Gradle itself; open the project in Android Studio or build from a shell:

```sh
export ANDROID_HOME=~/Android/Sdk
./gradlew assembleRelease   # app/build/outputs/apk/release/clapper-downloader-<version>-release.apk
```

The Xposed API ([api.xposed.info](https://api.xposed.info/)) is a `compileOnly` dependency: it is compiled against, not packaged, because the framework provides it at runtime.

To sign releases with your own key, create a git-ignored `keystore.properties` in the project root:

```properties
storeFile=certs/release.jks
storePassword=...
keyAlias=...
keyPassword=...
```

Without it, release builds are signed with the debug key. Keep using the same key: an update signed with a different one has to be installed after uninstalling the old version.

## Project layout

```
settings.gradle.kts, build.gradle.kts, gradle/libs.versions.toml   Gradle setup and versions
app/build.gradle.kts       the module: SDK levels, version, signing, dependencies
app/src/main/
  AndroidManifest.xml, assets/xposed_init, res/
  kotlin/com/azazel/clapperdl/
    Module.kt              entry point: installs each feature on its own
    core/
      Targets.kt           every Clapper class/method/field name the module uses
      Hooks.kt             hooking and reflection helpers, logging
      MediaUrls.kt         finds the download link (and sender/date) in Clapper's models
      Downloader.kt        DownloadManager, file names, copy link
      Config.kt            reads the settings from inside Clapper
    feature/
      FeedVideos.kt        feed videos
      ChatMedia.kt         chat videos
      ImageViewer.kt       chat images
      ProfilePicture.kt    profile pictures
      SaveAll.kt           Save all in chats
    ui/                    the overlay button and view helpers
    settings/              the settings screen and its keys
```

When a Clapper update breaks a feature, the fix is usually a new name in `core/Targets.kt`. Each feature logs `<name>: ready` or `<name>: not installed: <reason>` to the Vector/LSPosed module log under the tag `ClapperDl`. To add a feature, implement `feature/Feature` and list it in `Module.kt`.

## Credits

- [Vector](https://github.com/JingMatrix/Vector) by JingMatrix and [LSPosed](https://github.com/LSPosed/LSPosed): the hooking framework
- [Xposed](https://github.com/rovo89/XposedBridge) by rovo89: the module API
- [Magisk](https://github.com/topjohnwu/Magisk) by topjohnwu: root, Zygisk and the DenyList
- [Kotlin](https://kotlinlang.org/)

Not affiliated with Clapper. Download only content you have the right to save, and respect the people who post it.
