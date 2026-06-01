package com.nova.mobile.domain.model

data class MediaItem(
    val id: String,
    val type: ContentType,
    val name: String,
    val poster: String? = null,
    val background: String? = null,
    val logo: String? = null,
    val description: String? = null,
    val releaseInfo: String? = null,
    val imdbRating: Double? = null,
    val genres: List<String> = emptyList(),
    val runtime: String? = null,
    val cast: List<String> = emptyList(),
    val director: List<String> = emptyList(),
    val addonId: String? = null
) {
    val posterUrl: String? get() = poster?.let { if (it.startsWith("http")) it else "https://images.metahub.space/poster/medium/$it" }
    val backgroundUrl: String? get() = background?.let { if (it.startsWith("http")) it else "https://images.metahub.space/background/medium/$it" }
    val logoUrl: String? get() = logo?.let { if (it.startsWith("http")) it else "https://images.metahub.space/logo/medium/$it" }
}
