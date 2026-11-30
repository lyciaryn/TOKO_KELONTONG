package com.example.toko_kelontong

import com.example.toko_kelontong.data.model.ApiResponse
import com.example.toko_kelontong.data.model.AuthData
import com.example.toko_kelontong.data.model.GantiPasswordRequest
import com.example.toko_kelontong.data.model.LoginRequest
import com.example.toko_kelontong.data.model.Pengguna
import com.example.toko_kelontong.data.model.RegisterRequest
import com.example.toko_kelontong.data.model.UbahProfilRequest
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * "Soal" Android 1: model Kotlin harus cocok dengan JSON yang dikirim API Laravel.
 * JSON di bawah disalin dari respons asli endpoint /api/auth/... buatan kita.
 *
 * Jalankan dari Android Studio (klik ikon ▶ di samping nama class), atau di terminal:
 *   ./gradlew :app:testDebugUnitTest --tests "*AuthModelsTest"
 */
class AuthModelsTest {

    private val gson = Gson()

    /** Gson perlu tahu tipe generik lengkapnya, misalnya ApiResponse<AuthData>. */
    private inline fun <reified T> parse(json: String): T =
        gson.fromJson(json, object : TypeToken<T>() {}.type)

    // ---------- JSON dari server -> objek Kotlin ----------

    @Test
    fun `respons login dan register terbaca ke AuthData`() {
        val json = """
            {
              "message": "Login berhasil.",
              "data": {
                "token": "1|AbCdEf",
                "token_type": "Bearer",
                "pengguna": { "id_pengguna": 7, "nama": "Siti", "email": "siti@toko.test", "peran": "pemilik" }
              }
            }
        """.trimIndent()

        val respons = parse<ApiResponse<AuthData>>(json)

        assertEquals("Login berhasil.", respons.message)
        assertEquals("1|AbCdEf", respons.data?.token)
        assertEquals("Bearer", respons.data?.tokenType)
        assertEquals(7, respons.data?.pengguna?.idPengguna)
        assertEquals("pemilik", respons.data?.pengguna?.peran)
        assertTrue(respons.data!!.pengguna.isPemilik)
    }

    @Test
    fun `respons auth me terbaca langsung ke Pengguna`() {
        val json = """
            {
              "message": "Data akun berhasil diambil.",
              "data": { "id_pengguna": 2, "nama": "Budi", "email": "budi@toko.test",
                        "no_hp": "0812", "peran": "kasir", "status": "aktif" }
            }
        """.trimIndent()

        val pengguna = parse<ApiResponse<Pengguna>>(json).data!!

        assertEquals(2, pengguna.idPengguna)
        assertEquals("0812", pengguna.noHp)
        assertEquals("aktif", pengguna.status)
        assertFalse(pengguna.isPemilik)
    }

    @Test
    fun `error validasi 422 terbaca beserta pesan per field`() {
        val json = """
            {
              "message": "The email has already been taken.",
              "errors": { "email": ["The email has already been taken."], "password": ["Too short."] }
            }
        """.trimIndent()

        val respons = parse<ApiResponse<Unit>>(json)

        assertNull(respons.data)
        assertEquals("The email has already been taken.", respons.errors?.get("email")?.first())
        assertEquals(setOf("email", "password"), respons.errors?.keys)
    }

    // ---------- Objek Kotlin -> JSON yang dikirim ke server ----------
    // Nama field JSON harus sama persis dengan yang divalidasi Laravel (snake_case).

    private fun keJson(objek: Any): JsonObject = gson.toJsonTree(objek).asJsonObject

    @Test
    fun `LoginRequest memakai nama field yang dikenal API`() {
        val json = keJson(LoginRequest(email = "a@b.c", password = "rahasia123"))

        assertEquals("a@b.c", json["email"].asString)
        assertEquals("rahasia123", json["password"].asString)
        assertTrue("nama_perangkat wajib ada", json.has("nama_perangkat"))
    }

    @Test
    fun `RegisterRequest memakai no_hp dan password_confirmation`() {
        val json = keJson(
            RegisterRequest(
                nama = "Siti",
                email = "siti@toko.test",
                noHp = "0812",
                password = "rahasia123",
                passwordConfirmation = "rahasia123",
            )
        )

        assertEquals("0812", json["no_hp"].asString)
        assertEquals("rahasia123", json["password_confirmation"].asString)
    }

    @Test
    fun `UbahProfilRequest dan GantiPasswordRequest memakai nama field API`() {
        val profil = keJson(UbahProfilRequest(nama = "Budi", noHp = "0899"))
        assertEquals("0899", profil["no_hp"].asString)

        val password = keJson(
            GantiPasswordRequest(
                passwordLama = "lama12345",
                passwordBaru = "baru12345",
                passwordBaruConfirmation = "baru12345",
            )
        )
        assertEquals("lama12345", password["password_lama"].asString)
        assertEquals("baru12345", password["password_baru"].asString)
        assertEquals("baru12345", password["password_baru_confirmation"].asString)
    }
}
