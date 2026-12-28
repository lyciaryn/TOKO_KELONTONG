package com.example.toko_kelontong.ui.kas

import com.example.toko_kelontong.data.model.PecahanInput
import com.example.toko_kelontong.data.model.PenjualanHarian
import com.example.toko_kelontong.data.model.TutupKas
import com.example.toko_kelontong.data.model.TutupKasInput
import com.example.toko_kelontong.ui.common.formatHarga
import com.example.toko_kelontong.ui.common.formatRupiah
import com.example.toko_kelontong.ui.common.toNumberOrNull
import kotlin.math.abs

enum class KolomTutupKas(val apiKey: String) {
    Modal("modal_awal"),
    Pecahan("rincian_pecahan"),
    Catatan("catatan");

    companion object {
        /** "rincian_pecahan.0.jumlah" juga masuk ke kolom Pecahan. */
        fun dariApi(key: String): KolomTutupKas? = entries.firstOrNull { key == it.apiKey || key.startsWith(it.apiKey + ".") }
    }
}

/**
 * Isi form tutup kas plus hitungannya. Rumusnya sama dengan TutupKasService di server:
 * seharusnya = modal awal + penjualan tunai, selisih = uang fisik − seharusnya.
 * Server tetap menghitung ulang; di sini hanya untuk angka yang langsung berubah saat mengetik.
 */
data class FormTutupKas(
    /** Sudah berformat ribuan, mis. "250.000". */
    val modalAwal: String = "",
    /** pecahan → jumlah lembar/keping. Pecahan yang belum diisi tidak ada di map. */
    val jumlah: Map<Int, Int> = emptyMap(),
    val catatan: String = "",
) {
    fun jumlahLembar(pecahan: Int): Int = jumlah[pecahan] ?: 0

    fun modal(): Double = modalAwal.toNumberOrNull() ?: 0.0

    fun kasDihitung(): Double = jumlah.entries.sumOf { (pecahan, lembar) -> pecahan.toDouble() * lembar }

    fun kasSeharusnya(penjualan: PenjualanHarian): Double = modal() + penjualan.tunai

    fun selisih(penjualan: PenjualanHarian): Double = kasDihitung() - kasSeharusnya(penjualan)

    /** Uang yang benar-benar didapat hari ini di laci. */
    fun kasBersih(): Double = kasDihitung() - modal()

    /** QRIS dan transfer tidak masuk laci, tapi tetap omzet. */
    fun omzet(penjualan: PenjualanHarian): Double = kasBersih() + penjualan.qris + penjualan.transfer

    /** Tombol − / +, tidak di bawah 0. */
    fun geser(pecahan: Int, langkah: Int): FormTutupKas = ketik(pecahan, jumlahLembar(pecahan) + langkah)

    fun ketik(pecahan: Int, lembar: Int): FormTutupKas {
        val baru = lembar.coerceIn(0, MAKS_LEMBAR)
        return copy(jumlah = if (baru == 0) jumlah - pecahan else jumlah + (pecahan to baru))
    }

    /** Aturan yang sama dengan TutupKasRequest, supaya pesannya muncul tanpa menunggu jaringan. */
    fun validasi(penjualan: PenjualanHarian): Map<KolomTutupKas, String> = buildMap {
        if (modalAwal.isBlank()) put(KolomTutupKas.Modal, "Isi modal awal (boleh 0)")
        when {
            kasDihitung() == 0.0 && kasSeharusnya(penjualan) > 0 ->
                put(KolomTutupKas.Pecahan, "Hitung dulu uang di laci per pecahan.")
            selisih(penjualan) != 0.0 && catatan.isBlank() ->
                put(KolomTutupKas.Catatan, "Ada selisih ${formatRupiah(abs(selisih(penjualan)))}. Tulis penyebabnya.")
        }
    }

    fun keInput(): TutupKasInput = TutupKasInput(
        modalAwal = modal().toLong(),
        rincianPecahan = jumlah.filterValues { it > 0 }.map { (pecahan, lembar) -> PecahanInput(pecahan, lembar) },
        catatan = catatan.trim().ifEmpty { null },
    )

    companion object {
        const val MAKS_LEMBAR = 9999

        /** Form kosong dengan modal awal dari server (tutup kas terakhir atau bawaan toko). */
        fun baru(modalAwalSaran: Double) = FormTutupKas(modalAwal = rupiahTanpaSimbol(modalAwalSaran))

        /**
         * Hitung ulang: modal dan pecahan diambil dari tutup kas tersimpan hari ini.
         * Catatan dikosongkan karena penyebab selisih bisa berbeda setelah dihitung ulang.
         */
        fun dari(tutupKas: TutupKas) = FormTutupKas(
            modalAwal = rupiahTanpaSimbol(tutupKas.modalAwal),
            jumlah = tutupKas.rincianPecahan.filter { it.jumlah > 0 }.associate { it.pecahan to it.jumlah },
        )

        private fun rupiahTanpaSimbol(nilai: Double) = formatHarga(nilai.toLong().toString())
    }
}

/** "Lebih Rp6.000", "Kurang Rp2.000", atau "Pas". */
fun keteranganSelisih(selisih: Double): String = when {
    selisih > 0 -> "Lebih ${formatRupiah(selisih)}"
    selisih < 0 -> "Kurang ${formatRupiah(-selisih)}"
    else -> "Pas"
}
