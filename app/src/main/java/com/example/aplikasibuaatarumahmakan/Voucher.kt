package com.example.aplikasibuaatarumahmakan

import java.text.NumberFormat
import java.util.Locale

data class Voucher(
    val id: Int,
    val title: String,
    val discountAmount: Double,
    var isUsed: Boolean = false
) {
    fun getFormattedDiscount(): String {
        val localeID = Locale.Builder().setLanguage("id").setRegion("ID").build()
        val format = NumberFormat.getCurrencyInstance(localeID)
        format.maximumFractionDigits = 0
        return format.format(discountAmount)
    }
}

data class InboxNotification(
    val id: Int,
    val title: String,
    val message: String,
    val date: String,
    val isPromo: Boolean = true
)

object HardcodedVouchers {
    fun getInitialVouchers(): MutableList<Voucher> {
        return mutableListOf(
            Voucher(1, "Voucher Selamat Datang", 5000.0, isUsed = false),
            Voucher(2, "Voucher Promo Akhir Bulan", 10000.0, isUsed = false)
        )
    }

    fun getInitialNotifications(): List<InboxNotification> {
        return listOf(
            InboxNotification(
                id = 1,
                title = "Diskon Hari Ini (s.d. 30%)",
                message = "Nikmati diskon spesial 30% untuk Ayam Geprek & 25% untuk Pizza Personal hari ini!",
                date = "Hari ini",
                isPromo = true
            ),
            InboxNotification(
                id = 2,
                title = "Promo Gratis Ongkir Delivery",
                message = "Pesan makanan bawa ke rumah hari ini tanpa biaya ongkos kirim!",
                date = "Kemarin",
                isPromo = true
            )
        )
    }
}