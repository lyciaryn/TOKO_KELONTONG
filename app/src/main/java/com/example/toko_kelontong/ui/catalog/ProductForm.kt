package com.example.toko_kelontong.ui.catalog

import com.example.toko_kelontong.data.model.Product
import com.example.toko_kelontong.data.model.ProductInput
import com.example.toko_kelontong.data.model.Satuan
import com.example.toko_kelontong.ui.common.formatQuantity
import com.example.toko_kelontong.ui.common.toNumberOrNull

enum class ProductField(val apiKey: String) {
    Name("nama_produk"),
    Category("id_kategori"),
    Unit("id_satuan"),
    BuyPrice("harga_beli"),
    SellPrice("harga_jual"),
    Stock("stok"),
    MinStock("stok_minimum"),
    Barcode("barcode"),
    Expiry("tgl_kedaluwarsa"),
    Photo("foto");

    companion object {
        fun fromApiKey(key: String): ProductField? = entries.firstOrNull { it.apiKey == key }
    }
}

data class ProductForm(
    val name: String = "",
    val categoryId: Int? = null,
    val unitId: Int? = null,
    val buyPrice: String = "",
    val sellPrice: String = "",
    val stock: String = "",
    val minStock: String = DEFAULT_MIN_STOCK,
    val barcode: String = "",
    val expiry: String = "",
) {
    fun toInput(): ProductInput = ProductInput(
        nama = name.trim(),
        categoryId = requireNotNull(categoryId),
        unitId = requireNotNull(unitId),
        hargaBeli = buyPrice.toNumberOrNull() ?: 0.0,
        hargaJual = sellPrice.toNumberOrNull() ?: 0.0,
        stok = stock.toNumberOrNull() ?: 0.0,
        stokMinimum = minStock.toNumberOrNull() ?: 0.0,
        barcode = barcode.trim(),
        kedaluwarsa = expiry,
    )

    /** Isi stok minimum dari "Stok minimum bawaan" toko; null (gagal dimuat) membiarkan angka bawaan aplikasi. */
    fun withMinStock(stokMinimumBawaan: Double?): ProductForm =
        if (stokMinimumBawaan == null) this else copy(minStock = formatQuantity(stokMinimumBawaan))

    companion object {
        const val DEFAULT_MIN_STOCK = "5"
        const val MIN_NAME_LENGTH = 3
        const val BARCODE_MIN = 8
        const val BARCODE_MAX = 13

        fun from(product: Product): ProductForm = ProductForm(
            name = product.nama,
            categoryId = product.category?.id,
            unitId = product.satuan?.id,
            buyPrice = product.hargaBeli?.toLong()?.toString().orEmpty(),
            sellPrice = product.hargaJual.toLong().toString(),
            stock = formatQuantity(product.stok),
            minStock = formatQuantity(product.stokMinimum),
            barcode = product.barcode.orEmpty(),
            expiry = product.kedaluwarsa.orEmpty(),
        )
    }
}

data class Margin(val perUnit: Double, val percent: Int) {
    val isLoss: Boolean get() = perUnit < 0
}

fun ProductForm.margin(): Margin? {
    val buy = buyPrice.toNumberOrNull()?.takeIf { it > 0 } ?: return null
    val sell = sellPrice.toNumberOrNull()?.takeIf { it > 0 } ?: return null
    val perUnit = sell - buy
    return Margin(perUnit, Math.round(perUnit / buy * 100).toInt())
}

fun ProductForm.validate(
    unit: Satuan?,
    originalExpiry: String?,
    today: String,
): Map<ProductField, String> = buildMap {
    val trimmed = name.trim()
    when {
        trimmed.isEmpty() -> put(ProductField.Name, "Nama produk wajib diisi")
        trimmed.length < ProductForm.MIN_NAME_LENGTH -> put(ProductField.Name, "Nama minimal ${ProductForm.MIN_NAME_LENGTH} karakter")
    }
    if (categoryId == null) put(ProductField.Category, "Pilih salah satu kategori")
    if (unit == null) put(ProductField.Unit, "Pilih satuan")

    val buy = buyPrice.toNumberOrNull()
    val sell = sellPrice.toNumberOrNull()
    if (buy == null || buy <= 0) put(ProductField.BuyPrice, "Isi harga beli")
    when {
        sell == null || sell <= 0 -> put(ProductField.SellPrice, "Isi harga jual")
        buy != null && buy > 0 && sell < buy -> put(ProductField.SellPrice, "Lebih kecil dari harga beli")
    }
    if (stock.toNumberOrNull() == null) put(ProductField.Stock, "Isi jumlah stok")
    if (minStock.toNumberOrNull() == null) put(ProductField.MinStock, "Isi stok minimum")

    val code = barcode.trim()
    if (code.isNotEmpty() && code.length !in ProductForm.BARCODE_MIN..ProductForm.BARCODE_MAX) {
        put(ProductField.Barcode, "Barcode harus ${ProductForm.BARCODE_MIN} sampai ${ProductForm.BARCODE_MAX} digit angka")
    }
    if (expiry.isNotEmpty() && expiry != originalExpiry && expiry < today) {
        put(ProductField.Expiry, "Tanggal sudah lewat. Produk kedaluwarsa tidak boleh dijual.")
    }
}
