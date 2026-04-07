package com.example.proyectomvvmkotlin2.worker

import android.annotation.SuppressLint
import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.example.proyectomvvmkotlin2.data.local.LocationDao
import com.example.proyectomvvmkotlin2.data.local.LocationEntity
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

@HiltWorker
class LocationWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val dao: LocationDao
) : CoroutineWorker(context, params){
    @SuppressLint("MissingPermission")
    override suspend fun doWork(): Result {
        return try {
            val fusedLocationClient = LocationServices.getFusedLocationProviderClient(applicationContext)

            // Obtenemos la última ubicación conocida de forma asíncrona
            val location = fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                null
            ).await()

            location.let {
                val date = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(Date())

                // Usamos los nuevos campos Double del Entity
                val newLocation = LocationEntity(
                    latitude = it.latitude,
                    longitude = it.longitude,
                    date = date
                )

                dao.insertLocation(newLocation)
            }

            // Programar la siguiente ejecución en 30 segundos
            val nextWork = OneTimeWorkRequestBuilder<LocationWorker>()
                .setInitialDelay(30, TimeUnit.SECONDS)
                .build()

            WorkManager.getInstance(applicationContext).enqueueUniqueWork(
                "location_tracking",
                ExistingWorkPolicy.REPLACE, // Reemplaza para evitar colas infinitas
                nextWork
            )

            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}