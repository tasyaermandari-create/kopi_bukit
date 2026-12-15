package com.example

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit test JVM murni untuk menguji fungsi filterProducts pada Catalog.kt.
 */
class CatalogTest {

    private val sampleProducts = ProductData.products

    @Test
    fun `filter semua tanpa query mengembalikan urutan awal`() {
        val result = filterProducts(
            products = sampleProducts,
            selectedCategory = null,
            query = "",
            sortOption = SortOption.DEFAULT
        )
        assertEquals(sampleProducts, result)
    }

    @Test
    fun `pencarian tidak membedakan huruf besar dan kecil`() {
        val result = filterProducts(
            products = sampleProducts,
            selectedCategory = null,
            query = "rObUsTa",
            sortOption = SortOption.DEFAULT
        )
        assertEquals(2, result.size)
        assertTrue(result.all { it.name.contains("Robusta", ignoreCase = true) })
    }

    @Test
    fun `filter kategori camilan dan urutkan harga terendah bekerja bersamaan`() {
        val result = filterProducts(
            products = sampleProducts,
            selectedCategory = Category.CAMILAN,
            query = "",
            sortOption = SortOption.PRICE_LOW_TO_HIGH
        )
        assertEquals(listOf(18000, 20000, 22000), result.map { it.price })
        assertTrue(result.all { it.category == Category.CAMILAN })
    }

    @Test
    fun `kombinasi kategori pencarian dan urutkan nama A sampai Z`() {
        val result = filterProducts(
            products = sampleProducts,
            selectedCategory = Category.CAMILAN,
            query = "keripik",
            sortOption = SortOption.NAME_ASC
        )
        assertEquals(
            listOf("Keripik Pisang Cokelat 200 g", "Keripik Tempe Pedas 180 g"),
            result.map { it.name }
        )
    }

    @Test
    fun `urutkan harga tertinggi menempatkan produk termahal di awal`() {
        val result = filterProducts(
            products = sampleProducts,
            selectedCategory = Category.KOPI,
            query = "",
            sortOption = SortOption.PRICE_HIGH_TO_LOW
        )
        assertEquals(listOf(48000, 45000, 32000), result.map { it.price })
    }

    @Test
    fun `pencarian tanpa hasil mengembalikan daftar kosong`() {
        val result = filterProducts(
            products = sampleProducts,
            selectedCategory = Category.PERALATAN,
            query = "espresso",
            sortOption = SortOption.DEFAULT
        )
        assertTrue(result.isEmpty())
    }
}
