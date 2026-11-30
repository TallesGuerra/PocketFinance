package com.example.pocketfinance

import android.app.Application

import com.example.pocketfinance.data.AppDatabase
import com.example.pocketfinance.data.repository.TransactionRepository

class FinancasApp : Application() {

    val database by lazy { AppDatabase.getInstance(this) }
    val repository by lazy { TransactionRepository(database.transactionDao()) }
}