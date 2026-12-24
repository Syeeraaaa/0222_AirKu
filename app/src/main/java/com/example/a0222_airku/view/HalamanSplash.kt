package com.example.a0222_airku.view

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0222_airku.R
import com.example.a0222_airku.uicontroller.viewmodel.PenyediaViewModel
import com.example.a0222_airku.uicontroller.viewmodel.SplashViewModel
import com.example.a0222_airku.uicontroller.viewmodel.StatusSplash

@Composable
fun HalamanSplash(
    keLogin: () -> Unit,
    keBeranda: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SplashViewModel = viewModel(factory = PenyediaViewModel.Factory),
) {
    val status = viewModel.status

    LaunchedEffect(status) {
        when (status) {
            is StatusSplash.KeLogin -> keLogin()
            is StatusSplash.KeBeranda -> keBeranda(status.role)
            else -> Unit
        }
    }

    when (status) {
        is StatusSplash.GagalJaringan -> LayarGagal(pesan = null, onCobaLagi = viewModel::periksa, modifier = modifier)
        else -> LayarMemuat(modifier = modifier, teks = stringResource(R.string.splash_memeriksa))
    }
}