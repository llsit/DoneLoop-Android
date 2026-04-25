package com.llsit.doneloopandroid.domain.usecase

import com.llsit.doneloopandroid.domain.model.UpdateLimitRequest
import com.llsit.doneloopandroid.domain.repository.AppLimitDetailRepository

class UpdateAppLimitUseCase(
    private val repository: AppLimitDetailRepository
) {
    suspend operator fun invoke(request: UpdateLimitRequest) =
        repository.updateLimit(request)
}