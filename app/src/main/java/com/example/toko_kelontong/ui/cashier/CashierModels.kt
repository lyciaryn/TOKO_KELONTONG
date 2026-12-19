package com.example.toko_kelontong.ui.cashier

import com.example.toko_kelontong.data.model.Cart
import com.example.toko_kelontong.data.model.CartItem
import com.example.toko_kelontong.data.model.CategoryList
import com.example.toko_kelontong.data.model.PaymentMethodInfo
import com.example.toko_kelontong.data.model.PaymentMethods
import com.example.toko_kelontong.data.model.StatusToko
import com.example.toko_kelontong.data.model.Transaction
import com.example.toko_kelontong.data.repository.Ketersediaan
import com.example.toko_kelontong.data.repository.ProductSort
import kotlin.math.ceil

enum class PaymentMethod(val label: String, val apiValue: String) {
    Tunai("Tunai", "tunai"),
    Transfer("Transfer", "transfer"),
    Qris("QRIS", "qris"),
}

fun PaymentMethods.infoOf(method: PaymentMethod): PaymentMethodInfo? = when (method) {
    PaymentMethod.Tunai -> tunai
    PaymentMethod.Transfer -> transfer
    PaymentMethod.Qris -> qris
}

data class CashierUiState(
    val storeStatus: StatusToko? = null,
    val categories: CategoryList? = null,
    val search: String = "",
    val categoryId: Int? = null,
    /** Keranjang milik kasir di server (GET/POST/PATCH/DELETE /keranjang). */
    val cart: Cart = Cart(),
    val cartBusy: Boolean = false,
    val paymentMethods: PaymentMethods? = null,
    val paymentMethod: PaymentMethod = PaymentMethod.Tunai,
    /** Hanya digit, tanpa pemisah ribuan. */
    val cashReceived: String = "",
    /** Kasir mencentang "Dana sudah masuk" (wajib untuk QRIS). */
    val qrisConfirmed: Boolean = false,
    /** Catatan opsional, tampil di struk dan riwayat (maks. [CashierMath.MAKS_CATATAN] karakter). */
    val note: String = "",
    val isSaving: Boolean = false,
    val saveError: String? = null,
    /** Transaksi yang baru tersimpan, untuk layar sukses. */
    val receipt: Transaction? = null,
    /** Naik setiap stok berubah di server (setelah transaksi) agar grid produk dimuat ulang. */
    val productsVersion: Int = 0,
    /** Hasil scan terakhir di layar pemindai ("Gula Pasir ditambahkan…" atau pesan error). */
    val scanFeedback: ScanFeedback? = null,
    /** Pengaturan layar kasir: ketersediaan, urutan (bawaan Terlaris), dan kartu ringkas 3 kolom. */
    val ketersediaan: Ketersediaan = Ketersediaan.Semua,
    val urut: ProductSort = ProductSort.Terlaris,
    val ringkas: Boolean = false,
    /** Isi sheet "Atur layar kasir" yang sedang terbuka. */
    val draft: DraftKasir? = null,
    /** Jumlah produk hasil filter grid saat ini (baris "N produk"). */
    val jumlahProduk: Int? = null,
) {
    /** Banyaknya filter tambahan yang aktif (lencana angka di tombol filter). */
    val jumlahFilter: Int
        get() = (if (ketersediaan != Ketersediaan.Semua) 1 else 0) + (if (urut != ProductSort.Terlaris) 1 else 0)

    /** Status belum diketahui dianggap buka; server tetap menolak (423) bila tutup. */
    val storeOpen: Boolean get() = storeStatus?.buka != false
    val closedMessage: String
        get() = storeStatus?.pesanTutup ?: "Toko sedang tutup. Transaksi baru dikunci."

    val total: Double get() = cart.total
    val cashReceivedAmount: Double get() = cashReceived.toLongOrNull()?.toDouble() ?: 0.0
    val change: Double get() = (cashReceivedAmount - total).coerceAtLeast(0.0)

    fun cartItem(productId: Int): CartItem? = cart.items.firstOrNull { it.productId == productId }
    fun qtyInCart(productId: Int): Double = cartItem(productId)?.qty ?: 0.0

    fun isMethodActive(method: PaymentMethod): Boolean =
        paymentMethods?.infoOf(method)?.aktif ?: true
}

/** Isi sheet "Atur layar kasir" sebelum tombol Tampilkan ditekan. */
data class DraftKasir(
    val categoryId: Int? = null,
    val ketersediaan: Ketersediaan = Ketersediaan.Semua,
    val urut: ProductSort = ProductSort.Terlaris,
    val ringkas: Boolean = false,
    /** Jumlah produk hasil draft; null selama dihitung. */
    val jumlah: Int? = null,
)

/** Umpan balik singkat di layar pemindai. [id] unik agar scan berulang tetap memicu bunyi/getar. */
data class ScanFeedback(val id: Long, val text: String, val isError: Boolean)

sealed interface CashierEvent {
    data class Message(val text: String, val isError: Boolean = true) : CashierEvent
    data object Saved : CashierEvent

    /** Produk baru saja dihapus dari keranjang; toast menawarkan "Urungkan". */
    data class Removed(val item: CartItem) : CashierEvent
}

object CashierMath {
    /** Timer "Menunggu pembeli scan": 75 detik -> "01:15". */
    fun formatTimer(detik: Long): String = "%02d:%02d".format(detik / 60, detik % 60)

    /** Sama dengan aturan API: catatan maksimal 100 karakter. */
    const val MAKS_CATATAN = 100

    /** Catatan yang dikirim ke API: spasi di ujung dibuang, kosong dikirim sebagai null. */
    fun catatanUntukApi(note: String): String? = note.trim().takeIf { it.isNotEmpty() }

    /**
     * Saran nominal uang diterima: pembulatan ke atas ke kelipatan 5 rb, 10 rb,
     * 50 rb, dan 100 rb (tanpa duplikat, maksimal 3). Contoh total 74.000 -> 75.000, 80.000, 100.000.
     */
    fun quickCashOptions(total: Double): List<Long> {
        val t = ceil(total).toLong()
        if (t <= 0) return emptyList()
        return listOf(5_000L, 10_000L, 50_000L, 100_000L)
            .map { step -> ((t + step - 1) / step) * step }
            .filter { it > t }
            .distinct()
            .take(3)
    }

    /** Barcode yang diketik manual: hanya angka, minimal 8 digit (aturan backend). */
    fun looksLikeBarcode(text: String): Boolean {
        val t = text.trim()
        return t.length >= 8 && t.all { it.isDigit() }
    }

    /** "2026-11-30T09:15:02+07:00" -> "09.15". Tanpa java.time agar aman di minSdk 24. */
    fun clockOf(iso: String): String {
        val time = iso.substringAfter('T', "").take(5)
        return if (time.length == 5 && time[2] == ':') time.replace(':', '.') else ""
    }
}
