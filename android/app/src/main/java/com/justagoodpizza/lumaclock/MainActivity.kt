package com.justagoodpizza.lumaclock

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.justagoodpizza.lumaclock.ui.WeatherViewModel
import com.justagoodpizza.lumaclock.ui.screens.MainScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            val weather: WeatherViewModel = viewModel()
            MainScreen(weather = weather)
        }
    }
}