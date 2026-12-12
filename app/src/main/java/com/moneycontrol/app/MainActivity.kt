package com.moneycontrol.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.moneycontrol.app.notification.ReminderWorker
import com.moneycontrol.app.ui.screens.AddTransactionScreen
import com.moneycontrol.app.ui.screens.DashboardScreen
import com.moneycontrol.app.ui.screens.LendingScreen
import com.moneycontrol.app.ui.screens.TargetsScreen
import com.moneycontrol.app.ui.theme.MoneyControlTheme
import com.moneycontrol.app.viewmodel.MainViewModel
import com.moneycontrol.app.viewmodel.MainViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Schedule daily reminder checks
        ReminderWorker.schedule(this)

        setContent {
            MoneyControlTheme {
                RequestPermissions()
                val app = application as MoneyControlApp
                val viewModel: MainViewModel = viewModel(factory = MainViewModelFactory(app, app.repository))
                AppScaffold(viewModel)
            }
        }
    }
}

@Composable
private fun RequestPermissions() {
    val permissions = remember {
        mutableListOf(Manifest.permission.RECEIVE_SMS, Manifest.permission.READ_SMS).apply {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) add(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { }
    LaunchedEffect(Unit) { launcher.launch(permissions.toTypedArray()) }
}

private sealed class Screen(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Dashboard : Screen("dashboard", "Home", Icons.Default.Home)
    object Add : Screen("add", "Add", Icons.Default.Add)
    object Targets : Screen("targets", "Targets", Icons.Default.AccountBalance)
    object Lending : Screen("lending", "Give & Take", Icons.Default.People)
}

@Composable
private fun AppScaffold(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val items = listOf(Screen.Dashboard, Screen.Add, Screen.Targets, Screen.Lending)

    Scaffold(
        containerColor = com.moneycontrol.app.ui.theme.AppBackground,
        bottomBar = {
            NavigationBar(
                containerColor = com.moneycontrol.app.ui.theme.Surface1,
                contentColor = com.moneycontrol.app.ui.theme.TextOnDark
            ) {
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = backStackEntry?.destination?.route
                items.forEach { screen ->
                    NavigationBarItem(
                        selected = currentRoute == screen.route,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(screen.icon, contentDescription = screen.label) },
                        label = { Text(screen.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = com.moneycontrol.app.ui.theme.AppBackground,
                            selectedTextColor = com.moneycontrol.app.ui.theme.Mint,
                            indicatorColor = com.moneycontrol.app.ui.theme.Mint,
                            unselectedIconColor = com.moneycontrol.app.ui.theme.TextMuted,
                            unselectedTextColor = com.moneycontrol.app.ui.theme.TextMuted
                        )
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Dashboard.route) { DashboardScreen(viewModel) }
            composable(Screen.Add.route) {
                AddTransactionScreen(viewModel) {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Dashboard.route) { inclusive = true }
                    }
                }
            }
            composable(Screen.Targets.route) { TargetsScreen(viewModel) }
            composable(Screen.Lending.route) { LendingScreen(viewModel) }
        }
    }
}
