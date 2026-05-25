package com.example.task_3.domain.repository

import com.example.task_3.domain.model.User

interface AuthRepository {
    suspend fun login(username: String, password: String): Result<Unit>
    suspend fun getUsers(): Result<List<User>>
    suspend fun getUserById(id: Int): Result<User>
    suspend fun getToken(): String?
    suspend fun clearToken()
}
