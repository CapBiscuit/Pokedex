package com.example.pokedex.ui.screens.detail

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokedex.data.database.PokemonDetailEntity
import com.example.pokedex.data.repository.AppContainer
import com.example.pokedex.data.repository.NotFoundException
import com.example.pokedex.data.repository.PokemonRepository
import com.example.pokedex.ui.common.ScreenState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DetailUi(
    val detail: PokemonDetailEntity,
    val isFavourite: Boolean
)

class DetailViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PokemonRepository = AppContainer.repository(application)

    private val _state = MutableStateFlow<ScreenState<DetailUi>>(ScreenState.Loading)
    val state: StateFlow<ScreenState<DetailUi>> = _state.asStateFlow()

    private var currentKey: String? = null

    fun load(key: String) {
        if (currentKey == key && _state.value is ScreenState.Content) return
        currentKey = key
        _state.value = ScreenState.Loading

        viewModelScope.launch {
            try {
                val detail = repository.getDetail(key)
                val Favourite = repository.isFavouriteOnce(detail.id)
                _state.value = ScreenState.Content(DetailUi(detail, Favourite))
            } catch (e: NotFoundException) {
                _state.value = ScreenState.Error("Не найдено")
            } catch (e: Exception) {
                _state.value = ScreenState.Error(e.message ?: "Ошибка загрузки")
            }
        }
    }

    fun retry() {
        currentKey?.let { load(it) }
    }

    fun toggleFavourite() {
        val content = _state.value as? ScreenState.Content ?: return
        viewModelScope.launch {
            repository.toggleFavourite(content.data.detail)
            val Favourite = repository.isFavouriteOnce(content.data.detail.id)
            _state.value = ScreenState.Content(content.data.copy(isFavourite = Favourite))
        }
    }
}