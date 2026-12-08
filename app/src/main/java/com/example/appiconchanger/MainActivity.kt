package com.example.appiconchanger

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.appiconchanger.ui.MainRoute
import com.example.appiconchanger.ui.MainViewModel
import com.example.appiconchanger.ui.theme.AppIconChangerTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels { MainViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            AppIconChangerTheme {
                MainRoute(viewModel)
            }
        }
    }
}
