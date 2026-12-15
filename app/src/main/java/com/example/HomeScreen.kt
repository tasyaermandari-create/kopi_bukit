package com.example

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.KopiBukitTheme
import kotlinx.coroutines.launch

/**
 * Layar utama katalog produk UMKM Kopi Bukit yang terhubung dengan CartViewModel.
 */
@Composable
fun HomeScreen(
    products: List<Product> = ProductData.products,
    cartViewModel: CartViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val cart by cartViewModel.cart.collectAsStateWithLifecycle()

    HomeScreenContent(
        products = products,
        cart = cart,
        onAddProduct = cartViewModel::addProduct,
        onIncrementProduct = cartViewModel::incrementProduct,
        onDecrementProduct = cartViewModel::decrementProduct,
        modifier = modifier
    )
}

/**
 * Konten utama layar katalog beserta bottom sheet detail produk, keranjang belanja,
 * dan form pemesanan ke WhatsApp.
 * Seluruh state filter, kata kunci, dan form disimpan dengan rememberSaveable agar aman saat rotasi.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenContent(
    products: List<Product>,
    cart: Cart,
    onAddProduct: (Product) -> Unit,
    onIncrementProduct: (String) -> Unit,
    onDecrementProduct: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Kategori filter aktif (null berarti menampilkan semua produk)
    var selectedCategory by rememberSaveable { mutableStateOf<Category?>(null) }
    // Kata kunci pencarian nama produk yang bereaksi langsung saat mengetik
    var searchQuery by rememberSaveable { mutableStateOf("") }
    // Pilihan urutan produk yang aktif
    var sortOption by rememberSaveable { mutableStateOf(SortOption.DEFAULT) }
    // Status buka/tutup bottom sheet keranjang dan id produk yang sedang dilihat detailnya
    var showCartSheet by rememberSaveable { mutableStateOf(false) }
    var selectedProductId by rememberSaveable { mutableStateOf<String?>(null) }

    // Data form pengiriman disimpan dengan rememberSaveable agar tidak hilang saat layar diputar
    var recipientName by rememberSaveable { mutableStateOf("") }
    var fullAddress by rememberSaveable { mutableStateOf("") }
    var nameError by rememberSaveable { mutableStateOf<String?>(null) }
    var addressError by rememberSaveable { mutableStateOf<String?>(null) }
    var whatsAppErrorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    val selectedProduct = remember(products, selectedProductId) {
        products.find { it.id == selectedProductId }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current

    // Daftar produk hasil gabungan kategori, pencarian, dan pengurutan dari Catalog.kt
    val displayedProducts = remember(products, selectedCategory, searchQuery, sortOption) {
        filterProducts(
            products = products,
            selectedCategory = selectedCategory,
            query = searchQuery,
            sortOption = sortOption
        )
    }

    val cartLabel = stringResource(id = R.string.cart_button_label, cart.totalItems)
    val cartDescription = stringResource(id = R.string.cart_button_cd, cart.totalItems)
    val whatsAppNotFoundMessage = stringResource(id = R.string.whatsapp_not_found_message)

    val showAddedSnackbar: (String) -> Unit = { addedMessage ->
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = addedMessage,
                duration = SnackbarDuration.Short
            )
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            // Header fleksibel yang dapat melebar vertikal saat huruf sistem diperbesar 1,3x
            StoreTopBar(
                cartLabel = cartLabel,
                cartDescription = cartDescription,
                onCartClick = {
                    whatsAppErrorMessage = null
                    showCartSheet = true
                }
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(14.dp)
                )
            }
        }
    ) { innerPadding ->
        // Kontrol pencarian, filter, spanduk, dan kartu berada di dalam satu LazyVerticalGrid
        // sehingga mode landscape tetap leluasa digulir dan kolom pencarian tidak kehilangan fokus.
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 156.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("product_grid"),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 4.dp,
                bottom = 24.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Item kontrol selalu terpasang dengan key tetap agar input pencarian tidak kehilangan fokus
            item(
                key = "catalog_controls_section",
                span = { GridItemSpan(maxLineSpan) }
            ) {
                CatalogControlsSection(
                    searchQuery = searchQuery,
                    onSearchQueryChange = { searchQuery = it },
                    onSearchDone = { focusManager.clearFocus() },
                    selectedCategory = selectedCategory,
                    onSelectCategory = { selectedCategory = it },
                    sortOption = sortOption,
                    onSelectSortOption = { sortOption = it },
                    resultCount = displayedProducts.size
                )
            }

            if (displayedProducts.isEmpty()) {
                item(
                    key = "empty_search_section",
                    span = { GridItemSpan(maxLineSpan) }
                ) {
                    EmptySearchState(
                        onReset = {
                            searchQuery = ""
                            selectedCategory = null
                            sortOption = SortOption.DEFAULT
                            focusManager.clearFocus()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp)
                    )
                }
            } else {
                // Tampilkan spanduk hangat ketika katalog dalam kondisi awal tanpa pencarian/filter
                if (searchQuery.isBlank() && selectedCategory == null && sortOption == SortOption.DEFAULT) {
                    item(
                        key = "warm_banner_section",
                        span = { GridItemSpan(maxLineSpan) }
                    ) {
                        StoreWarmBanner()
                    }
                }

                // Kartu produk dalam grid responsif (2 kolom pada 360-411 dp, 3+ kolom pada >= 600 dp)
                items(
                    items = displayedProducts,
                    key = { product -> product.id }
                ) { product ->
                    val addedMessage = stringResource(
                        id = R.string.snackbar_added_to_cart,
                        product.name
                    )
                    ProductCard(
                        product = product,
                        onCardClick = { selectedProductId = product.id },
                        onAddClick = {
                            onAddProduct(product)
                            showAddedSnackbar(addedMessage)
                        }
                    )
                }
            }
        }
    }

    // Bottom sheet detail produk ketika kartu produk diketuk
    if (selectedProduct != null) {
        val detailSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val addedMessage = stringResource(id = R.string.snackbar_added_to_cart, selectedProduct.name)

        ModalBottomSheet(
            onDismissRequest = { selectedProductId = null },
            sheetState = detailSheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            ProductDetailSheetContent(
                product = selectedProduct,
                onDismiss = { selectedProductId = null },
                onAddToCart = {
                    onAddProduct(selectedProduct)
                    selectedProductId = null
                    showAddedSnackbar(addedMessage)
                }
            )
        }
    }

    // Bottom sheet keranjang belanja dan checkout WhatsApp
    if (showCartSheet) {
        val cartSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

        ModalBottomSheet(
            onDismissRequest = { showCartSheet = false },
            sheetState = cartSheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            CartSheetContent(
                cart = cart,
                recipientName = recipientName,
                fullAddress = fullAddress,
                nameError = nameError,
                addressError = addressError,
                whatsAppErrorMessage = whatsAppErrorMessage,
                onRecipientNameChange = {
                    recipientName = it
                    nameError = null
                    whatsAppErrorMessage = null
                },
                onFullAddressChange = {
                    fullAddress = it
                    addressError = null
                    whatsAppErrorMessage = null
                },
                onIncrement = onIncrementProduct,
                onDecrement = onDecrementProduct,
                onOrderViaWhatsApp = {
                    val validation = validateOrderForm(recipientName, fullAddress)
                    nameError = validation.nameError
                    addressError = validation.addressError

                    if (validation.isValid) {
                        whatsAppErrorMessage = null
                        val message = buildWhatsAppOrderMessage(
                            cart = cart,
                            recipientName = recipientName,
                            fullAddress = fullAddress,
                            storeName = Config.STORE_NAME
                        )
                        val whatsAppUrl = buildWhatsAppOrderUrl(
                            phoneNumber = Config.WHATSAPP_NUMBER,
                            message = message
                        )
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(whatsAppUrl))
                        try {
                            context.startActivity(intent)
                        } catch (_: ActivityNotFoundException) {
                            whatsAppErrorMessage = whatsAppNotFoundMessage
                        }
                    }
                },
                onDismiss = { showCartSheet = false }
            )
        }
    }
}

/**
 * Header toko yang fleksibel menyesuaikan tinggi teks saat ukuran huruf sistem diperbesar 1,3x
 * tanpa memotong judul maupun tombol Keranjang pada layar selebar 360 dp.
 */
