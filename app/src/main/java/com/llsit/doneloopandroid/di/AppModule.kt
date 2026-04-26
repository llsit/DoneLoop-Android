package com.llsit.doneloopandroid.di

import android.app.AppOpsManager
import android.content.Context
import android.content.SharedPreferences
import com.llsit.doneloopandroid.core.util.NotificationHelper
import com.llsit.doneloopandroid.data.local.AppDatabase
import com.llsit.doneloopandroid.data.repository.AppUsageRepositoryImpl
import com.llsit.doneloopandroid.data.repository.FocusRepositoryImpl
import com.llsit.doneloopandroid.data.repository.LimitsRepositoryImpl
import com.llsit.doneloopandroid.data.repository.PermissionRepositoryImpl
import com.llsit.doneloopandroid.data.repository.SettingsRepositoryImpl
import com.llsit.doneloopandroid.domain.repository.AppUsageRepository
import com.llsit.doneloopandroid.domain.repository.FocusRepository
import com.llsit.doneloopandroid.domain.repository.LimitsRepository
import com.llsit.doneloopandroid.domain.repository.PermissionRepository
import com.llsit.doneloopandroid.domain.repository.SettingsRepository
import com.llsit.doneloopandroid.features.focus.FocusViewModel
import com.llsit.doneloopandroid.features.focusactive.FocusActiveViewModel
import com.llsit.doneloopandroid.features.focushistory.FocusHistoryViewModel
import com.llsit.doneloopandroid.features.limits.LimitsViewModel
import com.llsit.doneloopandroid.features.main.MainViewModel
import com.llsit.doneloopandroid.features.onboarding.OnboardingViewModel
import com.llsit.doneloopandroid.features.setting.SettingsViewModel
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

val networkModule = module {
    single {
        HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    single {
        OkHttpClient.Builder()
            .addInterceptor(get<HttpLoggingInterceptor>())
            .build()
    }

    single {
        Retrofit.Builder()
            .baseUrl("https://api.example.com/")
            .client(get())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}

val databaseModule = module {
    // Database
    single { AppDatabase.getInstance(androidContext()) }

    // DAOs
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
    single { NotificationHelper(androidContext()) }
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

val viewModelModule = module {
    viewModelOf(::MainViewModel)
}

val limitsModule = module {
    viewModel { LimitsViewModel(get(), get()) }
}

val onboardingModule = module {
    viewModel { OnboardingViewModel(get(), get(), androidContext().packageName) }
}

val focusModule = module {
    viewModel { FocusViewModel(get(), get(), get()) }
    viewModel { params ->
        FocusActiveViewModel(
            sessionId = params.get(),
            durationMinutes = params.get(),
            focusRepo = get()
        )
    }
    viewModel { FocusHistoryViewModel(get()) }
}

val settingModule = module {
    viewModel { SettingsViewModel(get()) }
}

val appModule =
    listOf(
        networkModule,
        repositoryModule,
        viewModelModule,
        databaseModule,
        storageModule,
        limitsModule,
        dashboardModule,
        onboardingModule,
        focusModule,
        settingModule,
        insightsModule,
        permissionsModule,
        appLimitDetailModule,
        insightsDetailModule
    )
