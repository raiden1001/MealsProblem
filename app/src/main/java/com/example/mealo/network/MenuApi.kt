package com.example.mealo.network

import com.example.mealo.network.model.MenuResponse
import retrofit2.http.GET

interface MenuApi {
    @GET("menu.json")
    suspend fun getMenu(): MenuResponse
}

