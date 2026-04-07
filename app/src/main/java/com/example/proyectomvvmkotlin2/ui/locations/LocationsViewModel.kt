package com.example.proyectomvvmkotlin2.ui.locations

import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import com.example.proyectomvvmkotlin2.data.local.LocationDao
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class LocationsViewModel @Inject constructor(
    private val dao: LocationDao
) : ViewModel(){
    val allLocations = dao.getAllLocations().asLiveData()
}