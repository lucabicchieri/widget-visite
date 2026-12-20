package com.lucabicchieri.widgetvisite

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import java.time.LocalDate
import java.util.concurrent.TimeUnit

/** Scarica i dati da Cloudflare e ridisegna il widget. */
class RefreshWorker(context: Context, params: WorkerParameters) : Worker(context, params) {

    override fun doWork(): Result {
        val store = Store(applicationContext)
        if (!store.configured) {
            VisiteWidget.render(applicationContext)
            return Result.success()
        }
        return try {
            val s1 = Cloudflare.fetchToday(store.token, store.account, store.site1)
            val s2 = Cloudflare.fetchToday(store.token, store.account, store.site2)
            store.saveStats("stats1", s1)
            store.saveStats("stats2", s2)
            store.updatedAt = System.currentTimeMillis()
            store.updatedDay = LocalDate.now().toString()
            store.lastError = ""
            VisiteWidget.render(applicationContext)
            Result.success()
        } catch (e: Exception) {
            store.lastError = e.message ?: "errore"
            VisiteWidget.render(applicationContext)
            Result.success()
        }
    }

    companion object {
        private val NET = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()

        fun schedule(context: Context) {
            val req = PeriodicWorkRequestBuilder<RefreshWorker>(30, TimeUnit.MINUTES)
                .setConstraints(NET)
                .build()
            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork("refresh_periodic", ExistingPeriodicWorkPolicy.KEEP, req)
        }

        fun refreshNow(context: Context) {
            val req = OneTimeWorkRequestBuilder<RefreshWorker>().setConstraints(NET).build()
            WorkManager.getInstance(context)
                .enqueueUniqueWork("refresh_now", ExistingWorkPolicy.REPLACE, req)
        }
    }
}
