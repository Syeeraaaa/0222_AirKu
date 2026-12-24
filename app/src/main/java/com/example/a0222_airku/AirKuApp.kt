package com.example.a0222_airku

import android.app.Application
import com.example.a0222_airku.repository.ContainerApp
import com.example.a0222_airku.repository.ContainerDataApp

class AirKuApp : Application() {
    lateinit var container: ContainerApp

    override fun onCreate() {
        super.onCreate()
        container = ContainerDataApp(this)
    }
}