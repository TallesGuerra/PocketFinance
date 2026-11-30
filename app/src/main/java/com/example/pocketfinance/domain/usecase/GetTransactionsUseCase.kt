package com.example.pocketfinance.domain.usecase

import com.example.pocketfinance.data.repository.TransactionRepository

class GetTransactionsUseCase(private val repository: TransactionRepository) {
    operator fun invoke() = repository.getAllTransactions()
}