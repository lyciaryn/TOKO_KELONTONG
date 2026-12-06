package com.example.toko_kelontong.ui.navigation

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val PRODUCTS = "products"
    const val CATEGORIES = "categories?tab={tab}"
    const val UNITS = "units"
    const val PRODUCT_FORM = "products/form?id={id}"
    const val CASHIER = "cashier"
    const val CASHIER_CART = "cashier/keranjang"
    const val CASHIER_PAY = "cashier/bayar"
    const val CASHIER_SUCCESS = "cashier/sukses"
    const val HISTORY = "history"
    const val ACCOUNT = "account"
    const val REPORTS = "reports"
    const val IMPORT = "import"

    const val KELOLA_KASIR = "kelola-kasir"
    const val TAMBAH_KASIR = "kelola-kasir/tambah"
    const val PENGATURAN = "pengaturan"
    const val PROFIL_TOKO = "pengaturan/profil-toko"
    const val JAM_OPERASIONAL = "pengaturan/jam-operasional"
    const val METODE_PEMBAYARAN = "pengaturan/metode-pembayaran"
    const val SEGERA_HADIR = "segera-hadir/{judul}"

    fun categories(tab: String? = null) = if (tab == null) "categories" else "categories?tab=$tab"

    fun productForm(id: Int? = null) = if (id == null) "products/form" else "products/form?id=$id"

    fun segeraHadir(judul: String) = "segera-hadir/" + android.net.Uri.encode(judul)

    val Auth = setOf(LOGIN, REGISTER)
}
