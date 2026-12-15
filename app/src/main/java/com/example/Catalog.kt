package com.example

/**
 * Pilihan pengurutan daftar produk di katalog Kopi Bukit.
 */
enum class SortOption(val label: String) {
    DEFAULT("Urutan awal"),
    PRICE_LOW_TO_HIGH("Harga terendah"),
    PRICE_HIGH_TO_LOW("Harga tertinggi"),
    NAME_ASC("Nama A–Z")
}

/**
 * Fungsi Kotlin murni untuk menyaring dan mengurutkan daftar produk berdasarkan
 * kategori, kata kunci pencarian (tidak peka huruf besar/kecil), dan pilihan urutan.
 *
 * Ditulis tanpa ketergantungan Android agar mudah diuji dengan unit test JVM biasa.
 */
fun filterProducts(
    products: List<Product>,
    selectedCategory: Category? = null,
    query: String = "",
    sortOption: SortOption = SortOption.DEFAULT
): List<Product> {
    val normalizedQuery = query.trim()

    // Tahap 1: saring berdasarkan kategori dan kata kunci nama produk
    val filtered = products.filter { product ->
        val matchesCategory = selectedCategory == null || product.category == selectedCategory
        val matchesQuery = normalizedQuery.isEmpty() ||
            product.name.contains(normalizedQuery, ignoreCase = true)
        matchesCategory && matchesQuery
    }

    // Tahap 2: urutkan hasil saringan sesuai pilihan pengguna
    return when (sortOption) {
        SortOption.DEFAULT -> filtered
        SortOption.PRICE_LOW_TO_HIGH -> filtered.sortedBy { it.price }
        SortOption.PRICE_HIGH_TO_LOW -> filtered.sortedByDescending { it.price }
        SortOption.NAME_ASC -> filtered.sortedBy { it.name.lowercase() }
    }
}
