package com.example.proyectomvvmkotlin2.ui.download

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.proyectomvvmkotlin2.R
import com.example.proyectomvvmkotlin2.data.local.PokemonEntity
import com.example.proyectomvvmkotlin2.databinding.ItemPokemonBinding

class PokemonAdapter(
    private val onPokemonClick: (PokemonEntity) -> Unit
) : PagingDataAdapter<PokemonEntity, PokemonAdapter.PokemonViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PokemonViewHolder {
        val binding = ItemPokemonBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PokemonViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PokemonViewHolder, position: Int) {
        val item = getItem(position)
        if (item != null) {
            holder.bind(item)
        }
    }

    inner class PokemonViewHolder(private val binding: ItemPokemonBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(pokemon: PokemonEntity) {
            binding.tvPokemonName.text = pokemon.name

            // Usamos tu componente personalizado
            binding.avatarPokemon.loadAvatar(url = pokemon.imageUrl, name = pokemon.name)

            // Clicks
            binding.root.setOnClickListener { onPokemonClick(pokemon) }
        }
    }

    object DiffCallback : DiffUtil.ItemCallback<PokemonEntity>() {
        override fun areItemsTheSame(old: PokemonEntity, new: PokemonEntity) = old.id == new.id
        override fun areContentsTheSame(old: PokemonEntity, new: PokemonEntity) = old == new
    }
}