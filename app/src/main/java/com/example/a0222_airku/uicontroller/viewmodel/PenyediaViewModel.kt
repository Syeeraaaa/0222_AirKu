package com.example.a0222_airku.uicontroller.viewmodel

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.a0222_airku.AirKuApp

object PenyediaViewModel {
    val Factory = viewModelFactory {
        // Autentikasi & sesi
        initializer { SplashViewModel(aplikasiAirKu().container.repositoryAirKu) }
        initializer { LoginViewModel(aplikasiAirKu().container.repositoryAirKu) }
        initializer { RegisterViewModel(aplikasiAirKu().container.repositoryAirKu) }
        initializer { SesiViewModel(aplikasiAirKu().container.repositoryAirKu) }
        initializer { UbahProfilViewModel(aplikasiAirKu().container.repositoryAirKu) }

        // Produk
        initializer { ProdukViewModel(aplikasiAirKu().container.repositoryAirKu) }
        initializer { DetailProdukViewModel(createSavedStateHandle(), aplikasiAirKu().container.repositoryAirKu) }
        initializer { FormProdukViewModel(createSavedStateHandle(), aplikasiAirKu().container.repositoryAirKu) }

        // Alamat
        initializer { AlamatViewModel(aplikasiAirKu().container.repositoryAirKu) }
        initializer { FormAlamatViewModel(createSavedStateHandle(), aplikasiAirKu().container.repositoryAirKu) }

        // Pelanggan (Admin)
        initializer { PelangganViewModel(aplikasiAirKu().container.repositoryAirKu) }
        initializer { DetailPelangganViewModel(createSavedStateHandle(), aplikasiAirKu().container.repositoryAirKu) }
        initializer { FormPelangganViewModel(createSavedStateHandle(), aplikasiAirKu().container.repositoryAirKu) }

        // Pesanan
        initializer { PesananViewModel(aplikasiAirKu().container.repositoryAirKu) }
        initializer { DetailPesananViewModel(createSavedStateHandle(), aplikasiAirKu().container.repositoryAirKu) }

        // Langganan
        initializer { LanggananViewModel(aplikasiAirKu().container.repositoryAirKu) }
        initializer { FormLanggananViewModel(createSavedStateHandle(), aplikasiAirKu().container.repositoryAirKu) }
    }
}

fun CreationExtras.aplikasiAirKu(): AirKuApp =
    (this[AndroidViewModelFactory.APPLICATION_KEY] as AirKuApp)