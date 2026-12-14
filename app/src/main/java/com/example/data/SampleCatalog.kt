package com.example.data

import com.example.R
import com.example.model.Product
import com.example.model.ProductCategory
import com.example.model.PromoBanner
import java.text.NumberFormat
import java.util.Locale

object ShopConstants {
    const val SHOP_NAME_BN = "সবুজ কম্পিউটার"
    const val SHOP_TAGLINE_BN = "মোবাইল সার্ভিস, ফটোকপি ঘর ও ইলেকট্রনিক্স"
    const val WHATSAPP_NUMBER = "8801767778291"
    const val DISPLAY_PHONE_BN = "০১৭৬৭-৭৭৮২৯১"
    const val SHOP_HOURS_BN = "প্রতিদিন সকাল ৯টা - রাত ১০টা"
    const val SHOP_ADDRESS_BN = "সবুজ কম্পিউটার, স্টেশন রোড মার্কেট, বাংলাদেশ"
}

object BanglaFormatters {
    private val banglaDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    fun toBanglaDigits(value: String): String {
        val sb = StringBuilder(value.length)
        for (ch in value) {
            if (ch in '0'..'9') {
                sb.append(banglaDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun toBanglaDigits(number: Int): String = toBanglaDigits(number.toString())

    fun formatTaka(amount: Int): String {
        val formatted = NumberFormat.getIntegerInstance(Locale("en", "IN")).format(amount)
        return "৳ ${toBanglaDigits(formatted)}"
    }
}

object SampleCatalog {
    val banners: List<PromoBanner> = listOf(
        PromoBanner(
            id = "banner_electronics",
            titleBn = "সেরা ইলেকট্রনিক্স ও গ্যাজেট",
            subtitleBn = "ইয়ারবাডস, পাওয়ার ব্যাংক ও রাউটারে বিশেষ ছাড়",
            badgeBn = "হট অফার",
            imageRes = R.drawable.img_banner_electronics_1797267955564,
            targetCategory = ProductCategory.ELECTRONICS
        ),
        PromoBanner(
            id = "banner_mobile",
            titleBn = "দ্রুত ও বিশ্বস্ত মোবাইল সার্ভিস",
            subtitleBn = "অরিজিনাল ডিসপ্লে, ব্যাটারি ও সফটওয়্যার সমাধান",
            badgeBn = "সার্ভিসিং",
            imageRes = R.drawable.img_banner_mobile_service_1797267956173,
            targetCategory = ProductCategory.MOBILE_SERVICE
        ),
        PromoBanner(
            id = "banner_photocopy",
            titleBn = "সবুজ ফটোকপি ও প্রিন্টিং ঘর",
            subtitleBn = "রঙিন প্রিন্ট, ছবি ও জরুরি ডকুমেন্ট ল্যামিনেশন",
            badgeBn = "সাশ্রয়ী মূল্য",
            imageRes = R.drawable.img_banner_photocopy_1797267955412,
            targetCategory = ProductCategory.PHOTOCOPY_GHAR
        )
    )

    val products: List<Product> = listOf(
        Product(
            id = "p1",
            nameBn = "স্মার্টফোন ডিসপ্লে ও টাচ পরিবর্তন",
            category = ProductCategory.MOBILE_SERVICE,
            priceBdt = 1850,
            originalPriceBdt = 2200,
            shortTagBn = "৩ মাসের ওয়ারেন্টি",
            descriptionBn = "যেকোনো অ্যান্ড্রয়েড বা আইফোনের ফাটা বা নষ্ট ডিসপ্লে অরিজিনাল গ্রেডের অ্যামোলেড বা এলসিডি স্ক্রিন দিয়ে যত্নসহকারে পরিবর্তন করা হয়। মাত্র ১ ঘণ্টার মধ্যেই দ্রুত ডেলিভারি সুবিধা রয়েছে।",
            highlightsBn = listOf(
                "উন্নত মানের অরিজিনাল টাচ ও কালার কোয়ালিটি",
                "দক্ষ টেকনিশিয়ান দ্বারা ১ ঘণ্টায় সার্ভিসিং",
                "ডিসপ্লে ফিটিংয়ের পর সম্পূর্ণ টেস্টিং"
            ),
            images = listOf(
                R.drawable.vec_prod_display,
                R.drawable.img_banner_mobile_service_1797267956173
            ),
            isFeatured = true,
            availabilityBn = "সার্ভিস চালু আছে"
        ),
        Product(
            id = "p2",
            nameBn = "মোবাইল সফটওয়্যার ফ্ল্যাশ ও আনলক",
            category = ProductCategory.MOBILE_SERVICE,
            priceBdt = 350,
            originalPriceBdt = 450,
            shortTagBn = "নিরাপদ সমাধান",
            descriptionBn = "ফোন হ্যাং করা, লোগোতে আটকে থাকা, ভাইরাস সমস্যা কিংবা অফিশিয়াল ফার্মওয়্যার আপডেটের সম্পূর্ণ সমাধান। আপনার ফোনের প্রয়োজনীয় ডেটার নিরাপত্তাকে সর্বোচ্চ গুরুত্ব দেওয়া হয়।",
            highlightsBn = listOf(
                "অফিশিয়াল স্টক রম ও সিকিউরিটি আপডেট",
                "দ্রুত পারফরম্যান্স ও বাগ ফিক্স",
                "কম্পিউটার থেকে ভাইরাস ও অবাঞ্ছিত অ্যাপ ক্লিন"
            ),
            images = listOf(
                R.drawable.vec_prod_software,
                R.drawable.img_banner_mobile_service_1797267956173
            ),
            isFeatured = false,
            availabilityBn = "সার্ভিস চালু আছে"
        ),
        Product(
            id = "p3",
            nameBn = "ফাস্ট চার্জিং ব্যাটারি পরিবর্তন",
            category = ProductCategory.MOBILE_SERVICE,
            priceBdt = 950,
            originalPriceBdt = 1150,
            shortTagBn = "অরিজিনাল কোয়ালিটি",
            descriptionBn = "দ্রুত চার্জ শেষ হয়ে যাওয়া বা ফুলে যাওয়া ব্যাটারির পরিবর্তে নতুন দীর্ঘস্থায়ী লিথিয়াম-আয়ন ব্যাটারি সংযোজন। সকল জনপ্রিয় ব্র্যান্ডের ব্যাটারি আমাদের কাছে পাওয়া যায়।",
            highlightsBn = listOf(
                "দীর্ঘক্ষণ চার্জ ব্যাকআপ ও নিরাপদ ভোল্টেজ",
                "ফাস্ট চার্জিং সাপোর্টেড আসল সেল",
                "৬ মাসের ব্যাটারি রিপ্লেসমেন্ট ওয়ারেন্টি"
            ),
            images = listOf(
                R.drawable.vec_prod_battery,
                R.drawable.img_banner_mobile_service_1797267956173
            ),
            isFeatured = false,
            availabilityBn = "স্টকে আছে"
        ),
        Product(
            id = "p4",
            nameBn = "রঙিন ও সাদা-কালো ফটোকপি (১০০ পাতা)",
            category = ProductCategory.PHOTOCOPY_GHAR,
            priceBdt = 250,
            originalPriceBdt = 300,
            shortTagBn = "৮০ জিএসএম কাগজ",
            descriptionBn = "স্কুল-কলেজের নোট, অফিসের ফাইল বা জরুরি কাগজপত্রের ঝকঝকে সাদা-কালো এবং রঙিন লেজার ফটোকপি প্যাকেজ। মোটা ৮০ জিএসএম বসুন্ধরা এ৪ কাগজে প্রিন্ট করা হয়।",
            highlightsBn = listOf(
                "হাই-স্পিড লেজার মেশিনে পরিষ্কার প্রিন্ট",
                "উন্নত মানের ৮০ জিএসএম সাদা এ৪ পেপার",
                "বাইন্ডিং ও স্ট্যাপলিং ফ্রি সুবিধা"
            ),
            images = listOf(
                R.drawable.vec_prod_photocopy,
                R.drawable.img_banner_photocopy_1797267955412
            ),
            isFeatured = true,
            availabilityBn = "সার্ভিস চালু আছে"
        ),
        Product(
            id = "p5",
            nameBn = "জরুরি ছবি প্রিন্ট ও ল্যামিনেশন প্যাকেজ",
            category = ProductCategory.PHOTOCOPY_GHAR,
            priceBdt = 120,
            originalPriceBdt = 150,
            shortTagBn = "১০ মিনিটে রেডি",
            descriptionBn = "চাকরি বা ভর্তির আবেদনের জন্য ৬ কপি পাসপোর্ট ও স্ট্যাম্প সাইজ গ্লসি ছবি প্রিন্ট এবং এনআইডি/সার্টিফিকেট ওয়াটারপ্রুফ ল্যামিনেশন প্যাকেজ।",
            highlightsBn = listOf(
                "গ্লসি ফটো পেপারে প্রিন্ট ও নিখুঁত কালার",
                "মজবুত ওয়াটারপ্রুফ হট ল্যামিনেশন",
                "ছবি এডিট ও ব্যাকগ্রাউন্ড পরিবর্তনের সুবিধা"
            ),
            images = listOf(
                R.drawable.vec_prod_photo_lamination,
                R.drawable.img_banner_photocopy_1797267955412
            ),
            isFeatured = false,
            availabilityBn = "সার্ভিস চালু আছে"
        ),
        Product(
            id = "p6",
            nameBn = "ডকুমেন্ট স্ক্যান, সিভি কম্পোজ ও ইমেইল",
            category = ProductCategory.PHOTOCOPY_GHAR,
            priceBdt = 150,
            originalPriceBdt = 200,
            shortTagBn = "বাংলা ও ইংরেজি",
            descriptionBn = "আধুনিক ফরম্যাটে চাকরির সিভি তৈরি, বাংলা-ইংরেজি টাইপিং, অনলাইন আবেদন ফরম পূরণ এবং হাই-রেজোলিউশন ডকুমেন্ট স্ক্যান করে পিডিএফ বা ইমেইল করার সম্পূর্ণ সেবা।",
            highlightsBn = listOf(
                "আকর্ষণীয় ও প্রফেশনাল সিভি ডিজাইন",
                "হাই-রেজোলিউশন কালার স্ক্যান ও পিডিএফ",
                "সফট কপি হোয়াটসঅ্যাপ বা ইমেইলে প্রেরণ"
            ),
            images = listOf(
                R.drawable.vec_prod_cv_scan,
                R.drawable.img_banner_photocopy_1797267955412
            ),
            isFeatured = false,
            availabilityBn = "সার্ভিস চালু আছে"
        ),
        Product(
            id = "p7",
            nameBn = "ওয়্যারলেস ব্লুটুথ ইয়ারবাডস প্রো",
            category = ProductCategory.ELECTRONICS,
            priceBdt = 1450,
            originalPriceBdt = 1800,
            shortTagBn = "জনপ্রিয় পণ্য",
            descriptionBn = "ক্রিস্টাল ক্লিয়ার বেস সাউন্ড, ব্লুটুথ ৫.৩ কানেক্টিভিটি এবং টাচ কন্ট্রোল সমৃদ্ধ আধুনিক ট্রু ওয়্যারলেস ইয়ারবাডস। একবার চার্জে চার্জিং কেসসহ ২৪ ঘণ্টা পর্যন্ত ব্যবহারযোগ্য।",
            highlightsBn = listOf(
                "নয়েজ ক্যান্সেলেশন ও ক্লিয়ার কল কোয়ালিটি",
                "টাইপ-সি ফাস্ট চার্জিং কেস",
                "হালকা ও আরামদায়ক ইন-ইয়ার ডিজাইন"
            ),
            images = listOf(
                R.drawable.img_prod_earbuds_1797267957744,
                R.drawable.img_banner_electronics_1797267955564
            ),
            isFeatured = true,
            availabilityBn = "স্টকে আছে"
        ),
        Product(
            id = "p8",
            nameBn = "২০,০০০ এমএএইচ ফাস্ট পাওয়ার ব্যাংক",
            category = ProductCategory.ELECTRONICS,
            priceBdt = 1650,
            originalPriceBdt = 1950,
            shortTagBn = "২২.৫ ওয়াট ফাস্ট",
            descriptionBn = "ভ্রমণ বা লোডশেডিংয়ে নিশ্চিন্ত থাকতে ২২.৫ ওয়াট সুপার ফাস্ট চার্জিং সাপোর্টেড ২০,০০০ এমএএইচ পাওয়ার ব্যাংক। একসাথে দুটি ডিভাইস চার্জ করার জন্য ডুয়াল পোর্ট ও ডিজিটাল চার্জ ডিসপ্লে রয়েছে।",
            highlightsBn = listOf(
                "রিয়েল ২০,০০০ এমএএইচ হাই-ডেনসিটি ব্যাটারি",
                "টাইপ-সি পিডি ও ইউএসবি ফাস্ট আউটপুট",
                "ওভার-চার্জ ও শর্ট-সার্কিট প্রটেকশন"
            ),
            images = listOf(
                R.drawable.vec_prod_powerbank,
                R.drawable.img_banner_electronics_1797267955564
            ),
            isFeatured = true,
            availabilityBn = "স্টকে আছে"
        ),
        Product(
            id = "p9",
            nameBn = "হাই-স্পিড ডুয়াল ব্যান্ড ওয়াই-ফাই রাউটার",
            category = ProductCategory.ELECTRONICS,
            priceBdt = 2100,
            originalPriceBdt = 2450,
            shortTagBn = "১ বছরের ওয়ারেন্টি",
            descriptionBn = "বাসা ও অফিসের জন্য শক্তিশালী ৪টি হাই-গেইন অ্যান্টেনাযুক্ত ডুয়াল ব্যান্ড ওয়াই-ফাই রাউটার। ২.৪ গিগাহার্জ এবং ৫ গিগাহার্জ উভয় ব্যান্ডেই স্থিতিশীল ও দ্রুতগতির ইন্টারনেট কভারেজ দেয়।",
            highlightsBn = listOf(
                "ডুয়াল ব্যান্ড হাই-স্পিড ওয়্যারলেস কভারেজ",
                "অফিসিয়াল ১ বছরের রিপ্লেসমেন্ট ওয়ারেন্টি",
                "মোবাইল অ্যাপ থেকে সহজে পাসওয়ার্ড নিয়ন্ত্রণ"
            ),
            images = listOf(
                R.drawable.vec_prod_router,
                R.drawable.img_banner_electronics_1797267955564
            ),
            isFeatured = false,
            availabilityBn = "স্টকে আছে"
        ),
        Product(
            id = "p10",
            nameBn = "৬৪ জিবি ইউএসবি ৩.০ মেটাল পেনড্রাইভ",
            category = ProductCategory.OTHERS,
            priceBdt = 580,
            originalPriceBdt = 700,
            shortTagBn = "সুপার ফাস্ট",
            descriptionBn = "গুরুত্বপূর্ণ ফাইল, ছবি, সফটওয়্যার বা ভিডিও সংরক্ষণের জন্য টেকসই মেটাল বডির ৬৪ জিবি ইউএসবি ৩.০ পেনড্রাইভ। ওয়াটার রেজিস্ট্যান্ট এবং সহজে কী-রিংয়ে বহনযোগ্য।",
            highlightsBn = listOf(
                "উচ্চ গতির ইউএসবি ৩.০ ডেটা ট্রান্সফার",
                "মজবুত ও টেকসই অ্যালুমিনিয়াম বডি",
                "ল্যাপটপ, পিসি ও ওটিজি মোবাইলে ব্যবহারযোগ্য"
            ),
            images = listOf(
                R.drawable.vec_prod_pendrive,
                R.drawable.img_banner_electronics_1797267955564
            ),
            isFeatured = true,
            availabilityBn = "স্টকে আছে"
        )
    )
}
