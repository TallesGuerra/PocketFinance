package com.example.pocketfinance.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pocketfinance.data.local.entity.TransactionEntity
import com.example.pocketfinance.domain.usecase.DeleteTransactionUseCase
import com.example.pocketfinance.domain.usecase.GetTransactionsUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HistoryViewModel(
    private val getTransactionsUseCase: GetTransactionsUseCase,
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
) : ViewModel() {

    val transactions = getTransactionsUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch { deleteTransactionUseCase(transaction) }
    }
}

