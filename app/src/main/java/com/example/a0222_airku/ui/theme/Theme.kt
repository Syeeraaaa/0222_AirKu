package com.example.a0222_airku.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

@Composable
fun AirKuTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = skemaWarnaAirKu(),
        typography = Typography,
        content = content,
    )
}