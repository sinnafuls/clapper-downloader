package com.azazel.clapperdl.core

import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

/** Pulls a downloadable link out of Clapper's media models and remembers who posted it. */
object MediaUrls {

    /** URL getters, best first. `downloadUrl` is the app's own original-quality link. */
    private val GETTERS = arrayOf(
        "getDownloadUrl", "getVideoUrl", "getPlayUrl", "getImageUrl", "getCoverImageUrl",
    )

    /** Sender and time per URL, used for file names. */
    private val names = ConcurrentHashMap<String, String>()

    fun nameFor(url: String): String? = names[url]

    fun setName(url: String, name: String) {
        names[url] = name
    }

    /** Skips HLS playlists and local paths: only plain remote media can be downloaded. */
    fun isPlayable(url: String): Boolean {
        val lower = url.lowercase(Locale.ROOT)
        return lower.startsWith("http") && !lower.contains(".m3u8")
    }

    fun pick(model: Any): String? {
        val url = payloadUrl(model) ?: GETTERS.firstNotNullOfOrNull { getter ->
            Hooks.string(model, getter)?.takeIf(::isPlayable)
        } ?: return null
        if (!names.containsKey(url)) {
            try {
                describe(model)?.let { names[url] = it }
            } catch (ignored: Throwable) {
            }
        }
        return url
    }

    /** Tries the object itself, then each object it holds in a field. */
    fun pickDeep(model: Any): String? {
        pick(model)?.let { return it }
        var cls: Class<*>? = model.javaClass
        while (cls != null && cls != Any::class.java) {
            for (field in cls.declaredFields) {
                if (field.type.isPrimitive || field.type == String::class.java) continue
                val value = try {
                    field.isAccessible = true
                    field.get(model)
                } catch (t: Throwable) {
                    null
                } ?: continue
                pick(value)?.let { return it }
            }
            cls = cls.superclass
        }
        return null
    }

    /**
     * Chat picture (3) and video (4) messages: once Clapper caches the file, their getters
     * return the local path, so read the remote link from the JSON payload instead.
     */
    private fun payloadUrl(model: Any): String? {
        val type = Hooks.long(model, "getType")?.toInt()
        if (type != 3 && type != 4) return null
        val payload = Hooks.string(model, "getPayload") ?: return null
        return try {
            JSONObject(payload).optString("url").takeIf(::isPlayable)
        } catch (t: Throwable) {
            null
        }
    }

    /** Sender and post time for a chat message (`name`, `sendTime`) or feed item (`owner`, `createdAt`). */
    private fun describe(model: Any): String? {
        val owner = Hooks.call(model, "getOwner")
        val who = Hooks.string(model, "getName")
            ?: owner?.let { Hooks.string(it, "getUsername") ?: Hooks.string(it, "getNickname") }
        var time = Hooks.long(model, "getSendTime") ?: Hooks.long(model, "getCreatedAt")
        // Units vary (seconds, ms, PubNub-style 100 ns ticks); bring any of them to ms.
        if (time != null && time <= 0) time = null
        if (time != null && time < 100_000_000_000L) time *= 1000
        while (time != null && time > 10_000_000_000_000L) time /= 10
        if (who == null && time == null) return null
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.ROOT)
            .format(Date(time ?: System.currentTimeMillis()))
        return if (who != null) "${who}_$stamp" else stamp
    }
}
