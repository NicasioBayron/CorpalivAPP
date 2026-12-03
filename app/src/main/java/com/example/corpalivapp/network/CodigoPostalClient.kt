package com.example.corpalivapp.network

import com.example.corpalivapp.network.api.CodigoPostalApi
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/** Cliente separado para la API pública de regiones y comunas de Chile. */
object CodigoPostalClient {
    private const val BASE_URL = "https://micodigopostal.fun/v1/"

    val api: CodigoPostalApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CodigoPostalApi::class.java)
    }
}
