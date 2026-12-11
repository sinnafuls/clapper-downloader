package com.azazel.clapperdl.core

import android.app.DownloadManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import com.azazel.clapperdl.settings.Prefs
import com.azazel.clapperdl.ui.Views
import java.text.Normalizer
import java.util.Locale

/** Saves media through DownloadManager: videos to Movies/<folder>, images to Pictures/<folder>. */
object Downloader {

    /** One tap on a download button: queue it and say where it went. */
    fun download(context: Context, url: String?) {
        if (url == null || !url.startsWith("http")) {
            Views.toast(context, "No media URL on this screen")
            return
        }
        if (enqueue(context, url)) {
            val root = if (isVideo(url)) "Movies" else "Pictures"
            Views.toast(context, "Saved to $root/${Config.folder}")
        }
    }

    /** Queues one download; returns false (after telling the user) if it failed. */
    fun enqueue(context: Context, url: String): Boolean {
        try {
            val extension = extension(url)
            val name = fileName(url, extension)
            val request = DownloadManager.Request(Uri.parse(url))
            request.setTitle(name)
            request.setDescription("Clapper download")
            request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            request.allowScanningByMediaScanner()
            request.setDestinationInExternalPublicDir(
                if (isVideo(url)) Environment.DIRECTORY_MOVIES else Environment.DIRECTORY_PICTURES,
                "${Config.folder}/$name",
            )
            val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager
            if (manager == null) {
                Views.toast(context, "DownloadManager unavailable")
                return false
            }
            manager.enqueue(request)
            Logger.log("queued $url as $name")
            return true
        } catch (t: Throwable) {
            Views.toast(context, "Download failed: ${t.message}")
            Logger.log("download failed: $t")
            return false
        }
    }

    fun copyLink(context: Context, url: String?) {
        if (url == null) {
            Views.toast(context, "Nothing to copy")
            return
        }
        try {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("Clapper", url))
            Views.toast(context, "Link copied")
        } catch (t: Throwable) {
            Logger.log("copy failed: $t")
        }
    }

    private fun isVideo(url: String) = extension(url) == ".mp4"

    private fun extension(url: String): String {
        val path = url.substringBefore('?').lowercase(Locale.ROOT)
        return when {
            path.contains("video") || path.endsWith(".mp4") || path.endsWith(".mov") -> ".mp4"
            path.endsWith(".webp") -> ".webp"
            path.endsWith(".png") -> ".png"
            path.endsWith(".gif") -> ".gif"
            else -> ".jpg"
        }
    }

    private fun fileName(url: String, extension: String): String {
        val hint = if (Config.enabled(Prefs.SMART_NAMES)) MediaUrls.nameFor(url) else null
        if (hint == null) return "clapper_${System.currentTimeMillis()}$extension"
        // NFKC turns styled letters (math italic, fullwidth) into plain ASCII.
        val plain = Normalizer.normalize(hint, Normalizer.Form.NFKC)
        var safe = plain.replace(Regex("[^A-Za-z0-9_.-]"), "_")
            .replace(Regex("_{2,}"), "_").trim('_').take(80)
        if (safe.none { it.isLetterOrDigit() }) {
            safe = "clapper"
        } else if (safe.startsWith("avatar") || safe.matches(Regex("\\d{8}_\\d{6}"))) {
            safe = "clapper_$safe"
        }
        // Same sender and second is common in save-all; the URL hash keeps names apart.
        val tag = Integer.toHexString(url.hashCode()).takeLast(4)
        return "${safe}_$tag$extension"
    }
}
