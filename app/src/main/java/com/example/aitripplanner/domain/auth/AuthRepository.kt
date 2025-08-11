package com.example.aitripplanner.domain.auth

import com.example.aitripplanner.utils.AuthResult
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

interface AuthRepository {

    val currentUser: Flow<FirebaseUser?>

    suspend fun signUp(name: String, email: String, password: String): Flow<AuthResult>

    suspend fun signIn(email: String, password: String): Flow<AuthResult>

    suspend fun signOut()

    fun currentUser(): FirebaseUser?

    fun googleSignUp(): Flow<AuthResult>

}