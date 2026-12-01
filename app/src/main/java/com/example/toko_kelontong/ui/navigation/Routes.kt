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
    const val REPORTS = "reports"
    const val IMPORT = "import"

    const val KELOLA_KASIR = "kelola-kasir"
    const val TAMBAH_KASIR = "kelola-kasir/tambah"
    const val PENGATURAN = "pengaturan"
    const val SEGERA_HADIR = "segera-hadir/{judul}"

    fun segeraHadir(judul: String) = "segera-hadir/" + android.net.Uri.encode(judul)

    val Auth = setOf(LOGIN, REGISTER)
}
