package com.example.a0222_airku.uicontroller.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0222_airku.modeldata.DataUser
import com.example.a0222_airku.repository.RepositoryAirKu
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Data user yang sedang login + logout. Dipakai navigasi dan halaman beranda/profil.
class SesiViewModel(private val repositoryAirKu: RepositoryAirKu) : ViewModel() {

    val user: StateFlow<DataUser?> = repositoryAirKu.userLogin
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    // null = belum diketahui, true = ada sesi, false = tidak ada sesi
    val sudahLogin: StateFlow<Boolean?> = repositoryAirKu.sudahLogin
        .map<Boolean, Boolean?> { it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    // Setelah sesi terhapus, PetaNavigasi otomatis pindah ke halaman Login.
    fun logout() {
        viewModelScope.launch { repositoryAirKu.logout() }
    }
}