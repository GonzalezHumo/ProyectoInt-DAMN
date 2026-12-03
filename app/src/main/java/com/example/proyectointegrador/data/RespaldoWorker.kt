package com.example.proyectointegrador.data

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

// Respaldo automático una vez al día con WorkManager (práctica 16), sin que nadie lo haga a mano (RNF07)
class RespaldoWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = try {
        RespaldoRepository(applicationContext).crearRespaldo()
        Result.success()
    } catch (e: Exception) {
        Result.retry()
    }

    companion object {
        // KEEP: si ya estaba programado no se vuelve a crear cada vez que se abre la app
        fun programar(context: Context) {
            val solicitud = PeriodicWorkRequestBuilder<RespaldoWorker>(1, TimeUnit.DAYS).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "respaldo_diario",
                ExistingPeriodicWorkPolicy.KEEP,
                solicitud
            )
        }
    }
}
