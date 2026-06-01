package com.nova.mobile.core.util

import com.nova.mobile.domain.model.MediaItem
import com.nova.mobile.domain.model.Stream

object Formatters {
    fun duration(ms: Long): String {
        if (ms <= 0) return "0:00"
        val totalSec = ms / 1000
        val h = totalSec / 3600
        val m = (totalSec % 3600) / 60
        val s = totalSec % 60
        return if (h > 0) "$h:${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}"
        else "$m:${s.toString().padStart(2, '0')}"
    }

    fun bytes(value: Long): String = when {
        value < 1024 -> "$value B"
        value < 1024L * 1024 -> "%.1f KB".format(value / 1024.0)
        value < 1024L * 1024 * 1024 -> "%.1f MB".format(value / 1024.0 / 1024.0)
        else -> "%.2f GB".format(value / 1024.0 / 1024.0 / 1024.0)
    }

    fun rating(value: Double?): String = value?.let { "%.1f".format(it) } ?: "—"
}

fun MediaItem.displayYear(): String? = releaseInfo?.let { Regex("\\d{4}").find(it)?.value }

fun Stream.isHighQuality(): Boolean {
    val q = qualityLabel?.uppercase() ?: return false
    return q.contains("4K") || q.contains("2160") || q.contains("1080")
}
