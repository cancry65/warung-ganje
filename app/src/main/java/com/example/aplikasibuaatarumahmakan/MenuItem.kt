package com.example.aplikasibuaatarumahmakan

import java.text.NumberFormat
import java.util.Locale

data class MenuItem(
    val id: Int,
    val name: String,
    val description: String,
    val price: Double,
    val category: String, // "makanan", "minuman", "manisan", "spesial", "diskon"
    val tag: String? = null, // e.g. "PROMO 20%", "TERLARIS", "SPESIAL"
    val badgeColorHex: String = "#FF5722"
) {
    fun getFormattedPrice(): String {
        val localeID = Locale.Builder().setLanguage("id").setRegion("ID").build()
        val format = NumberFormat.getCurrencyInstance(localeID)
        format.maximumFractionDigits = 0
        return format.format(price)
    }
}

data class CartItem(
    val menuItem: MenuItem,
    var quantity: Int = 1
) {
    val subtotal: Double
        get() = menuItem.price * quantity

    fun getFormattedSubtotal(): String {
        val localeID = Locale.Builder().setLanguage("id").setRegion("ID").build()
        val format = NumberFormat.getCurrencyInstance(localeID)
        format.maximumFractionDigits = 0
        return format.format(subtotal)
    }
}

object HardcodedData {
    fun getSampleMenuItems(): List<MenuItem> {
        return listOf(
            // Makanan
            MenuItem(
                id = 1,
                name = "Ayam Goreng Crispy Jumbo",
                description = "Ayam goreng tepung renyah bumbu rempah pilihan dengan nasi hangat",
                price = 22000.0,
                category = "makanan",
                tag = "FAVORIT"
            ),
            MenuItem(
                id = 2,
                name = "Nasi Goreng Spesial Telur",
                description = "Nasi goreng racikan khas warung dengan sosis, bakso, dan telur mata sapi",
                price = 20000.0,
                category = "makanan"
            ),
            MenuItem(
                id = 3,
                name = "Burger Daging Sapi Keleler",
                description = "Burger patty sapi panggang empuk disiram saus keju leleh segar",
                price = 28000.0,
                category = "makanan",
                tag = "TERLARIS"
            ),
            MenuItem(
                id = 4,
                name = "Mie Goreng Rendang Pedas",
                description = "Mie olahan bumbu rendang asli disajikan dengan taburan bawang goreng",
                price = 18000.0,
                category = "makanan"
            ),
            MenuItem(
                id = 5,
                name = "Kentang Goreng Keju Tabur",
                description = "French fries renyah dengan gurihnya keju cheddar bubuk premium",
                price = 15000.0,
                category = "makanan"
            ),

            // Minuman
            MenuItem(
                id = 6,
                name = "Es Teh Manis Segar Jumbo",
                description = "Teh melati racikan manis dingin penyegar dahaga",
                price = 5000.0,
                category = "minuman"
            ),
            MenuItem(
                id = 7,
                name = "Es Jeruk Peras Asli",
                description = "Sari jeruk peras segar alami dengan es batu kristal",
                price = 8000.0,
                category = "minuman"
            ),
            MenuItem(
                id = 8,
                name = "Boba Milk Tea Brown Sugar",
                description = "Minuman susu teh beraroma gula aren cair dengan boba kenyal",
                price = 18000.0,
                category = "minuman",
                tag = "HITS"
            ),
            MenuItem(
                id = 9,
                name = "Kopi Susu Gula Aren",
                description = "Espresso kental dipadu susu segar dan legitnya gula aren",
                price = 15000.0,
                category = "minuman"
            ),
            MenuItem(
                id = 10,
                name = "Jus Alpukat Kocok Keju",
                description = "Alpukat segar kocok dengan krimer manis dan parutan keju melimpah",
                price = 17000.0,
                category = "minuman"
            ),

            // Manisan / Permen / Makanan Penutup
            MenuItem(
                id = 11,
                name = "Es Krim Sundae Cokelat",
                description = "Es krim vanila lembut disiram saus cokelat leleh dan kacang cincang",
                price = 12000.0,
                category = "manisan"
            ),
            MenuItem(
                id = 12,
                name = "Pudding Cokelat Vla Vanila",
                description = "Pudding kenyal rasa cokelat pekat disajikan dingin dengan vla",
                price = 10000.0,
                category = "manisan"
            ),
            MenuItem(
                id = 13,
                name = "Manisan Buah Mangga Pedas",
                description = "Irisan mangga muda segar diracik bumbu manisan asam manis pedas",
                price = 14000.0,
                category = "manisan"
            ),
            MenuItem(
                id = 14,
                name = "Donat Gula Halus Melt",
                description = "Donat kentang empuk ditaburi gula halus manis lumer di mulut",
                price = 8000.0,
                category = "manisan"
            ),

            // Menu Spesial Hari Ini
            MenuItem(
                id = 15,
                name = "Paket Combo Super Fast Food",
                description = "1 Ayam Crispy + Nasi + Kentang Goreng + Es Teh Manis Jumbo",
                price = 35000.0,
                category = "spesial",
                tag = "SPESIAL HARI INI",
                badgeColorHex = "#E53935"
            ),
            MenuItem(
                id = 16,
                name = "Rice Bowl Beef Teriyaki",
                description = "Daging sapi tumis bumbu teriyaki jepang khas dengan telur setengah matang",
                price = 32000.0,
                category = "spesial",
                tag = "SPESIAL HARI INI",
                badgeColorHex = "#E53935"
            ),

            // Diskon Hari Ini
            MenuItem(
                id = 17,
                name = "Ayam Geprek Sambal Korek (Diskon 30%)",
                description = "Ayam goreng geprek gurih disiram sambal korek pedas mantap",
                price = 14000.0, // harga terdiskon
                category = "diskon",
                tag = "DISKON 30%",
                badgeColorHex = "#4CAF50"
            ),
            MenuItem(
                id = 18,
                name = "Pizza Personal Melt Cheese (Diskon 25%)",
                description = "Pizza mini dengan topping sosis, kornet, dan keju mozzarella lumer",
                price = 24000.0,
                category = "diskon",
                tag = "DISKON 25%",
                badgeColorHex = "#4CAF50"
            ),
            MenuItem(
                id = 19,
                name = "Es Campur Fast Food Komplit (Diskon 20%)",
                description = "Es serut dengan cincau, alpukat, nangka, dan sirup merah legendaris",
                price = 12000.0,
                category = "diskon",
                tag = "DISKON 20%",
                badgeColorHex = "#4CAF50"
            )
        )
    }
}