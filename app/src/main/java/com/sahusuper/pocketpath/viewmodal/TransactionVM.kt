package com.sahusuper.pocketpath.viewmodal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sahusuper.pocketpath.data.local.TransactionEntity
import com.sahusuper.pocketpath.data.repo.TransactionRepo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class TransactionVM @Inject constructor(
    private val repo: TransactionRepo
): ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedFilter = MutableStateFlow("All")
    val selectedFilter = _selectedFilter.asStateFlow()

    val transactions: StateFlow<List<TransactionEntity>> = combine(
        repo.getAllTransactions(),
        _searchQuery,
        _selectedFilter
    ) { allTransactions, query, filter ->
        allTransactions
            .filter { transaction ->
                val matchesSearch = transaction.title.contains(query, ignoreCase = true) ||
                        transaction.category.contains(query, ignoreCase = true)
                
                val matchesFilter = when (filter) {
                    "Income" -> transaction.type.equals("Income", ignoreCase = true)
                    "Expense" -> transaction.type.equals("Expense", ignoreCase = true)
                    else -> true
                }
                
                matchesSearch && matchesFilter
            }
            .sortedByDescending { it.id } 
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Data for Home Screen (Summary, Recent Items & Weekly Chart)
    val homeUiState: StateFlow<HomeUiState> = repo.getAllTransactions().map { list ->
        val totalIncome = list.filter { it.type.equals("Income", ignoreCase = true) }.sumOf { it.amount }
        val totalExpense = list.filter { it.type.equals("Expense", ignoreCase = true) }.sumOf { it.amount }
        
        // Weekly Data Calculation
        val weeklySpending = calculateWeeklySpending(list)
        
        HomeUiState(
            totalBalance = totalIncome - totalExpense,
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            recentTransactions = list.sortedByDescending { it.id }.take(5),
            weeklySpending = weeklySpending
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )

    // Insights State
    val insightsState: StateFlow<InsightsState> = repo.getAllTransactions().map { list ->
        val expenses = list.filter { it.type.equals("Expense", ignoreCase = true) }
        val categoryData = expenses.groupBy { it.category }
            .mapValues { entry -> entry.value.sumOf { it.amount } }
            .toList()
            .sortedByDescending { it.second }
        
        val totalExpense = expenses.sumOf { it.amount }
        
        InsightsState(
            categorySpending = categoryData.map { (cat, amount) ->
                CategorySpending(
                    category = cat,
                    amount = amount,
                    percentage = if (totalExpense > 0) (amount / totalExpense).toFloat() else 0f
                )
            },
            totalExpense = totalExpense
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = InsightsState()
    )

    private fun calculateWeeklySpending(transactions: List<TransactionEntity>): List<Double> {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val calendar = Calendar.getInstance()
        val expensesPerDay = mutableListOf<Double>()

        // Get spending for each of the last 7 days
        for (i in 6 downTo 0) {
            val tempCal = Calendar.getInstance()
            tempCal.add(Calendar.DAY_OF_YEAR, -i)
            val dateStr = dateFormat.format(tempCal.time)

            val dayTotal = transactions.filter {
                it.type.equals("Expense", ignoreCase = true) && 
                it.date.startsWith(dateStr) 
            }.sumOf { it.amount }
            
            expensesPerDay.add(dayTotal)
        }
        return expensesPerDay
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onFilterChange(filter: String) {
        _selectedFilter.value = filter
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repo.deleteTransaction(transaction)
        }
    }
}

data class HomeUiState(
    val totalBalance: Double = 0.0,
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val recentTransactions: List<TransactionEntity> = emptyList(),
    val weeklySpending: List<Double> = listOf(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0)
)

data class InsightsState(
    val categorySpending: List<CategorySpending> = emptyList(),
    val totalExpense: Double = 0.0
)

data class CategorySpending(
    val category: String,
    val amount: Double,
    val percentage: Float
)
