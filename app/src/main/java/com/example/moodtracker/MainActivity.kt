package com.example.moodtracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.moodtracker.ui.MainScreen
import com.example.moodtracker.ui.MoodDetailsScreen
import com.example.moodtracker.ui.theme.MoodTrackerTheme
import com.example.moodtracker.viewmodel.MoodViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MoodTrackerTheme {
                // A surface container using the 'background' color from the theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val moodViewModel: MoodViewModel = viewModel()

                    NavHost(navController = navController, startDestination = "main") {
                        composable("main") {
                            MainScreen(navController, moodViewModel)
                        }
                        composable("details/{entryId}") { backStackEntry ->
                            val entryId = backStackEntry.arguments?.getString("entryId")
                            if (entryId != null) {
                                MoodDetailsScreen(navController, moodViewModel, entryId)
                            }
                        }
                    }
                }
            }
        }
    }
}
