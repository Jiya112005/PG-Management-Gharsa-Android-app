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
import com.example.gharsa.manager.ManagerDashboardScreen
import com.example.gharsa.manager.ManagerViewModel
import com.example.gharsa.model.UserRole
import com.example.gharsa.resident.ResidentDashboardScreen
import com.example.gharsa.resident.ResidentViewModel
import com.example.gharsa.ui.screens.DashboardScreen
import com.example.gharsa.ui.screens.GuestWelcomeScreen
import com.example.gharsa.ui.screens.LoginScreen
import com.example.gharsa.ui.screens.MobileLoginScreen
import com.example.gharsa.ui.screens.ProfileScreen
import com.example.gharsa.ui.screens.RoomManagementScreen
import com.example.gharsa.ui.screens.SignUpScreen
import com.example.gharsa.ui.screens.TenantManagementScreen
import com.example.gharsa.ui.theme.GharSaTheme
import com.example.gharsa.viewmodel.AuthViewModel

enum class Screen {
    LOGIN, SIGN_UP, MOBILE_LOGIN, PROFILE, DASHBOARD, TENANT_MANAGEMENT, ROOM_MANAGEMENT, GUEST_WELCOME, RESIDENT_PORTAL, MANAGER_PORTAL, GUEST_ROOM_EXPLORATION
}

class MainActivity : ComponentActivity() {
    private val authViewModel: AuthViewModel by viewModels()
    private val managerViewModel: ManagerViewModel by viewModels()
    private val residentViewModel: ResidentViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GharSaTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    val backStack = remember { mutableStateListOf<Screen>(Screen.GUEST_WELCOME) }
                    val currentScreen = backStack.lastOrNull() ?: Screen.GUEST_WELCOME

                    fun navigateTo(screen: Screen) {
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
                        if (!backStack.contains(Screen.DASHBOARD) &&
                            !backStack.contains(Screen.RESIDENT_PORTAL) &&
                            !backStack.contains(Screen.MANAGER_PORTAL)
                        ) {
                            backStack.clear()
                            backStack.add(Screen.DASHBOARD)
                        }

                        when (currentScreen) {
                            Screen.PROFILE -> ProfileScreen(
                                viewModel = authViewModel,
                                onBack = { popBackStack() }
                            )
                            Screen.TENANT_MANAGEMENT -> {
                                if (authViewModel.userRole == UserRole.MANAGER) {
                                    TenantManagementScreen(
                                        viewModel = authViewModel,
                                        onBack = { popBackStack() }
                                    )
                                } else {
                                    authViewModel.showToast("Access Denied: Manager privileges required for Tenant Directory.")
                                    popBackStack()
                                }
                            }
                            Screen.ROOM_MANAGEMENT -> RoomManagementScreen(
                                viewModel = authViewModel,
                                onBack = { popBackStack() }
                            )
                            Screen.MANAGER_PORTAL -> ManagerDashboardScreen(
                                viewModel = managerViewModel
                            )
                            Screen.RESIDENT_PORTAL -> ResidentDashboardScreen(
                                viewModel = residentViewModel
                            )
                            else -> DashboardScreen(
                                viewModel = authViewModel,
                                onNavigateToProfile = { navigateTo(Screen.PROFILE) },
                                onNavigateToTenantManagement = { navigateTo(Screen.TENANT_MANAGEMENT) },
                                onNavigateToRoomManagement = { navigateTo(Screen.ROOM_MANAGEMENT) }
                            )
                        }
                    } else {
                        when (currentScreen) {
                            Screen.LOGIN -> LoginScreen(
                                viewModel = authViewModel,
                                onNavigateToSignUp = { navigateTo(Screen.SIGN_UP) },
                                onNavigateToMobileLogin = { navigateTo(Screen.MOBILE_LOGIN) }
                            )
                            Screen.SIGN_UP -> SignUpScreen(
                                viewModel = authViewModel,
                                onBackToLogin = { popBackStack() }
                            )
                            Screen.MOBILE_LOGIN -> MobileLoginScreen(
                                viewModel = authViewModel,
                                onBackToEmailLogin = { popBackStack() }
                            )
                            Screen.MANAGER_PORTAL -> ManagerDashboardScreen(
                                viewModel = managerViewModel
                            )
                            Screen.RESIDENT_PORTAL -> ResidentDashboardScreen(
                                viewModel = residentViewModel
                            )
                            Screen.GUEST_ROOM_EXPLORATION -> RoomManagementScreen(
                                viewModel = authViewModel,
                                onBack = { popBackStack() }
                            )
                            Screen.GUEST_WELCOME -> GuestWelcomeScreen(
                                viewModel = authViewModel,
                                onNavigateToLogin = { navigateTo(Screen.LOGIN) },
                                onNavigateToSignUp = { navigateTo(Screen.SIGN_UP) },
                                onNavigateToExploreRooms = { navigateTo(Screen.GUEST_ROOM_EXPLORATION) }
                            )
                            else -> GuestWelcomeScreen(
                                viewModel = authViewModel,
                                onNavigateToLogin = { navigateTo(Screen.LOGIN) },
                                onNavigateToSignUp = { navigateTo(Screen.SIGN_UP) },
                                onNavigateToExploreRooms = { navigateTo(Screen.GUEST_ROOM_EXPLORATION) }
                            )
                        }
                    }
                }
            }
        }
    }
}
