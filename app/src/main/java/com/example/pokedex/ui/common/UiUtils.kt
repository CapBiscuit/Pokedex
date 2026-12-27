package com.example.pokedex.ui.common

import com.google.gson.Gson

data class StatEntry(val name: String, val value: Int)

fun pokemonIdFromUrl(url: String): Int? =
    Regex("/pokemon/(\\d+)/").find(url)?.groupValues?.get(1)?.toIntOrNull()

fun spriteUrl(id: Int): String =
    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/$id.png"

fun parseStats(json: String): List<StatEntry> =
    try {
        Gson().fromJson(json, Array<StatEntry>::class.java).toList()
    } catch (e: Exception) {
        emptyList()
    }