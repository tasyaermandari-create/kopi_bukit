package com.example

/**
 * Sumber data lokal katalog produk khas Lampung dari UMKM Kopi Bukit.
 */
object ProductData {
    val products: List<Product> = listOf(
        // Kategori Kopi
        Product(
            id = "kopi_robusta_biji",
            name = "Robusta Sangrai Biji 250 g",
            category = Category.KOPI,
            price = 48000,
            description = "Biji kopi robusta pilihan dari dataran tinggi Lampung yang disangrai medium beraroma cokelat hangat.",
            emoji = "☕"
        ),
        Product(
            id = "kopi_robusta_bubuk",
            name = "Robusta Bubuk Halus 250 g",
            category = Category.KOPI,
            price = 45000,
            description = "Kopi robusta giling halus siap seduh tubruk dengan rasa tebal dan sentuhan manis karamel alami.",
            emoji = "🌰"
        ),
        Product(
            id = "kopi_gula_aren",
            name = "Kopi Gula Aren Sachet (isi 10)",
            category = Category.KOPI,
            price = 32000,
            description = "Racikan praktis kopi robusta Lampung dan gula aren murni dalam sepuluh kemasan siap seduh.",
            emoji = "🍯"
        ),

        // Kategori Camilan
        Product(
            id = "camilan_keripik_pisang",
            name = "Keripik Pisang Cokelat 200 g",
            category = Category.CAMILAN,
            price = 22000,
            description = "Irisan pisang kepok renyah berbalut bubuk cokelat manis yang menjadi oleh-oleh favorit khas Lampung.",
            emoji = "🍌"
        ),
        Product(
            id = "camilan_kemplang",
            name = "Kemplang Panggang 150 g",
            category = Category.CAMILAN,
            price = 18000,
            description = "Kerupuk ikan tenggiri gurih yang dipanggang tanpa minyak untuk teman santai menikmati secangkir kopi.",
            emoji = "🍘"
        ),
        Product(
            id = "camilan_keripik_tempe",
            name = "Keripik Tempe Pedas 180 g",
            category = Category.CAMILAN,
            price = 20000,
            description = "Keripik tempe kedelai renyah dengan bumbu cabai dan daun jeruk yang gurih serta menggugah selera.",
            emoji = "🌶️"
        ),

        // Kategori Peralatan
        Product(
            id = "alat_gelas_keramik",
            name = "Gelas Keramik Bukit",
            category = Category.PERALATAN,
            price = 35000,
            description = "Cangkir keramik buatan tangan bertekstur alami yang menjaga kehangatan seduhan kopi lebih lama.",
            emoji = "🏺"
        ),
        Product(
            id = "alat_saringan_tubruk",
            name = "Saringan Kopi Tubruk",
            category = Category.PERALATAN,
            price = 28000,
            description = "Saringan kawat halus tahan karat untuk menghasilkan seduhan kopi tubruk yang bersih dan nikmat.",
            emoji = "🥄"
        )
    )
}
