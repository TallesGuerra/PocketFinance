package com.example.pocketfinance.ui


import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.pocketfinance.data.repository.TransactionRepository
import com.example.pocketfinance.domain.usecase.AddTransactionUseCase
import com.example.pocketfinance.domain.usecase.DeleteTransactionUseCase
import com.example.pocketfinance.domain.usecase.GetBalanceUseCase
import com.example.pocketfinance.domain.usecase.GetTotalExpenseUseCase
import com.example.pocketfinance.domain.usecase.GetTotalIncomeUseCase
import com.example.pocketfinance.domain.usecase.GetTransactionsUseCase
import com.example.pocketfinance.ui.add_transaction.AddTransactionViewModel
import com.example.pocketfinance.ui.history.HistoryViewModel
import com.example.pocketfinance.ui.home.HomeViewModel
import kotlin.jvm.java

class ViewModelFactory(
    private val repository: TransactionRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(HomeViewModel::class.java) -> HomeViewModel(
                getTransactionsUseCase = GetTransactionsUseCase(repository),
                deleteTransactionUseCase = DeleteTransactionUseCase(repository),
                getBalanceUseCase = GetBalanceUseCase(repository),
                getTotalIncomeUseCase = GetTotalIncomeUseCase(repository),
                getTotalExpenseUseCase = GetTotalExpenseUseCase(repository),
            )
            modelClass.isAssignableFrom(AddTransactionViewModel::class.java) -> AddTransactionViewModel(
                addTransactionUseCase = AddTransactionUseCase(repository)
            )
            modelClass.isAssignableFrom(HistoryViewModel::class.java) -> HistoryViewModel(
                getTransactionsUseCase = GetTransactionsUseCase(repository),
                deleteTransactionUseCase = DeleteTransactionUseCase(repository),
            )
            else -> throw IllegalArgumentException("ViewModel não encontrado")
        } as T
    }
}