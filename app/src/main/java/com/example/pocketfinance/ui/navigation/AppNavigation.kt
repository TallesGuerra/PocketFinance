package com.example.pocketfinance.ui.navigation


import com.example.pocketfinance.ui.onboarding.OnboardingScreen
import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.pocketfinance.data.local.entity.TransactionEntity
import com.example.pocketfinance.data.repository.TransactionRepository
import com.example.pocketfinance.ui.ViewModelFactory
import com.example.pocketfinance.ui.add_transaction.AddTransactionScreen
import com.example.pocketfinance.ui.add_transaction.AddTransactionViewModel
import com.example.pocketfinance.ui.history.HistoryScreen
import com.example.pocketfinance.ui.history.HistoryViewModel
import com.example.pocketfinance.ui.home.HomeScreen
import com.example.pocketfinance.ui.home.HomeViewModel

@Composable
fun AppNavigation(repository: TransactionRepository) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("pocket_finance_prefs", Context.MODE_PRIVATE) }
    val onboardingDone = remember { prefs.getBoolean("onboarding_done", false) }
    val startDestination = if (onboardingDone) "home" else "onboarding"


    val navController = rememberNavController()
    val factory = remember { ViewModelFactory(repository) }
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute in bottomNavRoutes

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            selected = navBackStackEntry?.destination?.hierarchy?.any { it.route == item.route } == true,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(paddingValues)
    ) {
        composable("onboarding") {
            OnboardingScreen(onFinish = {
                prefs.edit().putBoolean("onboarding_done", true).apply()
                navController.navigate("home") {
                    popUpTo("onboarding") { inclusive = true }
                }
            })
        }
        composable("home") {
            val viewModel: HomeViewModel = viewModel(factory = factory)
            HomeScreen(
                viewModel = viewModel,
                onNavigateToAdd = { navController.navigate("add_transaction") },
                onNavigateToHistory = { navController.navigate("history") }
            )
        }
        composable("add_transaction") {
            val viewModel: AddTransactionViewModel = viewModel(factory = factory)
            AddTransactionScreen(
                viewModel = viewModel,
                onTransactionAdded = { navController.popBackStack() }
            )
        }
        composable("history") {
            val viewModel: HistoryViewModel = viewModel(factory = factory)
            HistoryScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("perfil") {
            ProfilePlaceholder()
            }
        }
    }
}
    @Composable
    fun ProfilePlaceholder() {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("Perfil — em breve")
        }
    }

@Preview(showBackground = true)
@Composable
fun AppNavigationPreview() {
    val sampleTransactions = listOf(
        TransactionEntity(
            id = 1,
            title = "Salário",
            amount = 5000.0,
            type = "INCOME",
            category = "Trabalho",
            date = System.currentTimeMillis()
        ),
        TransactionEntity(
            id = 2,
            title = "Aluguel",
            amount = 1200.0,
            type = "EXPENSE",
            category = "Moradia",
            date = System.currentTimeMillis()
        )
    )
}
