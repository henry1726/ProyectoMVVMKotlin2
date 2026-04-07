package com.example.proyectomvvmkotlin2.ui.download

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.paging.LoadState
import com.example.proyectomvvmkotlin2.R
import com.example.proyectomvvmkotlin2.databinding.FragmentDownloadPokemonBinding
import com.example.proyectomvvmkotlin2.ui.download.detailPokemon.PokemonDetailFragment
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class DownloadPokemonFragment : Fragment(){
    private val binding: FragmentDownloadPokemonBinding by lazy {
        FragmentDownloadPokemonBinding.inflate(layoutInflater)
    }

    private val viewModel: DownloadViewModel by viewModels()
    private lateinit var pokemonAdapter: PokemonAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        initObservers()
        setupListeners()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return binding.root
    }

    private fun setupRecyclerView() {
        pokemonAdapter = PokemonAdapter(
            onPokemonClick = { pokemon ->
                Toast.makeText(requireContext(), "Clic en: ${pokemon.name}", Toast.LENGTH_SHORT).show()
                val detailFragment = PokemonDetailFragment()
                val args = Bundle().apply {
                    putInt("pokemon_id", pokemon.id)
                }
                detailFragment.arguments = args
                parentFragmentManager.beginTransaction()
                    .setCustomAnimations(
                        android.R.anim.fade_in,
                        android.R.anim.fade_out,
                        android.R.anim.fade_in,
                        android.R.anim.fade_out
                    ) // Opcional: añade una transición suave
                    .replace(R.id.fragment_container, detailFragment) // IMPORTANTE: Cambia 'R.id.nav_host_fragment' por el ID del contenedor de tu Activity
                    .addToBackStack(null) // Permite que el usuario regrese a la lista con el botón "Atrás"
                    .commit()
            }
        )

        binding.rvPokemons.adapter = pokemonAdapter

        pokemonAdapter.addLoadStateListener { loadState ->
            binding.progressBar.isVisible = loadState.source.refresh is LoadState.Loading && pokemonAdapter.itemCount == 0
        }
    }

    private fun initObservers() {
        // Usamos repeatOnLifecycle para recolectar de forma segura según el ciclo de vida
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.pokemonPagingFlow.collectLatest { pagingData ->
                    pokemonAdapter.submitData(pagingData)
                }
            }
        }

        // Observar estados de carga (Loading, Error, etc.)
        viewLifecycleOwner.lifecycleScope.launch {
            pokemonAdapter.loadStateFlow.collectLatest { loadStates ->
                // Mostrar ProgressBar si está cargando la primera página y no hay datos
                binding.progressBar.isVisible = loadStates.refresh is LoadState.Loading && pokemonAdapter.itemCount == 0

                // Manejo de errores globales
                val errorState = loadStates.source.append as? LoadState.Error
                    ?: loadStates.source.prepend as? LoadState.Error
                    ?: loadStates.append as? LoadState.Error
                    ?: loadStates.prepend as? LoadState.Error

                errorState?.let {
                    Toast.makeText(requireContext(), "Error: ${it.error.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun setupListeners() {
        // Si tienes un SwipeRefreshLayout podrías agregarlo aquí
        /*
        binding.swipeRefresh.setOnRefreshListener {
            pokemonAdapter.refresh()
            binding.swipeRefresh.isRefreshing = false
        }
        */
    }

    override fun onDestroyView() {
        super.onDestroyView()
    }
}