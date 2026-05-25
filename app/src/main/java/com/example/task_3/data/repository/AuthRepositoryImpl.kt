package com.example.task_3.data.repository

import com.example.task_3.data.local.TokenDataStore
import com.example.task_3.data.remote.api.AuthApiService
import com.example.task_3.domain.model.User
import com.example.task_3.domain.repository.AuthRepository
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ResponseException
import java.net.UnknownHostException
import java.nio.channels.UnresolvedAddressException

class AuthRepositoryImpl(
    private val api: AuthApiService,
    private val tokenDataStore: TokenDataStore
) : AuthRepository {

    override suspend fun login(username: String, password: String): Result<Unit> {
        return try {
            val response = api.login(username, password)
            tokenDataStore.saveToken(response.token)
            Result.success(Unit)
        } catch (e: ResponseException) {
            Result.failure(Exception("Неверные данные"))
        } catch (e: HttpRequestTimeoutException) {
            Result.failure(Exception("Нет соединения"))
        } catch (e: UnresolvedAddressException) {
            Result.failure(Exception("Нет соединения"))
        } catch (e: UnknownHostException) {
            Result.failure(Exception("Нет соединения"))
        } catch (e: Exception) {
            Result.failure(Exception("Ошибка: ${e.message}"))
        }
    }

    override suspend fun getUsers(): Result<List<User>> {
        return try {
            val token = tokenDataStore.getToken()
                ?: return Result.failure(Exception("Не авторизован"))
            val response = api.getUsers(token)
            Result.success(response.users.map { it.toUser() })
        } catch (e: ResponseException) {
            Result.failure(Exception("Ошибка сервера: ${e.response.status.value}"))
        } catch (e: HttpRequestTimeoutException) {
            Result.failure(Exception("Нет соединения"))
        } catch (e: UnresolvedAddressException) {
            Result.failure(Exception("Нет соединения"))
        } catch (e: UnknownHostException) {
            Result.failure(Exception("Нет соединения"))
        } catch (e: Exception) {
            Result.failure(Exception("Ошибка: ${e.message}"))
        }
    }

    override suspend fun getUserById(id: Int): Result<User> {
        return try {
            val token = tokenDataStore.getToken()
                ?: return Result.failure(Exception("Не авторизован"))
            val dto = api.getUserById(id, token)
            Result.success(dto.toUser())
        } catch (e: ResponseException) {
            Result.failure(Exception("Ошибка сервера: ${e.response.status.value}"))
        } catch (e: HttpRequestTimeoutException) {
            Result.failure(Exception("Нет соединения"))
        } catch (e: UnresolvedAddressException) {
            Result.failure(Exception("Нет соединения"))
        } catch (e: UnknownHostException) {
            Result.failure(Exception("Нет соединения"))
        } catch (e: Exception) {
            Result.failure(Exception("Ошибка: ${e.message}"))
        }
    }

    override suspend fun getToken(): String? = tokenDataStore.getToken()

    override suspend fun clearToken() = tokenDataStore.clearToken()
}
