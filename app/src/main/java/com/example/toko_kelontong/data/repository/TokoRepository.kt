package com.example.toko_kelontong.data.repository

import com.example.toko_kelontong.data.api.TokoApi
import com.example.toko_kelontong.data.model.AturanToko
import com.example.toko_kelontong.data.model.JadwalHari
import com.example.toko_kelontong.data.model.JadwalHariInput
import com.example.toko_kelontong.data.model.JamOperasional
import com.example.toko_kelontong.data.model.PengaturanPembayaran
import com.example.toko_kelontong.data.model.PickedImage
import com.example.toko_kelontong.data.model.ProfilToko
import com.example.toko_kelontong.data.model.StatusToko
import com.example.toko_kelontong.data.model.UbahJamOperasionalRequest
import com.example.toko_kelontong.data.model.UbahMetodePembayaranRequest
import com.example.toko_kelontong.data.model.UbahProfilTokoRequest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class TokoRepository(private val api: TokoApi) {

    /**
     * Profil toko. Database yang baru dibuat belum punya profil (server membalas 404);
     * itu bukan error, jadi dikembalikan sebagai Success dengan data null supaya form tampil kosong.
     */
    suspend fun profil(): ApiResult<ProfilToko> =
        when (val hasil = safeApiCall { api.profil() }) {
            is ApiResult.Error -> if (hasil.code == 404) ApiResult.Success(null, hasil.message) else hasil
            is ApiResult.Success -> hasil
        }

    suspend fun ubahProfil(nama: String, alamat: String, noWhatsapp: String): ApiResult<ProfilToko> =
        safeApiCall { api.ubahProfil(UbahProfilTokoRequest(nama, alamat, noWhatsapp)) }

    suspend fun unggahLogo(gambar: PickedImage): ApiResult<ProfilToko> {
        val body = gambar.bytes.toRequestBody(gambar.mimeType.toMediaType())
        val part = MultipartBody.Part.createFormData("logo", gambar.fileName, body)
        return safeApiCall { api.unggahLogo(part) }
    }

    suspend fun hapusLogo(): ApiResult<ProfilToko> = safeApiCall { api.hapusLogo() }

    suspend fun status(): ApiResult<StatusToko> = safeApiCall { api.status() }

    suspend fun jamOperasional(): ApiResult<JamOperasional> = safeApiCall { api.jamOperasional() }

    suspend fun ubahJamOperasional(jadwal: List<JadwalHari>): ApiResult<JamOperasional> = safeApiCall {
        api.ubahJamOperasional(
            UbahJamOperasionalRequest(jadwal.map { JadwalHariInput(it.hari, it.buka, it.jamBuka, it.jamTutup) }),
        )
    }

    suspend fun pembayaran(): ApiResult<PengaturanPembayaran> = safeApiCall { api.pembayaran() }

    suspend fun aturan(): ApiResult<AturanToko> = safeApiCall { api.aturan() }

    suspend fun ubahAturan(aturan: AturanToko): ApiResult<AturanToko> = safeApiCall { api.ubahAturan(aturan) }

    suspend fun ubahPembayaran(tunai: Boolean, transfer: Boolean, qris: Boolean): ApiResult<PengaturanPembayaran> =
        safeApiCall { api.ubahPembayaran(UbahMetodePembayaranRequest(tunai, transfer, qris)) }

    /** [gambar] = potongan kode QR (PNG), [payload] = isi kode yang terbaca di HP. Server memeriksa ulang isinya. */
    suspend fun pasangQris(gambar: PickedImage, payload: String, nama: String, dipakai: Boolean): ApiResult<PengaturanPembayaran> {
        val teks = "text/plain".toMediaType()
        val part = MultipartBody.Part.createFormData(
            "gambar", gambar.fileName, gambar.bytes.toRequestBody(gambar.mimeType.toMediaType()),
        )
        return safeApiCall {
            api.pasangQris(
                gambar = part,
                payloadQr = payload.toRequestBody(teks),
                namaQris = nama.toRequestBody(teks),
                dipakaiDiKasir = (if (dipakai) "1" else "0").toRequestBody(teks),
            )
        }
    }

    suspend fun pakaiQris(idQris: Int): ApiResult<PengaturanPembayaran> = safeApiCall { api.pakaiQris(idQris) }

    suspend fun copotQris(idQris: Int): ApiResult<PengaturanPembayaran> = safeApiCall { api.copotQris(idQris) }
}
