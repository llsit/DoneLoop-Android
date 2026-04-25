package com.llsit.doneloopandroid.domain.usecase

import com.llsit.doneloopandroid.domain.repository.AppLimitDetailRepository

class DeleteAppLimitUseCase(
    private val repository: AppLimitDetailRepository
) {
    suspend operator fun invoke(packageName: String) =
        repository.deleteLimit(packageName)
}