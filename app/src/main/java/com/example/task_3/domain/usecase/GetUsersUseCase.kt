package com.example.task_3.domain.usecase

import com.example.task_3.domain.model.User
import com.example.task_3.domain.repository.AuthRepository

class GetUsersUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(): Result<List<User>> = repository.getUsers()
}
