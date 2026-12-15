package com.example

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit test JVM murni untuk Order.kt: format Rupiah, validasi form,
 * pembuat pesan WhatsApp, dan URL encoder dengan spasi menjadi %20.
 */
class OrderTest {

    private val kopiBiji = ProductData.products[0]
    private val kemplang = ProductData.products[4]

    @Test
    fun `formatRupiah memformat angka bulat dengan pemisah titik`() {
        assertEquals("Rp48.000", formatRupiah(48000))
        assertEquals("Rp18.000", formatRupiah(18000))
        assertEquals("Rp1.250.000", formatRupiah(1250000))
    }

    @Test
    fun `validasi form gagal ketika nama kosong atau kurang dari 3 karakter`() {
        val emptyResult = validateOrderForm("", "Jalan Raden Intan No 10 Lampung")
        assertFalse(emptyResult.isValid)
        assertEquals("Nama wajib diisi", emptyResult.nameError)
        assertNull(emptyResult.addressError)

        val shortResult = validateOrderForm("Bo", "Jalan Raden Intan No 10 Lampung")
        assertFalse(shortResult.isValid)
        assertEquals("Nama minimal 3 karakter", shortResult.nameError)
    }

    @Test
    fun `validasi form gagal ketika alamat kosong atau kurang dari 10 karakter`() {
        val emptyAddress = validateOrderForm("Budi", "")
        assertFalse(emptyAddress.isValid)
        assertEquals("Alamat wajib diisi", emptyAddress.addressError)

        val shortAddress = validateOrderForm("Budi", "Lampung")
        assertFalse(shortAddress.isValid)
        assertEquals("Alamat lengkap minimal 10 karakter", shortAddress.addressError)
    }

    @Test
    fun `validasi form berhasil ketika nama dan alamat memenuhi batas minimal`() {
        val valid = validateOrderForm("  Budi Santoso ", " Jl. Raden Intan No. 12, Lampung ")
        assertTrue(valid.isValid)
        assertNull(valid.nameError)
        assertNull(valid.addressError)
    }

    @Test
    fun `buildWhatsAppOrderMessage menyusun daftar bernomor, subtotal, total, nama, dan alamat`() {
        val cart = Cart().add(kopiBiji).add(kopiBiji).add(kemplang)
        val message = buildWhatsAppOrderMessage(
            cart = cart,
            recipientName = "Sari Dewi",
            fullAddress = "Jl. Kartini No. 5, Bandar Lampung"
        )

        assertTrue(message.contains("Kopi Bukit"))
        assertTrue(message.contains("1. Robusta Sangrai Biji 250 g x2 — Rp96.000"))
        assertTrue(message.contains("2. Kemplang Panggang 150 g x1 — Rp18.000"))
        assertTrue(message.contains("Total: Rp114.000"))
        assertTrue(message.contains("Nama penerima: Sari Dewi"))
        assertTrue(message.contains("Alamat lengkap: Jl. Kartini No. 5, Bandar Lampung"))
    }

    @Test
    fun `buildWhatsAppOrderUrl menggunakan wa_me dan mengencode spasi sebagai persen 20`() {
        val url = buildWhatsAppOrderUrl(
            phoneNumber = Config.WHATSAPP_NUMBER,
            message = "Halo Kopi Bukit\nTotal: Rp48.000"
        )

        assertTrue(url.startsWith("https://wa.me/${Config.WHATSAPP_NUMBER}?text="))
        assertFalse(url.contains("+"))
        assertFalse(url.contains(" "))
        assertTrue(url.contains("Halo%20Kopi%20Bukit%0ATotal%3A%20Rp48.000"))
    }
}
