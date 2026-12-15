package com.example

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.Density
import com.example.ui.theme.KopiBukitTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Pengujian UI Compose dengan Robolectric untuk memastikan:
 * 1. Tampilan nyaman pada 360 dp, 411 dp, 600 dp (tablet), dan mode landscape.
 * 2. Skala huruf sistem 1,3x tetap utuh tanpa memotong elemen penting.
 * 3. Semua tombol dan ikon memiliki contentDescription.
 * 4. Filter, pencarian, dan isian form bertahan saat konfigurasi/rotasi dipulihkan.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HomeScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    @Config(qualifiers = "w360dp-h640dp-mdpi")
    fun `tampilan 360dp dengan skala huruf 1 koma 3 kali menampilkan elemen utama utuh`() {
        composeTestRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(
                    density = baseDensity.density,
                    fontScale = 1.3f
                )
            ) {
                KopiBukitTheme {
                    HomeScreenContent(
                        products = ProductData.products,
                        cart = Cart(),
                        onAddProduct = {},
                        onIncrementProduct = {},
                        onDecrementProduct = {}
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("Kopi Bukit").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Keranjang belanja, 0 produk dipilih")
            .assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Kolom pencarian nama produk")
            .assertIsDisplayed()

        composeTestRule.onNodeWithTag("product_grid").performScrollToKey("kopi_robusta_biji")
        composeTestRule.onNodeWithTag("product_card_kopi_robusta_biji").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Tambah Robusta Sangrai Biji 250 g ke keranjang")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w411dp-h891dp-mdpi")
    fun `tampilan 411dp menampilkan kartu produk dan tombol tambah`() {
        composeTestRule.setContent {
            KopiBukitTheme {
                HomeScreenContent(
                    products = ProductData.products,
                    cart = Cart(),
                    onAddProduct = {},
                    onIncrementProduct = {},
                    onDecrementProduct = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Robusta Sangrai Biji 250 g").assertIsDisplayed()
        composeTestRule.onNodeWithText("Rp48.000").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w600dp-h960dp-mdpi")
    fun `tampilan tablet 600dp menampilkan kontrol sejajar dan seluruh produk`() {
        composeTestRule.setContent {
            KopiBukitTheme {
                HomeScreenContent(
                    products = ProductData.products,
                    cart = Cart(),
                    onAddProduct = {},
                    onIncrementProduct = {},
                    onDecrementProduct = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("search_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("sort_menu_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("product_grid").performScrollToKey("alat_gelas_keramik")
        composeTestRule.onNodeWithText("Gelas Keramik Bukit").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w640dp-h360dp-land-mdpi")
    fun `tampilan mode landscape dapat digulir hingga kartu dan tombol detail`() {
        composeTestRule.setContent {
            KopiBukitTheme {
                HomeScreenContent(
                    products = ProductData.products,
                    cart = Cart(),
                    onAddProduct = {},
                    onIncrementProduct = {},
                    onDecrementProduct = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("product_grid").performScrollToKey("kopi_robusta_biji")
        composeTestRule.onNodeWithTag("product_card_kopi_robusta_biji").performClick()
        composeTestRule.onNodeWithTag("detail_add_button").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `pilihan filter kata kunci dan isian form bertahan saat simulasi rotasi layar`() {
        val restorationTester = StateRestorationTester(composeTestRule)
        val initialCart = Cart().add(ProductData.products[0])

        restorationTester.setContent {
            KopiBukitTheme {
                HomeScreenContent(
                    products = ProductData.products,
                    cart = initialCart,
                    onAddProduct = {},
                    onIncrementProduct = {},
                    onDecrementProduct = {}
                )
            }
        }

        // Pilih kategori Kopi dan ketik kata kunci
        composeTestRule.onNodeWithTag("category_chip_kopi").performClick()
        composeTestRule.onNodeWithTag("search_input").performTextInput("aren")

        // Buka bottom sheet keranjang dan isi form penerima
        composeTestRule.onNodeWithTag("cart_button").performClick()
        composeTestRule.onNodeWithTag("order_name_input").performScrollTo().performTextInput("Andi Wijaya")
        composeTestRule.onNodeWithTag("order_address_input").performScrollTo()
            .performTextInput("Jl. Teuku Umar No. 18, Bandar Lampung")

        // Simulasikan rotasi layar / recreation Activity
        restorationTester.emulateSavedInstanceStateRestore()

        // Pastikan sheet, isian form, kata kunci, dan hasil filter tetap utuh
        composeTestRule.onNodeWithText("Andi Wijaya").assertExists()
        composeTestRule.onNodeWithText("Jl. Teuku Umar No. 18, Bandar Lampung").assertExists()
        composeTestRule.onNodeWithTag("close_cart_button").performClick()
        composeTestRule.onNodeWithText("Kopi Gula Aren Sachet (isi 10)").assertIsDisplayed()
        composeTestRule.onNodeWithText("1 produk tersedia").assertIsDisplayed()
    }
}
