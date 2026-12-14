package com.example.model

import androidx.annotation.DrawableRes

enum class ProductCategory(
    val titleBn: String,
    val subtitleBn: String
) {
    MOBILE_SERVICE(
        titleBn = "মোবাইল সার্ভিস",
        subtitleBn = "ডিসপ্লে, ব্যাটারি ও সফটওয়্যার"
    ),
    PHOTOCOPY_GHAR(
        titleBn = "ফটোকপি ঘর",
        subtitleBn = "প্রিন্ট, স্ক্যান ও ল্যামিনেশন"
    ),
    ELECTRONICS(
        titleBn = "ইলেকট্রনিক্স",
        subtitleBn = "ইয়ারবাডস, পাওয়ার ব্যাংক ও রাউটার"
    ),
    OTHERS(
        titleBn = "অন্যান্য",
        subtitleBn = "পেনড্রাইভ ও প্রয়োজনীয় এক্সেসরিজ"
    )
}

data class PromoBanner(
    val id: String,
    val titleBn: String,
    val subtitleBn: String,
    val badgeBn: String,
    @DrawableRes val imageRes: Int,
    val targetCategory: ProductCategory
)

data class Product(
    val id: String,
    val nameBn: String,
    val category: ProductCategory,
    val priceBdt: Int,
    val originalPriceBdt: Int? = null,
    val shortTagBn: String,
    val descriptionBn: String,
    val highlightsBn: List<String>,
    @DrawableRes val images: List<Int>,
    val isFeatured: Boolean,
    val availabilityBn: String = "স্টকে আছে"
)

data class CartItem(
    val product: Product,
    val quantity: Int
) {
    val lineTotalBdt: Int
        get() = product.priceBdt * quantity
}

enum class DeliveryOption(
    val labelBn: String,
    val chargeBdt: Int,
    val etaBn: String
) {
    INSIDE_CITY(
        labelBn = "হোম ডেলিভারি (শহরের ভেতরে)",
        chargeBdt = 60,
        etaBn = "১-২ দিনের মধ্যে"
    ),
    OUTSIDE_CITY(
        labelBn = "হোম ডেলিভারি (শহরের বাইরে)",
        chargeBdt = 120,
        etaBn = "২-৩ দিনের মধ্যে"
    ),
    SHOP_PICKUP(
        labelBn = "দোকান থেকে সরাসরি সংগ্রহ",
        chargeBdt = 0,
        etaBn = "আজই সংগ্রহ করুন"
    )
}

data class CustomerProfile(
    val name: String = "",
    val mobile: String = "",
    val address: String = ""
)

data class OrderRecord(
    val orderId: String,
    val dateText: String,
    val itemCount: Int,
    val totalBdt: Int,
    val summaryLine: String,
    val whatsappMessage: String
)

data class CheckoutFormState(
    val name: String = "",
    val mobile: String = "",
    val address: String = "",
    val note: String = "",
    val nameError: String? = null,
    val mobileError: String? = null,
    val addressError: String? = null
)
