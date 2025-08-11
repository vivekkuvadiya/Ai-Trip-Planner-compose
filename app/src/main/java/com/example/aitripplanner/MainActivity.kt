package com.example.aitripplanner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.aitripplanner.presentation.HomeScreen
import com.example.aitripplanner.presentation.SplashScreen
import com.example.aitripplanner.presentation.SplashViewModel
import com.example.aitripplanner.presentation.auth.SignInScreen
import com.example.aitripplanner.presentation.auth.SignInViewModel
import com.example.aitripplanner.presentation.auth.SignUpScreen
import com.example.aitripplanner.presentation.auth.SignUpViewModel
import com.example.aitripplanner.ui.theme.AiTripPlannerTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.serialization.Serializable

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AiTripPlannerTheme {
                val navController = rememberNavController()
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = Splash,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable<SignUp> {
                            val viewModel = hiltViewModel<SignUpViewModel>()
                            val state by viewModel.uiState.collectAsStateWithLifecycle()
                            SignUpScreen(
                                uiState = state,
                                onAction = viewModel::onAction,
                                navigateToHome = {
                                    navController.navigate(Home){
                                        popUpTo(SignUp){
                                            inclusive = true
                                        }
                                    }
                                })

                        }

                        composable<SignIn> {
                            val viewModel = hiltViewModel<SignInViewModel>()
                            val state by viewModel.uiState.collectAsStateWithLifecycle()
                            SignInScreen(
                                uiState = state,
                                onAction = viewModel::onAction,
                                navigateToHome = {
                                    navController.navigate(Home){
                                        popUpTo(SignIn){
                                            inclusive = true
                                        }

                                    }
                                }
                            )
                        }

                        composable<Home> {
                            HomeScreen()
                        }

                        composable<Splash> {
                            val viewModel = hiltViewModel<SplashViewModel>()
                            val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()
                            LaunchedEffect(isLoggedIn) {
                                isLoggedIn?.let {
                                    if (it){
                                        navController.navigate(Home){
                                            popUpTo(Splash){
                                                inclusive = true
                                            }
                                        }
                                    }else{
                                        navController.navigate(SignIn){
                                            popUpTo(Splash){
                                                inclusive = true
                                            }
                                        }
                                    }
                                }
                            }

                            SplashScreen()

                        }
                    }
                }
            }
        }
    }
}

@Serializable
data object SignUp

@Serializable
data object SignIn

@Serializable
data object Home

@Serializable
data object Splash

@Serializable
data object Users