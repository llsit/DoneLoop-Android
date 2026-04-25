package com.llsit.doneloopandroid.domain.usecase

import com.llsit.doneloopandroid.domain.model.PermissionsState
import com.llsit.doneloopandroid.domain.repository.PermissionRepository

class CheckPermissionsUseCase(
    private val repository: PermissionRepository
) {
    operator fun invoke(): PermissionsState =
        repository.getPermissionsState()
}