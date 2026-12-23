package com.example.pocketfinance


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.pocketfinance.ui.navigation.AppNavigation
import com.example.pocketfinance.ui.theme.PocketFinanceTheme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PocketFinanceTheme {
                val app = application as FinancasApp
                AppNavigation(repository = app.repository)
                }
            }
        }
    }




