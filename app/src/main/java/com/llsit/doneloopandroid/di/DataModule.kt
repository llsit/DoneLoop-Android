package com.llsit.doneloopandroid.di

import android.app.AppOpsManager
import android.content.Context
import android.content.SharedPreferences
import com.llsit.doneloopandroid.data.local.AppDatabase
import com.llsit.doneloopandroid.data.repository.*
import com.llsit.doneloopandroid.domain.repository.*
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val databaseModule = module {
    single { AppDatabase.getInstance(androidContext()) }
    single { get<AppDatabase>().limitsDao() }
    single { get<AppDatabase>().focusSessionDao() }
}

val storageModule = module {
    single<SharedPreferences> {
        androidContext().getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    }
    single {
        androidContext().getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
    }
}

val repositoryModule = module {
    single<AppUsageRepository> { AppUsageRepositoryImpl(androidContext()) }
    single<LimitsRepository> { LimitsRepositoryImpl(get(), get()) }
    single<SettingsRepository> { SettingsRepositoryImpl(get(), androidContext()) }
    single<FocusRepository> { FocusRepositoryImpl(get()) }
    single<PermissionRepository> { 
        PermissionRepositoryImpl(androidContext(), get(), androidContext().packageName) 
    }
}

val dataModule = listOf(databaseModule, storageModule, repositoryModule)
