package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Pengujian logika immutable Cart (encode/decode, batas maksimal 99, hapus saat 0)
 * dan persistensi CartViewModel ke SharedPreferences.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CartTest {

    private val kopiBiji = ProductData.products[0]
    private val kemplang = ProductData.products[4]

    @Test
    fun `cart bersifat immutable dan menghitung subtotal dengan benar`() {
        val emptyCart = Cart()
        val cart1 = emptyCart.add(kopiBiji)
        val cart2 = cart1.add(kopiBiji).add(kemplang)

        assertTrue(emptyCart.isEmpty)
        assertNotSame(emptyCart, cart1)
        assertNotSame(cart1, cart2)
        assertEquals(1, cart1.totalItems)
        assertEquals(3, cart2.totalItems)
        assertEquals(48000 * 2 + 18000, cart2.subtotal)
    }

    @Test
    fun `mengurangi jumlah hingga 0 menghapus item dari keranjang`() {
        val cart = Cart().add(kopiBiji).add(kemplang)
        val afterDecrement = cart.decrement(kopiBiji.id)

        assertEquals(1, afterDecrement.items.size)
        assertEquals(kemplang.id, afterDecrement.items.first().product.id)
    }

    @Test
    fun `jumlah per produk dibatasi maksimal 99`() {
        var cart = Cart().add(kopiBiji)
        cart = cart.updateQuantity(kopiBiji.id, 150)

        assertEquals(99, cart.items.first().quantity)
        val incrementedAgain = cart.increment(kopiBiji.id)
        assertEquals(99, incrementedAgain.items.first().quantity)
    }

    @Test
    fun `encode dan decode menjaga seluruh isi keranjang`() {
        val original = Cart()
            .add(kopiBiji)
            .add(kopiBiji)
            .add(kemplang)

        val encoded = original.encode()
        val decoded = Cart.decode(encoded, ProductData.products)

        assertEquals(original, decoded)
    }

    @Test
    fun `decode mengabaikan entri tidak valid dan id tidak dikenal`() {
        val decoded = Cart.decode(
            raw = "tidak_ada=3;${kopiBiji.id}=2;rusak;${kemplang.id}=0",
            catalog = ProductData.products
        )

        assertEquals(1, decoded.items.size)
        assertEquals(kopiBiji.id, decoded.items.first().product.id)
        assertEquals(2, decoded.items.first().quantity)
    }

    @Test
    fun `CartViewModel menyimpan dan memulihkan keranjang dari SharedPreferences`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm1 = CartViewModel(app)
        vm1.clearCart()
        vm1.addProduct(kopiBiji)
        vm1.addProduct(kemplang)
        vm1.incrementProduct(kopiBiji.id)

        // Buat instance ViewModel baru untuk menyimulasikan aplikasi dibuka ulang
        val vm2 = CartViewModel(app)
        assertEquals(3, vm2.cart.value.totalItems)
        assertEquals(48000 * 2 + 18000, vm2.cart.value.subtotal)
    }
}
