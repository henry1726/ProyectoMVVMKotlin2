package com.example.proyectomvvmkotlin2.ui.image

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.proyectomvvmkotlin2.R
import com.example.proyectomvvmkotlin2.databinding.FragmentGenerateImageBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class GenerateImageFragment : Fragment(){

    private val binding: FragmentGenerateImageBinding by lazy {
        FragmentGenerateImageBinding.inflate(layoutInflater)
    }
    // Variables de estado para alternar configuraciones
    private var isAlternateColor = false
    private var isAlternatePlaceholder = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupListeners()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return binding.root
    }

    private fun setupListeners() {
        // Generar la imagen evaluando la URL y el Nombre
        binding.btnGenerate.setOnClickListener {
            val url = binding.etUrl.text.toString().trim()
            val name = binding.etName.text.toString().trim()

            // Pasamos los datos a nuestro Custom View
            binding.avatarView.loadAvatar(url, name)
        }

        // Requisito 1.6: Definir background y color
        binding.btnChangeColor.setOnClickListener {
            isAlternateColor = !isAlternateColor
            if (isAlternateColor) {
                // Tema Azul
                binding.avatarView.setAvatarBackgroundColor(Color.parseColor("#E3F2FD"))
                binding.avatarView.setAvatarTextColor(Color.parseColor("#1976D2"))
            } else {
                // Tema Amarillo (Original del XML)
                binding.avatarView.setAvatarBackgroundColor(Color.parseColor("#FFF9C4"))
                binding.avatarView.setAvatarTextColor(Color.parseColor("#FBC02D"))
            }
            // Forzamos la recarga para que se note el cambio inmediatamente si hay iniciales
            binding.btnGenerate.performClick()
        }

        // Requisito 1.7: Definir placeholder
        binding.btnChangePlaceholder.setOnClickListener {
            isAlternatePlaceholder = !isAlternatePlaceholder
            if (isAlternatePlaceholder) {
                // Usa un icono diferente que tengas en tu proyecto (ej. ic_person)
                binding.avatarView.setAvatarPlaceholder(R.drawable.ic_error)
            } else {
                binding.avatarView.setAvatarPlaceholder(R.drawable.ic_placeholder)
            }
            binding.btnGenerate.performClick()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
    }
}