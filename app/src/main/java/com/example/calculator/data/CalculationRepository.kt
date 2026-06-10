package com.example.calculator.data

import kotlinx.coroutines.flow.Flow

class CalculationRepository(private val calculationDao: CalculationDao) {
    val allHistory: Flow<List<CalculationRecord>> = calculationDao.getAllHistory()
    val favorites: Flow<List<CalculationRecord>> = calculationDao.getFavorites()

    suspend fun insert(record: CalculationRecord) {
        calculationDao.insertRecord(record)
    }

    suspend fun update(record: CalculationRecord) {
        calculationDao.updateRecord(record)
    }

    suspend fun deleteById(id: Int) {
        calculationDao.deleteRecordById(id)
    }

    suspend fun clearHistory() {
        calculationDao.clearAllHistory()
    }
}
