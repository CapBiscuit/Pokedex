package com.example.pokedex

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.pokedex.ui.screens.detail.DetailScreen
import com.example.pokedex.ui.screens.detail.DetailViewModel
import com.example.pokedex.ui.screens.favourite.FavouriteScreen
import com.example.pokedex.ui.screens.favourite.FavouriteViewModel
import com.example.pokedex.ui.screens.list.ListScreen
import com.example.pokedex.ui.screens.list.ListViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                PokedexNavHost()
            }
        }
    }
}

@Composable
fun PokedexNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "list"
    ) {
        composable("list") {
            ListScreen(
                viewModel = viewModel(),
                onOpenDetail = { key ->
                    navController.navigate("detail/$key")
                },
                onOpenFavourites = {
                    navController.navigate("Favourites")
                }
            )
        }

        composable(
            route = "detail/{key}?sprite={sprite}",
            arguments = listOf(
                navArgument("key") { type = NavType.StringType },
                navArgument("sprite") {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) { entry ->
            val key = entry.arguments?.getString("key").orEmpty()
            val sprite = entry.arguments?.getString("sprite").orEmpty()

            DetailScreen(
                key = key,
                initialSprite = sprite,
                viewModel = viewModel(key = key),
                onBack = { navController.popBackStack() }
            )
        }

        composable("Favourites") {
            FavouriteScreen(
                viewModel = viewModel<FavouriteViewModel>(),
                onOpenDetail = { id, sprite ->
                    navController.navigate(
                        "detail/$id?sprite=${Uri.encode(sprite)}"
                    )
                },
                onBack = { navController.popBackStack() }
            )
        }
    }
}