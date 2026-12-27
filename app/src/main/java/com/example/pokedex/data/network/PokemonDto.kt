package com.example.pokedex.data.network

import com.google.gson.annotations.SerializedName

data class PokemonListResponse(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<PokemonListItemDto>
)

data class PokemonListItemDto(
    val name: String,
    val url: String
)

data class PokemonDetailDto(
    val id: Int,
    val name: String,
    val sprites: SpritesDto,
    val types: List<TypeSlotDto>,
    val stats: List<StatSlotDto>,
    val height: Int,
    val weight: Int
)

data class SpritesDto(
    @SerializedName("front_default")
    val frontDefault: String?
)

data class TypeSlotDto(
    val slot: Int,
    val type: TypeDto
)

data class TypeDto(val name: String)

data class StatSlotDto(
    @SerializedName("base_stat")
    val baseStat: Int,
    val stat: StatDto
)

data class StatDto(val name: String)