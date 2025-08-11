package com.example.aitripplanner.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aitripplanner.domain.auth.AuthRepository
import com.example.aitripplanner.utils.AuthResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SignInViewModel @Inject constructor(private val authRepository: AuthRepository) :
    ViewModel() {

    private val _uiState = MutableStateFlow(SignInState())
    val uiState = _uiState.asStateFlow()

    fun onAction(action: SignInAction) {
        when (action) {
            is SignInAction.SignIn -> {
                signIn(action.email, action.password)
            }

            SignInAction.DismissError -> {
                _uiState.update { it.copy(error = null) }
            }

            SignInAction.GoogleSignIn -> {
                googleSignIn()
            }
        }
    }

    fun signIn(email: String, password: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(isLoading = true) }
            authRepository.signIn(email, password).collect {
                when (it) {
                    is AuthResult.Success -> {
                        _uiState.update { it.copy(isLoading = false, error = null,isSuccessful = true) }
                    }

                    is AuthResult.Error -> {
                        _uiState.update { it.copy(isLoading = false, error = it.error) }
                    }
                }
            }
        }
    }

    fun googleSignIn() {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(isLoading = true) }
            authRepository.googleSignUp().collect {
                when(it){
                    is AuthResult.Success -> {
                        _uiState.update { it.copy(isLoading = false, error = null,isSuccessful = true) }
                    }
                    is AuthResult.Error -> {
                        _uiState.update { it.copy(isLoading = false, error = it.error) }
                    }
                }
            }
        }
    }

}

data class SignInState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccessful: Boolean = false
)

sealed interface SignInAction {
    data class SignIn(val email: String, val password: String) : SignInAction
    data object DismissError : SignInAction

    data object GoogleSignIn : SignInAction
}