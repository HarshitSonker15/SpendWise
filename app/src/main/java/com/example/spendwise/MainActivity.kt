package com.example.spendwise

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.spendwise.navigation.BottomNavBar
import com.example.spendwise.navigation.Screen
import com.example.spendwise.ui.screens.*
import com.example.spendwise.ui.theme.SpendWiseTheme
import com.example.spendwise.ui.theme.ThemeManager
import com.example.spendwise.ui.theme.LocalThemeManager
import com.example.spendwise.viewmodel.*
import androidx.compose.runtime.CompositionLocalProvider

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val themeManager = remember { ThemeManager() }
            CompositionLocalProvider(LocalThemeManager provides themeManager) {
                SpendWiseTheme(darkTheme = themeManager.isDarkMode) {
                    SpendWiseApp()
                }
            }
        }
    }
}

@Composable
fun SpendWiseApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Hide bottom bar on add/edit screen
    val showBottomBar = currentRoute != Screen.AddEditTransaction.route

    Scaffold(
        bottomBar = {
            BottomNavBar(
                navController = navController,
                visible = showBottomBar
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route
            ) {
                composable(Screen.Home.route) {
                    val homeViewModel: HomeViewModel = viewModel()
                    HomeScreen(
                        viewModel = homeViewModel,
                        onViewAllTransactions = {
                            navController.navigate(Screen.Transactions.route) {
                                popUpTo(Screen.Home.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onTransactionClick = { id ->
                            navController.navigate(Screen.AddEditTransaction.createRoute(id))
                        }
                    )
                }

                composable(Screen.Transactions.route) {
                    val transactionViewModel: TransactionViewModel = viewModel()
                    TransactionListScreen(
                        viewModel = transactionViewModel,
                        onAddTransaction = {
                            navController.navigate(Screen.AddEditTransaction.createRoute())
                        },
                        onEditTransaction = { id ->
                            navController.navigate(Screen.AddEditTransaction.createRoute(id))
                        }
                    )
                }

                composable(
                    route = Screen.AddEditTransaction.route,
                    arguments = listOf(
                        navArgument("transactionId") {
                            type = NavType.LongType
                            defaultValue = -1L
                        }
                    )
                ) { backStackEntry ->
                    val transactionId = backStackEntry.arguments?.getLong("transactionId") ?: -1L
                    val transactionViewModel: TransactionViewModel = viewModel()
                    AddEditTransactionScreen(
                        viewModel = transactionViewModel,
                        transactionId = if (transactionId > 0) transactionId else null,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable(Screen.Insights.route) {
                    val insightsViewModel: InsightsViewModel = viewModel()
                    InsightsScreen(viewModel = insightsViewModel)
                }

                composable(Screen.Goals.route) {
                    val goalViewModel: GoalViewModel = viewModel()
                    GoalScreen(viewModel = goalViewModel)
                }
            }
        }
    }
}