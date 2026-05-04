package com.sahusuper.pocketpath.viewmodal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sahusuper.pocketpath.data.local.TransactionEntity
import com.sahusuper.pocketpath.data.repo.TransactionRepo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddTransactionVM @Inject constructor(
    private val repo: TransactionRepo
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddTransactionUiState())
    val uiState: StateFlow<AddTransactionUiState> = _uiState.asStateFlow()

    fun onTitleChange(title: String) {
        _uiState.update { it.copy(title = title) }
    }

    fun onAmountChange(amount: String) {
        if (amount.isEmpty() || amount.toDoubleOrNull() != null || amount == ".") {
            _uiState.update { it.copy(amount = amount) }
        }
    }

    fun onCategoryChange(category: String) {
        _uiState.update { it.copy(category = category) }
    }

    fun onDateChange(date: String) {
        _uiState.update { it.copy(date = date) }
    }

    fun onTypeChange(type: String) {
        _uiState.update { it.copy(type = type) }
    }

    fun onDescriptionChange(description: String) {
        _uiState.update { it.copy(description = description) }
    }


    fun saveTransaction() {
        val currentState = _uiState.value
        val amountValue = currentState.amount.toDoubleOrNull() ?: 0.0
        if (currentState.title.isBlank() || amountValue <= 0.0) return

        viewModelScope.launch {
            repo.insertTransaction(
                TransactionEntity(
                    title = currentState.title,
                    amount = amountValue,
                    category = currentState.category,
                    date = currentState.date,
                    type = currentState.type
                )
            )
            _uiState.update { AddTransactionUiState() }
        }
    }
}

data class AddTransactionUiState(
    val title: String = "",
    val amount: String = "",
    val category: String = "",
    val date: String = "",
    val type: String = "Expense",
    val description: String? = null,
    val isError: Boolean = false
)