@Composable
private fun StoreTopBar(
    cartLabel: String,
    cartDescription: String,
    onCartClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .defaultMinSize(minHeight = 64.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.LocalCafe,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = Config.STORE_NAME,
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(id = R.string.store_tagline),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Tombol teks Keranjang (N) dengan target sentuh minimal 48 dp
            TextButton(
                onClick = onCartClick,
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("cart_button")
                    .semantics { contentDescription = cartDescription },
                colors = ButtonDefaults.textButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ShoppingBag,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                AnimatedContent(
                    targetState = cartLabel,
                    label = "cart_count_animation"
                ) { label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        softWrap = false
                    )
                }
            }
        }
    }
}

/**
 * Konten bottom sheet detail produk berisi emoji, kategori, nama, harga, deskripsi lengkap,
 * dan tombol "Tambah ke keranjang". Menggunakan verticalScroll agar aman pada mode landscape.
 */
@Composable
private fun ProductDetailSheetContent(
    product: Product,
    onDismiss: () -> Unit,
    onAddToCart: () -> Unit
) {
    val emojiBackdrop = categoryBackdropColor(product.category)
    val categoryColor = categoryAccentColor(product.category)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(start = 20.dp, end = 20.dp, bottom = 24.dp)
            .testTag("product_detail_sheet"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Baris atas: label kategori dan tombol tutup
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = categoryColor.copy(alpha = 0.12f)
            ) {
                Text(
                    text = "${product.category.badgeEmoji} ${product.category.displayName}",
                    style = MaterialTheme.typography.labelLarge,
                    color = categoryColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }

            IconButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("close_detail_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(id = R.string.detail_close_cd),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Wadah emoji produk berukuran besar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 112.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(emojiBackdrop)
                .padding(vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = product.emoji,
                fontSize = 56.sp,
                modifier = Modifier.clearAndSetSemantics { }
            )
        }

        // Nama produk dan harga Rupiah
        Text(
            text = product.name,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface
        )

        Text(
            text = formatRupiah(product.price),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        // Deskripsi lengkap produk
        Text(
            text = product.description,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Tombol utama Tambah ke keranjang
        Button(
            onClick = onAddToCart,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 52.dp)
                .testTag("detail_add_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Icon(
                imageVector = Icons.Rounded.AddShoppingCart,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(id = R.string.add_to_cart_detail_label),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

/**
 * Konten bottom sheet keranjang belanja berisi daftar item dengan tombol minus/plus,
 * subtotal dalam Rupiah, form Nama penerima & Alamat lengkap, serta tombol Pesan lewat WhatsApp.
 */
@Composable
private fun CartSheetContent(
    cart: Cart,
    recipientName: String,
    fullAddress: String,
    nameError: String?,
    addressError: String?,
    whatsAppErrorMessage: String?,
    onRecipientNameChange: (String) -> Unit,
    onFullAddressChange: (String) -> Unit,
    onIncrement: (String) -> Unit,
    onDecrement: (String) -> Unit,
    onOrderViaWhatsApp: () -> Unit,
    onDismiss: () -> Unit
) {
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
            .testTag("cart_bottom_sheet"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header bottom sheet keranjang
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.cart_sheet_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (!cart.isEmpty) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = stringResource(id = R.string.cart_item_count_badge, cart.totalItems),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            IconButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("close_cart_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(id = R.string.cart_close_cd),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        if (cart.isEmpty) {
            // Pesan ketika keranjang kosong (digulir bila layar pendek pada mode landscape)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 24.dp, horizontal = 12.dp)
                    .testTag("cart_empty_state"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.ShoppingBag,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Text(
                    text = stringResource(id = R.string.cart_empty_message),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            // Seluruh isi keranjang + subtotal + form + tombol WhatsApp digulir bersama
            // agar tetap nyaman diisi saat keyboard muncul atau saat mode landscape
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .testTag("cart_items_list"),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(
                    items = cart.items,
                    key = { item -> item.product.id }
                ) { item ->
                    CartItemRow(
                        item = item,
                        onIncrement = { onIncrement(item.product.id) },
                        onDecrement = { onDecrement(item.product.id) }
                    )
                }

                item(key = "subtotal_section") {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(id = R.string.cart_subtotal_label),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = formatRupiah(cart.subtotal),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.testTag("cart_subtotal")
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }

                item(key = "checkout_form_section") {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(id = R.string.order_section_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        // Kolom input Nama penerima (minimal 3 karakter)
                        OutlinedTextField(
                            value = recipientName,
                            onValueChange = onRecipientNameChange,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("order_name_input"),
                            label = {
                                Text(text = stringResource(id = R.string.recipient_name_label))
                            },
                            placeholder = {
                                Text(text = stringResource(id = R.string.recipient_name_placeholder))
                            },
                            isError = nameError != null,
                            supportingText = nameError?.let { errorText ->
                                {
                                    Text(
                                        text = errorText,
                                        modifier = Modifier.testTag("order_name_error")
                                    )
                                }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Next
                            ),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.background,
                                unfocusedContainerColor = MaterialTheme.colorScheme.background,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                            )
                        )

                        // Kolom input Alamat lengkap (minimal 10 karakter)
                        OutlinedTextField(
                            value = fullAddress,
                            onValueChange = onFullAddressChange,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("order_address_input"),
                            label = {
                                Text(text = stringResource(id = R.string.recipient_address_label))
                            },
                            placeholder = {
                                Text(text = stringResource(id = R.string.recipient_address_placeholder))
                            },
                            isError = addressError != null,
                            supportingText = addressError?.let { errorText ->
                                {
                                    Text(
                                        text = errorText,
                                        modifier = Modifier.testTag("order_address_error")
                                    )
                                }
                            },
                            minLines = 2,
                            maxLines = 4,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Sentences,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { focusManager.clearFocus() }
                            ),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.background,
                                unfocusedContainerColor = MaterialTheme.colorScheme.background,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                            )
                        )

                        // Pesan ramah apabila ActivityNotFoundException terjadi saat membuka WhatsApp
                        if (whatsAppErrorMessage != null) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("whatsapp_error_banner")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WarningAmber,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = whatsAppErrorMessage,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                            }
                        }

                        // Tombol kirim pesanan ke WhatsApp
                        Button(
                            onClick = {
                                focusManager.clearFocus()
                                onOrderViaWhatsApp()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 52.dp)
                                .testTag("whatsapp_order_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(id = R.string.whatsapp_order_button),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Satu baris item di dalam keranjang belanja dengan pengatur jumlah minus dan plus.
 * Menggunakan FlowRow untuk harga item dan tombol angka agar aman pada skala huruf 1,3x.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CartItemRow(
    item: CartItem,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    val decreaseCd = stringResource(id = R.string.cart_decrease_cd, item.product.name)
    val increaseCd = stringResource(id = R.string.cart_increase_cd, item.product.name)
    val qtyCd = stringResource(id = R.string.cart_qty_cd, item.product.name, item.quantity)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cart_item_${item.product.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Emoji produk
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(categoryBackdropColor(item.product.category)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = item.product.emoji,
                    fontSize = 24.sp,
                    modifier = Modifier.clearAndSetSemantics { }
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = item.product.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = formatRupiah(item.product.price),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = formatRupiah(item.lineTotal),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )

                    // Kontrol jumlah minus dan plus (hapus saat 0, maksimal 99 per produk)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onDecrement,
                                modifier = Modifier
                                    .testTag("cart_minus_${item.product.id}")
                                    .semantics { contentDescription = decreaseCd }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Remove,
                                    contentDescription = decreaseCd,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Text(
                                text = item.quantity.toString(),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .widthIn(min = 24.dp)
                                    .testTag("cart_qty_${item.product.id}")
                                    .semantics { contentDescription = qtyCd }
                            )

                            IconButton(
                                onClick = onIncrement,
                                enabled = item.quantity < Cart.MAX_QUANTITY,
                                modifier = Modifier
                                    .testTag("cart_plus_${item.product.id}")
                                    .semantics { contentDescription = increaseCd }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = increaseCd,
                                    tint = if (item.quantity < Cart.MAX_QUANTITY) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                    },
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Panel kontrol di atas grid produk: kolom pencarian nama, chip kategori, dan menu urutan.
 * Menyesuaikan susunan secara otomatis pada layar tablet (>= 540 dp) atau mode landscape.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CatalogControlsSection(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSearchDone: () -> Unit,
    selectedCategory: Category?,
    onSelectCategory: (Category?) -> Unit,
    sortOption: SortOption,
    onSelectSortOption: (SortOption) -> Unit,
    resultCount: Int
) {
    val searchFieldDescription = stringResource(id = R.string.search_field_cd)

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val isWideLayout = maxWidth >= 540.dp

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (isWideLayout) {
                // Pada tablet >= 600 dp atau landscape lebar, kolom cari dan menu urut sejajar rapi
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SearchInputField(
                        searchQuery = searchQuery,
                        onSearchQueryChange = onSearchQueryChange,
                        onSearchDone = onSearchDone,
                        searchFieldDescription = searchFieldDescription,
                        modifier = Modifier.weight(1f)
                    )
                    SortDropdownMenu(
                        selectedSortOption = sortOption,
                        onSelectSortOption = onSelectSortOption
                    )
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CategoryFilterRow(
                        selectedCategory = selectedCategory,
                        onSelectCategory = onSelectCategory
                    )
                    Text(
                        text = stringResource(id = R.string.product_count_label, resultCount),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                }
            } else {
                // Pada layar HP 360-411 dp, susun bertumpuk dengan FlowRow agar bebas terpotong di 1,3x
                SearchInputField(
                    searchQuery = searchQuery,
                    onSearchQueryChange = onSearchQueryChange,
                    onSearchDone = onSearchDone,
                    searchFieldDescription = searchFieldDescription,
                    modifier = Modifier.fillMaxWidth()
                )

                CategoryFilterRow(
                    selectedCategory = selectedCategory,
                    onSelectCategory = onSelectCategory
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(id = R.string.product_count_label, resultCount),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                    SortDropdownMenu(
                        selectedSortOption = sortOption,
                        onSelectSortOption = onSelectSortOption
                    )
                }
            }
        }
    }
}

/**
 * Kolom input pencarian nama produk dengan tombol hapus yang dapat diakses pembaca layar.
 */
@Composable
private fun SearchInputField(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSearchDone: () -> Unit,
    searchFieldDescription: String,
    modifier: Modifier = Modifier
) {
    val clearSearchDescription = stringResource(id = R.string.clear_search_cd)

    OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchQueryChange,
        modifier = modifier
            .testTag("search_input")
            .semantics { contentDescription = searchFieldDescription },
        placeholder = {
            Text(
                text = stringResource(id = R.string.search_placeholder),
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        trailingIcon = {
            if (searchQuery.isNotEmpty()) {
                IconButton(
                    onClick = { onSearchQueryChange("") },
                    modifier = Modifier
                        .testTag("clear_search_button")
                        .semantics { contentDescription = clearSearchDescription }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = clearSearchDescription,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearchDone() }),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
        )
    )
}

/**
 * Tombol dropdown untuk memilih urutan produk: Urutan awal, Harga terendah, Harga tertinggi, Nama A–Z.
 */
@Composable
private fun SortDropdownMenu(
    selectedSortOption: SortOption,
    onSelectSortOption: (SortOption) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val sortMenuDescription = stringResource(id = R.string.sort_menu_cd, selectedSortOption.label)

    Box {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag("sort_menu_button")
                .semantics { contentDescription = sortMenuDescription },
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                contentColor = MaterialTheme.colorScheme.onSurface
            ),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Sort,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = selectedSortOption.label,
                style = MaterialTheme.typography.labelLarge
            )
            Spacer(modifier = Modifier.width(2.dp))
            Icon(
                imageVector = Icons.Rounded.ArrowDropDown,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(14.dp)
        ) {
            SortOption.entries.forEach { option ->
                val isSelected = option == selectedSortOption
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option.label,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    },
                    trailingIcon = {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    },
                    onClick = {
                        onSelectSortOption(option)
                        expanded = false
                    },
                    modifier = Modifier.testTag("sort_option_${option.name.lowercase()}")
                )
            }
        }
    }
}

/**
 * Tampilan saat tidak ada produk yang cocok dengan kata kunci pencarian maupun kategori.
 */
@Composable
private fun EmptySearchState(
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .testTag("empty_search_state")
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.SearchOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Text(
                    text = stringResource(id = R.string.empty_search_message),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Button(
                    onClick = onReset,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("reset_filter_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(
                        text = stringResource(id = R.string.reset_filter_label),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

/**
 * Spanduk pembuka bernuansa hangat dengan siluet bukit Lampung yang digambar di Canvas.
 */
@Composable
private fun StoreWarmBanner() {
    val primaryColor = MaterialTheme.colorScheme.primary
    val containerStart = MaterialTheme.colorScheme.primaryContainer
    val containerEnd = MaterialTheme.colorScheme.secondaryContainer

    Surface(
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(containerStart, containerEnd)
                    )
                )
                .fillMaxWidth()
        ) {
            // Ornamen siluet perbukitan Lampung di latar spanduk
            Canvas(modifier = Modifier.matchParentSize()) {
                val hillPath = Path().apply {
                    moveTo(0f, size.height)
                    lineTo(0f, size.height * 0.72f)
                    quadraticTo(
                        size.width * 0.28f,
                        size.height * 0.42f,
                        size.width * 0.56f,
                        size.height * 0.68f
                    )
                    quadraticTo(
                        size.width * 0.78f,
                        size.height * 0.85f,
                        size.width,
                        size.height * 0.45f
                    )
                    lineTo(size.width, size.height)
                    close()
                }
                drawPath(
                    path = hillPath,
                    color = primaryColor.copy(alpha = 0.09f)
                )
            }

            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.catalog_banner_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = stringResource(id = R.string.catalog_banner_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

/**
 * Baris chip horizontal untuk menyaring produk berdasarkan kategori.
 * Chip aktif menggunakan warna utama cokelat kopi agar kontras dengan chip lain.
 */
@Composable
private fun CategoryFilterRow(
    selectedCategory: Category?,
    onSelectCategory: (Category?) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 2.dp)
    ) {
        item {
            FilterChip(
                selected = selectedCategory == null,
                onClick = { onSelectCategory(null) },
                label = {
                    Text(
                        text = stringResource(id = R.string.filter_all),
                        style = MaterialTheme.typography.labelLarge
                    )
                },
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("category_chip_all"),
                shape = RoundedCornerShape(14.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    labelColor = MaterialTheme.colorScheme.onSurface
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selectedCategory == null,
                    borderColor = MaterialTheme.colorScheme.outlineVariant
                )
            )
        }

        items(Category.entries) { category ->
            val isSelected = selectedCategory == category
            FilterChip(
                selected = isSelected,
                onClick = { onSelectCategory(category) },
                label = {
                    Text(
                        text = "${category.badgeEmoji} ${category.displayName}",
                        style = MaterialTheme.typography.labelLarge
                    )
                },
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("category_chip_${category.name.lowercase()}"),
                shape = RoundedCornerShape(14.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    labelColor = MaterialTheme.colorScheme.onSurface
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = MaterialTheme.colorScheme.outlineVariant
                )
            )
        }
    }
}

/**
 * Kartu produk Kopi Bukit berisi wadah emoji, label kategori, nama produk,
 * deskripsi singkat, harga berformat Rupiah, dan tombol Tambah.
 * Teks nama dan deskripsi tidak dipotong agar tetap utuh saat skala huruf diperbesar 1,3x.
 */
@Composable
private fun ProductCard(
    product: Product,
    onCardClick: () -> Unit,
    onAddClick: () -> Unit
) {
    val emojiBackdrop = categoryBackdropColor(product.category)
    val categoryColor = categoryAccentColor(product.category)
    val cardDescription = stringResource(id = R.string.product_card_cd, product.name)
    val addButtonDescription = stringResource(id = R.string.add_button_cd, product.name)

    Card(
        onClick = onCardClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("product_card_${product.id}")
            .semantics { contentDescription = cardDescription },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Wadah emoji sebagai pengganti foto produk dengan nuansa lembut
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 88.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(emojiBackdrop)
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = product.emoji,
                    fontSize = 42.sp,
                    modifier = Modifier.clearAndSetSemantics { }
                )
            }

            // Label kategori produk dengan kontras memadai
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = categoryColor.copy(alpha = 0.12f)
            ) {
                Text(
                    text = product.category.displayName,
                    style = MaterialTheme.typography.labelMedium,
                    color = categoryColor,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }

            // Nama produk utuh tanpa terpotong elipsis
            Text(
                text = product.name,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                minLines = 2
            )

            // Deskripsi singkat satu kalimat utuh
            Text(
                text = product.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Harga dalam format Rupiah utuh (contoh: Rp48.000)
            Text(
                text = formatRupiah(product.price),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            // Tombol Tambah dengan ukuran sentuh minimal 48 dp
            Button(
                onClick = onAddClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("add_button_${product.id}")
                    .semantics { contentDescription = addButtonDescription },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(id = R.string.add_button_label),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun categoryBackdropColor(category: Category): Color = when (category) {
    Category.KOPI -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
    Category.CAMILAN -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.75f)
    Category.PERALATAN -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.75f)
}

@Composable
private fun categoryAccentColor(category: Category): Color = when (category) {
    Category.KOPI -> MaterialTheme.colorScheme.primary
    Category.CAMILAN -> MaterialTheme.colorScheme.secondary
    Category.PERALATAN -> MaterialTheme.colorScheme.tertiary
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun HomeScreenPreview() {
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

@Preview(showBackground = true, widthDp = 600)
@Composable
private fun HomeScreenTabletPreview() {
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
