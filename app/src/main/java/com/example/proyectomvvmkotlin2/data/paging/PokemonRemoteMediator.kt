package com.example.proyectomvvmkotlin2.data.paging

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import com.example.proyectomvvmkotlin2.data.local.PokemonDao
import com.example.proyectomvvmkotlin2.data.local.PokemonEntity
import com.example.proyectomvvmkotlin2.data.remote.PokeApi
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import retrofit2.HttpException
import java.io.IOException

@OptIn(ExperimentalPagingApi::class)
class PokemonRemoteMediator(
    private val api: PokeApi,
    private val dao: PokemonDao
) : RemoteMediator<Int, PokemonEntity>() {

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, PokemonEntity>
    ): MediatorResult {
        return try {
            val offset = when (loadType) {
                LoadType.REFRESH -> 0
                LoadType.PREPEND -> return MediatorResult.Success(endOfPaginationReached = true)
                LoadType.APPEND -> {
                    val count = dao.getPokemonCount()
                    // Si ya tenemos datos, el offset es el total actual en la DB
                    if (count == 0) return MediatorResult.Success(endOfPaginationReached = false)
                    count
                }
            }

            // 1. Pedimos la lista principal
            val response = api.getPokemonList(offset = offset, limit = state.config.pageSize)
            val results = response.results

            // 2. Pedimos los detalles CONCURRENTEMENTE (muy rápido)
            val pokemonEntities = coroutineScope {
                results.map { item ->
                    async {
                        val id = item.url.trimEnd('/').substringAfterLast("/").toInt()
                        val detail = api.getPokemonDetail(id)

                        PokemonEntity(
                            id = detail.id,
                            name = detail.name,
                            imageUrl = detail.sprites.front_default,
                            height = detail.height,
                            weight = detail.weight,
                            types = detail.types.joinToString(", ") { it.type.name },
                            isFavorite = false
                        )
                    }
                }.awaitAll()
            }

            // 4. PERSISTENCIA
            if (pokemonEntities.isNotEmpty()) {
                dao.insertAll(pokemonEntities)
            }

            // 5. SEÑAL DE FIN (Crucial para evitar el ciclo)
            // Se termina si la API no devuelve más resultados o si el 'next' es nulo
            val endOfPaginationReached = results.isEmpty() || response.next == null

            MediatorResult.Success(endOfPaginationReached = endOfPaginationReached)
        } catch (e: IOException) {
            // Error de conexión: Si hay datos en Room, Paging los mostrará igual
            MediatorResult.Error(e)
        } catch (e: HttpException) {
            // Error del servidor (4xx o 5xx)
            MediatorResult.Error(e)
        }
    }
}