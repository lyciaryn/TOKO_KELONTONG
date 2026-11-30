package com.example.toko_kelontong

import com.example.toko_kelontong.data.repository.parseErrorBody
import com.example.toko_kelontong.ui.common.Validators
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * "Soal" Android 8a: validasi form Daftar + membaca error per kolom dari API.
 * Jalankan: ./gradlew :app:testDebugUnitTest --tests "*RegisterValidasiTest"
 */
class RegisterValidasiTest {

    // ---------- Konfirmasi password ----------

    @Test
    fun `konfirmasi password wajib diisi`() {
        assertEquals(
            "Konfirmasi password wajib diisi",
            Validators.konfirmasiPassword(password = "rahasia123", konfirmasi = ""),
        )
    }

    @Test
    fun `konfirmasi password harus sama dengan password`() {
        assertEquals(
            "Konfirmasi password tidak sama",
            Validators.konfirmasiPassword(password = "rahasia123", konfirmasi = "rahasia124"),
        )
        assertNull(Validators.konfirmasiPassword(password = "rahasia123", konfirmasi = "rahasia123"))
    }

    // ---------- No HP (opsional) ----------

    @Test
    fun `no hp boleh kosong`() {
        assertNull(Validators.noHp(""))
        assertNull(Validators.noHp("   "))
    }

    @Test
    fun `no hp yang diisi harus angka dan diawali 08 dengan panjang 10 sampai 13`() {
        assertNull(Validators.noHp("081234567890"))
        assertNull(Validators.noHp("0812345678"))      // 10 digit
        assertNotNull(Validators.noHp("12345678901"))  // tidak diawali 08
        assertNotNull(Validators.noHp("0812-3456-789")) // ada tanda minus
        assertNotNull(Validators.noHp("081234"))       // terlalu pendek
        assertNotNull(Validators.noHp("08123456789012")) // 14 digit, terlalu panjang
    }

    // ---------- Membaca error 422 dari API ----------

    @Test
    fun `error 422 dari laravel dibaca jadi pesan umum dan pesan per kolom`() {
        val body = """
            {
              "message": "The email has already been taken. (and 1 more error)",
              "errors": {
                "email": ["The email has already been taken."],
                "password": ["The password field must be at least 8 characters.", "Kedua"]
              }
            }
        """.trimIndent()

        val hasil = parseErrorBody(body)

        assertEquals("The email has already been taken. (and 1 more error)", hasil.message)
        // Cukup pesan PERTAMA per kolom, karena itu yang ditampilkan di bawah kolomnya.
        assertEquals("The email has already been taken.", hasil.fieldErrors["email"])
        assertEquals("The password field must be at least 8 characters.", hasil.fieldErrors["password"])
    }

    @Test
    fun `error tanpa errors per kolom tetap terbaca pesannya`() {
        val hasil = parseErrorBody("""{"message": "Email atau password salah."}""")

        assertEquals("Email atau password salah.", hasil.message)
        assertTrue(hasil.fieldErrors.isEmpty())
    }

    @Test
    fun `body rusak atau kosong tidak membuat crash`() {
        val rusak = parseErrorBody("<html>Server Error</html>")
        assertNull(rusak.message)
        assertTrue(rusak.fieldErrors.isEmpty())

        val kosong = parseErrorBody(null)
        assertNull(kosong.message)
        assertTrue(kosong.fieldErrors.isEmpty())
    }
}
