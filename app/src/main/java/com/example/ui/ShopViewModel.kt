package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BanglaFormatters
import com.example.data.SampleCatalog
import com.example.data.ShopConstants
import com.example.data.UserPreferencesRepository
import com.example.model.CartItem
import com.example.model.CheckoutFormState
import com.example.model.CustomerProfile
import com.example.model.DeliveryOption
import com.example.model.OrderRecord
import com.example.model.Product
import com.example.model.ProductCategory
import com.example.model.PromoBanner
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ShopUiState(
    val banners: List<PromoBanner> = SampleCatalog.banners,
    val allProducts: List<Product> = SampleCatalog.products,
    val featuredProducts: List<Product> = SampleCatalog.products.filter { it.isFeatured },
    val searchQuery: String = "",
    val selectedCategory: ProductCategory? = null,
    val filteredProducts: List<Product> = SampleCatalog.products,
    val cartItems: List<CartItem> = emptyList(),
    val deliveryOption: DeliveryOption = DeliveryOption.INSIDE_CITY,
    val customerProfile: CustomerProfile = CustomerProfile(),
    val checkoutForm: CheckoutFormState = CheckoutFormState(),
    val orderHistory: List<OrderRecord> = emptyList(),
    val lastConfirmedOrder: OrderRecord? = null
) {
    val totalCartQuantity: Int
        get() = cartItems.sumOf { it.quantity }

    val subtotalBdt: Int
        get() = cartItems.sumOf { it.lineTotalBdt }

    val deliveryChargeBdt: Int
        get() = if (cartItems.isEmpty()) 0 else deliveryOption.chargeBdt

    val grandTotalBdt: Int
        get() = subtotalBdt + deliveryChargeBdt
}

class ShopViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencesRepository = UserPreferencesRepository(application.applicationContext)

    private val searchQueryFlow = MutableStateFlow("")
    private val selectedCategoryFlow = MutableStateFlow<ProductCategory?>(null)
    private val cartItemsFlow = MutableStateFlow<List<CartItem>>(emptyList())
    private val deliveryOptionFlow = MutableStateFlow(DeliveryOption.INSIDE_CITY)
    private val checkoutFormFlow = MutableStateFlow(CheckoutFormState())
    private val lastConfirmedOrderFlow = MutableStateFlow<OrderRecord?>(null)
    private var hasPreFilledCheckout = false

    val uiState: StateFlow<ShopUiState> = combine(
        searchQueryFlow,
        selectedCategoryFlow,
        cartItemsFlow,
        deliveryOptionFlow,
        checkoutFormFlow,
        preferencesRepository.customerProfile,
        preferencesRepository.orderHistory,
        lastConfirmedOrderFlow
    ) { values ->
        val query = values[0] as String
        val category = values[1] as ProductCategory?
        val cart = values[2] as List<CartItem>
        val delivery = values[3] as DeliveryOption
        val form = values[4] as CheckoutFormState
        val profile = values[5] as CustomerProfile
        val history = values[6] as List<OrderRecord>
        val lastOrder = values[7] as OrderRecord?

        val trimmed = query.trim()
        val filtered = SampleCatalog.products.filter { product ->
            val matchesCategory = category == null || product.category == category
            val matchesQuery = trimmed.isEmpty() ||
                product.nameBn.contains(trimmed, ignoreCase = true) ||
                product.descriptionBn.contains(trimmed, ignoreCase = true) ||
                product.category.titleBn.contains(trimmed, ignoreCase = true) ||
                product.shortTagBn.contains(trimmed, ignoreCase = true)
            matchesCategory && matchesQuery
        }

        ShopUiState(
            searchQuery = query,
            selectedCategory = category,
            filteredProducts = filtered,
            cartItems = cart,
            deliveryOption = delivery,
            customerProfile = profile,
            checkoutForm = form,
            orderHistory = history,
            lastConfirmedOrder = lastOrder
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ShopUiState()
    )

    init {
        viewModelScope.launch {
            preferencesRepository.customerProfile.collect { profile ->
                if (!hasPreFilledCheckout && (profile.name.isNotBlank() || profile.mobile.isNotBlank() || profile.address.isNotBlank())) {
                    hasPreFilledCheckout = true
                    checkoutFormFlow.update { current ->
                        current.copy(
                            name = current.name.ifBlank { profile.name },
                            mobile = current.mobile.ifBlank { profile.mobile },
                            address = current.address.ifBlank { profile.address }
                        )
                    }
                }
            }
        }
    }

    fun getProductById(productId: String): Product? =
        SampleCatalog.products.find { it.id == productId }

    fun updateSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    fun selectCategory(category: ProductCategory?) {
        selectedCategoryFlow.value = category
    }

    fun addToCart(product: Product, quantity: Int = 1) {
        if (quantity <= 0) return
        cartItemsFlow.update { current ->
            val existing = current.find { it.product.id == product.id }
            if (existing != null) {
                current.map {
                    if (it.product.id == product.id) it.copy(quantity = it.quantity + quantity) else it
                }
            } else {
                current + CartItem(product = product, quantity = quantity)
            }
        }
    }

    fun incrementCartItem(productId: String) {
        cartItemsFlow.update { current ->
            current.map {
                if (it.product.id == productId) it.copy(quantity = it.quantity + 1) else it
            }
        }
    }

    fun decrementCartItem(productId: String) {
        cartItemsFlow.update { current ->
            current.mapNotNull { item ->
                if (item.product.id == productId) {
                    if (item.quantity > 1) item.copy(quantity = item.quantity - 1) else null
                } else {
                    item
                }
            }
        }
    }

    fun removeCartItem(productId: String) {
        cartItemsFlow.update { current ->
            current.filterNot { it.product.id == productId }
        }
    }

    fun selectDeliveryOption(option: DeliveryOption) {
        deliveryOptionFlow.value = option
    }

    fun updateCheckoutName(value: String) {
        checkoutFormFlow.update { it.copy(name = value, nameError = null) }
    }

    fun updateCheckoutMobile(value: String) {
        checkoutFormFlow.update { it.copy(mobile = value, mobileError = null) }
    }

    fun updateCheckoutAddress(value: String) {
        checkoutFormFlow.update { it.copy(address = value, addressError = null) }
    }

    fun updateCheckoutNote(value: String) {
        checkoutFormFlow.update { it.copy(note = value) }
    }

    fun saveProfileInfo(name: String, mobile: String, address: String) {
        viewModelScope.launch {
            val profile = CustomerProfile(
                name = name.trim(),
                mobile = mobile.trim(),
                address = address.trim()
            )
            preferencesRepository.saveProfile(profile)
            checkoutFormFlow.update { current ->
                current.copy(
                    name = profile.name,
                    mobile = profile.mobile,
                    address = profile.address,
                    nameError = null,
                    mobileError = null,
                    addressError = null
                )
            }
        }
    }

    fun confirmOrderAndBuildWhatsAppUri(): Pair<OrderRecord, Uri>? {
        val state = uiState.value
        if (state.cartItems.isEmpty()) return null

        val form = state.checkoutForm
        val trimmedName = form.name.trim()
        val trimmedMobile = form.mobile.trim()
        val trimmedAddress = form.address.trim()
        val trimmedNote = form.note.trim()

        val nameErr = if (trimmedName.isEmpty()) "দয়া করে আপনার নাম লিখুন" else null
        val normalizedDigits = normalizeBanglaToAsciiDigits(trimmedMobile)
        val mobileErr = when {
            trimmedMobile.isEmpty() -> "দয়া করে মোবাইল নম্বর লিখুন"
            normalizedDigits.length < 10 -> "সঠিক ১১ ডিজিটের মোবাইল নম্বর দিন"
            else -> null
        }
        val addressErr = if (trimmedAddress.isEmpty()) "দয়া করে ডেলিভারি ঠিকানা লিখুন" else null

        if (nameErr != null || mobileErr != null || addressErr != null) {
            checkoutFormFlow.update {
                it.copy(
                    nameError = nameErr,
                    mobileError = mobileErr,
                    addressError = addressErr
                )
            }
            return null
        }

        val orderCode = "SC-${(1000..9999).random()}"
        val dateText = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date())
        val message = buildWhatsAppMessage(
            orderId = orderCode,
            items = state.cartItems,
            subtotalBdt = state.subtotalBdt,
            deliveryOption = state.deliveryOption,
            deliveryChargeBdt = state.deliveryChargeBdt,
            grandTotalBdt = state.grandTotalBdt,
            customerName = trimmedName,
            mobile = trimmedMobile,
            address = trimmedAddress,
            note = trimmedNote
        )

        val summaryLine = state.cartItems.joinToString(", ") {
            "${it.product.nameBn} (${BanglaFormatters.toBanglaDigits(it.quantity)}টি)"
        }

        val record = OrderRecord(
            orderId = orderCode,
            dateText = dateText,
            itemCount = state.totalCartQuantity,
            totalBdt = state.grandTotalBdt,
            summaryLine = summaryLine,
            whatsappMessage = message
        )

        viewModelScope.launch {
            preferencesRepository.saveProfile(
                CustomerProfile(
                    name = trimmedName,
                    mobile = trimmedMobile,
                    address = trimmedAddress
                )
            )
            preferencesRepository.appendOrder(record)
        }

        lastConfirmedOrderFlow.value = record
        cartItemsFlow.value = emptyList()
        checkoutFormFlow.update { it.copy(note = "") }

        return record to buildWhatsAppUri(message)
    }

    fun clearLastConfirmedOrder() {
        lastConfirmedOrderFlow.value = null
    }

    fun buildWhatsAppUri(message: String): Uri {
        val encoded = URLEncoder.encode(message, "UTF-8")
        return Uri.parse("https://wa.me/${ShopConstants.WHATSAPP_NUMBER}?text=$encoded")
    }

    private fun buildWhatsAppMessage(
        orderId: String,
        items: List<CartItem>,
        subtotalBdt: Int,
        deliveryOption: DeliveryOption,
        deliveryChargeBdt: Int,
        grandTotalBdt: Int,
        customerName: String,
        mobile: String,
        address: String,
        note: String
    ): String {
        val sb = StringBuilder()
        sb.appendLine("🛒 *${ShopConstants.SHOP_NAME_BN} - নতুন অর্ডার*")
        sb.appendLine("অর্ডার আইডি: #$orderId")
        sb.appendLine("━━━━━━━━━━━━━━━")
        sb.appendLine("*পণ্যের তালিকা:*")
        items.forEachIndexed { index, item ->
            val idx = BanglaFormatters.toBanglaDigits(index + 1)
            val qty = BanglaFormatters.toBanglaDigits(item.quantity)
            val unitPrice = BanglaFormatters.formatTaka(item.product.priceBdt)
            val lineTotal = BanglaFormatters.formatTaka(item.lineTotalBdt)
            sb.appendLine("$idx. ${item.product.nameBn}")
            sb.appendLine("   পরিমাণ: ${qty}টি × $unitPrice = $lineTotal")
        }
        sb.appendLine("━━━━━━━━━━━━━━━")
        sb.appendLine("পণ্য মূল্য: ${BanglaFormatters.formatTaka(subtotalBdt)}")
        sb.appendLine("ডেলিভারি (${deliveryOption.labelBn}): ${BanglaFormatters.formatTaka(deliveryChargeBdt)}")
        sb.appendLine("*সর্বমোট: ${BanglaFormatters.formatTaka(grandTotalBdt)}*")
        sb.appendLine("পেমেন্ট মাধ্যম: ক্যাশ অন ডেলিভারি")
        sb.appendLine("━━━━━━━━━━━━━━━")
        sb.appendLine("*ক্রেতার তথ্য:*")
        sb.appendLine("নাম: $customerName")
        sb.appendLine("মোবাইল: $mobile")
        sb.appendLine("ঠিকানা: $address")
        if (note.isNotBlank()) {
            sb.appendLine("নোট: $note")
        }
        sb.appendLine("━━━━━━━━━━━━━━━")
        sb.append("ধন্যবাদ! অর্ডারটি কনফার্ম করার জন্য অনুরোধ রইল।")
        return sb.toString()
    }

    private fun normalizeBanglaToAsciiDigits(input: String): String {
        val sb = StringBuilder()
        for (ch in input) {
            when (ch) {
                in '0'..'9' -> sb.append(ch)
                in '০'..'৯' -> sb.append(('0' + (ch - '০')))
            }
        }
        return sb.toString()
    }
}
