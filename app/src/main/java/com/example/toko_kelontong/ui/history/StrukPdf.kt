package com.example.toko_kelontong.ui.history

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import coil3.imageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.toBitmap
import com.example.toko_kelontong.data.model.Transaction
import com.example.toko_kelontong.ui.common.formatRupiah
import java.io.File

/**
 * Membuat PDF struk satu transaksi untuk dibagikan (WhatsApp, email, dst.).
 * Lebar kertas 300 pt (kira-kira lebar A6), tingginya mengikuti jumlah item.
 * Halaman digambar dua kali: pertama hanya untuk mengukur tinggi, kedua untuk mencetak.
 */
object StrukPdf {

    private const val LEBAR = 300
    private const val TEPI = 22f

    private val Tinta = Color.rgb(0x21, 0x21, 0x21)
    private val Abu = Color.rgb(0x6B, 0x6D, 0x76)
    private val AbuMuda = Color.rgb(0x9A, 0x9C, 0xA5)
    private val Garis = Color.rgb(0xE3, 0xE4, 0xEA)
    private val Lime = Color.rgb(0xEF, 0xF0, 0xA3)
    private val Kertas = Color.rgb(0xF6, 0xF5, 0xFA)

    /** Simpan PDF di cache/struk/ lalu kembalikan berkasnya. Dipanggil dari thread latar. */
    suspend fun buat(context: Context, trx: Transaction): File {
        val logo = trx.toko.logoUrl?.takeIf { it.isNotBlank() }?.let { muatLogo(context, it) }
        val tinggi = gambar(null, trx, logo).toInt() + 8

        val dokumen = PdfDocument()
        val halaman = dokumen.startPage(PdfDocument.PageInfo.Builder(LEBAR, tinggi, 1).create())
        gambar(halaman.canvas, trx, logo)
        dokumen.finishPage(halaman)

        val folder = File(context.cacheDir, "struk").apply { mkdirs() }
        val berkas = File(folder, Struk.namaBerkasPdf(trx.nomor))
        berkas.outputStream().use { dokumen.writeTo(it) }
        dokumen.close()
        return berkas
    }

    private suspend fun muatLogo(context: Context, url: String): Bitmap? = runCatching {
        val hasil = context.imageLoader.execute(ImageRequest.Builder(context).data(url).allowHardware(false).build())
        (hasil as? SuccessResult)?.image?.toBitmap()
    }.getOrNull()

