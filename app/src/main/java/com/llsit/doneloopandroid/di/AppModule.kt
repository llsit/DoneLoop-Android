package com.llsit.doneloopandroid.di

import com.llsit.doneloopandroid.core.util.NotificationHelper
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val utilModule = module {
    single { NotificationHelper(androidContext()) }
}

val appModule = dataModule + featureModule + utilModule
