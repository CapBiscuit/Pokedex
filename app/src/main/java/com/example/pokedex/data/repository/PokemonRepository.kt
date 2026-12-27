package com.example.pokedex.data.repository

import com.example.pokedex.data.database.FavouriteEntity
import com.example.pokedex.data.database.FavouriteDao
import com.example.pokedex.data.database.PokemonDetailDao
import com.example.pokedex.data.database.PokemonDetailEntity
import com.example.pokedex.data.database.PokemonListDao
import com.example.pokedex.data.database.PokemonListEntity
import com.example.pokedex.data.network.PokemonApi
import com.example.pokedex.data.network.PokemonDetailDto
import com.example.pokedex.ui.common.StatEntry
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import java.io.IOException

class NotFoundException(message: String) : Exception(message)

class PokemonRepository(
    private val api: PokemonApi,
    private val listDao: PokemonListDao,
    private val detailDao: PokemonDetailDao,
    private val FavouriteDao: FavouriteDao
) {

    suspend fun getListPage(offset: Int): List<PokemonListEntity> {
        val cached = listDao.getPageOnce(offset)
        if (cached.isNotEmpty()) return cached

        val response = api.getPokemonList(limit = PAGE_SIZE, offset = offset)
        if (!response.isSuccessful) throw IOException("HTTP ${response.code()}")
        val body = response.body() ?: throw IOException("Пустой ответ")

        val entities = body.results.map {
            PokemonListEntity(
                name = it.name,
                url = it.url,
                pageOffset = offset
            )
        }
        listDao.insertAll(entities)
        return entities
    }

    suspend fun getDetail(idOrName: String): PokemonDetailEntity {
        return try {
            val response = api.getPokemonDetail(idOrName)
            if (response.code() == 404) throw NotFoundException("Покемон не найден")
            if (!response.isSuccessful) throw IOException("HTTP ${response.code()}")
            val dto = response.body() ?: throw IOException("Пустой ответ")
            val entity = dto.toEntity()
            detailDao.insert(entity)
            entity
        } catch (e: NotFoundException) {
            throw e
        } catch (e: Exception) {
            val cached = detailDao.getById(idOrName.toIntOrNull() ?: -1)
                ?: detailDao.getByName(idOrName)
            cached ?: throw e
        }
    }

    suspend fun toggleFavourite(detail: PokemonDetailEntity) {
        if (FavouriteDao.isFavouriteOnce(detail.id) > 0) {
            FavouriteDao.deleteById(detail.id)
        } else {
            FavouriteDao.insert(
                FavouriteEntity(
                    pokemonId = detail.id,
                    name = detail.name,
                    spriteUrl = detail.spriteUrl,
                    addedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun observeFavourites(): Flow<List<FavouriteEntity>> = FavouriteDao.observeFavourites()

    suspend fun deleteFavourite(pokemonId: Int) = FavouriteDao.deleteById(pokemonId)

    suspend fun isFavouriteOnce(id: Int): Boolean = FavouriteDao.isFavouriteOnce(id) > 0

    private fun PokemonDetailDto.toEntity(): PokemonDetailEntity {
        val typesStr = types.joinToString(",") { it.type.name }
        val stats = stats.map { StatEntry(it.stat.name, it.baseStat) }
        return PokemonDetailEntity(
            id = id,
            name = name,
            spriteUrl = sprites.frontDefault.orEmpty(),
            types = typesStr,
            statsJson = Gson().toJson(stats),
            height = height,
            weight = weight,
            cachedAt = System.currentTimeMillis()
        )
    }

    companion object {
        const val PAGE_SIZE = 20
    }
}