package com.azazel.clapperdl.core

import android.app.Activity
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import java.lang.reflect.Method

object Logger {
    private const val TAG = "ClapperDl"

    fun log(message: String) = XposedBridge.log("$TAG: $message")
}

/** Hooking and reflection helpers. A hook callback that throws is logged, never rethrown. */
object Hooks {

    fun findClass(name: String, cl: ClassLoader): Class<*> = XposedHelpers.findClass(name, cl)

    /** First declared method with this name and arity; throws if there is none. */
    fun method(
        cls: Class<*>,
        name: String,
        arity: Int,
        filter: (Method) -> Boolean = { true },
    ): Method = cls.declaredMethods.firstOrNull { it.name == name && it.parameterCount == arity && filter(it) }
        ?: throw NoSuchMethodException("${cls.name}.$name/$arity")

    fun after(method: Method, where: String, block: (XC_MethodHook.MethodHookParam) -> Unit) {
        method.isAccessible = true
        XposedBridge.hookMethod(method, object : XC_MethodHook() {
            override fun afterHookedMethod(param: MethodHookParam) {
                try {
                    block(param)
                } catch (t: Throwable) {
                    Logger.log("$where: $t")
                }
            }
        })
    }

    /** Calls a no-arg getter; null when it is missing, throws or returns a blank string. */
    fun string(target: Any, getter: String): String? = try {
        (XposedHelpers.callMethod(target, getter) as? String)?.takeIf { it.isNotBlank() }
    } catch (t: Throwable) {
        null
    }

    fun long(target: Any, getter: String): Long? = try {
        (XposedHelpers.callMethod(target, getter) as? Number)?.toLong()
    } catch (t: Throwable) {
        null
    }

    fun call(target: Any, method: String): Any? = try {
        XposedHelpers.callMethod(target, method)
    } catch (t: Throwable) {
        null
    }

    fun field(target: Any, name: String): Any? = try {
        XposedHelpers.getObjectField(target, name)
    } catch (t: Throwable) {
        null
    }

    /** The resumed activity, for hooks that fire on model objects with no view at hand. */
    fun currentActivity(): Activity? {
        try {
            val threadClass = Class.forName("android.app.ActivityThread")
            val thread = threadClass.getMethod("currentActivityThread").invoke(null) ?: return null
            val field = threadClass.getDeclaredField("mActivities")
            field.isAccessible = true
            val records = field.get(thread) as? Map<*, *> ?: return null
            for (value in records.values) {
                val record = value ?: continue
                val paused = record.javaClass.getDeclaredField("paused")
                paused.isAccessible = true
                if (paused.getBoolean(record)) continue
                val activity = record.javaClass.getDeclaredField("activity")
                activity.isAccessible = true
                (activity.get(record) as? Activity)?.let { return it }
            }
        } catch (ignored: Throwable) {
        }
        return null
    }
}
