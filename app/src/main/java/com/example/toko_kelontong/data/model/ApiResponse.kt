package com.example.toko_kelontong.data.model

/** Format respons seragam dari API: {message, data}, plus "errors" untuk error validasi 422. */
data class ApiResponse<T>(
    val message: String? = null,
    val data: T? = null,
    val errors: Map<String, List<String>>? = null,
)
