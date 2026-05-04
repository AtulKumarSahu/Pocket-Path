package com.sahusuper.pocketpath.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val amount: Double,
    val category: String,
    val date: String,
    val type: String,
    val description: String? = null
)

enum class TransactionType {
    Income,
    Expense
}