package com.example.toko_kelontong.data.model

data class ApiResponse<T>(
    val message: String? = null,
    val data: T? = null,
)
