package com.example.task_3.data.remote.api

import com.example.task_3.data.remote.dto.LoginRequestDto
import com.example.task_3.data.remote.dto.LoginResponseDto
import com.example.task_3.data.remote.dto.UserDto
import com.example.task_3.data.remote.dto.UsersResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import android.util.Log
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class AuthApiService {

    private val baseUrl = "https://dummyjson.com"

    private val client = HttpClient(Android) {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
        install(Logging) {
            logger = object : Logger {
                override fun log(message: String) {
                    Log.d("Ktor", message)
                }
            }
            level = LogLevel.INFO
        }
        install(HttpTimeout) {
            requestTimeoutMillis = 15000
            connectTimeoutMillis = 15000
            socketTimeoutMillis = 15000
        }
    }

    suspend fun login(username: String, password: String): LoginResponseDto {
        return client.post("$baseUrl/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(LoginRequestDto(username, password))
        }.body()
    }

    suspend fun getUsers(token: String): UsersResponseDto {
        return client.get("$baseUrl/users") {
            header("Authorization", "Bearer $token")
        }.body()
    }

    suspend fun getUserById(id: Int, token: String): UserDto {
        return client.get("$baseUrl/users/$id") {
            header("Authorization", "Bearer $token")
        }.body()
    }
}
