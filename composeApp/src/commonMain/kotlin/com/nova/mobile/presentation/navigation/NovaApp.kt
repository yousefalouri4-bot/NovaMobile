package com.nova.mobile.presentation.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nova.mobile.core.di.AppContainer
import com.nova.mobile.domain.model.ContentType
import com.nova.mobile.player.createPlayerController
import com.nova.mobile.presentation.AppViewModelFactory
import com.nova.mobile.presentation.screens.addons.AddonsScreen
import com.nova.mobile.presentation.screens.catalog.CatalogScreen
import com.nova.mobile.presentation.screens.detail.DetailScreen
import com.nova.mobile.presentation.screens.downloads.DownloadsScreen
import com.nova.mobile.presentation.screens.home.HomeScreen
import com.nova.mobile.presentation.screens.library.LibraryScreen
import com.nova.mobile.presentation.screens.player.PlayerScreen
import com.nova.mobile.presentation.screens.search.SearchScreen
import com.nova.mobile.presentation.viewmodel.AddonsViewModel
import com.nova.mobile.presentation.viewmodel.CatalogViewModel
import com.nova.mobile.presentation.viewmodel.DetailViewModel
import com.nova.mobile.presentation.viewmodel.DownloadsViewModel
import com.nova.mobile.presentation.viewmodel.HomeViewModel
import com.nova.mobile.presentation.viewmodel.LibraryViewModel
import com.nova.mobile.presentation.viewmodel.PlayerViewModel
import com.nova.mobile.presentation.viewmodel.SearchViewModel

private data class TabSpec(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val TABS = listOf(
    TabSpec(Route.Home.path, "Home", Icons.Filled.Home),
    TabSpec(Route.Search.path, "Search", Icons.Filled.Search),
    TabSpec(Route.Library.path, "Library", Icons.Filled.Bookmark),
    TabSpec(Route.Downloads.path, "Downloads", Icons.Filled.Download),
    TabSpec(Route.Addons.path, "Addons", Icons.Filled.Extension)
)

@Composable
fun NovaApp(container: AppContainer) {
    val navController = rememberNavController()
    val factory = AppViewModelFactory(container)
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val showBottomBar = TABS.any { it.route == currentRoute }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    TABS.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                if (currentRoute != tab.route) {
                                    navController.navigate(tab.route) {
                                        popUpTo(Route.Home.path) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Route.Home.path,
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            buildGraph(navController, container, factory)
        }
    }
}

private fun NavGraphBuilder.buildGraph(
    navController: NavHostController,
    container: AppContainer,
    factory: AppViewModelFactory
) {
    composable(Route.Home.path) {
        val vm: HomeViewModel = viewModel(factory = factory.home())
        HomeScreen(
            viewModel = vm,
            onItemClick = { type, id -> navController.navigate(Route.Detail.build(type, id)) },
            onCatalogClick = { catalogId, type ->
                navController.navigate(Route.Catalog.build(catalogId, type))
            }
        )
    }

    composable(Route.Search.path) {
        val vm: SearchViewModel = viewModel(factory = factory.search())
        SearchScreen(
            viewModel = vm,
            onItemClick = { type, id -> navController.navigate(Route.Detail.build(type, id)) }
        )
    }

    composable(Route.Library.path) {
        val vm: LibraryViewModel = viewModel(factory = factory.library())
        LibraryScreen(
            viewModel = vm,
            onEntryClick = { entry ->
                navController.navigate(Route.Detail.build("movie", entry.itemId))
            }
        )
    }

    composable(Route.Downloads.path) {
        val vm: DownloadsViewModel = viewModel(factory = factory.downloads())
        DownloadsScreen(
            viewModel = vm,
            onItemClick = { /* playback from local download */ }
        )
    }

    composable(Route.Addons.path) {
        val vm: AddonsViewModel = viewModel(factory = factory.addons())
        AddonsScreen(viewModel = vm)
    }

    composable(
        route = Route.Detail.path,
        arguments = listOf(
            navArgument("type") { type = NavType.StringType },
            navArgument("id") { type = NavType.StringType }
        )
    ) { entry ->
        val type = ContentType.fromStremio(entry.arguments?.getString("type") ?: "movie")
        val id = entry.arguments?.getString("id").orEmpty()
        val vm: DetailViewModel = viewModel(factory = factory.detail(type, id))
        DetailScreen(
            viewModel = vm,
            onBack = { navController.popBackStack() },
            onPlay = { type, itemId, videoId, title, poster, background ->
                navController.navigate(Route.Player.build(type.stremioType, videoId))
            }
        )
    }

    composable(
        route = Route.Catalog.path,
        arguments = listOf(
            navArgument("catalogId") { type = NavType.StringType },
            navArgument("type") { type = NavType.StringType }
        )
    ) { entry ->
        val catalogId = entry.arguments?.getString("catalogId").orEmpty()
        val type = ContentType.fromStremio(entry.arguments?.getString("type") ?: "movie")
        val vm: CatalogViewModel = viewModel(factory = factory.catalog(catalogId, type))
        CatalogScreen(
            viewModel = vm,
            onItemClick = { t, id -> navController.navigate(Route.Detail.build(t, id)) }
        )
    }

    composable(
        route = Route.Player.path,
        arguments = listOf(
            navArgument("type") { type = NavType.StringType },
            navArgument("videoId") { type = NavType.StringType }
        )
    ) { entry ->
        val videoId = entry.arguments?.getString("videoId").orEmpty()
        val controller = remember { createPlayerController() }
        val vm: PlayerViewModel = viewModel(
            factory = factory.player(
                itemId = videoId,
                videoId = videoId,
                itemName = "Now Playing",
                itemPoster = null,
                itemBackground = null,
                controller = controller
            )
        )
        PlayerScreen(
            viewModel = vm,
            onBack = { navController.popBackStack() }
        )
    }
}
