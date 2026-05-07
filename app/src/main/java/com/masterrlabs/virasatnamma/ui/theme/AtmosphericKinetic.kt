package com.masterrlabs.virasatnamma.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

@Composable
fun AtmosphericBackground(
    primaryColor: Color = Color(0xFF003566), // Standard Heritage Blue
    secondaryColor: Color = Color(0xFF000814) // Deep Navy
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(primaryColor, secondaryColor)
                )
            )
    )
}