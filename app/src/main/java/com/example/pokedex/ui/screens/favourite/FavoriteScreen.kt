package com.example.pokedex.ui.screens.favourite

import androidx.compose.foundation.clickable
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.pokedex.ui.common.ScreenState

@Composable
fun FavouriteScreen(
    viewModel: FavouriteViewModel,
    onOpenDetail: (Int, String) -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("Назад")
        }
        Text(
            text = "Избранное",
            style = MaterialTheme.typography.titleLarge
        )

        when (val s = state) {
            ScreenState.Loading -> {
                CircularProgressIndicator()
            }

            is ScreenState.Error -> {
                Text(
                    text = s.message,
                    color = MaterialTheme.colorScheme.error
                )
            }

            is ScreenState.Content -> {
                if (s.data.isEmpty()) {
                    Text(
                        text = "Пока пусто",
                        modifier = Modifier.padding(top = 16.dp)
                    )
                } else {
                    LazyColumn {
                        items(s.data, key = { it.pokemonId }) { fav ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(
                                    model = fav.spriteUrl,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clickable { onOpenDetail(fav.pokemonId, fav.spriteUrl) }
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = fav.name.replaceFirstChar { it.uppercase() },
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { onOpenDetail(fav.pokemonId, fav.spriteUrl) }
                                )
                                TextButton(onClick = { viewModel.delete(fav.pokemonId) }) {
                                    Text("Удалить")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}