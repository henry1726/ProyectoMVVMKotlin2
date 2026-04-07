package com.example.proyectomvvmkotlin2.ui.download.detailPokemon

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.proyectomvvmkotlin2.R
import com.example.proyectomvvmkotlin2.data.local.PokemonEntity
import com.example.proyectomvvmkotlin2.databinding.FragmentPokemonDetailBinding
import com.google.android.material.chip.Chip
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class PokemonDetailFragment : Fragment(){

    private val binding: FragmentPokemonDetailBinding by lazy {
        FragmentPokemonDetailBinding.inflate(layoutInflater)
    }
    private val viewModel: PokemonDetailViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val pokemonId = arguments?.getInt("pokemon_id") ?: return
        viewModel.setPokemonId(pokemonId)

        setupObservers()
        setupListeners()

    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return binding.root
    }

    private fun setupObservers() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.pokemon.collect { pokemon ->
                    pokemon?.let { bindUi(it) }
                }
            }
        }
    }

    private fun bindUi(pokemon: PokemonEntity) {
        with(binding) {
            tvDetailName.text = pokemon.name
            tvDetailId.text = "#${String.format("%03d", pokemon.id)}"
            tvHeight.text = "${pokemon.height / 10.0} m"
            tvWeight.text = "${pokemon.weight / 10.0} kg"

            detailImage.loadAvatar(pokemon.imageUrl, pokemon.name)

            // Favoritos
            val icon = if (pokemon.isFavorite) R.drawable.ic_favorite_filled else R.drawable.ic_favorite_border
            fabFavorite.setImageResource(icon)

            // Tipos (Chips)
            chipGroupTypes.removeAllViews()
            pokemon.types.split(",").forEach { type ->
                val chip = Chip(requireContext()).apply {
                    text = type.trim().uppercase()
                    isClickable = false
                }
                chipGroupTypes.addView(chip)
            }
        }
    }

    private fun setupListeners() {
        binding.fabFavorite.setOnClickListener {
            viewModel.toggleFavorite()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
    }

}