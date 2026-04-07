package com.example.proyectomvvmkotlin2.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.example.proyectomvvmkotlin2.data.local.PokemonDao
import com.example.proyectomvvmkotlin2.data.local.PokemonEntity
import com.example.proyectomvvmkotlin2.data.paging.PokemonRemoteMediator
import com.example.proyectomvvmkotlin2.data.remote.PokeApi
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PokemonRepository @Inject constructor(
    private val api: PokeApi,
    private val dao: PokemonDao
){
    @OptIn(ExperimentalPagingApi::class)
    fun getPokemonStream(): Flow<PagingData<PokemonEntity>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                prefetchDistance = 3,
                enablePlaceholders = false
            ),
            remoteMediator = PokemonRemoteMediator(api, dao),
            pagingSourceFactory = { dao.getPagedPokemons() }
        ).flow
    }

    suspend fun toggleFavorite(id: Int, isFavorite: Boolean) {
        dao.updateFavoriteStatus(id, isFavorite)
    }

    fun getPokemonById(id: Int): Flow<PokemonEntity?> = dao.getPokemonById(id)
}