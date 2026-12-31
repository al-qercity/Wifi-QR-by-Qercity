package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.MainScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.WifiQrTheme
import com.example.viewmodel.WifiQrViewModel

private const val ROUTE_MAIN = "main"
private const val ROUTE_SETTINGS = "settings"
private const val TRANSITION_DURATION_MS = 300

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WifiQrApp()
        }
    }
}

@Composable
fun WifiQrApp(
    viewModel: WifiQrViewModel = viewModel(),
) {
    val accentColor by viewModel.accentColor.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()

    WifiQrTheme(accentColor = accentColor) {
        // Opaque dark root guarantees zero flicker or blank frame during horizontal slide transitions.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBackground),
        ) {
            NavHost(
                navController = navController,
                startDestination = ROUTE_MAIN,
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianBackground),
                enterTransition = {
                    slideInHorizontally(
                        animationSpec = tween(
                            durationMillis = TRANSITION_DURATION_MS,
                            easing = FastOutSlowInEasing,
                        ),
                        initialOffsetX = { fullWidth -> fullWidth },
                    )
                },
                exitTransition = {
                    slideOutHorizontally(
                        animationSpec = tween(
                            durationMillis = TRANSITION_DURATION_MS,
                            easing = FastOutSlowInEasing,
                        ),
                        targetOffsetX = { fullWidth -> -fullWidth },
                    )
                },
                popEnterTransition = {
                    slideInHorizontally(
                        animationSpec = tween(
                            durationMillis = TRANSITION_DURATION_MS,
                            easing = FastOutSlowInEasing,
                        ),
                        initialOffsetX = { fullWidth -> -fullWidth },
                    )
                },
                popExitTransition = {
                    slideOutHorizontally(
                        animationSpec = tween(
                            durationMillis = TRANSITION_DURATION_MS,
                            easing = FastOutSlowInEasing,
                        ),
                        targetOffsetX = { fullWidth -> fullWidth },
                    )
                },
            ) {
                composable(route = ROUTE_MAIN) {
                    MainScreen(
                        uiState = uiState,
                        onSsidChanged = viewModel::onSsidChanged,
                        onPasswordChanged = viewModel::onPasswordChanged,
                        onTogglePasswordVisibility = viewModel::onTogglePasswordVisibility,
                        onSecurityTypeSelected = viewModel::onSecurityTypeSelected,
                        onHiddenChanged = viewModel::onHiddenChanged,
                        onCreateQr = viewModel::createQrCode,
                        onOpenSettings = {
                            if (navController.currentDestination?.route == ROUTE_MAIN) {
                                navController.navigate(ROUTE_SETTINGS) {
                                    launchSingleTop = true
                                }
                            }
                        },
                    )
                }

                composable(route = ROUTE_SETTINGS) {
                    SettingsScreen(
                        accentColor = accentColor,
                        onApplyAccentColor = viewModel::applyAccentColor,
                        onResetToDefault = viewModel::resetAccentColor,
                        onNavigateBack = {
                            navController.popBackStack()
                        },
                    )
                }
            }
        }
    }
}
