package com.sahusuper.pocketpath

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.sahusuper.pocketpath.navigation.AppNavigator
import com.sahusuper.pocketpath.ui.theme.PocketPathTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PocketPathTheme {
                AppNavigator()
            }
        }
    }
}
