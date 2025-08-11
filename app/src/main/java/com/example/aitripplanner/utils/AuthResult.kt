package com.example.aitripplanner.utils

sealed class AuthResult{
    data class Success(val id: String): AuthResult()
    data class Error(val errorMessage: String?= null): AuthResult()

}