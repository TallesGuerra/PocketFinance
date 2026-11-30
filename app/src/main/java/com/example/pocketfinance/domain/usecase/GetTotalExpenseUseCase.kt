package com.example.pocketfinance.domain.usecase

import com.example.pocketfinance.data.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow

class GetTotalExpenseUseCase(private val repository: TransactionRepository) {
    operator fun invoke(): Flow<Double> = repository.getTotalExpense()
}
