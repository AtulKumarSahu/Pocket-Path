package com.sahusuper.pocketpath.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Title
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.sahusuper.pocketpath.ui.components.CText
import com.sahusuper.pocketpath.ui.components.CategoryDropdown
import com.sahusuper.pocketpath.ui.components.SimpleTextField
import com.sahusuper.pocketpath.viewmodal.AddTransactionVM
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionSc(
    viewModel: AddTransactionVM = hiltViewModel(),
    onBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    
    var showDateTimePicker by remember { mutableStateOf(false) }
    var isDateStep by remember { mutableStateOf(true) }
    
    val datePickerState = rememberDatePickerState()
    val timePickerState = rememberTimePickerState()

    // --- Combined Date & Time Picker Dialog ---
    if (showDateTimePicker) {
        DatePickerDialog(
            onDismissRequest = { 
                showDateTimePicker = false
                isDateStep = true
            },
            confirmButton = {
                if (isDateStep) {
                    TextButton(onClick = { isDateStep = false }) {
                        CText(text = "Next", color = MaterialTheme.colorScheme.primary)
                    }
                } else {
                    TextButton(onClick = {
                        val calendar = Calendar.getInstance().apply {
                            timeInMillis = datePickerState.selectedDateMillis ?: System.currentTimeMillis()
                            set(Calendar.HOUR_OF_DAY, timePickerState.hour)
                            set(Calendar.MINUTE, timePickerState.minute)
                        }
                        val formattedDateTime = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(calendar.time)
                        viewModel.onDateChange(formattedDateTime)
                        showDateTimePicker = false
                        isDateStep = true
                    }) {
                        CText(text = "OK", color = MaterialTheme.colorScheme.primary)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { 
                    if (isDateStep) {
                        showDateTimePicker = false 
                    } else {
                        isDateStep = true
                    }
                }) {
                    CText(text = if (isDateStep) "Cancel" else "Back")
                }
            }
        ) {
            if (isDateStep) {
                DatePicker(state = datePickerState)
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CText(text = "Select Time", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(24.dp))
                    TimePicker(state = timePickerState)
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {

        // 🔝 Header
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.Default.ArrowBack, 
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }

            CText(
                text = "Add Transaction",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 🔁 Type Toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.surface)
        ) {
            ToggleButton(
                text = "Expense",
                selected = uiState.type == "Expense",
                color = Color.Red,
                icon = Icons.Rounded.ArrowDownward,
                onClick = { 
                    viewModel.onTypeChange("Expense")
                    viewModel.onCategoryChange("") 
                }
            )

            ToggleButton(
                text = "Income",
                selected = uiState.type == "Income",
                color = Color(0xFF2E7D32),
                icon = Icons.Rounded.ArrowUpward,
                onClick = { 
                    viewModel.onTypeChange("Income")
                    viewModel.onCategoryChange("") 
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Title Field with Leading Icon
        SimpleTextField(
            value = uiState.title,
            onValueChange = { viewModel.onTitleChange(it) },
            label = "Title",
            leadingIcon = {
                Icon(Icons.Filled.Title, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Amount Field with Leading Rupee Icon
        SimpleTextField(
            value = uiState.amount,
            onValueChange = { viewModel.onAmountChange(it) },
            label = "Amount",
            keyboardType = KeyboardType.Number,
            leadingIcon = {
                Icon(Icons.Default.CurrencyRupee, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 📂 Category Dropdown
        CategoryDropdown(
            selectedCategory = uiState.category,
            transactionType = uiState.type,
            onCategorySelected = { viewModel.onCategoryChange(it) }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 📅 Date & Time Picker Trigger
        OutlinedTextField(
            value = uiState.date.ifEmpty { "Select Date & Time" },
            onValueChange = {},
            readOnly = true,
            label = { Text("Date & Time") },
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showDateTimePicker = true },
            enabled = false, 
            colors = OutlinedTextFieldDefaults.colors(
                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                disabledBorderColor = MaterialTheme.colorScheme.outline,
                disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
            ),
            leadingIcon = {
                Icon(Icons.Default.DateRange, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            },
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.weight(1f))

        // 🚀 Button
        Button(
            onClick = {
                viewModel.saveTransaction()
                onBack()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),
            shape = RoundedCornerShape(30.dp),
            enabled = uiState.title.isNotBlank() && uiState.amount.isNotBlank() && uiState.category.isNotBlank() && uiState.date.isNotBlank()
        ) {
            Text("Add Transaction")
        }
    }
}



@Composable
fun RowScope.ToggleButton(
    text: String,
    selected: Boolean,
    color: Color,
    onClick: () -> Unit,
    icon: ImageVector,
) {
    Row(
        modifier = Modifier
            .weight(1f)
            .clickable { onClick() }
            .background(
                if (selected) color.copy(alpha = 0.15f) else Color.Transparent
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) color else Color.Gray,
            modifier = Modifier.size(24.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))

        CText(
            text = text,
            color = if (selected) color else Color.Gray,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium
        )
    }
}



