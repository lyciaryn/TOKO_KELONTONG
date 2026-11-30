package com.example.toko_kelontong.ui.navigation

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val PRODUCTS = "products"
    const val CATEGORIES = "categories"
    const val CASHIER = "cashier"
    const val HISTORY = "history"
    const val ACCOUNT = "account"

    const val KELOLA_KASIR = "kelola-kasir"
    const val TAMBAH_KASIR = "kelola-kasir/tambah"
    const val PROFIL = "profil"
    const val GANTI_PASSWORD = "ganti-password"

    val Auth = setOf(LOGIN, REGISTER)
}
