package com.example.aitripplanner.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aitripplanner.domain.auth.AuthRepository
import com.example.aitripplanner.utils.AuthResult
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class SignUpViewModel @Inject constructor(private val authRepository: AuthRepository) :
    ViewModel() {

    private val _uiState = MutableStateFlow(SignUpState())
    val uiState = _uiState.asStateFlow()

    fun onAction(action: SignUpAction) {
        when (action) {
            is SignUpAction.SignUp -> {
                signUp(action.name, action.email, action.password)
            }

            SignUpAction.DismissError -> {
                _uiState.update { it.copy(error = null) }
            }
        }
    }

    fun signUp(name: String, email: String, password: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(isLoading = true) }
            authRepository.signUp(name, email, password).collect {
                when (it) {
                    is AuthResult.Success -> {
                        _uiState.update { it.copy(isLoading = false, error = null,  isSuccessful = true) }
                    }

                    is AuthResult.Error -> {
                        _uiState.update { it.copy(isLoading = false, error = it.error) }
                    }
                }
            }
        }
    }

}

data class SignUpState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccessful: Boolean = false
)

sealed interface SignUpAction {
    data class SignUp(val name: String, val email: String, val password: String) : SignUpAction
    object DismissError : SignUpAction
}