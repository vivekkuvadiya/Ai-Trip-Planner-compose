package com.example.aitripplanner.data.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.example.aitripplanner.R
import com.example.aitripplanner.domain.auth.AuthRepository
import com.example.aitripplanner.utils.AuthResult
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class AuthRepositoryImpl(val appContext: Context) : AuthRepository {
    override val currentUser: Flow<FirebaseUser?>
        get() = callbackFlow {
            val listener = FirebaseAuth.AuthStateListener {
                trySend(it.currentUser)
            }
            FirebaseAuth.getInstance().addAuthStateListener(listener)
            awaitClose { FirebaseAuth.getInstance().removeAuthStateListener(listener) }
        }


    override suspend fun signUp(
        name: String,
        email: String,
        password: String
    ): Flow<AuthResult> = callbackFlow {
        FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                val id = it.user?.uid
                if (id != null) {
                    it.user?.updateProfile(
                        UserProfileChangeRequest.Builder().setDisplayName(name).build()
                    )
                    trySend(AuthResult.Success(id))
                } else trySend(AuthResult.Error("User Id is null"))
            }.addOnFailureListener {
                it.printStackTrace()
                trySend(AuthResult.Error(it.message))
            }
        awaitClose { }
    }

    override suspend fun signIn(email: String, password: String): Flow<AuthResult> = callbackFlow {
        FirebaseAuth.getInstance().signInWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                val id = it.user?.uid
                if (id != null) {
                    trySend(AuthResult.Success(id))
                } else {
                    trySend(AuthResult.Error("User Id is null"))
                }
            }.addOnFailureListener {
                it.printStackTrace()
                trySend(AuthResult.Error(it.message))
            }
        awaitClose { }
    }

    override fun googleSignUp(): Flow<AuthResult> = callbackFlow {
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(appContext.getString(R.string.default_web_client_id))
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        try {
            val credentialManager = CredentialManager.create(appContext)
            val result = credentialManager.getCredential(appContext, request)
            val credential = result.credential

            if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                try {
                    val googleIdTokenCredential =
                        GoogleIdTokenCredential.createFrom(credential.data)
                    val firebaseCredential =
                        GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
                    FirebaseAuth.getInstance().signInWithCredential(firebaseCredential).addOnSuccessListener {
                        val id = it.user?.uid
                        if (id != null) {
                            trySend(AuthResult.Success(id))
                        } else {
                            trySend(AuthResult.Error("User Id is null"))
                        }
                    }.addOnFailureListener {
                        it.printStackTrace()
                        trySend(AuthResult.Error(it.message))
                    }

                } catch (e: GoogleIdTokenParsingException) {
                    e.printStackTrace()
                    trySend(AuthResult.Error(e.message))
                }
            }else{
                trySend(AuthResult.Error("Invalid Credential"))
            }

        } catch (e: Exception) {
            e.printStackTrace()
            trySend(AuthResult.Error(e.message))
        }
        awaitClose()
    }

    override suspend fun signOut() {
        FirebaseAuth.getInstance().signOut()
    }

    override fun currentUser(): FirebaseUser? {
        return FirebaseAuth.getInstance().currentUser
    }
}