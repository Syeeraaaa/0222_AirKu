package com.example.a0222_airku.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.colorResource
import com.example.a0222_airku.R

@Composable
fun skemaWarnaAirKu(): ColorScheme = lightColorScheme(
    primary = colorResource(R.color.biru_utama),
    onPrimary = colorResource(R.color.putih),
    primaryContainer = colorResource(R.color.biru_muda),
    onPrimaryContainer = colorResource(R.color.biru_gelap),
    secondary = colorResource(R.color.toska),
    onSecondary = colorResource(R.color.putih),
    background = colorResource(R.color.latar),
    onBackground = colorResource(R.color.teks_utama),
    surface = colorResource(R.color.putih),
    onSurface = colorResource(R.color.teks_utama),
    surfaceVariant = colorResource(R.color.latar_kartu),
    onSurfaceVariant = colorResource(R.color.teks_sekunder),
    error = colorResource(R.color.merah_error),
    onError = colorResource(R.color.putih),
    outline = colorResource(R.color.abu_garis),
)