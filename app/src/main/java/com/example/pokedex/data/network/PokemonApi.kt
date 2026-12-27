package com.example.pokedex.data.network

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface PokemonApi {

    @GET("api/v2/pokemon")
    suspend fun getPokemonList(
        @Query("limit") limit: Int,
        @Query("offset") offset: Int
    ): Response<PokemonListResponse>

    @GET("api/v2/pokemon/{idOrName}/")
    suspend fun getPokemonDetail(
        @Path("idOrName") idOrName: String
    ): Response<PokemonDetailDto>
}