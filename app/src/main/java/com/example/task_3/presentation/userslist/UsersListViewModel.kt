package com.example.task_3.presentation.userslist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.task_3.App
import com.example.task_3.domain.model.User
import com.example.task_3.domain.usecase.GetUsersUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class UsersListUiState {
    object Loading : UsersListUiState()
    data class Success(val users: List<User>) : UsersListUiState()
    data class Error(val message: String) : UsersListUiState()
}

class UsersListViewModel(
    private val getUsersUseCase: GetUsersUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<UsersListUiState>(UsersListUiState.Loading)
    val uiState: StateFlow<UsersListUiState> = _uiState

    init {
        loadUsers()
    }

    fun loadUsers() {
        viewModelScope.launch {
            _uiState.value = UsersListUiState.Loading
            val result = getUsersUseCase()
            _uiState.value = if (result.isSuccess) {
                UsersListUiState.Success(result.getOrThrow())
            } else {
                UsersListUiState.Error(result.exceptionOrNull()?.message ?: "Неизвестная ошибка")
            }
        }
    }

    companion object {
        fun factory(): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!! as App
                UsersListViewModel(GetUsersUseCase(app.repository))
            }
        }
    }
}
