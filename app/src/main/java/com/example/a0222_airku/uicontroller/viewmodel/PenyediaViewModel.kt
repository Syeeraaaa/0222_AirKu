package com.example.a0222_airku.uicontroller.viewmodel

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.a0222_airku.AirKuApp


object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer { SplashViewModel(aplikasiAirKu().container.repositoryAirKu) }
        initializer { LoginViewModel(aplikasiAirKu().container.repositoryAirKu) }
        initializer { RegisterViewModel(aplikasiAirKu().container.repositoryAirKu) }
        initializer { SesiViewModel(aplikasiAirKu().container.repositoryAirKu) }
    }
}

fun CreationExtras.aplikasiAirKu(): AirKuApp =
    (this[AndroidViewModelFactory.APPLICATION_KEY] as AirKuApp)