package com.llsit.doneloopandroid.di

import com.llsit.doneloopandroid.data.repository.PermissionRepositoryImpl
import com.llsit.doneloopandroid.domain.repository.PermissionRepository
import com.llsit.doneloopandroid.domain.usecase.CheckPermissionsUseCase
import com.llsit.doneloopandroid.domain.usecase.RequestAccessibilityPermissionUseCase
import com.llsit.doneloopandroid.domain.usecase.RequestUsagePermissionUseCase
import com.llsit.doneloopandroid.features.permission.PermissionsViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val permissionsModule = module {

    single<PermissionRepository> {
        PermissionRepositoryImpl(context = androidContext())
    }

    factory { CheckPermissionsUseCase(get()) }
    factory { RequestUsagePermissionUseCase(get()) }
    factory { RequestAccessibilityPermissionUseCase(get()) }

    viewModel {
        PermissionsViewModel(
            checkPermissionsUseCase = get(),
            requestUsagePermissionUseCase = get(),
            requestAccessibilityPermissionUseCase = get()
        )
    }
}