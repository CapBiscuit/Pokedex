package com.example.pokedex.ui.screens.detail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.pokedex.ui.common.ScreenState
import com.example.pokedex.ui.common.parseStats

@Composable
fun DetailScreen(
    key: String,
    initialSprite: String,
    viewModel: DetailViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(key) {
        viewModel.load(key)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        TextButton(onClick = onBack) {
            Text("Назад")
        }

        when (val s = state) {
            ScreenState.Loading -> {
                if (initialSprite.isNotBlank()) {
                    AsyncImage(
                        model = initialSprite,
                        contentDescription = null,
                        modifier = Modifier.size(120.dp)
                    )
                }
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            }

            is ScreenState.Error -> {
                Text(
                    text = s.message,
                    color = MaterialTheme.colorScheme.error
                )
                Button(onClick = { viewModel.retry() }) {
                    Text("Повторить")
                }
            }

            is ScreenState.Content -> {
                val ui = s.data
                val stats = remember(ui.detail.statsJson) {
                    parseStats(ui.detail.statsJson)
                }

                AsyncImage(
                    model = ui.detail.spriteUrl.ifBlank { initialSprite },
                    contentDescription = null,
                    modifier = Modifier
                        .size(160.dp)
                        .align(Alignment.CenterHorizontally)
                )

                Spacer(Modifier.height(8.dp))
                Text(
                    text = ui.detail.name.replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.titleLarge
                )
                Text(text = "Типы: ${ui.detail.types.replace(",", ", ")}")
                Text(text = "Рост: ${ui.detail.height}   Вес: ${ui.detail.weight}")

                Spacer(Modifier.height(8.dp))
                stats.forEach { stat ->
                    Text(text = "${stat.name}: ${stat.value}")
                }

                Spacer(Modifier.height(12.dp))
                Button(onClick = { viewModel.toggleFavourite() }) {
                    Text(
                        if (ui.isFavourite) "Убрать из избранного"
                        else "В избранное"
                    )
                }
            }
        }
    }
}