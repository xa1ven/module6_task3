package com.example.task_3.domain.usecase

import com.example.task_3.domain.repository.AuthRepository

class LoginUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(username: String, password: String): Result<Unit> =
        repository.login(username, password)
}
