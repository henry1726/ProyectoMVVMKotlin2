package com.example.proyectomvvmkotlin2

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class Application : Application(), Configuration.Provider {
    // Inyectamos la fábrica de Workers de Hilt
    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    // Configuramos WorkManager para que use la fábrica de Hilt
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

}