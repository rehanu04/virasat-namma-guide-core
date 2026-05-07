package com.masterrlabs.virasatnamma

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.masterrlabs.virasatnamma.ui.navigation.VirasatNavGraph
import com.masterrlabs.virasatnamma.ui.theme.VirasatTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Single-Activity entry point for Virasat-Namma Guide.
 * Hosts the Compose NavHost. @AndroidEntryPoint enables Hilt injection.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VirasatTheme {
                val navController = rememberNavController()
                VirasatNavGraph(navController = navController)
            }
        }
    }
}