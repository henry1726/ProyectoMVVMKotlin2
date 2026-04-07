package com.example.proyectomvvmkotlin2.ui.download.detailPokemon

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectomvvmkotlin2.data.local.PokemonEntity
import com.example.proyectomvvmkotlin2.data.repository.PokemonRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PokemonDetailViewModel @Inject constructor(
    private val repository: PokemonRepository
) : ViewModel(){
    private val _pokemonId = MutableStateFlow<Int?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val pokemon = _pokemonId.flatMapLatest { id ->
        if (id == null) flowOf(null)
        else repository.getPokemonById(id)
    }.stateIn(viewModelScope, SharingStarted.Lazily, null)

    fun setPokemonId(id: Int) {
        _pokemonId.value = id
    }

    fun toggleFavorite() {
        val currentPokemon = pokemon.value ?: return
        viewModelScope.launch {
            repository.toggleFavorite(currentPokemon.id, !currentPokemon.isFavorite)
        }
    }
}