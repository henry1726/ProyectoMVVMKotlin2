package com.example.proyectomvvmkotlin2.data.model

data class PokemonDetailResponse(
    val id: Int,
    val name: String,
    val height: Int,
    val weight: Int,
    val sprites: Sprites,
    val types: List<TypeSlot>
)

data class Sprites(val front_default: String?)
data class TypeSlot(val type: TypeDetail)
data class TypeDetail(val name: String)
