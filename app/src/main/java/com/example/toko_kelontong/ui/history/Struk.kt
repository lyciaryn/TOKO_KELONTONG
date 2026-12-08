package com.example.toko_kelontong.ui.history

import com.example.toko_kelontong.data.model.Transaction
import com.example.toko_kelontong.data.model.TransactionItem
import com.example.toko_kelontong.ui.common.formatQuantity
import com.example.toko_kelontong.ui.common.formatRupiah

/**
 * Isi struk yang dipakai bersama oleh layar detail dan tombol "Bagikan struk".
 * Sengaja tanpa Compose supaya bisa diuji di unit test biasa.
 */
object Struk {

    /** "2×" untuk satuan utuh, "0,5 kg" untuk satuan desimal. */
    fun jumlah(item: TransactionItem): String =
        if (item.qty % 1.0 == 0.0) "${formatQuantity(item.qty)}×"
        else listOfNotNull(formatQuantity(item.qty), item.satuan?.takeIf { it.isNotBlank() }).joinToString(" ")

    /** Baris pembayaran: "Tunai", "Transfer bank", atau "QRIS · nama QRIS". */
    fun labelMetode(trx: Transaction): String = when (trx.metodeBayar) {
        "qris" -> listOfNotNull("QRIS", trx.namaQris?.takeIf { it.isNotBlank() }).joinToString(" · ")
        "transfer" -> "Transfer bank"
        else -> "Tunai"
    }

    /** Teks polos untuk dikirim lewat WhatsApp atau aplikasi lain. */
    fun teks(trx: Transaction): String = buildString {
        val toko = trx.toko
        toko.namaToko?.takeIf { it.isNotBlank() }?.let { appendLine(it) }
        listOfNotNull(toko.alamat, toko.noWhatsapp)
            .filter { it.isNotBlank() }
            .takeIf { it.isNotEmpty() }
            ?.let { appendLine(it.joinToString(" · ")) }
        appendLine()
        appendLine("${trx.nomor} · ${formatTanggalJam(trx.waktu)}")
        if (trx.kasir.nama.isNotBlank()) appendLine("Kasir: ${trx.kasir.nama}")
        appendLine(GARIS)
        trx.items.forEach { item ->
            appendLine("${jumlah(item)} ${item.namaProduk.orEmpty()}  ${formatRupiah(item.subtotal)}")
        }
        appendLine(GARIS)
        appendLine("Total ${formatRupiah(trx.total)}")
        appendLine("${labelMetode(trx)} ${formatRupiah(trx.uangDiterima)} · Kembali ${formatRupiah(trx.kembalian)}")
        trx.catatan?.takeIf { it.isNotBlank() }?.let { appendLine("Catatan: $it") }
        appendLine()
        append("Terima kasih sudah berbelanja")
    }

    /** Nama berkas PDF yang dibagikan, mis. "Struk-TRX-261207-003.pdf". Karakter aneh diganti "-". */
    fun namaBerkasPdf(nomor: String): String =
        "Struk-" + nomor.replace(Regex("[^A-Za-z0-9-]"), "-").ifBlank { "transaksi" } + ".pdf"

    /**
     * Lebar batang/celah barcode hiasan struk dari digit nomor transaksi (13 digit, ditambah 0).
     * Sama dengan barcodeSVG() di prototype; indeks genap = batang hitam.
     */
    fun polaBarcode(nomor: String): List<Int> =
        nomor.filter { it.isDigit() }.padEnd(13, '0').flatMap { c ->
            val n = c.digitToInt()
            listOf(1 + n % 3, 1 + (n + 1) % 2, 1 + n % 2, 1 + (n + 2) % 3)
        }

    private const val GARIS = "------------------------------"
}
