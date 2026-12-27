package com.example.pokedex.data.repository

import android.content.Context
import com.example.pokedex.data.database.AppDatabase
import com.example.pokedex.data.network.NetworkModule

object AppContainer {

    fun repository(context: Context): PokemonRepository {
        val db = AppDatabase.getDatabase(context)
        return PokemonRepository(
            api = NetworkModule.pokemonApi,
            listDao = db.pokemonListDao(),
            detailDao = db.pokemonDetailDao(),
            FavouriteDao = db.FavouriteDao()
        )
    }
}