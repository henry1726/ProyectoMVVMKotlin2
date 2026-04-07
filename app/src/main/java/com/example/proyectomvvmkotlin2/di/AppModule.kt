package com.example.proyectomvvmkotlin2.di

import android.content.Context
import androidx.room.Room
import com.example.proyectomvvmkotlin2.data.local.LocationDao
import com.example.proyectomvvmkotlin2.data.local.PokemonDao
import com.example.proyectomvvmkotlin2.data.local.PokemonDatabase
import com.example.proyectomvvmkotlin2.data.remote.PokeApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun providePokemonDatabase(@ApplicationContext context: Context): PokemonDatabase {
        return Room.databaseBuilder(
            context,
            PokemonDatabase::class.java,
            "pokemon_db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    fun providePokemonDao(db: PokemonDatabase): PokemonDao = db.pokemonDao()

    @Provides
    fun provideLocationDao(db: PokemonDatabase): LocationDao = db.locationDao()

    @Provides
    @Singleton
    fun providePokeApi(): PokeApi {
        return Retrofit.Builder()
            .baseUrl("https://pokeapi.co/api/v2/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PokeApi::class.java)
    }
}