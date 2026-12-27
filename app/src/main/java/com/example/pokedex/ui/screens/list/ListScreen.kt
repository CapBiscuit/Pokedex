package com.example.pokedex.ui.screens.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.pokedex.data.database.PokemonListEntity
import com.example.pokedex.ui.common.ScreenState
import com.example.pokedex.ui.common.pokemonIdFromUrl
import com.example.pokedex.ui.common.spriteUrl

@Composable
fun ListScreen(
    viewModel: ListViewModel,
    onOpenDetail: (String) -> Unit,
    onOpenFavourites: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val searchError by viewModel.searchError.collectAsStateWithLifecycle()
    val navigateTo by viewModel.navigateTo.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }

    LaunchedEffect(navigateTo) {
        navigateTo?.let {
            onOpenDetail(it)
            viewModel.clearNavigate()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = query,
                onValueChange = {
                    query = it
                    viewModel.clearSearchError()
                },
                modifier = Modifier.weight(1f),
                label = { Text("Поиск по имени") },
                singleLine = true
            )
            Spacer(Modifier.width(8.dp))
            Button(onClick = { viewModel.search(query) }) {
                Text("Найти")
            }
        }

        searchError?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onOpenFavourites) {
                Text("Избранное")
            }
        }

        when (val s = state) {
            ScreenState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is ScreenState.Error -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = s.message,
                        color = MaterialTheme.colorScheme.error
                    )
                    Button(onClick = { viewModel.loadNextPage() }) {
                        Text("Повторить")
                    }
                }
            }

            is ScreenState.Content -> {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(s.data, key = { it.name }) { item ->
                        PokemonRow(
                            item = item,
                            onClick = { onOpenDetail(item.name) }
                        )
                    }
                    item {
                        if (s.data.isNotEmpty()) {
                            TextButton(
                                onClick = { viewModel.loadNextPage() },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Загрузить ещё")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PokemonRow(
    item: PokemonListEntity,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val id = pokemonIdFromUrl(item.url)
        if (id != null) {
            AsyncImage(
                model = spriteUrl(id),
                contentDescription = null,
                modifier = Modifier.size(48.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = item.name.replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.bodyLarge
        )
    }
}