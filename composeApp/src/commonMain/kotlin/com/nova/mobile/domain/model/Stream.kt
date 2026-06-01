package com.nova.mobile.domain.model

enum class StreamSource {
    URL,
    YOUTUBE,
    TORRENT,
    EXTERNAL,
    UNKNOWN
}

data class Stream(
    val url: String,
    val title: String? = null,
    val name: String? = null,
    val source: StreamSource = StreamSource.URL,
    val behaviorHints: StreamBehaviorHints = StreamBehaviorHints(),
    val addonId: String? = null
) {
    val displayTitle: String get() = title ?: name ?: source.name
    val qualityLabel: String?
        get() = displayTitle.lineSequence()
            .flatMap { it.split('•', '/', '|') }
            .map { it.trim() }
            .firstOrNull { QUALITY_REGEX.containsMatchIn(it) }
}

data class StreamBehaviorHints(
    val bingeGroup: String? = null,
    val notWebReady: Boolean = false,
    val proxyHeaders: Map<String, String> = emptyMap()
) {
    companion object {
        val QUALITY_REGEX = Regex("""\b(4K|2160p|1080p|720p|480p|360p|HDR|HDR10\+|DV|HEVC|x265|x264|AV1|REMUX|BLURAY|WEB-DL|WEBRip|HDTV)\b""", RegexOption.IGNORE_CASE)
    }
}
