package com.example.corpalivapp.network.repository

import com.example.corpalivapp.network.CodigoPostalClient
import com.example.corpalivapp.network.dto.RegionResponse

class CodigoPostalRepository {
    suspend fun obtenerRegiones(): Result<List<RegionResponse>> = runCatching {
        val response = CodigoPostalClient.api.obtenerRegiones()
        if (response.isSuccessful && response.body() != null) {
            response.body()!!.regions
        } else {
            throw Exception("Error al obtener regiones (${response.code()})")
        }
    }
}
