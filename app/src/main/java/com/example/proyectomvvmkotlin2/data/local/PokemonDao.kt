package com.example.proyectomvvmkotlin2.data.local

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PokemonDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(pokemons: List<PokemonEntity>)

    @Query("SELECT * FROM pokemons ORDER BY id ASC")
    fun getPagedPokemons(): PagingSource<Int, PokemonEntity>

    @Query("UPDATE pokemons SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavoriteStatus(id: Int, isFavorite: Boolean)

    @Query("DELETE FROM pokemons")
    suspend fun clearAll()

    @Query("SELECT COUNT(id) FROM pokemons") // Cambia pokemon_table por el nombre de tu tabla
    suspend fun getPokemonCount(): Int

    @Query("SELECT * FROM pokemons WHERE id = :id")
    fun getPokemonById(id: Int): Flow<PokemonEntity?>
}