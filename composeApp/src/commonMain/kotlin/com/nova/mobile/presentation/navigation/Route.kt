package com.nova.mobile.presentation.navigation

sealed class Route(val path: String) {
    data object Home : Route("home")
    data object Search : Route("search")
    data object Library : Route("library")
    data object Downloads : Route("downloads")
    data object Addons : Route("addons")
    data object Settings : Route("settings")

    data object Catalog : Route("catalog/{catalogId}/{type}") {
        fun build(catalogId: String, type: String): String = "catalog/$catalogId/$type"
    }
    data object Detail : Route("detail/{type}/{id}") {
        fun build(type: String, id: String): String = "detail/$type/$id"
    }
    data object Player : Route("player/{type}/{videoId}") {
        fun build(type: String, videoId: String): String = "player/$type/$videoId"
    }
}
