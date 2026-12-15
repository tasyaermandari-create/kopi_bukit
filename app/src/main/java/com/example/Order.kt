package com.example

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/**
 * Hasil validasi form pemesanan sebelum dikirim ke WhatsApp.
 */
data class OrderValidationResult(
    val nameError: String? = null,
    val addressError: String? = null
) {
    val isValid: Boolean
        get() = nameError == null && addressError == null
}

/**
 * Mengubah angka harga bertipe Int menjadi format Rupiah Indonesia (contoh: 48000 -> "Rp48.000").
 */
fun formatRupiah(amount: Int): String {
    val symbols = DecimalFormatSymbols(Locale("id", "ID")).apply {
        groupingSeparator = '.'
    }
    val formatter = DecimalFormat("#,###", symbols)
    return "Rp${formatter.format(amount)}"
}

/**
 * Memvalidasi nama penerima (minimal 3 karakter) dan alamat lengkap (minimal 10 karakter).
 */
fun validateOrderForm(
    recipientName: String,
    fullAddress: String
): OrderValidationResult {
    val trimmedName = recipientName.trim()
    val trimmedAddress = fullAddress.trim()

    val nameError = when {
        trimmedName.isEmpty() -> "Nama wajib diisi"
        trimmedName.length < 3 -> "Nama minimal 3 karakter"
        else -> null
    }

    val addressError = when {
        trimmedAddress.isEmpty() -> "Alamat wajib diisi"
        trimmedAddress.length < 10 -> "Alamat lengkap minimal 10 karakter"
        else -> null
    }

    return OrderValidationResult(
        nameError = nameError,
        addressError = addressError
    )
}

/**
 * Menyusun teks pesan pesanan WhatsApp berisi daftar produk bernomor, jumlah,
 * subtotal tiap item, total, nama penerima, dan alamat lengkap.
 */
fun buildWhatsAppOrderMessage(
    cart: Cart,
    recipientName: String,
    fullAddress: String,
    storeName: String = Config.STORE_NAME
): String {
    val lines = buildString {
        append("Halo ")
        append(storeName)
        append(", saya ingin memesan:\n\n")

        cart.items.forEachIndexed { index, item ->
            append(index + 1)
            append(". ")
            append(item.product.name)
            append(" x")
            append(item.quantity)
            append(" — ")
            append(formatRupiah(item.lineTotal))
            append('\n')
        }

        append("\nTotal: ")
        append(formatRupiah(cart.subtotal))
        append("\n\nNama penerima: ")
        append(recipientName.trim())
        append("\nAlamat lengkap: ")
        append(fullAddress.trim())
    }
    return lines
}

/**
 * Melakukan URL-encoding UTF-8 sesuai RFC 3986 sehingga spasi menjadi %20 (bukan +).
 */
fun encodeUrlPercent(text: String): String {
    val bytes = text.toByteArray(Charsets.UTF_8)
    val hexChars = "0123456789ABCDEF"
    val builder = StringBuilder(bytes.size * 2)

    for (byte in bytes) {
        val code = byte.toInt() and 0xFF
        val ch = code.toChar()
        val isUnreserved = (ch in 'A'..'Z') ||
            (ch in 'a'..'z') ||
            (ch in '0'..'9') ||
            ch == '-' || ch == '_' || ch == '.' || ch == '~'

        if (isUnreserved) {
            builder.append(ch)
        } else {
            builder.append('%')
            builder.append(hexChars[code ushr 4])
            builder.append(hexChars[code and 0x0F])
        }
    }
    return builder.toString()
}

/**
 * Membuat tautan WhatsApp https://wa.me/<nomor>?text=<pesan> dengan pesan ter-encode %20.
 */
fun buildWhatsAppOrderUrl(
    phoneNumber: String = Config.WHATSAPP_NUMBER,
    message: String
): String {
    val digitsOnlyPhone = phoneNumber.filter { it.isDigit() }
    val encodedMessage = encodeUrlPercent(message)
    return "https://wa.me/$digitsOnlyPhone?text=$encodedMessage"
}
