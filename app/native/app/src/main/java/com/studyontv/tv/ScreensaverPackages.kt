package com.studyontv.tv

import android.content.ComponentName
import android.content.Context
import android.os.SystemClock
import android.provider.Settings

/**
 * 系统屏保（Dream）不是孩子正在使用的应用：屏保期间不计时、不弹题、不静音、不显示倒计时。
 *
 * TCL/雷鸟电视的艺术屏保（com.tcl.appreciate.art）不在 Launcher 包里，也不在家长白名单里，
 * 只能从 Settings.Secure.screensaver_components 识别。漏掉时屏保会被当作前台应用计时，
 * 到点还会在屏保上弹 WebView 管控页（这台固件上会渲染成黑屏）。
 */
internal object ScreensaverPackages {
    private const val CACHE_MS = 10_000L
    private var cachedAt = -1L
    private var cached: Set<String> = emptySet()

    fun isScreensaver(context: Context, pkg: String?): Boolean {
        if (pkg.isNullOrEmpty()) return false
        return pkg in current(context)
    }

    /** screensaver_components 是逗号分隔的扁平 ComponentName 列表，可能为空或 "null"。 */
    internal fun parse(raw: String?): Set<String> {
        if (raw.isNullOrBlank()) return emptySet()
        val out = HashSet<String>()
        raw.split(',').forEach { entry ->
            val part = entry.trim()
            if (part.isEmpty() || part.equals("null", ignoreCase = true)) return@forEach
            val pkg = ComponentName.unflattenFromString(part)?.packageName
                ?: part.substringBefore('/').trim().takeIf { it.isNotEmpty() }
            if (!pkg.isNullOrEmpty()) out.add(pkg)
        }
        return out
    }

    private fun current(context: Context): Set<String> {
        val now = SystemClock.elapsedRealtime()
        if (cachedAt >= 0 && now - cachedAt < CACHE_MS) return cached
        cached = try {
            parse(Settings.Secure.getString(context.contentResolver, "screensaver_components"))
        } catch (_: Exception) {
            emptySet()
        }
        cachedAt = now
        return cached
    }

    internal fun resetForTest() {
        cachedAt = -1L
        cached = emptySet()
    }
}
