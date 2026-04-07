package com.example.proyectomvvmkotlin2.data.model

import com.google.gson.annotations.SerializedName
data class PokemonListResponse(
    @SerializedName("count")
    val count: Int,
    @SerializedName("next")
    val next: String?, // Importante para detectar el fin de la paginación
    @SerializedName("previous")
    val previous: String?,
    @SerializedName("results")
    val results: List<PokemonListItem>
)
