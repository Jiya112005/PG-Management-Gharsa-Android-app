package com.example.gharsa

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.gharsa.resident.ResidentDashboardScreen
import com.example.gharsa.resident.ResidentViewModel
import com.example.gharsa.ui.screens.GuestWelcomeScreen
import com.example.gharsa.ui.screens.LoginScreen
import com.example.gharsa.ui.screens.MobileLoginScreen
import com.example.gharsa.ui.screens.ProfileScreen
import com.example.gharsa.ui.screens.RoomManagementScreen
import com.example.gharsa.ui.screens.SignUpScreen
import com.example.gharsa.ui.theme.GharSaTheme
import com.example.gharsa.viewmodel.AuthViewModel

enum class ResidentScreen {
    LOGIN, SIGN_UP, MOBILE_LOGIN, PROFILE, RESIDENT_DASHBOARD, GUEST_WELCOME, GUEST_ROOM_EXPLORATION
}

class MainActivity : ComponentActivity() {
    private val authViewModel: AuthViewModel by viewModels()
    private val residentViewModel: ResidentViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GharSaTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    val backStack = remember { mutableStateListOf<ResidentScreen>(ResidentScreen.GUEST_WELCOME) }
                    val currentScreen = backStack.lastOrNull() ?: ResidentScreen.GUEST_WELCOME

                    fun navigateTo(screen: ResidentScreen) {
                        backStack.add(screen)
                    }

                    fun popBackStack() {
                        if (backStack.size > 1) {
                            backStack.removeAt(backStack.size - 1)
                        }
                    }

                    val context = LocalContext.current
                    androidx.activity.compose.BackHandler(enabled = true) {
                        if (backStack.size > 1) {
                            popBackStack()
                        } else {
                            (context as? android.app.Activity)?.finish()
                        }
                    }

                    if (authViewModel.isLoggedIn) {
                        if (!backStack.contains(ResidentScreen.RESIDENT_DASHBOARD)) {
                            backStack.clear()
                            backStack.add(ResidentScreen.RESIDENT_DASHBOARD)
                        }

                        LaunchedEffect(authViewModel.currentUserEmail) {
                            if (residentViewModel.currentUser == null && authViewModel.currentUserEmail.isNotBlank()) {
                                residentViewModel.setCurrentUser(authViewModel.currentUserEmail)
                            }
                        }

                        when (currentScreen) {
                            ResidentScreen.PROFILE -> ProfileScreen(
                                viewModel = authViewModel,
                                onBack = { popBackStack() }
                            )
                            else -> ResidentDashboardScreen(
                                viewModel = residentViewModel
                            )
                        }
                    } else {
                        when (currentScreen) {
                            ResidentScreen.LOGIN -> LoginScreen(
                                viewModel = authViewModel,
                                onNavigateToSignUp = { navigateTo(ResidentScreen.SIGN_UP) },
                                onNavigateToMobileLogin = { navigateTo(ResidentScreen.MOBILE_LOGIN) }
                            )
                            ResidentScreen.SIGN_UP -> SignUpScreen(
                                viewModel = authViewModel,
                                onBackToLogin = { popBackStack() }
                            )
                            ResidentScreen.MOBILE_LOGIN -> MobileLoginScreen(
                                viewModel = authViewModel,
                                onBackToEmailLogin = { popBackStack() }
                            )
                            ResidentScreen.GUEST_ROOM_EXPLORATION -> RoomManagementScreen(
                                viewModel = authViewModel,
                                onBack = { popBackStack() }
                            )
                            ResidentScreen.GUEST_WELCOME -> GuestWelcomeScreen(
                                viewModel = authViewModel,
                                onNavigateToLogin = { navigateTo(ResidentScreen.LOGIN) },
                                onNavigateToSignUp = { navigateTo(ResidentScreen.SIGN_UP) },
                                onNavigateToExploreRooms = { navigateTo(ResidentScreen.GUEST_ROOM_EXPLORATION) }
                            )
                            else -> GuestWelcomeScreen(
                                viewModel = authViewModel,
                                onNavigateToLogin = { navigateTo(ResidentScreen.LOGIN) },
                                onNavigateToSignUp = { navigateTo(ResidentScreen.SIGN_UP) },
                                onNavigateToExploreRooms = { navigateTo(ResidentScreen.GUEST_ROOM_EXPLORATION) }
                            )
                        }
                    }
                }
            }
        }
    }
}
