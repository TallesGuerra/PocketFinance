package com.example.pocketfinance.ui.navigation


import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.edit
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.pocketfinance.data.repository.TransactionRepository
import com.example.pocketfinance.ui.ViewModelFactory
import com.example.pocketfinance.ui.add_transaction.AddTransactionScreen
import com.example.pocketfinance.ui.add_transaction.AddTransactionViewModel
import com.example.pocketfinance.ui.history.HistoryScreen
import com.example.pocketfinance.ui.history.HistoryViewModel
import com.example.pocketfinance.ui.home.HomeScreen
import com.example.pocketfinance.ui.home.HomeViewModel
import com.example.pocketfinance.ui.onboarding.OnboardingScreen

private const val PREFS_NAME = "pocket_finance_prefs"
private const val KEY_ONBOARDING_DONE = "onboarding_done"

@Composable
fun AppNavigation(repository: TransactionRepository) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) }
    val startDestination = remember {
        if (prefs.getBoolean(KEY_ONBOARDING_DONE, false)) Screen.Home.route
        else Screen.Onboarding.route
    }

    val navController = rememberNavController()
    val factory = remember { ViewModelFactory(repository) }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination  = navBackStackEntry?.destination
    val isOnTab = bottomNavItems.any { it.screen.route == currentDestination?.route }

    Scaffold(
        bottomBar = {
            if (isOnTab) {
                PocketBottomBar(navController = navController, currentDestination = currentDestination)
            }
        },
        floatingActionButton = {
            if (isOnTab) {
                FloatingActionButton(
                    onClick = { navController.navigate(Screen.AddTransaction.route) }
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Nova transação")
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            composable(Screen.Onboarding.route) {
                OnboardingScreen(onFinish = {
                    prefs.edit { putBoolean(KEY_ONBOARDING_DONE, true) }
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                })
            }

            // ---------- Abas ----------
            composable(Screen.Home.route) {
                val viewModel: HomeViewModel = viewModel(factory = factory)
                HomeScreen(
                    viewModel = viewModel,
                    onNavigateToAdd = { navController.navigate(Screen.AddTransaction.route) },
                    onNavigateToHistory = { navController.navigateToTab(Screen.History) }
                )
            }
            composable(Screen.History.route) {
                val viewModel: HistoryViewModel = viewModel(factory = factory)
                HistoryScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Statistics.route) {
                ComingSoonScreen(title = "Estatísticas")
            }
            composable(Screen.Profile.route) {
                ComingSoonScreen(title = "Perfil")
            }

            // ---------- Telas por cima das abas ----------
            composable(Screen.AddTransaction.route) {
                val viewModel: AddTransactionViewModel = viewModel(factory = factory)
                AddTransactionScreen(
                    viewModel = viewModel,
                    onTransactionAdded = { navController.popBackStack() }
                )
            }
            composable(
                route = Screen.TransactionDetail.route,
                arguments = listOf(
                    navArgument(Screen.ARG_TRANSACTION_ID) { type = NavType.IntType }
                )
            ) { backStackEntry ->
                val transactionId = backStackEntry.arguments?.getInt(Screen.ARG_TRANSACTION_ID) ?: 0
                ComingSoonScreen(title = "Detalhe da transação #$transactionId")
            }
        }
    }
}

@Composable
private fun PocketBottomBar(
    navController: NavHostController,
    currentDestination: NavDestination?
) {
    NavigationBar {
        bottomNavItems.forEach { item ->
            val selected = currentDestination?.hierarchy?.any { it.route == item.screen.route } == true
            NavigationBarItem(
                selected = selected,
                onClick = { navController.navigateToTab(item.screen) },
                icon = {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label
                    )
                },
                label = { Text(item.label) }
            )
        }
    }
}

private fun NavHostController.navigateToTab(screen: Screen) {
    navigate(screen.route) {
        popUpTo(Screen.Home.route) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
private fun ComingSoonScreen(title: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = "$title — em breve", style = MaterialTheme.typography.titleMedium)
    }
}

