package com.sahusuper.pocketpath.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sahusuper.pocketpath.ui.screens.AddTransactionSc
import com.sahusuper.pocketpath.ui.screens.GoalSc
import com.sahusuper.pocketpath.ui.screens.InsightsSc
import com.sahusuper.pocketpath.ui.screens.home.HomeSc
import com.sahusuper.pocketpath.ui.screens.TransactionSc
import kotlinx.serialization.Serializable

@Composable
fun AppNavigator() {


    val navController = rememberNavController()
    val currentRoute = navController
        .currentBackStackEntryAsState().value?.destination?.route


    Scaffold(
        modifier = Modifier.fillMaxSize(),
        floatingActionButton = {
            if (currentRoute == Routes.Home::class.qualifiedName) {
                FloatingActionButton(
                    onClick = { navController.navigate(Routes.AddTransaction) },
                    containerColor = Color(0xFF1976D2)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add")

                }
            }

        }
    ) { padding ->

        NavHost(
            navController = navController,
            startDestination = Routes.Home,
            modifier = Modifier.padding(padding)
        ) {

            composable<Routes.Home> {
                HomeSc(navController = navController)
            }

            composable<Routes.Goal> {
                GoalSc()
            }

            composable<Routes.Insights> {
                InsightsSc()
            }

            composable<Routes.Transaction> {

                TransactionSc()
            }

            composable<Routes.AddTransaction> {

                AddTransactionSc(
                    onBack = { navController.popBackStack() })

            }
        }
    }
}


sealed interface Routes{
    @Serializable
    data object Home: Routes
    @Serializable
    data object Transaction: Routes

    @Serializable
    data object  AddTransaction : Routes
    @Serializable
    data object Insights : Routes
    @Serializable
    data object Goal : Routes


}
