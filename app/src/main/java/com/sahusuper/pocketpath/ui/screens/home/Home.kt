package com.sahusuper.pocketpath.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.sahusuper.pocketpath.ui.components.CText
import com.sahusuper.pocketpath.ui.components.TransactionItem
import com.sahusuper.pocketpath.ui.screens.home.components.BalanceCard
import com.sahusuper.pocketpath.ui.screens.home.components.ChartCard
import com.sahusuper.pocketpath.ui.screens.home.components.RecentTransactionsHeader
import com.sahusuper.pocketpath.ui.screens.home.components.SavingsCard
import com.sahusuper.pocketpath.viewmodal.TransactionVM

@Composable
fun HomeSc(
    modifier: Modifier = Modifier, 
    navController: NavController,
    viewModel: TransactionVM = hiltViewModel()
) {
    val homeUiState by viewModel.homeUiState.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { HeaderSection() }
            item { 
                BalanceCard(
                    balance = homeUiState.totalBalance,
                    income = homeUiState.totalIncome,
                    expense = homeUiState.totalExpense
                ) 
            }
            item { SavingsCard(navController = navController, currentBalance = homeUiState.totalBalance) }
            
            item { 
                ChartCard(
                    navController = navController, 
                    spendingData = homeUiState.weeklySpending 
                ) 
            }

            item {
                RecentTransactionsHeader(navController = navController)
            }
            
            items(homeUiState.recentTransactions) { transaction ->


                TransactionItem(
                    title = transaction.title,
                    subtitle = transaction.category,
                    amount = "${if (transaction.type == "Income") "+" else "-"} ₹${transaction.amount}",
                    amountColor = if (transaction.type == "Income") Color(0xFF00E676) else Color(0xFFFF5252)
                )
            }
            
            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }
}

@Composable
fun HeaderSection() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            CText(
                text = "Good Evening 👋",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
            CText(
                text = "Your Finance Overview",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )
        }
        Icon(
            Icons.Default.Notifications,
            contentDescription = "Notifications",
            tint = MaterialTheme.colorScheme.onBackground
        )
    }
}







