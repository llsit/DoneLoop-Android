package com.llsit.doneloopandroid.di

import com.llsit.doneloopandroid.data.repository.AppLimitDetailRepositoryImpl
import com.llsit.doneloopandroid.data.repository.InsightsDetailRepositoryImpl
import com.llsit.doneloopandroid.data.repository.InsightsRepositoryImpl
import com.llsit.doneloopandroid.domain.repository.AppLimitDetailRepository
import com.llsit.doneloopandroid.domain.repository.InsightsDetailRepository
import com.llsit.doneloopandroid.domain.repository.InsightsRepository
import com.llsit.doneloopandroid.domain.usecase.*
import com.llsit.doneloopandroid.features.applimit.AppLimitDetailViewModel
import com.llsit.doneloopandroid.features.dashboard.DashboardViewModel
import com.llsit.doneloopandroid.features.focus.FocusViewModel
import com.llsit.doneloopandroid.features.focusactive.FocusActiveViewModel
import com.llsit.doneloopandroid.features.focushistory.FocusHistoryViewModel
import com.llsit.doneloopandroid.features.insights.InsightsViewModel
import com.llsit.doneloopandroid.features.insightsdetail.InsightsDetailViewModel
import com.llsit.doneloopandroid.features.limits.LimitsViewModel
import com.llsit.doneloopandroid.features.main.MainViewModel
import com.llsit.doneloopandroid.features.onboarding.OnboardingViewModel
import com.llsit.doneloopandroid.features.permission.PermissionsViewModel
import com.llsit.doneloopandroid.features.setting.SettingsViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val mainModule = module {
    viewModelOf(::MainViewModel)
}

val dashboardModule = module {
    viewModel { DashboardViewModel(get(), get()) }
}

val insightsModule = module {
    single<InsightsRepository> { InsightsRepositoryImpl(get(), get(), get()) }
    factory { GetWeeklyInsightsUseCase(get(), get()) }
    factory { GetAppBreakdownUseCase(get()) }
    factory { GetObservationsUseCase() }
    viewModel { InsightsViewModel(get(), get(), get(), get()) }
}

val insightsDetailModule = module {
    single<InsightsDetailRepository> { InsightsDetailRepositoryImpl(get(), get(), get()) }
    factory { GetInsightsDetailUseCase(get(), get()) }
    factory { GetHourlyDistributionUseCase(get()) }
    factory { GetStreakUseCase(get(), get()) }
    factory { ExportInsightsUseCase(get()) }
    viewModel { InsightsDetailViewModel(get(), get(), get(), get(), get()) }
}

val appLimitDetailModule = module {
    single<AppLimitDetailRepository> { AppLimitDetailRepositoryImpl(get(), get(), get()) }
    factory { GetAppLimitDetailUseCase(get()) }
    factory { UpdateAppLimitUseCase(get()) }
    factory { DeleteAppLimitUseCase(get()) }
    factory { GetAppWeeklyUsageUseCase(get()) }
    viewModel { params -> AppLimitDetailViewModel(params.get(), get(), get(), get()) }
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

val permissionsModule = module {
    factory { CheckPermissionsUseCase(get()) }
    factory { RequestUsagePermissionUseCase(get()) }
    factory { RequestAccessibilityPermissionUseCase(get()) }
    viewModel { PermissionsViewModel(get(), get(), get()) }
}

val featureModule = listOf(
    mainModule,
    dashboardModule,
    insightsModule,
    insightsDetailModule,
    appLimitDetailModule,
    limitsModule,
    onboardingModule,
    focusModule,
    settingModule,
    permissionsModule
)
