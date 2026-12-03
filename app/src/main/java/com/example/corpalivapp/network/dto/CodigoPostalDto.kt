package com.example.corpalivapp.network.dto

data class RegionesResponse(
    val regions: List<RegionResponse> = emptyList()
)

data class RegionResponse(
    val id: String,
    val code: String,
    val name: String,
    val communes: List<ComunaResponse> = emptyList()
)

data class ComunaResponse(
    val id: String,
    val name: String
)
