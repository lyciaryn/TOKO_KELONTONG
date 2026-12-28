package com.example.toko_kelontong.data.repository

/**
 * Membuang baris yang sudah muncul di halaman lain. Data baru yang masuk di antara dua permintaan
 * menggeser isi halaman, sehingga baris terakhir halaman 1 bisa terkirim lagi di halaman 2. Daftar
 * Compose memakai id sebagai kunci dan aplikasi berhenti kalau ada dua kunci yang sama.
 *
 * Halaman pemilik tiap id dicatat, jadi halaman yang dimuat ulang tidak kehilangan isinya.
 */
class PenyaringGanda<T>(private val id: (T) -> Int) {

    private val halamanPemilik = mutableMapOf<Int, Int>()

    fun saring(halaman: Int, baris: List<T>): List<T> =
        baris.distinctBy(id).filter { halamanPemilik.getOrPut(id(it)) { halaman } == halaman }
}
