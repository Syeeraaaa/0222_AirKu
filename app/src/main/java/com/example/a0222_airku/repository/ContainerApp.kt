package com.example.a0222_airku.repository

import android.content.Context
import com.example.a0222_airku.apiservice.ApiConfig
import com.example.a0222_airku.apiservice.ApiService

interface ContainerApp {
    val sessionManager: SessionManager
    val repositoryAirKu: RepositoryAirKu
}

class ContainerDataApp(context: Context) : ContainerApp {

    override val sessionManager = SessionManager(context)
    private val service: ApiService by lazy { ApiConfig.buatService(sessionManager) }

    override val repositoryAirKu: RepositoryAirKu by lazy { RepositoryAirKu(service, sessionManager) }
}