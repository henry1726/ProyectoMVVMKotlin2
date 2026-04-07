package com.example.proyectomvvmkotlin2.ui.download

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.*
import com.example.proyectomvvmkotlin2.data.local.PokemonEntity
import com.example.proyectomvvmkotlin2.data.repository.PokemonRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DownloadViewModel @Inject constructor(
    private val repository: PokemonRepository
) : ViewModel() {

    // Obtenemos el flujo de datos y lo cacheamos en el scope del ViewModel
    val pokemonPagingFlow: Flow<PagingData<PokemonEntity>> =
        repository.getPokemonStream().cachedIn(viewModelScope)

    fun toggleFavorite(pokemon: PokemonEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(pokemon.id, !pokemon.isFavorite)
        }
    }
}