package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.configureAppCheck
import com.example.ui.navigation.CuisineNavHost
import com.example.ui.state.AiChefViewModel
import com.example.ui.state.CuisineViewModel
import com.example.ui.theme.CuisineTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent BEFORE any UI, ViewModels, or Firebase calls
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )

        val container = (application as CuisineApplication).container

        setContent {
            CuisineTheme {
                val cuisineViewModel: CuisineViewModel = viewModel(
                    factory = CuisineViewModel.Factory(
                        recipeRepository = container.recipeRepository,
                        prefsRepository = container.userPrefsRepository
                    )
                )
                val aiChefViewModel: AiChefViewModel = viewModel(
                    factory = AiChefViewModel.Factory(
                        aiChefRepository = container.aiChefRepository,
                        prefsRepository = container.userPrefsRepository
                    )
                )
                CuisineNavHost(
                    cuisineViewModel = cuisineViewModel,
                    aiChefViewModel = aiChefViewModel
                )
            }
        }
    }
}
