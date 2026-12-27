package com.example.pokedex.ui.screens.list

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokedex.data.database.PokemonListEntity
import com.example.pokedex.data.repository.AppContainer
import com.example.pokedex.data.repository.NotFoundException
import com.example.pokedex.data.repository.PokemonRepository
import com.example.pokedex.ui.common.ScreenState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ListViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PokemonRepository = AppContainer.repository(application)

    private val items = mutableListOf<PokemonListEntity>()
    private var offset = 0
    private var loading = false
    private var hasMore = true

    private val _state = MutableStateFlow<ScreenState<List<PokemonListEntity>>>(ScreenState.Loading)
    val state: StateFlow<ScreenState<List<PokemonListEntity>>> = _state.asStateFlow()

    private val _searchError = MutableStateFlow<String?>(null)
    val searchError: StateFlow<String?> = _searchError.asStateFlow()

    private val _navigateTo = MutableStateFlow<String?>(null)
    val navigateTo: StateFlow<String?> = _navigateTo.asStateFlow()

    init {
        loadNextPage()
    }

    fun loadNextPage() {
        if (loading || !hasMore) return
        loading = true

        viewModelScope.launch {
            try {
                val page = repository.getListPage(offset)
                if (page.isEmpty()) {
                    hasMore = false
                } else {
                    items += page
                    offset += PokemonRepository.PAGE_SIZE
                    if (page.size < PokemonRepository.PAGE_SIZE) hasMore = false
                }
                _state.value = ScreenState.Content(items.toList())
            } catch (e: Exception) {
                if (items.isEmpty()) {
                    _state.value = ScreenState.Error(e.message ?: "Ошибка загрузки")
                } else {
                    _state.value = ScreenState.Content(items.toList())
                }
            } finally {
                loading = false
            }
        }
    }

    fun search(name: String) {
        val query = name.trim()
        if (query.isEmpty()) return

        viewModelScope.launch {
            try {
                val detail = repository.getDetail(query)
                _searchError.value = null
                _navigateTo.value = detail.name
            } catch (e: NotFoundException) {
                _searchError.value = "Не найдено"
            } catch (e: Exception) {
                _searchError.value = e.message ?: "Ошибка поиска"
            }
        }
    }

    fun clearNavigate() { _navigateTo.value = null }
    fun clearSearchError() { _searchError.value = null }
}