package com.llsit.doneloopandroid.domain.usecase

import com.llsit.doneloopandroid.domain.model.AppLimitDetail
import com.llsit.doneloopandroid.domain.repository.AppLimitDetailRepository

class GetAppLimitDetailUseCase(
    private val repository: AppLimitDetailRepository
) {
    suspend operator fun invoke(packageName: String): AppLimitDetail? =
        repository.getAppLimitDetail(packageName)
}