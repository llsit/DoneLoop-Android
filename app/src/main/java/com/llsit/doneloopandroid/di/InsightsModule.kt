package com.llsit.doneloopandroid.di

import com.llsit.doneloopandroid.data.repository.InsightsRepositoryImpl
import com.llsit.doneloopandroid.domain.repository.InsightsRepository
import com.llsit.doneloopandroid.domain.usecase.GetAppBreakdownUseCase
import com.llsit.doneloopandroid.domain.usecase.GetObservationsUseCase
import com.llsit.doneloopandroid.domain.usecase.GetWeeklyInsightsUseCase
import com.llsit.doneloopandroid.features.insights.InsightsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val insightsModule = module {

    // Repository
    single<InsightsRepository> {
        InsightsRepositoryImpl(
            usageRepo = get(),
            focusRepo = get(),
            limitsRepo = get()
        )
    }

    // Use cases
    factory { GetWeeklyInsightsUseCase(get(), get()) }
    factory { GetAppBreakdownUseCase(get()) }
    factory { GetObservationsUseCase(get()) }

    // ViewModel
    viewModel {
        InsightsViewModel(
            getWeeklyInsightsUseCase = get(),
            getAppBreakdownUseCase = get(),
            getObservationsUseCase = get(),
            insightsRepository = get()
        )
    }
}