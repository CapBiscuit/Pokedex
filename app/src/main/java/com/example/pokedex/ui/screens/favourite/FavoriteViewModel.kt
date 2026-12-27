package com.example.pokedex.ui.screens.favourite

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokedex.data.database.FavouriteEntity
import com.example.pokedex.data.repository.AppContainer
import com.example.pokedex.data.repository.PokemonRepository
import com.example.pokedex.ui.common.ScreenState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class FavouriteViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PokemonRepository = AppContainer.repository(application)

    private val _state = MutableStateFlow<ScreenState<List<FavouriteEntity>>>(ScreenState.Loading)
    val state: StateFlow<ScreenState<List<FavouriteEntity>>> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeFavourites()
                .catch { e ->
                    _state.value = ScreenState.Error(e.message ?: "Ошибка")
                }
                .collect { list ->
                    _state.value = ScreenState.Content(list)
                }
        }
    }

    fun delete(pokemonId: Int) {
        viewModelScope.launch {
            repository.deleteFavourite(pokemonId)
        }
    }
}