package com.example.proyectomvvmkotlin2.ui.locations

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.proyectomvvmkotlin2.data.local.LocationEntity
import com.example.proyectomvvmkotlin2.databinding.ItemLocationBinding
class LocationAdapter : ListAdapter<LocationEntity, LocationAdapter.LocationViewHolder>(DiffCallback){
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LocationViewHolder {
        val binding = ItemLocationBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return LocationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LocationViewHolder, position: Int) {
        val item = getItem(position)
        holder.bind(item)
    }

    class LocationViewHolder(private val binding: ItemLocationBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(location: LocationEntity) {
            binding.apply {
                // Formateamos las coordenadas para que se vean limpias
                tvCoordinates.text = "Lat: ${location.latitude}, Long: ${location.longitude}"
                tvDate.text = "Fecha: ${location.date}"
            }
        }
    }

    // DiffUtil para comparar elementos de forma eficiente
    companion object DiffCallback : DiffUtil.ItemCallback<LocationEntity>() {
        override fun areItemsTheSame(oldItem: LocationEntity, newItem: LocationEntity): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: LocationEntity, newItem: LocationEntity): Boolean {
            return oldItem == newItem
        }
    }
}