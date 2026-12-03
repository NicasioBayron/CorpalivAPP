package com.example.corpalivapp.network.api

import com.example.corpalivapp.network.dto.RegionesResponse
import retrofit2.Response
import retrofit2.http.GET

interface CodigoPostalApi {
    @GET("regions")
    suspend fun obtenerRegiones(): Response<RegionesResponse>
}
