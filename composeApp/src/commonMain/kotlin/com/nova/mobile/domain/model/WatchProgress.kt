package com.nova.mobile.domain.model

data class WatchProgress(
    val itemId: String,
    val videoId: String? = null,
    val positionMs: Long,
    val durationMs: Long,
    val updatedAt: Long
) {
    val percent: Float
        get() = if (durationMs <= 0L) 0f else (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)

    val isFinished: Boolean get() = percent >= 0.95f
    val isStarted: Boolean get() = positionMs > 5_000L

    companion object {
        fun empty(itemId: String, videoId: String? = null, durationMs: Long = 0L): WatchProgress =
            WatchProgress(itemId, videoId, 0L, durationMs, 0L)
    }
}
