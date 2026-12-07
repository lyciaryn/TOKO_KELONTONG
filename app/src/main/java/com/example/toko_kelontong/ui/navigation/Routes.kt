package com.example.toko_kelontong.ui.navigation

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val PRODUCTS = "products"
    const val CATEGORIES = "categories?tab={tab}"
    const val UNITS = "units"
    const val PRODUCT_FORM = "products/form?id={id}&nama={nama}"
    const val ISI_STOK = "products/{id}/isi-stok"
    const val CASHIER = "cashier"
    const val CASHIER_CART = "cashier/keranjang"
    const val CASHIER_PAY = "cashier/bayar"
    const val CASHIER_SUCCESS = "cashier/sukses"
    const val HISTORY = "history"
    const val DETAIL_TRANSAKSI = "history/{id}"
    const val ACCOUNT = "account"
    const val REPORTS = "reports"
    const val IMPORT = "import"

    const val KELOLA_KASIR = "kelola-kasir"
    const val TAMBAH_KASIR = "kelola-kasir/tambah"
    const val PENGATURAN = "pengaturan"
    const val PROFIL_TOKO = "pengaturan/profil-toko"
    const val JAM_OPERASIONAL = "pengaturan/jam-operasional"
    const val METODE_PEMBAYARAN = "pengaturan/metode-pembayaran"
    const val NOTIFIKASI = "notifikasi"
    const val TUTUP_KAS = "tutup-kas"

    fun categories(tab: String? = null) = if (tab == null) "categories" else "categories?tab=$tab"

    fun productForm(id: Int? = null) = if (id == null) "products/form" else "products/form?id=$id"

    /** Form produk baru dengan nama sudah terisi, dari pencarian yang tidak menemukan apa-apa. */
    fun productFormBaru(nama: String) = "products/form?nama=${android.net.Uri.encode(nama)}"

    fun isiStok(id: Int) = "products/$id/isi-stok"

    fun detailTransaksi(id: Int) = "history/$id"

    val Auth = setOf(LOGIN, REGISTER)
}
