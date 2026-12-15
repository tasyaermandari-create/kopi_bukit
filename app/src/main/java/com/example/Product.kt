package com.example

/**
 * Kategori produk yang tersedia di toko UMKM Kopi Bukit.
 */
enum class Category(
    val displayName: String,
    val badgeEmoji: String
) {
    KOPI(displayName = "Kopi", badgeEmoji = "☕"),
    CAMILAN(displayName = "Camilan", badgeEmoji = "🍘"),
    PERALATAN(displayName = "Peralatan", badgeEmoji = "🏺")
}

/**
 * Model data untuk satu produk di katalog Kopi Bukit.
 * Harga disimpan sebagai Int dalam satuan Rupiah utuh.
 */
data class Product(
    val id: String,
    val name: String,
    val category: Category,
    val price: Int,
    val description: String,
    val emoji: String
)
