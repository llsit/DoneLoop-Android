package com.llsit.doneloopandroid.di

import com.llsit.doneloopandroid.data.repository.AppLimitDetailRepositoryImpl
import com.llsit.doneloopandroid.domain.repository.AppLimitDetailRepository
import com.llsit.doneloopandroid.domain.usecase.DeleteAppLimitUseCase
import com.llsit.doneloopandroid.domain.usecase.GetAppLimitDetailUseCase
import com.llsit.doneloopandroid.domain.usecase.GetAppWeeklyUsageUseCase
import com.llsit.doneloopandroid.domain.usecase.UpdateAppLimitUseCase
import com.llsit.doneloopandroid.features.applimit.AppLimitDetailViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appLimitDetailModule = module {

    single<AppLimitDetailRepository> {
        AppLimitDetailRepositoryImpl(
            limitsRepo = get(),
            usageRepo = get(),
            settingsRepo = get()
        )
    }

    factory { GetAppLimitDetailUseCase(get()) }
    factory { UpdateAppLimitUseCase(get()) }
    factory { DeleteAppLimitUseCase(get()) }
    factory { GetAppWeeklyUsageUseCase(get()) }

    viewModel { params ->
        AppLimitDetailViewModel(
            packageName = params.get(),
            getAppLimitDetailUseCase = get(),
            updateAppLimitUseCase = get(),
            deleteAppLimitUseCase = get()
        )
    }
}