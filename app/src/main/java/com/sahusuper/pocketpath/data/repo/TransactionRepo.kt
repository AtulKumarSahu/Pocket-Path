package com.sahusuper.pocketpath.data.repo

import com.sahusuper.pocketpath.data.local.TransactionDao
import com.sahusuper.pocketpath.data.local.TransactionEntity

class TransactionRepo (val dao: TransactionDao){

    suspend fun insertTransaction(transaction: TransactionEntity){
        dao.insertTransaction(transaction)
    }

    suspend fun deleteTransaction(transaction: TransactionEntity){
        dao.deleteTransaction(transaction)
    }

    fun getAllTransactions() = dao.getAllTransactions()

    fun getTransactionsByDate(date: String) = dao.getTransactionsByDate(date)

    fun getTransactionsByCategory(category: String) = dao.getTransactionsByCategory(category)



}