package com.llsit.doneloopandroid.di

import com.llsit.doneloopandroid.data.repository.InsightsDetailRepositoryImpl
import com.llsit.doneloopandroid.domain.repository.InsightsDetailRepository
import com.llsit.doneloopandroid.domain.usecase.ExportInsightsUseCase
import com.llsit.doneloopandroid.domain.usecase.GetHourlyDistributionUseCase
import com.llsit.doneloopandroid.domain.usecase.GetInsightsDetailUseCase
import com.llsit.doneloopandroid.domain.usecase.GetStreakUseCase
import com.llsit.doneloopandroid.features.insightsdetail.InsightsDetailViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val insightsDetailModule = module {

    single<InsightsDetailRepository> {
        InsightsDetailRepositoryImpl(
            usageRepo = get(),
            focusRepo = get(),
            limitsRepo = get(),
            insightsRepo = get()
        )
    }

    factory { GetInsightsDetailUseCase(get(), get()) }
    factory { GetHourlyDistributionUseCase(get()) }
    factory { GetStreakUseCase(get(), get()) }
    factory { ExportInsightsUseCase(get()) }

    viewModel {
        InsightsDetailViewModel(
            getInsightsDetailUseCase = get(),
            getHourlyDistributionUseCase = get(),
            getStreakUseCase = get(),
            exportInsightsUseCase = get(),
            getObservationsUseCase = get()
        )
    }
}