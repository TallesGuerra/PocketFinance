package com.example.pocketfinance.domain.usecase

import com.example.pocketfinance.data.local.entity.TransactionEntity
import com.example.pocketfinance.data.repository.TransactionRepository

class DeleteTransactionUseCase(private val repository: TransactionRepository) {
    suspend operator fun invoke(transaction: TransactionEntity) {
        repository.delete(transaction)
    }
}