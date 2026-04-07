package com.example.proyectomvvmkotlin2.ui.locations

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.proyectomvvmkotlin2.databinding.FragmentLocationsBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LocationsFragment : Fragment(){
    private val binding: FragmentLocationsBinding by lazy {
        FragmentLocationsBinding.inflate(layoutInflater)
    }
    private val viewModel: LocationsViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(/* view = */ view, /* savedInstanceState = */ savedInstanceState)

        val adapter = LocationAdapter()
        binding.rvLocations.adapter = adapter

        viewModel.allLocations.observe(viewLifecycleOwner) { locations ->
            adapter.submitList(locations)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return binding.root
    }
}