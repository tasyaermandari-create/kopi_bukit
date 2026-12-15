package com.example

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * ViewModel pengelola state keranjang belanja Kopi Bukit.
 * Menyimpan setiap perubahan ke SharedPreferences agar data bertahan saat aplikasi ditutup
 * maupun saat konfigurasi layar berubah.
 */
class CartViewModel(application: Application) : AndroidViewModel(application) {

    private val sharedPreferences = application.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    private val _cart = MutableStateFlow(loadInitialCart())
    val cart: StateFlow<Cart> = _cart.asStateFlow()

    /** Memuat keranjang tersimpan dari SharedPreferences saat ViewModel dibuat. */
    private fun loadInitialCart(): Cart {
        val encoded = sharedPreferences.getString(KEY_CART_ENCODED, "").orEmpty()
        return Cart.decode(encoded, ProductData.products)
    }

    /** Memperbarui state keranjang secara immutable lalu menyimpannya ke SharedPreferences. */
    private inline fun mutateCart(transform: (Cart) -> Cart) {
        _cart.update { currentCart ->
            val nextCart = transform(currentCart)
            sharedPreferences.edit()
                .putString(KEY_CART_ENCODED, nextCart.encode())
                .apply()
            nextCart
        }
    }

    /** Menambahkan 1 unit produk ke dalam keranjang. */
    fun addProduct(product: Product) {
        mutateCart { it.add(product) }
    }

    /** Menambah 1 unit jumlah item di keranjang. */
    fun incrementProduct(productId: String) {
        mutateCart { it.increment(productId) }
    }

    /** Mengurangi 1 unit jumlah item di keranjang (otomatis terhapus jika menjadi 0). */
    fun decrementProduct(productId: String) {
        mutateCart { it.decrement(productId) }
    }

    /** Mengosongkan seluruh isi keranjang. */
    fun clearCart() {
        mutateCart { it.clear() }
    }

    private companion object {
        const val PREFS_NAME = "kopi_bukit_prefs"
        const val KEY_CART_ENCODED = "cart_encoded"
    }
}