    /** Gambar seluruh isi struk. [canvas] null = hanya mengukur; mengembalikan posisi y terakhir. */
    private fun gambar(canvas: Canvas?, trx: Transaction, logo: Bitmap?): Float {
        val lebarIsi = LEBAR - TEPI * 2
        var y = 0f

        // Pita atas berwarna lime, seperti aksen FAVR.
        canvas?.drawRect(0f, 0f, LEBAR.toFloat(), 6f, isi(Lime))
        y += 26f

        // Logo: foto toko kalau ada, kalau tidak kotak hitam berisi huruf awal toko.
        val sisiLogo = 40f
        val kiriLogo = (LEBAR - sisiLogo) / 2
        val kotakLogo = RectF(kiriLogo, y, kiriLogo + sisiLogo, y + sisiLogo)
        if (canvas != null) {
            if (logo != null) {
                canvas.save()
                canvas.clipRect(kotakLogo)
                canvas.drawBitmap(logo, null, kotakLogo, Paint(Paint.FILTER_BITMAP_FLAG))
                canvas.restore()
            } else {
                canvas.drawRoundRect(kotakLogo, 12f, 12f, isi(Tinta))
                val huruf = teks(16f, Lime, tebal = true).apply { textAlign = Paint.Align.CENTER }
                val awal = trx.toko.namaToko.orEmpty().trim().take(1).uppercase().ifEmpty { "L" }
                canvas.drawText(awal, kotakLogo.centerX(), kotakLogo.centerY() + 6f, huruf)
            }
        }
        y += sisiLogo + 12f

        y = paragraf(canvas, trx.toko.namaToko.orEmpty(), teks(15f, Tinta, tebal = true), y, lebarIsi, Layout.Alignment.ALIGN_CENTER)
        val kontak = listOfNotNull(trx.toko.alamat, trx.toko.noWhatsapp?.let { "WA $it" }).filter { it.isNotBlank() }.joinToString(" · ")
        if (kontak.isNotEmpty()) y = paragraf(canvas, kontak, teks(8.5f, Abu), y + 3f, lebarIsi, Layout.Alignment.ALIGN_CENTER)

        y += 14f
        val judul = teks(8f, Abu, tebal = true).apply { letterSpacing = 0.18f; textAlign = Paint.Align.CENTER }
        canvas?.drawText("STRUK PEMBELIAN", LEBAR / 2f, y, judul)
        y += 14f

        // Kotak info transaksi berlatar abu muda.
        val tinggiInfo = 3 * 15f + 12f
        canvas?.drawRoundRect(RectF(TEPI, y, LEBAR - TEPI, y + tinggiInfo), 10f, 10f, isi(Kertas))
        var yInfo = y + 17f
        listOf(
            "No. transaksi" to trx.nomor,
            "Waktu" to formatTanggalJam(trx.waktu),
            "Kasir" to trx.kasir.nama,
        ).forEach { (label, nilai) ->
            baris(canvas, label, nilai, yInfo, teks(8.5f, Abu), teks(8.5f, Tinta, tebal = true), TEPI + 10f, LEBAR - TEPI - 10f)
            yInfo += 15f
        }
        y += tinggiInfo + 14f

        // Daftar barang: nama (boleh 2 baris), rincian jumlah × harga, subtotal di kanan.
        trx.items.forEach { item ->
            val subtotal = formatRupiah(item.subtotal)
            val pSubtotal = teks(9.5f, Tinta, tebal = true)
            val lebarNama = lebarIsi - pSubtotal.measureText(subtotal) - 12f
            val atas = y
            y = paragraf(canvas, item.namaProduk.orEmpty(), teks(9.5f, Tinta, tebal = true), y, lebarNama, Layout.Alignment.ALIGN_NORMAL)
            canvas?.drawText(subtotal, LEBAR - TEPI - pSubtotal.measureText(subtotal), atas + 10f, pSubtotal)
            y += 2f
            canvas?.drawText("${Struk.jumlah(item)} ${formatRupiah(item.hargaSatuan)}", TEPI, y + 9f, teks(8.5f, Abu))
            y += 18f
        }

        y = garisPutus(canvas, y + 2f) + 16f
        val pTotalLabel = teks(11f, Tinta, tebal = true)
        val pTotal = teks(17f, Tinta, tebal = true)
        val total = formatRupiah(trx.total)
        canvas?.drawText("Total", TEPI, y + 2f, pTotalLabel)
        canvas?.drawText(total, LEBAR - TEPI - pTotal.measureText(total), y + 2f, pTotal)
        y += 18f
        baris(canvas, Struk.labelMetode(trx), formatRupiah(trx.uangDiterima), y, teks(9f, Abu), teks(9f, Tinta), TEPI, LEBAR - TEPI)
        y += 15f
        baris(canvas, "Kembalian", formatRupiah(trx.kembalian), y, teks(9f, Abu), teks(9f, Tinta), TEPI, LEBAR - TEPI)
        y += 8f

        trx.catatan?.takeIf { it.isNotBlank() }?.let { catatan ->
            y += 8f
            val pCatatan = teks(8.5f, Abu)
            val tata = tataLetak("Catatan: $catatan", pCatatan, lebarIsi - 20f, Layout.Alignment.ALIGN_NORMAL)
            canvas?.drawRoundRect(RectF(TEPI, y, LEBAR - TEPI, y + tata.height + 14f), 8f, 8f, isi(Kertas))
            canvas?.let {
                it.save(); it.translate(TEPI + 10f, y + 7f); tata.draw(it); it.restore()
            }
            y += tata.height + 14f
        }

        y = garisPutus(canvas, y + 14f) + 20f
        val pTerimaKasih = teks(9.5f, Tinta, tebal = true).apply { textAlign = Paint.Align.CENTER }
        canvas?.drawText("Terima kasih sudah berbelanja", LEBAR / 2f, y, pTerimaKasih)
        y += 14f

        // Barcode hiasan dari nomor transaksi, pola sama dengan layar detail.
        val pola = Struk.polaBarcode(trx.nomor)
        val lebarBarcode = 180f
        val unit = lebarBarcode / (pola.sum() + 8)
        var x = (LEBAR - lebarBarcode) / 2 + 4 * unit
        pola.forEachIndexed { i, lebar ->
            if (i % 2 == 0) canvas?.drawRect(x, y, x + lebar * unit, y + 34f, isi(Tinta))
            x += lebar * unit
        }
        y += 34f + 12f
        val pNomor = teks(7.5f, AbuMuda, tebal = true).apply { letterSpacing = 0.2f; textAlign = Paint.Align.CENTER }
        canvas?.drawText(trx.nomor, LEBAR / 2f, y, pNomor)
        y += 18f

        val pKaki = teks(7f, AbuMuda).apply { textAlign = Paint.Align.CENTER }
        canvas?.drawText("Struk ini sah tanpa tanda tangan · dibuat dengan FAVR MaU Beli!", LEBAR / 2f, y, pKaki)
        return y + 14f
    }

    private fun garisPutus(canvas: Canvas?, y: Float): Float {
        canvas?.drawLine(TEPI, y, LEBAR - TEPI, y, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Garis
            strokeWidth = 1.2f
            pathEffect = DashPathEffect(floatArrayOf(4f, 3f), 0f)
        })
        return y
    }

    private fun baris(canvas: Canvas?, label: String, nilai: String, y: Float, pLabel: Paint, pNilai: Paint, kiri: Float, kanan: Float) {
        canvas?.drawText(label, kiri, y, pLabel)
        canvas?.drawText(nilai, kanan - pNilai.measureText(nilai), y, pNilai)
    }

    private fun paragraf(canvas: Canvas?, isi: String, paint: TextPaint, y: Float, lebar: Float, rata: Layout.Alignment): Float {
        if (isi.isBlank()) return y
        val tata = tataLetak(isi, paint, lebar, rata)
        canvas?.let {
            it.save()
            it.translate(if (rata == Layout.Alignment.ALIGN_CENTER) (LEBAR - lebar) / 2 else TEPI, y)
            tata.draw(it)
            it.restore()
        }
        return y + tata.height
    }

    private fun tataLetak(isi: String, paint: TextPaint, lebar: Float, rata: Layout.Alignment): StaticLayout =
        StaticLayout.Builder.obtain(isi, 0, isi.length, paint, lebar.toInt())
            .setAlignment(rata)
            .setMaxLines(3)
            .build()

    private fun teks(ukuran: Float, warna: Int, tebal: Boolean = false) = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = ukuran
        color = warna
        typeface = Typeface.create(Typeface.SANS_SERIF, if (tebal) Typeface.BOLD else Typeface.NORMAL)
    }

    private fun isi(warna: Int) = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = warna }
}
