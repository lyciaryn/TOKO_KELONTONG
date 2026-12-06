package com.example.toko_kelontong.ui.toko

/**
 * Hasil membaca isi kode QRIS untuk pratinjau di lembar "Pasang QRIS".
 * Ini hanya supaya pemilik langsung tahu QR-nya benar; keputusan akhir tetap di server.
 */
data class InfoQris(
    val namaMerchant: String,
    val kota: String,
    val nmid: String,
    /** false kalau ini QRIS dinamis (sekali bayar) yang akan ditolak server. */
    val statis: Boolean,
    val checksumCocok: Boolean,
)

/**
 * Pembaca format EMVCo yang dipakai QRIS: deretan TLV = 2 digit ID, 2 digit panjang, lalu isinya.
 * Contoh "5904TOKO" = ID 59 (nama merchant), panjang 4, isi "TOKO". Aturannya sama dengan
 * App\Support\Qris di backend.
 */
object IsiQris {

    /** Null kalau isi kode ini bukan QRIS sama sekali (mis. QR berisi alamat web). */
    fun baca(payload: String): InfoQris? {
        val isi = payload.trim()
        if (!isi.startsWith("000201")) return null

        val tag = pecah(isi)
        // Akun merchant ada di ID 26–51; yang milik QRIS berisi "ID.CO.QRIS.WWW" di sub-ID 00.
        val akunQris = (26..51).mapNotNull { tag[it.toString()] }
            .map(::pecah)
            .filter { it["00"].orEmpty().contains("QRIS", ignoreCase = true) }
        if (akunQris.isEmpty()) return null

        val checksumCocok = isi.length > 8 &&
            isi.substring(isi.length - 8, isi.length - 4) == "6304" &&
            crc16(isi.dropLast(4)) == isi.takeLast(4).uppercase()

        return InfoQris(
            namaMerchant = tag["59"].orEmpty().trim(),
            kota = tag["60"].orEmpty().trim(),
            nmid = akunQris.firstNotNullOfOrNull { it["02"] }.orEmpty().uppercase(),
            statis = tag["01"] != "12",
            checksumCocok = checksumCocok,
        )
    }

    /** CRC16-CCITT (polinomial 0x1021, nilai awal 0xFFFF), 4 huruf hex besar. */
    fun crc16(teks: String): String {
        var crc = 0xFFFF
        for (karakter in teks) {
            crc = crc xor (karakter.code shl 8)
            repeat(8) {
                crc = if (crc and 0x8000 != 0) (crc shl 1) xor 0x1021 else crc shl 1
                crc = crc and 0xFFFF
            }
        }
        return "%04X".format(crc)
    }

    private fun pecah(tlv: String): Map<String, String> {
        val hasil = mutableMapOf<String, String>()
        var i = 0
        while (i + 4 <= tlv.length) {
            val panjang = tlv.substring(i + 2, i + 4).toIntOrNull() ?: break
            if (i + 4 + panjang > tlv.length) break
            hasil[tlv.substring(i, i + 2)] = tlv.substring(i + 4, i + 4 + panjang)
            i += 4 + panjang
        }
        return hasil
    }
}
