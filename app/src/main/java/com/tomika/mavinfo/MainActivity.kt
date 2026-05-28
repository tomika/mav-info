package com.tomika.mavinfo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.tomika.mavinfo.ui.main.MainScreen
import com.tomika.mavinfo.ui.main.MainViewModel
import com.tomika.mavinfo.ui.main.MainViewModelFactory
import com.tomika.mavinfo.ui.settings.SettingsScreen
import com.tomika.mavinfo.ui.settings.SettingsViewModel
import com.tomika.mavinfo.ui.settings.SettingsViewModelFactory
import com.tomika.mavinfo.ui.theme.MavInfoTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as MavInfoApplication
        setContent {
            MavInfoTheme {
                val navController = rememberSwipeDismissableNavController()
                SwipeDismissableNavHost(
                    navController = navController,
                    startDestination = "main"
                ) {
                    composable("main") {
                        val viewModel: MainViewModel = viewModel(
                            factory = MainViewModelFactory(app, app.networkModule)
                        )
                        MainScreen(
                            viewModel = viewModel,
                            onSettingsClick = { navController.navigate("settings") }
                        )
                    }
                    composable("settings") {
                        val viewModel: SettingsViewModel = viewModel(
                            factory = SettingsViewModelFactory(app, app.networkModule)
                        )
                        SettingsScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
