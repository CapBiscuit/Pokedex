package com.example.pokedex.data.database

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PokemonListDao {
    @Query("SELECT * FROM pokemon_list WHERE pageOffset = :offset")
    suspend fun getPageOnce(offset: Int): List<PokemonListEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<PokemonListEntity>)
}

@Dao
interface PokemonDetailDao {

    @Query("SELECT * FROM pokemon_detail WHERE id = :id")
    suspend fun getById(id: Int): PokemonDetailEntity?

    @Query("SELECT * FROM pokemon_detail WHERE name = :name")
    suspend fun getByName(name: String): PokemonDetailEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(detail: PokemonDetailEntity)
}

@Dao
interface FavouriteDao {

    @Query("SELECT * FROM Favourites ORDER BY addedAt DESC")
    fun observeFavourites(): Flow<List<FavouriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(Favourite: FavouriteEntity)

    @Query("DELETE FROM Favourites WHERE pokemonId = :id")
    suspend fun deleteById(id: Int)

    @Query("SELECT COUNT(*) FROM Favourites WHERE pokemonId = :id")
    fun isFavourite(id: Int): Flow<Int>

    @Query("SELECT COUNT(*) FROM Favourites WHERE pokemonId = :id")
    suspend fun isFavouriteOnce(id: Int): Int
}