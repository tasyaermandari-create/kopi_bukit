package com.example

/**
 * Representasi satu baris produk di dalam keranjang belanja beserta jumlahnya.
 */
data class CartItem(
    val product: Product,
    val quantity: Int
) {
    val lineTotal: Int
        get() = product.price * quantity
}

/**
 * Model keranjang belanja Kotlin murni yang bersifat immutable.
 * Setiap operasi perubahan selalu mengembalikan objek Cart baru.
 */
data class Cart(
    val items: List<CartItem> = emptyList()
) {
    /** Total seluruh unit produk di dalam keranjang. */
    val totalItems: Int
        get() = items.sumOf { it.quantity }

    /** Total harga seluruh isi keranjang dalam satuan Rupiah utuh. */
    val subtotal: Int
        get() = items.sumOf { it.lineTotal }

    /** Bernilai true apabila belum ada barang di keranjang. */
    val isEmpty: Boolean
        get() = items.isEmpty()

    /**
     * Menambahkan 1 unit produk ke keranjang.
     * Jika sudah ada, jumlahnya bertambah hingga batas maksimal 99.
     */
    fun add(product: Product): Cart {
        val existing = items.find { it.product.id == product.id }
        return if (existing == null) {
            Cart(items = items + CartItem(product = product, quantity = 1))
        } else {
            updateQuantity(product.id, existing.quantity + 1)
        }
    }

    /** Menambah 1 unit untuk produk dengan id tertentu (maksimal 99). */
    fun increment(productId: String): Cart {
        val existing = items.find { it.product.id == productId } ?: return this
        return updateQuantity(productId, existing.quantity + 1)
    }

    /** Mengurangi 1 unit untuk produk dengan id tertentu; dihapus jika menjadi 0. */
    fun decrement(productId: String): Cart {
        val existing = items.find { it.product.id == productId } ?: return this
        return updateQuantity(productId, existing.quantity - 1)
    }

    /**
     * Mengatur jumlah produk secara langsung.
     * Jika jumlah <= 0 item dihapus; jika > 99 dibatasi menjadi 99.
     */
    fun updateQuantity(productId: String, newQuantity: Int): Cart {
        if (newQuantity <= 0) {
            return Cart(items = items.filterNot { it.product.id == productId })
        }
        val clamped = newQuantity.coerceAtMost(MAX_QUANTITY)
        val updatedItems = items.map { item ->
            if (item.product.id == productId) {
                item.copy(quantity = clamped)
            } else {
                item
            }
        }
        return Cart(items = updatedItems)
    }

    /** Menghapus seluruh isi keranjang. */
    fun clear(): Cart = Cart()

    /**
     * Mengubah isi keranjang menjadi teks sederhana berformat "id=jumlah;id2=jumlah2"
     * untuk disimpan secara persisten.
     */
    fun encode(): String {
        return items.joinToString(separator = ITEM_SEPARATOR) { item ->
            "${item.product.id}$KEY_VALUE_SEPARATOR${item.quantity}"
        }
    }

    companion object {
        const val MAX_QUANTITY = 99
        private const val ITEM_SEPARATOR = ";"
        private const val KEY_VALUE_SEPARATOR = "="

        /**
         * Membaca kembali teks hasil encode() menjadi objek Cart berdasarkan daftar katalog.
         * Entri yang rusak, tidak dikenal, atau berjumlah <= 0 diabaikan dengan aman.
         */
        fun decode(
            raw: String,
            catalog: List<Product> = ProductData.products
        ): Cart {
            if (raw.isBlank()) return Cart()

            val productById = catalog.associateBy { it.id }
            val mergedQuantities = LinkedHashMap<String, Int>()

            raw.split(ITEM_SEPARATOR).forEach { entry ->
                val parts = entry.split(KEY_VALUE_SEPARATOR)
                if (parts.size == 2) {
                    val productId = parts[0].trim()
                    val qty = parts[1].trim().toIntOrNull()
                    if (productById.containsKey(productId) && qty != null && qty > 0) {
                        val current = mergedQuantities[productId] ?: 0
                        mergedQuantities[productId] = (current + qty).coerceAtMost(MAX_QUANTITY)
                    }
                }
            }

            val restoredItems = mergedQuantities.mapNotNull { (productId, qty) ->
                productById[productId]?.let { product ->
                    CartItem(product = product, quantity = qty)
                }
            }
            return Cart(items = restoredItems)
        }
    }
}
