package com.llsit.doneloopandroid

import android.app.Application
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.llsit.doneloopandroid.core.service.LimitCheckWorker
import com.llsit.doneloopandroid.core.util.NotificationHelper
import com.llsit.doneloopandroid.di.appModule
import org.koin.android.ext.android.get
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import java.util.concurrent.TimeUnit

class MainApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger()
            androidContext(this@MainApplication)
            modules(appModule)
        }

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "limit_check",
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<LimitCheckWorker>(15, TimeUnit.MINUTES).build(),
        )

        get<NotificationHelper>().createChannels()
    }
}